package com.tim8.stokobatku.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.tim8.stokobatku.R;
import com.tim8.stokobatku.model.Transaksi;

import java.util.ArrayList;
import java.util.List;

public class TransaksiAdapter extends RecyclerView.Adapter<TransaksiAdapter.ViewHolder> {

    private final Context context;
    private List<Transaksi> transaksiList;

    public TransaksiAdapter(Context context, List<Transaksi> transaksiList) {
        this.context = context;
        this.transaksiList = transaksiList != null ? transaksiList : new ArrayList<>();
    }

    public void setTransaksiList(List<Transaksi> transaksiList) {
        this.transaksiList = transaksiList != null ? transaksiList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaksi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaksi item = transaksiList.get(position);

        holder.tvKodeTransaksi.setText(item.getKodeTransaksi() != null ? item.getKodeTransaksi() : "-");
        holder.tvNamaObat.setText(item.getNamaObat() != null ? item.getNamaObat() : "Obat ID: " + item.getIdObat());
        holder.tvTanggal.setText(item.getTanggalTransaksi() != null ? item.getTanggalTransaksi() : "-");
        holder.tvPetugas.setText("Petugas: " + (item.getNamaPetugas() != null ? item.getNamaPetugas() : "User " + item.getIdUser()));
        holder.tvKeterangan.setText(item.getKeterangan() != null ? item.getKeterangan() : "");

        boolean isMasuk = "masuk".equalsIgnoreCase(item.getJenisTransaksi());
        if (isMasuk) {
            holder.tvJenisBadge.setText("STOK MASUK");
            holder.tvJenisBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_badge_masuk));
            holder.tvJenisBadge.setTextColor(ContextCompat.getColor(context, R.color.status_masuk));
            holder.tvJumlah.setText("Jumlah: +" + item.getJumlah());
        } else {
            holder.tvJenisBadge.setText("STOK KELUAR");
            holder.tvJenisBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_badge_keluar));
            holder.tvJenisBadge.setTextColor(ContextCompat.getColor(context, R.color.status_keluar));
            holder.tvJumlah.setText("Jumlah: -" + item.getJumlah());
        }
    }

    @Override
    public int getItemCount() {
        return transaksiList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKodeTransaksi, tvJenisBadge, tvNamaObat, tvJumlah, tvTanggal, tvPetugas, tvKeterangan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKodeTransaksi = itemView.findViewById(R.id.tvKodeTransaksi);
            tvJenisBadge = itemView.findViewById(R.id.tvJenisBadge);
            tvNamaObat = itemView.findViewById(R.id.tvNamaObat);
            tvJumlah = itemView.findViewById(R.id.tvJumlah);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvPetugas = itemView.findViewById(R.id.tvPetugas);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
        }
    }
}
