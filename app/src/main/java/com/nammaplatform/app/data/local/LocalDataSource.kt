package com.nammaplatform.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.nammaplatform.app.data.model.Station
import com.nammaplatform.app.data.model.Train

data class LocalTrainData(
    val stations: List<Station> = emptyList(),
    val trains: List<Train> = emptyList()
)

class LocalDataSource(private val context: Context) {
    private val gson = Gson()

    fun loadTrainData(): LocalTrainData {
        return runCatching {
            context.assets.open("train_data.json").bufferedReader().use { reader ->
                gson.fromJson(reader, LocalTrainData::class.java) ?: LocalTrainData()
            }
        }.getOrDefault(LocalTrainData())
    }
}
