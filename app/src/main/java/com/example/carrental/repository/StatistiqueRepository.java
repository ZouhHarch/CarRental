package com.example.carrental.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carrental.data.IStatistiqueDao;
import com.example.carrental.data.Resource;
import com.example.carrental.model.Statistiques;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StatistiqueRepository implements IStatistiqueRepository {

    private final IStatistiqueDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public StatistiqueRepository(IStatistiqueDao dao) {
        this.dao = dao;
    }

    @Override
    public LiveData<Resource<Statistiques>> getStatistiques() {
        MutableLiveData<Resource<Statistiques>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        executor.execute(() -> {
            try {
                result.postValue(Resource.success(dao.getStatistiques()));
            } catch (Exception e) {
                String message = e.getMessage() != null ? e.getMessage() : "Une erreur est survenue.";
                result.postValue(Resource.error(message));
            }
        });
        return result;
    }
}

