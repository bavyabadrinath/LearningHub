package com.bavya.learninghub.models

import kotlinx.serialization.Serializable

@Serializable
data class CourseData(
    val id: String,
    val info: CourseInfo,
    val units: List<CourseUnit>
)

@Serializable
data class CourseInfo(
    val title: String,
    val thumbnailImageUrl: String,
    val backgroundImageUrl: String,
    val subtitle: String
)

@Serializable
data class CourseUnit(
    val id: String,
    val title: String,
    val days: List<CourseDay>
)

@Serializable
data class CourseDay(
    val id: String,
    val title: String,
    val thumbnailImageUrl: String,
    val subtitle: String
)
