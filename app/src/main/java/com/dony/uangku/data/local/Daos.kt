package com.dony.uangku.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class PengeluaranDenganKategori(
    @Embedded val pengeluaran: PengeluaranEntity,
    @Relation(
        parentColumn = "kategoriId",
        entityColumn = "id"
    )
    val kategori: KategoriEntity
)

@Dao
interface UangkuDao {
    @Query("SELECT * FROM kategori ORDER BY id ASC")
    fun observeAllKategori(): Flow<List<KategoriEntity>>

    @Query("SELECT COUNT(*) FROM kategori")
    suspend fun countKategori(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllKategori(items: List<KategoriEntity>)

    @Insert
    suspend fun insertPengeluaran(item: PengeluaranEntity): Long

    @Delete
    suspend fun deletePengeluaran(item: PengeluaranEntity)

    @Transaction
    @Query("SELECT * FROM pengeluaran WHERE tanggal BETWEEN :startEpoch AND :endEpoch ORDER BY tanggal DESC, id DESC")
    fun observePengeluaranRange(startEpoch: Long, endEpoch: Long): Flow<List<PengeluaranDenganKategori>>

    @Transaction
    @Query("SELECT * FROM pengeluaran WHERE tanggal BETWEEN :startEpoch AND :endEpoch ORDER BY tanggal DESC")
    suspend fun getPengeluaranRangeOnce(startEpoch: Long, endEpoch: Long): List<PengeluaranDenganKategori>

    @Query("SELECT COALESCE(SUM(nominal), 0) FROM pengeluaran WHERE tanggal BETWEEN :startEpoch AND :endEpoch")
    fun observeTotalRange(startEpoch: Long, endEpoch: Long): Flow<Long>

    @Query("SELECT COALESCE(SUM(nominal), 0) FROM pengeluaran WHERE tanggal BETWEEN :startEpoch AND :endEpoch")
    suspend fun getTotalRangeOnce(startEpoch: Long, endEpoch: Long): Long

    @Query("SELECT * FROM budget WHERE mingguMulai = :mingguMulai LIMIT 1")
    fun observeBudgetMinggu(mingguMulai: Long): Flow<BudgetEntity?>

    @Query("SELECT * FROM budget WHERE mingguMulai = :mingguMulai LIMIT 1")
    suspend fun getBudgetMingguOnce(mingguMulai: Long): BudgetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity)

    @Query("SELECT * FROM streak WHERE id = 1 LIMIT 1")
    fun observeStreak(): Flow<StreakEntity?>

    @Query("SELECT * FROM streak WHERE id = 1 LIMIT 1")
    suspend fun getStreakOnce(): StreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreak(streak: StreakEntity)

    @Query("SELECT * FROM pencapaian ORDER BY tanggalDiraih DESC")
    fun observePencapaian(): Flow<List<PencapaianEntity>>

    @Query("SELECT COUNT(*) FROM pencapaian WHERE kodeLencana = :kode")
    suspend fun hasLencana(kode: String): Int

    @Insert
    suspend fun insertPencapaian(item: PencapaianEntity)
}
