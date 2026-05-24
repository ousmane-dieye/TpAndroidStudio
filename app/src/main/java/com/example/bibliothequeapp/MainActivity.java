package com.example.bibliothequeapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bibliothequeapp.databinding.ActivityMainBinding;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private LivreAdapter livreAdapter;
    private MainViewModel viewModel;
    private ActivityResultLauncher<Intent> addEditLauncher;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private final Runnable searchRunnable = new Runnable() {
        @Override
        public void run() {
            viewModel.setSearchQuery(binding.etRecherche.getText().toString().trim());
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        livreAdapter = new LivreAdapter(new LivreAdapter.OnLivreClickListener() {
            @Override
            public void onLivreClick(Livre livre) {
                ouvrirDetailLivre(livre);
            }

            @Override
            public void onModifierClick(Livre livre) {
                ouvrirFormulaireModification(livre);
            }

            @Override
            public void onSupprimerClick(Livre livre, int position) {
                confirmerSuppression(livre);
            }
        });

        binding.recyclerViewLivres.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewLivres.setAdapter(livreAdapter);

        initialiserActivityResultLauncher();

        viewModel.getLivres().observe(this, livres -> {
            livreAdapter.setLivres(livres);
            mettreAJourListeVide(livres);
        });

        binding.fabAjouterLivre.setOnClickListener(v -> ouvrirFormulaireAjout());

        binding.etRecherche.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchHandler.removeCallbacks(searchRunnable);
                searchHandler.postDelayed(searchRunnable, 300);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void initialiserActivityResultLauncher() {
        addEditLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        Livre livre = (Livre) data.getSerializableExtra(AddEditActivity.EXTRA_LIVRE);
                        String mode = data.getStringExtra(AddEditActivity.EXTRA_MODE);

                        if (livre == null) return;

                        if (AddEditActivity.MODE_ADD.equals(mode)) {
                            viewModel.ajouterLivre(livre);
                        } else if (AddEditActivity.MODE_EDIT.equals(mode)) {
                            viewModel.modifierLivre(livre);
                        }
                    }
                }
        );
    }

    private void mettreAJourListeVide(List<Livre> livres) {
        if (livres == null || livres.isEmpty()) {
            binding.tvListeVide.setVisibility(View.VISIBLE);
            binding.recyclerViewLivres.setVisibility(View.GONE);
        } else {
            binding.tvListeVide.setVisibility(View.GONE);
            binding.recyclerViewLivres.setVisibility(View.VISIBLE);
        }
    }

    private void ouvrirFormulaireAjout() {
        Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_MODE, AddEditActivity.MODE_ADD);
        addEditLauncher.launch(intent);
    }

    private void ouvrirFormulaireModification(Livre livre) {
        Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_MODE, AddEditActivity.MODE_EDIT);
        intent.putExtra(AddEditActivity.EXTRA_LIVRE, livre);
        addEditLauncher.launch(intent);
    }

    private void ouvrirDetailLivre(Livre livre) {
        Intent intent = new Intent(MainActivity.this, DetailActivity.class);
        intent.putExtra("livre", livre);
        startActivity(intent);
    }

    private void confirmerSuppression(Livre livre) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.supprimer))
                .setMessage(getString(R.string.confirmer_suppression, livre.getTitre()))
                .setPositiveButton(getString(R.string.supprimer), (dialog, which) -> viewModel.supprimerLivre(livre))
                .setNegativeButton(getString(R.string.annuler), null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        searchHandler.removeCallbacks(searchRunnable);
    }
}
