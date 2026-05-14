package com.nammaplatform.app.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammaplatform.app.data.model.Station
import com.nammaplatform.app.data.repository.StationRepository
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.FirebaseHelper
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val stationRepository = StationRepository()

    private val _stations = MutableLiveData<List<Station>>(emptyList())
    val stations: LiveData<List<Station>> = _stations

    private val _recentStations = MutableLiveData<List<Station>>(emptyList())
    val recentStations: LiveData<List<Station>> = _recentStations

    private val _offlineMode = MutableLiveData(false)
    val offlineMode: LiveData<Boolean> = _offlineMode

    private val _userName = MutableLiveData("ಪ್ರಯಾಣಿಕ")
    val userName: LiveData<String> = _userName

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    fun loadHome() {
        viewModelScope.launch {
            val result = stationRepository.loadStations(getApplication())
            _stations.value = result.stations
            _offlineMode.value = result.offline
            _recentStations.value = stationRepository.loadRecentStations(result.stations)
            loadUserName()
        }
    }

    fun saveRecentStation(station: Station) {
        viewModelScope.launch {
            runCatching {
                stationRepository.saveRecentStation(station.stationCode)
            }.onFailure {
                _message.value = "ನಿಲ್ದಾಣವನ್ನು ಉಳಿಸಲು ಸಾಧ್ಯವಾಗಲಿಲ್ಲ."
            }

            val current = _recentStations.value.orEmpty()
            _recentStations.value = (listOf(station) + current).distinctBy { it.stationCode }
        }
    }

    private suspend fun loadUserName() {
        val uid = FirebaseHelper.auth.currentUser?.uid ?: return
        runCatching {
            FirebaseHelper.firestore.collection(Constants.COLLECTION_USERS)
                .document(uid)
                .get()
                .await()
                .getString("name")
        }.getOrNull()?.takeIf { it.isNotBlank() }?.let {
            _userName.value = it
        }
    }
}
