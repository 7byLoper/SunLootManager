package ru.loper.sunlootmanager.command.impl.reward;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.api.modules.LootItem;
import ru.loper.sunlootmanager.config.message.Messages;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.give", aliases = "give")
public class GiveSubCommand implements BuildableCommand {

    private static final String PLAYER_PLACEHOLDER = "{player}";
    private static final String LOOT_PLACEHOLDER = "{loot}";
    private static final String NUMBER_PLACEHOLDER = "{number}";
    private static final String COMMAND_KEY = "command";
    private static final String COMMAND_PREFIX = "/";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 4) {
            messages.sendMessage(commandSender, messages.getUsageGiveMessage());
            return;
        }

        final Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            final String playerNotFound = messages.getPlayerNotFoundMessage()
                    .replace(PLAYER_PLACEHOLDER, args[1]);
            messages.sendMessage(commandSender, playerNotFound);
            return;
        }

        final Optional<Loot> optionalLoot = lootManager.getLoot(args[2]);
        if (optionalLoot.isEmpty()) {
            messages.sendMessage(commandSender, messages.getLootNotFoundGiveMessage());
            return;
        }

        final int amount;
        try {
            amount = Integer.parseInt(args[3]);
        } catch (final NumberFormatException exception) {
            final String invalidNumber = messages.getInvalidNumberFormatMessage()
                    .replace(NUMBER_PLACEHOLDER, args[3]);
            messages.sendMessage(commandSender, invalidNumber);
            return;
        }

        final Loot loot = optionalLoot.get();
        loot.generateLootItems(amount).forEach(item -> giveLootItem(target, item));

        final String successMessage = messages.getGiveSuccessMessage()
                .replace(LOOT_PLACEHOLDER, loot.getName())
                .replace(PLAYER_PLACEHOLDER, target.getName());
        messages.sendMessage(commandSender, successMessage);

        final String receivedMessage = messages.getGiveReceivedMessage()
                .replace(LOOT_PLACEHOLDER, loot.getName());
        messages.sendMessage(target, receivedMessage);
    }

    private void giveLootItem(final Player target, final LootItem lootItem) {
        target.getInventory().addItem(lootItem.getItemStackRandomAmount()).values()
                .forEach(item -> target.getWorld().dropItemNaturally(target.getLocation(), item));

        final String command = lootItem.getValue(COMMAND_KEY);
        if (command == null || command.isBlank()) {
            return;
        }

        String parsedCommand = command.replace(PLAYER_PLACEHOLDER, target.getName()).trim();
        if (parsedCommand.startsWith(COMMAND_PREFIX)) {
            parsedCommand = parsedCommand.substring(1);
        }

        if (!parsedCommand.isBlank()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), parsedCommand);
        }
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length == 2) {
            final String prefix = args[1].toLowerCase(Locale.ROOT);
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }

        if (args.length == 3) {
            final String prefix = args[2].toLowerCase(Locale.ROOT);
            return lootManager.getLootNames().stream()
                    .filter(line -> line.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }

        if (args.length == 4) {
            final String prefix = args[3].toLowerCase(Locale.ROOT);
            return Stream.of("1", "8", "32", "64")
                    .filter(line -> line.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }

        return Collections.emptyList();
    }
}
