package com.gramakalyana.gram_kalyan_sports

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gramakalyana.gram_kalyan_sports.databinding.ItemMatchBinding

class MatchAdapter(
    private var matches: List<Match>,
    private val onItemClick: (Match) -> Unit
) : RecyclerView.Adapter<MatchAdapter.MatchViewHolder>() {

    fun updateList(newList: List<Match>) {
        matches = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MatchViewHolder {
        val binding = ItemMatchBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MatchViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        holder.bind(matches[position])
    }

    override fun getItemCount(): Int = matches.size

    inner class MatchViewHolder(private val binding: ItemMatchBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(match: Match) {
            binding.tvItemMatchName.text = match.matchName
            
            if (match.status == "In Progress") {
                binding.tvItemStatus.text = "LIVE"
                binding.statusContainer.setBackgroundResource(R.drawable.live_glow_bg)
            } else {
                binding.tvItemStatus.text = "DONE"
                binding.statusContainer.setBackgroundResource(R.drawable.green_glow_bg)
            }

            binding.tvItemSportVillage.text = "${match.sport} · ${match.village}"
            binding.tvItemTeams.text = "${match.teamA} vs ${match.teamB}"
            
            if (match.sport == "Cricket") {
                binding.tvItemScore.text = "${match.scoreA}/${match.wicketsA} - ${match.scoreB}/${match.wicketsB}"
            } else {
                binding.tvItemScore.text = "${match.scoreA} - ${match.scoreB}"
            }
            
            if (match.status == "Finished") {
                binding.tvItemWinner.visibility = View.VISIBLE
                binding.tvItemWinner.text = "🏆 Winner: ${match.winner}"
            } else {
                binding.tvItemWinner.visibility = View.GONE
            }

            itemView.setOnClickListener { onItemClick(match) }
        }
    }
}
