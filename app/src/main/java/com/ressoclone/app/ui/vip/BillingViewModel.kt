package com.ressoclone.app.ui.vip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.app.Activity
import com.android.billingclient.api.SkuDetails
import com.ressoclone.app.data.repository.BillingRepository
import com.ressoclone.app.domain.usecase.InitBilling
import com.ressoclone.app.domain.usecase.IsPremium
import com.ressoclone.app.domain.usecase.PurchaseSubscription
import com.ressoclone.app.domain.usecase.QuerySubscriptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BillingViewModel @Inject constructor(
    private val initBilling: InitBilling,
    private val querySubscriptions: QuerySubscriptions,
    private val purchaseSubscription: PurchaseSubscription,
    private val isPremium: IsPremium,
    private val billingRepository: BillingRepository
) : ViewModel() {

    private val _subscriptions = MutableStateFlow(emptyList<SkuDetails>())
    val subscriptions: StateFlow<List<SkuDetails>> = _subscriptions.asStateFlow()

    private val _premium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _premium.asStateFlow()

    private val _billingResult = MutableStateFlow<com.android.billingclient.api.BillingResult?>(null)
    val billingResult: StateFlow<com.android.billingclient.api.BillingResult?> = _billingResult.asStateFlow()

    init {
        viewModelScope.launch {
            initBilling.invoke().collect { result ->
                if (result.responseCode == com.android.billingclient.api.BillingClient.BillingResponseCode.OK) {
                    querySubscriptions.invoke().collect { skus ->
                        _subscriptions.value = skus
                    }
                    checkPremium()
                }
            }
        }
    }

    fun checkPremium() {
        viewModelScope.launch {
            isPremium.invoke().collect { premium ->
                _premium.value = premium
            }
        }
    }

    fun purchase(sku: SkuDetails, activity: Activity? = null) {
        billingRepository.setHostActivity(activity)
        viewModelScope.launch {
            purchaseSubscription.invoke(sku).collect { result ->
                _billingResult.value = result
                if (result.responseCode == com.android.billingclient.api.BillingClient.BillingResponseCode.OK) {
                    checkPremium()
                }
            }
        }
    }
}
