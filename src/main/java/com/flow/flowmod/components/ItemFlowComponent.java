package com.flow.flowmod.components;

import com.flow.flowmod.FlowPlugin;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.flow.flowmod.transport.TravelingItem;
import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores items currently traveling through this pipe.
 * Each pipe can have multiple items moving through it.
 */
public class ItemFlowComponent implements Component<ChunkStore> {

    public static final BuilderCodec<ItemFlowComponent> CODEC;

    // List of items currently in this pipe
    private List<TravelingItem> items = new ArrayList<>();

    public ItemFlowComponent() {
    }

    public static ComponentType<ChunkStore, ItemFlowComponent> getComponentType() {
        return FlowPlugin.get().getItemFlowComponentType();
    }

    public List<TravelingItem> getItems() {
        return items;
    }

    public void addItem(TravelingItem item) {
        items.add(item);
    }

    public void removeItem(TravelingItem item) {
        items.remove(item);
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }

    @Override
    public @Nullable Component<ChunkStore> clone() {
        ItemFlowComponent clone = new ItemFlowComponent();
        // Items are transient - don't clone them
        return clone;
    }

    static {
        CODEC = BuilderCodec.builder(ItemFlowComponent.class, ItemFlowComponent::new).build();
        // Note: TravelingItems are not serialized - they're regenerated on server load
    }
}