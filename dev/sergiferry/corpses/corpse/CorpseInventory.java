package dev.sergiferry.corpses.corpse;

import com.mojang.datafixers.util.Pair;
import dev.sergiferry.corpses.Corpses;
import dev.sergiferry.playernpc.api.NPC;
import dev.sergiferry.playernpc.api.NPC.Personal;
import dev.sergiferry.playernpc.api.NPC.Slot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class CorpseInventory {
   private static List<Pair<Slot, Integer>> slots = new ArrayList();
   private Integer xp;
   private HashMap<Integer, ItemStack> items = new HashMap();
   private Inventory inventory;
   private int heldItem;

   public CorpseInventory(Player player) {
      for(int i = 0; i < 36; ++i) {
         ItemStack is = player.getInventory().getItem(i);
         this.items.put(i, is);
         if (is != null) {
            if (is.hasItemMeta() && is.getItemMeta().hasEnchant(Enchantment.VANISHING_CURSE)) {
               this.items.put(i, (Object)null);
            }

            if (is.hasItemMeta() && is.getItemMeta().hasLore() && is.getItemMeta().getLore().stream().filter((x) -> {
               return x.toLowerCase().contains("soulbound");
            }).findAny().orElse((Object)null) != null) {
               this.items.put(i, (Object)null);
            }
         }
      }

      this.items.put(36, player.getInventory().getItemInOffHand());
      this.items.put(37, player.getInventory().getHelmet());
      this.items.put(38, player.getInventory().getChestplate());
      this.items.put(39, player.getInventory().getLeggings());
      this.items.put(40, player.getInventory().getBoots());
      this.heldItem = player.getInventory().getHeldItemSlot();
      this.xp = player.getLevel() * 7;
      if (this.xp > 100) {
         this.xp = 100;
      }

      if ((Boolean)player.getWorld().getGameRuleValue(GameRule.KEEP_INVENTORY)) {
         this.clearInventory();
         this.clearXP();
      }

      if (!Corpses.getInstance().isSaveInventory()) {
         this.clearInventory();
      }

      if (!Corpses.getInstance().isSaveExp()) {
         this.clearXP();
      }

      this.inventory = Bukkit.createInventory((InventoryHolder)null, 45, Corpses.getInstance().getInventoryTitle().replaceAll("\\{player}", player.getName()));
      this.items.forEach((x, y) -> {
         this.inventory.setItem(x, y);
      });
   }

   public void clearInventory() {
      for(int i = 0; i <= 40; ++i) {
         this.items.put(i, new ItemStack(Material.AIR));
      }

      this.heldItem = 0;
   }

   public void clearXP() {
      this.xp = 0;
   }

   public void equip(NPC npc) {
      if (this.items.get(this.heldItem) != null) {
         npc.setItem(Slot.MAINHAND, (ItemStack)this.items.get(this.heldItem));
      }

      slots.stream().filter((x) -> {
         return this.items.get(x.getSecond()) != null;
      }).forEach((x) -> {
         npc.setItem((Slot)x.getFirst(), (ItemStack)this.items.get(x.getSecond()));
      });
   }

   public void checkEquip(Personal npc) {
      List<Pair<Slot, Integer>> s = slots;
      s.add(new Pair(Slot.MAINHAND, this.heldItem));
      boolean b = false;
      Iterator var4 = s.iterator();

      while(true) {
         Slot slot;
         Integer slotID;
         do {
            do {
               do {
                  if (!var4.hasNext()) {
                     if (b) {
                        npc.update();
                     }

                     return;
                  }

                  Pair pair = (Pair)var4.next();
                  slot = (Slot)pair.getFirst();
                  slotID = (Integer)pair.getSecond();
               } while(npc.getEquipment(slot) == null);
            } while(npc.getEquipment(slot).equals(Material.AIR));
         } while(this.inventory.getItem(slotID) != null && !this.inventory.getItem(slotID).getType().equals(Material.AIR));

         npc.setItem(slot, new ItemStack(Material.AIR));
         b = true;
      }
   }

   public void givePlayer(Player player) {
      player.getInventory().clear();

      for(int i = 0; i < 36; ++i) {
         player.getInventory().setItem(i, this.inventory.getItem(i));
      }

      player.getInventory().setItemInOffHand(this.inventory.getItem(36));
      player.getInventory().setHelmet(this.inventory.getItem(37));
      player.getInventory().setChestplate(this.inventory.getItem(38));
      player.getInventory().setLeggings(this.inventory.getItem(39));
      player.getInventory().setBoots(this.inventory.getItem(40));
      player.getInventory().setHeldItemSlot(this.heldItem);
      player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_DIAMOND, 1.0F, 1.0F);
      this.inventory.clear();
   }

   public boolean isEmpty() {
      return this.inventory.isEmpty();
   }

   public int getHeldItem() {
      return this.heldItem;
   }

   public Inventory getInventory() {
      return this.inventory;
   }

   public Integer getXp() {
      return this.xp;
   }

   static {
      slots.add(new Pair(Slot.OFFHAND, 36));
      slots.add(new Pair(Slot.HEAD, 37));
      slots.add(new Pair(Slot.CHEST, 38));
      slots.add(new Pair(Slot.LEGS, 39));
      slots.add(new Pair(Slot.FEET, 40));
   }
}
