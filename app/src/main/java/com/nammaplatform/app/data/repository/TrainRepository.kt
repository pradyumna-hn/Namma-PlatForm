package com.nammaplatform.app.data.repository

import android.content.Context
import com.nammaplatform.app.data.local.LocalDataSource
import com.nammaplatform.app.data.model.Train
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.FirebaseHelper
import kotlinx.coroutines.tasks.await

data class TrainDataResult(
    val trains: List<Train>,
    val offline: Boolean
)

class TrainRepository {
    private val firestore = FirebaseHelper.firestore

    suspend fun loadTrainsForStation(context: Context, stationCode: String): TrainDataResult {
        return try {
            // Online query mirrors the station dashboard requirement: next three trains by time.
            val snapshot = firestore.collection(Constants.COLLECTION_TRAINS)
                .whereEqualTo(Constants.FIELD_STATION_CODE, stationCode)
                .orderBy(Constants.FIELD_SCHEDULED_ARRIVAL)
                .limit(3)
                .get()
                .await()
            val trains = snapshot.documents.mapNotNull { document ->
                document.toObject(Train::class.java)?.let { train ->
                    train.copy(trainNumber = train.trainNumber.ifBlank { document.id })
                }
            }

            if (trains.isNotEmpty()) {
                TrainDataResult(trains, offline = false)
            } else {
                TrainDataResult(localTrainsForStation(context, stationCode), offline = true)
            }
        } catch (_: Exception) {
            TrainDataResult(localTrainsForStation(context, stationCode), offline = true)
        }
    }

    suspend fun loadTrainByNumber(context: Context, trainNumber: String): Result<Train> {
        return runCatching {
            val document = firestore.collection(Constants.COLLECTION_TRAINS)
                .document(trainNumber)
                .get()
                .await()
            document.toObject(Train::class.java)?.copy(trainNumber = trainNumber)
                ?: localTrainByNumber(context, trainNumber)
                ?: error("Train not found")
        }.recoverCatching {
            localTrainByNumber(context, trainNumber) ?: throw it
        }
    }

    private fun localTrainsForStation(context: Context, stationCode: String): List<Train> {
        return LocalDataSource(context).loadTrainData().trains
            .filter { it.stationCode == stationCode }
            .sortedBy { it.scheduledArrival }
            .take(3)
    }

    private fun localTrainByNumber(context: Context, trainNumber: String): Train? {
        return LocalDataSource(context).loadTrainData().trains
            .firstOrNull { it.trainNumber == trainNumber }
    }
}
