package dev.sergiferry.spigot.updater;

import dev.sergiferry.spigot.SpigotPlugin;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.Scanner;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class UpdateChecker {
   private SpigotPlugin plugin;

   public UpdateChecker(SpigotPlugin plugin) {
      this.plugin = plugin;
   }

   public void getLatestVersion(Consumer<String> consumer) {
      Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
         try {
            InputStream inputStream = (new URL("https://api.spigotmc.org/legacy/update.php?resource=" + this.plugin.getSpigotResourceID())).openStream();
            Scanner scanner = new Scanner(inputStream);
            if (scanner.hasNext()) {
               consumer.accept(scanner.next());
            }
         } catch (IOException var4) {
            this.plugin.getServer().getConsoleSender().sendMessage("§cUnable to check for updates. Please visit " + this.plugin.getSpigotResource());
         }

      });
   }

   public void downloadLatestVersion() {
      Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
         try {
            BufferedInputStream in = new BufferedInputStream((new URL("https://api.spiget.org/v2/resources/" + this.plugin.getSpigotResourceID() + "/download")).openStream());
            Method getFileMethod = JavaPlugin.class.getDeclaredMethod("getFile");
            getFileMethod.setAccessible(true);
            File file = (File)getFileMethod.invoke(this.plugin);
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            int length = 2048;
            byte[] dataBuffer = new byte[length];

            int bytesRead;
            while((bytesRead = in.read(dataBuffer, 0, length)) != -1) {
               fileOutputStream.write(dataBuffer, 0, bytesRead);
            }

            this.plugin.getServer().getConsoleSender().sendMessage("§aThe latest update of " + this.plugin.getName() + " has been downloaded.");
            this.plugin.getServer().getConsoleSender().sendMessage("§7Restarting server in 5 seconds to apply changes...");
            this.plugin.setUpdated();
         } catch (Exception var8) {
            this.plugin.getServer().getConsoleSender().sendMessage("§cUnable to download latest update. Please visit " + this.plugin.getSpigotResource());
            var8.printStackTrace();
         }

      });
   }
}
