package com.flow.flowmod.components;

import com.flow.flowmod.FlowPlugin;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import org.jspecify.annotations.Nullable;

/**
 * Base component for all pipe types in the Flow system.
 * Stores connection state, pipe type, and basic configuration.
 */
public class FlowPipeComponent implements Component<ChunkStore> {

    public static final BuilderCodec<FlowPipeComponent> CODEC;

    // Connection bitmask: 6 bits for 6 directions (DOWN, UP, NORTH, SOUTH, WEST, EAST)
    // bit 0 = DOWN, bit 1 = UP, bit 2 = NORTH, bit 3 = SOUTH, bit 4 = WEST, bit 5 = EAST
    private byte connections = 0;

    // Pipe type identifier (e.g., "stone", "copper", "arcane")
    private String pipeType = "stone";

    // Transfer rate in items/ticks or units/tick (configurable per type)
    private float transferRate = 1.0f;

    // Whether this pipe needs connection recalculation
    private boolean connectionsDirty = true;

    public FlowPipeComponent() {
    }

    public FlowPipeComponent(String pipeType, float transferRate) {
        this.pipeType = pipeType;
        this.transferRate = transferRate;
    }

    public static ComponentType<ChunkStore, FlowPipeComponent> getComponentType() {
        return FlowPlugin.get().getFlowPipeComponentType();
    }

    // Connection mask methods

    /**
     * Checks if this pipe is connected in the given direction.
     * @param direction The direction to check
     * @return true if connected in that direction
     */
    public boolean isConnected(Direction direction) {
        return (connections & direction.getBitMask()) != 0;
    }

    /**
     * Sets or clears the connection in a given direction.
     * @param direction The direction to modify
     * @param connected Whether to connect or disconnect
     */
    public void setConnection(Direction direction, boolean connected) {
        if (connected) {
            connections |= (byte) direction.getBitMask();
        } else {
            connections &= (byte) ~direction.getBitMask();
        }
    }

    /**
     * Gets the raw connection bitmask.
     * @return The connection bitmask
     */
    public byte getConnectionMask() {
        return connections;
    }

    /**
     * Sets the raw connection bitmask.
     * @param mask The new connection bitmask
     */
    public void setConnectionMask(byte mask) {
        this.connections = mask;
    }

    /**
     * Gets the number of active connections.
     * @return Count of connected directions (0-6)
     */
    public int getConnectionCount() {
        return Integer.bitCount(connections & 0x3F); // Count set bits in lower 6 bits
    }

    // Type & Configuration

    /**
     * Gets the pipe type identifier.
     * @return The pipe type (e.g., "stone", "copper")
     */
    public String getPipeType() {
        return pipeType;
    }

    /**
     * Sets the pipe type identifier.
     * @param pipeType The new pipe type
     */
    public void setPipeType(String pipeType) {
        this.pipeType = pipeType;
    }

    /**
     * Gets the transfer rate.
     * @return Transfer rate in items per tick
     */
    public float getTransferRate() {
        return transferRate;
    }

    /**
     * Sets the transfer rate.
     * @param transferRate The new transfer rate
     */
    public void setTransferRate(float transferRate) {
        this.transferRate = transferRate;
    }

    // Dirty flag for optimization

    /**
     * Checks if connections need recalculation.
     * @return true if connections are dirty
     */
    public boolean isConnectionsDirty() {
        return connectionsDirty;
    }

    /**
     * Marks connections as needing recalculation.
     */
    public void markConnectionsDirty() {
        this.connectionsDirty = true;
    }

    /**
     * Clears the dirty flag after connections are recalculated.
     */
    public void clearConnectionsDirty() {
        this.connectionsDirty = false;
    }

    @Override
    public @Nullable Component<ChunkStore> clone() {
        FlowPipeComponent clone = new FlowPipeComponent(pipeType, transferRate);
        clone.connections = this.connections;
        clone.connectionsDirty = this.connectionsDirty;
        return clone;
    }

    static {
        CODEC = BuilderCodec.builder(FlowPipeComponent.class, FlowPipeComponent::new)
            .append(
                new KeyedCodec<>("PipeType", Codec.STRING),
                (pipe, type) -> pipe.pipeType = type,
                pipe -> pipe.pipeType
            )
            .add()
            .append(
                new KeyedCodec<>("Connections", Codec.BYTE),
                (pipe, conn) -> pipe.connections = conn,
                pipe -> pipe.connections
            )
            .add()
            .append(
                new KeyedCodec<>("TransferRate", Codec.FLOAT),
                (pipe, rate) -> pipe.transferRate = rate,
                pipe -> pipe.transferRate == 1.0f ? null : pipe.transferRate
            )
            .add()
            .build();
    }
}
