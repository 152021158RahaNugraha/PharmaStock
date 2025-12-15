package com.kelompok.pharmastock.activity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.app.ProgressDialog;

import androidx.appcompat.app.AppCompatActivity;

import com.kelompok.pharmastock.R;
import com.kelompok.pharmastock.api.ApiClient;
import com.kelompok.pharmastock.api.ApiInterface;
import com.kelompok.pharmastock.api.SessionManager;
import com.kelompok.pharmastock.model.MedicineResponse;
import com.kelompok.pharmastock.model.SimpleResponse;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InputRequestActivity extends AppCompatActivity {

    // Deklarasi Komponen UI
    private AutoCompleteTextView actNamaObat;
    private EditText etQty, etHarga;
    private TextView tvTotal, tvGrandTotal, tvEmptyCart;
    private Button btnSubmit, btnAdd, btnCancelEdit;
    private LinearLayout llCartContainer;

    // Variabel Penampung Data
    private List<String> daftarNamaObat = new ArrayList<>();
    private List<MedicineResponse.MedicineItem> listObatLengkap = new ArrayList<>();
    
    // Keranjang Belanja
    private ArrayList<CartItem> cartList = new ArrayList<>();
    private double grandTotalValue = 0;

    // Mode Edit
    private boolean isEditMode = false;
    private int editPosition = -1;

    // Inner Class untuk Item Keranjang
    private static class CartItem {
        String namaObat;
        int qty;
        double hargaSatuan;
        double subtotal;

        public CartItem(String namaObat, int qty, double hargaSatuan) {
            this.namaObat = namaObat;
            this.qty = qty;
            this.hargaSatuan = hargaSatuan;
            this.subtotal = qty * hargaSatuan;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_input_request);

        // 1. Inisialisasi View
        actNamaObat = findViewById(R.id.actNamaObat);
        etQty = findViewById(R.id.etQty);
        etHarga = findViewById(R.id.etHarga);
        tvTotal = findViewById(R.id.tvTotal);
        tvGrandTotal = findViewById(R.id.tvGrandTotal);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnAdd = findViewById(R.id.btnAdd);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        llCartContainer = findViewById(R.id.llCartContainer);

        // Kunci kolom harga
        etHarga.setEnabled(false);

        // Ambil data obat
        loadDataObat();

        // 2. LISTENER: Saat Nama Obat Dipilih
        actNamaObat.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String namaTerpilih = (String) parent.getItemAtPosition(position);
                isiHargaOtomatis(namaTerpilih);
                hitungSubTotal();
            }
        });

        // 3. LISTENER: Saat Kolom Qty Diketik
        etQty.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hitungSubTotal();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 4. Tombol Tambah/Update
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prosesInputItem();
            }
        });
        
        // Tombol Batal Edit
        btnCancelEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        // 5. Tombol Submit (Kirim Semua)
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                konfirmasiKirim();
            }
        });
    }

    private void hitungSubTotal() {
        String strQty = etQty.getText().toString();
        String strHarga = etHarga.getText().toString();

        if (!TextUtils.isEmpty(strQty) && !TextUtils.isEmpty(strHarga)) {
            try {
                int qty = Integer.parseInt(strQty);
                double harga = Double.parseDouble(strHarga);
                double total = qty * harga;

                Locale localeID = new Locale("in", "ID");
                NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
                tvTotal.setText("Subtotal: " + formatRupiah.format(total));

            } catch (NumberFormatException e) {
                tvTotal.setText("Subtotal: Rp 0");
            }
        } else {
            tvTotal.setText("Subtotal: Rp 0");
        }
    }
    
    private void updateGrandTotal() {
        grandTotalValue = 0;
        for (CartItem item : cartList) {
            grandTotalValue += item.subtotal;
        }
        
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        tvGrandTotal.setText("Total Akhir: " + formatRupiah.format(grandTotalValue));
        
        // Update visibility
        if (cartList.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            btnSubmit.setEnabled(false);
            btnSubmit.setText("KIRIM SEMUA REQUEST");
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            btnSubmit.setEnabled(true);
            btnSubmit.setText("KIRIM REQUEST (" + cartList.size() + " Item)");
        }
    }
    
    // Refresh tampilan list container secara penuh
    private void refreshCartView() {
        llCartContainer.removeAllViews();
        if (cartList.isEmpty()) {
            llCartContainer.addView(tvEmptyCart);
            tvEmptyCart.setVisibility(View.VISIBLE);
        } else {
            for (int i = 0; i < cartList.size(); i++) {
                tambahViewItem(cartList.get(i), i);
            }
        }
        updateGrandTotal();
    }

    private void prosesInputItem() {
        String nama = actNamaObat.getText().toString().trim();
        String strQty = etQty.getText().toString().trim();
        String strHarga = etHarga.getText().toString().trim();

        if (TextUtils.isEmpty(nama) || TextUtils.isEmpty(strQty) || TextUtils.isEmpty(strHarga)) {
            Toast.makeText(this, "Lengkapi data item!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (strHarga.equals("0") || strHarga.isEmpty()) {
            Toast.makeText(this, "Pilih obat yang valid dari daftar!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            int qty = Integer.parseInt(strQty);
            double harga = Double.parseDouble(strHarga);
            
            if (qty <= 0) {
                Toast.makeText(this, "Jumlah harus lebih dari 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validasi sukses, buat object
            CartItem itemBaru = new CartItem(nama, qty, harga);
            
            if (isEditMode && editPosition != -1) {
                // Update item yang ada
                cartList.set(editPosition, itemBaru);
                Toast.makeText(this, "Item diperbarui", Toast.LENGTH_SHORT).show();
            } else {
                // Tambah item baru
                cartList.add(itemBaru);
            }
            
            // Refresh UI
            refreshCartView();
            resetForm();
            
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Format angka salah", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void editItem(CartItem item, int position) {
        // Isi form dengan data item
        actNamaObat.setText(item.namaObat);
        etQty.setText(String.valueOf(item.qty));
        isiHargaOtomatis(item.namaObat); // Pastikan harga terisi
        
        // Ubah mode ke Edit
        isEditMode = true;
        editPosition = position;
        
        // Update UI tombol
        btnAdd.setText("SIMPAN PERUBAHAN");
        btnCancelEdit.setVisibility(View.VISIBLE);
        actNamaObat.setEnabled(false); // Tidak boleh ganti nama obat saat edit (opsional, tapi lebih aman)
        
        // Scroll ke atas
        actNamaObat.requestFocus();
    }
    
    private void resetForm() {
        actNamaObat.setText("");
        etQty.setText("");
        etHarga.setText("");
        tvTotal.setText("Subtotal: Rp 0");
        
        isEditMode = false;
        editPosition = -1;
        
        btnAdd.setText("+ TAMBAH KE KERANJANG");
        btnCancelEdit.setVisibility(View.GONE);
        actNamaObat.setEnabled(true);
        actNamaObat.requestFocus();
    }

    private void tambahViewItem(final CartItem item, final int position) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View itemView = inflater.inflate(R.layout.item_cart_request, llCartContainer, false);
        
        TextView tvNama = itemView.findViewById(R.id.tvItemName);
        TextView tvDetail = itemView.findViewById(R.id.tvItemDetails);
        View btnDelete = itemView.findViewById(R.id.btnDelete);
        
        tvNama.setText(item.namaObat);
        
        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        String detailText = item.qty + " x " + formatRupiah.format(item.hargaSatuan) + " = " + formatRupiah.format(item.subtotal);
        tvDetail.setText(detailText);
        
        // Klik pada kartu untuk edit
        itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editItem(item, position);
            }
        });
        
        // Listener Hapus
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Jika sedang edit item ini, batalkan edit dulu
                if (isEditMode && editPosition == position) {
                    resetForm();
                }
                cartList.remove(item);
                refreshCartView(); // Re-render semua agar indeks posisi update
            }
        });
        
        llCartContainer.addView(itemView);
    }

    private void loadDataObat() {
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Call<MedicineResponse> call = apiInterface.getMedicines();

        call.enqueue(new Callback<MedicineResponse>() {
            @Override
            public void onResponse(Call<MedicineResponse> call, Response<MedicineResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listObatLengkap = response.body().getMedicines();
                    daftarNamaObat.clear();
                    for (MedicineResponse.MedicineItem item : listObatLengkap) {
                        daftarNamaObat.add(item.getMedicineName());
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            InputRequestActivity.this,
                            android.R.layout.simple_dropdown_item_1line,
                            daftarNamaObat
                    );
                    actNamaObat.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<MedicineResponse> call, Throwable t) {
                Toast.makeText(InputRequestActivity.this, "Gagal memuat data obat", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void isiHargaOtomatis(String namaObat) {
        for (MedicineResponse.MedicineItem item : listObatLengkap) {
            if (item.getMedicineName().equals(namaObat)) {
                etHarga.setText(item.getPrice());
                return;
            }
        }
    }
    
    private void konfirmasiKirim() {
        new AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pengiriman")
            .setMessage("Anda akan mengirim " + cartList.size() + " item permintaan obat. Lanjutkan?")
            .setPositiveButton("Ya, Kirim", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    kirimSemuaData();
                }
            })
            .setNegativeButton("Batal", null)
            .show();
    }

    // Variabel counter
    private int processedCount = 0;
    private List<CartItem> failedItems = new ArrayList<>();

    private void kirimSemuaData() {
        if (cartList.isEmpty()) return;

        final ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Mengirim permintaan 0/" + cartList.size() + "...");
        pd.setCancelable(false);
        pd.show();
        
        processedCount = 0;
        failedItems.clear(); // Reset list gagal
        
        String userId = SessionManager.loggedInUserId;
        ApiInterface apiInterface = ApiClient.getClient().create(ApiInterface.class);

        // Loop kirim request
        // PENTING: Kita copy list agar aman saat iterasi
        final List<CartItem> itemsToSend = new ArrayList<>(cartList);
        
        for (final CartItem item : itemsToSend) {
            Call<SimpleResponse> call = apiInterface.createRequest(
                    userId, 
                    item.namaObat, 
                    String.valueOf(item.qty), 
                    String.valueOf((int)item.hargaSatuan)
            );

            call.enqueue(new Callback<SimpleResponse>() {
                @Override
                public void onResponse(Call<SimpleResponse> call, Response<SimpleResponse> response) {
                    boolean success = response.isSuccessful() && response.body() != null && response.body().isStatus();
                    handleResult(item, success, pd, itemsToSend.size());
                }

                @Override
                public void onFailure(Call<SimpleResponse> call, Throwable t) {
                    handleResult(item, false, pd, itemsToSend.size());
                }
            });
        }
    }
    
    private synchronized void handleResult(CartItem item, boolean success, ProgressDialog pd, int totalItems) {
        processedCount++;
        
        if (!success) {
            failedItems.add(item); // Catat yang gagal
        }
        
        pd.setMessage("Mengirim permintaan " + processedCount + "/" + totalItems + "...");
        
        if (processedCount == totalItems) {
            pd.dismiss();
            
            // Update cartList hanya menyisakan yang gagal
            cartList.clear();
            cartList.addAll(failedItems);
            refreshCartView();
            
            int successCount = totalItems - failedItems.size();
            String pesan;
            
            if (failedItems.isEmpty()) {
                pesan = "Semua request (" + successCount + " item) BERHASIL dikirim!";
                new AlertDialog.Builder(this)
                    .setTitle("Sukses")
                    .setMessage(pesan)
                    .setPositiveButton("Tutup", (d, w) -> finish()) // Tutup jika semua sukses
                    .show();
            } else {
                pesan = "Berhasil: " + successCount + "\nGagal: " + failedItems.size() + "\n\nItem yang gagal masih ada di keranjang. Silakan coba kirim ulang.";
                new AlertDialog.Builder(this)
                    .setTitle("Laporan Pengiriman")
                    .setMessage(pesan)
                    .setPositiveButton("OK", null)
                    .show();
            }
        }
    }
}