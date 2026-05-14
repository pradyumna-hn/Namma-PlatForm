package com.nammaplatform.app.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val preferredStation: String? = null,
    val preferredLanguage: String = "kn"
)
