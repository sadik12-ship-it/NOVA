package com.sadik.nova

data class ApiProfile(
    val id: String,
    val name: String,
    val provider: String,
    val baseUrl: String,
    val model: String,
    val encryptedKey: String
)
