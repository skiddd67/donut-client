package dev.donut.client.module;

import java.util.List;

public final class ModuleManager {
    public static final StorageFinder STORAGE = new StorageFinder();
    public static final SpawnerFinder SPAWNER = new SpawnerFinder();
    public static final BlockFinder BLOCK = new BlockFinder();
    private static final List<VisualModule> MODULES = List.of(STORAGE, SPAWNER, BLOCK);

    private ModuleManager() {}
    public static List<VisualModule> all() { return MODULES; }
    public static void load() { DonutConfig.load(); }
    public static void save() { DonutConfig.save(); }
}
