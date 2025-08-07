package com.bavya.learninghub.ui.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bavya.learninghub.data.repository.CourseDataRepository
import com.bavya.learninghub.models.CourseCatalogListItem
import com.bavya.learninghub.models.CourseData
import com.bavya.learninghub.models.CourseDay
import com.bavya.learninghub.models.CourseScreenUiState
import com.bavya.learninghub.models.DayDisplayListItem
import com.bavya.learninghub.models.UnitHeaderListItem
import com.bavya.learninghub.utils.formatUnitIdToUserFriendly
import com.bavya.learninghub.utils.getUnitDayString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CourseScreenViewModel @Inject constructor(
    private val courseDataRepository: CourseDataRepository,
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)
    private val _rawCourseData = MutableStateFlow<CourseData?>(null)
    private val _selectedUnitIdInternal = MutableStateFlow<String?>(null)
    private val _selectedDayOriginalIdInternal = MutableStateFlow<String?>(null)

    private var isInitialDataLoaded = false


    val uiState: StateFlow<CourseScreenUiState> = combine(
        _isLoading, _error, _rawCourseData, _selectedUnitIdInternal, _selectedDayOriginalIdInternal
    ) { isLoading, errorMsg, courseData, selUnitId, selDayId ->
        when {
            isLoading && courseData == null -> CourseScreenUiState.Loading
            errorMsg != null -> CourseScreenUiState.Error(errorMsg)
            courseData != null -> {
                val catalogItems = mutableListOf<CourseCatalogListItem>()

                courseData.units.forEach { unit ->
                    catalogItems.add(
                        CourseCatalogListItem.UnitHeader(
                            UnitHeaderListItem(
                                unitId = unit.id,
                                unitUserFriendlyId = formatUnitIdToUserFriendly(unit.id),
                                unitTitle = unit.title
                            )
                        )
                    )
                    unit.days.forEach { day ->
                        val isLastDayInUnit = unit.days.last() == day
                        catalogItems.add(
                            CourseCatalogListItem.DayItem(
                                day.toDayDisplayListItem(unit.id, hasNextDayInUnit = !isLastDayInUnit)
                            )
                        )
                    }
                }

                CourseScreenUiState.Success(
                    courseTitle = courseData.info.title,
                    courseSubTitle = courseData.info.subtitle,
                    backgroundImageUrl = courseData.info.backgroundImageUrl,
                    profileImageUrl = courseData.info.thumbnailImageUrl,
                    catalogItems = catalogItems,
                    selectedUnitId = selUnitId,
                    selectedDayOriginalId = selDayId
                )
            }
            else -> CourseScreenUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CourseScreenUiState.Loading
    )

    fun loadCourseData(
        hintInitialUnitId: String? = null,
        hintInitialDayId: String? = "0"
    ) {
        if (isInitialDataLoaded && _rawCourseData.value != null) {
            if (_selectedUnitIdInternal.value == null && _rawCourseData.value!!.units.isNotEmpty()) {
                val defaultUnitId = hintInitialUnitId ?: _rawCourseData.value!!.units.firstOrNull()?.id
                _selectedUnitIdInternal.value = defaultUnitId
                val targetUnit = _rawCourseData.value!!.units.find { it.id == defaultUnitId }
                targetUnit?.days?.let { daysInUnit ->
                    val dayToSelect = hintInitialDayId ?: "0"
                    _selectedDayOriginalIdInternal.value = if (daysInUnit.any { it.id == dayToSelect }) dayToSelect
                    else daysInUnit.firstOrNull()?.id
                }
            }
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _rawCourseData.value = null
            _selectedUnitIdInternal.value = null
            _selectedDayOriginalIdInternal.value = null

            try {
                val fetchedCourseData = courseDataRepository.getCourseData()
                _rawCourseData.value = fetchedCourseData
                isInitialDataLoaded = true

                if (fetchedCourseData != null && fetchedCourseData.units.isNotEmpty()) {
                    if (_selectedUnitIdInternal.value == null || _selectedDayOriginalIdInternal.value == null) {
                        val targetUnitId = hintInitialUnitId ?: fetchedCourseData.units.first().id
                        _selectedUnitIdInternal.value = targetUnitId
                        val targetUnit = fetchedCourseData.units.find { it.id == targetUnitId }
                        targetUnit?.days?.let { daysInUnit ->
                            val dayToSelect = hintInitialDayId ?: "0"
                            val dayExists = daysInUnit.any { it.id == dayToSelect }
                            if (dayExists) {
                                _selectedDayOriginalIdInternal.value = dayToSelect
                            } else if (daysInUnit.isNotEmpty()) {
                                _selectedDayOriginalIdInternal.value = daysInUnit.first().id
                            }
                        }
                    }
                } else if (fetchedCourseData == null) {
                    _error.value = "Course not found."
                } else {
                    _error.value = "Course has no units."
                }
            } catch (e: Exception) {
                _error.value = "Failed to load course: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onDaySelected(unitId: String, dayOriginalId: String) {
        _selectedUnitIdInternal.value = unitId
        _selectedDayOriginalIdInternal.value = dayOriginalId
    }

    private fun CourseDay.toDayDisplayListItem(unitId: String, hasNextDayInUnit: Boolean): DayDisplayListItem {
        return DayDisplayListItem(
            unitId = unitId,
            originalId = this.id,
            dayNumberFormatted = getUnitDayString(this.id),
            title = this.title,
            subtitle = this.subtitle,
            imageUrl = this.thumbnailImageUrl,
            hasNextDayInUnit = hasNextDayInUnit,

        )
    }
}