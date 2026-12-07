package com.challengeme.app.feature.authentication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.challengeme.app.core.ui.collectLatestStarted
import com.challengeme.app.core.ui.handleUiEvent
import com.challengeme.app.databinding.FragmentAuthWelcomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthWelcomeFragment : Fragment() {

    private var _binding: FragmentAuthWelcomeBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: AuthWelcomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAuthWelcomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonLogin.setOnClickListener { viewModel.onLoginClicked() }
        binding.buttonRegister.setOnClickListener { viewModel.onRegisterClicked() }
        binding.buttonGuest.setOnClickListener { viewModel.onContinueAsGuest() }
        binding.buttonGoogle.setOnClickListener { viewModel.onGoogleSignInClicked() }

        collectLatestStarted(viewModel.uiState) { state ->
            binding.progress.isVisible = state.isLoading
            binding.buttonLogin.isEnabled = !state.isLoading
            binding.buttonRegister.isEnabled = !state.isLoading
            binding.buttonGuest.isEnabled = !state.isLoading
            binding.buttonGoogle.isEnabled = !state.isLoading
        }
        collectLatestStarted(viewModel.events) { handleUiEvent(it) }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
