package com.nexusai.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.room.RoomDatabase.Callback
import androidx.room.RoomDatabase

@Database(
    entities = [
        NpcEntity::class,
        MemoryEntity::class,
        RelationshipEntity::class,
        SessionEntity::class,
        MessageEntity::class,
        ModelEntity::class,
        ProjectEntity::class,
        BehaviorEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun npcDao(): NpcDao
    abstract fun memoryDao(): MemoryDao
    abstract fun relationshipDao(): RelationshipDao
    abstract fun sessionDao(): SessionDao
    abstract fun messageDao(): MessageDao
    abstract fun modelDao(): ModelDao
    abstract fun projectDao(): ProjectDao
    abstract fun behaviorDao(): BehaviorDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nexus_ai_database"
                )
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Se insertan los personajes de demostración desde la aplicación.
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        /** Migración de la versión 1 a la 2 (añade tabla de comportamientos). */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS behaviors (id TEXT PRIMARY KEY, name TEXT, npcId TEXT, graphJson TEXT, createdAt TEXT, updatedAt TEXT, active INTEGER)"
                )
            }
        }
    }
}
