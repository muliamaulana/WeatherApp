package com.muliamaulana.weatherapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.muliamaulana.weatherapp.domain.model.Location
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

interface LastLocationStore {
    suspend fun getLastLocation(): Location?

    suspend fun saveLastLocation(location: Location)
}

val Context.locationDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "location_preferences"
)

class DataStoreLastLocationStore(
    private val dataStore: DataStore<Preferences>
) : LastLocationStore {

    override suspend fun getLastLocation(): Location? {
        val preferences = dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .first()

        val name = preferences[NAME] ?: return null
        val latitude = preferences[LATITUDE] ?: return null
        val longitude = preferences[LONGITUDE] ?: return null

        return Location(
            id = preferences[ID],
            name = name,
            country = preferences[COUNTRY] ?: "",
            adminArea = preferences[ADMIN_AREA],
            latitude = latitude,
            longitude = longitude
        )
    }

    override suspend fun saveLastLocation(location: Location) {
        val id = location.id
        val adminArea = location.adminArea

        try {
            dataStore.edit { preferences ->
                preferences[NAME] = location.name
                preferences[COUNTRY] = location.country
                preferences[LATITUDE] = location.latitude
                preferences[LONGITUDE] = location.longitude

                if (id != null) {
                    preferences[ID] = id
                } else {
                    preferences.remove(ID)
                }

                if (adminArea != null) {
                    preferences[ADMIN_AREA] = adminArea
                } else {
                    preferences.remove(ADMIN_AREA)
                }
            }
        } catch (exception: IOException) {
            // Gagal menyimpan cukup diabaikan, cuaca tetap tampil.
        }
    }

    private companion object {
        val ID = longPreferencesKey("last_location_id")
        val NAME = stringPreferencesKey("last_location_name")
        val COUNTRY = stringPreferencesKey("last_location_country")
        val ADMIN_AREA = stringPreferencesKey("last_location_admin_area")
        val LATITUDE = doublePreferencesKey("last_location_latitude")
        val LONGITUDE = doublePreferencesKey("last_location_longitude")
    }
}
