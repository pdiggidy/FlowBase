package com.flow.flowmod.systems;

import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockComponentChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.chunk.section.ChunkSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.flow.flowmod.components.FlowPipeComponent;
import com.flow.flowmod.components.ItemFlowComponent;
import com.flow.flowmod.components.Direction;
import com.flow.flowmod.transport.TravelingItem;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;

/**
 * Moves items through pipes and handles routing at junctions.
 * This is the heart of the transport system.
 */
public class ItemMovementSystem extends EntityTickingSystem<ChunkStore> {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static final Query<ChunkStore> QUERY = Query.and(
            BlockSection.getComponentType(),
            ChunkSection.getComponentType()
    );

    private final Random random = new Random();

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

        // Process all blocks with items
        for (int y = 0; y < 32; y++) {
            for (int z = 0; z < 32; z++) {
                for (int x = 0; x < 32; x++) {
                    int blockIndex = ChunkUtil.indexBlockInColumn(x, y, z);
                    Ref<ChunkStore> blockRef = bcc.getEntityReference(blockIndex);

                    if (blockRef == null) continue;

                    ItemFlowComponent itemFlow = commandBuffer.getComponent(
                            blockRef, ItemFlowComponent.getComponentType());

                    if (itemFlow != null && itemFlow.hasItems()) {
                        processItemsInPipe(commandBuffer, blockRef, itemFlow, x, y, z, bcc);
                    }
                }
            }
        }
    }

    private void processItemsInPipe(CommandBuffer<ChunkStore> commandBuffer,
                                    Ref<ChunkStore> pipeRef,
                                    ItemFlowComponent itemFlow,
                                    int x, int y, int z,
                                    BlockComponentChunk bcc) {

        FlowPipeComponent pipe = commandBuffer.getComponent(pipeRef, FlowPipeComponent.getComponentType());
        if (pipe == null) return;

        List<TravelingItem> itemsToMove = new ArrayList<>();

        // Process each item
        for (TravelingItem item : itemFlow.getItems()) {
            boolean reachedEnd = item.tick();

            // If item passed center but hasn't chosen exit, route it
            if (item.hasPassedCenter() && item.getExitDirection() == null) {
                Direction exit = routeItem(pipe, item);
                item.setExitDirection(exit);
            }

            // If item reached end of pipe, move to next pipe
            if (reachedEnd) {
                itemsToMove.add(item);
            }
        }

        // Move items to next pipes
        for (TravelingItem item : itemsToMove) {
            itemFlow.removeItem(item);
            moveItemToNextPipe(commandBuffer, item, x, y, z, bcc);
        }
    }

    /**
     * Routes an item at a junction.
     * Phase 2: Random routing
     * Phase 4: Intelligent routing with pathfinding
     */
    private Direction routeItem(FlowPipeComponent pipe, TravelingItem item) {
        // Get all valid exit directions (excluding entry)
        List<Direction> validExits = new ArrayList<>();

        for (Direction dir : Direction.values()) {
            if (dir != item.getEntryDirection().getOpposite() && pipe.isConnected(dir)) {
                validExits.add(dir);
            }
        }

        if (validExits.isEmpty()) {
            // Dead end - bounce back
            return item.getEntryDirection().getOpposite();
        }

        // Phase 2: Random selection
        return validExits.get(random.nextInt(validExits.size()));

        // TODO Phase 4: Replace with intelligent routing:
        // return pathfinder.findBestRoute(pipe, item, validExits);
    }

    private void moveItemToNextPipe(CommandBuffer<ChunkStore> commandBuffer,
                                    TravelingItem item,
                                    int x, int y, int z,
                                    BlockComponentChunk bcc) {

        Direction exit = item.getExitDirection();
        if (exit == null) return;

        int nx = x + exit.dx;
        int ny = y + exit.dy;
        int nz = z + exit.dz;

        // Check bounds
        if (nx < 0 || nx >= 32 || ny < 0 || ny >= 32 || nz < 0 || nz >= 32) {
            // TODO Phase 3: Handle cross-chunk item movement
            LOGGER.at(Level.WARNING).log("Item reached chunk boundary - dropping");
            return;
        }

        int neighborIndex = ChunkUtil.indexBlockInColumn(nx, ny, nz);
        Ref<ChunkStore> neighborRef = bcc.getEntityReference(neighborIndex);

        if (neighborRef == null) {
            LOGGER.at(Level.WARNING).log("Item reached non-existent block - dropping");
            return;
        }

        // Check if neighbor is a pipe
        FlowPipeComponent neighborPipe = commandBuffer.getComponent(
                neighborRef, FlowPipeComponent.getComponentType());

        if (neighborPipe != null) {
            // Move item to next pipe
            ItemFlowComponent neighborFlow = commandBuffer.getComponent(
                    neighborRef, ItemFlowComponent.getComponentType());

            if (neighborFlow == null) {
                // Create ItemFlowComponent if it doesn't exist
                neighborFlow = new ItemFlowComponent();
                commandBuffer.addComponent(neighborRef, ItemFlowComponent.getComponentType(), neighborFlow);
            }

            item.setCurrentPipe(neighborRef, exit.getOpposite());
            neighborFlow.addItem(item);
        } else {
            // TODO Phase 3: Try to insert into inventory
            LOGGER.atInfo().log("Item reached destination - dropping (no inventory handling yet)");
        }
    }

    @Nullable
    @Override
    public Query<ChunkStore> getQuery() {
        return QUERY;
    }
}