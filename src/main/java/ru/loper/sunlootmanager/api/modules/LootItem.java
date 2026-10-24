package ru.loper.sunlootmanager.api.modules;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import ru.loper.suncore.api.itemstack.ItemBuilder;

@Getter
public class LootItem {

    private static final String ITEM_KEY = "item";
    private static final String MATERIAL_KEY = "material";
    private static final String CHANCE_KEY = "chance";
    private static final String MIN_AMOUNT_KEY = "minAmount";
    private static final String MAX_AMOUNT_KEY = "maxAmount";
    private static final String VALUES_KEY = "values";

    private static final int DEFAULT_CHANCE = 100;
    private static final int DEFAULT_MIN_AMOUNT = 1;
    private static final int DEFAULT_MAX_AMOUNT = 1;
    private static final int MAX_CHANCE = 100;

    private final String id;
    private ItemStack itemStack;
    private int chance;
    private int minAmount;
    private int maxAmount;
    private final Map<String, String> values;

    public LootItem(
            final String id,
            final ItemStack itemStack,
            final int chance,
            final int minAmount,
            final int maxAmount,
            final Map<String, String> values) {
        if (itemStack == null) {
            throw new IllegalArgumentException("ItemStack cannot be null");
        }
        if (chance < 0 || chance > MAX_CHANCE) {
            throw new IllegalArgumentException("Chance must be between 0 and 100");
        }
        if (minAmount < 1 || maxAmount < minAmount) {
            throw new IllegalArgumentException("Invalid amount range");
        }

        this.id = id;
        this.itemStack = itemStack.clone();
        this.itemStack.setAmount(1);
        this.chance = chance;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.values = values != null ? values : new HashMap<>();
    }

    public LootItem(final @NotNull ConfigurationSection section) {
        this(
                section.getName(),
                readItem(section),
                section.getInt(CHANCE_KEY, DEFAULT_CHANCE),
                section.getInt(MIN_AMOUNT_KEY, DEFAULT_MIN_AMOUNT),
                section.getInt(MAX_AMOUNT_KEY, DEFAULT_MAX_AMOUNT),
                getMapValues(section));
    }

    private static ItemStack readItem(final ConfigurationSection section) {
        final ItemStack item = section.getItemStack(ITEM_KEY);
        if (item != null && !item.getType().isAir()) {
            return item.clone();
        }

        final ConfigurationSection itemSection = section.getConfigurationSection(ITEM_KEY);
        if (itemSection != null && itemSection.contains(MATERIAL_KEY)) {
            final ItemStack built = ItemBuilder.fromConfig(itemSection).build();
            if (!built.getType().isAir()) {
                return built;
            }
        }

        throw new IllegalArgumentException("Missing real item at " + section.getCurrentPath());
    }

    private static Map<String, String> getMapValues(final @NotNull ConfigurationSection section) {
        final ConfigurationSection valuesSection = section.getConfigurationSection(VALUES_KEY);
        if (valuesSection == null) {
            return new HashMap<>();
        }

        final Map<String, String> values = new HashMap<>();
        for (final String key : valuesSection.getKeys(false)) {
            values.put(key, valuesSection.getString(key));
        }

        return values;
    }

    public boolean shouldDrop() {
        return ThreadLocalRandom.current().nextInt(MAX_CHANCE) < chance;
    }

    public int getRandomAmount() {
        if (minAmount == maxAmount) {
            return maxAmount;
        }

        return ThreadLocalRandom.current().nextInt(minAmount, maxAmount + 1);
    }

    public ItemStack getItemStack() {
        return itemStack.clone();
    }

    public void setItemStack(final ItemStack itemStack) {
        if (itemStack == null || itemStack.getType().isAir()) {
            return;
        }

        this.itemStack = itemStack.clone();
        this.itemStack.setAmount(1);
    }

    public ItemStack getItemStackRandomAmount() {
        final ItemStack result = itemStack.clone();
        result.setAmount(getRandomAmount());
        return result;
    }

    public void saveToSection(final ConfigurationSection section) {
        section.set(ITEM_KEY, itemStack);
        section.set(CHANCE_KEY, chance);
        section.set(MIN_AMOUNT_KEY, minAmount);
        section.set(MAX_AMOUNT_KEY, maxAmount);
        section.set(VALUES_KEY, values);
    }

    public void setValue(final String key, final String value) {
        values.put(key, value);
    }

    public String getValue(final String key) {
        return values.get(key);
    }

    public boolean hasValue(final String key) {
        return values.containsKey(key);
    }

    public void setChance(final int chance) {
        this.chance = Math.clamp(chance, 0, MAX_CHANCE);
    }

    public void addChance(final int add) {
        setChance(chance + add);
    }

    public void takeChance(final int take) {
        setChance(chance - take);
    }

    public void setMinAmount(final int minAmount) {
        if (minAmount < 1 || minAmount > maxAmount) {
            return;
        }

        this.minAmount = minAmount;
    }

    public void setMaxAmount(final int maxAmount) {
        if (maxAmount < minAmount) {
            return;
        }

        this.maxAmount = maxAmount;
    }

    public void setAmountRange(final int minAmount, final int maxAmount) {
        if (minAmount < 1 || maxAmount < minAmount) {
            return;
        }

        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof LootItem other)) {
            return false;
        }

        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
