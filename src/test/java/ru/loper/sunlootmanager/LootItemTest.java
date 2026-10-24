package ru.loper.sunlootmanager;

import java.util.HashMap;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.loper.sunlootmanager.api.modules.LootItem;

class LootItemTest {

    @Test
    void testConstructorNullItemThrows() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new LootItem("test", null, 50, 1, 1, new HashMap<>()));
    }

    @Test
    void testConstructorNegativeChanceThrows() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new LootItem("test", mockItem, -1, 1, 1, new HashMap<>()));
    }

    @Test
    void testConstructorOverMaxChanceThrows() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new LootItem("test", mockItem, 101, 1, 1, new HashMap<>()));
    }

    @Test
    void testConstructorInvalidRangeThrows() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new LootItem("test", mockItem, 50, 5, 2, new HashMap<>()));
    }

    @Test
    void testConstructorZeroMinAmountThrows() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new LootItem("test", mockItem, 50, 0, 2, new HashMap<>()));
    }

    @Test
    void testValuesManagement() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        final LootItem lootItem = new LootItem("item1", mockItem, 50, 1, 3, new HashMap<>());

        Assertions.assertFalse(lootItem.hasValue("price"));
        lootItem.setValue("price", "50");

        Assertions.assertTrue(lootItem.hasValue("price"));
        Assertions.assertEquals("50", lootItem.getValue("price"));
    }

    @Test
    void testChanceClamping() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        final LootItem lootItem = new LootItem("item1", mockItem, 50, 1, 3, new HashMap<>());

        lootItem.addChance(60);
        Assertions.assertEquals(100, lootItem.getChance());

        lootItem.takeChance(150);
        Assertions.assertEquals(0, lootItem.getChance());

        lootItem.setChance(75);
        Assertions.assertEquals(75, lootItem.getChance());
    }

    @Test
    void testAmountRangeUpdates() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        final LootItem lootItem = new LootItem("item1", mockItem, 50, 2, 5, new HashMap<>());

        lootItem.setMinAmount(3);
        Assertions.assertEquals(3, lootItem.getMinAmount());

        lootItem.setMinAmount(6);
        Assertions.assertEquals(3, lootItem.getMinAmount());

        lootItem.setMaxAmount(10);
        Assertions.assertEquals(10, lootItem.getMaxAmount());

        lootItem.setMaxAmount(1);
        Assertions.assertEquals(10, lootItem.getMaxAmount());

        lootItem.setAmountRange(1, 4);
        Assertions.assertEquals(1, lootItem.getMinAmount());
        Assertions.assertEquals(4, lootItem.getMaxAmount());

        lootItem.setAmountRange(5, 2);
        Assertions.assertEquals(1, lootItem.getMinAmount());
        Assertions.assertEquals(4, lootItem.getMaxAmount());
    }

    @Test
    void testRandomAmountWithinRange() {
        final ItemStack mockItem = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem.clone()).thenReturn(mockItem);

        final LootItem lootItem = new LootItem("item1", mockItem, 50, 2, 5, new HashMap<>());

        for (int i = 0; i < 50; i++) {
            final int amount = lootItem.getRandomAmount();
            Assertions.assertTrue(amount >= 2 && amount <= 5);
        }
    }

    @Test
    void testEqualsAndHashCode() {
        final ItemStack mockItem1 = Mockito.mock(ItemStack.class);
        final ItemStack mockItem2 = Mockito.mock(ItemStack.class);
        Mockito.when(mockItem1.clone()).thenReturn(mockItem1);
        Mockito.when(mockItem2.clone()).thenReturn(mockItem2);

        final LootItem lootItem1 = new LootItem("unique_id", mockItem1, 50, 1, 2, new HashMap<>());
        final LootItem lootItem2 = new LootItem("unique_id", mockItem2, 80, 2, 4, new HashMap<>());
        final LootItem lootItem3 = new LootItem("different_id", mockItem1, 50, 1, 2, new HashMap<>());

        Assertions.assertEquals(lootItem1, lootItem2);
        Assertions.assertEquals(lootItem1.hashCode(), lootItem2.hashCode());
        Assertions.assertNotEquals(lootItem1, lootItem3);
    }
}
