package com.tim8.stokobatku.model;

import com.google.gson.annotations.SerializedName;

public class Transaksi {
    @SerializedName("id_transaksi")
    private int idTransaksi;

    @SerializedName("kode_transaksi")
    private String kodeTransaksi;

    @SerializedName("id_obat")
    private int idObat;

    @SerializedName("nama_obat")
    private String namaObat;

    @SerializedName("id_user")
    private int idUser;

    @SerializedName("nama_petugas")
    private String namaPetugas;

    @SerializedName("jenis_transaksi")
    private String jenisTransaksi; // 'masuk' atau 'keluar'

    @SerializedName("jumlah")
    private int jumlah;

    @SerializedName("tanggal_transaksi")
    private String tanggalTransaksi;

    @SerializedName("keterangan")
    private String keterangan;

    public Transaksi() {}

    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }

    public String getKodeTransaksi() { return kodeTransaksi; }
    public void setKodeTransaksi(String kodeTransaksi) { this.kodeTransaksi = kodeTransaksi; }

    public int getIdObat() { return idObat; }
    public void setIdObat(int idObat) { this.idObat = idObat; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getNamaPetugas() { return namaPetugas; }
    public void setNamaPetugas(String namaPetugas) { this.namaPetugas = namaPetugas; }

    public String getJenisTransaksi() { return jenisTransaksi; }
    public void setJenisTransaksi(String jenisTransaksi) { this.jenisTransaksi = jenisTransaksi; }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }

    public String getTanggalTransaksi() { return tanggalTransaksi; }
    public void setTanggalTransaksi(String tanggalTransaksi) { this.tanggalTransaksi = tanggalTransaksi; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }
}
