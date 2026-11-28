package com.testautomation.pojos.auth;

import com.google.gson.annotations.SerializedName;

/** "data" of POST /auth/login (LOGIN_SUCCESS). */
public class LoginData {
    @SerializedName("token")
    private String token;       // mock token
    @SerializedName("username")
    private String username;
    @SerializedName("userId")
    private String userId;
    @SerializedName("email")
    private String email;

    public String getToken() { return token; }
    public String getUsername() { return username; }
    public String getUserId() { return userId; }
    public String getEmail() { return email; }

    public LoginData setToken(String token) { this.token = token; return this; }
    public LoginData setUsername(String username) { this.username = username; return this; }
    public LoginData setUserId(String userId) { this.userId = userId; return this; }
    public LoginData setEmail(String email) { this.email = email; return this; }
}
