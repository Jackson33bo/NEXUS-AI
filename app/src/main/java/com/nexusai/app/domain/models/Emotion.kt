package com.nexusai.app.domain.models

import java.time.Instant

/** Tipo de emoción soportado por el motor emocional. */
enum class EmotionType(val label: String, val colorRes: String) {
    JOY("Alegría", "emotion_joy"),
    SADNESS("Tristeza", "emotion_sadness"),
    ANGER("Enfado", "emotion_anger"),
    FEAR("Miedo", "emotion_fear"),
    TRUST("Confianza", "emotion_trust"),
    CURIOSITY("Curiosidad", "emotion_curiosity")
}

/** Valor de una emoción individual (0.0 a 1.0). */
data class EmotionValue(
    val type: EmotionType,
    val value: Double
) {
    init {
        require(value in 0.0..1.0) { "Emotion value must be between 0.0 and 1.0" }
    }
}

/** Estado emocional completo de un NPC en un momento dado. */
data class EmotionState(
    val emotions: Map<EmotionType, EmotionValue> = EmotionType.values().associateWith {
        EmotionValue(it, 0.0)
    }.toMap(),
    val updatedAt: Timestamp = Timestamp.now(),
    /** Emoción dominante actualmente. */
    val dominant: EmotionType = EmotionType.Neutral.placeholder
) {
    /** Emoción dominante real (la de mayor valor). */
    fun realDominant(): EmotionType =
        emotions.maxByOrNull { it.value.value }?.key ?: EmotionType.TRUST

    fun intensityOf(type: EmotionType): Double = emotions[type]?.value ?: 0.0

    fun withEmotion(type: EmotionType, value: Double): EmotionState {
        val updated = emotions.toMutableMap()
        updated[type] = EmotionValue(type, value.coerceIn(0.0, 1.0))
        return copy(emotions = updated, updatedAt = Timestamp.now(), dominant = realDominant())
    }

    fun decay(factor: Double): EmotionState {
        require(factor in 0.0..1.0)
        val updated = emotions.toMutableMap()
        updated.forEach { (_, ev) -> updated[ev.type] = EmotionValue(ev.type, ev.value * factor) }
        return copy(emotions = updated, updatedAt = Timestamp.now(), dominant = realDominant())
    }

    fun toMap(): Map<String, Any?> {
        return emotions.mapValues { it.value.value } + ("updatedAt" to updatedAt.toIso())
    }

    companion object {
        private val Neutral_PLACEHOLDER: EmotionType = EmotionType.TRUST
        fun initial(): EmotionState = EmotionState(dominant = EmotionType.TRUST)

        fun fromMap(map: Map<String, *>): EmotionState {
            val emotions = mutableMapOf<EmotionType, EmotionValue>()
            EmotionType.values().forEach { t ->
                val v = map[t.name] as? Double ?: 0.0
                emotions[t] = EmotionValue(t, v.coerceIn(0.0, 1.0))
            }
            val dominantName = map["dominant"]?.toString()
            val dominant = EmotionType.values().firstOrNull { it.name == dominantName } ?: EmotionType.TRUST
            val updatedAt = Timestamp.parse(map["updatedAt"]?.toString() ?: Instant.now().toString())
            return EmotionState(emotions = emotions.toMap(), updatedAt = updatedAt, dominant = dominant)
        }

        private val placeholder by lazy { EmotionType.TRUST }
        // Se usa solo para inicializar la propiedad `dominant`; realDominant() devuelve el verdadero.
        val EmotionType.Neutral: EmotionType
            get() = placeholder
    }
}
