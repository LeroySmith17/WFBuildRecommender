package com.leroyfabbri.wfbuildrecommender.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuildTargetCatalogTest {

    @Test
    fun `catalogFor WARFRAME restituisce esattamente il WarframeCatalog`() {
        val result = catalogFor(ModCategory.WARFRAME)
        assertEquals(WarframeCatalog.entries.map { it.name }, result.map { it.name })
    }

    @Test
    fun `catalogFor PRIMARY restituisce esattamente il PrimaryWeaponCatalog`() {
        val result = catalogFor(ModCategory.PRIMARY)
        assertEquals(PrimaryWeaponCatalog.entries.map { it.name }, result.map { it.name })
    }

    @Test
    fun `nessun catalogo e' vuoto`() {
        ModCategory.entries.forEach { category ->
            assertTrue(
                "Il catalogo per $category non dovrebbe essere vuoto",
                catalogFor(category).isNotEmpty()
            )
        }
    }

    @Test
    fun `displayLabel restituisce un'etichetta diversa per ogni categoria`() {
        val labels = ModCategory.entries.map { it.displayLabel() }
        assertEquals(
            "Le etichette dovrebbero essere tutte diverse tra loro",
            labels.size, labels.toSet().size
        )
    }

    @Test
    fun `imageForTarget trova l'immagine per un target esistente`() {
        val image = imageForTarget(ModCategory.WARFRAME, "Excalibur")
        assertTrue(image != null)
    }

    @Test
    fun `imageForTarget restituisce null per un target inesistente`() {
        val image = imageForTarget(ModCategory.WARFRAME, "PippoBaudo")
        assertEquals(null, image)
    }
}
