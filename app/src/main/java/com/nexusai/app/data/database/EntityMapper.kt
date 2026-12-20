package com.nexusai.app.data.database

import com.nexusai.app.domain.models.*

/** Mappers entre entidades de Room y modelos de dominio. */
object EntityMapper {

    fun NpcEntity.toDomain(): Npc {
        val personality = Personality.fromMap(
            com.nexusai.app.util.Json.toMap(personalityJson)
        )
        val emotion = EmotionState.fromMap(
            com.nexusai.app.util.Json.toMap(emotionJson)
        )
        return Npc(
            id = NpcId(id),
            personality = personality,
            createdAt = Timestamp.parse(createdAt),
            updatedAt = Timestamp.parse(updatedAt),
            emotionState = emotion
        )
    }

    fun Npc.toEntity(): NpcEntity {
        return NpcEntity(
            id = id.value,
            name = personality.name,
            profession = personality.profession,
            personalityJson = com.nexusai.app.util.Json.toJson(personality.toMap()),
            emotionJson = com.nexusai.app.util.Json.toJson(emotionState.toMap()),
            createdAt = createdAt.toIso(),
            updatedAt = updatedAt.toIso()
        )
    }

    fun MemoryEntity.toDomain(): MemoryEntry {
        return MemoryEntry(
            id = MemoryId(id),
            npcId = NpcId(npcId),
            type = MemoryType.valueOf(type),
            content = content,
            createdAt = Timestamp.parse(createdAt),
            importance = importance,
            confidence = confidence,
            source = source,
            consolidated = consolidated
        )
    }

    fun MemoryEntry.toEntity(npcId: String): MemoryEntity {
        return MemoryEntity(
            id = id.value,
            npcId = npcId,
            type = type.name,
            content = content,
            createdAt = createdAt.toIso(),
            importance = importance,
            confidence = confidence,
            source = source,
            consolidated = consolidated
        )
    }

    fun RelationshipEntity.toDomain(): Relationship {
        return Relationship(
            targetId = targetId,
            trust = trust,
            friendship = friendship,
            respect = respect,
            hostility = hostility,
            familiarity = familiarity,
            updatedAt = Timestamp.parse(updatedAt)
        )
    }

    fun Relationship.toEntity(npcId: String): RelationshipEntity {
        return RelationshipEntity(
            id = java.util.UUID.randomUUID().toString(),
            npcId = npcId,
            targetId = targetId,
            trust = trust,
            friendship = friendship,
            respect = respect,
            hostility = hostility,
            familiarity = familiarity,
            updatedAt = updatedAt.toIso()
        )
    }

    fun SessionEntity.toDomain(): ConversationSession {
        return ConversationSession(
            id = SessionId(id),
            npcId = NpcId(npcId),
            title = title,
            createdAt = Timestamp.parse(createdAt),
            lastUpdatedAt = Timestamp.parse(lastUpdatedAt),
            messageCount = messageCount
        )
    }

    fun ConversationSession.toEntity(): SessionEntity {
        return SessionEntity(
            id = id.value,
            npcId = npcId.value,
            title = title,
            createdAt = createdAt.toIso(),
            lastUpdatedAt = lastUpdatedAt.toIso(),
            messageCount = messageCount
        )
    }

    fun MessageEntity.toDomain(): ConversationMessage {
        return ConversationMessage(
            id = id,
            sessionId = SessionId(sessionId),
            npcId = NpcId(npcId),
            isPlayer = isPlayer,
            content = content,
            timestamp = Timestamp.parse(timestamp)
        )
    }

    fun ConversationMessage.toEntity(): MessageEntity {
        return MessageEntity(
            id = id,
            sessionId = sessionId.value,
            npcId = npcId.value,
            isPlayer = isPlayer,
            content = content,
            timestamp = timestamp.toIso()
        )
    }

    fun ModelEntity.toDomain(): ModelInfo {
        return ModelInfo(
            id = ModelId(id),
            name = name,
            filePath = filePath,
            sizeBytes = sizeBytes,
            status = ModelStatus.valueOf(status),
            contextSize = contextSize,
            temperature = temperature,
            topP = topP,
            topK = topK,
            maxTokens = maxTokens,
            repeatPenalty = repeatPenalty,
            threads = threads,
            useMlock = useMlock,
            useMmap = useMmap,
            compatibilityNote = compatibilityNote,
            registeredAt = Timestamp.parse(registeredAt),
            lastUsedAt = lastUsedAt?.let { Timestamp.parse(it) }
        )
    }

    fun ModelInfo.toEntity(): ModelEntity {
        return ModelEntity(
            id = id.value,
            name = name,
            filePath = filePath,
            sizeBytes = sizeBytes,
            status = status.name,
            contextSize = contextSize,
            temperature = temperature,
            topP = topP,
            topK = topK,
            maxTokens = maxTokens,
            repeatPenalty = repeatPenalty,
            threads = threads,
            useMlock = useMlock,
            useMmap = useMmap,
            compatibilityNote = compatibilityNote,
            registeredAt = registeredAt.toIso(),
            lastUsedAt = lastUsedAt?.toIso()
        )
    }

    fun ProjectEntity.toDomain(): Project {
        return com.nexusai.app.domain.models.Project.fromMap(
            com.nexusai.app.util.Json.toMap(projectJson)
        )
    }

    fun Project.toEntity(): ProjectEntity {
        return ProjectEntity(
            id = id.value,
            name = name,
            projectJson = com.nexusai.app.util.Json.toJson(toMap()),
            createdAt = createdAt.toIso(),
            updatedAt = updatedAt.toIso()
        )
    }

    fun BehaviorEntity.toDomain(): com.nexusai.app.domain.models.BehaviorGraph {
        return com.nexusai.app.domain.models.BehaviorGraph.fromMap(
            com.nexusai.app.util.Json.toMap(graphJson)
        )
    }

    fun BehaviorGraph.toEntity(): BehaviorEntity {
        return BehaviorEntity(
            id = id,
            name = name,
            npcId = npcId,
            graphJson = com.nexusai.app.util.Json.toJson(toMap()),
            createdAt = createdAt.toIso(),
            updatedAt = updatedAt.toIso(),
            active = active
        )
    }
}
