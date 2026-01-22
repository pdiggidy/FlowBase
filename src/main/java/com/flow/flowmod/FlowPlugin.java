package com.flow.flowmod;

// import com.flow.flowmod.commands.FlowDebugCommand;
import com.flow.flowmod.components.FlowPipeComponent;
import com.flow.flowmod.components.ItemFlowComponent;
import com.flow.flowmod.components.NetworkMemberComponent;
import com.flow.flowmod.systems.ConnectionUpdateSystem;
import com.flow.flowmod.systems.ItemMovementSystem;
import com.flow.flowmod.systems.PipeLifecycleSystem;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;

/**
 * Flow - Modular transport and power foundation for Hytale.
 *
 * This plugin provides the technical infrastructure for pipe-based transport systems,
 * including networking, pathfinding, and routing. It is designed to be extended by
 * addon mods that can define their own pipe types and themes.
 */
public class FlowPlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private static FlowPlugin instance;

    // Component Types
    private ComponentType<ChunkStore, FlowPipeComponent> flowPipeComponentType;
    private ComponentType<ChunkStore, NetworkMemberComponent> networkMemberComponentType;
    private ComponentType<ChunkStore, ItemFlowComponent> itemFlowComponentType;



    public FlowPlugin(JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Flow v%s initializing...",
            this.getManifest().getVersion().toString());
    }

    @Override
    protected void setup() {
        instance = this;

        // Register components in setup()
        this.flowPipeComponentType = this.getChunkStoreRegistry().registerComponent(
            FlowPipeComponent.class, "FlowPipe", FlowPipeComponent.CODEC
        );

        this.networkMemberComponentType = this.getChunkStoreRegistry().registerComponent(
            NetworkMemberComponent.class, "NetworkMember", NetworkMemberComponent.CODEC
        );

        this.itemFlowComponentType = this.getChunkStoreRegistry().registerComponent(
                ItemFlowComponent.class, "ItemFlow", ItemFlowComponent.CODEC
        );

        LOGGER.atInfo().log("Components registered: FlowPipe, NetworkMember");
    }

    @Override
    protected void start() {
        // CRITICAL: Register systems in start(), not setup()!
        this.getChunkStoreRegistry().registerSystem(new PipeLifecycleSystem());

        // TODO: Register commands when command API is properly understood
        // this.getCommandManager().registerCommand(new FlowDebugCommand());

        this.getChunkStoreRegistry().registerSystem(new ConnectionUpdateSystem());
        this.getChunkStoreRegistry().registerSystem(new ItemMovementSystem());

        LOGGER.atInfo().log("Systems registered - Flow mod ready!");
    }

    // Getters for component types

    /**
     * Gets the FlowPipeComponent type.
     * @return The component type
     */
    public ComponentType<ChunkStore, FlowPipeComponent> getFlowPipeComponentType() {
        return flowPipeComponentType;
    }

    /**
     * Gets the NetworkMemberComponent type.
     * @return The component type
     */
    public ComponentType<ChunkStore, NetworkMemberComponent> getNetworkMemberComponentType() {
        return networkMemberComponentType;
    }
    
    public ComponentType<ChunkStore, ItemFlowComponent> getItemFlowComponentType() {
        return itemFlowComponentType;
    }


    /**
     * Gets the singleton instance of the Flow plugin.
     * @return The plugin instance
     */
    public static FlowPlugin get() {
        return instance;
    }
}