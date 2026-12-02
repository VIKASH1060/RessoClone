package com.ressoclone.app.di

import android.content.Context
import androidx.room.Room
import com.ressoclone.app.data.local.AppDatabase
import com.ressoclone.app.data.local.PlaylistDao
import com.ressoclone.app.data.local.TrackDao
import com.ressoclone.app.data.repository.BillingRepository
import com.ressoclone.app.data.repository.BillingRepositoryImpl
import com.ressoclone.app.data.repository.LyricsRepository
import com.ressoclone.app.data.repository.LyricsRepositoryImpl
import com.ressoclone.app.data.repository.MusicRepository
import com.ressoclone.app.data.repository.MusicRepositoryImpl
import com.ressoclone.app.ui.collab.CollabRepository
import com.ressoclone.app.ui.collab.CollabRepositoryImpl
import com.ressoclone.app.ui.im.IMRepository
import com.ressoclone.app.ui.im.IMRepositoryImpl
import com.ressoclone.app.ui.podcast.PodcastRepository
import com.ressoclone.app.ui.podcast.PodcastRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Central binding module: interfaces -> implementations + local database providers.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindMusicRepository(impl: MusicRepositoryImpl): MusicRepository

    @Binds
    abstract fun bindLyricsRepository(impl: LyricsRepositoryImpl): LyricsRepository

    @Binds
    abstract fun bindBillingRepository(impl: BillingRepositoryImpl): BillingRepository

    @Binds
    abstract fun bindIMRepository(impl: IMRepositoryImpl): IMRepository

    @Binds
    abstract fun bindCollabRepository(impl: CollabRepositoryImpl): CollabRepository

    @Binds
    abstract fun bindPodcastRepository(impl: PodcastRepositoryImpl): PodcastRepository

    companion object {

        @Provides
        @Singleton
        fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "ressoclone_database")
                .fallbackToDestructiveMigration()
                .build()

        @Provides
        @Singleton
        fun provideTrackDao(database: AppDatabase): TrackDao = database.trackDao()

        @Provides
        @Singleton
        fun providePlaylistDao(database: AppDatabase): PlaylistDao = database.playlistDao()
    }
}
