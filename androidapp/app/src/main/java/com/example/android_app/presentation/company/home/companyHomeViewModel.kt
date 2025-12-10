package com.example.android_app.presentation.company.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_app.data.services.JobService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CompanyHomeViewModel(
    savedStateHandle: SavedStateHandle, // To get companyId from navigation args
    private val jobService: JobService = JobService()
) : ViewModel() {

    private val _state = MutableStateFlow(CompanyHomeUiState())
    val state: StateFlow<CompanyHomeUiState> = _state.asStateFlow()

    // Assuming route is "company_home/{companyId}"
    private val companyId: String = checkNotNull(savedStateHandle["companyId"])

    init {
        _state.update { it.copy(companyId = companyId) }
        loadCompanyJobs()
    }

    /**
     * Fetches all jobs posted by this specific company.
     */
    fun loadCompanyJobs() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = jobService.getAllJobsForCompany(companyId)

            if (result.isSuccess) {
                val domainJobs = result.getOrNull() ?: emptyList()

                // Map Domain 'Job' -> UI 'CompanyJobUiItem'
                val uiJobs = domainJobs.map { job ->
                    CompanyJobUiItem(
                        id = job.id,
                        title = job.title,
                        location = job.location,
                        salary = job.salary,
                        // Assuming all fetched jobs are technically "active" unless you add a status field to the Job model
                        isActive = true
                    )
                }

                _state.update {
                    it.copy(isLoading = false, jobs = uiJobs)
                }
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to load jobs"
                _state.update { it.copy(isLoading = false, error = errorMsg) }
            }
        }
    }

    /**
     * Deletes a specific job.
     */
    fun onDeleteJob(jobId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val result = jobService.deleteJob(companyId, jobId)

            if (result.isSuccess) {
                // Refresh list after deletion
                loadCompanyJobs()
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to delete job"
                _state.update { it.copy(isLoading = false, error = errorMsg) }
            }
        }
    }

    /**
     * Placeholder for toggling job status (Active/Closed).
     * Requires 'Status' field in Job model to implement fully.
     */
    fun onToggleJobStatus(jobId: String) {
        // Logic to update job status in Firestore would go here
        // e.g. jobService.updateJobFields(companyId, jobId, mapOf("status" to "Closed"))
        println("Toggle status for job: $jobId")
    }
}