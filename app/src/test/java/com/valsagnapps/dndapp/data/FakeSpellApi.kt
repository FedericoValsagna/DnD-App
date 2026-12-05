package com.valsagnapps.dndapp.data

import com.valsagnapps.dndapp.data.remote.SpellApi
import com.valsagnapps.dndapp.data.remote.SpellDto
import com.valsagnapps.dndapp.data.remote.SpellSummaryDto

/** Records every request path and answers with [list] and [detail]. */
class FakeSpellApi : SpellApi {
    var list: () -> List<SpellSummaryDto> = { emptyList() }
    var detail: (id: String) -> SpellDto = { error("not configured") }
    val requests = mutableListOf<String>()

    override suspend fun listSpells(): List<SpellSummaryDto> {
        requests += "spells"
        return list()
    }

    override suspend fun getSpell(id: String): SpellDto {
        requests += "spells/$id"
        return detail(id)
    }
}
