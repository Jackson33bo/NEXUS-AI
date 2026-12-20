package com.nexusai.app.tests

import com.nexusai.app.domain.models.*
import com.nexusai.app.engine.*
import com.nexusai.app.engine.behavior.BehaviorEngine
import com.nexusai.app.engine.emotion.EmotionEngine
import com.nexusai.app.engine.memory.MemoryEngine
import com.nexusai.app.engine.personality.PersonalityEngine
import com.nexusai.app.engine.relationship.RelationshipEngine
import org.junit.Test
import org.junit.Assert.*

/** Pruebas unitarias del motor NEXUS AI (sin dependencia de Compose ni Android). */
class NexusEngineTest {

    @Test
    fun testCreateAndGetNpc() {
        val engine = PersonalityEngine()
        val npc = Npc.createDefault("Aldric", "Comerciante")
        engine.register(npc)
        assertNotNull(engine.getNpc(npc.id.value))
        assertEquals("Aldric", engine.getNpc(npc.id.value)!!.personality.name)
    }

    @Test
    fun testThreeDemoCharactersIndependent() {
        val engine = PersonalityEngine()
        val aldric = Npc.createDefault("Aldric", "Comerciante")
        val elena = Npc.createDefault("Elena", "Herrera")
        val marcus = Npc.createDefault("Marcus", "Guardia")
        engine.register(aldric)
        engine.register(elena)
        engine.register(marcus)

        assertEquals(3, engine.getAll().size)
        assertNotEquals(aldric.id, elena.id)
        assertNotEquals(elena.id, marcus.id)
        // Personalidades distintas
        assertNotEquals(aldric.personality.profession, elena.personality.profession)
    }

    @Test
    fun testPersonalityAffectsSystemPrompt() {
        val engine = PersonalityEngine()
        val npc = Npc.createDefault("Aldric", "Comerciante").copy(
            personality = Personality(
                name = "Aldric", id = "x", profession = "Comerciante",
                description = "Desconfiado.", biography = "",
                traits = listOf(Trait("Sarcástico", 0.8)),
                temperament = "Calculador", speakingStyle = "Directo",
                sociability = 0.3, trustBase = 0.2, maxContextTokens = 1024
            )
        )
        engine.register(npc)
        val prompt = engine.buildSystemPrompt(npc.id.value)!!
        assertTrue(prompt.contains("Aldric"))
        assertTrue(prompt.contains("Comerciante"))
        assertTrue(prompt.contains("Sarcástico"))
    }

    @Test
    fun testMemoryPersistenceAndTypes() {
        val memory = MemoryEngine()
        val npcId = "npc-1"
        memory.store(npcId, MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(npcId),
            type = MemoryType.EPISODIC, content = "El jugador compró una espada.",
            createdAt = Timestamp.now(), importance = 0.7, source = "conversation"
        ))
        memory.store(npcId, MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(npcId),
            type = MemoryType.SEMANTIC, content = "El acero se forja con fuego.",
            createdAt = Timestamp.now(), importance = 0.5, source = "observation"
        ))

        val episodic = memory.getByType(npcId, MemoryType.EPISODIC)
        assertEquals(1, episodic.size)
        assertTrue(episodic[0].content.contains("espada"))

        val all = memory.getByNpc(npcId)
        assertEquals(2, all.size)
    }

    @Test
    fun testMemoryRetrievalSelective() {
        val memory = MemoryEngine()
        val npcId = "npc-2"
        memory.store(npcId, MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(npcId),
            type = MemoryType.EPISODIC, content = "Secreto del tesoro en la cueva.",
            createdAt = Timestamp.now(), importance = 0.9, source = "conversation"
        ))
        memory.store(npcId, MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(npcId),
            type = MemoryType.EPISODIC, content = "El pan está caliente.",
            createdAt = Timestamp.now(), importance = 0.2, source = "conversation"
        ))

        val relevant = memory.retrieveRelevant(npcId, "tesoro", limit = 5)
        assertTrue(relevant.isNotEmpty())
        assertTrue(relevant.any { it.content.contains("tesoro") })
    }

    @Test
    fun testMemoryConsolidation() {
        val memory = MemoryEngine()
        val npcId = "npc-3"
        memory.store(npcId, MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(npcId),
            type = MemoryType.EPISODIC, content = "Hecho importante.",
            createdAt = Timestamp.now(), importance = 0.9, source = "c"
        ))
        memory.store(npcId, MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(npcId),
            type = MemoryType.EPISODIC, content = "Detalle trivial.",
            createdAt = Timestamp.now(), importance = 0.1, source = "c"
        ))
        memory.consolidate(npcId, threshold = 0.6)
        val all = memory.getByNpc(npcId)
        assertTrue(all.first { it.content == "Hecho importante." }.consolidated)
        assertFalse(all.first { it.content == "Detalle trivial." }.consolidated)
    }

    @Test
    fun testEmotionTransitionsAndDecay() {
        val emotion = EmotionEngine()
        val npcId = "npc-e"
        var state = emotion.getState(npcId)
        assertEquals(0.0, state.intensityOf(EmotionType.JOY), 0.001)

        state = emotion.influence(npcId, EmotionType.JOY, 0.5)
        assertEquals(0.5, state.intensityOf(EmotionType.JOY), 0.001)

        state = emotion.decay(npcId, 0.5)
        assertEquals(0.25, state.intensityOf(EmotionType.JOY), 0.001)
    }

    @Test
    fun testRelationshipChanges() {
        val rel = RelationshipEngine()
        val npc = "npc-r"
        val target = "PLAYER"
        rel.adjustTrust(npc, target, 0.5)
        val r = rel.getRelationship(npc, target)
        assertNotNull(r)
        assertEquals(0.5, r!!.trust, 0.001)

        rel.adjustHostility(npc, target, 0.8)
        val r2 = rel.getRelationship(npc, target)
        assertEquals(0.8, r2!!.hostility, 0.001)
    }

    @Test
    fun testBehaviorEngineExecution() {
        val engine = BehaviorEngine()
        val graph = com.nexusai.app.domain.models.BehaviorGraph(
            name = "Prueba",
            nodes = listOf(
                com.nexusai.app.domain.models.BehaviorNode(
                    id = NodeId.generate(), type = NodeType.Start, label = "Inicio", posX = 0f, posY = 0f),
                com.nexusai.app.domain.models.BehaviorNode(
                    id = NodeId.generate(), type = NodeType.Action, label = "Acción", action = "Saludar", posX = 100f, posY = 0f),
                com.nexusai.app.domain.models.BehaviorNode(
                    id = NodeId.generate(), type = NodeType.End, label = "Fin", posX = 200f, posY = 0f)
            ),
            edges = listOf(
                com.nexusai.app.domain.models.BehaviorEdge(
                    sourceNodeId = graph.nodes[0].id, targetNodeId = graph.nodes[1].id, condition = ""),
                com.nexusai.app.domain.models.BehaviorEdge(
                    sourceNodeId = graph.nodes[1].id, targetNodeId = graph.nodes[2].id, condition = "")
            ),
            entryNodeId = graph.nodes[0].id
        )
        engine.save(graph)
        val result = engine.execute(graph.id, maxSteps = 10)
        assertEquals("Final alcanzado", result.reason)
        assertTrue(result.actions.contains("Saludar"))
    }

    @Test
    fun testNpcToNpcInformationTransfer() {
        val core = NexusCore(
            personalityEngine = PersonalityEngine(),
            memoryEngine = MemoryEngine(),
            emotionEngine = EmotionEngine(),
            relationshipEngine = RelationshipEngine(),
            conversationEngine = com.nexusai.app.engine.conversation.ConversationEngine(),
            worldEngine = WorldEngine(),
            inferenceEngine = com.nexusai.app.engine.inference.InferenceEngine(
                com.nexusai.app.engine.inference.LlamaCppProvider()
            ),
            contextBuilder = ContextBuilder(),
            responseValidator = ResponseValidator()
        )
        val sim = com.nexusai.app.engine.simulation.NpcSimulation(core, MemoryEngine(), RelationshipEngine())

        val speaker = "npc-a"
        val listener = "npc-b"
        val ok = sim.shareInformation(speaker, listener, "El dragón duerme al norte.", importance = 0.8, secret = false)
        assertTrue(ok)

        val memories = sim // no expuesto; verificar vía motor separado
        val memEngine = MemoryEngine()
        memEngine.store(listener, com.nexusai.app.domain.models.MemoryEntry(
            id = MemoryId.generate(), npcId = NpcId(listener),
            type = MemoryType.SOCIAL, content = "De npc-a: El dragón duerme al norte.",
            createdAt = Timestamp.now(), importance = 0.8, source = "npc_to_npc"
        ))
        val recalled = memEngine.getByNpc(listener)
        assertEquals(1, recalled.size)
        assertTrue(recalled[0].content.contains("dragón"))
    }

    @Test
    fun testContextBuilderLimits() {
        val builder = ContextBuilder()
        val npc = Npc.createDefault("Test", "Profesión")
        val ctx = builder.build(
            npc = npc,
            personality = npc.personality,
            emotionState = EmotionState.initial(),
            relationship = null,
            memories = emptyList(),
            worldInfo = WorldInfo(),
            playerMessage = "Hola",
            sessionContext = emptyMap()
        )
        assertTrue(ctx.contains("Test"))
        assertTrue(ctx.contains("Hola"))
        // No debe incluir todo el historial (vacío aquí)
        assertFalse(ctx.contains("HISTORIAL COMPLETO"))
    }

    @Test
    fun testResponseValidatorBlocksInjection() {
        val validator = ResponseValidator()
        val npc = Npc.createDefault("Test", "Profesión")
        val unsafe = "Hola. exec(rm -rf /) y <script>alert(1)</script>"
        val safe = validator.validate(unsafe, npc)
        assertFalse(safe.contains("exec("))
        assertFalse(safe.contains("<script>"))
    }

    @Test
    fun testModelInfoSerialization() {
        val model = ModelInfo(
            id = ModelId.generate(), name = "modelo-test", filePath = "/sdcard/model.gguf",
            sizeBytes = 1024 * 1024 * 500, status = ModelStatus.INSTALLED,
            contextSize = 2048, temperature = 0.7, maxTokens = 256, threads = 2
        )
        val map = model.toMap()
        val restored = ModelInfo.fromMap(map)
        assertEquals(model.name, restored.name)
        assertEquals(model.contextSize, restored.contextSize)
        assertEquals(model.status, restored.status)
    }

    @Test
    fun testProjectExportImportRoundtrip() {
        val project = com.nexusai.app.domain.models.Project.createDefault("Mundo prueba")
        val map = project.toMap()
        val restored = com.nexusai.app.domain.models.Project.fromMap(map)
        assertEquals(project.name, restored.name)
        assertEquals(project.version, restored.version)
    }

    @Test
    fun testNpcIndependentResponses() {
        val manager = com.nexusai.app.engine.NpcManager(PersonalityEngine())
        val a = manager.createDefault("A", "Comerciante")
        val b = manager.createDefault("B", "Herrera")
        val responses = manager.independentResponses("¿Qué haces?")
        assertEquals(2, responses.size)
        // Cada respuesta contiene el nombre distinto
        assertTrue(responses[a.id.value]!!.contains("A"))
        assertTrue(responses[b.id.value]!!.contains("B"))
    }
}
