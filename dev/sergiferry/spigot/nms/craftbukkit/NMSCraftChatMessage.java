package dev.sergiferry.spigot.nms.craftbukkit;

import dev.sergiferry.spigot.nms.NMSUtils;
import java.lang.reflect.Method;
import net.minecraft.network.chat.IChatBaseComponent;

public class NMSCraftChatMessage {
   private static Class<?> craftChatMessageClass;
   private static Method fromStringOrNullMethod;

   protected static void load() throws ClassNotFoundException, NoSuchMethodException, NoSuchFieldException {
      craftChatMessageClass = NMSUtils.getCraftBukkitClass("util.CraftChatMessage");
      fromStringOrNullMethod = craftChatMessageClass.getDeclaredMethod("fromStringOrNull", String.class);
   }

   public static IChatBaseComponent fromString(String string) {
      try {
         return (IChatBaseComponent)fromStringOrNullMethod.invoke((Object)null, string);
      } catch (Exception var2) {
         throw new IllegalArgumentException("Error at NMSCraftChatMessage");
      }
   }
}
