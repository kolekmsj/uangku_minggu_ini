package com.dony.uangku.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "kategori")
data class KategoriEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val ikon: String,
    val warna: String,
    val bawaan: Boolean = true
)

@Entity(
    tableName = "pengeluaran",
    foreignKeys = [
        ForeignKey(
            entity = KategoriEntity::class,
            parentColumns = ["id"],
            childColumns = ["kategoriId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("kategoriId"), Index("tanggal")]
)
data class PengeluaranEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggal: Long,
    val kategoriId: Long,
    val nominal: Long,
    val catatan: String? = null
)

@Entity(tableName = "budget")
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mingguMulai: Long,
    val budgetHarian: Long,
    val budgetMingguan: Long
)

@Entity(tableName = "pencapaian")
data class PencapaianEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kodeLencana: String,
    val tanggalDiraih: Long
)

@Entity(tableName = "streak")
data class StreakEntity(
    @PrimaryKey val id: Long = 1,
    val tanggalTerakhir: Long,
    val jumlahHari: Int,
    val xpTotal: Int
)
