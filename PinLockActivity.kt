package com.posapp.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.posapp.POSApplication
import com.posapp.databinding.ActivityPinLockBinding
import com.posapp.ui.dashboard.DashboardActivity
import kotlinx.coroutines.launch

/** Handles the app's single-user access control: if a PIN is configured in settings,
 *  it must be entered before the dashboard is reachable. If no PIN is set, this screen
 *  is skipped entirely — access behavior is fully controlled from Settings. */
class PinLockActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPinLockBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPinLockBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            val settings = app.db.settingsDao().getOnce()
            if (settings == null || !settings.pinEnabled || settings.pinCode.isNullOrBlank()) {
                goToDashboard()
                return@launch
            }

            binding.btnUnlock.setOnClickListener {
                val entered = binding.etPin.text.toString()
                if (entered == settings.pinCode) {
                    goToDashboard()
                } else {
                    binding.tvError.text = "رمز الدخول غير صحيح"
                    binding.tvError.visibility = android.view.View.VISIBLE
                }
            }
        }
    }

    private fun goToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}
