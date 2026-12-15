package com.tim8.stokobatku.activity;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.tim8.stokobatku.R;
import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.Kategori;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.network.ApiClient;
import com.tim8.stokobatku.network.ApiService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TambahObatActivity extends AppCompatActivity {

    private TextInputEditText etKodeObat, etNamaObat, etSatuan, etHarga, etStokTersedia, etStokMinimum, etTanggalKedaluwarsa, etKeterangan;
    private Spinner spinnerKategori;
    private ImageView imgFotoPreview;
    private MaterialButton btnKamera, btnGaleri, btnSimpan;
    private ProgressBar progressBar;
    private TextView tvTitle;

    private final List<Kategori> kategoriList = new ArrayList<>();
    private Uri selectedImageUri = null;
    private Uri cameraImageUri = null;
    private File tempCameraFile = null;
    private boolean isEditMode = false;
    private Obat editObat = null;

    // Gallery Picker Launcher
    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    tempCameraFile = null;
                    cameraImageUri = null;
                    if (selectedImageUri != null) {
                        imgFotoPreview.setImageURI(selectedImageUri);
                    }
                }
            }
    );

    // Camera Capture Launcher
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    if (cameraImageUri != null) {
                        imgFotoPreview.setImageURI(cameraImageUri);
                        selectedImageUri = null;
                    }
                }
            }
    );

    // Camera Permission Launcher
    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchCameraIntent();
                } else {
                    Toast.makeText(this, "Izin kamera ditolak. Berikan izin di Pengaturan untuk memotret.", Toast.LENGTH_LONG).show();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_obat);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        tvTitle = findViewById(R.id.tvTitle);
        etKodeObat = findViewById(R.id.etKodeObat);
        etNamaObat = findViewById(R.id.etNamaObat);
        spinnerKategori = findViewById(R.id.spinnerKategori);
        etSatuan = findViewById(R.id.etSatuan);
        etHarga = findViewById(R.id.etHarga);
        etStokTersedia = findViewById(R.id.etStokTersedia);
        etStokMinimum = findViewById(R.id.etStokMinimum);
        etTanggalKedaluwarsa = findViewById(R.id.etTanggalKedaluwarsa);
        etKeterangan = findViewById(R.id.etKeterangan);
        imgFotoPreview = findViewById(R.id.imgFotoPreview);
        btnKamera = findViewById(R.id.btnKamera);
        btnGaleri = findViewById(R.id.btnGaleri);
        btnSimpan = findViewById(R.id.btnSimpan);
        progressBar = findViewById(R.id.progressBar);

        if (getIntent().hasExtra("edit_obat")) {
            isEditMode = true;
            editObat = (Obat) getIntent().getSerializableExtra("edit_obat");
            tvTitle.setText("Edit Data Obat");
            btnSimpan.setText("Update Data Obat");
        }

        etTanggalKedaluwarsa.setOnClickListener(v -> showDatePicker());
        btnKamera.setOnClickListener(v -> checkCameraPermissionAndOpen());
        btnGaleri.setOnClickListener(v -> openGallery());
        btnSimpan.setOnClickListener(v -> saveObat());

        loadKategoriData();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, selectedYear, selectedMonth, selectedDay) -> {
            String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
            etTanggalKedaluwarsa.setText(date);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCameraIntent();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCameraIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            tempCameraFile = createCameraImageFile();
            if (tempCameraFile != null) {
                cameraImageUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".fileprovider",
                        tempCameraFile
                );
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, cameraImageUri);
                takePictureIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                cameraLauncher.launch(takePictureIntent);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka kamera: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private File createCameraImageFile() {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "JPEG_" + timeStamp + "_";
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            return File.createTempFile(imageFileName, ".jpg", storageDir);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void loadKategoriData() {
        ApiService apiService = ApiClient.getApiService();
        apiService.getKategoriList().enqueue(new Callback<ApiResponse<List<Kategori>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Kategori>>> call, @NonNull Response<ApiResponse<List<Kategori>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    kategoriList.clear();
                    kategoriList.addAll(response.body().getData());

                    ArrayAdapter<Kategori> adapter = new ArrayAdapter<>(TambahObatActivity.this, android.R.layout.simple_spinner_item, kategoriList);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerKategori.setAdapter(adapter);

                    if (isEditMode && editObat != null) {
                        populateEditFields();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Kategori>>> call, @NonNull Throwable t) {}
        });
    }

    private void populateEditFields() {
        if (editObat == null) return;
        etKodeObat.setText(editObat.getKodeObat());
        etNamaObat.setText(editObat.getNamaObat());
        etSatuan.setText(editObat.getSatuan());
        etHarga.setText(String.valueOf(editObat.getHarga()));
        etStokTersedia.setText(String.valueOf(editObat.getStokTersedia()));
        etStokMinimum.setText(String.valueOf(editObat.getStokMinimum()));
        etTanggalKedaluwarsa.setText(editObat.getTanggalKedaluwarsa());
        etKeterangan.setText(editObat.getKeterangan());

        for (int i = 0; i < kategoriList.size(); i++) {
            if (kategoriList.get(i).getIdKategori() == editObat.getIdKategori()) {
                spinnerKategori.setSelection(i);
                break;
            }
        }

        if (editObat.getFotoKemasan() != null && !editObat.getFotoKemasan().isEmpty()) {
            String fotoUrl = editObat.getFotoKemasan();
            if (!fotoUrl.startsWith("http")) fotoUrl = ApiClient.BASE_URL + fotoUrl;
            Glide.with(this).load(fotoUrl).placeholder(R.drawable.ic_image_placeholder).into(imgFotoPreview);
        }
    }

    private void saveObat() {
        String kode = etKodeObat.getText() != null ? etKodeObat.getText().toString().trim() : "";
        String nama = etNamaObat.getText() != null ? etNamaObat.getText().toString().trim() : "";
        String satuan = etSatuan.getText() != null ? etSatuan.getText().toString().trim() : "";
        String hargaStr = etHarga.getText() != null ? etHarga.getText().toString().trim() : "";
        String stokStr = etStokTersedia.getText() != null ? etStokTersedia.getText().toString().trim() : "";
        String minStr = etStokMinimum.getText() != null ? etStokMinimum.getText().toString().trim() : "";
        String tglExp = etTanggalKedaluwarsa.getText() != null ? etTanggalKedaluwarsa.getText().toString().trim() : "";
        String ket = etKeterangan.getText() != null ? etKeterangan.getText().toString().trim() : "";

        // Validasi Input
        if (TextUtils.isEmpty(kode)) { etKodeObat.setError("Kode obat wajib diisi"); return; }
        if (TextUtils.isEmpty(nama)) { etNamaObat.setError("Nama obat wajib diisi"); return; }
        if (spinnerKategori.getSelectedItem() == null) { Toast.makeText(this, "Pilih kategori obat", Toast.LENGTH_SHORT).show(); return; }
        if (TextUtils.isEmpty(satuan)) { etSatuan.setError("Satuan wajib diisi"); return; }
        if (TextUtils.isEmpty(hargaStr)) { etHarga.setError("Harga wajib diisi"); return; }
        if (TextUtils.isEmpty(stokStr)) { etStokTersedia.setError("Stok wajib diisi"); return; }
        if (TextUtils.isEmpty(minStr)) { etStokMinimum.setError("Stok minimum wajib diisi"); return; }

        Kategori selectedKategori = (Kategori) spinnerKategori.getSelectedItem();

        RequestBody reqKode = RequestBody.create(MediaType.parse("text/plain"), kode);
        RequestBody reqNama = RequestBody.create(MediaType.parse("text/plain"), nama);
        RequestBody reqKat = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(selectedKategori.getIdKategori()));
        RequestBody reqSatuan = RequestBody.create(MediaType.parse("text/plain"), satuan);
        RequestBody reqHarga = RequestBody.create(MediaType.parse("text/plain"), hargaStr);
        RequestBody reqStok = RequestBody.create(MediaType.parse("text/plain"), stokStr);
        RequestBody reqMin = RequestBody.create(MediaType.parse("text/plain"), minStr);
        RequestBody reqExp = RequestBody.create(MediaType.parse("text/plain"), tglExp);
        RequestBody reqKet = RequestBody.create(MediaType.parse("text/plain"), ket);

        MultipartBody.Part bodyFoto = null;
        File fileToUpload = null;

        if (tempCameraFile != null && tempCameraFile.exists()) {
            fileToUpload = tempCameraFile;
        } else if (selectedImageUri != null) {
            fileToUpload = getFileFromUri(selectedImageUri);
        }

        if (fileToUpload != null) {
            RequestBody reqFile = RequestBody.create(MediaType.parse("image/*"), fileToUpload);
            bodyFoto = MultipartBody.Part.createFormData("foto_kemasan", fileToUpload.getName(), reqFile);
        }

        setLoading(true);
        ApiService apiService = ApiClient.getApiService();

        if (isEditMode && editObat != null) {
            RequestBody reqId = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(editObat.getIdObat()));
            apiService.updateObat(reqId, reqKode, reqNama, reqKat, reqSatuan, reqHarga, reqStok, reqMin, reqExp, reqKet, bodyFoto)
                    .enqueue(new Callback<ApiResponse<Obat>>() {
                        @Override
                        public void onResponse(@NonNull Call<ApiResponse<Obat>> call, @NonNull Response<ApiResponse<Obat>> response) {
                            setLoading(false);
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                Toast.makeText(TambahObatActivity.this, "Data obat berhasil diperbarui", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(TambahObatActivity.this, "Gagal memperbarui obat", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<ApiResponse<Obat>> call, @NonNull Throwable t) {
                            setLoading(false);
                            Toast.makeText(TambahObatActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            apiService.createObat(reqKode, reqNama, reqKat, reqSatuan, reqHarga, reqStok, reqMin, reqExp, reqKet, bodyFoto)
                    .enqueue(new Callback<ApiResponse<Obat>>() {
                        @Override
                        public void onResponse(@NonNull Call<ApiResponse<Obat>> call, @NonNull Response<ApiResponse<Obat>> response) {
                            setLoading(false);
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                Toast.makeText(TambahObatActivity.this, "Obat berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(TambahObatActivity.this, "Gagal menambah obat", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<ApiResponse<Obat>> call, @NonNull Throwable t) {
                            setLoading(false);
                            Toast.makeText(TambahObatActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    private File getFileFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File tempFile = File.createTempFile("upload_", ".jpg", getCacheDir());
            OutputStream outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.close();
            inputStream.close();
            return tempFile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void setLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSimpan.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSimpan.setEnabled(true);
        }
    }
}
