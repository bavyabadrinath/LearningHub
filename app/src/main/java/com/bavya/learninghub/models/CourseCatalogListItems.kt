package com.bavya.learninghub.models

data class DayDisplayListItem(
    val unitId: String,
    val originalId: String,
    val dayNumberFormatted: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val hasNextDayInUnit: Boolean,
)

data class UnitHeaderListItem(
    val unitId: String,
    val unitUserFriendlyId: String,
    val unitTitle: String
)

sealed interface CourseCatalogListItem {
    data class UnitHeader(val item: UnitHeaderListItem) : CourseCatalogListItem
    data class DayItem(val item: DayDisplayListItem) : CourseCatalogListItem
}