// /src/main/java/com/nonkungch/realisticfire/CampfireManager.java

package com.nonkungch.realisticfire;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Iterator;
import java.util.Random;

public class CampfireManager {

    private final Inventory inventory;
    private final int[] cookingProgress = new int[6];
    private final Random random = new Random();

    private static final int[] INPUT_SLOTS = {0, 1, 2, 3, 4, 5};
    private static final int RANDOM_OUTPUT_SLOT = 6;
    private static final int COOKED_OUTPUT_SLOT = 13;
    private static final double RANDOM_REWARD_CHANCE = 0.25; // 25%

    public CampfireManager() {
        this.inventory = Bukkit.createInventory(null, 27, "§6§lกองไฟย่างของ");
        setupInventory();
    }

    private void setupInventory() {
        ItemStack placeholder = createPane(Material.BLACK_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, placeholder);
        }
        for (int slot : INPUT_SLOTS) {
            inventory.clear(slot);
        }
        inventory.clear(RANDOM_OUTPUT_SLOT);
        inventory.clear(COOKED_OUTPUT_SLOT);
    }

    private ItemStack createPane(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }

    public void openInventory(Player player) {
        player.openInventory(inventory);
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void tick() {
        for (int i = 0; i < INPUT_SLOTS.length; i++) {
            ItemStack sourceItem = inventory.getItem(i);

            if (sourceItem == null || sourceItem.getType() == Material.AIR) {
                cookingProgress[i] = 0;
                continue;
            }

            CookingRecipe<?> recipe = getCookingRecipe(sourceItem);
            if (recipe == null) {
                cookingProgress[i] = 0;
                continue;
            }

            cookingProgress[i] += 20;

            // ใช้เวลาเผาจาก recipe โดยตรง จะสมจริงกว่า
            if (cookingProgress[i] >= recipe.getCookingTime()) {
                ItemStack result = recipe.getResult();
                ItemStack cookedOutputSlotItem = inventory.getItem(COOKED_OUTPUT_SLOT);

                boolean canPlaceOutput = (cookedOutputSlotItem == null || cookedOutputSlotItem.getType() == Material.AIR) ||
                                       (cookedOutputSlotItem.isSimilar(result) && cookedOutputSlotItem.getAmount() < result.getMaxStackSize());

                if (canPlaceOutput) {
                    cookingProgress[i] = 0;
                    sourceItem.setAmount(sourceItem.getAmount() - 1);

                    if (cookedOutputSlotItem == null || cookedOutputSlotItem.getType() == Material.AIR) {
                        inventory.setItem(COOKED_OUTPUT_SLOT, result.clone());
                    } else {
                        cookedOutputSlotItem.setAmount(cookedOutputSlotItem.getAmount() + 1);
                    }

                    if (random.nextDouble() < RANDOM_REWARD_CHANCE) {
                        addRandomReward();
                    }
                }
            }
        }
    }

    // ✅ [แก้ไข] Method นี้จะถูกเรียกใช้จาก Listener ด้วย
    public CookingRecipe<?> getCookingRecipe(ItemStack item) {
        if (item == null) return null;
        
        ItemStack singleItem = item.clone();
        singleItem.setAmount(1);

        Iterator<Recipe> iterator = Bukkit.recipeIterator();
        while (iterator.hasNext()) {
            Recipe recipe = iterator.next();
            // ตรวจสอบว่าเป็นสูตรการเผาประเภทใดประเภทหนึ่ง
            if (recipe instanceof FurnaceRecipe || recipe instanceof SmokingRecipe || recipe instanceof CampfireRecipe) {
                CookingRecipe<?> cookingRecipe = (CookingRecipe<?>) recipe;
                
                // เช็คว่าไอเทมตรงกับ input ของสูตรหรือไม่
                if (cookingRecipe.getInput().isSimilar(singleItem)) {
                    // ✅ [ใหม่] จำกัดประเภท!
                    Material inputType = item.getType();
                    String typeName = inputType.name();
                    
                    // 1. อนุญาตไม้ทุกชนิด (LOG, WOOD)
                    if (typeName.contains("_LOG") || typeName.contains("_WOOD")) {
                        return cookingRecipe;
                    }
                    
                    // 2. อนุญาตอาหาร (โดยเช็คจากประเภทของ Recipe)
                    if (recipe instanceof SmokingRecipe || recipe instanceof CampfireRecipe) {
                         return cookingRecipe;
                    }
                }
            }
        }
        return null; // ถ้าไม่ใช่อาหารหรือไม่ใช่ไม้ คืนค่า null
    }

    private void addRandomReward() {
        ItemStack reward = new ItemStack(random.nextBoolean() ? Material.CHARCOAL : Material.GUNPOWDER);
        ItemStack randomOutputSlotItem = inventory.getItem(RANDOM_OUTPUT_SLOT);

        boolean canPlaceReward = (randomOutputSlotItem == null || randomOutputSlotItem.getType() == Material.AIR) ||
                                 (randomOutputSlotItem.isSimilar(reward) && randomOutputSlotItem.getAmount() < reward.getMaxStackSize());

        if (canPlaceReward) {
            if (randomOutputSlotItem == null || randomOutputSlotItem.getType() == Material.AIR) {
                inventory.setItem(RANDOM_OUTPUT_SLOT, reward);
            } else {
                randomOutputSlotItem.setAmount(randomOutputSlotItem.getAmount() + 1);
            }
        }
    }
}
