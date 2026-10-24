package ru.loper.sunlootmanager.command.impl.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.config.message.Messages;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.list", aliases = "list")
public class ListSubCommand implements BuildableCommand {

    private static final String COUNT_PLACEHOLDER = "{count}";
    private static final String NUMBER_PLACEHOLDER = "{number}";
    private static final String NAME_PLACEHOLDER = "{name}";

    private final LootManager lootManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        final List<String> lootNames = new ArrayList<>(lootManager.getLootNames());
        if (lootNames.isEmpty()) {
            messages.sendMessage(commandSender, messages.getLootListEmptyMessage());
            return;
        }

        final String headerMessage = messages.getLootListHeaderMessage()
                .replace(COUNT_PLACEHOLDER, String.valueOf(lootNames.size()));
        messages.sendMessage(commandSender, headerMessage);

        for (int i = 0; i < lootNames.size(); i++) {
            final String entryMessage = messages.getLootListEntryMessage()
                    .replace(NUMBER_PLACEHOLDER, String.valueOf(i + 1))
                    .replace(NAME_PLACEHOLDER, lootNames.get(i));
            messages.sendMessage(commandSender, entryMessage);
        }
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        return Collections.emptyList();
    }
}
