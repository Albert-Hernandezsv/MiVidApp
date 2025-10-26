package com.example.mividapp.room.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.mividapp.room.dao.CategoriaDao;
import com.example.mividapp.room.database.AppDatabase;
import com.example.mividapp.room.entity.CategoriaEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoriaRepository {

    private CategoriaDao categoriaDao;
    private LiveData<List<CategoriaEntity>> allCategorias;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    public CategoriaRepository(Application application){
        AppDatabase db = AppDatabase.getInstance(application);
        categoriaDao = db.categoriaDao();
        allCategorias = categoriaDao.getAllCategorias();
    }

    public LiveData<List<CategoriaEntity>> getAllCategorias(){
        return allCategorias;
    }

    public void insert(CategoriaEntity cat){
        executorService.execute(() -> categoriaDao.insert(cat));
    }

    public void delete(CategoriaEntity cat){
        executorService.execute(() -> categoriaDao.delete(cat));
    }
}
