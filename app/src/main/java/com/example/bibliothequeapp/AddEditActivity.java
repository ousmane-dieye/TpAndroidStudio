package com.example.bibliothequeapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bibliothequeapp.databinding.ActivityAddEditBinding;

import java.util.Calendar;

public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "MODE";
    public static final String EXTRA_LIVRE = "LIVRE";

    public static final String MODE_ADD = "ADD";
    public static final String MODE_EDIT = "EDIT";

    private ActivityAddEditBinding binding;

    private String mode;
    private Livre livreAModifier;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }

        Intent intent = getIntent();
        mode = intent.getStringExtra(EXTRA_MODE);

        if (MODE_EDIT.equals(mode)) {
            binding.tvTitreFormulaire.setText(R.string.modifier_livre);
            livreAModifier = (Livre) intent.getSerializableExtra(EXTRA_LIVRE);

            if (livreAModifier != null) {
                binding.etTitre.setText(livreAModifier.getTitre());
                binding.etAuteur.setText(livreAModifier.getAuteur());
                binding.etIsbn.setText(livreAModifier.getIsbn());
                if (livreAModifier.getAnneePublication() > 0) {
                    binding.etAnnee.setText(String.valueOf(livreAModifier.getAnneePublication()));
                }
                binding.switchDisponible.setChecked(livreAModifier.isDisponible());
            }
        } else {
            mode = MODE_ADD;
            binding.tvTitreFormulaire.setText(R.string.ajouter_livre);
        }

        binding.btnEnregistrer.setOnClickListener(v -> enregistrerLivre());
    }

    private void enregistrerLivre() {
        String titre = binding.etTitre.getText().toString().trim();
        String auteur = binding.etAuteur.getText().toString().trim();
        String isbn = binding.etIsbn.getText().toString().trim();
        String anneeStr = binding.etAnnee.getText().toString().trim();
        boolean disponible = binding.switchDisponible.isChecked();

        if (!validerFormulaire(titre, auteur, isbn, anneeStr)) return;

        int annee = anneeStr.isEmpty() ? 0 : Integer.parseInt(anneeStr);

        Livre livre;
        if (MODE_EDIT.equals(mode) && livreAModifier != null) {
            livre = new Livre(livreAModifier.getId(), titre, auteur, isbn, disponible, annee);
        } else {
            livre = new Livre(0, titre, auteur, isbn, disponible, annee);
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_MODE, mode);
        resultIntent.putExtra(EXTRA_LIVRE, livre);

        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private boolean validerFormulaire(String titre, String auteur, String isbn, String annee) {
        boolean valide = true;
        int anneeCourante = Calendar.getInstance().get(Calendar.YEAR);

        if (TextUtils.isEmpty(titre)) {
            binding.etTitre.setError(getString(R.string.titre_obligatoire));
            valide = false;
        }

        if (TextUtils.isEmpty(auteur)) {
            binding.etAuteur.setError(getString(R.string.auteur_obligatoire));
            valide = false;
        }

        if (!TextUtils.isEmpty(isbn) && isbn.length() < 10) {
            binding.etIsbn.setError(getString(R.string.isbn_invalide));
            valide = false;
        }

        if (!TextUtils.isEmpty(annee)) {
            try {
                int anneeInt = Integer.parseInt(annee);
                if (anneeInt < 1000 || anneeInt > anneeCourante) {
                    binding.etAnnee.setError(getString(R.string.annee_invalide, anneeCourante));
                    valide = false;
                }
            } catch (NumberFormatException e) {
                binding.etAnnee.setError(getString(R.string.annee_invalide, anneeCourante));
                valide = false;
            }
        }

        return valide;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
