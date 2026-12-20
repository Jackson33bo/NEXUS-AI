package com.nexusai.app.domain.models

import java.util.UUID

/** Rasgo de personalidad de un NPC. */
data class Trait(
    val name: String,
    /** Intensidad del rasgo entre 0.0 y 1.0. */
    val intensity: Double = 0.5
) {
    init {
        require(intensity in 0.0..1.0) { "Intensity must be between 0.0 and 1.0" }
    }
}

/** Personalidad completa de un NPC. Afecta realmente a las respuestas generadas. */
data class Personality(
    val name: String,
    val id: String,
    val age: Int? = null,
    val profession: String = "",
    val description: String = "",
    val biography: String = "",
    val personalHistory: String = "",
    val traits: List<Trait> = emptyList(),
    val temperament: String = "",
    val speakingStyle: String = "",
    val sociability: Double = 0.5,
    val trustBase: Double = 0.5,
    val values: List<String> = emptyList(),
    val likes: List<String> = emptyList(),
    val dislikes: List<String> = emptyList(),
    val fears: List<String> = emptyList(),
    val motivations: List<String> = emptyList(),
    val secrets: List<String> = emptyList(),
    val knowledgeLimits: List<String> = emptyList(),
    val memoryEnabled: Boolean = true,
    val emotionEnabled: Boolean = true,
    val autonomyEnabled: Boolean = true,
    val initiativeLevel: Double = 0.5,
    val maxContextTokens: Int = 2048,
    val imagePath: String? = null
) {
    init {
        require(sociability in 0.0..1.0)
        require(trustBase in 0.0..1.0)
        require(initiativeLevel in 0.0..1.0)
        require(maxContextTokens > 0)
    }

    /** Construye la instrucción de sistema (system prompt) contextualizada para este personaje. */
    fun buildSystemPrompt(): String {
        val sb = StringBuilder()
        sb.append("Eres ").append(name).append(". ")
        if (age != null) sb.append("Tienes ").append(age).append(" años. ")
        if (profession.isNotEmpty()) sb.append("Tu profesión es ").append(profession).append(". ")
        if (description.isNotEmpty()) sb.append(description).append(" ")
        if (biography.isNotEmpty()) {
            sb.append("Historia personal: ").append(biography).append(" ")
        }
        if (traits.isNotEmpty()) {
            sb.append("Rasgos de personalidad: ")
            sb.append(traits.joinToString { "${it.name} (${it.intensity})" })
            sb.append(". ")
        }
        if (temperament.isNotEmpty()) sb.append("Temperamento: ").append(temperament).append(". ")
        if (speakingStyle.isNotEmpty()) sb.append("Forma de hablar: ").append(speakingStyle).append(". ")
        if (values.isNotEmpty()) {
            sb.append("Valores: ").append(values.joinToString(", ")).append(". ")
        }
        if (likes.isNotEmpty()) {
            sb.append("Te gustan: ").append(likes.joinToString(", ")).append(". ")
        }
        if (dislikes.isNotEmpty()) {
            sb.append("No te gustan: ").append(dislikes.joinToString(", ")).append(". ")
        }
        if (fears.isNotEmpty()) {
            sb.append("Temes: ").append(fears.joinToString(", ")).append(". ")
        }
        if (motivations.isNotEmpty()) {
            sb.append("Motivaciones: ").append(motivations.joinToString(", ")).append(". ")
        }
        if (secrets.isNotEmpty()) {
            sb.append("Tienes secretos que no revelarás a menos que sea necesario: ")
            sb.append(secrets.joinToString(", ")).append(". ")
        }
        if (knowledgeLimits.isNotEmpty()) {
            sb.append("No conoces ni debes inventar: ")
            sb.append(knowledgeLimits.joinToString(", ")).append(". ")
        }
        sb.append("Responde siempre en primera persona, coherente con tu identidad e historia. ")
        sb.append("No inventes información que nunca hayas recibido o descubierto. ")
        sb.append("Mantén tu personalidad y emociones actuales en cada respuesta.")
        return sb.toString()
    }

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "name" to name,
            "id" to id,
            "age" to age,
            "profession" to profession,
            "description" to description,
            "biography" to biography,
            "personalHistory" to personalHistory,
            "traits" to traits.map { mapOf("name" to it.name, "intensity" to it.intensity) },
            "temperament" to temperament,
            "speakingStyle" to speakingStyle,
            "sociability" to sociability,
            "trustBase" to trustBase,
            "values" to values,
            "likes" to likes,
            "dislikes" to dislikes,
            "fears" to fears,
            "motivations" to motivations,
            "secrets" to secrets,
            "knowledgeLimits" to knowledgeLimits,
            "memoryEnabled" to memoryEnabled,
            "emotionEnabled" to emotionEnabled,
            "autonomyEnabled" to autonomyEnabled,
            "initiativeLevel" to initiativeLevel,
            "maxContextTokens" to maxContextTokens,
            "imagePath" to imagePath
        )
    }

    companion object {
        fun fromMap(map: Map<String, *>): Personality {
            val traits = (map["traits"] as? List<*>)
                ?.mapNotNull { it ->
                    (it as? Map<*, *>)?.let { traitMap ->
                        Trait(traitMap["name"]?.toString() ?: "", (traitMap["intensity"] as? Double) ?: 0.5)
                    }
                } ?: emptyList()
            return Personality(
                name = map["name"]?.toString() ?: "",
                id = map["id"]?.toString() ?: UUID.randomUUID().toString(),
                age = (map["age"] as? Int) ?: (map["age"] as? String)?.toIntOrNull(),
                profession = map["profession"]?.toString() ?: "",
                description = map["description"]?.toString() ?: "",
                biography = map["biography"]?.toString() ?: "",
                personalHistory = map["personalHistory"]?.toString() ?: "",
                traits = traits,
                temperament = map["temperament"]?.toString() ?: "",
                speakingStyle = map["speakingStyle"]?.toString() ?: "",
                sociability = (map["sociability"] as? Double) ?: 0.5,
                trustBase = (map["trustBase"] as? Double) ?: 0.5,
                values = (map["values"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                likes = (map["likes"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                dislikes = (map["dislikes"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                fears = (map["fears"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                motivations = (map["motivations"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                secrets = (map["secrets"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                knowledgeLimits = (map["knowledgeLimits"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                memoryEnabled = (map["memoryEnabled"] as? Boolean) ?: true,
                emotionEnabled = (map["emotionEnabled"] as? Boolean) ?: true,
                autonomyEnabled = (map["autonomyEnabled"] as? Boolean) ?: true,
                initiativeLevel = (map["initiativeLevel"] as? Double) ?: 0.5,
                maxContextTokens = (map["maxContextTokens"] as? Int) ?: 2048,
                imagePath = map["imagePath"]?.toString()
            )
        }
    }
}
