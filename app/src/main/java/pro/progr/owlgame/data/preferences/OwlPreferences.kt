package pro.progr.owlgame.data.preferences

import android.content.Context
import pro.progr.owlgame.domain.model.MerchantIdentityModel
import javax.inject.Inject

class OwlPreferences @Inject constructor(
    context: Context
) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getAnimalId(): String? = prefs.getString(ANIMAL_ID, null)

    fun setAnimalIdAndDay(id: String, day: Long) {
        prefs.edit()
            .putString(ANIMAL_ID, id)
            .putLong(ANIMAL_DAY, day)
            .apply()
    }

    fun getAnimalDay() : Long = prefs.getLong(ANIMAL_DAY, -1L)

    fun clearAnimalDayAndId() {
        prefs.edit()
            .remove(ANIMAL_DAY)
            .remove(ANIMAL_ID)
            .apply()
    }

    fun getCachedCardIndex(): Int? = prefs.getInt(CACHED_CARD_INDEX, -1).takeIf { it != -1 }

    fun setCachedCardIndex(index: Int) {
        prefs.edit().putInt(CACHED_CARD_INDEX, index).apply()
    }

    fun getLastCardDay(): Long = prefs.getLong(LAST_CARD_DAY, -1L)

    fun setLastCardDay(epochDay: Long) {
        prefs.edit().putLong(LAST_CARD_DAY, epochDay).apply()
    }

    fun getLastPouchOpenDay(): Long = prefs.getLong(LAST_POUCH_DAY, -1L)

    fun setLastPouchOpenDay(epochDay: Long) {
        prefs.edit().putLong(LAST_POUCH_DAY, epochDay).apply()
    }

    fun getGrowthUpdate() : Long = prefs.getLong(GROWTH_UPDATE, 0L)

    fun setGrowthUpdate(updateTime: Long) {
        prefs.edit().putLong(GROWTH_UPDATE, updateTime).apply()
    }

    private companion object {
        const val NEXT_MERCHANT_DAY = "next_merchant_day"
        const val MERCHANT_IDENTITY_DAY = "merchant_identity_day"
        const val MERCHANT_TEMPLATE_ID = "merchant_template_id"
        const val MERCHANT_IMAGE_URL = "merchant_image_url"
        const val MERCHANT_PREVIEW_DESCRIPTION = "merchant_preview_description"
    }

    fun getNextMerchantDay(): Long = prefs.getLong(NEXT_MERCHANT_DAY, -1L)

    fun setNextMerchantDay(epochDay: Long) {
        prefs.edit().putLong(NEXT_MERCHANT_DAY, epochDay).apply()
    }

    fun getMerchantIdentityDay(): Long = prefs.getLong(MERCHANT_IDENTITY_DAY, -1L)

    fun getMerchantIdentity(): MerchantIdentityModel? {
        val templateId = prefs.getString(MERCHANT_TEMPLATE_ID, null) ?: return null
        val imageUrl = prefs.getString(MERCHANT_IMAGE_URL, null) ?: return null
        val preview = prefs.getString(MERCHANT_PREVIEW_DESCRIPTION, null) ?: return null
        return MerchantIdentityModel(templateId, imageUrl, preview)
    }

    fun setMerchantIdentity(day: Long, identity: MerchantIdentityModel) {
        prefs.edit()
            .putLong(MERCHANT_IDENTITY_DAY, day)
            .putString(MERCHANT_TEMPLATE_ID, identity.templateId)
            .putString(MERCHANT_IMAGE_URL, identity.imageUrl)
            .putString(MERCHANT_PREVIEW_DESCRIPTION, identity.previewDescription)
            .apply()
    }

    fun clearMerchantIdentity() {
        prefs.edit()
            .remove(MERCHANT_IDENTITY_DAY)
            .remove(MERCHANT_TEMPLATE_ID)
            .remove(MERCHANT_IMAGE_URL)
            .remove(MERCHANT_PREVIEW_DESCRIPTION)
            .apply()
    }
}
