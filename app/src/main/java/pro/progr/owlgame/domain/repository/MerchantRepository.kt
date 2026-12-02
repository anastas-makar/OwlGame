package pro.progr.owlgame.domain.repository

import pro.progr.owlgame.domain.model.MerchantShopModel
import pro.progr.owlgame.domain.model.MerchantIdentityModel

interface MerchantRepository {
    suspend fun getMerchantIdentity(): MerchantIdentityModel

    suspend fun getMerchantShop(templateId: String): MerchantShopModel
}
