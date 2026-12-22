package com.example.zacky_3tic.Panduan

data class PanduanItemModel(
    val title: String,
    val keterangan: String,
    val sumber: String,
    val url: String = "https://www.kompas.com"
)
