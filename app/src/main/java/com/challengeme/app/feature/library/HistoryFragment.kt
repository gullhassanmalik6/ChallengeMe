package com.challengeme.app.feature.library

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
import com.challengeme.app.databinding.FragmentHistoryBinding
import com.challengeme.app.domain.model.HistoryItem
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: HistoryViewModel by viewModels()
    private val adapter = HistoryAdapter { viewModel.openAssignment(it.assignment.id) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.historyList.layoutManager = LinearLayoutManager(requireContext())
        binding.historyList.adapter = adapter
        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: HistoryUiState) {
        binding.progress.isVisible = state.isLoading
        binding.emptyText.isVisible = !state.isLoading && state.items.isEmpty()
        adapter.submitList(state.items)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

private class HistoryAdapter(
    private val onClick: (HistoryItem) -> Unit,
) : ListAdapter<HistoryItem, HistoryViewHolder>(
    object : DiffUtil.ItemCallback<HistoryItem>() {
        override fun areItemsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean =
            oldItem.assignment.id == newItem.assignment.id

        override fun areContentsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean =
            oldItem == newItem
    },
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_library_row, parent, false)
        return HistoryViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

private class HistoryViewHolder(
    itemView: View,
    private val onClick: (HistoryItem) -> Unit,
) : RecyclerView.ViewHolder(itemView) {
    private val title = itemView.findViewById<TextView>(R.id.item_title)
    private val meta = itemView.findViewById<TextView>(R.id.item_meta)

    fun bind(item: HistoryItem) {
        title.text = item.challenge.title
        meta.text = itemView.context.getString(
            R.string.history_meta_format,
            item.assignment.localDate,
            item.assignment.status.name.lowercase().replace('_', ' '),
            item.assignment.xpAwarded ?: 0,
        )
        itemView.setOnClickListener { onClick(item) }
    }
}
