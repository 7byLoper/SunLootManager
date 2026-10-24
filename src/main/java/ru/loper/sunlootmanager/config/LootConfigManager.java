package ru.loper.sunlootmanager.config;

import lombok.Getter;
import org.bukkit.plugin.Plugin;
import ru.loper.suncore.api.config.ConfigManager;
import ru.loper.suncore.api.config.CustomConfig;
import ru.loper.sunlootmanager.config.message.Messages;

@Getter
public class LootConfigManager extends ConfigManager {

    private static final String MESSAGES_FILE = "messages.yml";
    private static final String LOOTS_MENU_FILE = "menu/loots_menu.yml";
    private static final String LOOT_ITEMS_MENU_FILE = "menu/loot_items_menu.yml";

    private Messages messages;

    public LootConfigManager(final Plugin plugin) {
        super(plugin);
    }

    @Override
    public void loadConfigs() {
        addCustomConfig(new CustomConfig(MESSAGES_FILE, plugin));
        addCustomConfig(new CustomConfig(LOOTS_MENU_FILE, plugin));
        addCustomConfig(new CustomConfig(LOOT_ITEMS_MENU_FILE, plugin));
    }

    @Override
    public void loadValues() {
        messages = new Messages(getCustomConfig(MESSAGES_FILE).getConfig());
    }

    public CustomConfig getLootsMenuConfig() {
        return getCustomConfig(LOOTS_MENU_FILE);
    }

    public CustomConfig getLootItemsMenuConfig() {
        return getCustomConfig(LOOT_ITEMS_MENU_FILE);
    }
}
