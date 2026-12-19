package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.CastingTimeDto
import com.valsagnapps.dndapp.data.remote.SpellSummaryDto
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class RemoteSpellRepositoryTest {

    private val api = FakeSpellApi()
    private val repository = RemoteSpellRepository(api, Json { ignoreUnknownKeys = true })

    private val fireball = SpellSummaryDto(
        id = "FIREBALL",
        name = "Fireball",
        level = 3,
        school = "EVOCATION",
        classes = listOf("SORCERER", "WIZARD"),
        castingTime = CastingTimeDto(1, "ACTION"),
        duration = "Instantaneous",
    )

    @Test
    fun `asks for the list once and keeps it`() = runTest {
        api.list = { listOf(fireball) }

        repository.listSpells()
        val result = repository.listSpells()

        assertEquals(listOf("Fireball"), (result as RepositoryResult.Success).value.map { it.name })
        assertEquals(listOf("spells"), api.requests)
    }

    @Test
    fun `asks again after a failure`() = runTest {
        api.list = { throw IOException("offline") }
        assertEquals(RepositoryResult.Failure(RepositoryError.Network), repository.listSpells())

        api.list = { listOf(fireball) }
        assertTrue(repository.listSpells() is RepositoryResult.Success)
        assertEquals(listOf("spells", "spells"), api.requests)
    }

    @Test
    fun `asks for a spell by its id`() = runTest {
        api.detail = { throw IOException("offline") }

        assertEquals(RepositoryResult.Failure(RepositoryError.Network), repository.getSpell("FIREBALL"))
        assertEquals(listOf("spells/FIREBALL"), api.requests)
    }
}
