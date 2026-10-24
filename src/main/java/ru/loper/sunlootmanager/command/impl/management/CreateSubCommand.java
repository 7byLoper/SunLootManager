package ru.loper.sunlootmanager.command.impl.management;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.config.message.Messages;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.create", aliases = "create")
public class CreateSubCommand implements BuildableCommand {

    private static final String NAME_PLACEHOLDER = "{name}";
    private static final String SUGGESTION = "<название>";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 2) {
            messages.sendMessage(commandSender, messages.getUsageCreateMessage());
            return;
        }

        final String lootName = args[1];
        if (!lootManager.createLoot(lootName)) {
            messages.sendMessage(commandSender, messages.getLootAlreadyExistsMessage());
            return;
        }

        messages.sendMessage(commandSender, messages.getLootCreatedMessage().replace(NAME_PLACEHOLDER, lootName));
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length == 2) {
            final String prefix = args[1].toLowerCase(Locale.ROOT);
            return Stream.of(SUGGESTION)
                    .filter(line -> line.toLowerCase(Locale.ROOT).startsWith(prefix))
                    .toList();
        }

        return Collections.emptyList();
    }
}
