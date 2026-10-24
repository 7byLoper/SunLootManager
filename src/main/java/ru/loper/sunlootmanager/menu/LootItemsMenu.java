package ru.loper.sunlootmanager.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.loper.suncore.api.config.CustomConfig;
import ru.loper.suncore.api.itemstack.ItemBuilder;
import ru.loper.suncore.api.menu.button.Button;
import ru.loper.suncore.api.menu.impl.AbstractMenu;
import ru.loper.sunlootmanager.SunLootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.api.modules.LootItem;
import ru.loper.sunlootmanager.config.LootConfigManager;
import ru.loper.sunlootmanager.menu.buttons.LootItemButton;

@Getter
public class LootItemsMenu extends AbstractMenu {

    private static final Pattern NEWLINE_PATTERN = Pattern.compile("\n", Pattern.LITERAL);

    private static final String TITLE_KEY = "title";
    private static final String ROWS_KEY = "rows";
    private static final String ITEMS_SLOTS_KEY = "items_slots";
    private static final String DECOR_KEY = "decor";
    private static final String ITEMS_BACK_KEY = "items.back";
    private static final String ITEMS_NEXT_PAGE_KEY = "items.next_page";
    private static final String ITEMS_BACK_PAGE_KEY = "items.back_page";
    private static final String LOOT_ITEM_LORE_KEY = "loot_item_lore";
    private static final String SLOT_KEY = "slot";

    private static final String LOOT_PLACEHOLDER = "{loot}";
    private static final String CHANCE_PLACEHOLDER = "{chance}";
    private static final String MIN_PLACEHOLDER = "{min}";
    private static final String MAX_PLACEHOLDER = "{max}";
    private static final String VALUES_PLACEHOLDER = "{values}";
    private static final String DATE_PLACEHOLDER = "{date}";
    private static final String MISSING_VALUE = "Отсутствует";

    private static final int DEFAULT_ROWS = 4;
    private static final int SLOTS_PER_ROW = 9;

    private final List<Integer> slots;
    private final CustomConfig config;
    private final Loot loot;
    private int page;

    public LootItemsMenu(final Loot loot, final AbstractMenu parent, final LootConfigManager configManager) {
        setParent(parent);
        this.config = configManager.getLootItemsMenuConfig();
        this.slots = config.getConfig().getIntegerList(ITEMS_SLOTS_KEY);
        this.loot = loot;
        this.page = 0;
    }

    @Override
    public @Nullable String getTitle() {
        return config.configMessage(TITLE_KEY).replace(LOOT_PLACEHOLDER, loot.getName());
    }

    @Override
    public int getSize() {
        return config.getConfig().getInt(ROWS_KEY, DEFAULT_ROWS) * SLOTS_PER_ROW;
    }

    public void setParent(final AbstractMenu parent) {
        if (parent == null) {
            final SunLootManager plugin = SunLootManager.getInstance();
            parentMenu = new LootsMenu(plugin.getLootManager(), plugin.getConfigManager());
            return;
        }

        parentMenu = parent;
    }

    @Override
    protected boolean cancelDropClick() {
        return false;
    }

    @Override
    public void getItemsAndButtons() {
        addDecor();
        addBackButton();
        addLootItems();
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

    private void addBackButton() {
        final ConfigurationSection buttonSection = config.getConfig().getConfigurationSection(ITEMS_BACK_KEY);
        if (buttonSection == null) {
            return;
        }

        addReturnButton(buttonSection.getInt(SLOT_KEY), ItemBuilder.fromConfig(buttonSection));
    }

    private void addLootItems() {
        final List<LootItem> lootItems = loot.getItems().stream().toList();
        final int index = page * slots.size();
        final List<String> loreTemplate = config.getConfig().getStringList(LOOT_ITEM_LORE_KEY);

        for (int i = 0; i < slots.size() && (index + i) < lootItems.size(); i++) {
            final LootItem lootItem = lootItems.get(index + i);
            final ItemBuilder builder = new ItemBuilder(lootItem.getItemStack());
            final List<String> lore = builder.lore();

            lore.addAll(generateLootItemLore(loreTemplate, lootItem));
            builder.lore(lore);

            addLootItemButton(builder, slots.get(i), lootItem);
        }
    }

    private @NotNull List<String> generateLootItemLore(
            final List<String> loreTemplate,
            final LootItem lootItem) {
        return loreTemplate.stream()
                .map(line -> formatLoreLine(line, lootItem))
                .flatMap(NEWLINE_PATTERN::splitAsStream)
                .toList();
    }

    private String formatLoreLine(final String line, final LootItem lootItem) {
        if (line.contains(VALUES_PLACEHOLDER)) {
            return formatValuesLine(line, lootItem.getValues());
        }

        return line.replace(CHANCE_PLACEHOLDER, String.valueOf(lootItem.getChance()))
                .replace(MIN_PLACEHOLDER, String.valueOf(lootItem.getMinAmount()))
                .replace(MAX_PLACEHOLDER, String.valueOf(lootItem.getMaxAmount()));
    }

    private String formatValuesLine(final String line, final Map<String, String> values) {
        if (values == null || values.isEmpty()) {
            return line.replace(VALUES_PLACEHOLDER, MISSING_VALUE).replace(DATE_PLACEHOLDER, "");
        }

        final List<String> valueLines = new ArrayList<>(values.size());
        for (final Map.Entry<String, String> entry : values.entrySet()) {
            final String valueLine = line
                    .replace(VALUES_PLACEHOLDER, entry.getKey())
                    .replace(DATE_PLACEHOLDER, entry.getValue());
            valueLines.add(valueLine);
        }

        return String.join("\n", valueLines);
    }

    private void addLootItemButton(final ItemBuilder builder, final int slot, final LootItem lootItem) {
        menuButtons.add(new LootItemButton(builder.build(), slot, lootItem, loot, this));
    }

    private void addNextPageButton() {
        if (slots.isEmpty()) {
            return;
        }

        final int maxPages = (int) Math.ceil((double) loot.getItems().size() / slots.size());
        if (page + 1 >= maxPages) {
            return;
        }

        final ConfigurationSection nextPageSection = config.getConfig().getConfigurationSection(ITEMS_NEXT_PAGE_KEY);
        if (nextPageSection == null) {
            return;
        }

        menuButtons.add(new Button(ItemBuilder.fromConfig(nextPageSection).build(), nextPageSection.getInt(SLOT_KEY)) {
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
        if (page == 0) {
            return;
        }

        final ConfigurationSection backPageSection = config.getConfig().getConfigurationSection(ITEMS_BACK_PAGE_KEY);
        if (backPageSection == null) {
            return;
        }

        menuButtons.add(new Button(ItemBuilder.fromConfig(backPageSection).build(), backPageSection.getInt(SLOT_KEY)) {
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

    @Override
    public void onClick(final @NotNull InventoryClickEvent event) {
        if (isUnexpectedTopItem(event) && isTakeAction(event.getAction())) {
            event.setCancelled(false);
            return;
        }

        super.onClick(event);
    }

    private boolean isUnexpectedTopItem(final InventoryClickEvent event) {
        final int slot = event.getRawSlot();
        final ItemStack current = event.getCurrentItem();
        if (slot < 0 || slot >= getSize() || current == null || current.getType().isAir()) {
            return false;
        }

        final ItemStack configuredItem = menuItems.get(slot);
        if (configuredItem != null && configuredItem.isSimilar(current)) {
            return false;
        }

        return menuButtons.stream()
                .filter(button -> button.getSlots().contains(slot))
                .noneMatch(button -> button.getItemStack().isSimilar(current));
    }

    private boolean isTakeAction(final InventoryAction action) {
        return switch (action) {
            case PICKUP_ALL, PICKUP_HALF, PICKUP_ONE, PICKUP_SOME,
                    MOVE_TO_OTHER_INVENTORY, COLLECT_TO_CURSOR,
                    HOTBAR_SWAP, HOTBAR_MOVE_AND_READD -> true;
            default -> false;
        };
    }

    @Override
    public void onBottomInventoryClick(final @NotNull InventoryClickEvent event) {
        if (event.isShiftClick()) {
            event.setCancelled(true);
            return;
        }

        if (!(event.getWhoClicked() instanceof final Player player)
                || !event.getClick().equals(ClickType.LEFT)) {
            return;
        }

        final ItemStack itemStack = event.getCurrentItem();
        if (itemStack == null || itemStack.getType().isAir()) {
            return;
        }

        final String id = UUID.randomUUID().toString().substring(0, 8);
        final LootItem lootItem = new LootItem(
                id,
                itemStack.clone().asOne(),
                100,
                1,
                itemStack.getAmount(),
                new HashMap<>());

        loot.addItem(id, lootItem);
        event.setCancelled(true);

        show(player);
    }
}
