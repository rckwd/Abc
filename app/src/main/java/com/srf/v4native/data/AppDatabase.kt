package com.srf.v4native.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PaketDao {
    @Query("SELECT * FROM paket_cache ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PaketEntity>>

    @Query("SELECT * FROM paket_cache WHERE UPPER(resi) = UPPER(:resi)")
    suspend fun findAllByResi(resi: String): List<PaketEntity>

    @Query("SELECT * FROM paket_cache WHERE status = 'Dicetak' AND UPPER(resi) IN (:resis)")
    suspend fun findDicetakByResis(resis: List<String>): List<PaketEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PaketEntity>)

    @Query("DELETE FROM paket_cache")
    suspend fun clearAll()

    @Query("DELETE FROM paket_cache WHERE UPPER(resi) IN (:resis)")
    suspend fun deleteByResis(resis: List<String>)

    @Query("DELETE FROM paket_cache WHERE uid IN (:uids)")
    suspend fun deleteByUids(uids: List<String>)

    @Query("DELETE FROM paket_cache WHERE status = 'Dicetak' OR (status = 'Batal' AND TRIM(UPPER(konfirmasiFisik)) IN ('', '-', '—', '–', '−', 'TIDAK DIKIRIM', 'BELUM DIKIRIM'))")
    suspend fun clearKirimSlice()

    @Query("DELETE FROM paket_cache WHERE (status IN ('Gagal Kirim', 'Retur') AND TRIM(UPPER(konfirmasiFisik)) != 'SUDAH KEMBALI') OR (status = 'Batal' AND TRIM(UPPER(konfirmasiFisik)) = 'BELUM KEMBALI')")
    suspend fun clearReturSlice()

    @Transaction
    suspend fun replaceAll(items: List<PaketEntity>) {
        clearAll()
        if (items.isNotEmpty()) upsertAll(items)
    }

    @Transaction
    suspend fun replaceByResi(items: List<PaketEntity>) {
        if (items.isEmpty()) return
        val resis = items.map { it.resi.uppercase() }.distinct()
        resis.chunked(450).forEach { deleteByResis(it) }
        upsertAll(items)
    }

    @Transaction
    suspend fun syncKirimSlice(items: List<PaketEntity>) {
        clearKirimSlice()
        if (items.isNotEmpty()) {
            val resis = items.map { it.resi.uppercase() }.distinct()
            resis.chunked(450).forEach { deleteByResis(it) }
            upsertAll(items)
        }
    }

    @Transaction
    suspend fun syncReturSlice(items: List<PaketEntity>) {
        clearReturSlice()
        if (items.isNotEmpty()) {
            val resis = items.map { it.resi.uppercase() }.distinct()
            resis.chunked(450).forEach { deleteByResis(it) }
            upsertAll(items)
        }
    }

    @Query("UPDATE paket_cache SET konfirmasiFisik = 'SUDAH KEMBALI' WHERE UPPER(resi) IN (:resis)")
    suspend fun markReturned(resis: List<String>)

    @Transaction
    suspend fun markKeluar(resis: List<String>) {
        if (resis.isEmpty()) return
        val upper = resis.map { it.uppercase() }.distinct()
        val now = System.currentTimeMillis()
        val toMove = mutableListOf<PaketEntity>()
        upper.chunked(450).forEach { chunk ->
            toMove.addAll(findDicetakByResis(chunk))
        }
        if (toMove.isEmpty()) return
        toMove.map { it.uid }.chunked(450).forEach { deleteByUids(it) }
        val moved = toMove.map {
            it.copy(
                uid = "Keluar|${it.resi}",
                status = "Keluar",
                updatedAt = now
            )
        }
        upsertAll(moved)
    }
}

@Dao
interface ScanDao {
    @Query("SELECT * FROM scan_records ORDER BY waktu DESC")
    fun observeAll(): Flow<List<ScanEntity>>

    @Query("SELECT * FROM scan_records WHERE jenis = :jenis AND synced = 0 ORDER BY waktu ASC")
    suspend fun getPendingByJenis(jenis: String): List<ScanEntity>

    @Query("SELECT * FROM scan_records WHERE synced = 0 ORDER BY waktu ASC")
    suspend fun getAllPending(): List<ScanEntity>

    @Query("SELECT * FROM scan_records WHERE UPPER(resi) = UPPER(:resi) AND jenis = :jenis LIMIT 1")
    suspend fun findByResiAndJenis(resi: String, jenis: String): ScanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ScanEntity): Long

    @Query("UPDATE scan_records SET synced = 1, syncError = '' WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<Long>)

    @Query("UPDATE scan_records SET syncError = :error WHERE id IN (:ids)")
    suspend fun markError(ids: List<Long>, error: String)

    @Query("DELETE FROM scan_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM scan_records")
    suspend fun clearAll()
}

@Dao
interface SosDao {
    @Query("SELECT * FROM sos_records ORDER BY waktu DESC")
    fun observeAll(): Flow<List<SosEntity>>

    @Query("SELECT * FROM sos_records ORDER BY waktu DESC")
    suspend fun getAll(): List<SosEntity>

    @Query("SELECT * FROM sos_records WHERE UPPER(resi) = UPPER(:resi) LIMIT 1")
    suspend fun findByResi(resi: String): SosEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SosEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SosEntity>)

    @Query("DELETE FROM sos_records WHERE UPPER(resi) = UPPER(:resi)")
    suspend fun deleteByResi(resi: String)

    @Query("DELETE FROM sos_records")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAll(items: List<SosEntity>) {
        clearAll()
        if (items.isNotEmpty()) upsertAll(items)
    }
}

@Database(
    entities = [PaketEntity::class, ScanEntity::class, SosEntity::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun paketDao(): PaketDao
    abstract fun scanDao(): ScanDao
    abstract fun sosDao(): SosDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "srf_v4_native.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
