package com.tuapp.gastosvehiculo.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.models.Vehiculo;

import java.util.List;

public class VehiculoAdapter extends RecyclerView.Adapter<VehiculoAdapter.VehiculoViewHolder> {

    public interface OnVehiculoClick     { void onClick(Vehiculo v); }
    public interface OnVehiculoLongClick { void onLongClick(Vehiculo v); }

    private final List<Vehiculo> lista;
    private final OnVehiculoClick click;
    private final OnVehiculoLongClick longClick;

    public VehiculoAdapter(List<Vehiculo> lista, OnVehiculoClick click,
                           OnVehiculoLongClick longClick) {
        this.lista     = lista;
        this.click     = click;
        this.longClick = longClick;
    }

    @NonNull
    @Override
    public VehiculoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vehiculo, parent, false);
        return new VehiculoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VehiculoViewHolder holder, int position) {
        Vehiculo v = lista.get(position);
        holder.tvEmoji.setText(v.getEmoji());
        holder.tvNombre.setText(v.getNombre());
        holder.tvTipo.setText(v.getTipo());
        holder.tvPlaca.setText(v.getPlaca() != null && !v.getPlaca().isEmpty()
                ? v.getPlaca().toUpperCase() : "Sin placa");
        holder.tvMarca.setText(v.getMarca() != null && !v.getMarca().isEmpty()
                ? v.getMarca() + " " + (v.getModelo() != null ? v.getModelo() : "") : "");

        holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.slide_up));

        holder.itemView.setOnClickListener(x -> click.onClick(v));
        holder.itemView.setOnLongClickListener(x -> {
            longClick.onLongClick(v);
            return true;
        });
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class VehiculoViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvNombre, tvTipo, tvPlaca, tvMarca;
        VehiculoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji  = itemView.findViewById(R.id.tv_emoji);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvTipo   = itemView.findViewById(R.id.tv_tipo);
            tvPlaca  = itemView.findViewById(R.id.tv_placa);
            tvMarca  = itemView.findViewById(R.id.tv_marca);
        }
    }
}