package com.tim8.stokobatku.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.tim8.stokobatku.R;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.model.Transaksi;
import com.tim8.stokobatku.model.User;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;
import com.tim8.stokobatku.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TransaksiActivity extends AppCompatActivity {

    private RadioGroup rgJenisTransaksi;
    private RadioButton rbStokMasuk;
    private Spinner spinnerObat;
    private TextView tvCurrentStok;
    private TextInputEditText etJumlah, etKeterangan;
    private MaterialButton btnSimpanTransaksi;
    private ProgressBar progressBar;

    private final List<Obat> obatList = new ArrayList<>();
    private SessionManager sessionManager;
    private Obat selectedObat = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaksi);

        sessionManager = new SessionManager(this);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        rgJenisTransaksi = findViewById(R.id.rgJenisTransaksi);
        rbStokMasuk = findViewById(R.id.rbStokMasuk);
        spinnerObat = findViewById(R.id.spinnerObat);
        tvCurrentStok = findViewById(R.id.tvCurrentStok);
        etJumlah = findViewById(R.id.etJumlah);
        etKeterangan = findViewById(R.id.etKeterangan);
        btnSimpanTransaksi = findViewById(R.id.btnSimpanTransaksi);
        progressBar = findViewById(R.id.progressBar);

        btnSimpanTransaksi.setOnClickListener(v -> saveTransaksi());

        loadObatSpinnerData();
    }

    private void loadObatSpinnerData() {
        progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = ApiClient.getApiService();
        apiService.getObatList(null, null).enqueue(new Callback<ApiResponse<List<Obat>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Obat>>> call, @NonNull Response<ApiResponse<List<Obat>>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    obatList.clear();
                    obatList.addAll(response.body().getData());

                    ArrayAdapter<Obat> adapter = new ArrayAdapter<>(TransaksiActivity.this, android.R.layout.simple_spinner_item, obatList);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerObat.setAdapter(adapter);

                    spinnerObat.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            selectedObat = obatList.get(position);
                            updateCurrentStokText();
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {}
                    });
                } else {
                    Toast.makeText(TransaksiActivity.this, "Gagal mengambil daftar obat", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Obat>>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(TransaksiActivity.this, "Koneksi gagal: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateCurrentStokText() {
        if (selectedObat != null) {
            String stokInfo = "Stok Saat Ini: " + selectedObat.getStokTersedia() + " " + (selectedObat.getSatuan() != null ? selectedObat.getSatuan() : "");
            tvCurrentStok.setText(stokInfo);
        } else {
            tvCurrentStok.setText("");
        }
    }

    private void saveTransaksi() {
        if (selectedObat == null) {
            Toast.makeText(this, "Pilih obat terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        String jumlahStr = etJumlah.getText() != null ? etJumlah.getText().toString().trim() : "";
        String keterangan = etKeterangan.getText() != null ? etKeterangan.getText().toString().trim() : "";

        if (TextUtils.isEmpty(jumlahStr)) {
            etJumlah.setError("Jumlah transaksi wajib diisi");
            return;
        }

        int jumlah = Integer.parseInt(jumlahStr);
        if (jumlah <= 0) {
            etJumlah.setError("Jumlah transaksi harus lebih dari 0");
            return;
        }

        String jenisTransaksi = rbStokMasuk.isChecked() ? "masuk" : "keluar";

        if ("keluar".equalsIgnoreCase(jenisTransaksi) && jumlah > selectedObat.getStokTersedia()) {
            etJumlah.setError("Jumlah stok keluar melebihi stok yang tersedia (" + selectedObat.getStokTersedia() + ")");
            return;
        }

        User user = sessionManager.getUserDetails();
        int idUser = user != null ? user.getIdUser() : 1;

        setLoading(true);
        ApiService apiService = ApiClient.getApiService();
        apiService.createTransaksi(selectedObat.getIdObat(), idUser, jenisTransaksi, jumlah, keterangan)
                .enqueue(new Callback<ApiResponse<Transaksi>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Transaksi>> call, @NonNull Response<ApiResponse<Transaksi>> response) {
                        setLoading(false);
                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(TransaksiActivity.this, "Transaksi stok berhasil disimpan!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            String msg = (response.body() != null && response.body().getMessage() != null) ? response.body().getMessage() : "Gagal menyimpan transaksi";
                            Toast.makeText(TransaksiActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Transaksi>> call, @NonNull Throwable t) {
                        setLoading(false);
                        Toast.makeText(TransaksiActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSimpanTransaksi.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSimpanTransaksi.setEnabled(true);
        }
    }
}
