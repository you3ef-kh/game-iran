package com.example.features.monetization

import kotlinx.coroutines.delay

enum class AdStoreTarget {
    CAFE_BAZAAR,
    MYKET
}

sealed class AdResult {
    data object RewardEarned : AdResult()
    data object Dismissed : AdResult()
    data class Failed(val reasonFa: String) : AdResult()
}

/**
 * Independent monetization interface designed to plug in Cafe Bazaar (Tapsell/Adivery)
 * or Myket approved ad SDKs without coupling to core gameplay or UI.
 */
interface AdService {
    val storeTarget: AdStoreTarget
    suspend fun showRewardedAd(placement: String): AdResult
    suspend fun showInterstitialIfEligible(adsRemoved: Boolean, levelsSinceLastAd: Int): Boolean
    suspend fun purchaseRemoveAds(): Boolean
}

class OfflineBazaarMyketAdService(
    override val storeTarget: AdStoreTarget = AdStoreTarget.CAFE_BAZAAR
) : AdService {

    override suspend fun showRewardedAd(placement: String): AdResult {
        // Offline-safe preview simulation of a rewarded ad flow when store SDK is not linked
        delay(650)
        return AdResult.RewardEarned
    }

    override suspend fun showInterstitialIfEligible(
        adsRemoved: Boolean,
        levelsSinceLastAd: Int
    ): Boolean {
        if (adsRemoved) return false
        // Show interstitial only between levels with reasonable spacing (every 3 levels)
        return levelsSinceLastAd >= 3
    }

    override suspend fun purchaseRemoveAds(): Boolean {
        delay(350)
        return true
    }
}
