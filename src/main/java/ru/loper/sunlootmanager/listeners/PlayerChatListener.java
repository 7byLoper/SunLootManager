package ru.loper.sunlootmanager.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.regex.Pattern;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import ru.loper.suncore.api.scheduler.SchedulerServices;
import ru.loper.sunlootmanager.SunLootManager;
import ru.loper.sunlootmanager.menu.buttons.LootItemButton;

public class PlayerChatListener implements Listener {

    private static final Pattern COLON_PATTERN = Pattern.compile(":", Pattern.LITERAL);

    @EventHandler
    public void onChat(final AsyncChatEvent event) {
        if (LootItemButton.getWaitingPlayers().isEmpty()) {
            return;
        }

        final Player player = event.getPlayer();
        final LootItemButton.PlayerValuesParts valuesParts =
                LootItemButton.getWaitingPlayers().get(player.getName());
        if (valuesParts == null) {
            return;
        }

        final String message = LegacyComponentSerializer.legacyAmpersand().serialize(event.message());
        final String[] parts = COLON_PATTERN.split(message, 2);
        if (parts.length < 2) {
            return;
        }

        LootItemButton.getWaitingPlayers().remove(player.getName());
        valuesParts.lootItem().setValue(parts[0], parts[1]);
        event.setCancelled(true);

        SchedulerServices.clientScheduler().runTask(
                SunLootManager.getInstance(),
                () -> valuesParts.lootItemsMenu().show(player));
    }
}
