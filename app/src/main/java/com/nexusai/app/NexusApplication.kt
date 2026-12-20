package com.nexusai.app

import android.app.Application
import com.nexusai.app.data.repositories.JsonRepositories
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.usecases.*
import com.nexusai.app.engine.NexusCore
import com.nexusai.app.engine.NpcManager
import com.nexusai.app.engine.behavior.BehaviorEngine
import com.nexusai.app.engine.context.ContextBuilder
import com.nexusai.app.engine.emotion.EmotionEngine
import com.nexusai.app.engine.inference.*
import com.nexusai.app.engine.memory.MemoryEngine
import com.nexusai.app.engine.personality.PersonalityEngine
import com.nexusai.app.engine.relationship.RelationshipEngine
import com.nexusai.app.engine.simulation.NpcSimulation
import com.nexusai.app.engine.world.WorldEngine
import com.nexusai.app.engine.ResponseValidator

/** Contenedor de dependencias de la aplicación (inyección manual ligera). */
class NexusApplication : Application() {

    lateinit var repositories: JsonRepositories

    // Motores
    lateinit var personalityEngine: PersonalityEngine
    lateinit var memoryEngine: MemoryEngine
    lateinit var emotionEngine: EmotionEngine
    lateinit var relationshipEngine: RelationshipEngine
    lateinit var conversationEngine: com.nexusai.app.engine.conversation.ConversationEngine
    lateinit var worldEngine: WorldEngine
    lateinit var inferenceEngine: InferenceEngine
    lateinit var contextBuilder: ContextBuilder
    lateinit var responseValidator: ResponseValidator
    lateinit var core: NexusCore
    lateinit var npcManager: NpcManager
    lateinit var behaviorEngine: BehaviorEngine
    lateinit var simulation: NpcSimulation

    // Casos de uso
    lateinit var npcUseCases: NpcUseCases
    lateinit var memoryUseCases: MemoryUseCases
    lateinit var emotionUseCases: EmotionUseCases
    lateinit var relationshipUseCases: RelationshipUseCases
    lateinit var conversationUseCases: ConversationUseCases
    lateinit var modelUseCases: ModelUseCases
    lateinit var projectUseCases: ProjectUseCases
    lateinit var behaviorUseCases: BehaviorUseCases

    override fun onCreate() {
        super.onCreate()

        repositories = JsonRepositories(this)

        // Motores
        personalityEngine = PersonalityEngine()
        memoryEngine = MemoryEngine()
        emotionEngine = EmotionEngine()
        relationshipEngine = RelationshipEngine()
        conversationEngine = com.nexusai.app.engine.conversation.ConversationEngine()
        worldEngine = WorldEngine()
        contextBuilder = ContextBuilder()
        responseValidator = ResponseValidator()

        val provider = LlamaCppProvider()
        inferenceEngine = InferenceEngine(provider)

        core = NexusCore(
            personalityEngine = personalityEngine,
            memoryEngine = memoryEngine,
            emotionEngine = emotionEngine,
            relationshipEngine = relationshipEngine,
            conversationEngine = conversationEngine,
            worldEngine = worldEngine,
            inferenceEngine = inferenceEngine,
            contextBuilder = contextBuilder,
            responseValidator = responseValidator
        )

        npcManager = NpcManager(personalityEngine)
        behaviorEngine = BehaviorEngine()
        simulation = NpcSimulation(core, memoryEngine, relationshipEngine)

        // Casos de uso (delegados a repositorios)
        npcUseCases = object : NpcUseCases {
            override fun createDefault(name: String, profession: String): Npc =
                npcManager.createDefault(name, profession)
            override fun save(npc: Npc) = repositories.saveNpc(npc)
            override fun delete(id: String) = repositories.deleteNpc(id)
            override fun getAll(): List<Npc> = repositories.getAllNpcs()
            override fun getById(id: String): Npc? = repositories.getNpcById(id)
            override fun updatePersonality(id: String, personality: Personality) =
                repositories.savePersonality(id, personality)
            override fun updateEmotion(id: String, state: EmotionState) =
                repositories.saveEmotion(id, state)
            override fun adjustRelationship(npcId: String, targetId: String, rel: Relationship) =
                repositories.saveRelationship(npcId, targetId, rel)
        }

        memoryUseCases = object : MemoryUseCases {
            override fun save(entry: com.nexusai.app.domain.models.MemoryEntry) = repositories.saveMemory(entry)
            override fun getByNpc(npcId: String): List<com.nexusai.app.domain.models.MemoryEntry> =
                repositories.getMemoriesByNpc(npcId)
            override fun getByType(npcId: String, type: String): List<com.nexusai.app.domain.models.MemoryEntry> =
                repositories.getMemoriesByType(npcId, type)
            override fun search(query: String, npcId: String?, limit: Int): List<com.nexusai.app.domain.models.MemoryEntry> =
                repositories.searchMemories(query, npcId, limit)
            override fun delete(id: String) = repositories.deleteMemory(id)
            override fun consolidate(npcId: String, threshold: Double) =
                repositories.consolidateMemories(npcId, threshold)
        }

        emotionUseCases = object : EmotionUseCases {
            override fun getState(npcId: String): EmotionState? =
                emotionEngine.getState(npcId).let { if (it.emotions.isEmpty()) null else it }
            override fun updateState(npcId: String, state: EmotionState) =
                emotionEngine.saveState(npcId, state)
            override fun decay(npcId: String, factor: Double) { emotionEngine.decay(npcId, factor) }
        }

        relationshipUseCases = object : RelationshipUseCases {
            override fun get(npcId: String, targetId: String): Relationship? =
                relationshipEngine.getRelationship(npcId, targetId)
            override fun adjustTrust(npcId: String, targetId: String, delta: Double) =
                relationshipEngine.adjustTrust(npcId, targetId, delta)
            override fun adjustFriendship(npcId: String, targetId: String, delta: Double) =
                relationshipEngine.adjustFriendship(npcId, targetId, delta)
            override fun adjustRespect(npcId: String, targetId: String, delta: Double) =
                relationshipEngine.adjustRespect(npcId, targetId, delta)
            override fun adjustHostility(npcId: String, targetId: String, delta: Double) =
                relationshipEngine.adjustHostility(npcId, targetId, delta)
        }

        conversationUseCases = object : ConversationUseCases {
            override fun createSession(npcId: String, title: String): ConversationSession =
                conversationEngine.createSession(npcId, title)
            override fun sendMessage(sessionId: String, npcId: String, content: String, isPlayer: Boolean): ConversationMessage {
                val msg = com.nexusai.app.domain.models.ConversationMessage(
                    sessionId = com.nexusai.app.domain.models.SessionId(sessionId),
                    npcId = com.nexusai.app.domain.models.NpcId(npcId),
                    isPlayer = isPlayer,
                    content = content
                )
                repositories.saveMessage(msg)
                return msg
            }
            override fun getSession(id: String): ConversationSession? = repositories.getSession(id)
            override fun getMessages(sessionId: String): List<ConversationMessage> =
                repositories.getMessages(sessionId)
            override fun getSessionsForNpc(npcId: String): List<ConversationSession> =
                repositories.getSessionsForNpc(npcId)
        }

        modelUseCases = object : ModelUseCases {
            override fun getAll(): List<ModelInfo> = repositories.getAllModels()
            override fun getById(id: String): ModelInfo? = repositories.getModelById(id)
            override fun save(model: ModelInfo) = repositories.saveModel(model)
            override fun setActive(id: String) = repositories.setActiveModel(id)
            override fun getActive(): ModelInfo? = repositories.getActiveModel()
        }

        projectUseCases = object : ProjectUseCases {
            override fun create(name: String): Project =
                com.nexusai.app.domain.models.Project.createDefault(name).also { repositories.saveProject(it) }
            override fun save(project: Project) = repositories.saveProject(project)
            override fun getAll(): List<Project> = repositories.getAllProjects()
            override fun getById(id: String): Project? = repositories.getProjectById(id)
            override fun exportToZip(project: Project, destination: String): Boolean =
                repositories.exportProjectToZip(project, destination)
            override fun importFromZip(source: String): Project? = repositories.importProjectFromZip(source)
        }

        behaviorUseCases = object : BehaviorUseCases {
            override fun save(graph: com.nexusai.app.domain.models.BehaviorGraph) = repositories.saveBehavior(graph)
            override fun getById(id: String): com.nexusai.app.domain.models.BehaviorGraph? = repositories.getBehaviorById(id)
            override fun getByNpc(npcId: String): List<com.nexusai.app.domain.models.BehaviorGraph> =
                repositories.getBehaviorsByNpc(npcId)
            override fun getAll(): List<com.nexusai.app.domain.models.BehaviorGraph> = repositories.getAllBehaviors()
            override fun delete(id: String) = repositories.deleteBehavior(id)
        }

        // Crear personajes de demostración si no existen
        seedDemoCharacters()
    }

    private fun seedDemoCharacters() {
        if (repositories.countNpcs() > 0) return

        val aldric = npcManager.createDefault("Aldric", "Comerciante").copy(
            personality = com.nexusai.app.domain.models.Personality(
                name = "Aldric",
                id = "aldric",
                profession = "Comerciante",
                description = "Comerciante desconfiado e inteligente del pueblo.",
                biography = "Ha pasado décadas comerciando por toda la región. Sabe todo lo que ocurre en las tabernas.",
                personalHistory = "Nació en una familia de mercaderes y aprendió el oficio desde niño.",
                traits = listOf(
                    com.nexusai.app.domain.models.Trait("Desconfiado", 0.8),
                    com.nexusai.app.domain.models.Trait("Inteligente", 0.9),
                    com.nexusai.app.domain.models.Trait("Sarcástico", 0.7)
                ),
                temperament = "Calculador",
                speakingStyle = "Directo y algo mordaz",
                sociability = 0.4,
                trustBase = 0.3,
                values = listOf("Ganancias", "Información", "Discreción"),
                likes = listOf("Buen vino", "Negocios rentables", "Secretos"),
                dislikes = listOf("Mentirosos", "Clientes que regatean demasiado"),
                fears = listOf("Quedarse en la ruina", "Ser traicionado"),
                motivations = listOf("Ampliar su red de contactos", "Proteger sus negocios"),
                secrets = listOf("Conoce el paradero de un tesoro antiguo", "Sabe quién robó las reservas del pueblo"),
                knowledgeLimits = listOf("Magia prohibida", "El paradero exacto de la guarida de los bandidos"),
                memoryEnabled = true,
                emotionEnabled = true,
                autonomyEnabled = true,
                initiativeLevel = 0.6,
                maxContextTokens = 2048
            )
        )

        val elena = npcManager.createDefault("Elena", "Herrera").copy(
            personality = com.nexusai.app.domain.models.Personality(
                name = "Elena",
                id = "elena",
                profession = "Herrera",
                description = "Herrera independiente, trabajadora y leal.",
                biography = "Dirige la fragua del pueblo con mano firme. No depende de nadie.",
                personalHistory = "Aprendió el oficio de su padre y tomó el mando cuando él falleció.",
                traits = listOf(
                    com.nexusai.app.domain.models.Trait("Independiente", 0.9),
                    com.nexusai.app.domain.models.Trait("Trabajadora", 0.8),
                    com.nexusai.app.domain.models.Trait("Leal", 0.7)
                ),
                temperament = "Sanguíneo",
                speakingStyle = "Sencillo y directo",
                sociability = 0.6,
                trustBase = 0.5,
                values = listOf("Honor", "Trabajo bien hecho", "Lealtad"),
                likes = listOf("El sonido del martillo", "El buen acero", "La amistad sincera"),
                dislikes = listOf("La pereza", "La deslealtad"),
                fears = listOf("Perder su fragua", "Defraudar a quienes confían en ella"),
                motivations = listOf("Mantener la fragua en pie", "Ayudar al pueblo"),
                secrets = emptyList(),
                knowledgeLimits = listOf("Asuntos de la nobleza lejana"),
                memoryEnabled = true,
                emotionEnabled = true,
                autonomyEnabled = true,
                initiativeLevel = 0.5,
                maxContextTokens = 2048
            )
        )

        val marcus = npcManager.createDefault("Marcus", "Guardia").copy(
            personality = com.nexusai.app.domain.models.Personality(
                name = "Marcus",
                id = "marcus",
                profession = "Guardia",
                description = "Guardia valiente, responsable y protector del pueblo.",
                biography = "Vela por la seguridad de los habitantes y conoce cada rincón del lugar.",
                personalHistory = "Se unió a la guardia joven para proteger a su familia y su hogar.",
                traits = listOf(
                    com.nexusai.app.domain.models.Trait("Valiente", 0.9),
                    com.nexusai.app.domain.models.Trait("Responsable", 0.8),
                    com.nexusai.app.domain.models.Trait("Protector", 0.7)
                ),
                temperament = "Calmado",
                speakingStyle = "Formal y respetuoso",
                sociability = 0.5,
                trustBase = 0.6,
                values = listOf("Justicia", "Orden", "Protección"),
                likes = listOf("La paz del pueblo", "La disciplina", "El respeto"),
                dislikes = listOf("El crimen", "El desorden"),
                fears = listOf("Que le ocurra algo al pueblo", "Fallar en su deber"),
                motivations = listOf("Mantener a salvo a los ciudadanos", "Ascender a capitán"),
                secrets = listOf("Sospecha de la guardia nocturna"),
                knowledgeLimits = listOf("Los planes secretos del capitán"),
                memoryEnabled = true,
                emotionEnabled = true,
                autonomyEnabled = true,
                initiativeLevel = 0.7,
                maxContextTokens = 2048
            )
        )

        // Relaciones entre personajes
        relationshipEngine.save("aldric", "elena", com.nexusai.app.domain.models.Relationship(
            targetId = "elena", trust = 0.2, friendship = 0.3, respect = 0.4, hostility = 0.1, familiarity = 0.5,
            notes = "Comerciante y herrera, se conocen del trato diario."
        ))
        relationshipEngine.save("elena", "aldric", com.nexusai.app.domain.models.Relationship(
            targetId = "aldric", trust = 0.3, friendship = 0.4, respect = 0.3, hostility = 0.0, familiarity = 0.5,
            notes = "Comerciante del pueblo."
        ))
        relationshipEngine.save("marcus", "elena", com.nexusai.app.domain.models.Relationship(
            targetId = "elena", trust = 0.7, friendship = 0.6, respect = 0.8, hostility = 0.0, familiarity = 0.7,
            notes = "Protege a Elena y su fragua."
        ))
        relationshipEngine.save("elena", "marcus", com.nexusai.app.domain.models.Relationship(
            targetId = "marcus", trust = 0.8, friendship = 0.7, respect = 0.9, hostility = 0.0, familiarity = 0.7,
            notes = "Confía en Marcus plenamente."
        ))
        relationshipEngine.save("marcus", "aldric", com.nexusai.app.domain.models.Relationship(
            targetId = "aldric", trust = 0.3, friendship = 0.2, respect = 0.3, hostility = 0.2, familiarity = 0.6,
            notes = "No termina de confiar en Aldric."
        ))

        // Guardar los tres NPCs
        repositories.saveNpc(aldric)
        repositories.saveNpc(elena)
        repositories.saveNpc(marcus)
    }
}
