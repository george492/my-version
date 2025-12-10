package com.example.android_app.presentation.company.jobposting

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_app.data.models.Job
import com.example.android_app.data.services.JobService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JobPostingViewModel(
    savedStateHandle: SavedStateHandle, // To retrieve companyId from Nav args
    private val jobService: JobService = JobService()
) : ViewModel() {

    private val _state = MutableStateFlow(JobPostingUiState())
    val state: StateFlow<JobPostingUiState> = _state.asStateFlow()

    // Assuming the route is "job_posting/{companyId}"
    private val companyId: String = checkNotNull(savedStateHandle["companyId"])

    init {
        _state.update { it.copy(companyId = companyId) }
    }

    // -------------------------
    // Field Update Methods
    // -------------------------

    fun onTitleChange(newValue: String) {
        _state.update { it.copy(title = newValue) }
    }

    fun onLocationChange(newValue: String) {
        _state.update { it.copy(location = newValue) }
    }

    fun onSalaryChange(newValue: String) {
        _state.update { it.copy(salary = newValue) }
    }

    fun onDescriptionChange(newValue: String) {
        _state.update { it.copy(description = newValue) }
    }

    fun onResponsibilitiesChange(newValue: String) {
        _state.update { it.copy(responsibilities = newValue) }
    }

    fun onRequirementsChange(newValue: String) {
        _state.update { it.copy(requirements = newValue) }
    }

    fun onJobTypeChange(newValue: String) {
        _state.update { it.copy(jobType = newValue) }
    }

    // -------------------------
    // Actions
    // -------------------------

    fun onPostJob() {
        val currentState = _state.value

        // 1. Basic Validation
        if (currentState.title.isBlank() || currentState.location.isBlank() ||
            currentState.description.isBlank()) {
            _state.update { it.copy(error = "Please fill in all required fields.") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            // 2. Create Domain Model
            val newJob = Job(
                companyId = currentState.companyId,
                title = currentState.title,
                location = currentState.location,
                salary = currentState.salary,
                description = currentState.description,
                responsibilities = currentState.responsibilities,
                requirements = currentState.requirements,
                jobType = currentState.jobType
            )

            // 3. Call Service
            val result = jobService.createJob(currentState.companyId, newJob)

            if (result.isSuccess) {
                _state.update { it.copy(isLoading = false, isPostSuccess = true) }
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to post job."
                _state.update { it.copy(isLoading = false, error = errorMsg) }
            }
        }
    }

    fun onDiscard() {
        // Logic to clear form or navigate back is usually handled by the UI event
        // calling navController.popBackStack().
        // If you need to reset state here:
        _state.update { JobPostingUiState(companyId = companyId) }
    }
}