package com.example.zacky_3tic.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "perawatan_table")
data class PerawatanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val compostId: Int = 0,
    val tanggalPerawatan: String = "",
    val catatan: String = "",
    val kondisiKompos: String = "Lembap (Ideal)",
    val tindakan: String = "Pengadukan & Aerasi",
    val createdAt: Long = System.currentTimeMillis()
)
