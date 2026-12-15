package com.tim8.stokobatku.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.tim8.stokobatku.R;
import com.tim8.stokobatku.model.Obat;
import com.tim8.stokobatku.network.ApiClient;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ObatAdapter extends RecyclerView.Adapter<ObatAdapter.ViewHolder> {

    private final Context context;
    private List<Obat> obatList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Obat obat);
    }

    public ObatAdapter(Context context, List<Obat> obatList, OnItemClickListener listener) {
        this.context = context;
        this.obatList = obatList != null ? obatList : new ArrayList<>();
        this.listener = listener;
    }

    public void setObatList(List<Obat> obatList) {
        this.obatList = obatList != null ? obatList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_obat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Obat obat = obatList.get(position);
        holder.tvKodeObat.setText(obat.getKodeObat() != null ? obat.getKodeObat() : "-");
        holder.tvNamaObat.setText(obat.getNamaObat() != null ? obat.getNamaObat() : "-");
        holder.tvKategori.setText(obat.getNamaKategori() != null ? obat.getNamaKategori() : "-");

        String satuanFormatted = getFormattedSatuan(obat.getSatuan());

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        String hargaFormatted = formatRupiah.format(obat.getHarga()) + " / " + satuanFormatted;
        holder.tvHarga.setText(hargaFormatted);

        String stokText = "Stok: " + obat.getStokTersedia() + " " + satuanFormatted;
        holder.tvStok.setText(stokText);

        if (obat.isStokMenipis()) {
            holder.tvWarningStok.setVisibility(View.VISIBLE);
        } else {
            holder.tvWarningStok.setVisibility(View.GONE);
        }

        // Pemilihan Gambar Kemasan Obat Berdasarkan Nama Obat / Foto Upload
        int sampleDrawable = getSampleDrawableForObat(obat.getNamaObat());
        String fotoUrl = obat.getFotoKemasan();

        if (fotoUrl != null && !fotoUrl.isEmpty()) {
            if (!fotoUrl.startsWith("http")) {
                fotoUrl = ApiClient.BASE_URL + fotoUrl;
            }
            Glide.with(context)
                    .load(fotoUrl)
                    .placeholder(sampleDrawable)
                    .error(sampleDrawable)
                    .into(holder.imgFoto);
        } else {
            holder.imgFoto.setImageResource(sampleDrawable);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(obat);
            }
        });
    }

    private String getFormattedSatuan(String satuan) {
        if (satuan == null || satuan.trim().isEmpty() || isNumeric(satuan.trim())) {
            return "Unit";
        }
        return satuan.trim();
    }

    private boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) return true;
        return str.matches("\\d+");
    }

    private int getSampleDrawableForObat(String namaObat) {
        if (namaObat == null) return R.drawable.ic_image_placeholder;
        String nameLower = namaObat.toLowerCase();
        if (nameLower.contains("paracetamol")) {
            return R.drawable.img_paracetamol;
        } else if (nameLower.contains("amoxicillin")) {
            return R.drawable.img_amoxicillin;
        } else if (nameLower.contains("vitamin")) {
            return R.drawable.img_vitaminc;
        } else if (nameLower.contains("bodrex") || nameLower.contains("bodrek")) {
            return R.drawable.img_bodrex;
        } else if (nameLower.contains("tolak angin")) {
            return R.drawable.img_tolakangin;
        }
        return R.drawable.ic_image_placeholder;
    }

    @Override
    public int getItemCount() {
        return obatList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgFoto;
        TextView tvKodeObat, tvNamaObat, tvKategori, tvHarga, tvStok, tvWarningStok;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgFoto = itemView.findViewById(R.id.imgFoto);
            tvKodeObat = itemView.findViewById(R.id.tvKodeObat);
            tvNamaObat = itemView.findViewById(R.id.tvNamaObat);
            tvKategori = itemView.findViewById(R.id.tvKategori);
            tvHarga = itemView.findViewById(R.id.tvHarga);
            tvStok = itemView.findViewById(R.id.tvStok);
            tvWarningStok = itemView.findViewById(R.id.tvWarningStok);
        }
    }
}
