package ru.loper.sunlootmanager.api.modules;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import ru.loper.suncore.api.config.CustomConfig;
import ru.loper.sunlootmanager.SunLootManager;

public class Loot {

    private static final String ITEMS_SECTION = "items";
    private static final String LOOTS_PATH = "loots/";

    private final Map<String, LootItem> lootItems;
    private final CustomConfig config;

    @Getter
    private final String name;

    public Loot(final String name) {
        this.name = name.toLowerCase(Locale.ROOT);
        this.lootItems = new ConcurrentHashMap<>();
        this.config = new CustomConfig(LOOTS_PATH + this.name, true, SunLootManager.getInstance());

        loadFromConfig();
    }

    public void addItem(final String id, final LootItem item) {
        lootItems.put(id.toLowerCase(Locale.ROOT), item);
    }

    public void removeItem(final String id) {
        lootItems.remove(id.toLowerCase(Locale.ROOT));
    }

    public Collection<LootItem> getItems() {
        return Collections.unmodifiableCollection(lootItems.values());
    }

    public List<LootItem> generateLootItems(final int amount) {
        if (lootItems.isEmpty() || amount <= 0) {
            return Collections.emptyList();
        }

        final List<LootItem> result = new ArrayList<>();
        final List<LootItem> items = new ArrayList<>(lootItems.values());
        Collections.shuffle(items);

        for (int i = 0; i < amount; i++) {
            for (final LootItem item : items) {
                if (item.shouldDrop()) {
                    result.add(item);
                }
            }
        }

        if (result.size() > amount) {
            return result.subList(0, amount);
        }

        return result;
    }

    public List<ItemStack> generateLoot(final int amount) {
        return generateLootItems(amount).stream()
                .map(LootItem::getItemStackRandomAmount)
                .toList();
    }

    public ItemStack generateLoot() {
        final List<ItemStack> items = generateLoot(1);
        if (items.isEmpty()) {
            return null;
        }

        return items.getFirst();
    }

    public LootItem generateLootItem() {
        final List<LootItem> items = generateLootItems(1);
        if (items.isEmpty()) {
            return null;
        }

        return items.getFirst();
    }

    public void save() {
        final ConfigurationSection itemsSection = config.getConfig().createSection(ITEMS_SECTION);
        lootItems.forEach((id, item) -> item.saveToSection(itemsSection.createSection(id)));

        config.saveConfig();
    }

    private void loadFromConfig() {
        final ConfigurationSection itemsSection = config.getConfig().getConfigurationSection(ITEMS_SECTION);
        if (itemsSection == null) {
            return;
        }

        for (final String key : itemsSection.getKeys(false)) {
            final ConfigurationSection itemSection = itemsSection.getConfigurationSection(key);
            if (itemSection == null) {
                continue;
            }

            try {
                lootItems.put(key.toLowerCase(Locale.ROOT), new LootItem(itemSection));
            } catch (final IllegalArgumentException exception) {
                SunLootManager.getInstance().getLogger().log(
                        Level.SEVERE,
                        "Invalid item in loot '" + name + "': " + key,
                        exception);
            }
        }
    }
}
