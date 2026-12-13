package com.gripcut.effects

data class EffectDefinition(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val parameters: List<EffectParameter>,
    val fragmentShader: String
)

data class EffectParameter(
    val id: String,
    val kind: String,
    val label: String,
    val defaultValue: String,
    val min: Float? = null,
    val max: Float? = null,
    val step: Float? = null,
    val options: List<String> = emptyList(),
    val group: String? = null
)

data class EffectInstance(
    val definition: EffectDefinition,
    val values: MutableMap<String, String> = definition.parameters.associate { it.id to it.defaultValue }.toMutableMap()
)
