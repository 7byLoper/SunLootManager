package ru.loper.sunlootmanager.command.impl.management;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.api.modules.LootItem;
import ru.loper.sunlootmanager.config.message.Messages;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.swap", aliases = "swap")
public class SwapSubCommand implements BuildableCommand {

    private static final String ALL_TARGET = "all";
    private static final String AMOUNT_PLACEHOLDER = "{amount}";
    private static final String LOOT_PLACEHOLDER = "{loot}";
    private static final String ITEM_PLACEHOLDER = "{item}";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 2) {
            messages.sendMessage(commandSender, messages.getUsageSwapMessage());
            return;
        }

        if (!(commandSender instanceof final Player player)) {
            messages.sendMessage(commandSender, messages.getPlayerOnlyMessage());
            return;
        }

        final ItemStack firstItem = player.getInventory().getItemInOffHand();
        final ItemStack secondItem = player.getInventory().getItemInMainHand();

        if (isInvalidItem(firstItem)) {
            messages.sendMessage(player, messages.getSwapInvalidOffhandMessage());
            return;
        }

        if (isInvalidItem(secondItem)) {
            messages.sendMessage(player, messages.getSwapInvalidMainhandMessage());
            return;
        }

        if (firstItem.isSimilar(secondItem)) {
            messages.sendMessage(player, messages.getSwapSameItemMessage());
            return;
        }

        final String targetLoot = args[1];
        final int amount = performSwap(targetLoot, firstItem, secondItem, player);

        if (amount > 0) {
            sendSuccessMessage(player, amount, targetLoot);
            return;
        }

        final String notFoundMessage = messages.getSwapItemNotFoundMessage()
                .replace(ITEM_PLACEHOLDER, getItemName(firstItem));
        messages.sendMessage(player, notFoundMessage);
    }

    private boolean isInvalidItem(final ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() == 0;
    }

    private int performSwap(
            final String targetLoot,
            final ItemStack firstItem,
            final ItemStack secondItem,
            final Player player) {
        if (ALL_TARGET.equalsIgnoreCase(targetLoot)) {
            return swapAllLoots(firstItem, secondItem);
        }

        return swapSingleLoot(targetLoot, firstItem, secondItem, player);
    }

    private int swapAllLoots(final ItemStack firstItem, final ItemStack secondItem) {
        int totalAmount = 0;
        for (final Loot loot : lootManager.getAllLoots()) {
            totalAmount += swapLoot(loot, firstItem, secondItem);
        }

        return totalAmount;
    }

    private int swapSingleLoot(
            final String lootName,
            final ItemStack firstItem,
            final ItemStack secondItem,
            final Player player) {
        final Optional<Loot> lootOptional = lootManager.getLoot(lootName);
        if (lootOptional.isEmpty()) {
            messages.sendMessage(player, messages.getLootNotFoundMessage());
            return 0;
        }

        return swapLoot(lootOptional.get(), firstItem, secondItem);
    }

    private void sendSuccessMessage(final Player player, final int amount, final String targetLoot) {
        if (ALL_TARGET.equalsIgnoreCase(targetLoot)) {
            final String message = messages.getSwapSuccessAllMessage()
                    .replace(AMOUNT_PLACEHOLDER, String.valueOf(amount));
            messages.sendMessage(player, message);
            return;
        }

        final String message = messages.getSwapSuccessSingleMessage()
                .replace(AMOUNT_PLACEHOLDER, String.valueOf(amount))
                .replace(LOOT_PLACEHOLDER, targetLoot);
        messages.sendMessage(player, message);
    }

    private String getItemName(final ItemStack item) {
        if (item.hasItemMeta()) {
            final ItemMeta meta = item.getItemMeta();
            if (meta != null && meta.displayName() != null) {
                return LegacyComponentSerializer.legacySection().serialize(meta.displayName());
            }
        }

        return formatMaterialName(item.getType());
    }

    private String formatMaterialName(final Material material) {
        final String name = material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        return name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
    }

    private int swapLoot(final Loot loot, final ItemStack firstItem, final ItemStack secondItem) {
        int swappedCount = 0;
        for (final LootItem item : loot.getItems()) {
            if (item.getItemStack().asOne().isSimilar(firstItem)) {
                item.setItemStack(secondItem.asOne());
                swappedCount++;
            }
        }

        return swappedCount;
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length == 2) {
            final List<String> completions = new ArrayList<>();
            completions.add(ALL_TARGET);
            completions.addAll(lootManager.getLootNames());

            final String prefix = args[1].toLowerCase(Locale.ROOT);
            return completions.stream()
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }

        return Collections.emptyList();
    }
}
