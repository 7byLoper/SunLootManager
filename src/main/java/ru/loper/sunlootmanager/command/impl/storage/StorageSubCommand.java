package ru.loper.sunlootmanager.command.impl.storage;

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
@SubCommandRegister(permission = "lootmanager.command.storage", aliases = "storage")
public class StorageSubCommand implements BuildableCommand {

    private static final String SAVE_ACTION = "save";
    private static final String RELOAD_ACTION = "reload";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 2) {
            sendUsage(commandSender);
            return;
        }

        final String action = args[1].toLowerCase(Locale.ROOT);
        switch (action) {
            case SAVE_ACTION -> lootManager.saveAllAsync()
                    .thenRun(() -> messages.sendMessage(commandSender, messages.getStorageSavedMessage()));
            case RELOAD_ACTION -> lootManager.reloadAsync()
                    .thenRun(() -> messages.sendMessage(commandSender, messages.getStorageReloadedMessage()));
            default -> sendUsage(commandSender);
        }
    }

    private void sendUsage(final CommandSender commandSender) {
        messages.sendMessage(commandSender, messages.getUsageStorageMessage());
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length == 2) {
            final String prefix = args[1].toLowerCase(Locale.ROOT);
            return Stream.of(SAVE_ACTION, RELOAD_ACTION)
                    .filter(action -> action.startsWith(prefix))
                    .toList();
        }

        return Collections.emptyList();
    }
}
