package com.bavya.learninghub.di

import com.bavya.learninghub.data.datasource.CourseDataSource
import com.bavya.learninghub.data.datasource.MockCourseDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {

    @Binds
    @Singleton
    abstract fun bindCourseDataSource(
        mockCourseDataSource: MockCourseDataSource
    ): CourseDataSource

}