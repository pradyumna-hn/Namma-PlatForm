package com.nammaplatform.app.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import com.nammaplatform.app.ui.auth.LoginActivity

object FirebaseHelper {
    val auth get() = Firebase.auth
    val firestore get() = Firebase.firestore

    fun signOutAndOpenLogin(context: Context) {
        auth.signOut()
        val intent = Intent(context, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        context.startActivity(intent)
        (context as? Activity)?.finish()
    }
}
