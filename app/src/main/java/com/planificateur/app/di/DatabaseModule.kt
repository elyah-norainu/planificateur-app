package com.planificateur.app.di

import android.content.Context
import androidx.room.Room
import com.planificateur.app.data.AppDatabase
import com.planificateur.app.data.SubjectDao
import com.planificateur.app.data.TaskDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "planificateur.db").build()

    @Provides fun provideSubjectDao(db: AppDatabase): SubjectDao = db.subjectDao()
    @Provides fun provideTaskDao(db: AppDatabase): TaskDao = db.taskDao()
}
