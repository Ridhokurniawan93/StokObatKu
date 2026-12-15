package com.tim8.stokobatku.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DashboardSummary {
    @SerializedName("total_jenis_obat")
    private int totalJenisObat;

    @SerializedName("total_stok_obat")
    private int totalStokObat;

    @SerializedName("jumlah_stok_menipis")
    private int jumlahStokMenipis;

    @SerializedName("total_masuk")
    private int totalMasuk;

    @SerializedName("total_keluar")
    private int totalKeluar;

    @SerializedName("list_stok_menipis")
    private List<Obat> listStokMenipis;

    @SerializedName("list_kedaluwarsa")
    private List<Obat> listKedaluwarsa;

    public int getTotalJenisObat() { return totalJenisObat; }
    public void setTotalJenisObat(int totalJenisObat) { this.totalJenisObat = totalJenisObat; }

    public int getTotalStokObat() { return totalStokObat; }
    public void setTotalStokObat(int totalStokObat) { this.totalStokObat = totalStokObat; }

    public int getJumlahStokMenipis() { return jumlahStokMenipis; }
    public void setJumlahStokMenipis(int jumlahStokMenipis) { this.jumlahStokMenipis = jumlahStokMenipis; }

    public int getTotalMasuk() { return totalMasuk; }
    public void setTotalMasuk(int totalMasuk) { this.totalMasuk = totalMasuk; }

    public int getTotalKeluar() { return totalKeluar; }
    public void setTotalKeluar(int totalKeluar) { this.totalKeluar = totalKeluar; }

    public List<Obat> getListStokMenipis() { return listStokMenipis; }
    public void setListStokMenipis(List<Obat> listStokMenipis) { this.listStokMenipis = listStokMenipis; }

    public List<Obat> getListKedaluwarsa() { return listKedaluwarsa; }
    public void setListKedaluwarsa(List<Obat> listKedaluwarsa) { this.listKedaluwarsa = listKedaluwarsa; }
}
