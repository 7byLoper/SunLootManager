package ru.loper.sunlootmanager.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.Nullable;
import ru.loper.suncore.api.config.CustomConfig;
import ru.loper.suncore.api.itemstack.ItemBuilder;
import ru.loper.suncore.api.menu.button.Button;
import ru.loper.suncore.api.menu.impl.AbstractMenu;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.config.LootConfigManager;
import ru.loper.sunlootmanager.menu.buttons.LootButton;

@Getter
public class LootsMenu extends AbstractMenu {

    private static final String TITLE_KEY = "title";
    private static final String ROWS_KEY = "rows";
    private static final String LOOTS_SLOTS_KEY = "loots-slots";
    private static final String DECOR_KEY = "decor";
    private static final String LOOT_FORM_KEY = "loot_form";
    private static final String ITEM_CREATE_KEY = "items.create_loot";
    private static final String ITEM_NEXT_PAGE_KEY = "items.next_page";
    private static final String ITEM_BACK_PAGE_KEY = "items.back_page";
    private static final String SLOT_KEY = "slot";
    private static final String LOOT_PLACEHOLDER = "{loot}";
    private static final String ITEMS_PLACEHOLDER = "{items}";
    private static final int DEFAULT_ROWS = 4;
    private static final int SLOTS_PER_ROW = 9;

    protected final LootConfigManager configManager;
    protected final LootManager lootManager;
    protected final CustomConfig config;
    protected int page;

    public LootsMenu(final LootManager lootManager, final LootConfigManager configManager) {
        this.configManager = configManager;
        this.lootManager = lootManager;
        this.config = configManager.getLootsMenuConfig();
        this.page = 0;
    }

    @Override
    public @Nullable String getTitle() {
        return config.configMessage(TITLE_KEY);
    }

    @Override
    public int getSize() {
        return config.getConfig().getInt(ROWS_KEY, DEFAULT_ROWS) * SLOTS_PER_ROW;
    }

    @Override
    public void getItemsAndButtons() {
        addDecor();
        addLootButtons();
        addCreateLootButton();
        addNextPageButton();
        addBackPageButton();
    }

    private void addDecor() {
        final ConfigurationSection decorSection = config.getConfig().getConfigurationSection(DECOR_KEY);
        if (decorSection == null) {
            return;
        }

        addDecorFromSection(decorSection);
    }

    private void addLootButtons() {
        final List<Integer> slots = config.getConfig().getIntegerList(LOOTS_SLOTS_KEY);
        if (slots.isEmpty()) {
            return;
        }

        final List<Loot> loots = new ArrayList<>(lootManager.getAllLoots());
        final int start = page * slots.size();

        final ConfigurationSection lootFormSection = getLootFormSection();
        if (lootFormSection == null) {
            return;
        }

        for (int i = 0; i < slots.size() && (start + i) < loots.size(); i++) {
            final Loot loot = loots.get(start + i);
            final ItemBuilder builder = ItemBuilder.fromConfig(lootFormSection);

            builder.name(builder.name().replace(LOOT_PLACEHOLDER, loot.getName()));
            builder.lore(builder.lore().stream()
                    .map(line -> line.replace(LOOT_PLACEHOLDER, loot.getName())
                            .replace(ITEMS_PLACEHOLDER, String.valueOf(loot.getItems().size())))
                    .toList());

            addLootButton(builder, slots, i, loot);
        }
    }

    protected void addLootButton(
            final ItemBuilder builder,
            final List<Integer> slots,
            final int index,
            final Loot loot) {
        menuButtons.add(new LootButton(builder.build(), slots.get(index), loot, this));
    }

    public ConfigurationSection getLootFormSection() {
        return config.getConfig().getConfigurationSection(LOOT_FORM_KEY);
    }

    private void addCreateLootButton() {
        final ConfigurationSection section = config.getConfig().getConfigurationSection(ITEM_CREATE_KEY);
        if (section == null) {
            return;
        }

        menuButtons.add(new Button(ItemBuilder.fromConfig(section).build(), section.getInt(SLOT_KEY)) {
            @Override
            public void onClick(final InventoryClickEvent event) {
                if (!(event.getWhoClicked() instanceof final Player player)) {
                    return;
                }

                final String name = "loot-" + UUID.randomUUID().toString().substring(0, 6);
                final Loot newLoot = new Loot(name);
                lootManager.addLoot(newLoot);

                new LootItemsMenu(newLoot, getInstance(), configManager).show(player);
            }
        });
    }

    @Override
    protected boolean cancelDropClick() {
        return false;
    }

    private void addNextPageButton() {
        final List<Integer> slots = config.getConfig().getIntegerList(LOOTS_SLOTS_KEY);
        if (slots.isEmpty()) {
            return;
        }

        final int total = lootManager.getAllLoots().size();
        final int maxPages = (int) Math.ceil((double) total / slots.size());
        if (page + 1 >= maxPages) {
            return;
        }

        final ConfigurationSection section = config.getConfig().getConfigurationSection(ITEM_NEXT_PAGE_KEY);
        if (section == null) {
            return;
        }

        menuButtons.add(new Button(ItemBuilder.fromConfig(section).build(), section.getInt(SLOT_KEY)) {
            @Override
            public void onClick(final InventoryClickEvent event) {
                if (!(event.getWhoClicked() instanceof final Player player)) {
                    return;
                }

                page++;
                show(player);
            }
        });
    }

    private void addBackPageButton() {
        if (page <= 0) {
            return;
        }

        final ConfigurationSection section = config.getConfig().getConfigurationSection(ITEM_BACK_PAGE_KEY);
        if (section == null) {
            return;
        }

        menuButtons.add(new Button(ItemBuilder.fromConfig(section).build(), section.getInt(SLOT_KEY)) {
            @Override
            public void onClick(final InventoryClickEvent event) {
                if (!(event.getWhoClicked() instanceof final Player player)) {
                    return;
                }

                page--;
                show(player);
            }
        });
    }
}
