package com.kelompok.pharmastock.model;

import com.google.gson.annotations.SerializedName;

public class SimpleResponse {
    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
}