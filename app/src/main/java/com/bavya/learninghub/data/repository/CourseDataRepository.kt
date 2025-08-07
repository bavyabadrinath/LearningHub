package com.bavya.learninghub.data.repository

import com.bavya.learninghub.models.CourseData

interface CourseDataRepository {
    suspend fun getCourseData(): CourseData?
}