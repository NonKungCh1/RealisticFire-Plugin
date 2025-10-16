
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

    public CampfireGuiListener(RealisticFire plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals("§c§lกองไฟย่างอาหาร")) {
            return;
        }

        int clickedSlot = event.getRawSlot();
        Inventory topInventory = event.getView().getTopInventory();
        Inventory clickedInventory = event.getClickedInventory();

        // ✅ [แก้ไข] ป้องกันการคลิกบนกระจกทุกสี
        if (event.getCurrentItem() != null && event.getCurrentItem().getType().toString().contains("STAINED_GLASS_PANE")) {
            event.setCancelled(true);
            return;
        }
        
        // ✅ [ใหม่] ป้องกันการ "วาง" ของในช่อง Output (แต่ "หยิบ" ได้)
        if (clickedInventory != null && clickedInventory.equals(topInventory) && event.getSlot() == 14) {
             if (event.getAction() != InventoryAction.PICKUP_ALL &&
                 event.getAction() != InventoryAction.PICKUP_HALF &&
                 event.getAction() != InventoryAction.PICKUP_SOME &&
                 event.getAction() != InventoryAction.PICKUP_ONE) {
                 event.setCancelled(true);
                 return;
             }
        }

        // --- Logic การจัดการ Shift-Click (เหมือนเดิม) ---
        if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY && clickedInventory != null && !clickedInventory.equals(topInventory)) {
            event.setCancelled(true);
            ItemStack originalItem = event.getCurrentItem();
            if (originalItem == null || originalItem.getType() == Material.AIR) return;

            int emptySlot = -1;
            for (int i = 0; i < 6; i++) {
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

        // --- Logic การจัดการคลิกปกติในช่องย่างอาหาร (เหมือนเดิม) ---
        if (clickedInventory != null && clickedInventory.equals(topInventory) && event.getSlot() >= 0 && event.getSlot() < 6) {
            ItemStack cursorItem = event.getCursor();
            ItemStack currentItem = event.getCurrentItem();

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
