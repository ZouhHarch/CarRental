package com.example.carrental.repository;

import androidx.lifecycle.LiveData;

import com.example.carrental.data.Resource;
import com.example.carrental.model.Statistiques;

public interface IStatistiqueRepository {
    LiveData<Resource<Statistiques>> getStatistiques();
}
