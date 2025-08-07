package com.bavya.learninghub.models

sealed interface CourseScreenUiState {
    data object Loading : CourseScreenUiState
    data class Error(val message: String) : CourseScreenUiState
    data class Success(
        val courseTitle: String,
        val courseSubTitle: String,
        val backgroundImageUrl: String,
        val profileImageUrl: String,
        val catalogItems: List<CourseCatalogListItem>,
        val selectedUnitId: String?,
        val selectedDayOriginalId: String?
    ) : CourseScreenUiState
}