package com.example.mividapp.room.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.mividapp.room.entity.PendingSyncEntity;
import java.util.List;

@Dao
public interface PendingSyncDao {
    @Insert
    long enqueue(PendingSyncEntity e);

    @Query("SELECT * FROM pending_sync ORDER BY created_at ASC")
    List<PendingSyncEntity> listAll();

    @Delete
    int delete(PendingSyncEntity e);

    @Query("DELETE FROM pending_sync WHERE id = :id")
    int deleteById(long id);

    // Limpieza para cambio de usuario ---
    @Query("DELETE FROM pending_sync")
    void deleteAll();
}
