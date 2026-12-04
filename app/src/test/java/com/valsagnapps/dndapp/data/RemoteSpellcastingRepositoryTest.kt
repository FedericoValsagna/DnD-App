package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.CharacterDto
import com.valsagnapps.dndapp.data.remote.UpdateMysticArcanumRequest
import com.valsagnapps.dndapp.data.remote.UpdateSlotsUsedRequest
import com.valsagnapps.dndapp.data.remote.toDomain
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteSpellcastingRepositoryTest {

    private val api = FakeSpellcastingApi()
    private val repository = RemoteSpellcastingRepository(api, Json { ignoreUnknownKeys = true })

    private val morwenDto =
        CharacterDto(id = "1", name = "Morwen", level = 13, proficiencyBonus = 5, abilities = emptyMap())

    init {
        api.response = { morwenDto }
    }

    @Test
    fun `each change sends its request and returns the character the server leaves`() = runTest {
        val expected = RepositoryResult.Success(morwenDto.toDomain())

        assertEquals(expected, repository.updateSpellSlotsUsed("1", 3, 2))
        assertEquals(expected, repository.updatePactSlotsUsed("1", 1))
        assertEquals(expected, repository.updateMysticArcanumUsed("1", 6, true))

        assertEquals(
            listOf(
                "1/spell-slots/3" to UpdateSlotsUsedRequest(2),
                "1/pact-slots" to UpdateSlotsUsedRequest(1),
                "1/mystic-arcanum/6" to UpdateMysticArcanumRequest(true),
            ),
            api.requests,
        )
    }

    @Test
    fun `returns the server error`() = runTest {
        api.response = { throw java.io.IOException("offline") }

        assertEquals(RepositoryResult.Failure(RepositoryError.Network), repository.updatePactSlotsUsed("1", 1))
    }
}
