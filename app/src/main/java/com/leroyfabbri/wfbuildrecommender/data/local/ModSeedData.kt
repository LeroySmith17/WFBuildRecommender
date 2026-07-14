package com.leroyfabbri.wfbuildrecommender.data.local

object ModSeedData {

    val mods: List<Mod> = listOf(
        // Warframe mods
        Mod(name = "Vitality", category = ModCategory.WARFRAME, polarity = Polarity.VAZARIN, drainCost = 6, description = "Aumenta la salute massima del +440%."),
        Mod(name = "Redirection", category = ModCategory.WARFRAME, polarity = Polarity.VAZARIN, drainCost = 6, description = "Aumenta lo scudo massimo del +440%."),
        Mod(name = "Streamline", category = ModCategory.WARFRAME, polarity = Polarity.NARAMON, drainCost = 6, description = "Riduce il costo di energia delle abilità del -30%."),
        Mod(name = "Intensify", category = ModCategory.WARFRAME, polarity = Polarity.NONE, drainCost = 6, description = "Aumenta la forza delle abilità del +30%."),
        Mod(name = "Stretch", category = ModCategory.WARFRAME, polarity = Polarity.NARAMON, drainCost = 6, description = "Aumenta il raggio delle abilità del +45%."),
        Mod(name = "Flow", category = ModCategory.WARFRAME, polarity = Polarity.ZENURIK, drainCost = 6, description = "Aumenta l'energia massima del +150%."),
        Mod(name = "Adaptation", category = ModCategory.WARFRAME, polarity = Polarity.UMBRA, drainCost = 6, description = "Aumenta la resistenza al tipo di danno subito di recente."),

        // Primary weapon mods
        Mod(name = "Serration", category = ModCategory.PRIMARY, polarity = Polarity.MADURAI, drainCost = 9, description = "Aumenta il danno base del +165%."),
        Mod(name = "Split Chamber", category = ModCategory.PRIMARY, polarity = Polarity.NONE, drainCost = 9, description = "Aggiunge il +90% di probabilità di sparare un proiettile extra."),
        Mod(name = "Point Strike", category = ModCategory.PRIMARY, polarity = Polarity.MADURAI, drainCost = 5, description = "Aumenta la probabilità di colpo critico del +150%."),
        Mod(name = "Vital Sense", category = ModCategory.PRIMARY, polarity = Polarity.NONE, drainCost = 5, description = "Aumenta il moltiplicatore di danno critico del +120%."),
        Mod(name = "Heavy Caliber", category = ModCategory.PRIMARY, polarity = Polarity.NONE, drainCost = 11, description = "Aumenta molto il danno ma riduce la precisione."),

        // Secondary weapon mods
        Mod(name = "Hornet Strike", category = ModCategory.SECONDARY, polarity = Polarity.MADURAI, drainCost = 9, description = "Aumenta il danno base delle secondarie del +165%."),
        Mod(name = "Lethal Torrent", category = ModCategory.SECONDARY, polarity = Polarity.NONE, drainCost = 7, description = "Aumenta probabilità critica e cadenza di fuoco."),
        Mod(name = "Barrel Diffusion", category = ModCategory.SECONDARY, polarity = Polarity.NONE, drainCost = 6, description = "Aumenta la probabilità di colpo critico delle secondarie."),
        Mod(name = "Pistol Pestilence", category = ModCategory.SECONDARY, polarity = Polarity.NONE, drainCost = 8, description = "Aumenta il danno da status delle secondarie."),

        // Melee weapon mods
        Mod(name = "Pressure Point", category = ModCategory.MELEE, polarity = Polarity.MADURAI, drainCost = 6, description = "Aumenta il danno base in mischia del +120%."),
        Mod(name = "Berserker Fury", category = ModCategory.MELEE, polarity = Polarity.NONE, drainCost = 9, description = "Aumenta la velocità d'attacco dopo un colpo critico."),
        Mod(name = "Organ Shatter", category = ModCategory.MELEE, polarity = Polarity.MADURAI, drainCost = 6, description = "Aumenta la probabilità di colpo critico in mischia."),
        Mod(name = "Blood Rush", category = ModCategory.MELEE, polarity = Polarity.NONE, drainCost = 9, description = "Aumenta la probabilità critica in base alla combo counter."),
        Mod(name = "Weeping Wounds", category = ModCategory.MELEE, polarity = Polarity.NONE, drainCost = 9, description = "Aumenta la probabilità di status in base alla combo counter.")
    )
}
