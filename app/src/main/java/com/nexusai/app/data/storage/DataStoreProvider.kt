package com.nexusai.app.data.storage

import android.content.Context
import androidx.datastore.preferences.core.PreferencesDataStore
import androidx.datastore.preferences.core.createDataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow

object DataStoreProvider {
    private const val ACTIVE_MODEL_KEY = "active_model_id"

    private val activeModelKey = stringPreferencesKey(ACTIVE_MODEL_KEY)

    fun create(context: Context): PreferencesDataStore =
        context.createDataStore(name = "nexus_ai_preferences")

    fun saveActiveModelId(store: PreferencesDataStore, modelId: String) = store.edit {
        it[activeModelKey] = modelId
    }

    fun readActiveModelId(store: PreferencesDataStore): Flow<String?> =
        store.data.map { it[activeModelKey] }
}
