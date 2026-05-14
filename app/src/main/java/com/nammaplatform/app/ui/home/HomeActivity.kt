package com.nammaplatform.app.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.nammaplatform.app.R
import com.nammaplatform.app.data.model.Station
import com.nammaplatform.app.ui.station.StationActivity
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.FirebaseHelper

class HomeActivity : AppCompatActivity() {
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var dropdownStation: AutoCompleteTextView
    private lateinit var offlineBanner: TextView
    private lateinit var recentAdapter: RecentStationAdapter
    private var stations: List<Station> = emptyList()
    private var selectedStation: Station? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        val root = findViewById<View>(android.R.id.content)
        val greeting = findViewById<TextView>(R.id.textGreeting)
        offlineBanner = findViewById(R.id.textOfflineBanner)
        dropdownStation = findViewById(R.id.dropdownStation)
        val nextTrainsButton = findViewById<MaterialButton>(R.id.buttonNextTrains)

        recentAdapter = RecentStationAdapter { station ->
            viewModel.saveRecentStation(station)
            openStation(station)
        }

        findViewById<RecyclerView>(R.id.recyclerRecentStations).apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = recentAdapter
        }

        dropdownStation.setOnClickListener {
            dropdownStation.showDropDown()
        }

        nextTrainsButton.setOnClickListener {
            val station = selectedStation ?: findStationByDisplay(dropdownStation.text.toString())
            if (station == null) {
                Snackbar.make(root, getString(R.string.error_station_required), Snackbar.LENGTH_LONG).show()
            } else {
                viewModel.saveRecentStation(station)
                openStation(station)
            }
        }

        viewModel.userName.observe(this) { name ->
            greeting.text = getString(R.string.welcome, name)
        }

        viewModel.offlineMode.observe(this) { offline ->
            offlineBanner.visibility = if (offline) View.VISIBLE else View.GONE
        }

        viewModel.stations.observe(this) { loadedStations ->
            stations = loadedStations
            val labels = loadedStations.map { it.displayName() }
            dropdownStation.setAdapter(
                ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, labels)
            )
            dropdownStation.setOnItemClickListener { parent, _, position, _ ->
                selectedStation = findStationByDisplay(parent.getItemAtPosition(position).toString())
            }
        }

        viewModel.recentStations.observe(this) { recentStations ->
            recentAdapter.submitList(recentStations)
        }

        viewModel.message.observe(this) { message ->
            Snackbar.make(root, message, Snackbar.LENGTH_LONG).show()
        }

        viewModel.loadHome()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                FirebaseHelper.signOutAndOpenLogin(this)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun findStationByDisplay(displayName: String): Station? {
        return stations.firstOrNull { it.displayName() == displayName }
    }

    private fun openStation(station: Station) {
        val intent = Intent(this, StationActivity::class.java).apply {
            putExtra(Constants.EXTRA_STATION_CODE, station.stationCode)
        }
        startActivity(intent)
    }

    private class RecentStationAdapter(
        private val onStationClick: (Station) -> Unit
    ) : RecyclerView.Adapter<RecentStationAdapter.ViewHolder>() {
        private val items = mutableListOf<Station>()

        fun submitList(stations: List<Station>) {
            items.clear()
            items.addAll(stations)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_recent_station, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val station = items[position]
            holder.name.text = station.stationName
            holder.code.text = station.stationCode
            holder.arrow.contentDescription = holder.itemView.context.getString(R.string.see_next_trains)
            holder.itemView.setOnClickListener { onStationClick(station) }
        }

        override fun getItemCount(): Int = items.size

        class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val name: TextView = itemView.findViewById(R.id.textStationName)
            val code: TextView = itemView.findViewById(R.id.textStationCode)
            val arrow: ImageView = itemView.findViewById(R.id.imageArrow)
        }
    }
}
