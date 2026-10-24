package ru.loper.sunlootmanager.command.impl.management;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.config.message.Messages;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.remove", aliases = "remove")
public class RemoveSubCommand implements BuildableCommand {

    private static final String NAME_PLACEHOLDER = "{name}";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 2) {
            messages.sendMessage(commandSender, messages.getUsageRemoveMessage());
            return;
        }

        final String lootName = args[1];
        if (!lootManager.deleteLoot(lootName)) {
            messages.sendMessage(commandSender, messages.getLootNotFoundMessage());
            return;
        }

        messages.sendMessage(commandSender, messages.getLootDeletedMessage().replace(NAME_PLACEHOLDER, lootName));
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
