package com.tim8.stokobatku.model;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id_user")
    private int idUser;

    @SerializedName("nama_lengkap")
    private String namaLengkap;

    @SerializedName("username")
    private String username;

    @SerializedName("role")
    private String role;

    @SerializedName("created_at")
    private String createdAt;

    public User() {}

    public User(int idUser, String namaLengkap, String username, String role) {
        this.idUser = idUser;
        this.namaLengkap = namaLengkap;
        this.username = username;
        this.role = role;
    }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
