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
import com.example.mividapp.room.entity.MovimientoEntity;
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
public final class MovimientoDao_Impl implements MovimientoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MovimientoEntity> __insertionAdapterOfMovimientoEntity;

  private final EntityDeletionOrUpdateAdapter<MovimientoEntity> __deletionAdapterOfMovimientoEntity;

  private final EntityDeletionOrUpdateAdapter<MovimientoEntity> __updateAdapterOfMovimientoEntity;

  public MovimientoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMovimientoEntity = new EntityInsertionAdapter<MovimientoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `movimientos` (`id`,`concepto`,`monto`,`tipo`,`cuentaId`,`deudaId`,`fecha`,`cuentaDestinoId`,`categoriaId`,`nota`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MovimientoEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.concepto == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.concepto);
        }
        statement.bindDouble(3, entity.monto);
        if (entity.tipo == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.tipo);
        }
        statement.bindLong(5, entity.cuentaId);
        if (entity.deudaId == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.deudaId);
        }
        statement.bindLong(7, entity.fecha);
        statement.bindLong(8, entity.cuentaDestinoId);
        statement.bindLong(9, entity.categoriaId);
        if (entity.nota == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.nota);
        }
      }
    };
    this.__deletionAdapterOfMovimientoEntity = new EntityDeletionOrUpdateAdapter<MovimientoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `movimientos` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MovimientoEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfMovimientoEntity = new EntityDeletionOrUpdateAdapter<MovimientoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `movimientos` SET `id` = ?,`concepto` = ?,`monto` = ?,`tipo` = ?,`cuentaId` = ?,`deudaId` = ?,`fecha` = ?,`cuentaDestinoId` = ?,`categoriaId` = ?,`nota` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MovimientoEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.concepto == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.concepto);
        }
        statement.bindDouble(3, entity.monto);
        if (entity.tipo == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.tipo);
        }
        statement.bindLong(5, entity.cuentaId);
        if (entity.deudaId == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.deudaId);
        }
        statement.bindLong(7, entity.fecha);
        statement.bindLong(8, entity.cuentaDestinoId);
        statement.bindLong(9, entity.categoriaId);
        if (entity.nota == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.nota);
        }
        statement.bindLong(11, entity.id);
      }
    };
  }

  @Override
  public long insertar(final MovimientoEntity m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfMovimientoEntity.insertAndReturnId(m);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void eliminar(final MovimientoEntity m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfMovimientoEntity.handle(m);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void actualizar(final MovimientoEntity m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfMovimientoEntity.handle(m);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<MovimientoEntity>> obtenerMovimientos() {
    final String _sql = "SELECT * FROM movimientos ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"movimientos"}, false, new Callable<List<MovimientoEntity>>() {
      @Override
      @Nullable
      public List<MovimientoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfConcepto = CursorUtil.getColumnIndexOrThrow(_cursor, "concepto");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final int _cursorIndexOfCuentaId = CursorUtil.getColumnIndexOrThrow(_cursor, "cuentaId");
          final int _cursorIndexOfDeudaId = CursorUtil.getColumnIndexOrThrow(_cursor, "deudaId");
          final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
          final int _cursorIndexOfCuentaDestinoId = CursorUtil.getColumnIndexOrThrow(_cursor, "cuentaDestinoId");
          final int _cursorIndexOfCategoriaId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaId");
          final int _cursorIndexOfNota = CursorUtil.getColumnIndexOrThrow(_cursor, "nota");
          final List<MovimientoEntity> _result = new ArrayList<MovimientoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MovimientoEntity _item;
            _item = new MovimientoEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfConcepto)) {
              _item.concepto = null;
            } else {
              _item.concepto = _cursor.getString(_cursorIndexOfConcepto);
            }
            _item.monto = _cursor.getDouble(_cursorIndexOfMonto);
            if (_cursor.isNull(_cursorIndexOfTipo)) {
              _item.tipo = null;
            } else {
              _item.tipo = _cursor.getString(_cursorIndexOfTipo);
            }
            _item.cuentaId = _cursor.getInt(_cursorIndexOfCuentaId);
            if (_cursor.isNull(_cursorIndexOfDeudaId)) {
              _item.deudaId = null;
            } else {
              _item.deudaId = _cursor.getInt(_cursorIndexOfDeudaId);
            }
            _item.fecha = _cursor.getLong(_cursorIndexOfFecha);
            _item.cuentaDestinoId = _cursor.getInt(_cursorIndexOfCuentaDestinoId);
            _item.categoriaId = _cursor.getInt(_cursorIndexOfCategoriaId);
            if (_cursor.isNull(_cursorIndexOfNota)) {
              _item.nota = null;
            } else {
              _item.nota = _cursor.getString(_cursorIndexOfNota);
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

  @Override
  public List<MovimientoEntity> obtenerMovimientosSinLive() {
    final String _sql = "SELECT * FROM movimientos ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfConcepto = CursorUtil.getColumnIndexOrThrow(_cursor, "concepto");
      final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
      final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
      final int _cursorIndexOfCuentaId = CursorUtil.getColumnIndexOrThrow(_cursor, "cuentaId");
      final int _cursorIndexOfDeudaId = CursorUtil.getColumnIndexOrThrow(_cursor, "deudaId");
      final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
      final int _cursorIndexOfCuentaDestinoId = CursorUtil.getColumnIndexOrThrow(_cursor, "cuentaDestinoId");
      final int _cursorIndexOfCategoriaId = CursorUtil.getColumnIndexOrThrow(_cursor, "categoriaId");
      final int _cursorIndexOfNota = CursorUtil.getColumnIndexOrThrow(_cursor, "nota");
      final List<MovimientoEntity> _result = new ArrayList<MovimientoEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final MovimientoEntity _item;
        _item = new MovimientoEntity();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfConcepto)) {
          _item.concepto = null;
        } else {
          _item.concepto = _cursor.getString(_cursorIndexOfConcepto);
        }
        _item.monto = _cursor.getDouble(_cursorIndexOfMonto);
        if (_cursor.isNull(_cursorIndexOfTipo)) {
          _item.tipo = null;
        } else {
          _item.tipo = _cursor.getString(_cursorIndexOfTipo);
        }
        _item.cuentaId = _cursor.getInt(_cursorIndexOfCuentaId);
        if (_cursor.isNull(_cursorIndexOfDeudaId)) {
          _item.deudaId = null;
        } else {
          _item.deudaId = _cursor.getInt(_cursorIndexOfDeudaId);
        }
        _item.fecha = _cursor.getLong(_cursorIndexOfFecha);
        _item.cuentaDestinoId = _cursor.getInt(_cursorIndexOfCuentaDestinoId);
        _item.categoriaId = _cursor.getInt(_cursorIndexOfCategoriaId);
        if (_cursor.isNull(_cursorIndexOfNota)) {
          _item.nota = null;
        } else {
          _item.nota = _cursor.getString(_cursorIndexOfNota);
        }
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
