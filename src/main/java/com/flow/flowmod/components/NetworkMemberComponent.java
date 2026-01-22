package com.flow.flowmod.components;

import com.flow.flowmod.FlowPlugin;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import org.jspecify.annotations.Nullable;

/**
 * Links a pipe to its network entity.
 * When pipes merge, this component is updated to point to the new network.
 * Network IDs are transient - networks are rebuilt on server restart.
 */
public class NetworkMemberComponent implements Component<ChunkStore> {

    public static final BuilderCodec<NetworkMemberComponent> CODEC;

    // Network ID (-1 means not assigned to any network)
    private long networkId = -1;

    public NetworkMemberComponent() {
    }

    public NetworkMemberComponent(long networkId) {
        this.networkId = networkId;
    }

    public static ComponentType<ChunkStore, NetworkMemberComponent> getComponentType() {
        return FlowPlugin.get().getNetworkMemberComponentType();
    }

    /**
     * Gets the network ID this pipe belongs to.
     * @return The network ID, or -1 if not assigned
     */
    public long getNetworkId() {
        return networkId;
    }

    /**
     * Sets the network ID.
     * @param networkId The new network ID
     */
    public void setNetworkId(long networkId) {
        this.networkId = networkId;
    }

    /**
     * Checks if this pipe is assigned to a network.
     * @return true if assigned to a network
     */
    public boolean hasNetwork() {
        return networkId >= 0;
    }

    /**
     * Clears the network assignment.
     */
    public void clearNetwork() {
        this.networkId = -1;
    }

    @Override
    public @Nullable Component<ChunkStore> clone() {
        return new NetworkMemberComponent(networkId);
    }

    static {
        // Note: We don't serialize networkId - networks are rebuilt on server restart
        CODEC = BuilderCodec.builder(NetworkMemberComponent.class, NetworkMemberComponent::new).build();
    }
}
