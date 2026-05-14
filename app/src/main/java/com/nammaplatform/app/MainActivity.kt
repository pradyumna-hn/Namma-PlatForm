package com.nammaplatform.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nammaplatform.app.ui.auth.LoginActivity
import com.nammaplatform.app.ui.home.HomeActivity
import com.nammaplatform.app.utils.FirebaseHelper

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = if (FirebaseHelper.auth.currentUser == null) {
            LoginActivity::class.java
        } else {
            HomeActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }
}
