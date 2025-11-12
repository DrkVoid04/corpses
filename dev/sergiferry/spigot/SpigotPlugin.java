package dev.sergiferry.spigot;

import dev.sergiferry.spigot.metrics.Metrics;
import dev.sergiferry.spigot.nms.NMSUtils;
import dev.sergiferry.spigot.server.ServerVersion;
import dev.sergiferry.spigot.updater.UpdateChecker;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class SpigotPlugin extends JavaPlugin implements Listener {
   public static ServerVersion serverVersion;
   private String prefix;
   private int spigotResourceID;
   private int bStatsResourceID;
   private String lastSpigotVersion;
   private Metrics metrics;
   private List<ServerVersion> supportedVersions;
   private boolean updated;
   private boolean cancelAutomaticDownload;

   public SpigotPlugin(int spigotResourceID, ServerVersion... serverVersion) {
      this.spigotResourceID = spigotResourceID;
      this.supportedVersions = new ArrayList();
      this.supportedVersions.addAll(List.of(serverVersion));
      this.prefix = "§b§l" + this.getDescription().getName() + " §8| §7";
      SpigotPlugin.serverVersion = ServerVersion.getVersion(Bukkit.getBukkitVersion());
      this.updated = false;
      this.cancelAutomaticDownload = true;
      this.getLogger().info("Your server is using Bukkit version: " + Bukkit.getBukkitVersion());
   }

   public abstract void enable();

   public abstract void disable();

   public void onEnable() {
      boolean unsafeByPass = false;
      String minecraftVersion = Bukkit.getBukkitVersion().split("-")[0];
      if (!this.supportedVersions.contains(SpigotPlugin.serverVersion)) {
         String vs = "";
         Iterator var4 = this.supportedVersions.iterator();

         while(var4.hasNext()) {
            ServerVersion serverVersion = (ServerVersion)var4.next();
            vs = vs + ", " + serverVersion.getMinecraftVersion();
            if (serverVersion.getMinecraftVersion().equals(minecraftVersion)) {
               unsafeByPass = true;
            }
         }

         if (!unsafeByPass) {
            vs = vs.replaceFirst(", ", "");
            Bukkit.getConsoleSender().sendMessage("§cThis server version (" + minecraftVersion + ") is not supported by this plugin (" + this.getDescription().getName() + " v" + this.getDescription().getVersion() + ")");
            Bukkit.getConsoleSender().sendMessage("§cSupported server versions: " + vs);
            this.getServer().getPluginManager().disablePlugin(this);
            return;
         }
      }

      ConsoleCommandSender var10000;
      String var10001;
      if (unsafeByPass) {
         var10000 = Bukkit.getConsoleSender();
         var10001 = Bukkit.getBukkitVersion();
         var10000.sendMessage("§eThis bukkit compilation (" + var10001 + ") is not supported, but the Minecraft Server version (" + minecraftVersion + ") is supported in another compilation.");
         var10000 = Bukkit.getConsoleSender();
         var10001 = this.getDescription().getName();
         var10000.sendMessage("§eEnabling " + var10001 + " v" + this.getDescription().getVersion() + " anyways, errors may appear.");
      }

      try {
         NMSUtils.load(this);
         this.enable();
         this.getServer().getPluginManager().registerEvents(this, this);
         Bukkit.getConsoleSender().sendMessage(this.getPrefix() + "The plugin has been enabled successfully");
         Bukkit.getConsoleSender().sendMessage(this.getPrefix() + "Plugin created by §6SergiFerry");
         if (this.spigotResourceID == 0) {
            return;
         }

         Bukkit.getScheduler().scheduleSyncDelayedTask(this, () -> {
            UpdateChecker updateChecker = new UpdateChecker(this);
            updateChecker.getLatestVersion((version) -> {
               boolean same = this.getDescription().getVersion().equalsIgnoreCase(version);
               Integer higher = same ? 0 : this.isHigherVersion(this.getDescription().getVersion(), version);
               if (higher == -1) {
                  this.lastSpigotVersion = version;
                  this.getServer().getConsoleSender().sendMessage("§e" + this.getDescription().getName() + " version " + version + " is available (currently running " + this.getDescription().getVersion() + ").§7");
                  if (!this.cancelAutomaticDownload) {
                     updateChecker.downloadLatestVersion();
                  }

               }
            });
         }, 10L);
      } catch (Exception var6) {
         var10000 = Bukkit.getConsoleSender();
         var10001 = this.getDescription().getName();
         var10000.sendMessage("§cThere was an error enabling the plugin " + var10001 + " v" + this.getDescription().getVersion());
         var6.printStackTrace();
         this.getServer().getPluginManager().disablePlugin(this);
      }

   }

   public void onDisable() {
      try {
         this.disable();
      } catch (Exception var2) {
      }

   }

   @EventHandler
   public void onJoin(PlayerJoinEvent event) {
      if (event.getPlayer().isOp()) {
         if (this.getDescription().getVersion().contains(" BETA")) {
            Player var10000 = event.getPlayer();
            String var10001 = this.getPrefix();
            var10000.sendMessage(var10001 + "§7You are running §c" + this.getDescription().getVersion() + " §7version, if you find any error please report it at: §6https://www.spigotmc.org/members/sergiferry.58422/");
         }

         if (this.getLastSpigotVersion() != null && !this.updated) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
               Player var10000 = event.getPlayer();
               String var10001 = this.getPrefix();
               var10000.sendMessage(var10001 + "§7" + this.getDescription().getName() + " version §e" + this.getLastSpigotVersion() + "§7 is available (currently running " + this.getDescription().getVersion() + "). Please download it at: §e" + this.getSpigotResource());
            }, 20L);
         }
      }
   }

   @EventHandler
   public void onLogin(PlayerLoginEvent event) {
      if (this.updated) {
         event.setKickMessage("§cPlease wait until the server is restarted...");
         event.setResult(Result.KICK_FULL);
      }

   }

   public int isHigherVersion(String version1, String version2, boolean ignoreBeta) {
      if (ignoreBeta) {
         if (version1.contains(" BETA")) {
            version1 = version1.replaceAll(" BETA", "");
         }

         if (version2.contains(" BETA")) {
            version2 = version1.replaceAll(" BETA", "");
         }
      }

      return this.isHigherVersion(version1, version2);
   }

   public int isHigherVersion(String version1, String version2) {
      boolean betaVersion1 = version1.contains(" BETA");
      boolean betaVersion2 = version2.contains(" BETA");
      if (betaVersion1) {
         version1 = version1.replaceAll(" BETA", "");
      }

      if (betaVersion2) {
         version2 = version1.replaceAll(" BETA", "");
      }

      String[] string1 = version1.split("\\.");
      String[] string2 = version2.split("\\.");
      int length = Math.max(string1.length, string2.length);

      for(int i = 0; i < length; ++i) {
         Integer v1 = i < string1.length ? Integer.parseInt(string1[i]) : 0;
         Integer v2 = i < string2.length ? Integer.parseInt(string2[i]) : 0;
         if (v1 > v2) {
            return 1;
         }

         if (v1 < v2) {
            return -1;
         }
      }

      if (betaVersion1 && !betaVersion2) {
         return -1;
      } else if (!betaVersion1 && betaVersion2) {
         return 1;
      } else {
         return 0;
      }
   }

   public void setupMetrics(int bStatsResourceID) {
      this.bStatsResourceID = bStatsResourceID;
      this.metrics = new Metrics(this, bStatsResourceID);
   }

   public boolean hasPermission(Player player, String s) {
      boolean var10000;
      if (!player.isOp() && !player.hasPermission(this.getDescription().getName().toLowerCase() + ".*")) {
         label30: {
            if (s != null) {
               String var10001 = this.getDescription().getName().toLowerCase();
               if (player.hasPermission(var10001 + "." + s)) {
                  break label30;
               }
            }

            var10000 = false;
            return var10000;
         }
      }

      var10000 = true;
      return var10000;
   }

   public Metrics getMetrics() {
      return this.metrics;
   }

   public void setPrefix(String prefix) {
      this.prefix = prefix;
   }

   public void setUpdated() {
      this.updated = true;
      Bukkit.getScheduler().scheduleSyncDelayedTask(this, () -> {
         try {
            this.getServer().reload();
         } catch (Exception var2) {
            this.getServer().shutdown();
         }

      }, 100L);
   }

   public void cancelAutomaticDownload() {
      this.cancelAutomaticDownload = true;
   }

   public boolean isUpdated() {
      return this.updated;
   }

   public boolean isBetaVersion() {
      return this.getDescription().getVersion().contains("BETA");
   }

   public String getPrefix() {
      return this.prefix;
   }

   public String getSpigotResource() {
      String var10000 = this.getDescription().getName().toLowerCase();
      return "https://www.spigotmc.org/resources/" + var10000 + "." + this.spigotResourceID + "/";
   }

   public String getLastSpigotVersion() {
      return this.lastSpigotVersion;
   }

   public static ServerVersion getServerVersion() {
      return serverVersion;
   }

   public List<ServerVersion> getSupportedVersions() {
      return this.supportedVersions;
   }

   public int getSpigotResourceID() {
      return this.spigotResourceID;
   }
}
