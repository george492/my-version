package com.example.android_app.presentation.company.home

/**
 * Represents the UI state for the Company Home Screen.
 */
data class CompanyHomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val jobs: List<CompanyJobUiItem> = emptyList(),

    // The ID of the currently logged-in company
    val companyId: String = ""
)

/**
 * The UI representation of a Job Posting for the company dashboard.
 * Replaces 'TempJobUiItem'.
 */
data class CompanyJobUiItem(
    val id: String,
    val title: String,
    val location: String,
    val salary: String = "",
    val isActive: Boolean = true // Logic for "Active/Closed" status if needed
)