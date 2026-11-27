package dev.donut.client.module;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashSet;
import java.util.Set;

public final class BlockFinder extends VisualModule {
    private final Set<Block> targets = new LinkedHashSet<>();
    private String blockIds = "minecraft:diamond_ore,minecraft:emerald_ore";

    public BlockFinder() { super("BlockFinder"); color(0xFF55D6A7); }
    public Set<Block> targets() { return Set.copyOf(targets); }
    public String blockIds() { return blockIds; }

    public void blockIds(String ids) {
        blockIds = ids == null ? "" : ids;
        targets.clear();
        for (String token : blockIds.split(",")) {
            Identifier id = Identifier.tryParse(token.trim());
            if (id != null) BuiltInRegistries.BLOCK.getOptional(id).ifPresent(targets::add);
        }
    }
}
