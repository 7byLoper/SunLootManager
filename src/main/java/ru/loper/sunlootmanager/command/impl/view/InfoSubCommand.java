package ru.loper.sunlootmanager.command.impl.view;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.config.message.Messages;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.info", aliases = "info")
public class InfoSubCommand implements BuildableCommand {

    private static final String NAME_PLACEHOLDER = "{name}";
    private static final String COUNT_PLACEHOLDER = "{count}";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 2) {
            messages.sendMessage(commandSender, messages.getUsageInfoMessage());
            return;
        }

        final Optional<Loot> optionalLoot = lootManager.getLoot(args[1]);
        if (optionalLoot.isEmpty()) {
            messages.sendMessage(commandSender, messages.getLootNotFoundMessage());
            return;
        }

        final Loot loot = optionalLoot.get();
        final String nameMessage = messages.getLootInfoNameMessage().replace(NAME_PLACEHOLDER, loot.getName());
        final String itemsMessage = messages.getLootInfoItemsMessage()
                .replace(COUNT_PLACEHOLDER, String.valueOf(loot.getItems().size()));

        messages.sendMessage(commandSender, messages.getLootInfoHeaderMessage());
        messages.sendMessage(commandSender, nameMessage);
        messages.sendMessage(commandSender, itemsMessage);
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length == 2) {
            final String prefix = args[1].toLowerCase(Locale.ROOT);
            return lootManager.getLootNames().stream()
                    .filter(line -> line.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }

        return Collections.emptyList();
    }
}
