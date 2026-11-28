package com.testautomation.pojos;

import com.google.gson.annotations.SerializedName;

/** Wrapper used by every endpoint: { success, code, message, data, timestamp }. */
public class ApiResponse<T> {
    @SerializedName("success")
    private Boolean success;
    @SerializedName("code")
    private String code;
    @SerializedName("message")
    private String message;
    @SerializedName("data")
    private T data;             // null on some errors (e.g. LOGIN_FAILED)
    @SerializedName("timestamp")
    private String timestamp;

    public Boolean getSuccess() { return success; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public String getTimestamp() { return timestamp; }
}
