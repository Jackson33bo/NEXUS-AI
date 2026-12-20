package com.nexusai.app.engine.world

import com.nexusai.app.domain.models.WorldInfo

/** Motor del mundo: información compartida, hechos, facciones, tiempo. */
class WorldEngine {

    private var world: WorldInfo = WorldInfo()

    fun getWorldInfo(): WorldInfo = world

    fun setWorld(world: WorldInfo) { this.world = world }

    fun addFact(fact: String) {
        if (!world.facts.contains(fact)) {
            world = world.copy(facts = world.facts + fact)
        }
    }

    fun advanceTime() {
        world = world.copy(currentTime = com.nexusai.app.domain.models.Timestamp.now())
    }
}
