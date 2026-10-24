package ru.loper.sunlootmanager.api.manager;

import java.io.File;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import ru.loper.sunlootmanager.api.modules.Loot;

public class LootManager {

    private static final String YAML_EXTENSION = ".yml";
    private static final String LOOTS_DIRECTORY = "loots";

    private final Map<String, Loot> loots;
    private final Plugin plugin;

    public LootManager(final Plugin plugin) {
        this.plugin = plugin;
        this.loots = new ConcurrentHashMap<>();

        reload();
    }

    public void reload() {
        loots.clear();
        final File lootsFolder = getLootsFolder();

        if (!lootsFolder.exists() && !lootsFolder.mkdirs()) {
            plugin.getLogger().severe("Failed to create loots directory!");
            return;
        }

        final File[] files = lootsFolder.listFiles();
        if (files == null) {
            plugin.getLogger().severe("Failed to read loots directory!");
            return;
        }

        Arrays.stream(files)
                .filter(file -> file.getName().endsWith(YAML_EXTENSION))
                .forEach(file -> {
                    final String name = file.getName().replace(YAML_EXTENSION, "");
                    loots.put(name.toLowerCase(Locale.ROOT), new Loot(name));
                });
    }

    public CompletableFuture<Void> reloadAsync() {
        return CompletableFuture.runAsync(this::reload);
    }

    public boolean importLoot(final String name) {
        final String normalizedName = normalizeLootName(name);
        if (normalizedName == null) {
            return false;
        }

        final File lootsFolder = getLootsFolder();
        final File lootFile = new File(lootsFolder, normalizedName + YAML_EXTENSION);
        if (!lootFile.isFile() || !lootFile.getAbsoluteFile().getParentFile().equals(lootsFolder.getAbsoluteFile())) {
            return false;
        }

        final Loot loot = new Loot(normalizedName);
        loots.put(loot.getName(), loot);
        return true;
    }

    public List<String> getStoredLootNames() {
        final File[] files = getLootsFolder().listFiles((directory, fileName) -> fileName.endsWith(YAML_EXTENSION));
        if (files == null) {
            return Collections.emptyList();
        }

        return Arrays.stream(files)
                .map(File::getName)
                .map(fileName -> fileName.substring(0, fileName.length() - YAML_EXTENSION.length()))
                .sorted()
                .toList();
    }

    private String normalizeLootName(final String name) {
        if (name == null || name.isBlank()) {
            return null;
        }

        String normalizedName = name.trim();
        if (normalizedName.toLowerCase(Locale.ROOT).endsWith(YAML_EXTENSION)) {
            normalizedName = normalizedName.substring(0, normalizedName.length() - YAML_EXTENSION.length());
        }

        if (normalizedName.isBlank() || !new File(normalizedName).getName().equals(normalizedName)) {
            return null;
        }

        return normalizedName.toLowerCase(Locale.ROOT);
    }

    private File getLootsFolder() {
        return new File(plugin.getDataFolder(), LOOTS_DIRECTORY);
    }

    public void addLoot(final Loot loot) {
        loots.put(loot.getName(), loot);
    }

    public boolean createLoot(final String name) {
        final String lowerCaseName = name.toLowerCase(Locale.ROOT);
        if (loots.containsKey(lowerCaseName)) {
            return false;
        }

        final Loot loot = new Loot(name);
        loots.put(lowerCaseName, loot);
        return true;
    }

    public boolean deleteLoot(final String name) {
        final Loot removed = loots.remove(name.toLowerCase(Locale.ROOT));
        if (removed == null) {
            return false;
        }

        final File file = new File(getLootsFolder(), name + YAML_EXTENSION);
        return file.delete();
    }

    public Optional<Loot> getLoot(final String name) {
        return Optional.ofNullable(loots.get(name.toLowerCase(Locale.ROOT)));
    }

    public Set<String> getLootNames() {
        return Collections.unmodifiableSet(loots.keySet());
    }

    public void saveAll() {
        loots.values().forEach(Loot::save);
    }

    public CompletableFuture<Void> saveAllAsync() {
        return CompletableFuture.runAsync(this::saveAll);
    }

    public Collection<Loot> getAllLoots() {
        return loots.values();
    }

    public List<ItemStack> generateLoot(final String lootName, final int amount) {
        return getLoot(lootName)
                .map(loot -> loot.generateLoot(amount))
                .orElse(Collections.emptyList());
    }

    public ItemStack generateLoot(final String lootName) {
        final List<ItemStack> items = generateLoot(lootName, 1);
        if (items.isEmpty()) {
            return null;
        }

        return items.getFirst();
    }
}
