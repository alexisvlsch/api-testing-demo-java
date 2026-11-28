package com.testautomation.pojos.auth;

import com.google.gson.annotations.SerializedName;

/** Body of POST /auth/login. */
public class LoginRequest {
    @SerializedName("username")
    private String username;
    @SerializedName("password")
    private String password;

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public LoginRequest setUsername(String username) { this.username = username; return this; }
    public LoginRequest setPassword(String password) { this.password = password; return this; }
}
