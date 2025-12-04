package com.example.mividapp.room.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.mividapp.room.entity.CategoriaEntity;
import com.example.mividapp.room.repository.CategoriaRepository;

import java.util.List;

public class CategoriaViewModel extends AndroidViewModel {
    private CategoriaRepository repository;
    private LiveData<List<CategoriaEntity>> allCategorias;

    public CategoriaViewModel(@NonNull Application application) {
        super(application);
        repository = new CategoriaRepository(application);
        allCategorias = repository.getAllCategorias();
    }

    public LiveData<List<CategoriaEntity>> getAllCategorias(){
        return allCategorias;
    }

    public void insert(CategoriaEntity cat){
        repository.insert(cat);
    }

    public void delete(CategoriaEntity cat){
        repository.delete(cat);
    }

}
