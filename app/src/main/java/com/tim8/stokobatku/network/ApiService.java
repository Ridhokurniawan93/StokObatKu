package com.tim8.stokobatku.network;

import com.tim8.stokobatku.model.ApiResponse;
import com.tim8.stokobatku.model.DashboardSummary;
import com.tim8.stokobatku.model.Kategori;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.model.Transaksi;
import com.tim8.stokobatku.model.User;

import java.util.List;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @FormUrlEncoded
    @POST("auth/login.php")
    Call<ApiResponse<User>> login(
            @Field("username") String username,
            @Field("password") String password
    );

    // Dashboard
    @GET("dashboard/summary.php")
    Call<ApiResponse<DashboardSummary>> getDashboardSummary();

    // Kategori
    @GET("kategori/list.php")
    Call<ApiResponse<List<Kategori>>> getKategoriList();

    // Obat
    @GET("obat/list.php")
    Call<ApiResponse<List<Obat>>> getObatList(
            @Query("id_kategori") Integer idKategori,
            @Query("search") String search
    );

    @GET("obat/detail.php")
    Call<ApiResponse<Obat>> getObatDetail(
            @Query("id_obat") int idObat
    );

    @Multipart
    @POST("obat/create.php")
    Call<ApiResponse<Obat>> createObat(
            @Part("kode_obat") RequestBody kodeObat,
            @Part("nama_obat") RequestBody namaObat,
            @Part("id_kategori") RequestBody idKategori,
            @Part("satuan") RequestBody satuan,
            @Part("harga") RequestBody harga,
            @Part("stok_tersedia") RequestBody stokTersedia,
            @Part("stok_minimum") RequestBody stokMinimum,
            @Part("tanggal_kedaluwarsa") RequestBody tanggalKedaluwarsa,
            @Part("keterangan") RequestBody keterangan,
            @Part MultipartBody.Part fotoKemasan
    );

    @Multipart
    @POST("obat/update.php")
    Call<ApiResponse<Obat>> updateObat(
            @Part("id_obat") RequestBody idObat,
            @Part("kode_obat") RequestBody kodeObat,
            @Part("nama_obat") RequestBody namaObat,
            @Part("id_kategori") RequestBody idKategori,
            @Part("satuan") RequestBody satuan,
            @Part("harga") RequestBody harga,
            @Part("stok_tersedia") RequestBody stokTersedia,
            @Part("stok_minimum") RequestBody stokMinimum,
            @Part("tanggal_kedaluwarsa") RequestBody tanggalKedaluwarsa,
            @Part("keterangan") RequestBody keterangan,
            @Part MultipartBody.Part fotoKemasan
    );

    @FormUrlEncoded
    @POST("obat/delete.php")
    Call<ApiResponse<Object>> deleteObat(
            @Field("id_obat") int idObat
    );

    // Transaksi
    @FormUrlEncoded
    @POST("transaksi/create.php")
    Call<ApiResponse<Transaksi>> createTransaksi(
            @Field("id_obat") int idObat,
            @Field("id_user") int idUser,
            @Field("jenis_transaksi") String jenisTransaksi,
            @Field("jumlah") int jumlah,
            @Field("keterangan") String keterangan
    );

    @GET("transaksi/list.php")
    Call<ApiResponse<List<Transaksi>>> getTransaksiList();
}
