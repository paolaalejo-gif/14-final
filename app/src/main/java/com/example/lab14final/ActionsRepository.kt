package com.example.lab14final

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.actionsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "actividad_final_prefs"
)

object ActionsRepository {
    private val ACTIONS_KEY = stringPreferencesKey("ultimas_acciones")

    suspend fun getActions(context: Context): List<String> {
        return context.actionsDataStore.data
            .map { preferences ->
                preferences[ACTIONS_KEY]
                    ?.lines()
                    ?.filter { it.isNotBlank() }
                    ?: emptyList()
            }
            .first()
            .take(3)
    }

    suspend fun addAction(context: Context, label: String) {
        context.actionsDataStore.edit { preferences ->
            val actuales = preferences[ACTIONS_KEY]
                ?.lines()
                ?.filter { it.isNotBlank() }
                ?: emptyList()

            preferences[ACTIONS_KEY] = (listOf(label) + actuales)
                .take(3)
                .joinToString("\n")
        }
    }
}
