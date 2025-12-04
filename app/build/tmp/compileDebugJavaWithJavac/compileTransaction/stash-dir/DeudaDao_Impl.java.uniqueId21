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
import com.example.mividapp.room.entity.DeudaEntity;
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
public final class DeudaDao_Impl implements DeudaDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DeudaEntity> __insertionAdapterOfDeudaEntity;

  private final EntityDeletionOrUpdateAdapter<DeudaEntity> __deletionAdapterOfDeudaEntity;

  private final EntityDeletionOrUpdateAdapter<DeudaEntity> __updateAdapterOfDeudaEntity;

  public DeudaDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDeudaEntity = new EntityInsertionAdapter<DeudaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `deudas` (`id`,`nombre`,`acreedor`,`monto`,`saldoPendiente`,`estado`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final DeudaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.nombre == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.nombre);
        }
        if (entity.acreedor == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.acreedor);
        }
        statement.bindDouble(4, entity.monto);
        statement.bindDouble(5, entity.saldoPendiente);
        if (entity.estado == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.estado);
        }
      }
    };
    this.__deletionAdapterOfDeudaEntity = new EntityDeletionOrUpdateAdapter<DeudaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `deudas` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final DeudaEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfDeudaEntity = new EntityDeletionOrUpdateAdapter<DeudaEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `deudas` SET `id` = ?,`nombre` = ?,`acreedor` = ?,`monto` = ?,`saldoPendiente` = ?,`estado` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final DeudaEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.nombre == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.nombre);
        }
        if (entity.acreedor == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.acreedor);
        }
        statement.bindDouble(4, entity.monto);
        statement.bindDouble(5, entity.saldoPendiente);
        if (entity.estado == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.estado);
        }
        statement.bindLong(7, entity.id);
      }
    };
  }

  @Override
  public long insertar(final DeudaEntity d) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfDeudaEntity.insertAndReturnId(d);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void eliminar(final DeudaEntity d) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfDeudaEntity.handle(d);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void actualizar(final DeudaEntity d) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfDeudaEntity.handle(d);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<DeudaEntity>> listarDeudasLive() {
    final String _sql = "SELECT * FROM deudas ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"deudas"}, false, new Callable<List<DeudaEntity>>() {
      @Override
      @Nullable
      public List<DeudaEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "nombre");
          final int _cursorIndexOfAcreedor = CursorUtil.getColumnIndexOrThrow(_cursor, "acreedor");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfSaldoPendiente = CursorUtil.getColumnIndexOrThrow(_cursor, "saldoPendiente");
          final int _cursorIndexOfEstado = CursorUtil.getColumnIndexOrThrow(_cursor, "estado");
          final List<DeudaEntity> _result = new ArrayList<DeudaEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DeudaEntity _item;
            _item = new DeudaEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfNombre)) {
              _item.nombre = null;
            } else {
              _item.nombre = _cursor.getString(_cursorIndexOfNombre);
            }
            if (_cursor.isNull(_cursorIndexOfAcreedor)) {
              _item.acreedor = null;
            } else {
              _item.acreedor = _cursor.getString(_cursorIndexOfAcreedor);
            }
            _item.monto = _cursor.getDouble(_cursorIndexOfMonto);
            _item.saldoPendiente = _cursor.getDouble(_cursorIndexOfSaldoPendiente);
            if (_cursor.isNull(_cursorIndexOfEstado)) {
              _item.estado = null;
            } else {
              _item.estado = _cursor.getString(_cursorIndexOfEstado);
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
