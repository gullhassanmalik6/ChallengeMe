package com.challengeme.app.feature.progress

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentAchievementsBinding
import com.challengeme.app.domain.model.AchievementStatus
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AchievementsFragment : Fragment() {

    private var _binding: FragmentAchievementsBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: AchievementsViewModel by viewModels()
    private val adapter = AchievementsAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAchievementsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.achievementList.layoutManager = LinearLayoutManager(requireContext())
        binding.achievementList.adapter = adapter
        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: AchievementsUiState) {
        binding.progress.isVisible = state.isLoading
        binding.emptyText.isVisible = !state.isLoading && state.achievements.isEmpty()
        adapter.submitList(state.achievements)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

private class AchievementsAdapter :
    ListAdapter<AchievementStatus, AchievementViewHolder>(
        object : DiffUtil.ItemCallback<AchievementStatus>() {
            override fun areItemsTheSame(
                oldItem: AchievementStatus,
                newItem: AchievementStatus,
            ): Boolean = oldItem.definition.id == newItem.definition.id

            override fun areContentsTheSame(
                oldItem: AchievementStatus,
                newItem: AchievementStatus,
            ): Boolean = oldItem == newItem
        },
    ) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)
        return AchievementViewHolder(view)
    }

    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

private class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val title = itemView.findViewById<TextView>(R.id.item_title)
    private val description = itemView.findViewById<TextView>(R.id.item_description)
    private val status = itemView.findViewById<TextView>(R.id.item_status)

    fun bind(item: AchievementStatus) {
        title.text = item.definition.title
        description.text = item.definition.description
        status.text = itemView.context.getString(
            if (item.unlocked) {
                R.string.achievement_unlocked
            } else {
                R.string.achievement_locked
            },
        )
        itemView.alpha = if (item.unlocked) 1f else 0.55f
    }
}
