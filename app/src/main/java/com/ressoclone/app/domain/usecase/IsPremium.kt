package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.ressoclone.app.data.repository.BillingRepository
import kotlinx.coroutines.flow.Flow

class IsPremium @Inject constructor(private val repository: BillingRepository) {
    fun invoke(): Flow<Boolean> = repository.isPremium()
}
