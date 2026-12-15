package com.tim8.stokobatku.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Obat implements Serializable {
    @SerializedName("id_obat")
    private int idObat;

    @SerializedName("kode_obat")
    private String kodeObat;

    @SerializedName("nama_obat")
    private String namaObat;

    @SerializedName("id_kategori")
    private int idKategori;

    @SerializedName("nama_kategori")
    private String namaKategori;

    @SerializedName("satuan")
    private String satuan;

    @SerializedName("harga")
    private double harga;

    @SerializedName("stok_tersedia")
    private int stokTersedia;

    @SerializedName("stok_minimum")
    private int stokMinimum;

    @SerializedName("foto_kemasan")
    private String fotoKemasan;

    @SerializedName("tanggal_kedaluwarsa")
    private String tanggalKedaluwarsa;

    @SerializedName("keterangan")
    private String keterangan;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public Obat() {}

    public int getIdObat() { return idObat; }
    public void setIdObat(int idObat) { this.idObat = idObat; }

    public String getKodeObat() { return kodeObat; }
    public void setKodeObat(String kodeObat) { this.kodeObat = kodeObat; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public int getIdKategori() { return idKategori; }
    public void setIdKategori(int idKategori) { this.idKategori = idKategori; }

    public String getNamaKategori() { return namaKategori; }
    public void setNamaKategori(String namaKategori) { this.namaKategori = namaKategori; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public int getStokTersedia() { return stokTersedia; }
    public void setStokTersedia(int stokTersedia) { this.stokTersedia = stokTersedia; }

    public int getStokMinimum() { return stokMinimum; }
    public void setStokMinimum(int stokMinimum) { this.stokMinimum = stokMinimum; }

    public String getFotoKemasan() { return fotoKemasan; }
    public void setFotoKemasan(String fotoKemasan) { this.fotoKemasan = fotoKemasan; }

    public String getTanggalKedaluwarsa() { return tanggalKedaluwarsa; }
    public void setTanggalKedaluwarsa(String tanggalKedaluwarsa) { this.tanggalKedaluwarsa = tanggalKedaluwarsa; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public boolean isStokMenipis() {
        return stokTersedia <= stokMinimum;
    }

    @Override
    public String toString() {
        return namaObat != null ? namaObat : "";
    }
}
