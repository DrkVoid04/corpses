package dev.sergiferry.corpses.corpse;

import dev.sergiferry.corpses.Corpses;
import dev.sergiferry.corpses.utils.TimerUtils;
import dev.sergiferry.playernpc.api.NPCLib;
import dev.sergiferry.playernpc.api.NPC.Personal;
import dev.sergiferry.playernpc.api.NPC.Pose;
import dev.sergiferry.playernpc.api.NPC.Interact.ClickType;
import dev.sergiferry.playernpc.api.NPC.Skin.Minecraft;
import dev.sergiferry.playernpc.api.NPC.Skin.SignedTexture;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;

public class Corpse {
   private final Player player;
   private final UUID uuid;
   private Location location;
   private CorpseInventory inventory;
   private Integer secondsLeft;
   private boolean removed;
   private Optional<SignedTexture> skin;
   private ChatColor glowingColor;

   protected Corpse(UUID uuid, Player player) {
      this.player = player;
      this.location = player.getLocation();
      this.uuid = uuid;
      this.inventory = new CorpseInventory(player);
      this.removed = false;
      this.glowingColor = null;
      this.skin = Minecraft.grabSkinGameProfile(player);
   }

   public void spawn() {
      this.secondsLeft = Corpses.getInstance().getSecondsToDisappear();
      if (!Corpses.getInstance().getGlowingColor().equals("none")) {
         this.glowingColor = ChatColor.valueOf(Corpses.getInstance().getGlowingColor().toUpperCase());
      }

      Bukkit.getOnlinePlayers().forEach((x) -> {
         this.createPlayer(x);
      });
      this.updateText();
   }

   public void createPlayer(Player player) {
      Personal npc = NPCLib.getInstance().generatePersonalNPC(player, Corpses.getInstance(), this.uuid.toString(), this.location.clone().add(0.0D, -0.2D, 0.0D));
      if (this.skin.isPresent()) {
         npc.setSkin((SignedTexture)this.skin.get());
      }

      npc.setPose(Pose.SWIMMING);
      npc.setCollidable(Corpses.getInstance().isCollideable());
      if (this.glowingColor != null && player.equals(this.player)) {
         npc.setGlowingColor(this.glowingColor);
         npc.setGlowing(true);
      }

      if (Corpses.getInstance().isShowTextAbove()) {
         npc.setText(this.getText());
      }

      npc.setTextLineSpacing(Corpses.getInstance().getLineSpacing());
      npc.setTextOpacity(Corpses.getInstance().getTextOpacity());
      this.inventory.equip(npc);
      npc.create();
      npc.show();
   }

   public void remove() {
      if (!this.removed) {
         this.inventory.getInventory().getViewers().forEach((x) -> {
            x.closeInventory();
         });
         if (Corpses.getInstance().isDropExpOnDisappear() && this.inventory.getXp() > 0) {
            ((ExperienceOrb)this.location.getWorld().spawn(this.location, ExperienceOrb.class)).setExperience(this.inventory.getXp());
         }

         Iterator var1 = Bukkit.getOnlinePlayers().iterator();

         while(var1.hasNext()) {
            Player player = (Player)var1.next();
            Personal npc = NPCLib.getInstance().getPersonalNPC(player, Corpses.getInstance(), this.uuid.toString());
            if (npc != null) {
               if (npc.isCreated() && npc.isShownOnClient()) {
                  player.spawnParticle(Particle.CLOUD, npc.getLocation(), 5, 0.2D, 0.5D, 0.2D, 0.1D);
               }

               NPCLib.getInstance().removePersonalNPC(npc);
            }
         }

         if (Corpses.getInstance().isDropItemsOnDisappear()) {
            Arrays.stream(this.inventory.getInventory().getContents()).filter((x) -> {
               return x != null;
            }).forEach((x) -> {
               this.location.getWorld().dropItemNaturally(this.location, x);
            });
         }

         Corpses.getInstance().getCorpseManager().getCorpses().remove(this.uuid);
         this.removed = true;
      }
   }

   public void update() {
      Integer var1 = this.secondsLeft;
      this.secondsLeft = this.secondsLeft - 1;
      if (this.secondsLeft <= 0) {
         this.remove();
      }

      if (Corpses.getInstance().isDisappearOnLava() && this.location.getBlock().getType().equals(Material.LAVA)) {
         this.remove();
      }

      if (!this.removed) {
         this.updateInventory();
         if (this.secondsLeft > Corpses.getInstance().getSecondsToDisappearEmpty() && this.inventory.isEmpty()) {
            this.secondsLeft = Corpses.getInstance().getSecondsToDisappearEmpty();
         }

         this.updateText();
      }
   }

   public void updateInventory() {
      Iterator var1 = this.location.getWorld().getPlayers().iterator();

      while(var1.hasNext()) {
         Player player = (Player)var1.next();
         Personal npc = NPCLib.getInstance().getPersonalNPC(player, Corpses.getInstance(), this.uuid.toString());
         if (npc != null && npc.isCreated() && npc.isShownOnClient()) {
            this.inventory.checkEquip(npc);
            if (npc.isGlowing() && player.equals(this.player) && !Corpses.getInstance().getGlowingColor().equals("none") && this.inventory.isEmpty()) {
               npc.setGlowing(false).update();
            }
         }
      }

   }

   public void updateText() {
      if (Corpses.getInstance().isShowTextAbove()) {
         Iterator var1 = this.location.getWorld().getPlayers().iterator();

         while(var1.hasNext()) {
            Player player = (Player)var1.next();
            Personal npc = NPCLib.getInstance().getPersonalNPC(player, Corpses.getInstance(), this.uuid.toString());
            if (npc != null && npc.isCreated()) {
               npc.setText(this.getText()).update();
            }
         }

      }
   }

   private List<String> getText() {
      List<String> textAbove = new ArrayList();
      Corpses.getInstance().getTextAbove().forEach((x) -> {
         textAbove.add(x.replaceAll("\\{player}", this.player.getName().makeConcatWithConstants<invokedynamic>(this.player.getName())).replaceAll("\\{timer}", TimerUtils.getCounter(this.secondsLeft)));
      });
      return textAbove;
   }

   public void interact(Player player, ClickType clickType) {
      if (clickType.equals(ClickType.RIGHT_CLICK)) {
         if (this.inventory.isEmpty()) {
            return;
         }

         if (Corpses.getInstance().isOnlyAccessibleBySame() && !this.player.getName().equals(player.getName())) {
            return;
         }

         if (Corpses.getInstance().isAutoPickUpWhenEmpty() && player.getInventory().isEmpty()) {
            this.inventory.givePlayer(player);
            return;
         }

         player.openInventory(this.inventory.getInventory());
      }

   }

   public UUID getUUID() {
      return this.uuid;
   }

   public CorpseInventory getInventory() {
      return this.inventory;
   }

   public Player getPlayer() {
      return this.player;
   }

   public Integer getSecondsLeft() {
      return this.secondsLeft;
   }

   public void setSecondsLeft(Integer secondsLeft) {
      if (secondsLeft < 1) {
         secondsLeft = 1;
      }

      this.secondsLeft = secondsLeft;
   }
}
