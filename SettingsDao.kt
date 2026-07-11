package com.posapp.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.posapp.data.entity.AppSettings

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun get(): LiveData<AppSettings>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getOnce(): AppSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(settings: AppSettings)
}
