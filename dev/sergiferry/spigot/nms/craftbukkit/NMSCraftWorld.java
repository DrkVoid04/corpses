package dev.sergiferry.spigot.nms.craftbukkit;

import dev.sergiferry.spigot.nms.NMSUtils;
import java.lang.reflect.Method;
import net.minecraft.server.level.WorldServer;
import org.bukkit.World;

public class NMSCraftWorld {
   private static Class<?> craftWorldClass;
   private static Method craftWorldGetHandle;

   protected static void load() throws ClassNotFoundException, NoSuchMethodException, NoSuchFieldException {
      craftWorldClass = NMSUtils.getCraftBukkitClass("CraftWorld");
      craftWorldGetHandle = craftWorldClass.getMethod("getHandle");
   }

   public static WorldServer getWorldServer(World world) {
      try {
         return (WorldServer)getCraftWorldGetHandle().invoke(getCraftWorldClass().cast(world));
      } catch (Exception var2) {
         throw new IllegalArgumentException("Error at NMSCraftWorld");
      }
   }

   public static Class<?> getCraftWorldClass() {
      return craftWorldClass;
   }

   public static Method getCraftWorldGetHandle() {
      return craftWorldGetHandle;
   }
}
