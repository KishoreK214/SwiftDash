package com.smartspend.ai.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.smartspend.ai.data.local.BudgetDao
import com.smartspend.ai.data.local.ExpenseDao
import com.smartspend.ai.data.local.SmartSpendDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SmartSpendDatabase =
        Room.databaseBuilder(context, SmartSpendDatabase::class.java, "smartspend.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides @Singleton
    fun provideExpenseDao(db: SmartSpendDatabase): ExpenseDao = db.expenseDao()

    @Provides @Singleton
    fun provideBudgetDao(db: SmartSpendDatabase): BudgetDao = db.budgetDao()

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
