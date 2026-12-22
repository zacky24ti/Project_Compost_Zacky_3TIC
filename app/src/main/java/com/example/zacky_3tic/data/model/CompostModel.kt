package com.example.zacky_3tic.data.model

import com.google.gson.annotations.SerializedName

data class CompostModel(
    val id: Long = 0,
    @SerializedName("nama_kompos")
    val namaKompos: String,
    @SerializedName("jenis_bahan")
    val jenisBahan: String,
    @SerializedName("tanggal_mulai")
    val tanggalMulai: String,
    @SerializedName("jumlah_bahan")
    val jumlahBahan: String,
    @SerializedName("foto_uri")
    val fotoUri: String = "",
    val status: String = "Sedang Diproses"
)
