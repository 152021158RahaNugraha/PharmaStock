package com.kelompok.pharmastock.model;

import com.google.gson.annotations.SerializedName;

public class LoginResponse {
    @SerializedName("status")
    private boolean status;

    @SerializedName("message")
    private String message;

    // Kita abaikan data user detail dulu agar simpel

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
}