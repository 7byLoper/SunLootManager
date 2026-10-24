package ru.loper.sunlootmanager.config.message;

import lombok.Getter;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import ru.loper.suncore.api.colorize.StringColorize;

@Getter
public class Messages {

    private final FileConfiguration config;

    private final String noPermissionsMessage;
    private final String usageCreateMessage;
    private final String usageEditMessage;
    private final String usageGiveMessage;
    private final String usageImportMessage;
    private final String usageInfoMessage;
    private final String usageRemoveMessage;
    private final String usageStorageMessage;
    private final String usageSwapMessage;
    private final String lootAlreadyExistsMessage;
    private final String lootNotFoundMessage;
    private final String lootNotFoundGiveMessage;
    private final String lootCreatedMessage;
    private final String lootDeletedMessage;
    private final String lootImportedMessage;
    private final String playerOnlyMessage;
    private final String playerNotFoundMessage;
    private final String editingLootMessage;
    private final String invalidNumberFormatMessage;
    private final String giveSuccessMessage;
    private final String giveReceivedMessage;
    private final String lootInfoHeaderMessage;
    private final String lootInfoNameMessage;
    private final String lootInfoItemsMessage;
    private final String lootListEmptyMessage;
    private final String lootListHeaderMessage;
    private final String lootListEntryMessage;
    private final String openingLootsMenuMessage;
    private final String storageSavedMessage;
    private final String storageReloadedMessage;
    private final String swapInvalidOffhandMessage;
    private final String swapInvalidMainhandMessage;
    private final String swapSameItemMessage;
    private final String swapItemNotFoundMessage;
    private final String swapSuccessAllMessage;
    private final String swapSuccessSingleMessage;

    public Messages(final FileConfiguration config) {
        this.config = config;

        this.noPermissionsMessage = loadMessage("no_permissions");
        this.usageCreateMessage = loadMessage("usage.create");
        this.usageEditMessage = loadMessage("usage.edit");
        this.usageGiveMessage = loadMessage("usage.give");
        this.usageImportMessage = loadMessage("usage.import");
        this.usageInfoMessage = loadMessage("usage.info");
        this.usageRemoveMessage = loadMessage("usage.remove");
        this.usageStorageMessage = loadMessage("usage.storage");
        this.usageSwapMessage = loadMessage("usage.swap");
        this.lootAlreadyExistsMessage = loadMessage("loot_already_exists");
        this.lootNotFoundMessage = loadMessage("loot_not_found");
        this.lootNotFoundGiveMessage = loadMessage("loot_not_found_give");
        this.lootCreatedMessage = loadMessage("loot_created");
        this.lootDeletedMessage = loadMessage("loot_deleted");
        this.lootImportedMessage = loadMessage("loot_imported");
        this.playerOnlyMessage = loadMessage("player_only");
        this.playerNotFoundMessage = loadMessage("player_not_found");
        this.editingLootMessage = loadMessage("editing_loot");
        this.invalidNumberFormatMessage = loadMessage("invalid_number_format");
        this.giveSuccessMessage = loadMessage("give_success");
        this.giveReceivedMessage = loadMessage("give_received");
        this.lootInfoHeaderMessage = loadMessage("loot_info_header");
        this.lootInfoNameMessage = loadMessage("loot_info_name");
        this.lootInfoItemsMessage = loadMessage("loot_info_items");
        this.lootListEmptyMessage = loadMessage("loot_list_empty");
        this.lootListHeaderMessage = loadMessage("loot_list_header");
        this.lootListEntryMessage = loadMessage("loot_list_entry");
        this.openingLootsMenuMessage = loadMessage("opening_loots_menu");
        this.storageSavedMessage = loadMessage("storage_saved");
        this.storageReloadedMessage = loadMessage("storage_reloaded");
        this.swapInvalidOffhandMessage = loadMessage("swap_invalid_offhand");
        this.swapInvalidMainhandMessage = loadMessage("swap_invalid_mainhand");
        this.swapSameItemMessage = loadMessage("swap_same_item");
        this.swapItemNotFoundMessage = loadMessage("swap_item_not_found");
        this.swapSuccessAllMessage = loadMessage("swap_success_all");
        this.swapSuccessSingleMessage = loadMessage("swap_success_single");
    }

    private String loadMessage(final String path) {
        final String message = config.getString(path);
        if (message == null || message.isBlank()) {
            return "";
        }

        return StringColorize.parse(message);
    }

    public void sendMessage(final CommandSender sender, final String message) {
        if (sender != null && message != null && !message.isBlank()) {
            sender.sendMessage(message);
        }
    }
}
