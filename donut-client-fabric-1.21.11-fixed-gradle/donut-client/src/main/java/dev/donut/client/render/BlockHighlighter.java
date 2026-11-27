
package dev.donut.client.render;

import dev.donut.client.module.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public final class BlockHighlighter {

    private BlockHighlighter() {}

    private static final int SCAN_INTERVAL = 20;
    private static final int MAX_SCAN_RANGE = 32;

    private static int ticksSinceScan = 0;
    private static int lastRange = -1;

    private static List<Target> cachedTargets = new ArrayList<>();

    private record Target(BlockPos pos, VisualModule module) {}

    public static void collect(Minecraft mc) {

        if (mc.level == null || mc.player == null) {
            cachedTargets.clear();
            ticksSinceScan = 0;
            lastRange = -1;
            return;
        }

        int maxRange = ModuleManager.all().stream()
                .filter(VisualModule::enabled)
                .mapToInt(VisualModule::range)
                .max()
                .orElse(0);

        if (maxRange <= 0) {
            cachedTargets.clear();
            lastRange = -1;
            ticksSinceScan = 0;
            return;
        }

        maxRange = Math.min(maxRange, MAX_SCAN_RANGE);

        ticksSinceScan++;

        if (ticksSinceScan >= SCAN_INTERVAL || maxRange != lastRange) {
            scan(mc, maxRange);
            ticksSinceScan = 0;
            lastRange = maxRange;
        }

        try (var ignored = mc.collectPerTickGizmos()) {

            for (Target target : cachedTargets) {

                VisualModule module = target.module();

                if (!module.enabled()) continue;

                int rgb = module.color() & 0x00FFFFFF;
                int alpha = Math.round(module.opacity() * 255f);

                int stroke = (alpha << 24) | rgb;

                int fill = (
                        Math.round(module.opacity() * 0.20f * 255f) << 24
                ) | rgb;

                var style = switch (module.mode()) {
                    case OUTLINE ->
                            net.minecraft.gizmos.GizmoStyle.stroke(
                                    stroke, module.lineWidth());

                    case FILLED ->
                            net.minecraft.gizmos.GizmoStyle.fill(fill);

                    case BOTH ->
                            net.minecraft.gizmos.GizmoStyle.strokeAndFill(
                                    stroke, module.lineWidth(), fill);
                };

                net.minecraft.gizmos.Gizmos.cuboid(
                        new AABB(target.pos()).inflate(0.002),
                        style
                );
            }
        }
    }

    private static void scan(Minecraft mc, int maxRange) {

        List<Target> found = new ArrayList<>();

        BlockPos origin = mc.player.blockPosition();
        int rangeSquared = maxRange * maxRange;

        BlockPos.betweenClosedStream(
                origin.offset(-maxRange, -maxRange, -maxRange),
                origin.offset(maxRange, maxRange, maxRange)
        ).forEach(pos -> {

            if (origin.distSqr(pos) > rangeSquared) return;

            Block block = mc.level.getBlockState(pos).getBlock();

            VisualModule module = findModule(block);

            if (module == null || !module.enabled()) return;

            if (origin.distSqr(pos) >
                    (double) module.range() * module.range()) return;

            found.add(new Target(pos.immutable(), module));
        });

        cachedTargets = found;
    }

    private static VisualModule findModule(Block block) {

        if (StorageFinder.TARGETS.contains(block)) {
            return ModuleManager.STORAGE;
        }

        if (block == Blocks.SPAWNER) {
            return ModuleManager.SPAWNER;
        }

        if (ModuleManager.BLOCK.targets().contains(block)) {
            return ModuleManager.BLOCK;
        }

        return null;
    }
}
