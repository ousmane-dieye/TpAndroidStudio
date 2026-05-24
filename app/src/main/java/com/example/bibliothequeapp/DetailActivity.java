package com.example.bibliothequeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.bibliothequeapp.databinding.ActivityDetailBinding;

public class DetailActivity extends AppCompatActivity {

    private ActivityDetailBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Livre livre = (Livre) getIntent().getSerializableExtra("livre");

        if (livre != null) {
            binding.tvTitreDetail.setText(livre.getTitre());
            binding.tvAuteurDetail.setText(livre.getAuteur());
            binding.tvIsbnDetail.setText(livre.getIsbn() != null ? "ISBN : " + livre.getIsbn() : "");

            if (livre.getAnneePublication() > 0) {
                binding.tvAnneeDetail.setText(String.valueOf(livre.getAnneePublication()));
                binding.tvAnneeDetail.setVisibility(View.VISIBLE);
            } else {
                binding.tvAnneeDetail.setVisibility(View.GONE);
            }

            if (livre.isDisponible()) {
                binding.tvDisponibiliteDetail.setText(R.string.disponible);
                binding.tvDisponibiliteDetail.setBackgroundColor(
                        ContextCompat.getColor(this, R.color.disponible));
            } else {
                binding.tvDisponibiliteDetail.setText(R.string.indisponible);
                binding.tvDisponibiliteDetail.setBackgroundColor(
                        ContextCompat.getColor(this, R.color.indisponible));
            }

            binding.btnModifier.setOnClickListener(v -> {
                Intent intent = new Intent(DetailActivity.this, AddEditActivity.class);
                intent.putExtra(AddEditActivity.EXTRA_MODE, AddEditActivity.MODE_EDIT);
                intent.putExtra(AddEditActivity.EXTRA_LIVRE, livre);
                startActivity(intent);
                finish();
            });
        }
    }
}
