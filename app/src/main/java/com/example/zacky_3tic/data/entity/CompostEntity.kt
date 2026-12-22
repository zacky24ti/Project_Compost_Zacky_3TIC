package com.example.zacky_3tic.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "compost_table")
data class CompostEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val namaKompos: String = "Kompos Rumah",
    val jenisBahan: String = "Sisa sayuran & buah",
    val tanggalMulai: String = "01/12/2026",
    val jumlahBahan: String = "2 kg",
    val fotoUri: String = "",
    val status: String = "Sedang Diproses",
    val createdAt: Long = System.currentTimeMillis()
)
