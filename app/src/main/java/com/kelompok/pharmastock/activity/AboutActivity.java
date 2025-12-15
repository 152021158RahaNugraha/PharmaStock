package com.kelompok.pharmastock.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.kelompok.pharmastock.R;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Atur Judul di Bar Atas
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Tentang Tim Kami");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Fitur Klik Link NewsAPI
        TextView tvNewsApi = findViewById(R.id.tvNewsApi);
        tvNewsApi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Buka browser ke website API
                String url = "https://newsapi.org/";
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(url));
                startActivity(i);
            }
        });
    }

    // Agar tombol back (panah kiri atas) berfungsi
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}