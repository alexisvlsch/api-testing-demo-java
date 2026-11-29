// Jenkinsfile: Windows agent (Jenkins service running as LocalSystem). Only bat/powershell steps.
//
// Note on quoting: the PowerShell scripts are Groovy '''...''' strings, so "$" is not interpolated by
// Groovy. There are deliberately NO backslashes in them (Groovy would treat "\b", "\t"... as escapes),
// which is why paths are built with Join-Path and forward slashes.

// Stops the SUT started by this job, and nothing else.
//  - Candidate PIDs = the PID in .ci/sut.pid plus any process listening on SUT_PORT.
//  - A candidate is killed only if it is java.exe AND its command line contains SUT_JAR.
//    That check protects Jenkins, Gradle daemons, other Java apps and a recycled PID.
// Never fails, so it is safe both as pre-start cleanup and in post.
def stopSut() {
    powershell label: 'Stop SUT', script: '''
        $ciDir   = Join-Path $env:WORKSPACE '.ci'
        $pidFile = Join-Path $ciDir 'sut.pid'
        $ids = @()
        if (Test-Path $pidFile) { $ids += [int](Get-Content $pidFile -TotalCount 1) }
        $listen = Get-NetTCPConnection -LocalPort ([int]$env:SUT_PORT) -State Listen -ErrorAction SilentlyContinue
        if ($listen) { $ids += @($listen | ForEach-Object { [int]$_.OwningProcess }) }

        foreach ($id in ($ids | Sort-Object -Unique)) {
            $p = Get-CimInstance Win32_Process -Filter "ProcessId = $id" -ErrorAction SilentlyContinue
            if (-not $p) { Write-Host "PID $id is already gone."; continue }
            if ($p.Name -ieq 'java.exe' -and $p.CommandLine -like "*$($env:SUT_JAR)*") {
                Write-Host "Stopping SUT (PID $id)."
                Stop-Process -Id $id -Force -ErrorAction SilentlyContinue
                Wait-Process -Id $id -Timeout 20 -ErrorAction SilentlyContinue
            } else {
                Write-Host "PID $id ($($p.Name)) is not the SUT, left running."
            }
        }
        Remove-Item $pidFile -Force -ErrorAction SilentlyContinue
        exit 0
    '''
}

// Moves the JUnit XML of one run out of build/test-results/test.
// Gradle deletes the existing TEST-*.xml in that folder when the test task writes new ones,
// so without this the UI run would erase the API results.
def collectJUnit(String suite) {
    withEnv(["SUITE=${suite}"]) {
        powershell label: "Collect JUnit XML (${suite})", script: '''
            $src = Join-Path $env:WORKSPACE 'build/test-results/test'
            $dst = Join-Path $env:WORKSPACE ('build/ci-results/junit/' + $env:SUITE)
            New-Item -ItemType Directory -Force -Path $dst | Out-Null
            $files = @(Get-ChildItem -Path $src -Filter 'TEST-*.xml' -File -ErrorAction SilentlyContinue)
            if ($files.Count -eq 0) { Write-Host "No JUnit XML found in $src (did the tests run?)"; exit 0 }
            $files | Move-Item -Destination $dst -Force
            Write-Host "$($files.Count) JUnit XML file(s) moved to $dst"
            exit 0
        '''
    }
}

pipeline {
    agent any

    tools {
        jdk 'jdk21'   // sets JAVA_HOME and puts its bin on PATH for every step
    }

    options {
        skipDefaultCheckout(true)        // the explicit Checkout stage does it
        disableConcurrentBuilds()        // only one SUT can own port 18080
        timeout(time: 30, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        SUT_JAR           = 'electronics-store-0.0.1-SNAPSHOT.jar'
        SUT_PORT          = '18080'
        SUT_BASE_URI      = "http://localhost:${SUT_PORT}/api/api"
        // Space-separated; ALL must return 200. user3 proves the user data is loaded too.
        SUT_READY_URLS    = "${SUT_BASE_URI}/products ${SUT_BASE_URI}/auth/user/user3"
        SUT_READY_TIMEOUT = '60'   // seconds
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Start SUT') {
            steps {
                // A SUT left over by a crashed build or a service restart is removed (only if it is our jar).
                stopSut()

                // JENKINS_NODE_COOKIE is the marker ProcessTreeKiller looks for when a step ends.
                // Overriding it for this step only means the java.exe started here no longer carries
                // the build's marker, so it survives the end of the step.
                withEnv(['JENKINS_NODE_COOKIE=dontKillMe']) {
                    powershell label: 'Start SUT in background', script: '''
                        $ErrorActionPreference = 'Stop'
                        $ciDir = Join-Path $env:WORKSPACE '.ci'
                        New-Item -ItemType Directory -Force -Path $ciDir | Out-Null

                        $jar  = Join-Path $env:WORKSPACE $env:SUT_JAR
                        $java = Join-Path $env:JAVA_HOME 'bin/java.exe'
                        if (-not (Test-Path $jar))  { Write-Host "ERROR: $jar not found."; exit 1 }
                        if (-not (Test-Path $java)) { Write-Host "ERROR: $java not found (jdk21 tool?)."; exit 1 }

                        $busy = Get-NetTCPConnection -LocalPort ([int]$env:SUT_PORT) -State Listen -ErrorAction SilentlyContinue
                        if ($busy) {
                            $owners = @($busy | ForEach-Object { $_.OwningProcess }) -join ', '
                            Write-Host "ERROR: port $($env:SUT_PORT) is used by PID(s) $owners, which is not this job's SUT."
                            exit 1
                        }

                        # No -Redirect*/-NoNewWindow: they switch Start-Process to CreateProcess with handle
                        # inheritance, java.exe keeps the step's output pipe open and the step never ends.
                        $sutLog = Join-Path $ciDir 'sut.log'
                        Remove-Item $sutLog -Force -ErrorAction SilentlyContinue
                        $startArgs = @{
                            FilePath         = $java
                            ArgumentList     = @('-jar', ('"' + $jar + '"'), ('--server.port=' + $env:SUT_PORT), ('"--logging.file.name=' + $sutLog + '"'))
                            WorkingDirectory = $ciDir
                            WindowStyle      = 'Hidden'
                            PassThru         = $true
                        }
                        $p = Start-Process @startArgs
                        Set-Content -Path (Join-Path $ciDir 'sut.pid') -Value $p.Id -Encoding Ascii
                        Write-Host "SUT started: PID $($p.Id), java=$java, JENKINS_NODE_COOKIE=$($env:JENKINS_NODE_COOKIE)"
                        exit 0
                    '''
                }
            }
        }

        stage('Wait for SUT') {
            steps {
                timeout(time: 2, unit: 'MINUTES') {   // safety net, the script has its own 60 s limit
                    powershell label: 'Poll SUT until HTTP 200', script: '''
                        $ErrorActionPreference = 'Stop'
                        $ProgressPreference    = 'SilentlyContinue'
                        $ciDir   = Join-Path $env:WORKSPACE '.ci'
                        $pidFile = Join-Path $ciDir 'sut.pid'
                        if (-not (Test-Path $pidFile)) { Write-Host "ERROR: $pidFile missing."; exit 1 }
                        $sutPid  = [int](Get-Content $pidFile -TotalCount 1)   # not $pid: read-only automatic variable
                        $limit   = [int]$env:SUT_READY_TIMEOUT
                        $watch   = [Diagnostics.Stopwatch]::StartNew()
                        $lastError = 'no attempt'

                        function Show-SutLogs {
                            $path = Join-Path $ciDir 'sut.log'
                            if (Test-Path $path) {
                                Write-Host "----- last lines of sut.log -----"
                                Get-Content $path -Tail 40 -ErrorAction SilentlyContinue | ForEach-Object { Write-Host $_ }
                            } else {
                                Write-Host "No sut.log: the JVM died before Spring Boot logging started (run the java -jar command by hand)."
                            }
                        }

                        while ($watch.Elapsed.TotalSeconds -lt $limit) {
                            if (-not (Get-Process -Id $sutPid -ErrorAction SilentlyContinue)) {
                                Write-Host "ERROR: SUT process $sutPid exited during startup."
                                Show-SutLogs
                                exit 1
                            }
                            $notReady = @()
                            foreach ($u in ($env:SUT_READY_URLS -split ' ')) {
                                try {
                                    $r = Invoke-WebRequest -Uri $u -UseBasicParsing -TimeoutSec 5
                                    if ($r.StatusCode -ne 200) { $notReady += "$u -> HTTP $($r.StatusCode)" }
                                } catch {
                                    $notReady += "$u -> $($_.Exception.Message)"
                                }
                            }
                            if ($notReady.Count -eq 0) {
                                Write-Host ("SUT ready: {0} -> 200 after {1:N1} s" -f $env:SUT_READY_URLS, $watch.Elapsed.TotalSeconds)
                                exit 0
                            }
                            $lastError = $notReady -join '; '
                            Start-Sleep -Seconds 1
                        }
                        Write-Host "ERROR: SUT not ready after $limit s. Last error: $lastError"
                        Show-SutLogs
                        exit 1
                    '''
                }
            }
        }

        stage('API tests') {
            steps {
                // Catches the Gradle failure: stage and build are marked FAILURE, the pipeline goes on to UI tests.
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE', message: 'API tests failed') {
                    bat label: 'Gradle: API tests', script: '''
                        call gradlew.bat --no-daemon --console=plain clean test --rerun "-Ptag=api" "-DbaseUri=%SUT_BASE_URI%"
                        exit /b %ERRORLEVEL%
                    '''
                }
            }
            post {
                always { collectJUnit('api') }
            }
        }

        stage('UI tests') {
            steps {
                catchError(buildResult: 'FAILURE', stageResult: 'FAILURE', message: 'UI tests failed') {
                    bat label: 'Gradle: UI tests (headless)', script: '''
                        call gradlew.bat --no-daemon --console=plain test --rerun "-Ptag=ui" "-Dheadless=true" "-Pparallel=false"
                        exit /b %ERRORLEVEL%
                    '''
                }
            }
            post {
                always { collectJUnit('ui') }
            }
        }
    }

    post {
        always {
            // Stop first: a failing publisher step would skip the remaining steps of this block.
            stopSut()
            archiveArtifacts artifacts: '.ci/*.log', allowEmptyArchive: true
            junit testResults: 'build/ci-results/junit/**/*.xml', allowEmptyResults: true
            allure commandline: 'allure',
                    includeProperties: false,
                    jdk: '',
                    reportBuildPolicy: 'ALWAYS',
                    results: [[path: 'build/allure-results']]
        }
    }
}