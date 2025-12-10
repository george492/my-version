package com.example.android_app.presentation.applicant.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_app.data.services.CompanyService
import com.example.android_app.data.services.JobService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ApplicantHomeViewModel(
    private val jobService: JobService = JobService(),
    private val companyService: CompanyService = CompanyService()
) : ViewModel() {

    private val _state = MutableStateFlow(ApplicantHomeState())
    val state: StateFlow<ApplicantHomeState> = _state.asStateFlow()

    init {
        loadJobs()
    }

    fun loadJobs() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            // 1. Fetch all companies first to create a map of ID -> Company Name
            val companiesResult = companyService.getAllCompanies()
            val jobsResult = jobService.getAllJobs()

            if (jobsResult.isSuccess && companiesResult.isSuccess) {
                val companies = companiesResult.getOrNull() ?: emptyList()
                val jobs = jobsResult.getOrNull() ?: emptyList()

                // Create a map for quick lookup: CompanyId -> CompanyName
                val companyNameMap = companies.associate { it.id to it.name }

                // 2. Map Domain Job to UI JobItem
                val uiJobs = jobs.map { job ->
                    JobItem(
                        id = job.id,
                        title = job.title,
                        company = companyNameMap[job.companyId] ?: "Unknown Company",
                        location = job.location,
                        salary = job.salary
                    )
                }

                _state.update {
                    it.copy(
                        isLoading = false,
                        jobs = uiJobs,
                        allJobsCached = uiJobs // Save full list for filtering
                    )
                }
            } else {
                // Handle Error
                val error = jobsResult.exceptionOrNull()?.message
                    ?: companiesResult.exceptionOrNull()?.message
                    ?: "Unknown error occurred"

                _state.update { it.copy(isLoading = false, errorMessage = error) }
            }
        }
    }

    fun onFilterSelected(filterType: String) {
        _state.update { currentState ->
            val filteredList = if (filterType == "All" || filterType == "Filter by") {
                currentState.allJobsCached
            } else {
                // Assuming 'JobType' in Firestore matches the filter strings
                currentState.allJobsCached.filter { jobItem ->
                    // Note: JobItem doesn't currently have 'type',
                    // you might need to add 'type' to JobItem to filter accurately.
                    // For now, checking if description or title contains the filter
                    // or strictly mapping back to domain logic.
                    true // Placeholder: Implement specific filtering logic based on JobItem fields
                }
            }
            currentState.copy(selectedFilter = filterType, jobs = filteredList)
        }
    }

    fun onSaveJob(job: JobItem) {
        viewModelScope.launch {
            // TODO: Implement logic to save job to "SavedJobs" collection for the applicant
            // This might require a new method in ApplicantService, e.g., saveJobForApplicant(applicantId, jobId)
            println("Saving job: ${job.title}")
        }
    }

    fun onLogout() {
        // Handle logout logic (clear session, firebase auth signout, etc.)
    }
}