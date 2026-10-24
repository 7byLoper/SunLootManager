package ru.loper.sunlootmanager.command.impl.management;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.command.BuildableCommand;
import ru.loper.suncore.api.command.register.SubCommandRegister;
import ru.loper.sunlootmanager.api.manager.LootManager;
import ru.loper.sunlootmanager.api.modules.Loot;
import ru.loper.sunlootmanager.api.modules.LootItem;

@RequiredArgsConstructor
@SubCommandRegister(permission = "lootmanager.command.randomprice", aliases = "randomprice")
public class RandomPriceSubCommand implements BuildableCommand {

    private static final String PRICE_KEY = "price";
    private static final int MIN_RANDOM_PRICE = 10;
    private static final int MAX_RANDOM_PRICE = 100;

    private final LootManager lootManager;

    @Override
    public void handle(final @NotNull CommandSender commandSender, final String[] args) {
        for (final Loot loot : lootManager.getAllLoots()) {
            for (final LootItem lootItem : loot.getItems()) {
                final int randomPrice = ThreadLocalRandom.current().nextInt(MIN_RANDOM_PRICE, MAX_RANDOM_PRICE);
                lootItem.setValue(PRICE_KEY, String.valueOf(randomPrice));
            }
        }
    }

    @Override
    public List<String> tabComplete(final @NotNull CommandSender commandSender, final String[] args) {
        return Collections.emptyList();
    }
}
