package com.example.android_app.presentation.applicant.jobdetails

/**
 * Represents the UI State for the Job Details Screen.
 */
data class JobDetailsUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val job: JobPosting? = null, // The data model used by your UI

    // Application status
    val isApplying: Boolean = false,
    val isApplicationSuccess: Boolean = false,
    val applicationError: String? = null,

    // Internal IDs needed for logic (not necessarily shown in UI)
    val currentCompanyId: String = "",
    val currentJobId: String = ""
)

/**
 * The UI model matching your JobPostingDetailsScreen needs.
 * Moved from the Screen file to here to be shared.
 */
data class JobPosting(
    val title: String = "",
    val location: String = "",
    val salary: String = "",
    val description: String = "",
    val responsibilities: String = "",
    val requirements: String = ""
)