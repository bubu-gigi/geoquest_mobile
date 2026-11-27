package com.sapienza.geoquest.di

import com.sapienza.geoquest.data.repository.MissionRepositoryImpl
import com.sapienza.geoquest.data.repository.PhotoRepositoryImpl
import com.sapienza.geoquest.data.repository.UserRepositoryImpl
import com.sapienza.geoquest.domain.repository.MissionRepository
import com.sapienza.geoquest.domain.repository.PhotoRepository
import com.sapienza.geoquest.domain.repository.UserRepository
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
    abstract fun bindMissionRepository(
        implementation: MissionRepositoryImpl
    ): MissionRepository

    @Binds
    @Singleton
    abstract fun bindPhotoRepository(
        implementation: PhotoRepositoryImpl
    ): PhotoRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        implementation: UserRepositoryImpl
    ): UserRepository
}