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
import com.example.mividapp.room.entity.MensualEntity;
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
public final class MensualDao_Impl implements MensualDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MensualEntity> __insertionAdapterOfMensualEntity;

  private final EntityDeletionOrUpdateAdapter<MensualEntity> __deletionAdapterOfMensualEntity;

  private final EntityDeletionOrUpdateAdapter<MensualEntity> __updateAdapterOfMensualEntity;

  public MensualDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMensualEntity = new EntityInsertionAdapter<MensualEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `mensuales` (`id`,`concepto`,`nombre`,`activo`,`monto`,`tipo`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MensualEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.concepto == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.concepto);
        }
        if (entity.nombre == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.nombre);
        }
        final int _tmp = entity.activo ? 1 : 0;
        statement.bindLong(4, _tmp);
        statement.bindDouble(5, entity.monto);
        if (entity.tipo == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.tipo);
        }
      }
    };
    this.__deletionAdapterOfMensualEntity = new EntityDeletionOrUpdateAdapter<MensualEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `mensuales` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MensualEntity entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfMensualEntity = new EntityDeletionOrUpdateAdapter<MensualEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `mensuales` SET `id` = ?,`concepto` = ?,`nombre` = ?,`activo` = ?,`monto` = ?,`tipo` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final MensualEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.concepto == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.concepto);
        }
        if (entity.nombre == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.nombre);
        }
        final int _tmp = entity.activo ? 1 : 0;
        statement.bindLong(4, _tmp);
        statement.bindDouble(5, entity.monto);
        if (entity.tipo == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.tipo);
        }
        statement.bindLong(7, entity.id);
      }
    };
  }

  @Override
  public long insertar(final MensualEntity m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfMensualEntity.insertAndReturnId(m);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void eliminar(final MensualEntity m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfMensualEntity.handle(m);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void actualizar(final MensualEntity m) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfMensualEntity.handle(m);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public LiveData<List<MensualEntity>> listarMensualesLive() {
    final String _sql = "SELECT * FROM mensuales ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"mensuales"}, false, new Callable<List<MensualEntity>>() {
      @Override
      @Nullable
      public List<MensualEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfConcepto = CursorUtil.getColumnIndexOrThrow(_cursor, "concepto");
          final int _cursorIndexOfNombre = CursorUtil.getColumnIndexOrThrow(_cursor, "nombre");
          final int _cursorIndexOfActivo = CursorUtil.getColumnIndexOrThrow(_cursor, "activo");
          final int _cursorIndexOfMonto = CursorUtil.getColumnIndexOrThrow(_cursor, "monto");
          final int _cursorIndexOfTipo = CursorUtil.getColumnIndexOrThrow(_cursor, "tipo");
          final List<MensualEntity> _result = new ArrayList<MensualEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final MensualEntity _item;
            _item = new MensualEntity();
            _item.id = _cursor.getInt(_cursorIndexOfId);
            if (_cursor.isNull(_cursorIndexOfConcepto)) {
              _item.concepto = null;
            } else {
              _item.concepto = _cursor.getString(_cursorIndexOfConcepto);
            }
            if (_cursor.isNull(_cursorIndexOfNombre)) {
              _item.nombre = null;
            } else {
              _item.nombre = _cursor.getString(_cursorIndexOfNombre);
            }
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfActivo);
            _item.activo = _tmp != 0;
            _item.monto = _cursor.getDouble(_cursorIndexOfMonto);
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
