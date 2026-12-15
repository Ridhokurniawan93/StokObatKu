package com.tim8.stokobatku.activity;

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
import com.tim8.stokobatku.adapter.TransaksiAdapter;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.Transaksi;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RiwayatTransaksiActivity extends AppCompatActivity {

    private RecyclerView rvTransaksi;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private TransaksiAdapter transaksiAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat_transaksi);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        rvTransaksi = findViewById(R.id.rvTransaksi);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        rvTransaksi.setLayoutManager(new LinearLayoutManager(this));
        transaksiAdapter = new TransaksiAdapter(this, null);
        rvTransaksi.setAdapter(transaksiAdapter);

        loadRiwayatTransaksi();
    }

    private void loadRiwayatTransaksi() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = ApiClient.getApiService();
        apiService.getTransaksiList().enqueue(new Callback<ApiResponse<List<Transaksi>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Transaksi>>> call, @NonNull Response<ApiResponse<List<Transaksi>>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Transaksi>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        List<Transaksi> list = apiResponse.getData();
                        transaksiAdapter.setTransaksiList(list);

                        if (list.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            rvTransaksi.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            rvTransaksi.setVisibility(View.VISIBLE);
                        }
                    } else {
                        tvEmpty.setVisibility(View.VISIBLE);
                        rvTransaksi.setVisibility(View.GONE);
                    }
                } else {
                    Toast.makeText(RiwayatTransaksiActivity.this, "Gagal mengambil data riwayat", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Transaksi>>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(RiwayatTransaksiActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
