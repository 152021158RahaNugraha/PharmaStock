package com.kelompok.pharmastock.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.kelompok.pharmastock.R;
import com.kelompok.pharmastock.api.ApiClient;
import com.kelompok.pharmastock.api.ApiInterface;
import com.kelompok.pharmastock.model.NewsResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsActivity extends AppCompatActivity {

    private ListView lvNews;
    private List<String> titles = new ArrayList<>();
    private List<NewsResponse.Article> articles = new ArrayList<>();

    // API Key (Saya pinjamkan key cadangan, jika limit buat baru di newsapi.org)
    private static final String API_KEY = "8b9201e5ca1547ba8d0a0a3044bc835f";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);

        lvNews = findViewById(R.id.lvNews);

        // Ambil data saat halaman dibuka
        loadNews();

        // Saat item diklik -> Buka Browser
        lvNews.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Ambil URL berita
                String url = articles.get(position).getUrl();
                // Buka Chrome/Browser
                Intent i = new Intent(Intent.ACTION_VIEW);
                i.setData(Uri.parse(url));
                startActivity(i);
            }
        });
    }

    private void loadNews() {
        Toast.makeText(this, "Connecting to US News...", Toast.LENGTH_SHORT).show();

        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        // Panggil endpoint getHealthNews yang sudah diset ke 'us'
        Call<NewsResponse> call = apiInterface.getHealthNews(API_KEY);

        call.enqueue(new Callback<NewsResponse>() {
            @Override
            public void onResponse(Call<NewsResponse> call, Response<NewsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    articles = response.body().getArticles();

                    if (articles.isEmpty()) {
                        Toast.makeText(NewsActivity.this, "Tidak ada berita ditemukan.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Ambil Judulnya saja untuk list
                    titles.clear();
                    for (NewsResponse.Article a : articles) {
                        titles.add(a.getTitle());
                    }

                    // Tampilkan di ListView
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            NewsActivity.this,
                            android.R.layout.simple_list_item_1,
                            titles
                    );
                    lvNews.setAdapter(adapter);
                } else {
                    Toast.makeText(NewsActivity.this, "Gagal mengambil berita. Kode: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<NewsResponse> call, Throwable t) {
                Toast.makeText(NewsActivity.this, "Error Koneksi: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}