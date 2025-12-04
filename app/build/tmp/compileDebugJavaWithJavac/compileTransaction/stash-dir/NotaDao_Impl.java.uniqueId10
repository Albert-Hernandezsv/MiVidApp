package com.example.mividapp.room.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.mividapp.room.entity.NotaEntity;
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
public final class NotaDao_Impl implements NotaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<NotaEntity> __insertionAdapterOfNotaEntity;

  private final EntityDeletionOrUpdateAdapter<NotaEntity> __deletionAdapterOfNotaEntity;

  private final EntityDeletionOrUpdateAdapter<NotaEntity> __updateAdapterOfNotaEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public NotaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfNotaEntity = new EntityInsertionAdapter<NotaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `notas` (`id`,`titulo`,`contenido`,`fecha`,`categoriaId`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final NotaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.titulo == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.titulo);
        }
        if (entity.contenido == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.contenido);
        }
        statement.bindLong(4, entity.fecha);
        statement.bindLong(5, entity.categoriaId);
      }
    };
    this.__deletionAdapterOfNotaEntity = new EntityDeletionOrUpdateAdapter<NotaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `notas` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final NotaEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfNotaEntity = new EntityDeletionOrUpdateAdapter<NotaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `notas` SET `id` = ?,`titulo` = ?,`contenido` = ?,`fecha` = ?,`categoriaId` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final NotaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.titulo == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.titulo);
        }
        if (entity.contenido == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.contenido);
        }
        statement.bindLong(4, entity.fecha);
        statement.bindLong(5, entity.categoriaId);
        statement.bindLong(6, entity.id);
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM notas";
        return _query;
      }
    };
  }

  @Override
  public long insert(final NotaEntity nota) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfNotaEntity.insertAndReturnId(nota);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int delete(final NotaEntity nota) {
    __db.assertNotSuspendingTransaction();
    int _total = 0;
    __db.beginTransaction();
    try {
      _total += __deletionAdapterOfNotaEntity.handle(nota);
      __db.setTransactionSuccessful();
      return _total;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int update(final NotaEntity nota) {
    __db.assertNotSuspendingTransaction();
    int _total = 0;
    __db.beginTransaction();
    try {
      _total += __updateAdapterOfNotaEntity.handle(nota);
      __db.setTransactionSuccessful();
      return _total;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteAll() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteAll.release(_stmt);
    }
  }

  @Override
  public LiveData<List<NotaEntity>> getAllNotas() {
    final String _sql = "SELECT * FROM notas ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"notas"}, false, new Callable<List<NotaEntity>>() {
      @Override
      @Nullable
      public List<NotaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
          final int _cursorIndexOfContenido = CursorUtil.getColumnIndexOrThrow(_cursor, "contenido");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfCategoriaId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaId");
          final List<NotaEntity> _result = new ArrayList<NotaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final NotaEntity _item;
            _item = new NotaEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfTitulo)) {
              _item.titulo = null;
            } else {
              _item.titulo = _cursor.getString(_cursorIndexOfTitulo);
            }
            if (_cursor.isNull(_cursorIndexOfContenido)) {
              _item.contenido = null;
            } else {
              _item.contenido = _cursor.getString(_cursorIndexOfContenido);
            }
            _item.fecha = _cursor.getLong(_cursorIndexOfFecha);
            _item.categoriaId = _cursor.getInt(_cursorIndexOfCategoriaId);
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

  @Override
  public List<NotaEntity> getAllForSync() {
    final String _sql = "SELECT * FROM notas ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
      final int _cursorIndexOfContenido = CursorUtil.getColumnIndexOrThrow(_cursor, "contenido");
      final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
      final int _cursorIndexOfCategoriaId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaId");
      final List<NotaEntity> _result = new ArrayList<NotaEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final NotaEntity _item;
        _item = new NotaEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfTitulo)) {
          _item.titulo = null;
        } else {
          _item.titulo = _cursor.getString(_cursorIndexOfTitulo);
        }
        if (_cursor.isNull(_cursorIndexOfContenido)) {
          _item.contenido = null;
        } else {
          _item.contenido = _cursor.getString(_cursorIndexOfContenido);
        }
        _item.fecha = _cursor.getLong(_cursorIndexOfFecha);
        _item.categoriaId = _cursor.getInt(_cursorIndexOfCategoriaId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
