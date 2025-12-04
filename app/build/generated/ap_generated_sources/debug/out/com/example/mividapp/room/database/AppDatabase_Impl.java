package com.example.mividapp.room.database;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.example.mividapp.room.dao.ActividadDao;
import com.example.mividapp.room.dao.ActividadDao_Impl;
import com.example.mividapp.room.dao.CategoriaDao;
import com.example.mividapp.room.dao.CategoriaDao_Impl;
import com.example.mividapp.room.dao.CuentaDao;
import com.example.mividapp.room.dao.CuentaDao_Impl;
import com.example.mividapp.room.dao.DeudaDao;
import com.example.mividapp.room.dao.DeudaDao_Impl;
import com.example.mividapp.room.dao.MensualDao;
import com.example.mividapp.room.dao.MensualDao_Impl;
import com.example.mividapp.room.dao.MovimientoDao;
import com.example.mividapp.room.dao.MovimientoDao_Impl;
import com.example.mividapp.room.dao.NotaDao;
import com.example.mividapp.room.dao.NotaDao_Impl;
import com.example.mividapp.room.dao.PendingSyncDao;
import com.example.mividapp.room.dao.PendingSyncDao_Impl;
import com.example.mividapp.room.dao.UsuarioDao;
import com.example.mividapp.room.dao.UsuarioDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile ActividadDao _actividadDao;

  private volatile CategoriaDao _categoriaDao;

  private volatile NotaDao _notaDao;

  private volatile CuentaDao _cuentaDao;

  private volatile DeudaDao _deudaDao;

  private volatile MovimientoDao _movimientoDao;

  private volatile MensualDao _mensualDao;

  private volatile UsuarioDao _usuarioDao;

  private volatile PendingSyncDao _pendingSyncDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `actividades` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `titulo` TEXT, `descripcion` TEXT, `fecha` TEXT, `terminada` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `categorias` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `colorHex` TEXT, `tipo` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `notas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `titulo` TEXT, `contenido` TEXT, `fecha` INTEGER NOT NULL, `categoriaId` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `cuentas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `monto` REAL NOT NULL, `saldo` REAL NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `deudas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `nombre` TEXT, `acreedor` TEXT, `monto` REAL NOT NULL, `saldoPendiente` REAL NOT NULL, `estado` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `movimientos` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `concepto` TEXT, `monto` REAL NOT NULL, `tipo` TEXT NOT NULL, `cuentaId` INTEGER NOT NULL, `deudaId` INTEGER, `fecha` INTEGER NOT NULL, `cuentaDestinoId` INTEGER NOT NULL, `categoriaId` INTEGER NOT NULL, `nota` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `mensuales` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `concepto` TEXT, `nombre` TEXT, `activo` INTEGER NOT NULL, `monto` REAL NOT NULL, `tipo` TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `user` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `username` TEXT NOT NULL, `email` TEXT NOT NULL, `password_hash` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `pending_sync` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` TEXT NOT NULL, `payload_json` TEXT NOT NULL, `created_at` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '6dfae4c839ddc6511493d4de2cecc955')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `actividades`");
        db.execSQL("DROP TABLE IF EXISTS `categorias`");
        db.execSQL("DROP TABLE IF EXISTS `notas`");
        db.execSQL("DROP TABLE IF EXISTS `cuentas`");
        db.execSQL("DROP TABLE IF EXISTS `deudas`");
        db.execSQL("DROP TABLE IF EXISTS `movimientos`");
        db.execSQL("DROP TABLE IF EXISTS `mensuales`");
        db.execSQL("DROP TABLE IF EXISTS `user`");
        db.execSQL("DROP TABLE IF EXISTS `pending_sync`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsActividades = new HashMap<String, TableInfo.Column>(5);
        _columnsActividades.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActividades.put("titulo", new TableInfo.Column("titulo", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActividades.put("descripcion", new TableInfo.Column("descripcion", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActividades.put("fecha", new TableInfo.Column("fecha", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsActividades.put("terminada", new TableInfo.Column("terminada", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysActividades = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesActividades = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoActividades = new TableInfo("actividades", _columnsActividades, _foreignKeysActividades, _indicesActividades);
        final TableInfo _existingActividades = TableInfo.read(db, "actividades");
        if (!_infoActividades.equals(_existingActividades)) {
          return new RoomOpenHelper.ValidationResult(false, "actividades(com.example.mividapp.room.entity.ActividadEntity).\n"
                  + " Expected:\n" + _infoActividades + "\n"
                  + " Found:\n" + _existingActividades);
        }
        final HashMap<String, TableInfo.Column> _columnsCategorias = new HashMap<String, TableInfo.Column>(4);
        _columnsCategorias.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategorias.put("nombre", new TableInfo.Column("nombre", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategorias.put("colorHex", new TableInfo.Column("colorHex", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCategorias.put("tipo", new TableInfo.Column("tipo", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCategorias = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCategorias = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCategorias = new TableInfo("categorias", _columnsCategorias, _foreignKeysCategorias, _indicesCategorias);
        final TableInfo _existingCategorias = TableInfo.read(db, "categorias");
        if (!_infoCategorias.equals(_existingCategorias)) {
          return new RoomOpenHelper.ValidationResult(false, "categorias(com.example.mividapp.room.entity.CategoriaEntity).\n"
                  + " Expected:\n" + _infoCategorias + "\n"
                  + " Found:\n" + _existingCategorias);
        }
        final HashMap<String, TableInfo.Column> _columnsNotas = new HashMap<String, TableInfo.Column>(5);
        _columnsNotas.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNotas.put("titulo", new TableInfo.Column("titulo", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNotas.put("contenido", new TableInfo.Column("contenido", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNotas.put("fecha", new TableInfo.Column("fecha", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsNotas.put("categoriaId", new TableInfo.Column("categoriaId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysNotas = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesNotas = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoNotas = new TableInfo("notas", _columnsNotas, _foreignKeysNotas, _indicesNotas);
        final TableInfo _existingNotas = TableInfo.read(db, "notas");
        if (!_infoNotas.equals(_existingNotas)) {
          return new RoomOpenHelper.ValidationResult(false, "notas(com.example.mividapp.room.entity.NotaEntity).\n"
                  + " Expected:\n" + _infoNotas + "\n"
                  + " Found:\n" + _existingNotas);
        }
        final HashMap<String, TableInfo.Column> _columnsCuentas = new HashMap<String, TableInfo.Column>(4);
        _columnsCuentas.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCuentas.put("nombre", new TableInfo.Column("nombre", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCuentas.put("monto", new TableInfo.Column("monto", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCuentas.put("saldo", new TableInfo.Column("saldo", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCuentas = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCuentas = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCuentas = new TableInfo("cuentas", _columnsCuentas, _foreignKeysCuentas, _indicesCuentas);
        final TableInfo _existingCuentas = TableInfo.read(db, "cuentas");
        if (!_infoCuentas.equals(_existingCuentas)) {
          return new RoomOpenHelper.ValidationResult(false, "cuentas(com.example.mividapp.room.entity.CuentaEntity).\n"
                  + " Expected:\n" + _infoCuentas + "\n"
                  + " Found:\n" + _existingCuentas);
        }
        final HashMap<String, TableInfo.Column> _columnsDeudas = new HashMap<String, TableInfo.Column>(6);
        _columnsDeudas.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeudas.put("nombre", new TableInfo.Column("nombre", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeudas.put("acreedor", new TableInfo.Column("acreedor", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeudas.put("monto", new TableInfo.Column("monto", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeudas.put("saldoPendiente", new TableInfo.Column("saldoPendiente", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDeudas.put("estado", new TableInfo.Column("estado", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDeudas = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesDeudas = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoDeudas = new TableInfo("deudas", _columnsDeudas, _foreignKeysDeudas, _indicesDeudas);
        final TableInfo _existingDeudas = TableInfo.read(db, "deudas");
        if (!_infoDeudas.equals(_existingDeudas)) {
          return new RoomOpenHelper.ValidationResult(false, "deudas(com.example.mividapp.room.entity.DeudaEntity).\n"
                  + " Expected:\n" + _infoDeudas + "\n"
                  + " Found:\n" + _existingDeudas);
        }
        final HashMap<String, TableInfo.Column> _columnsMovimientos = new HashMap<String, TableInfo.Column>(10);
        _columnsMovimientos.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("concepto", new TableInfo.Column("concepto", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("monto", new TableInfo.Column("monto", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("tipo", new TableInfo.Column("tipo", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("cuentaId", new TableInfo.Column("cuentaId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("deudaId", new TableInfo.Column("deudaId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("fecha", new TableInfo.Column("fecha", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("cuentaDestinoId", new TableInfo.Column("cuentaDestinoId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("categoriaId", new TableInfo.Column("categoriaId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMovimientos.put("nota", new TableInfo.Column("nota", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMovimientos = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMovimientos = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMovimientos = new TableInfo("movimientos", _columnsMovimientos, _foreignKeysMovimientos, _indicesMovimientos);
        final TableInfo _existingMovimientos = TableInfo.read(db, "movimientos");
        if (!_infoMovimientos.equals(_existingMovimientos)) {
          return new RoomOpenHelper.ValidationResult(false, "movimientos(com.example.mividapp.room.entity.MovimientoEntity).\n"
                  + " Expected:\n" + _infoMovimientos + "\n"
                  + " Found:\n" + _existingMovimientos);
        }
        final HashMap<String, TableInfo.Column> _columnsMensuales = new HashMap<String, TableInfo.Column>(6);
        _columnsMensuales.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMensuales.put("concepto", new TableInfo.Column("concepto", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMensuales.put("nombre", new TableInfo.Column("nombre", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMensuales.put("activo", new TableInfo.Column("activo", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMensuales.put("monto", new TableInfo.Column("monto", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsMensuales.put("tipo", new TableInfo.Column("tipo", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysMensuales = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesMensuales = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoMensuales = new TableInfo("mensuales", _columnsMensuales, _foreignKeysMensuales, _indicesMensuales);
        final TableInfo _existingMensuales = TableInfo.read(db, "mensuales");
        if (!_infoMensuales.equals(_existingMensuales)) {
          return new RoomOpenHelper.ValidationResult(false, "mensuales(com.example.mividapp.room.entity.MensualEntity).\n"
                  + " Expected:\n" + _infoMensuales + "\n"
                  + " Found:\n" + _existingMensuales);
        }
        final HashMap<String, TableInfo.Column> _columnsUser = new HashMap<String, TableInfo.Column>(4);
        _columnsUser.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUser.put("username", new TableInfo.Column("username", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUser.put("email", new TableInfo.Column("email", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUser.put("password_hash", new TableInfo.Column("password_hash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUser = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUser = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUser = new TableInfo("user", _columnsUser, _foreignKeysUser, _indicesUser);
        final TableInfo _existingUser = TableInfo.read(db, "user");
        if (!_infoUser.equals(_existingUser)) {
          return new RoomOpenHelper.ValidationResult(false, "user(com.example.mividapp.room.entity.UsuarioEntity).\n"
                  + " Expected:\n" + _infoUser + "\n"
                  + " Found:\n" + _existingUser);
        }
        final HashMap<String, TableInfo.Column> _columnsPendingSync = new HashMap<String, TableInfo.Column>(4);
        _columnsPendingSync.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingSync.put("type", new TableInfo.Column("type", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingSync.put("payload_json", new TableInfo.Column("payload_json", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsPendingSync.put("created_at", new TableInfo.Column("created_at", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysPendingSync = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesPendingSync = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoPendingSync = new TableInfo("pending_sync", _columnsPendingSync, _foreignKeysPendingSync, _indicesPendingSync);
        final TableInfo _existingPendingSync = TableInfo.read(db, "pending_sync");
        if (!_infoPendingSync.equals(_existingPendingSync)) {
          return new RoomOpenHelper.ValidationResult(false, "pending_sync(com.example.mividapp.room.entity.PendingSyncEntity).\n"
                  + " Expected:\n" + _infoPendingSync + "\n"
                  + " Found:\n" + _existingPendingSync);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "6dfae4c839ddc6511493d4de2cecc955", "d155a018cb2ba355fa11ab63c15ee495");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "actividades","categorias","notas","cuentas","deudas","movimientos","mensuales","user","pending_sync");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `actividades`");
      _db.execSQL("DELETE FROM `categorias`");
      _db.execSQL("DELETE FROM `notas`");
      _db.execSQL("DELETE FROM `cuentas`");
      _db.execSQL("DELETE FROM `deudas`");
      _db.execSQL("DELETE FROM `movimientos`");
      _db.execSQL("DELETE FROM `mensuales`");
      _db.execSQL("DELETE FROM `user`");
      _db.execSQL("DELETE FROM `pending_sync`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(ActividadDao.class, ActividadDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CategoriaDao.class, CategoriaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(NotaDao.class, NotaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CuentaDao.class, CuentaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(DeudaDao.class, DeudaDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MovimientoDao.class, MovimientoDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(MensualDao.class, MensualDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UsuarioDao.class, UsuarioDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(PendingSyncDao.class, PendingSyncDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public ActividadDao actividadDao() {
    if (_actividadDao != null) {
      return _actividadDao;
    } else {
      synchronized(this) {
        if(_actividadDao == null) {
          _actividadDao = new ActividadDao_Impl(this);
        }
        return _actividadDao;
      }
    }
  }

  @Override
  public CategoriaDao categoriaDao() {
    if (_categoriaDao != null) {
      return _categoriaDao;
    } else {
      synchronized(this) {
        if(_categoriaDao == null) {
          _categoriaDao = new CategoriaDao_Impl(this);
        }
        return _categoriaDao;
      }
    }
  }

  @Override
  public NotaDao notaDao() {
    if (_notaDao != null) {
      return _notaDao;
    } else {
      synchronized(this) {
        if(_notaDao == null) {
          _notaDao = new NotaDao_Impl(this);
        }
        return _notaDao;
      }
    }
  }

  @Override
  public CuentaDao cuentaDao() {
    if (_cuentaDao != null) {
      return _cuentaDao;
    } else {
      synchronized(this) {
        if(_cuentaDao == null) {
          _cuentaDao = new CuentaDao_Impl(this);
        }
        return _cuentaDao;
      }
    }
  }

  @Override
  public DeudaDao deudaDao() {
    if (_deudaDao != null) {
      return _deudaDao;
    } else {
      synchronized(this) {
        if(_deudaDao == null) {
          _deudaDao = new DeudaDao_Impl(this);
        }
        return _deudaDao;
      }
    }
  }

  @Override
  public MovimientoDao movimientoDao() {
    if (_movimientoDao != null) {
      return _movimientoDao;
    } else {
      synchronized(this) {
        if(_movimientoDao == null) {
          _movimientoDao = new MovimientoDao_Impl(this);
        }
        return _movimientoDao;
      }
    }
  }

  @Override
  public MensualDao mensualDao() {
    if (_mensualDao != null) {
      return _mensualDao;
    } else {
      synchronized(this) {
        if(_mensualDao == null) {
          _mensualDao = new MensualDao_Impl(this);
        }
        return _mensualDao;
      }
    }
  }

  @Override
  public UsuarioDao usuarioDao() {
    if (_usuarioDao != null) {
      return _usuarioDao;
    } else {
      synchronized(this) {
        if(_usuarioDao == null) {
          _usuarioDao = new UsuarioDao_Impl(this);
        }
        return _usuarioDao;
      }
    }
  }

  @Override
  public PendingSyncDao pendingSyncDao() {
    if (_pendingSyncDao != null) {
      return _pendingSyncDao;
    } else {
      synchronized(this) {
        if(_pendingSyncDao == null) {
          _pendingSyncDao = new PendingSyncDao_Impl(this);
        }
        return _pendingSyncDao;
      }
    }
  }
}
