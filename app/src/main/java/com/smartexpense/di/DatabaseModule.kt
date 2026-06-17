package com.smartexpense.di

import android.content.Context
import androidx.room.Room
import com.smartexpense.data.local.ExpenseDao
import com.smartexpense.data.local.SmartExpenseDatabase
import com.smartexpense.utils.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): SmartExpenseDatabase = Room.databaseBuilder(
        context,
        SmartExpenseDatabase::class.java,
        Constants.DATABASE_NAME
    ).fallbackToDestructiveMigration().build()

    @Provides
    @Singleton
    fun provideExpenseDao(database: SmartExpenseDatabase): ExpenseDao =
        database.expenseDao()
}
