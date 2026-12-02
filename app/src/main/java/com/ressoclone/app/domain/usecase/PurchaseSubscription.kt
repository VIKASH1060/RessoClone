package com.ressoclone.app.domain.usecase

import javax.inject.Inject

import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.SkuDetails
import com.ressoclone.app.data.repository.BillingRepository
import kotlinx.coroutines.flow.Flow

class PurchaseSubscription @Inject constructor(private val repository: BillingRepository) {
    fun invoke(skuDetails: SkuDetails): Flow<BillingResult> = repository.purchaseSubscription(skuDetails)
}
