package com.nammaplatform.app

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.nammaplatform.app.ui.auth.LoginActivity
import com.nammaplatform.app.ui.home.HomeActivity
import com.nammaplatform.app.utils.FirebaseHelper

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            val target = if (FirebaseHelper.auth.currentUser == null) {
                LoginActivity::class.java
            } else {
                HomeActivity::class.java
            }
            val intent = Intent(this, target).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }, SPLASH_DELAY_MS)
    }

    companion object {
        private const val SPLASH_DELAY_MS = 1500L
    }
}
