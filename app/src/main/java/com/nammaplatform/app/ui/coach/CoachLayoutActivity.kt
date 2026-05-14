package com.nammaplatform.app.ui.coach

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.snackbar.Snackbar
import com.nammaplatform.app.R
import com.nammaplatform.app.data.model.CoachItem
import com.nammaplatform.app.data.model.CoachType
import com.nammaplatform.app.data.model.Train
import com.nammaplatform.app.data.repository.TrainRepository
import com.nammaplatform.app.utils.Constants
import com.nammaplatform.app.utils.KannadaTTS
import java.util.Locale
import kotlinx.coroutines.launch

class CoachLayoutActivity : AppCompatActivity() {
    private val trainRepository = TrainRepository()
    private lateinit var toolbar: MaterialToolbar
    private lateinit var recyclerCoaches: RecyclerView
    private lateinit var adapter: CoachAdapter
    private lateinit var tts: KannadaTTS
    private var coachItems: List<CoachItem> = emptyList()
    private var currentTrain: Train? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_coach_layout)

        tts = KannadaTTS(this)
        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        recyclerCoaches = findViewById(R.id.recyclerCoaches)
        adapter = CoachAdapter { coach ->
            tts.announceCoachPosition(coach.coachLabel, coach.position)
        }
        recyclerCoaches.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recyclerCoaches.adapter = adapter

        findViewById<MaterialButton>(R.id.buttonHearKannada).setOnClickListener {
            currentTrain?.let { train ->
                tts.announceTrainArrival(train, train.platformNumber)
            }
        }

        findViewById<MaterialButtonToggleGroup>(R.id.toggleCoachGroup).addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            when (checkedId) {
                R.id.buttonGeneral -> highlightFirst { it.coachType == CoachType.GENERAL }
                R.id.buttonS1 -> highlightFirst { it.coachLabel.equals("S1", ignoreCase = true) }
                R.id.buttonS2 -> highlightFirst { it.coachLabel.equals("S2", ignoreCase = true) }
                R.id.buttonA1 -> highlightFirst { it.coachLabel.equals("A1", ignoreCase = true) }
                R.id.buttonLadies -> highlightFirst { it.coachType == CoachType.LADIES }
            }
        }

        val trainName = intent.getStringExtra(Constants.EXTRA_TRAIN_NAME_KN).orEmpty()
        toolbar.title = trainName.ifBlank { getString(R.string.coach_layout) }
        val trainNumber = intent.getStringExtra(Constants.EXTRA_TRAIN_NUMBER).orEmpty()
        loadTrain(trainNumber)
    }

    override fun onDestroy() {
        super.onDestroy()
        tts.shutdown()
    }

    private fun loadTrain(trainNumber: String) {
        lifecycleScope.launch {
            trainRepository.loadTrainByNumber(this@CoachLayoutActivity, trainNumber)
                .onSuccess { train ->
                    currentTrain = train
                    toolbar.title = train.trainName
                    coachItems = train.coachSequence.mapIndexed { index, rawLabel ->
                        rawLabel.toCoachItem(index)
                    }
                    adapter.submitList(coachItems)
                }
                .onFailure {
                    Snackbar.make(
                        findViewById(android.R.id.content),
                        getString(R.string.error_network),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun highlightFirst(predicate: (CoachItem) -> Boolean) {
        val index = coachItems.indexOfFirst(predicate)
        if (index == -1) return

        adapter.setSelectedIndex(index)
        recyclerCoaches.smoothScrollToPosition(index)
        coachItems.getOrNull(index)?.let { coach ->
            tts.announceCoachPosition(coach.coachLabel, coach.position)
        }
    }

    private fun String.toCoachItem(index: Int): CoachItem {
        val normalized = uppercase(Locale.US)
        val type = when {
            normalized in listOf("ENG", "ENGINE") -> CoachType.ENGINE
            normalized == "GEN" || normalized == "GENERAL" -> CoachType.GENERAL
            normalized == "LADIES" || normalized == "LADY" -> CoachType.LADIES
            normalized == "PANTRY" || normalized == "PC" -> CoachType.PANTRY
            normalized.startsWith("A") || normalized == "CC" || normalized == "FC" -> CoachType.AC
            else -> CoachType.SLEEPER
        }
        val label = when (type) {
            CoachType.ENGINE -> getString(R.string.engine)
            CoachType.GENERAL -> getString(R.string.general_badge)
            CoachType.LADIES -> getString(R.string.ladies_badge)
            CoachType.PANTRY -> getString(R.string.pantry_coach)
            else -> normalized
        }
        return CoachItem(label, type, index + 1)
    }
}
