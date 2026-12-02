package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.android.billingclient.api.BillingResult
import com.ressoclone.app.data.repository.BillingRepository
import kotlinx.coroutines.flow.Flow

class InitBilling @Inject constructor(private val repository: BillingRepository) {
    fun invoke(): Flow<BillingResult> = repository.initBillingClient()
}
