package com.bavya.learninghub.di

import com.bavya.learninghub.data.repository.CourseDataRepository
import com.bavya.learninghub.data.repository.CourseDataRepositoryImpl
import com.bavya.learninghub.data.repository.MockTranscriptionRepositoryImpl
import com.bavya.learninghub.data.repository.TranscriptionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCourseDataRepository(
        repository: CourseDataRepositoryImpl
    ): CourseDataRepository

    @Binds
    @Singleton
    abstract fun bindTranscriptionRepository(
        mockTranscriptionRepositoryImpl: MockTranscriptionRepositoryImpl
    ): TranscriptionRepository
}