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
import com.challengeme.app.databinding.FragmentJournalBinding
import com.challengeme.app.domain.model.JournalEntry
import com.challengeme.app.domain.model.JournalSource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class JournalFragment : Fragment() {

    private var _binding: FragmentJournalBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: JournalViewModel by viewModels()
    private val adapter = JournalAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.journalList.layoutManager = LinearLayoutManager(requireContext())
        binding.journalList.adapter = adapter
        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: JournalUiState) {
        binding.progress.isVisible = state.isLoading
        binding.emptyText.isVisible = !state.isLoading && state.entries.isEmpty()
        adapter.submitList(state.entries)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

private class JournalAdapter : ListAdapter<JournalEntry, JournalViewHolder>(
    object : DiffUtil.ItemCallback<JournalEntry>() {
        override fun areItemsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean =
            oldItem == newItem
    },
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_library_row, parent, false)
        return JournalViewHolder(view)
    }

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

private class JournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val title = itemView.findViewById<TextView>(R.id.item_title)
    private val meta = itemView.findViewById<TextView>(R.id.item_meta)
    private val body = itemView.findViewById<TextView>(R.id.item_body)

    fun bind(entry: JournalEntry) {
        title.text = entry.challengeTitle
        val sourceRes = when (entry.source) {
            JournalSource.COMPLETION_NOTE -> R.string.journal_source_note
            JournalSource.FEEDBACK_REFLECTION -> R.string.journal_source_reflection
        }
        meta.text = itemView.context.getString(
            R.string.journal_meta_format,
            entry.localDate,
            itemView.context.getString(sourceRes),
        )
        body.isVisible = true
        body.text = entry.body
    }
}
