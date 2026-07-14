package com.leroyfabbri.wfbuildrecommender.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModSeedDataTest {

    @Test
    fun `il catalogo mod non e' vuoto`() {
        assertTrue(ModSeedData.mods.isNotEmpty())
    }

    @Test
    fun `non ci sono nomi di mod duplicati`() {
        val names = ModSeedData.mods.map { it.name }
        assertEquals(
            "Ci sono nomi di mod duplicati nel catalogo",
            names.size, names.toSet().size
        )
    }

    @Test
    fun `ogni categoria ModCategory ha almeno una mod associata`() {
        ModCategory.entries.forEach { category ->
            val modsInCategory = ModSeedData.mods.filter { it.category == category }
            assertTrue(
                "Nessuna mod trovata per la categoria $category",
                modsInCategory.isNotEmpty()
            )
        }
    }
}
