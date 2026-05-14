package com.nammaplatform.app.ui.station

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.nammaplatform.app.R
import com.nammaplatform.app.data.model.Train
import com.nammaplatform.app.ui.coach.CoachLayoutActivity
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.FirebaseHelper
import com.nammaplatform.app.utils.KannadaTTS
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class StationActivity : AppCompatActivity() {
    private val viewModel: StationViewModel by viewModels()
    private val clockHandler = Handler(Looper.getMainLooper())
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    private lateinit var toolbar: MaterialToolbar
    private lateinit var clockText: TextView
    private lateinit var offlineBanner: TextView
    private lateinit var trainAdapter: TrainAdapter
    private lateinit var tts: KannadaTTS

    private val clockRunnable = object : Runnable {
        override fun run() {
            clockText.text = LocalTime.now().format(timeFormatter)
            clockHandler.postDelayed(this, ONE_MINUTE_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_station)

        tts = KannadaTTS(this)
        toolbar = findViewById(R.id.toolbar)
        clockText = findViewById(R.id.textClock)
        offlineBanner = findViewById(R.id.textOfflineBanner)

        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        trainAdapter = TrainAdapter(
            onCoachClick = { train -> openCoachLayout(train) },
            onAnnounceClick = { train -> tts.announceTrainArrival(train, train.platformNumber) }
        )

        findViewById<RecyclerView>(R.id.recyclerTrains).apply {
            layoutManager = LinearLayoutManager(this@StationActivity)
            adapter = trainAdapter
        }

        viewModel.station.observe(this) { station ->
            toolbar.title = getString(R.string.station_title, station.stationName, station.stationNameEn)
        }

        viewModel.trains.observe(this) { trains ->
            trainAdapter.submitList(trains)
        }

        viewModel.offlineMode.observe(this) { offline ->
            offlineBanner.visibility = if (offline) View.VISIBLE else View.GONE
        }

        val stationCode = intent.getStringExtra(Constants.EXTRA_STATION_CODE).orEmpty()
        viewModel.loadStation(stationCode)
    }

    override fun onResume() {
        super.onResume()
        clockRunnable.run()
    }

    override fun onPause() {
        super.onPause()
        clockHandler.removeCallbacks(clockRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        tts.shutdown()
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

    private fun openCoachLayout(train: Train) {
        val intent = Intent(this, CoachLayoutActivity::class.java).apply {
            putExtra(Constants.EXTRA_TRAIN_NUMBER, train.trainNumber)
            putExtra(Constants.EXTRA_TRAIN_NAME_KN, train.trainName)
        }
        startActivity(intent)
    }

    private class TrainAdapter(
        private val onCoachClick: (Train) -> Unit,
        private val onAnnounceClick: (Train) -> Unit
    ) : RecyclerView.Adapter<TrainAdapter.ViewHolder>() {
        private val items = mutableListOf<Train>()

        fun submitList(trains: List<Train>) {
            items.clear()
            items.addAll(trains)
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_train, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val train = items[position]
            val context = holder.itemView.context
            holder.name.text = "🚂 ${train.trainName}"
            holder.number.text = context.getString(R.string.train_number, train.trainNumber)
            holder.arrival.text = context.getString(R.string.arrives, train.scheduledArrival)
            holder.platform.text = train.platformNumber.toString()
            holder.platform.contentDescription = context.getString(
                R.string.platform_badge_content_description,
                train.platformNumber
            )
            holder.viewCoaches.setOnClickListener { onCoachClick(train) }
            holder.announce.setOnClickListener { onAnnounceClick(train) }
        }

        override fun getItemCount(): Int = items.size

        class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val name: TextView = itemView.findViewById(R.id.textTrainName)
            val number: TextView = itemView.findViewById(R.id.textTrainNumber)
            val arrival: TextView = itemView.findViewById(R.id.textArrival)
            val platform: TextView = itemView.findViewById(R.id.textPlatformBadge)
            val viewCoaches: MaterialButton = itemView.findViewById(R.id.buttonViewCoaches)
            val announce: MaterialButton = itemView.findViewById(R.id.buttonAnnounce)
        }
    }

    companion object {
        private const val ONE_MINUTE_MS = 60_000L
    }
}
