package com.bavya.learninghub.data.datasource

import android.content.Context
import com.bavya.learninghub.di.IoDispatcher
import com.bavya.learninghub.models.CourseData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

interface CourseDataSource {
    suspend fun getCourseData(): CourseData?
}

class MockCourseDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val jsonParser: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CourseDataSource {

    companion object {
        private const val COURSE_DATA_FILE = "learning_hub_spanish.json"
        private const val SERVICE_LATENCY_IN_MILLIS = 2000L
    }

    private suspend fun parseJsonToCourseData(): CourseData {
        return withContext(ioDispatcher) {
            try {
                val jsonString = context.assets.open(COURSE_DATA_FILE)
                    .bufferedReader()
                    .use { it.readText() }
                jsonParser.decodeFromString<CourseData>(jsonString)
            } catch (e: kotlinx.serialization.SerializationException) {
                Timber.e("Error parsing course data JSON", e)
                throw IOException("Failed to parse course data: ${e.localizedMessage}", e)
            } catch (e: IOException) {
                Timber.e("Error reading course data file", e)
                throw IOException("Failed to load course data: ${e.localizedMessage}", e)
            }
        }
    }

    override suspend fun getCourseData(): CourseData {
        delay(SERVICE_LATENCY_IN_MILLIS)
        return parseJsonToCourseData()
    }
}