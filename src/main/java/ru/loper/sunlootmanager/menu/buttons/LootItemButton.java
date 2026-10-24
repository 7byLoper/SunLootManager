package ru.loper.sunlootmanager.menu.buttons;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import ru.loper.suncore.api.menu.button.Button;
import ru.loper.suncore.api.scheduler.SchedulerServices;
import ru.loper.sunlootmanager.SunLootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.api.modules.LootItem;
import ru.loper.sunlootmanager.menu.LootItemsMenu;

public class LootItemButton extends Button {

    private static final long WAITING_TIMEOUT_TICKS = 200L;
    private static final Map<String, PlayerValuesParts> WAITING_PLAYERS = new ConcurrentHashMap<>();

    private final LootItem lootItem;
    private final Loot loot;
    private final LootItemsMenu menu;

    public LootItemButton(
            final ItemStack itemStack,
            final int slot,
            final LootItem lootItem,
            final Loot loot,
            final LootItemsMenu menu) {
        super(itemStack, slot);
        this.lootItem = lootItem;
        this.loot = loot;
        this.menu = menu;
    }

    public static Map<String, PlayerValuesParts> getWaitingPlayers() {
        return WAITING_PLAYERS;
    }

    public static Map<String, PlayerValuesParts> getSET_VALUES_PLAYERS() {
        return WAITING_PLAYERS;
    }

    @Override
    public void onClick(final InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof final Player player)) {
            return;
        }

        boolean update = true;

        switch (event.getClick()) {
            case LEFT -> lootItem.addChance(1);
            case RIGHT -> lootItem.takeChance(1);
            case SHIFT_LEFT -> lootItem.addChance(10);
            case SHIFT_RIGHT -> lootItem.takeChance(10);
            case DROP -> loot.removeItem(lootItem.getId());
            case SWAP_OFFHAND -> giveItem(player);
            case NUMBER_KEY -> update = handleNumberKey(event, player);
            default -> update = false;
        }

        if (update) {
            menu.show(player);
        }
    }

    private void giveItem(final Player player) {
        player.getInventory()
                .addItem(lootItem.getItemStack())
                .values()
                .forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
    }

    private boolean handleNumberKey(final InventoryClickEvent event, final Player player) {
        return switch (event.getHotbarButton()) {
            case 0 -> {
                lootItem.setAmountRange(
                        lootItem.getMinAmount(),
                        Math.max(lootItem.getMinAmount(), lootItem.getMaxAmount() - 1));
                yield true;
            }
            case 1 -> {
                lootItem.setAmountRange(lootItem.getMinAmount(), lootItem.getMaxAmount() + 1);
                yield true;
            }
            case 2 -> {
                lootItem.setAmountRange(
                        Math.max(1, lootItem.getMinAmount() - 1),
                        lootItem.getMaxAmount());
                yield true;
            }
            case 3 -> {
                lootItem.setAmountRange(lootItem.getMinAmount() + 1, lootItem.getMaxAmount());
                yield true;
            }
            case 4 -> {
                promptValuesInput(player);
                yield false;
            }
            default -> false;
        };
    }

    private void promptValuesInput(final Player player) {
        player.closeInventory();
        WAITING_PLAYERS.put(player.getName(), new PlayerValuesParts(lootItem, menu));

        SchedulerServices.clientScheduler().runTaskLater(
                SunLootManager.getInstance(),
                () -> WAITING_PLAYERS.remove(player.getName()),
                WAITING_TIMEOUT_TICKS);
    }

    public record PlayerValuesParts(LootItem lootItem, LootItemsMenu lootItemsMenu) {}
}
