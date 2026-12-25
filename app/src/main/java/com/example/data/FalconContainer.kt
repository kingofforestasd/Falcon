package com.example.data

import android.content.Context

class FalconContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: FalconDatabase by lazy { FalconDatabase.getInstance(appContext) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(appContext) }
    val mediaRepository: MediaRepository by lazy {
        MediaRepository(appContext, database.savedItemDao())
    }

    companion object {
        @Volatile
        private var INSTANCE: FalconContainer? = null

        fun getInstance(context: Context): FalconContainer {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: FalconContainer(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
