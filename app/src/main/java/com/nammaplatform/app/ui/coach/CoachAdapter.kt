package com.nammaplatform.app.ui.coach

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.nammaplatform.app.R
import com.nammaplatform.app.data.model.CoachItem
import com.nammaplatform.app.data.model.CoachType

class CoachAdapter(
    private val onCoachClick: (CoachItem) -> Unit
) : RecyclerView.Adapter<CoachAdapter.ViewHolder>() {
    private val items = mutableListOf<CoachItem>()
    private var selectedIndex = RecyclerView.NO_POSITION

    fun submitList(coaches: List<CoachItem>) {
        items.clear()
        items.addAll(coaches)
        selectedIndex = RecyclerView.NO_POSITION
        notifyDataSetChanged()
    }

    fun setSelectedIndex(index: Int) {
        val previous = selectedIndex
        selectedIndex = index
        if (previous != RecyclerView.NO_POSITION) notifyItemChanged(previous)
        if (selectedIndex != RecyclerView.NO_POSITION) notifyItemChanged(selectedIndex)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_coach, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val selected = position == selectedIndex

        holder.icon.text = iconFor(item.coachType)
        holder.label.text = item.coachLabel
        holder.container.contentDescription = context.getString(
            R.string.coach_content_description,
            item.coachLabel,
            item.position
        )

        val background = GradientDrawable().apply {
            cornerRadius = context.resources.getDimension(R.dimen.corner_sm)
            setColor(ContextCompat.getColor(context, colorFor(item.coachType)))
            if (selected) {
                setStroke(
                    context.resources.getDimensionPixelSize(R.dimen.spacing_xxs),
                    ContextCompat.getColor(context, R.color.colorAccent)
                )
            }
        }
        holder.container.background = background
        ViewCompat.setElevation(holder.container, if (selected) 12f else 2f)
        holder.container.setOnClickListener {
            setSelectedIndex(position)
            onCoachClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    private fun iconFor(type: CoachType): String {
        return when (type) {
            CoachType.ENGINE -> "🚂"
            CoachType.GENERAL -> "👥"
            CoachType.LADIES -> "👩"
            CoachType.SLEEPER -> "💺"
            CoachType.AC -> "🛏️"
            CoachType.PANTRY -> "🍽️"
        }
    }

    private fun colorFor(type: CoachType): Int {
        return when (type) {
            CoachType.ENGINE -> R.color.coachGrey
            CoachType.GENERAL -> R.color.coachGreen
            CoachType.LADIES -> R.color.coachPink
            CoachType.SLEEPER -> R.color.coachBlue
            CoachType.AC -> R.color.coachPurple
            CoachType.PANTRY -> R.color.coachOrange
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val container: View = itemView.findViewById(R.id.coachContainer)
        val icon: TextView = itemView.findViewById(R.id.textCoachIcon)
        val label: TextView = itemView.findViewById(R.id.textCoachLabel)
    }
}
