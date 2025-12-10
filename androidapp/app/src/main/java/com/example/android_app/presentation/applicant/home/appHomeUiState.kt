package com.example.android_app.presentation.applicant.home

// We move JobItem here or keep it in the screen file,
// but the State needs to reference it.
// Ideally, move the JobItem data class from the UI file to a shared model file.
// For now, I assume JobItem is accessible here.

data class ApplicantHomeState(
    val isLoading: Boolean = false,
    val jobs: List<JobItem> = emptyList(), // The list displayed on screen
    val allJobsCached: List<JobItem> = emptyList(), // Cache for filtering purposes
    val errorMessage: String? = null,
    val selectedFilter: String = "All"
)