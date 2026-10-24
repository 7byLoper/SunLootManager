package ru.loper.sunlootmanager.command.impl.management;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.config.LootConfigManager;
import ru.loper.sunlootmanager.config.message.Messages;
import ru.loper.sunlootmanager.menu.LootItemsMenu;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.edit", aliases = "edit")
public class EditSubCommand implements BuildableCommand {

    private static final String NAME_PLACEHOLDER = "{name}";

    private final LootManager lootManager;
    private final LootConfigManager configManager;
    private final Messages messages;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        if (args.length < 2) {
            messages.sendMessage(commandSender, messages.getUsageEditMessage());
            return;
        }

        final Optional<Loot> optionalLoot = lootManager.getLoot(args[1]);
        if (optionalLoot.isEmpty()) {
            messages.sendMessage(commandSender, messages.getLootNotFoundMessage());
            return;
        }

        if (!(commandSender instanceof final Player player)) {
            messages.sendMessage(commandSender, messages.getPlayerOnlyMessage());
            return;
        }

        final String lootName = args[1];
        messages.sendMessage(commandSender, messages.getEditingLootMessage().replace(NAME_PLACEHOLDER, lootName));
        new LootItemsMenu(optionalLoot.get(), null, configManager).show(player);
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
