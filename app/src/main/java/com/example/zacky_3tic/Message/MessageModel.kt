package com.example.zacky_3tic.Message

// code yg ditambahkan: model data untuk setiap pesan
data class MessageModel(
    val senderName: String,
    val messageText: String,
    val avatarUrl: String
)