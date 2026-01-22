package com.flow.flowmod.systems;

import com.flow.flowmod.components.FlowPipeComponent;
import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;

import javax.annotation.Nonnull;

/**
 * Handles pipe lifecycle events: placement and removal.
 * This is where we initialize pipes and clean up when they're destroyed.
 */
public class PipeLifecycleSystem extends RefSystem<ChunkStore> {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static final Query<ChunkStore> QUERY = Query.and(FlowPipeComponent.getComponentType());

    @Override
    public void onEntityAdded(@Nonnull Ref<ChunkStore> ref,
                              @Nonnull AddReason reason,
                              @Nonnull Store<ChunkStore> store,
                              @Nonnull CommandBuffer<ChunkStore> commandBuffer) {

        FlowPipeComponent pipe = commandBuffer.getComponent(ref, FlowPipeComponent.getComponentType());
        if (pipe == null) return;

        // Mark connections as dirty so ConnectionUpdateSystem recalculates them
        pipe.markConnectionsDirty();

        LOGGER.atInfo().log("Pipe placed (type: %s, transferRate: %.1f)",
            pipe.getPipeType(), pipe.getTransferRate());

        // Network assignment will happen in NetworkFormationSystem (Phase 3)
    }

    @Override
    public void onEntityRemove(@Nonnull Ref<ChunkStore> ref,
                               @Nonnull RemoveReason reason,
                               @Nonnull Store<ChunkStore> store,
                               @Nonnull CommandBuffer<ChunkStore> commandBuffer) {

        // Don't clean up on chunk unload - the pipe still exists
        if (reason == RemoveReason.UNLOAD) return;

        FlowPipeComponent pipe = commandBuffer.getComponent(ref, FlowPipeComponent.getComponentType());
        if (pipe == null) return;

        LOGGER.atInfo().log("Pipe removed (type: %s, connections: %d)",
            pipe.getPipeType(), pipe.getConnectionCount());

        // Network splitting will happen in NetworkFormationSystem (Phase 3)
        // That system will detect this pipe is gone and split the network if needed
    }

    @Override
    public Query<ChunkStore> getQuery() {
        return QUERY;
    }
}
