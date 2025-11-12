package dev.sergiferry.corpses.corpse;

import dev.sergiferry.corpses.Corpses;
import java.util.HashMap;
import java.util.UUID;
import org.bukkit.entity.Player;

public class CorpseManager {
   private HashMap<UUID, Corpse> corpses = new HashMap();

   public void createCorpse(Player player) {
      Corpse corpse = new Corpse(UUID.randomUUID(), player);
      this.corpses.put(corpse.getUUID(), corpse);
      corpse.spawn();
      Corpses.getInstance().getMetricCorpses().addCount();
   }

   public HashMap<UUID, Corpse> getCorpses() {
      return this.corpses;
   }
}
