package com.nammaplatform.app.ui.station

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammaplatform.app.data.model.Station
import com.nammaplatform.app.data.model.Train
import com.nammaplatform.app.data.repository.StationRepository
import com.nammaplatform.app.data.repository.TrainRepository
import kotlinx.coroutines.launch

class StationViewModel(application: Application) : AndroidViewModel(application) {
    private val stationRepository = StationRepository()
    private val trainRepository = TrainRepository()

    private val _station = MutableLiveData<Station>()
    val station: LiveData<Station> = _station

    private val _trains = MutableLiveData<List<Train>>(emptyList())
    val trains: LiveData<List<Train>> = _trains

    private val _offlineMode = MutableLiveData(false)
    val offlineMode: LiveData<Boolean> = _offlineMode

    fun loadStation(stationCode: String) {
        viewModelScope.launch {
            val stationResult = stationRepository.loadStations(getApplication())
            _station.value = stationResult.stations.firstOrNull { it.stationCode == stationCode }

            val trainResult = trainRepository.loadTrainsForStation(getApplication(), stationCode)
            _trains.value = trainResult.trains
            _offlineMode.value = stationResult.offline || trainResult.offline
        }
    }
}
