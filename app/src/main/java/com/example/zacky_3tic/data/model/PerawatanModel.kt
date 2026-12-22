package com.example.zacky_3tic.data.model

import com.google.gson.annotations.SerializedName

data class PerawatanModel(
    val id: Long = 0,
    @SerializedName("compost_id")
    val compostId: Int,
    @SerializedName("tanggal_perawatan")
    val tanggalPerawatan: String,
    val catatan: String,
    @SerializedName("kondisi_kompos")
    val kondisiKompos: String = "Lembap (Ideal)",
    val tindakan: String = "Pengadukan & Aerasi"
)
