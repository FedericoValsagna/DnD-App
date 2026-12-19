package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.SpellApi
import com.valsagnapps.dndapp.data.remote.toDomain
import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellDetail
import kotlinx.serialization.json.Json

/**
 * The catalog doesn't change while the app runs (it's in the server's code), so the list is asked once and kept
 * in memory. A failure isn't kept: the next call asks again.
 *
 * @param logFailure receives every exception turned into a [RepositoryError], as in [RemoteCharacterRepository].
 */
class RemoteSpellRepository(private val api: SpellApi, json: Json, logFailure: (Throwable) -> Unit = {}) :
    SpellRepository {

    private val call = RemoteCall(json, logFailure)

    @Volatile
    private var spells: List<Spell>? = null

    override suspend fun listSpells(): RepositoryResult<List<Spell>> = spells?.let { RepositoryResult.Success(it) }
        ?: call { api.listSpells().map { it.toDomain() } }.also { result ->
            if (result is RepositoryResult.Success) spells = result.value
        }

    override suspend fun getSpell(id: String): RepositoryResult<SpellDetail> = call { api.getSpell(id).toDomain() }
}
