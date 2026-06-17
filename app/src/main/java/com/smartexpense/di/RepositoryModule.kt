package com.smartexpense.di

import com.smartexpense.data.repository.ExpenseRepositoryImpl
import com.smartexpense.data.repository.MlKitReceiptScanner
import com.smartexpense.data.repository.SettingsRepositoryImpl
import com.smartexpense.domain.repository.ExpenseRepository
import com.smartexpense.domain.repository.ReceiptScanner
import com.smartexpense.domain.repository.SettingsRepository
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
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindReceiptScanner(impl: MlKitReceiptScanner): ReceiptScanner
}
