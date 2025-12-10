package com.example.android_app.presentation.applicant.jobdetails

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_app.data.models.Application
import com.example.android_app.data.services.ApplicationService
import com.example.android_app.data.services.JobService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JobDetailsViewModel(
    savedStateHandle: SavedStateHandle, // Used to get Nav arguments
    private val jobService: JobService = JobService(),
    private val applicationService: ApplicationService = ApplicationService()
) : ViewModel() {

    private val _state = MutableStateFlow(JobDetailsUiState())
    val state: StateFlow<JobDetailsUiState> = _state.asStateFlow()

    // Assuming your Navigation route is defined like: "job_details/{companyId}/{jobId}"
    private val companyId: String = checkNotNull(savedStateHandle["companyId"])
    private val jobId: String = checkNotNull(savedStateHandle["jobId"])

    init {
        loadJobDetails()
    }

    private fun loadJobDetails() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = jobService.getJob(companyId, jobId)

            if (result.isSuccess) {
                val domainJob = result.getOrNull()
                if (domainJob != null) {
                    // Map Domain Model -> UI Model
                    val uiJob = JobPosting(
                        title = domainJob.title,
                        location = domainJob.location,
                        salary = domainJob.salary,
                        description = domainJob.description,
                        responsibilities = domainJob.responsibilities,
                        requirements = domainJob.requirements
                    )

                    _state.update {
                        it.copy(
                            isLoading = false,
                            job = uiJob,
                            currentCompanyId = companyId,
                            currentJobId = jobId
                        )
                    }
                } else {
                    _state.update { it.copy(isLoading = false, error = "Job not found") }
                }
            } else {
                _state.update {
                    it.copy(isLoading = false, error = result.exceptionOrNull()?.message ?: "Unknown error")
                }
            }
        }
    }

    fun applyToJob() {
        viewModelScope.launch {
            _state.update { it.copy(isApplying = true, applicationError = null) }

            // TODO: In a real app, retrieve the current logged-in user's details (Applicant).
            // For now, we are creating a placeholder application object.
            val application = Application(
                jobId = jobId,
                companyId = companyId,
                status = "Pending",
                name = "Current User Name", // Should come from User Session
                email = "user@example.com", // Should come from User Session
                phone = "123456789",        // Should come from User Session
                cvLink = "http://link-to-cv" // Should come from the Uri selected in UI
            )

            val result = applicationService.createApplication(companyId, jobId, application)

            if (result.isSuccess) {
                _state.update { it.copy(isApplying = false, isApplicationSuccess = true) }
            } else {
                val error = result.exceptionOrNull()?.message ?: "Failed to apply"
                _state.update { it.copy(isApplying = false, applicationError = error) }
            }
        }
    }

    fun saveJob() {
        // TODO: Implement logic to save this job ID to the Applicant's "SavedJobs" list
        println("Saving Job: $jobId for Company: $companyId")
    }
}