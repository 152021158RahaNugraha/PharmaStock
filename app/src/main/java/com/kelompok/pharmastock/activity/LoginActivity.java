package com.kelompok.pharmastock.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.kelompok.pharmastock.R;
import com.kelompok.pharmastock.api.ApiClient;
import com.kelompok.pharmastock.api.ApiInterface;
import com.kelompok.pharmastock.api.SessionManager; // Pastikan ini ada
import com.kelompok.pharmastock.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etNip, etPassword;
    private Button btnLogin;
    private TextView tvRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inisialisasi View
        etNip = findViewById(R.id.etNip);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);

        // Event Klik Tombol Login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String nip = etNip.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                if (TextUtils.isEmpty(nip) || TextUtils.isEmpty(password)) {
                    Toast.makeText(LoginActivity.this, "NIP dan Password wajib diisi!", Toast.LENGTH_SHORT).show();
                } else {
                    loginProcess(nip, password);
                }
            }
        });

        // Event Klik Register (Dummy)
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(LoginActivity.this, "Silakan lapor ke Admin untuk daftar.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loginProcess(String nip, String password) {
        Toast.makeText(this, "Sedang masuk...", Toast.LENGTH_SHORT).show();

        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<LoginResponse> call = apiInterface.login(nip, password);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isStatus()) {
                        // Login Berhasil
                        Toast.makeText(LoginActivity.this, "Login Berhasil!", Toast.LENGTH_SHORT).show();

                        // SIMPAN ID USER (HARDCODE DULU SESUAI TUTORIAL)
                        SessionManager.loggedInUserId = "1";

                        // Pindah ke Dashboard
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // Login Gagal (NIP/Pass salah)
                        Toast.makeText(LoginActivity.this, "Gagal: " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(LoginActivity.this, "Kesalahan Server", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Koneksi Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}