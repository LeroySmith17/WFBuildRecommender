package com.leroyfabbri.wfbuildrecommender.data.local

object RecommendedBuildPresets {

    val presets: Map<String, List<String>> = mapOf(
        "Rhino" to listOf("Vitality", "Redirection", "Adaptation", "Intensify"),
        "Frost" to listOf("Vitality", "Redirection", "Adaptation", "Streamline"),
        "Mag" to listOf("Stretch", "Streamline", "Intensify", "Flow"),
        "Nova" to listOf("Stretch", "Streamline", "Intensify", "Flow"),
        "Volt" to listOf("Streamline", "Intensify", "Flow", "Vitality"),
        "Loki" to listOf("Streamline", "Flow", "Vitality", "Intensify"),
        "Ash" to listOf("Vitality", "Streamline", "Intensify", "Adaptation"),
        "Excalibur" to listOf("Vitality", "Redirection", "Intensify", "Streamline")
    )

    fun forWarframe(name: String): List<String>? = presets[name]
}
