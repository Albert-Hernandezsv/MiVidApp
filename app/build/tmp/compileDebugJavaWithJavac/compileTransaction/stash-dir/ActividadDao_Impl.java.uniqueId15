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
import com.example.mividapp.room.entity.ActividadEntity;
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
public final class ActividadDao_Impl implements ActividadDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ActividadEntity> __insertionAdapterOfActividadEntity;

  private final EntityDeletionOrUpdateAdapter<ActividadEntity> __deletionAdapterOfActividadEntity;

  private final EntityDeletionOrUpdateAdapter<ActividadEntity> __updateAdapterOfActividadEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public ActividadDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfActividadEntity = new EntityInsertionAdapter<ActividadEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `actividades` (`id`,`titulo`,`descripcion`,`fecha`,`terminada`) VALUES (nullif(?, 0),?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ActividadEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.titulo == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.titulo);
        }
        if (entity.descripcion == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.descripcion);
        }
        if (entity.fecha == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.fecha);
        }
        final int _tmp = entity.terminada ? 1 : 0;
        statement.bindLong(5, _tmp);
      }
    };
    this.__deletionAdapterOfActividadEntity = new EntityDeletionOrUpdateAdapter<ActividadEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `actividades` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ActividadEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfActividadEntity = new EntityDeletionOrUpdateAdapter<ActividadEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `actividades` SET `id` = ?,`titulo` = ?,`descripcion` = ?,`fecha` = ?,`terminada` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ActividadEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.titulo == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.titulo);
        }
        if (entity.descripcion == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.descripcion);
        }
        if (entity.fecha == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.fecha);
        }
        final int _tmp = entity.terminada ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.id);
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM actividades";
        return _query;
      }
    };
  }

  @Override
  public long insert(final ActividadEntity actividad) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfActividadEntity.insertAndReturnId(actividad);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int delete(final ActividadEntity actividad) {
    __db.assertNotSuspendingTransaction();
    int _total = 0;
    __db.beginTransaction();
    try {
      _total += __deletionAdapterOfActividadEntity.handle(actividad);
      __db.setTransactionSuccessful();
      return _total;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int update(final ActividadEntity actividad) {
    __db.assertNotSuspendingTransaction();
    int _total = 0;
    __db.beginTransaction();
    try {
      _total += __updateAdapterOfActividadEntity.handle(actividad);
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
  public LiveData<List<ActividadEntity>> getAllActividades() {
    final String _sql = "SELECT * FROM actividades ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"actividades"}, false, new Callable<List<ActividadEntity>>() {
      @Override
      @Nullable
      public List<ActividadEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
          final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfTerminada = CursorUtil.getColumnIndexOrThrow(_cursor, "terminada");
          final List<ActividadEntity> _result = new ArrayList<ActividadEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ActividadEntity _item;
            final String _tmpTitulo;
            if (_cursor.isNull(_cursorIndexOfTitulo)) {
              _tmpTitulo = null;
            } else {
              _tmpTitulo = _cursor.getString(_cursorIndexOfTitulo);
            }
            final String _tmpDescripcion;
            if (_cursor.isNull(_cursorIndexOfDescripcion)) {
              _tmpDescripcion = null;
            } else {
              _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
            }
            final String _tmpFecha;
            if (_cursor.isNull(_cursorIndexOfFecha)) {
              _tmpFecha = null;
            } else {
              _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
            }
            _item = new ActividadEntity(_tmpTitulo,_tmpDescripcion,_tmpFecha);
            _item.id = _cursor.getInt(_cursorIndexOfId);
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfTerminada);
            _item.terminada = _tmp != 0;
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
  public List<ActividadEntity> getAllForSync() {
    final String _sql = "SELECT * FROM actividades ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitulo = CursorUtil.getColumnIndexOrThrow(_cursor, "titulo");
      final int _cursorIndexOfDescripcion = CursorUtil.getColumnIndexOrThrow(_cursor, "descripcion");
      final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
      final int _cursorIndexOfTerminada = CursorUtil.getColumnIndexOrThrow(_cursor, "terminada");
      final List<ActividadEntity> _result = new ArrayList<ActividadEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ActividadEntity _item;
        final String _tmpTitulo;
        if (_cursor.isNull(_cursorIndexOfTitulo)) {
          _tmpTitulo = null;
        } else {
          _tmpTitulo = _cursor.getString(_cursorIndexOfTitulo);
        }
        final String _tmpDescripcion;
        if (_cursor.isNull(_cursorIndexOfDescripcion)) {
          _tmpDescripcion = null;
        } else {
          _tmpDescripcion = _cursor.getString(_cursorIndexOfDescripcion);
        }
        final String _tmpFecha;
        if (_cursor.isNull(_cursorIndexOfFecha)) {
          _tmpFecha = null;
        } else {
          _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
        }
        _item = new ActividadEntity(_tmpTitulo,_tmpDescripcion,_tmpFecha);
        _item.id = _cursor.getInt(_cursorIndexOfId);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfTerminada);
        _item.terminada = _tmp != 0;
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
