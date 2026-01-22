package com.flow.flowmod.transport;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.flow.flowmod.components.Direction;

/**
 * Represents an item moving through a pipe.
 * Inspired by BuildCraft's TravelingItem system.
 */
public class TravelingItem {

    // The item stack being transported
    private ItemStack stack;

    // Current pipe this item is in
    private Ref<ChunkStore> currentPipe;

    // Direction item entered from
    private Direction entryDirection;

    // Direction item will exit to
    private Direction exitDirection;

    // Progress through current pipe (0.0 = entered, 1.0 = exiting)
    private float progress;

    // Movement speed (units per tick)
    private float speed;

    // Has the item reached the center junction?
    private boolean passedCenter;

    public TravelingItem(ItemStack stack, Ref<ChunkStore> currentPipe,
                         Direction entryDirection, float speed) {
        this.stack = stack;
        this.currentPipe = currentPipe;
        this.entryDirection = entryDirection;
        this.exitDirection = null; // Determined at center
        this.progress = 0.0f;
        this.speed = speed;
        this.passedCenter = false;
    }

    /**
     * Advances the item by one tick.
     * Returns true if item has reached the end of the pipe.
     */
    public boolean tick() {
        progress += speed;

        // Check if we've passed the center (0.5)
        if (!passedCenter && progress >= 0.5f) {
            passedCenter = true;
            // This is where routing logic determines exitDirection
        }

        return progress >= 1.0f;
    }

    // Getters and setters
    public ItemStack getStack() { return stack; }
    public Ref<ChunkStore> getCurrentPipe() { return currentPipe; }
    public Direction getEntryDirection() { return entryDirection; }
    public Direction getExitDirection() { return exitDirection; }
    public float getProgress() { return progress; }
    public float getSpeed() { return speed; }
    public boolean hasPassedCenter() { return passedCenter; }

    public void setExitDirection(Direction exitDirection) {
        this.exitDirection = exitDirection;
    }

    public void setCurrentPipe(Ref<ChunkStore> newPipe, Direction newEntry) {
        this.currentPipe = newPipe;
        this.entryDirection = newEntry;
        this.progress = 0.0f;
        this.passedCenter = false;
    }
}

/**
 * Placeholder ItemStack class - replace with actual Hytale ItemStack
 */
class ItemStack {
    // TODO: Replace with actual Hytale item system
    private String itemId;
    private int count;

    public ItemStack(String itemId, int count) {
        this.itemId = itemId;
        this.count = count;
    }

    public String getItemId() { return itemId; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
}