package com.example.mividapp.room.entity;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pending_sync")
public class PendingSyncEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    @NonNull
    @ColumnInfo(name = "type") public String type;
    @NonNull @ColumnInfo(name = "payload_json") public String payloadJson;
    @NonNull @ColumnInfo(name = "created_at") public long createdAt;
}
