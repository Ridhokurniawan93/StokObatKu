package com.tim8.stokobatku.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tim8.stokobatku.R;
import com.tim8.stokobatku.adapter.ObatAdapter;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.Kategori;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;
import com.tim8.stokobatku.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ObatActivity extends AppCompatActivity {

    private EditText etSearch;
    private Spinner spinnerKategoriFilter;
    private RecyclerView rvObat;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private TextView chipFilterSemua, chipFilterMenipis, chipFilterHabis, chipFilterKedaluwarsa;

    private ObatAdapter obatAdapter;
    private final List<Kategori> kategoriList = new ArrayList<>();
    private final List<Obat> masterObatList = new ArrayList<>();
    private Integer selectedKategoriId = null;
    private String currentStockStatusFilter = "ALL"; // ALL, MENIPIS, HABIS, ED
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_obat);

        sessionManager = new SessionManager(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etSearch = findViewById(R.id.etSearch);
        spinnerKategoriFilter = findViewById(R.id.spinnerKategoriFilter);
        rvObat = findViewById(R.id.rvObat);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        chipFilterSemua = findViewById(R.id.chipFilterSemua);
        chipFilterMenipis = findViewById(R.id.chipFilterMenipis);
        chipFilterHabis = findViewById(R.id.chipFilterHabis);
        chipFilterKedaluwarsa = findViewById(R.id.chipFilterKedaluwarsa);

        FloatingActionButton fabAddObat = findViewById(R.id.fabAddObat);

        if (!sessionManager.isAdmin()) {
            fabAddObat.setVisibility(View.GONE);
        } else {
            fabAddObat.setVisibility(View.VISIBLE);
            fabAddObat.setOnClickListener(v -> {
                Intent intent = new Intent(ObatActivity.this, TambahObatActivity.class);
                startActivity(intent);
            });
        }

        rvObat.setLayoutManager(new LinearLayoutManager(this));
        obatAdapter = new ObatAdapter(this, null, obat -> {
            Intent intent = new Intent(ObatActivity.this, DetailObatActivity.class);
            intent.putExtra("id_obat", obat.getIdObat());
            startActivity(intent);
        });
        rvObat.setAdapter(obatAdapter);

        // Click listeners for quick stock status filter chips
        chipFilterSemua.setOnClickListener(v -> {
            currentStockStatusFilter = "ALL";
            applyCurrentFilters();
        });

        chipFilterMenipis.setOnClickListener(v -> {
            currentStockStatusFilter = "MENIPIS";
            applyCurrentFilters();
        });

        chipFilterHabis.setOnClickListener(v -> {
            currentStockStatusFilter = "HABIS";
            applyCurrentFilters();
        });

        chipFilterKedaluwarsa.setOnClickListener(v -> {
            currentStockStatusFilter = "ED";
            applyCurrentFilters();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyCurrentFilters();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        loadKategoriFilter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObatList();
    }

    private void loadKategoriFilter() {
        ApiService apiService = ApiClient.getApiService();
        apiService.getKategoriList().enqueue(new Callback<ApiResponse<List<Kategori>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Kategori>>> call, @NonNull Response<ApiResponse<List<Kategori>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    kategoriList.clear();

                    Kategori allKategori = new Kategori(0, "Semua Kategori", "");
                    kategoriList.add(allKategori);
                    kategoriList.addAll(response.body().getData());

                    ArrayAdapter<Kategori> adapter = new ArrayAdapter<>(ObatActivity.this, android.R.layout.simple_spinner_item, kategoriList);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerKategoriFilter.setAdapter(adapter);

                    spinnerKategoriFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            Kategori selected = kategoriList.get(position);
                            selectedKategoriId = selected.getIdKategori() == 0 ? null : selected.getIdKategori();
                            loadObatList();
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {}
                    });
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Kategori>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadObatList() {
        progressBar.setVisibility(View.VISIBLE);

        ApiService apiService = ApiClient.getApiService();
        apiService.getObatList(selectedKategoriId, null).enqueue(new Callback<ApiResponse<List<Obat>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Obat>>> call, @NonNull Response<ApiResponse<List<Obat>>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    masterObatList.clear();
                    masterObatList.addAll(response.body().getData());
                    applyCurrentFilters();
                } else {
                    tvEmpty.setVisibility(View.VISIBLE);
                    rvObat.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Obat>>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ObatActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyCurrentFilters() {
        String searchQuery = etSearch.getText() != null ? etSearch.getText().toString().trim().toLowerCase() : "";
        List<Obat> filteredList = new ArrayList<>();

        for (Obat obat : masterObatList) {
            // Check Search Query
            boolean matchesSearch = searchQuery.isEmpty() ||
                    (obat.getNamaObat() != null && obat.getNamaObat().toLowerCase().contains(searchQuery)) ||
                    (obat.getKodeObat() != null && obat.getKodeObat().toLowerCase().contains(searchQuery));

            if (!matchesSearch) continue;

            // Check Stock Status Filter
            if ("MENIPIS".equals(currentStockStatusFilter)) {
                if (!obat.isStokMenipis()) continue;
            } else if ("HABIS".equals(currentStockStatusFilter)) {
                if (obat.getStokTersedia() > 0) continue;
            } else if ("ED".equals(currentStockStatusFilter)) {
                if (obat.getTanggalKedaluwarsa() == null || obat.getTanggalKedaluwarsa().isEmpty()) continue;
            }

            filteredList.add(obat);
        }

        obatAdapter.setObatList(filteredList);

        if (filteredList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvObat.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvObat.setVisibility(View.VISIBLE);
        }
    }
}
