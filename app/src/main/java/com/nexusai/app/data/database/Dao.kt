package com.nexusai.app.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NpcDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(npc: NpcEntity)

    @Query("SELECT * FROM npcs")
    suspend fun getAll(): List<NpcEntity>

    @Query("SELECT * FROM npcs WHERE id = :id")
    suspend fun getById(id: String): NpcEntity?

    @Delete
    suspend fun delete(npc: NpcEntity)

    @Query("DELETE FROM npcs WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM npcs")
    suspend fun count(): Int
}

@Dao
interface MemoryDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(memory: MemoryEntity)

    @Query("SELECT * FROM memories WHERE npcId = :npcId ORDER BY createdAt DESC")
    suspend fun getByNpc(npcId: String): List<MemoryEntity>

    @Query("SELECT * FROM memories WHERE npcId = :npcId AND type = :type ORDER BY createdAt DESC")
    suspend fun getByType(npcId: String, type: String): List<MemoryEntity>

    @Query("SELECT * FROM memories WHERE content LIKE :query LIMIT :limit")
    suspend fun search(query: String, limit: Int): List<MemoryEntity>

    @Delete
    suspend fun delete(memory: MemoryEntity)

    @Query("UPDATE memories SET consolidated = 1 WHERE npcId = :npcId AND importance >= :threshold")
    suspend fun consolidate(npcId: String, threshold: Double)
}

@Dao
interface RelationshipDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(rel: RelationshipEntity)

    @Query("SELECT * FROM relationships WHERE npcId = :npcId AND targetId = :targetId")
    suspend fun get(npcId: String, targetId: String): RelationshipEntity?

    @Query("SELECT * FROM relationships WHERE npcId = :npcId")
    suspend fun getByNpc(npcId: String): List<RelationshipEntity>

    @Delete
    suspend fun delete(rel: RelationshipEntity)
}

@Dao
interface SessionDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE npcId = :npcId ORDER BY lastUpdatedAt DESC")
    suspend fun getByNpc(npcId: String): List<SessionEntity>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: String): SessionEntity?

    @Delete
    suspend fun delete(session: SessionEntity)
}

@Dao
interface MessageDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getBySession(sessionId: String): List<MessageEntity>

    @Query("DELETE FROM messages WHERE sessionId = :sessionId")
    suspend fun deleteBySession(sessionId: String)
}

@Dao
interface ModelDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(model: ModelEntity)

    @Query("SELECT * FROM models")
    suspend fun getAll(): List<ModelEntity>

    @Query("SELECT * FROM models WHERE id = :id")
    suspend fun getById(id: String): ModelEntity?

    @Query("SELECT * FROM models WHERE status = 'READY' LIMIT 1")
    suspend fun getActive(): ModelEntity?

    @Delete
    suspend fun delete(model: ModelEntity)
}

@Dao
interface ProjectDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(project: ProjectEntity)

    @Query("SELECT * FROM projects")
    suspend fun getAll(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: String): ProjectEntity?

    @Delete
    suspend fun delete(project: ProjectEntity)
}

@Dao
interface BehaviorDao {
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insert(behavior: BehaviorEntity)

    @Query("SELECT * FROM behaviors WHERE npcId = :npcId")
    suspend fun getByNpc(npcId: String): List<BehaviorEntity>

    @Query("SELECT * FROM behaviors")
    suspend fun getAll(): List<BehaviorEntity>

    @Query("SELECT * FROM behaviors WHERE id = :id")
    suspend fun getById(id: String): BehaviorEntity?

    @Delete
    suspend fun delete(behavior: BehaviorEntity)
}
