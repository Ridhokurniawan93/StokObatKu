package com.tim8.stokobatku.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tim8.stokobatku.R;
import com.tim8.stokobatku.adapter.ObatAdapter;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.DashboardSummary;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvTotalJenis, tvTotalStok, tvStokMenipisCount, tvTransaksiCount;
    private TextView tvEmptyStokMenipis, tvEmptyKedaluwarsa;
    private RecyclerView rvStokMenipis, rvKedaluwarsa;
    private ProgressBar progressBar;
    private ObatAdapter adapterStokMenipis, adapterKedaluwarsa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        tvTotalJenis = findViewById(R.id.tvTotalJenis);
        tvTotalStok = findViewById(R.id.tvTotalStok);
        tvStokMenipisCount = findViewById(R.id.tvStokMenipisCount);
        tvTransaksiCount = findViewById(R.id.tvTransaksiCount);
        tvEmptyStokMenipis = findViewById(R.id.tvEmptyStokMenipis);
        tvEmptyKedaluwarsa = findViewById(R.id.tvEmptyKedaluwarsa);
        progressBar = findViewById(R.id.progressBar);

        rvStokMenipis = findViewById(R.id.rvStokMenipis);
        rvKedaluwarsa = findViewById(R.id.rvKedaluwarsa);

        rvStokMenipis.setLayoutManager(new LinearLayoutManager(this));
        rvKedaluwarsa.setLayoutManager(new LinearLayoutManager(this));

        adapterStokMenipis = new ObatAdapter(this, null, obat -> {
            Intent intent = new Intent(DashboardActivity.this, DetailObatActivity.class);
            intent.putExtra("id_obat", obat.getIdObat());
            startActivity(intent);
        });
        rvStokMenipis.setAdapter(adapterStokMenipis);

        adapterKedaluwarsa = new ObatAdapter(this, null, obat -> {
            Intent intent = new Intent(DashboardActivity.this, DetailObatActivity.class);
            intent.putExtra("id_obat", obat.getIdObat());
            startActivity(intent);
        });
        rvKedaluwarsa.setAdapter(adapterKedaluwarsa);

        loadDashboardData();
    }

    private void loadDashboardData() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = ApiClient.getApiService();
        apiService.getDashboardSummary().enqueue(new Callback<ApiResponse<DashboardSummary>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<DashboardSummary>> call, @NonNull Response<ApiResponse<DashboardSummary>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<DashboardSummary> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        DashboardSummary summary = apiResponse.getData();
                        tvTotalJenis.setText(String.valueOf(summary.getTotalJenisObat()));
                        tvTotalStok.setText(String.valueOf(summary.getTotalStokObat()));
                        tvStokMenipisCount.setText(String.valueOf(summary.getJumlahStokMenipis()));
                        tvTransaksiCount.setText(summary.getTotalMasuk() + " / " + summary.getTotalKeluar());

                        if (summary.getListStokMenipis() != null && !summary.getListStokMenipis().isEmpty()) {
                            adapterStokMenipis.setObatList(summary.getListStokMenipis());
                            tvEmptyStokMenipis.setVisibility(View.GONE);
                            rvStokMenipis.setVisibility(View.VISIBLE);
                        } else {
                            tvEmptyStokMenipis.setVisibility(View.VISIBLE);
                            rvStokMenipis.setVisibility(View.GONE);
                        }

                        if (summary.getListKedaluwarsa() != null && !summary.getListKedaluwarsa().isEmpty()) {
                            adapterKedaluwarsa.setObatList(summary.getListKedaluwarsa());
                            tvEmptyKedaluwarsa.setVisibility(View.GONE);
                            rvKedaluwarsa.setVisibility(View.VISIBLE);
                        } else {
                            tvEmptyKedaluwarsa.setVisibility(View.VISIBLE);
                            rvKedaluwarsa.setVisibility(View.GONE);
                        }
                    } else {
                        Toast.makeText(DashboardActivity.this, apiResponse.getMessage() != null ? apiResponse.getMessage() : "Gagal memuat dashboard", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(DashboardActivity.this, "Gagal mengambil data dari server", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<DashboardSummary>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DashboardActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
