package com.leroyfabbri.wfbuildrecommender.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendedBuildPresetsTest {

    @Test
    fun `forWarframe restituisce un preset per un warframe noto`() {
        val preset = RecommendedBuildPresets.forWarframe("Rhino")
        assertNotNull(preset)
    }

    @Test
    fun `forWarframe restituisce null per un nome non in catalogo`() {
        val preset = RecommendedBuildPresets.forWarframe("PippoBaudo")
        assertNull(preset)
    }

    @Test
    fun `ogni preset contiene almeno una mod`() {
        RecommendedBuildPresets.presets.forEach { (warframeName, mods) ->
            assertTrue(
                "Il preset per $warframeName non deve essere vuoto",
                mods.isNotEmpty()
            )
        }
    }

    @Test
    fun `tutti i nomi delle mod nei preset esistono davvero nel catalogo mod`() {
        val allModNames = ModSeedData.mods.map { it.name }.toSet()

        RecommendedBuildPresets.presets.forEach { (warframeName, modNames) ->
            modNames.forEach { modName ->
                assertTrue(
                    "La mod '$modName' nel preset di $warframeName non esiste",
                    modName in allModNames
                )
            }
        }
    }

    @Test
    fun `ogni warframe con un preset esiste nel WarframeCatalog`() {
        val allWarframeNames = WarframeCatalog.names.toSet()

        RecommendedBuildPresets.presets.keys.forEach { warframeName ->
            assertTrue(
                "'$warframeName' ha un preset ma non è nel WarframeCatalog",
                warframeName in allWarframeNames
            )
        }
    }
}
