// /src/main/java/com/nonkungch/realisticfire/CampfireGuiListener.java

package com.nonkungch.realisticfire;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class CampfireGuiListener implements Listener {

    private final RealisticFire plugin;
    // ✅ [ใหม่] สร้าง instance ของ CampfireManager ไว้ใช้ชั่วคราวเพื่อเรียกเมธอด
    private final CampfireManager managerHelper; 

    public CampfireGuiListener(RealisticFire plugin) {
        this.plugin = plugin;
        this.managerHelper = new CampfireManager(); // สร้างเพื่อใช้เมธอด getCookingRecipe
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("§6§lกองไฟย่างของ")) {
            return;
        }

        Inventory topInventory = event.getView().getTopInventory();
        Inventory clickedInventory = event.getClickedInventory();
        int slot = event.getSlot();

        if (event.getCurrentItem() != null && event.getCurrentItem().getType() == Material.BLACK_STAINED_GLASS_PANE) {
            event.setCancelled(true);
            return;
        }
        
        if (clickedInventory != null && clickedInventory.equals(topInventory) && (slot == 6 || slot == 13)) {
            if (event.getAction() != InventoryAction.PICKUP_ALL &&
                event.getAction() != InventoryAction.PICKUP_HALF &&
                event.getAction() != InventoryAction.PICKUP_SOME &&
                event.getAction() != InventoryAction.PICKUP_ONE &&
                event.getAction() != InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.setCancelled(true);
                return;
            }
        }

        // ✅ [แก้ไข] ตรวจสอบไอเทมก่อน Shift-Click
        if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && clickedInventory != null && !clickedInventory.equals(topInventory)) {
            event.setCancelled(true);
            ItemStack originalItem = event.getCurrentItem();
            
            // ถ้าเป็นไอเทมที่เผาไม่ได้ ก็ไม่ต้องทำอะไรเลย
            if (managerHelper.getCookingRecipe(originalItem) == null) {
                return;
            }

            int emptySlot = -1;
            for (int i = 0; i <= 5; i++) {
                if (topInventory.getItem(i) == null || topInventory.getItem(i).getType() == Material.AIR) {
                    emptySlot = i;
                    break;
                }
            }

            if (emptySlot != -1) {
                ItemStack newItem = originalItem.clone();
                newItem.setAmount(1);
                topInventory.setItem(emptySlot, newItem);
                originalItem.setAmount(originalItem.getAmount() - 1);
            }
            return;
        }
        
        // ✅ [แก้ไข] ตรวจสอบไอเทมก่อนคลิกวางปกติ
        if (clickedInventory != null && clickedInventory.equals(topInventory) && slot >= 0 && slot <= 5) {
            ItemStack cursorItem = event.getCursor();
            ItemStack currentItem = event.getCurrentItem();

            // ตรวจสอบไอเทมที่กำลังจะวาง
            if (cursorItem != null && cursorItem.getType() != Material.AIR) {
                if(managerHelper.getCookingRecipe(cursorItem) == null) {
                    event.setCancelled(true); // ถ้าเผาไม่ได้ ห้ามวาง
                    return;
                }
            }

            if (cursorItem != null && cursorItem.getType() != Material.AIR && currentItem != null && currentItem.getType() != Material.AIR) {
                event.setCancelled(true);
                return;
            }

            if (cursorItem != null && cursorItem.getAmount() > 1 && (currentItem == null || currentItem.getType() == Material.AIR)) {
                event.setCancelled(true);
                ItemStack singleItem = cursorItem.clone();
                singleItem.setAmount(1);
                event.setCurrentItem(singleItem);
                cursorItem.setAmount(cursorItem.getAmount() - 1);
                event.getWhoClicked().setItemOnCursor(cursorItem);
            }
        }
    }
}
