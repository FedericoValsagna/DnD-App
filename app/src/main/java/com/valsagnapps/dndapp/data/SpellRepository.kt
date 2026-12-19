package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.domain.Spell
import com.valsagnapps.dndapp.domain.SpellDetail

/** The spell catalog: the light list to filter in the app, and each spell's text when it's opened. */
interface SpellRepository {
    /** Ordered by level and name. */
    suspend fun listSpells(): RepositoryResult<List<Spell>>

    suspend fun getSpell(id: String): RepositoryResult<SpellDetail>
}
