package com.leroyfabbri.wfbuildrecommender.data.local

fun catalogFor(category: ModCategory): List<CatalogEntry> = when (category) {
    ModCategory.WARFRAME -> WarframeCatalog.entries
    ModCategory.PRIMARY -> PrimaryWeaponCatalog.entries
    ModCategory.SECONDARY -> SecondaryWeaponCatalog.entries
    ModCategory.MELEE -> MeleeWeaponCatalog.entries
}

fun imageForTarget(category: ModCategory, name: String): Int? =
    catalogFor(category).find { it.name == name }?.imageRes

/** Etichetta leggibile per l'utente, usata in liste e dettaglio. */
fun ModCategory.displayLabel(): String = when (this) {
    ModCategory.WARFRAME -> "Warframe"
    ModCategory.PRIMARY -> "Arma primaria"
    ModCategory.SECONDARY -> "Arma secondaria"
    ModCategory.MELEE -> "Arma melee"
}
