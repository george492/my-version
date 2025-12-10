package com.example.android_app.presentation.company.jobposting

/**
 * Represents the UI state for the Job Posting Screen.
 * Holds all form fields and submission status.
 */
data class JobPostingUiState(
    // Context
    val companyId: String = "",

    // Form Fields
    val title: String = "",
    val location: String = "",
    val salary: String = "", // Optional
    val description: String = "",
    val responsibilities: String = "",
    val requirements: String = "",
    val jobType: String = "Full Time",

    // Screen Status
    val isLoading: Boolean = false,
    val error: String? = null,
    val isPostSuccess: Boolean = false // trigger navigation on success
)