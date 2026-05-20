package com.chaimaa.glowupai_rami;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoriqueAdapter extends RecyclerView.Adapter<HistoriqueAdapter.ViewHolder> {

    // ── Interface clic ─────────────────────────────────────────────────────
    public interface OnItemClickListener {
        void onItemClick(AnalyseItem item);
    }

    // ── Champs ─────────────────────────────────────────────────────────────
    private final List<AnalyseItem>   items;
    private final OnItemClickListener listener;

    public HistoriqueAdapter(List<AnalyseItem> items, OnItemClickListener listener) {
        this.items    = items;
        this.listener = listener;
    }

    // ── Inflation du layout item_historique.xml ────────────────────────────
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historique, parent, false);
        return new ViewHolder(view);
    }

    // ── Liaison donnees / vues ─────────────────────────────────────────────
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AnalyseItem item = items.get(position);

        holder.tvTitre.setText(item.getTitre());
        holder.tvForme.setText(item.getFormeTeint());
        holder.tvConseil.setText(item.getConseil());

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ── ViewHolder ─────────────────────────────────────────────────────────
    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitre;
        final TextView tvForme;
        final TextView tvConseil;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitre   = itemView.findViewById(R.id.tv_item_titre);
            tvForme   = itemView.findViewById(R.id.tv_item_forme);
            tvConseil = itemView.findViewById(R.id.tv_item_conseil);
        }
    }
}