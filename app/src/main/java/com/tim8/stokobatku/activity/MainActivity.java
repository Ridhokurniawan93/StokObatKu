package com.tim8.stokobatku.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.tim8.stokobatku.R;
import com.tim8.stokobatku.adapter.ObatAdapter;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.DashboardSummary;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.model.User;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;
import com.tim8.stokobatku.utils.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private TextView tvWelcomeUser, tvRoleSubtitle, tvUserInitials;
    private TextView tvTotalJenis, tvTotalStok, tvStokMenipisCount, tvKedaluwarsaCount;
    private MaterialButton btnAdminAddObat, btnPetugasStokMasuk, btnPetugasStokKeluar;
    private LinearLayout layoutPetugasActions;
    private EditText etHomeSearch;
    private RecyclerView rvHomeObat;
    private ProgressBar progressBar;
    private ObatAdapter obatAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvRoleSubtitle = findViewById(R.id.tvRoleSubtitle);
        tvUserInitials = findViewById(R.id.tvUserInitials);

        tvTotalJenis = findViewById(R.id.tvTotalJenis);
        tvTotalStok = findViewById(R.id.tvTotalStok);
        tvStokMenipisCount = findViewById(R.id.tvStokMenipisCount);
        tvKedaluwarsaCount = findViewById(R.id.tvKedaluwarsaCount);

        btnAdminAddObat = findViewById(R.id.btnAdminAddObat);
        layoutPetugasActions = findViewById(R.id.layoutPetugasActions);
        btnPetugasStokMasuk = findViewById(R.id.btnPetugasStokMasuk);
        btnPetugasStokKeluar = findViewById(R.id.btnPetugasStokKeluar);

        etHomeSearch = findViewById(R.id.etHomeSearch);
        rvHomeObat = findViewById(R.id.rvHomeObat);
        progressBar = findViewById(R.id.progressBar);

        TextView btnLihatSemuaObat = findViewById(R.id.btnLihatSemuaObat);
        ImageView btnNotification = findViewById(R.id.btnNotification);

        // Navigation Bar Tabs
        LinearLayout navObat = findViewById(R.id.navObat);
        LinearLayout navTransaksi = findViewById(R.id.navTransaksi);
        LinearLayout navRiwayat = findViewById(R.id.navRiwayat);
        LinearLayout navProfil = findViewById(R.id.navProfil);

        User user = sessionManager.getUserDetails();
        if (user != null) {
            tvWelcomeUser.setText("Halo, " + user.getNamaLengkap());
            tvUserInitials.setText(getInitials(user.getNamaLengkap()));
        }

        // Tampilan khusus Role Admin vs Petugas (Sesuai Desain Stitch)
        if (sessionManager.isAdmin()) {
            tvRoleSubtitle.setText("Admin Apotek");
            btnAdminAddObat.setVisibility(View.VISIBLE);
            layoutPetugasActions.setVisibility(View.GONE);

            btnAdminAddObat.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TambahObatActivity.class)));
        } else {
            tvRoleSubtitle.setText("Petugas Apotek");
            btnAdminAddObat.setVisibility(View.GONE);
            layoutPetugasActions.setVisibility(View.VISIBLE);

            btnPetugasStokMasuk.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TransaksiActivity.class)));
            btnPetugasStokKeluar.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TransaksiActivity.class)));
        }

        rvHomeObat.setLayoutManager(new LinearLayoutManager(this));
        obatAdapter = new ObatAdapter(this, null, obat -> {
            Intent intent = new Intent(MainActivity.this, DetailObatActivity.class);
            intent.putExtra("id_obat", obat.getIdObat());
            startActivity(intent);
        });
        rvHomeObat.setAdapter(obatAdapter);

        btnLihatSemuaObat.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ObatActivity.class)));
        btnNotification.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, DashboardActivity.class)));

        // Bottom Navigation Listeners
        navObat.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ObatActivity.class)));
        navTransaksi.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, TransaksiActivity.class)));
        navRiwayat.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, RiwayatTransaksiActivity.class)));
        navProfil.setOnClickListener(v -> performLogout());

        etHomeSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadObatData(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadDashboardStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardStats();
        loadObatData(etHomeSearch.getText() != null ? etHomeSearch.getText().toString().trim() : null);
    }

    private void loadDashboardStats() {
        ApiService apiService = ApiClient.getApiService();
        apiService.getDashboardSummary().enqueue(new Callback<ApiResponse<DashboardSummary>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<DashboardSummary>> call, @NonNull Response<ApiResponse<DashboardSummary>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    DashboardSummary summary = response.body().getData();
                    tvTotalJenis.setText(String.valueOf(summary.getTotalJenisObat()));
                    tvTotalStok.setText(String.format("%,d", summary.getTotalStokObat()).replace(',', '.'));
                    tvStokMenipisCount.setText(String.valueOf(summary.getJumlahStokMenipis()));
                    int expCount = summary.getListKedaluwarsa() != null ? summary.getListKedaluwarsa().size() : 0;
                    tvKedaluwarsaCount.setText(String.valueOf(expCount));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<DashboardSummary>> call, @NonNull Throwable t) {}
        });
    }

    private void loadObatData(String search) {
        if (progressBar != null) progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = ApiClient.getApiService();
        apiService.getObatList(null, search).enqueue(new Callback<ApiResponse<List<Obat>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Obat>>> call, @NonNull Response<ApiResponse<List<Obat>>> response) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    obatAdapter.setObatList(response.body().getData());
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Obat>>> call, @NonNull Throwable t) {
                if (progressBar != null) progressBar.setVisibility(View.GONE);
            }
        });
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "AP";
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
        }
        return name.substring(0, Math.min(2, name.length())).toUpperCase();
    }

    private void performLogout() {
        sessionManager.logout();
        Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
    }
}
