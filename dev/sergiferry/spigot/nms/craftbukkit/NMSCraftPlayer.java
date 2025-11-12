package dev.sergiferry.spigot.nms.craftbukkit;

import dev.sergiferry.spigot.SpigotPlugin;
import dev.sergiferry.spigot.nms.NMSUtils;
import dev.sergiferry.spigot.server.ServerVersion;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.EntityPlayer;
import net.minecraft.server.network.PlayerConnection;
import org.bukkit.entity.Player;

public class NMSCraftPlayer {
   private static Class<?> craftPlayerClass;
   private static Method craftPlayerGetHandle;
   private static Field playerConnectionField;
   private static Method sendPacketMethod;

   protected static void load() throws ClassNotFoundException, NoSuchMethodException, NoSuchFieldException {
      craftPlayerClass = NMSUtils.getCraftBukkitClass("entity.CraftPlayer");
      craftPlayerGetHandle = craftPlayerClass.getMethod("getHandle");
      if (SpigotPlugin.getServerVersion().isOlderThanOrEqual(ServerVersion.VERSION_1_19_4)) {
         playerConnectionField = craftPlayerGetHandle.getReturnType().getField("b");
      } else {
         playerConnectionField = craftPlayerGetHandle.getReturnType().getField("c");
      }

      if (SpigotPlugin.getServerVersion().isOlderThanOrEqual(ServerVersion.VERSION_1_17_1)) {
         sendPacketMethod = playerConnectionField.getType().getMethod("sendPacket", Packet.class);
      } else {
         sendPacketMethod = playerConnectionField.getType().getMethod("a", Packet.class);
      }

   }

   public static PlayerConnection getPlayerConnection(Player player) {
      try {
         return (PlayerConnection)getPlayerConnectionField().get(getEntityPlayer(player));
      } catch (Exception var2) {
         throw new IllegalArgumentException("Error at NMSCraftPlayer");
      }
   }

   public static EntityPlayer getEntityPlayer(Player player) {
      try {
         return (EntityPlayer)getCraftPlayerGetHandle().invoke(getCraftPlayerClass().cast(player));
      } catch (Exception var2) {
         throw new IllegalArgumentException("Error at NMSCraftPlayer");
      }
   }

   public static void sendPacket(Player player, Packet packet) {
      sendPacket(getPlayerConnection(player), packet);
   }

   public static void sendPacket(PlayerConnection playerConnection, Packet packet) {
      try {
         sendPacketMethod.invoke(playerConnection, packet);
      } catch (Exception var3) {
         var3.printStackTrace();
      }

   }

   public static Class<?> getCraftPlayerClass() {
      return craftPlayerClass;
   }

   public static Method getCraftPlayerGetHandle() {
      return craftPlayerGetHandle;
   }

   public static Field getPlayerConnectionField() {
      return playerConnectionField;
   }

   public static Method getSendPacketMethod() {
      return sendPacketMethod;
   }
}
