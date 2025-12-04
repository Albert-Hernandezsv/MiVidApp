package com.example.mividapp.room.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.mividapp.room.entity.CategoriaEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CategoriaDao_Impl implements CategoriaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CategoriaEntity> __insertionAdapterOfCategoriaEntity;

  private final EntityDeletionOrUpdateAdapter<CategoriaEntity> __deletionAdapterOfCategoriaEntity;

  private final EntityDeletionOrUpdateAdapter<CategoriaEntity> __updateAdapterOfCategoriaEntity;

  public CategoriaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCategoriaEntity = new EntityInsertionAdapter<CategoriaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `categorias` (`id`,`nombre`,`colorHex`,`tipo`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CategoriaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.nombre == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.nombre);
        }
        if (entity.colorHex == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.colorHex);
        }
        if (entity.tipo == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.tipo);
        }
      }
    };
    this.__deletionAdapterOfCategoriaEntity = new EntityDeletionOrUpdateAdapter<CategoriaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `categorias` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CategoriaEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfCategoriaEntity = new EntityDeletionOrUpdateAdapter<CategoriaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `categorias` SET `id` = ?,`nombre` = ?,`colorHex` = ?,`tipo` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CategoriaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.nombre == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.nombre);
        }
        if (entity.colorHex == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.colorHex);
        }
        if (entity.tipo == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.tipo);
        }
        statement.bindLong(5, entity.id);
      }
    };
  }

  @Override
  public long insertar(final CategoriaEntity c) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfCategoriaEntity.insertAndReturnId(c);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void eliminar(final CategoriaEntity c) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfCategoriaEntity.handle(c);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void actualizar(final CategoriaEntity c) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfCategoriaEntity.handle(c);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<CategoriaEntity>> listarCategoriasLive() {
    final String _sql = "SELECT * FROM categorias ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"categorias"}, false, new Callable<List<CategoriaEntity>>() {
      @Override
      @Nullable
      public List<CategoriaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "nombre");
          final int _cursorIndexOfColorHex = CursorUtil.getColumnIndexOrThrow(_cursor, "colorHex");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final List<CategoriaEntity> _result = new ArrayList<CategoriaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CategoriaEntity _item;
            _item = new CategoriaEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfNombre)) {
              _item.nombre = null;
            } else {
              _item.nombre = _cursor.getString(_cursorIndexOfNombre);
            }
            if (_cursor.isNull(_cursorIndexOfColorHex)) {
              _item.colorHex = null;
            } else {
              _item.colorHex = _cursor.getString(_cursorIndexOfColorHex);
            }
            if (_cursor.isNull(_cursorIndexOfTipo)) {
              _item.tipo = null;
            } else {
              _item.tipo = _cursor.getString(_cursorIndexOfTipo);
            }
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
