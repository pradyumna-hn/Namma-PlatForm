package com.nammaplatform.app.data.repository

import android.content.Context
import com.google.firebase.firestore.FieldValue
import com.nammaplatform.app.data.local.LocalDataSource
import com.nammaplatform.app.data.model.Station
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.FirebaseHelper
import kotlinx.coroutines.tasks.await

data class StationDataResult(
    val stations: List<Station>,
    val offline: Boolean
)

class StationRepository {
    private val firestore = FirebaseHelper.firestore

    suspend fun loadStations(context: Context): StationDataResult {
        return try {
            // Firestore is the primary source. If it fails or is empty, local JSON becomes the fallback.
            val snapshot = firestore.collection(Constants.COLLECTION_STATIONS)
                .get()
                .await()
            val stations = snapshot.documents.mapNotNull { document ->
                document.toObject(Station::class.java)?.let { station ->
                    station.copy(stationCode = station.stationCode.ifBlank { document.id })
                }
            }.sortedBy { it.stationNameEn }

            if (stations.isNotEmpty()) {
                StationDataResult(stations, offline = false)
            } else {
                StationDataResult(localStations(context), offline = true)
            }
        } catch (_: Exception) {
            StationDataResult(localStations(context), offline = true)
        }
    }

    suspend fun saveRecentStation(stationCode: String) {
        val uid = FirebaseHelper.auth.currentUser?.uid ?: return
        firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .update(
                mapOf(
                    Constants.FIELD_PREFERRED_STATION to stationCode,
                    Constants.FIELD_RECENT_STATIONS to FieldValue.arrayUnion(stationCode)
                )
            )
            .await()
    }

    suspend fun loadRecentStations(allStations: List<Station>): List<Station> {
        val uid = FirebaseHelper.auth.currentUser?.uid ?: return emptyList()
        return try {
            val document = firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()
            val recentCodes = document.get(Constants.FIELD_RECENT_STATIONS) as? List<*> ?: emptyList<Any>()
            val preferred = document.getString(Constants.FIELD_PREFERRED_STATION)
            val orderedCodes = (recentCodes.mapNotNull { it as? String } + listOfNotNull(preferred)).distinct()
            orderedCodes.mapNotNull { code -> allStations.firstOrNull { it.stationCode == code } }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun localStations(context: Context): List<Station> {
        return LocalDataSource(context).loadTrainData().stations.sortedBy { it.stationNameEn }
    }
}
