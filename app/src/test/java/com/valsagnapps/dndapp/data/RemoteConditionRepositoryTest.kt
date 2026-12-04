package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.CharacterDto
import com.valsagnapps.dndapp.data.remote.UpdateExhaustionRequest
import com.valsagnapps.dndapp.data.remote.UpdateInspirationRequest
import com.valsagnapps.dndapp.data.remote.toDomain
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class RemoteConditionRepositoryTest {

    private val api = FakeConditionApi()
    private val repository = RemoteConditionRepository(api, Json { ignoreUnknownKeys = true })

    private val aldricDto = CharacterDto(
        id = "1",
        name = "Aldric",
        level = 5,
        proficiencyBonus = 3,
        abilities = emptyMap(),
        exhaustion = 2,
        inspiration = true,
    )

    init {
        api.response = { aldricDto }
    }

    @Test
    fun `each change sends its request and returns the character the server leaves`() = runTest {
        val expected = RepositoryResult.Success(aldricDto.toDomain())

        assertEquals(expected, repository.updateExhaustion("1", 2))
        assertEquals(expected, repository.updateInspiration("1", false))

        assertEquals(
            listOf("1" to UpdateExhaustionRequest(2), "1" to UpdateInspirationRequest(false)),
            api.requests,
        )
    }

    @Test
    fun `returns the server error`() = runTest {
        api.response = { throw java.io.IOException("offline") }

        assertEquals(RepositoryResult.Failure(RepositoryError.Network), repository.updateExhaustion("1", 1))
    }
}
