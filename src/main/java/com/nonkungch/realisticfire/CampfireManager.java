
package com.nonkungch.realisticfire;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.SmokingRecipe;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Iterator;

public class CampfireManager {

    private final Inventory inventory;
    private final int[] cookingProgress = new int[6];
    private static final int COOK_TIME_TICKS = 600; // เวลามาตรฐานของ Campfire คือ 30 วินาที (600 Ticks)
    
    // ✅ [ใหม่] กำหนดตำแหน่งช่องต่างๆ
    private static final int INPUT_INDICATOR_SLOT = 12; // ช่องกระจกเขียว
    private static final int OUTPUT_SLOT = 14;          // ช่องรับของสุก (กระจกแดง)

    public CampfireManager() {
        this.inventory = Bukkit.createInventory(null, 27, "§c§lกองไฟย่างอาหาร");
        setupInventory();
    }

    // ✅ [แก้ไข] ตั้งค่าหน้าตา GUI ใหม่ทั้งหมด
    private void setupInventory() {
        // สร้างไอเทม Placeholder
        ItemStack blackPane = createPane(Material.BLACK_STAINED_GLASS_PANE, " ");
        ItemStack greenPane = createPane(Material.LIME_STAINED_GLASS_PANE, "§a<-- ใส่ของดิบที่ช่องด้านบน");
        ItemStack redPane = createPane(Material.RED_STAINED_GLASS_PANE, "§cอาหารที่สุกแล้ว -->");

        // วางกระจกดำในช่องที่ไม่ใช้งาน
        for (int i = 6; i < 27; i++) {
            inventory.setItem(i, blackPane);
        }

        // วางตัวชี้และล้างช่อง Output
        inventory.setItem(INPUT_INDICATOR_SLOT, greenPane);
        inventory.setItem(OUTPUT_SLOT, redPane); // ตอนแรกให้เป็นกระจกแดง
    }
    
    // Helper method สำหรับสร้างกระจกสี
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

    // ✅ [แก้ไข] Logic การเผาอาหารใหม่
    public void tick() {
        for (int i = 0; i < 6; i++) {
            ItemStack sourceItem = inventory.getItem(i);

            if (sourceItem == null || sourceItem.getType() == Material.AIR) {
                cookingProgress[i] = 0;
                continue;
            }

            SmokingRecipe recipe = getSmokingRecipe(sourceItem);
            if (recipe == null) {
                cookingProgress[i] = 0;
                continue;
            }

            // เพิ่มความคืบหน้า (ทำงานทุก 1 วินาที = 20 Ticks)
            cookingProgress[i] += 20;

            if (cookingProgress[i] >= COOK_TIME_TICKS) {
                ItemStack result = recipe.getResult();
                ItemStack outputSlotItem = inventory.getItem(OUTPUT_SLOT);
                
                // แปลงร่างกระจกแดงเป็นช่องว่างชั่วคราวถ้าจำเป็น
                if (outputSlotItem != null && outputSlotItem.getType() == Material.RED_STAINED_GLASS_PANE) {
                    outputSlotItem = null;
                }

                boolean canPlaceOutput = false;
                if (outputSlotItem == null || outputSlotItem.getType() == Material.AIR) {
                    canPlaceOutput = true;
                } else if (outputSlotItem.isSimilar(result) && outputSlotItem.getAmount() < result.getMaxStackSize()) {
                    canPlaceOutput = true;
                }

                // ถ้าสามารถวางของสุกได้
                if (canPlaceOutput) {
                    cookingProgress[i] = 0; // รีเซ็ตความคืบหน้า
                    sourceItem.setAmount(sourceItem.getAmount() - 1); // ลดของดิบ

                    if (outputSlotItem == null || outputSlotItem.getType() == Material.AIR) {
                        inventory.setItem(OUTPUT_SLOT, result.clone());
                    } else {
                        outputSlotItem.setAmount(outputSlotItem.getAmount() + 1);
                    }
                }
                // ถ้าวางไม่ได้ (ช่องเต็ม) การเผาจะหยุดชั่วคราวเพราะ progress ไม่ถูกรีเซ็ต
            }
        }
        
        // เช็คว่าถ้าช่อง output ว่าง ให้เปลี่ยนกลับเป็นกระจกแดง
        ItemStack finalOutput = inventory.getItem(OUTPUT_SLOT);
        if (finalOutput == null || finalOutput.getType() == Material.AIR) {
            inventory.setItem(OUTPUT_SLOT, createPane(Material.RED_STAINED_GLASS_PANE, "§cอาหารที่สุกแล้ว -->"));
        }
    }

    private SmokingRecipe getSmokingRecipe(ItemStack item) {
        ItemStack singleItem = item.clone();
        singleItem.setAmount(1);

        Iterator<Recipe> iterator = Bukkit.recipeIterator();
        while (iterator.hasNext()) {
            Recipe recipe = iterator.next();
            if (recipe instanceof SmokingRecipe) {
                SmokingRecipe smokingRecipe = (SmokingRecipe) recipe;
                if (smokingRecipe.getInput().isSimilar(singleItem)) {
                    return smokingRecipe;
                }
            }
        }
        return null;
    }
}

