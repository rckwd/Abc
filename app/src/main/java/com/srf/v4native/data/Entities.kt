package com.srf.v4native.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "paket_cache")
data class PaketEntity(
    @PrimaryKey val uid: String, // "$status|$resi" agar resi di status berbeda tidak saling menimpa
    val resi: String,
    val orderId: String = "",
    val status: String = "",
    val sku: String = "",
    val variasi: String = "",
    val qty: String = "1",
    val toko: String = "",
    val platform: String = "",
    val kurir: String = "",
    val tanggal: String = "",
    val alasan: String = "",
    val konfirmasiFisik: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scan_records")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val resi: String,
    val jenis: String, // "KELUAR", "TARIK_BATAL", atau "RETUR"
    val waktu: Long = System.currentTimeMillis(),
    val synced: Boolean = false,
    val syncError: String = "",
    val note: String = "",
    val sku: String = "",
    val variasi: String = "",
    val qty: String = "1",
    val toko: String = "",
    val platform: String = "",
    val kurir: String = ""
)

@Entity(tableName = "sos_records")
data class SosEntity(
    @PrimaryKey val resi: String,
    val kurir: String = "",
    val platform: String = "",
    val checked: Boolean = false,
    val isRed: Boolean = false,
    val reason: String = "Menunggu Tarik & Tembak",
    val waktu: Long = System.currentTimeMillis()
)
