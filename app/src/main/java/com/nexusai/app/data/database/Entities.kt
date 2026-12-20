package com.nexusai.app.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "npcs")
data class NpcEntity(
    @PrimaryKey val id: String,
    val name: String,
    val profession: String,
    val personalityJson: String,
    val emotionJson: String,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val npcId: String,
    val type: String,
    val content: String,
    val createdAt: String,
    val importance: Double,
    val confidence: Double,
    val source: String,
    val consolidated: Boolean
)

@Entity(tableName = "relationships")
data class RelationshipEntity(
    @PrimaryKey val id: String,
    val npcId: String,
    val targetId: String,
    val trust: Double,
    val friendship: Double,
    val respect: Double,
    val hostility: Double,
    val familiarity: Double,
    val updatedAt: String
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val npcId: String,
    val title: String,
    val createdAt: String,
    val lastUpdatedAt: String,
    val messageCount: Int
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val npcId: String,
    val isPlayer: Boolean,
    val content: String,
    val timestamp: String
)

@Entity(tableName = "models")
data class ModelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val filePath: String,
    val sizeBytes: Long,
    val status: String,
    val contextSize: Int,
    val temperature: Double,
    val topP: Double,
    val topK: Int,
    val maxTokens: Int,
    val repeatPenalty: Double,
    val threads: Int,
    val useMlock: Boolean,
    val useMmap: Boolean,
    val compatibilityNote: String,
    val registeredAt: String,
    val lastUsedAt: String?
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val projectJson: String,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "behaviors")
data class BehaviorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val npcId: String?,
    val graphJson: String,
    val createdAt: String,
    val updatedAt: String,
    val active: Boolean
)
