package com.example.bibliothequeapp;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainViewModel extends AndroidViewModel {

    private final AppDatabase database;
    private final ExecutorService executorService;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final LiveData<List<Livre>> allLivres;
    private final LiveData<List<Livre>> livresFiltered;

    public MainViewModel(@NonNull Application application) {
        super(application);
        database = AppDatabase.getInstance(application);
        executorService = Executors.newSingleThreadExecutor();

        allLivres = database.livreDao().getAllLivres();

        livresFiltered = Transformations.switchMap(searchQuery, query -> {
            if (query == null || query.isEmpty()) {
                return allLivres;
            }
            return database.livreDao().rechercherParTitre(query);
        });
    }

    public LiveData<List<Livre>> getLivres() {
        return livresFiltered;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void ajouterLivre(Livre livre) {
        executorService.execute(() -> {
            livre.setId(0);
            database.livreDao().insert(livre);
        });
    }

    public void modifierLivre(Livre livre) {
        executorService.execute(() -> database.livreDao().update(livre));
    }

    public void supprimerLivre(Livre livre) {
        executorService.execute(() -> database.livreDao().delete(livre));
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
}
