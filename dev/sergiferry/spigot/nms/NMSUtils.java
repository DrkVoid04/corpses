package dev.sergiferry.spigot.nms;

import dev.sergiferry.spigot.SpigotPlugin;
import dev.sergiferry.spigot.nms.craftbukkit.NMSCraftChatMessage;
import dev.sergiferry.spigot.nms.craftbukkit.NMSCraftPlayer;
import dev.sergiferry.spigot.nms.craftbukkit.NMSCraftServer;
import dev.sergiferry.spigot.nms.craftbukkit.NMSCraftWorld;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.NoSuchElementException;
import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;

public class NMSUtils {
   private static NMSVersion version;

   public static void load(SpigotPlugin spigotPlugin) {
      String packageName = Bukkit.getServer().getClass().getPackage().getName().replace(".", ",").split(",")[3];

      try {
         version = NMSVersion.getVersion(packageName);
      } catch (NoSuchElementException var3) {
         throw new IllegalStateException("This NMS version (" + packageName + ") is not supported.");
      }

      ConsoleCommandSender var10000 = Bukkit.getConsoleSender();
      String var10001 = spigotPlugin.getPrefix();
      var10000.sendMessage(var10001 + "Detected NMS version: §e" + version);
      loadNMS(NMSCraftPlayer.class);
      loadNMS(NMSCraftWorld.class);
      loadNMS(NMSCraftServer.class);
      loadNMS(NMSCraftChatMessage.class);
   }

   public static Class<?> getCraftBukkitClass(String nmsClassString) throws ClassNotFoundException {
      return getNMSClass("org.bukkit.craftbukkit", nmsClassString);
   }

   public static Class<?> getMinecraftClass(String nmsClassString) throws ClassNotFoundException {
      return Class.forName("net.minecraft." + nmsClassString);
   }

   public static Class<?> getClass(String nmsClassString) throws ClassNotFoundException {
      return Class.forName(nmsClassString);
   }

   public static Class<?> getNMSClass(String prefix, String nmsClassString) throws ClassNotFoundException {
      String name = prefix + "." + version + "." + nmsClassString;
      return Class.forName(name);
   }

   public static void loadNMS(Class<?> c) {
      try {
         Method method = c.getDeclaredMethod("load", (Class[])null);
         method.setAccessible(true);
         method.invoke((Object)null);
      } catch (Exception var2) {
         var2.printStackTrace();
         throw new IllegalStateException("Error loading NMS " + c.getName());
      }
   }

   public static NMSVersion getNMSVersion() {
      return version;
   }

   public static Object getValue(Object instance, String name) {
      return getValue(instance, name, false);
   }

   public static Object getValue(Object instance, String name, boolean printError) {
      Object result = null;

      try {
         Field field = instance.getClass().getDeclaredField(name);
         field.setAccessible(true);
         result = field.get(instance);
         field.setAccessible(false);
      } catch (Exception var5) {
         if (printError) {
            var5.printStackTrace();
         }
      }

      return result;
   }

   public static void setValue(Object instance, String name, Object value) {
      setValue(instance, name, value, false);
   }

   public static void setValue(Object obj, String name, Object value, boolean printError) {
      try {
         Field field = obj.getClass().getDeclaredField(name);
         field.setAccessible(true);
         field.set(obj, value);
      } catch (Exception var5) {
         if (printError) {
            var5.printStackTrace();
         }
      }

   }
}
