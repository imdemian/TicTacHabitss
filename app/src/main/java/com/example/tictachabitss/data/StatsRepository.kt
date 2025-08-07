package com.example.tictachabitss.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val Context.dataStore by preferencesDataStore(name = "progress_store")

class StatsRepository(private val context: Context) {
    private val fmt = DateTimeFormatter.ofPattern("yyyyMMdd")

    private fun keyFor(date: LocalDate) = stringSetPreferencesKey("completed_${date.format(fmt)}")

    suspend fun toggleToday(habitId: Int, done: Boolean) {
        val todayKey = keyFor(LocalDate.now())
        context.dataStore.edit { prefs ->
            val current = prefs[todayKey] ?: emptySet()
            prefs[todayKey] = if (done) current + habitId.toString() else current - habitId.toString()
        }
    }

    fun countFor(date: LocalDate): Flow<Int> =
        context.dataStore.data.map { prefs -> (prefs[keyFor(date)] ?: emptySet()).size }

    fun last7DaysCounts(): Flow<List<Int>> =
        context.dataStore.data.map { prefs ->
            (0..6).map { offset ->
                val d = LocalDate.now().minusDays((6 - offset).toLong())
                (prefs[keyFor(d)] ?: emptySet()).size
            }
        }
}
