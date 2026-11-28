package com.testautomation.pojos.auth;

import com.google.gson.annotations.SerializedName;

/** "data" of GET /auth/user/{userId}. */
public class UserDetails {
    @SerializedName("userId")
    private String userId;
    @SerializedName("username")
    private String username;
    @SerializedName("email")
    private String email;
    @SerializedName("purchaseLimit")
    private Double purchaseLimit;
    @SerializedName("currentSpent")
    private Double currentSpent;
    @SerializedName("remainingLimit")
    private Double remainingLimit;

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public Double getPurchaseLimit() { return purchaseLimit; }
    public Double getCurrentSpent() { return currentSpent; }
    public Double getRemainingLimit() { return remainingLimit; }

    public UserDetails setUserId(String userId) { this.userId = userId; return this; }
    public UserDetails setUsername(String username) { this.username = username; return this; }
    public UserDetails setEmail(String email) { this.email = email; return this; }
    public UserDetails setPurchaseLimit(Double purchaseLimit) { this.purchaseLimit = purchaseLimit; return this; }
    public UserDetails setCurrentSpent(Double currentSpent) { this.currentSpent = currentSpent; return this; }
    public UserDetails setRemainingLimit(Double remainingLimit) { this.remainingLimit = remainingLimit; return this; }
}
