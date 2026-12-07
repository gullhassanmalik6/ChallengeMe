package com.challengeme.app.feature.discovery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.challengeme.app.R
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentDiscoveryBinding
import com.challengeme.app.domain.model.Category
import com.challengeme.app.domain.model.Challenge
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DiscoveryFragment : Fragment() {

    private var _binding: FragmentDiscoveryBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: DiscoveryViewModel by viewModels()
    private val adapter = ChallengeListAdapter { viewModel.onChallengeClicked(it.id) }
    private var categoriesBound = false
    private var durationsBound = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentDiscoveryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.challengeList.layoutManager = LinearLayoutManager(requireContext())
        binding.challengeList.adapter = adapter
        binding.inputQuery.doAfterTextChanged { viewModel.onQueryChanged(it?.toString().orEmpty()) }

        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: DiscoveryUiState) {
        binding.progress.isVisible = state.isBusy
        adapter.submitList(state.challenges)
        bindCategorySpinner(state.categories)
        bindDurationSpinner()
    }

    private fun bindCategorySpinner(categories: List<Category>) {
        if (categoriesBound || categories.isEmpty()) return
        categoriesBound = true
        val labels = listOf(getString(R.string.filter_all_categories)) + categories.map { it.name }
        binding.categorySpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            labels,
        )
        binding.categorySpinner.setOnItemSelectedListener(
            SimpleItemSelectedListener { position ->
                val categoryId = if (position == 0) null else categories[position - 1].id
                viewModel.onCategorySelected(categoryId)
            },
        )
    }

    private fun bindDurationSpinner() {
        if (durationsBound) return
        durationsBound = true
        val minuteOptions = listOf(null, 5, 15, 30, 60)
        val minuteLabels = listOf(
            getString(R.string.filter_any_duration),
            getString(R.string.daily_time_5),
            getString(R.string.daily_time_15),
            getString(R.string.daily_time_30),
            getString(R.string.daily_time_60),
        )
        binding.durationSpinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            minuteLabels,
        )
        binding.durationSpinner.setOnItemSelectedListener(
            SimpleItemSelectedListener { position ->
                viewModel.onMaxMinutesSelected(minuteOptions[position])
            },
        )
    }

    override fun onDestroyView() {
        _binding = null
        categoriesBound = false
        durationsBound = false
        super.onDestroyView()
    }
}

private class ChallengeListAdapter(
    private val onClick: (Challenge) -> Unit,
) : androidx.recyclerview.widget.ListAdapter<Challenge, ChallengeViewHolder>(
    object : androidx.recyclerview.widget.DiffUtil.ItemCallback<Challenge>() {
        override fun areItemsTheSame(oldItem: Challenge, newItem: Challenge): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Challenge, newItem: Challenge): Boolean =
            oldItem == newItem
    },
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChallengeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_challenge, parent, false)
        return ChallengeViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ChallengeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

private class ChallengeViewHolder(
    itemView: View,
    private val onClick: (Challenge) -> Unit,
) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
    private val title = itemView.findViewById<android.widget.TextView>(R.id.item_title)
    private val meta = itemView.findViewById<android.widget.TextView>(R.id.item_meta)

    fun bind(challenge: Challenge) {
        title.text = challenge.title
        meta.text = itemView.context.getString(
            R.string.challenge_meta_format,
            challenge.difficulty.name.lowercase(),
            challenge.estimatedMinutes,
            challenge.xpReward,
        )
        itemView.setOnClickListener { onClick(challenge) }
    }
}

private class SimpleItemSelectedListener(
    private val onSelected: (Int) -> Unit,
) : android.widget.AdapterView.OnItemSelectedListener {
    override fun onItemSelected(
        parent: android.widget.AdapterView<*>?,
        view: View?,
        position: Int,
        id: Long,
    ) {
        onSelected(position)
    }

    override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
}
