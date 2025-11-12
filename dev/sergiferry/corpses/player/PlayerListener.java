package dev.sergiferry.corpses.player;

import dev.sergiferry.corpses.Corpses;
import dev.sergiferry.corpses.corpse.Corpse;
import dev.sergiferry.playernpc.api.NPC;
import dev.sergiferry.playernpc.api.NPC.Events.Interact;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerListener implements Listener {
   private PlayerManager playerManager;

   public PlayerListener(PlayerManager playerManager) {
      this.playerManager = playerManager;
      Corpses.getInstance().getServer().getPluginManager().registerEvents(this, Corpses.getInstance());
   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      Player pLayer = event.getPlayer();
      Corpses.getInstance().getCorpseManager().getCorpses().values().forEach((x) -> {
         x.createPlayer(pLayer);
      });
   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onDeath(PlayerDeathEvent event) {
      if (Corpses.getInstance().isEnabledWorld(event.getEntity().getWorld())) {
         Corpses.getInstance().getCorpseManager().createCorpse(event.getEntity());
         if (Corpses.getInstance().isSaveInventory()) {
            event.getDrops().clear();
         }

         if (Corpses.getInstance().isSaveExp()) {
            event.setDroppedExp(0);
         }

      }
   }

   @EventHandler
   public void onInteract(Interact event) {
      Player player = event.getPlayer();
      NPC npc = event.getNPC();
      if (npc.getPlugin().equals(Corpses.getInstance())) {
         UUID uuid = UUID.fromString(npc.getID().getSimpleID());
         Corpse corpse = (Corpse)Corpses.getInstance().getCorpseManager().getCorpses().get(uuid);
         if (corpse != null) {
            corpse.interact(player, event.getClickType());
         }
      }
   }

   @EventHandler
   public void onInventory(InventoryClickEvent event) {
      if (event.getWhoClicked() instanceof Player) {
         Player player = (Player)event.getWhoClicked();
         if (event.getWhoClicked().getOpenInventory() != null) {
            if (event.getWhoClicked().getOpenInventory().getTitle() != null) {
               if (event.getAction() != null) {
                  Corpse corpse = (Corpse)Corpses.getInstance().getCorpseManager().getCorpses().values().stream().filter((x) -> {
                     return x.getInventory().getInventory().equals(event.getClickedInventory());
                  }).findAny().orElse((Object)null);
                  if (corpse != null) {
                     if (Set.of(InventoryAction.PLACE_ALL, InventoryAction.PLACE_ONE, InventoryAction.PLACE_SOME).contains(event.getAction())) {
                        event.setCancelled(true);
                     }

                  }
               }
            }
         }
      }
   }

   public PlayerManager getPlayerManager() {
      return this.playerManager;
   }
}
