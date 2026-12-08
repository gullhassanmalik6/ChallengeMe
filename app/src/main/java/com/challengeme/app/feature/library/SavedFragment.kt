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
import com.challengeme.app.databinding.FragmentSavedBinding
import com.challengeme.app.domain.model.SavedChallengeItem
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SavedFragment : Fragment() {

    private var _binding: FragmentSavedBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: SavedViewModel by viewModels()
    private val adapter = SavedAdapter(
        onOpen = { viewModel.startSaved(it.challenge.id) },
        onRemove = { viewModel.unsave(it.challenge.id) },
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSavedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.savedList.layoutManager = LinearLayoutManager(requireContext())
        binding.savedList.adapter = adapter
        collectLatestStarted(viewModel.uiState, ::render)
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    private fun render(state: SavedUiState) {
        binding.progress.isVisible = state.isLoading || state.isBusy
        binding.emptyText.isVisible = !state.isLoading && state.items.isEmpty()
        adapter.submitList(state.items)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}

private class SavedAdapter(
    private val onOpen: (SavedChallengeItem) -> Unit,
    private val onRemove: (SavedChallengeItem) -> Unit,
) : ListAdapter<SavedChallengeItem, SavedViewHolder>(
    object : DiffUtil.ItemCallback<SavedChallengeItem>() {
        override fun areItemsTheSame(
            oldItem: SavedChallengeItem,
            newItem: SavedChallengeItem,
        ): Boolean = oldItem.challenge.id == newItem.challenge.id

        override fun areContentsTheSame(
            oldItem: SavedChallengeItem,
            newItem: SavedChallengeItem,
        ): Boolean = oldItem == newItem
    },
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_library_row, parent, false)
        return SavedViewHolder(view, onOpen, onRemove)
    }

    override fun onBindViewHolder(holder: SavedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

private class SavedViewHolder(
    itemView: View,
    private val onOpen: (SavedChallengeItem) -> Unit,
    private val onRemove: (SavedChallengeItem) -> Unit,
) : RecyclerView.ViewHolder(itemView) {
    private val title = itemView.findViewById<TextView>(R.id.item_title)
    private val meta = itemView.findViewById<TextView>(R.id.item_meta)
    private val action = itemView.findViewById<MaterialButton>(R.id.item_secondary_action)

    fun bind(item: SavedChallengeItem) {
        title.text = item.challenge.title
        meta.text = itemView.context.getString(
            R.string.saved_meta_format,
            item.category?.name ?: itemView.context.getString(R.string.label_category_unknown),
            item.challenge.estimatedMinutes,
            item.challenge.xpReward,
        )
        action.isVisible = true
        action.setText(R.string.action_unsave)
        action.setOnClickListener { onRemove(item) }
        itemView.setOnClickListener { onOpen(item) }
    }
}
