package com.tim8.stokobatku.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.tim8.stokobatku.R;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;
import com.tim8.stokobatku.utils.SessionManager;

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailObatActivity extends AppCompatActivity {

    private ImageView imgFoto;
    private TextView tvKodeObat, tvNamaObat, tvKategori, tvHarga, tvWarningStok;
    private TextView tvStokTersedia, tvStokMinimum, tvTanggalKedaluwarsa, tvKeterangan;
    private MaterialButton btnEdit, btnHapus;
    private ProgressBar progressBar;

    private int idObat = 0;
    private Obat currentObat = null;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_obat);

        sessionManager = new SessionManager(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        imgFoto = findViewById(R.id.imgFoto);
        tvKodeObat = findViewById(R.id.tvKodeObat);
        tvNamaObat = findViewById(R.id.tvNamaObat);
        tvKategori = findViewById(R.id.tvKategori);
        tvHarga = findViewById(R.id.tvHarga);
        tvWarningStok = findViewById(R.id.tvWarningStok);
        tvStokTersedia = findViewById(R.id.tvStokTersedia);
        tvStokMinimum = findViewById(R.id.tvStokMinimum);
        tvTanggalKedaluwarsa = findViewById(R.id.tvTanggalKedaluwarsa);
        tvKeterangan = findViewById(R.id.tvKeterangan);
        btnEdit = findViewById(R.id.btnEdit);
        btnHapus = findViewById(R.id.btnHapus);
        progressBar = findViewById(R.id.progressBar);

        idObat = getIntent().getIntExtra("id_obat", 0);

        if (!sessionManager.isAdmin()) {
            btnEdit.setVisibility(View.GONE);
            btnHapus.setVisibility(View.GONE);
        } else {
            btnEdit.setVisibility(View.VISIBLE);
            btnHapus.setVisibility(View.VISIBLE);
        }

        btnEdit.setOnClickListener(v -> {
            if (currentObat != null) {
                Intent intent = new Intent(DetailObatActivity.this, TambahObatActivity.class);
                intent.putExtra("edit_obat", currentObat);
                startActivity(intent);
            }
        });

        btnHapus.setOnClickListener(v -> showDeleteConfirmation());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (idObat > 0) {
            loadObatDetail();
        }
    }

    private void loadObatDetail() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = ApiClient.getApiService();
        apiService.getObatDetail(idObat).enqueue(new Callback<ApiResponse<Obat>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Obat>> call, @NonNull Response<ApiResponse<Obat>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Obat> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        currentObat = apiResponse.getData();
                        displayObatDetails(currentObat);
                    } else {
                        Toast.makeText(DetailObatActivity.this, "Obat tidak ditemukan", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                } else {
                    Toast.makeText(DetailObatActivity.this, "Gagal memuat detail obat", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Obat>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DetailObatActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayObatDetails(Obat obat) {
        tvKodeObat.setText(obat.getKodeObat() != null ? obat.getKodeObat() : "-");
        tvNamaObat.setText(obat.getNamaObat() != null ? obat.getNamaObat() : "-");
        tvKategori.setText(obat.getNamaKategori() != null ? obat.getNamaKategori() : "-");

        String satuanFormatted = getFormattedSatuan(obat.getSatuan());

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String hargaFormatted = formatRupiah.format(obat.getHarga()) + " / " + satuanFormatted;
        tvHarga.setText(hargaFormatted);

        tvStokTersedia.setText(obat.getStokTersedia() + " " + satuanFormatted);
        tvStokMinimum.setText(obat.getStokMinimum() + " " + satuanFormatted);
        tvTanggalKedaluwarsa.setText(obat.getTanggalKedaluwarsa() != null ? obat.getTanggalKedaluwarsa() : "-");
        tvKeterangan.setText(obat.getKeterangan() != null && !obat.getKeterangan().isEmpty() ? obat.getKeterangan() : "-");

        if (obat.isStokMenipis()) {
            tvWarningStok.setVisibility(View.VISIBLE);
        } else {
            tvWarningStok.setVisibility(View.GONE);
        }

        int sampleDrawable = getSampleDrawableForObat(obat.getNamaObat());
        String fotoUrl = obat.getFotoKemasan();

        if (fotoUrl != null && !fotoUrl.isEmpty()) {
            if (!fotoUrl.startsWith("http")) fotoUrl = ApiClient.BASE_URL + fotoUrl;
            Glide.with(this)
                    .load(fotoUrl)
                    .placeholder(sampleDrawable)
                    .error(sampleDrawable)
                    .into(imgFoto);
        } else {
            imgFoto.setImageResource(sampleDrawable);
        }
    }

    private String getFormattedSatuan(String satuan) {
        if (satuan == null || satuan.trim().isEmpty() || isNumeric(satuan.trim())) {
            return "Unit";
        }
        return satuan.trim();
    }

    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return true;
        return str.matches("\\d+");
    }

    private int getSampleDrawableForObat(String namaObat) {
        if (namaObat == null) return R.drawable.ic_image_placeholder;
        String nameLower = namaObat.toLowerCase();
        if (nameLower.contains("paracetamol")) {
            return R.drawable.img_paracetamol;
        } else if (nameLower.contains("amoxicillin")) {
            return R.drawable.img_amoxicillin;
        } else if (nameLower.contains("vitamin")) {
            return R.drawable.img_vitaminc;
        } else if (nameLower.contains("bodrex") || nameLower.contains("bodrek")) {
            return R.drawable.img_bodrex;
        } else if (nameLower.contains("tolak angin")) {
            return R.drawable.img_tolakangin;
        }
        return R.drawable.ic_image_placeholder;
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Obat")
                .setMessage("Apakah Anda yakin ingin menghapus data obat ini?")
                .setPositiveButton("Hapus", (dialog, which) -> performDelete())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void performDelete() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = ApiClient.getApiService();
        apiService.deleteObat(idObat).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Object>> call, @NonNull Response<ApiResponse<Object>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(DetailObatActivity.this, "Data obat berhasil dihapus", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(DetailObatActivity.this, "Gagal menghapus data obat", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Object>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DetailObatActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
