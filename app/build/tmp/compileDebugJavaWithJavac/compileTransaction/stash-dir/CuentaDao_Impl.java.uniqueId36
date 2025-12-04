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
import com.example.mividapp.room.entity.CuentaEntity;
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
public final class CuentaDao_Impl implements CuentaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CuentaEntity> __insertionAdapterOfCuentaEntity;

  private final EntityDeletionOrUpdateAdapter<CuentaEntity> __deletionAdapterOfCuentaEntity;

  private final EntityDeletionOrUpdateAdapter<CuentaEntity> __updateAdapterOfCuentaEntity;

  public CuentaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCuentaEntity = new EntityInsertionAdapter<CuentaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `cuentas` (`id`,`nombre`,`monto`,`saldo`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CuentaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.nombre == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.nombre);
        }
        statement.bindDouble(3, entity.monto);
        statement.bindDouble(4, entity.saldo);
      }
    };
    this.__deletionAdapterOfCuentaEntity = new EntityDeletionOrUpdateAdapter<CuentaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `cuentas` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CuentaEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfCuentaEntity = new EntityDeletionOrUpdateAdapter<CuentaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `cuentas` SET `id` = ?,`nombre` = ?,`monto` = ?,`saldo` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CuentaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.nombre == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.nombre);
        }
        statement.bindDouble(3, entity.monto);
        statement.bindDouble(4, entity.saldo);
        statement.bindLong(5, entity.id);
      }
    };
  }

  @Override
  public long insertar(final CuentaEntity c) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfCuentaEntity.insertAndReturnId(c);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void eliminar(final CuentaEntity c) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfCuentaEntity.handle(c);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void actualizar(final CuentaEntity c) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfCuentaEntity.handle(c);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int existeCuenta(final String nombre) {
    final String _sql = "SELECT COUNT(*) FROM cuentas WHERE nombre = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (nombre == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, nombre);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LiveData<List<CuentaEntity>> listarCuentasLive() {
    final String _sql = "SELECT * FROM cuentas ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"cuentas"}, false, new Callable<List<CuentaEntity>>() {
      @Override
      @Nullable
      public List<CuentaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "nombre");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfSaldo = CursorUtil.getColumnIndexOrThrow(_cursor, "saldo");
          final List<CuentaEntity> _result = new ArrayList<CuentaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CuentaEntity _item;
            _item = new CuentaEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfNombre)) {
              _item.nombre = null;
            } else {
              _item.nombre = _cursor.getString(_cursorIndexOfNombre);
            }
            _item.monto = _cursor.getDouble(_cursorIndexOfMonto);
            _item.saldo = _cursor.getDouble(_cursorIndexOfSaldo);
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
