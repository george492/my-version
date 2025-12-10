package com.example.android_app.presentation.company.applicationManagement

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android_app.data.services.ApplicationService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppManagementViewModel(
    savedStateHandle: SavedStateHandle, // To retrieve NavArguments
    private val applicationService: ApplicationService = ApplicationService()
) : ViewModel() {

    private val _state = MutableStateFlow(AppManagementUiState())
    val state: StateFlow<AppManagementUiState> = _state.asStateFlow()

    // Retrieve arguments from Navigation Route: "manage_applications/{companyId}/{jobId}"
    private val companyId: String = checkNotNull(savedStateHandle["companyId"])
    private val jobId: String = checkNotNull(savedStateHandle["jobId"])

    init {
        // Initialize state with IDs and load data
        _state.update { it.copy(companyId = companyId, jobId = jobId) }
        loadApplications()
    }

    /**
     * Fetches all applications for this specific Job from Firestore.
     */
    fun loadApplications() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = applicationService.getAllApplicationsForJob(companyId, jobId)

            if (result.isSuccess) {
                val applications = result.getOrNull() ?: emptyList()

                // Map Domain 'Application' -> UI 'ApplicantUiItem'
                val uiApplicants = applications.map { app ->
                    ApplicantUiItem(
                        id = app.id,
                        fullName = app.name,
                        email = app.email,
                        phone = app.phone,
                        linkedIn = app.linkedIn,
                        cvLink = app.cvLink,
                        status = app.status.ifEmpty { "Pending" } // Default to Pending if empty
                    )
                }

                _state.update {
                    it.copy(isLoading = false, applicants = uiApplicants)
                }
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to load applications"
                _state.update { it.copy(isLoading = false, error = errorMsg) }
            }
        }
    }

    /**
     * Updates the status of an application (e.g., "Pending" -> "Interview").
     */
    fun onStatusChange(applicationId: String, newStatus: String) {
        viewModelScope.launch {
            // 1. Optimistically update the UI so the dropdown changes immediately
            _state.update { currentState ->
                val updatedList = currentState.applicants.map { item ->
                    if (item.id == applicationId) item.copy(status = newStatus) else item
                }
                currentState.copy(applicants = updatedList)
            }

            // 2. Perform the API call
            val result = applicationService.updateApplicationStatus(companyId, jobId, applicationId, newStatus)

            if (result.isFailure) {
                // If failed, revert the change or show error
                val errorMsg = result.exceptionOrNull()?.message ?: "Failed to update status"
                _state.update { it.copy(error = errorMsg) }
                loadApplications() // Reload to get the correct state back
            }
        }
    }
}