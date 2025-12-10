package com.example.android_app.presentation.company.applicationManagement

/**
 * Represents the UI state for the Application Management Screen.
 */
data class AppManagementUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val applicants: List<ApplicantUiItem> = emptyList(),

    // IDs required for API calls
    val companyId: String = "",
    val jobId: String = ""
)

/**
 * The UI representation of an Applicant.
 * This replaces 'TempApplicantUiItem' in your screen file.
 */
data class ApplicantUiItem(
    val id: String,        // The Application ID (document ID)
    val fullName: String,
    val email: String,
    val phone: String = "",
    val linkedIn: String = "",
    val cvLink: String = "",
    val status: String = "Pending"
)