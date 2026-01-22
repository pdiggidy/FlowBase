package com.flow.flowmod.systems;

import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockComponentChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.flow.flowmod.components.FlowPipeComponent;
import com.flow.flowmod.components.Direction;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Updates pipe connections based on neighboring blocks.
 * Only runs when pipes are marked as "connectionsDirty" for performance.
 */
public class ConnectionUpdateSystem extends EntityTickingSystem<ChunkStore> {

    private static final Query<ChunkStore> QUERY = Query.and(
            BlockSection.getComponentType(),
            ChunkSection.getComponentType()
    );

    @Override
    public void tick(float dt, int index,
                     @Nonnull ArchetypeChunk<ChunkStore> archetypeChunk,
                     @Nonnull Store<ChunkStore> store,
                     @Nonnull CommandBuffer<ChunkStore> commandBuffer) {

        BlockSection blocks = archetypeChunk.getComponent(index, BlockSection.getComponentType());
        if (blocks == null) return;

        ChunkSection section = archetypeChunk.getComponent(index, ChunkSection.getComponentType());
        if (section == null) return;

        BlockComponentChunk bcc = commandBuffer.getComponent(
                section.getChunkColumnReference(), BlockComponentChunk.getComponentType());
        if (bcc == null) return;

        // Iterate through blocks in this section
        for (int y = 0; y < 32; y++) {
            for (int z = 0; z < 32; z++) {
                for (int x = 0; x < 32; x++) {
                    int blockIndex = ChunkUtil.indexBlockInColumn(x, y, z);
                    Ref<ChunkStore> blockRef = bcc.getEntityReference(blockIndex);

                    if (blockRef == null) continue;

                    FlowPipeComponent pipe = commandBuffer.getComponent(
                            blockRef, FlowPipeComponent.getComponentType());

                    if (pipe != null && pipe.isConnectionsDirty()) {
                        updateConnections(commandBuffer, blockRef, pipe, x, y, z, bcc, section);
                    }
                }
            }
        }
    }

    private void updateConnections(CommandBuffer<ChunkStore> commandBuffer,
                                   Ref<ChunkStore> pipeRef,
                                   FlowPipeComponent pipe,
                                   int x, int y, int z,
                                   BlockComponentChunk bcc,
                                   ChunkSection section) {

        // Reset all connections
        pipe.setConnectionMask((byte) 0);

        // Check each of the 6 directions
        for (Direction dir : Direction.values()) {
            int nx = x + dir.dx;
            int ny = y + dir.dy;
            int nz = z + dir.dz;

            // Check bounds (0-31 for chunk coordinates)
            if (nx < 0 || nx >= 32 || ny < 0 || ny >= 32 || nz < 0 || nz >= 32) {
                // TODO: Handle cross-chunk connections in Phase 3
                continue;
            }

            int neighborIndex = ChunkUtil.indexBlockInColumn(nx, ny, nz);
            Ref<ChunkStore> neighborRef = bcc.getEntityReference(neighborIndex);

            if (neighborRef != null) {
                // Check if neighbor is also a pipe
                FlowPipeComponent neighborPipe = commandBuffer.getComponent(
                        neighborRef, FlowPipeComponent.getComponentType());

                if (neighborPipe != null && canConnect(pipe, neighborPipe)) {
                    pipe.setConnection(dir, true);

                    // Mark neighbor as dirty if it doesn't have the reverse connection
                    // This ensures bidirectional awareness when pipes are placed
                    if (!neighborPipe.isConnected(dir.getOpposite())) {
                        neighborPipe.markConnectionsDirty();
                    }
                }

                // TODO Phase 3: Check for inventories/machines (IItemHandler capability equivalent)
            }
        }

        pipe.clearConnectionsDirty();
    }

    /**
     * Determines if two pipes can connect.
     * Override this to add pipe type compatibility rules.
     */
    private boolean canConnect(FlowPipeComponent pipe1, FlowPipeComponent pipe2) {
        // For now, all pipes connect to all pipes
        // In future: check pipe type compatibility
        return true;
    }

    @Nullable
    @Override
    public Query<ChunkStore> getQuery() {
        return QUERY;
    }
}