package com.example.bibliothequeapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bibliothequeapp.databinding.ItemLivreBinding;

import java.util.ArrayList;
import java.util.List;

public class LivreAdapter extends RecyclerView.Adapter<LivreAdapter.LivreViewHolder> {

    public interface OnLivreClickListener {
        void onLivreClick(Livre livre);
        void onModifierClick(Livre livre);
        void onSupprimerClick(Livre livre, int position);
    }

    private List<Livre> listeLivres = new ArrayList<>();
    private final OnLivreClickListener listener;

    public LivreAdapter(OnLivreClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public LivreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLivreBinding binding = ItemLivreBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LivreViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LivreViewHolder holder, int position) {
        Livre livre = listeLivres.get(position);
        Context context = holder.itemView.getContext();

        holder.binding.tvTitreLivre.setText(livre.getTitre());
        holder.binding.tvAuteurLivre.setText(livre.getAuteur());
        holder.binding.tvIsbnLivre.setText(livre.getIsbn() != null ? "ISBN : " + livre.getIsbn() : "");

        if (livre.isDisponible()) {
            holder.binding.tvDisponibilite.setText(R.string.disponible);
            holder.binding.tvDisponibilite.setBackgroundColor(
                    ContextCompat.getColor(context, R.color.disponible));
        } else {
            holder.binding.tvDisponibilite.setText(R.string.indisponible);
            holder.binding.tvDisponibilite.setBackgroundColor(
                    ContextCompat.getColor(context, R.color.indisponible));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onLivreClick(livre);
        });

        int pos = position;
        holder.binding.btnModifier.setOnClickListener(v -> {
            if (listener != null) listener.onModifierClick(livre);
        });

        holder.binding.btnSupprimer.setOnClickListener(v -> {
            if (listener != null) {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos != RecyclerView.NO_POSITION) {
                    listener.onSupprimerClick(livre, adapterPos);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return listeLivres.size();
    }

    public void setLivres(List<Livre> livres) {
        listeLivres = livres != null ? livres : new ArrayList<>();
        notifyDataSetChanged();
    }

    public static class LivreViewHolder extends RecyclerView.ViewHolder {
        private final ItemLivreBinding binding;

        public LivreViewHolder(@NonNull ItemLivreBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
