package com.example.data.repository

import com.example.data.local.entity.WalletEntity
import com.example.data.mapper.toDomain
import com.example.data.mapper.toEntity
import com.example.domain.model.WalletType
import org.junit.Assert.assertEquals
import org.junit.Test

class RepositoryTest {

    @Test
    fun testWalletMapping() {
        val entity = WalletEntity(
            id = "w1",
            name = "Main",
            type = com.example.data.local.entity.WalletType.BANK,
            currency = "BDT",
            isActive = true,
            createdAt = 1000L,
            updatedAt = 2000L
        )

        val domain = entity.toDomain()
        assertEquals("w1", domain.id)
        assertEquals("Main", domain.name)
        assertEquals(WalletType.BANK, domain.type)
        assertEquals("BDT", domain.currency)
        assertEquals(true, domain.isActive)
        assertEquals(1000L, domain.createdAt)
        assertEquals(2000L, domain.updatedAt)

        val mappedEntity = domain.toEntity()
        assertEquals(entity, mappedEntity)
    }
}
