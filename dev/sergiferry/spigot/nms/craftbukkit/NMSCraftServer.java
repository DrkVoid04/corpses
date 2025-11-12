package dev.sergiferry.spigot.nms.craftbukkit;

import dev.sergiferry.spigot.nms.NMSUtils;
import java.lang.reflect.Method;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.Server;

public class NMSCraftServer {
   private static Class<?> craftServerClass;
   private static Method craftServerGetServer;

   protected static void load() throws ClassNotFoundException, NoSuchMethodException, NoSuchFieldException {
      craftServerClass = NMSUtils.getCraftBukkitClass("CraftServer");
      craftServerGetServer = craftServerClass.getMethod("getServer");
   }

   public static Class<?> getCraftServerClass() {
      return craftServerClass;
   }

   public static Method getCraftServerGetServer() {
      return craftServerGetServer;
   }

   public static MinecraftServer getMinecraftServer(Server server) {
      try {
         return (MinecraftServer)getCraftServerGetServer().invoke(getCraftServerClass().cast(server));
      } catch (Exception var2) {
         throw new IllegalArgumentException("Error at NMSCraftServer");
      }
   }

   public static MinecraftServer getMinecraftServer() {
      return getMinecraftServer(Bukkit.getServer());
   }
}
