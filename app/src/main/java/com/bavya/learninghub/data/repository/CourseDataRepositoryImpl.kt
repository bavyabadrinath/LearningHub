package com.bavya.learninghub.data.repository

import com.bavya.learninghub.data.datasource.CourseDataSource
import com.bavya.learninghub.models.CourseData
import com.bavya.learninghub.di.DefaultDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CourseDataRepositoryImpl @Inject constructor(
    private val courseDataSource: CourseDataSource,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
): CourseDataRepository {

    override suspend fun getCourseData(): CourseData? {
        return withContext(dispatcher) {
            courseDataSource.getCourseData()
        }
    }

}