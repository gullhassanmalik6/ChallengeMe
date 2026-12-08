package com.challengeme.app.di

import com.challengeme.app.data.local.SessionLocalDataSource
import com.challengeme.app.data.local.SessionStore
import com.challengeme.app.data.repository.LocalAuthRepository
import com.challengeme.app.data.repository.LocalChallengeRepository
import com.challengeme.app.data.repository.LocalLibraryRepository
import com.challengeme.app.data.repository.LocalProgressRepository
import com.challengeme.app.data.repository.UserPreferencesRepositoryImpl
import com.challengeme.app.domain.repository.AuthRepository
import com.challengeme.app.domain.repository.ChallengeRepository
import com.challengeme.app.domain.repository.LibraryRepository
import com.challengeme.app.domain.repository.ProgressRepository
import com.challengeme.app.domain.repository.UserPreferencesRepository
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
    abstract fun bindSessionStore(impl: SessionLocalDataSource): SessionStore

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: LocalAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl,
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindChallengeRepository(
        impl: LocalChallengeRepository,
    ): ChallengeRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(
        impl: LocalProgressRepository,
    ): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(
        impl: LocalLibraryRepository,
    ): LibraryRepository
}
