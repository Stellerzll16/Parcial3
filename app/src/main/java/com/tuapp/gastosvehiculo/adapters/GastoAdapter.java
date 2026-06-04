package com.tuapp.gastosvehiculo.adapters;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.gastosvehiculo.R;
import com.tuapp.gastosvehiculo.models.Gasto;

import java.util.List;

public class GastoAdapter extends RecyclerView.Adapter<GastoAdapter.GastoViewHolder> {

    public interface OnGastoLongClick { void onLongClick(Gasto g); }

    private final List<Gasto> lista;
    private final OnGastoLongClick longClick;

    public GastoAdapter(List<Gasto> lista, OnGastoLongClick longClick) {
        this.lista     = lista;
        this.longClick = longClick;
    }

    @NonNull
    @Override
    public GastoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gasto, parent, false);
        return new GastoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GastoViewHolder holder, int position) {
        Gasto g = lista.get(position);

        holder.tvEmoji.setText(g.getEmojiCategoria());
        holder.tvCategoria.setText(g.getCategoria());
        holder.tvMonto.setText(g.getMontoFormateado());
        holder.tvFecha.setText(g.getFecha());

        if (g.getNotas() != null && !g.getNotas().isEmpty()) {
            holder.tvNotas.setText(g.getNotas());
            holder.tvNotas.setVisibility(View.VISIBLE);
        } else {
            holder.tvNotas.setVisibility(View.GONE);
        }

        // Color indicador lateral
        if (holder.viewIndicador.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) holder.viewIndicador.getBackground())
                    .setColor(g.getColorCategoria());
        } else {
            holder.viewIndicador.setBackgroundColor(g.getColorCategoria());
        }

        holder.itemView.startAnimation(
                AnimationUtils.loadAnimation(holder.itemView.getContext(), R.anim.slide_up));

        holder.itemView.setOnLongClickListener(v -> {
            longClick.onLongClick(g);
            return true;
        });
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class GastoViewHolder extends RecyclerView.ViewHolder {
        TextView tvEmoji, tvCategoria, tvMonto, tvFecha, tvNotas;
        View viewIndicador;

        GastoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEmoji      = itemView.findViewById(R.id.tv_emoji);
            tvCategoria  = itemView.findViewById(R.id.tv_categoria);
            tvMonto      = itemView.findViewById(R.id.tv_monto);
            tvFecha      = itemView.findViewById(R.id.tv_fecha);
            tvNotas      = itemView.findViewById(R.id.tv_notas);
            viewIndicador = itemView.findViewById(R.id.view_indicador);
        }
    }
}