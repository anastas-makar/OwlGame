package pro.progr.owlgame.data.repository.impl

import pro.progr.owlgame.data.mapper.toDomain
import pro.progr.owlgame.data.web.LootApiService
import pro.progr.owlgame.domain.model.MerchantShopModel
import pro.progr.owlgame.domain.model.MerchantIdentityModel
import pro.progr.owlgame.domain.repository.MerchantRepository
import pro.progr.owlgame.diagnostics.OwlGameApiException
import javax.inject.Inject

class MerchantRepositoryImpl @Inject constructor(private val apiService: LootApiService) : MerchantRepository {
    override suspend fun getMerchantIdentity(): MerchantIdentityModel {
        val response = apiService.getMerchantIdentity()

        if (!response.isSuccessful) {
            throw OwlGameApiException("merchant_identity", response.code())
        }

        return response.body()?.toDomain()
            ?: throw OwlGameApiException("merchant_identity_empty_response")
    }

    override suspend fun getMerchantShop(templateId: String): MerchantShopModel {
        val response = apiService.getMerchantShop(templateId)

        if (!response.isSuccessful) {
            throw OwlGameApiException("merchant_shop", response.code())
        }

        return response.body()?.toDomain()
            ?: throw OwlGameApiException("merchant_shop_empty_response")
    }
}
