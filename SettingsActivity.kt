package com.posapp.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.posapp.POSApplication
import com.posapp.data.entity.AppSettings
import com.posapp.databinding.ActivitySettingsBinding
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val app get() = application as POSApplication

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "الإعدادات"

        lifecycleScope.launch {
            val settings = app.db.settingsDao().getOnce() ?: AppSettings()
            binding.etStoreName.setText(settings.storeName)
            binding.etStorePhone.setText(settings.storePhone ?: "")
            binding.etCurrencySymbol.setText(settings.currencySymbol)
            binding.switchPinEnabled.isChecked = settings.pinEnabled
            binding.etPinCode.setText(settings.pinCode ?: "")
        }

        binding.btnSaveSettings.setOnClickListener { save() }
    }

    private fun save() {
        lifecycleScope.launch {
            val settings = AppSettings(
                storeName = binding.etStoreName.text.toString().trim().ifBlank { "متجري" },
                storePhone = binding.etStorePhone.text.toString().trim().ifBlank { null },
                currencySymbol = binding.etCurrencySymbol.text.toString().trim().ifBlank { "ر.س" },
                pinEnabled = binding.switchPinEnabled.isChecked,
                pinCode = binding.etPinCode.text.toString().trim().ifBlank { null }
            )
            app.db.settingsDao().save(settings)
            finish()
        }
    }
}
