package com.example.carrental.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.carrental.data.Resource;
import com.example.carrental.model.Statistiques;
import com.example.carrental.repository.IStatistiqueRepository;

public class StatistiqueViewModel extends ViewModel {

    private final IStatistiqueRepository repository;
    private final MediatorLiveData<Resource<Statistiques>> statistiques = new MediatorLiveData<>();
    private LiveData<Resource<Statistiques>> source;

    public StatistiqueViewModel(IStatistiqueRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<Statistiques>> getStatistiques() { return statistiques; }

    public void chargerStatistiques() {
        if (source != null) statistiques.removeSource(source);
        source = repository.getStatistiques();
        statistiques.addSource(source, statistiques::setValue);
    }
}

