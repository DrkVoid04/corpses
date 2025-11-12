package dev.sergiferry.spigot.commands;

import dev.sergiferry.spigot.SpigotPlugin;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;

public abstract class CommandInstance implements CommandInterface, CommandExecutor {
   private SpigotPlugin plugin;
   private String commandLabel;

   public CommandInstance(SpigotPlugin plugin, String commandLabel) {
      this.plugin = plugin;
      this.commandLabel = commandLabel.toLowerCase();
      this.getCommand().setExecutor(this);
   }

   public String getCommandLabel() {
      return this.commandLabel;
   }

   public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
      if (this.isCommand(label)) {
         this.onExecute(sender, command, label, args);
      }

      return true;
   }

   public boolean isCommand(String s) {
      s = s.toLowerCase();
      if (!s.equals(this.commandLabel)) {
         String var10001 = this.getCommand().getPlugin().getName().toLowerCase();
         if (!s.equals(var10001 + ":" + this.commandLabel)) {
            Iterator var2 = this.getCommand().getAliases().iterator();

            String a;
            do {
               if (!var2.hasNext()) {
                  return false;
               }

               String aliases = (String)var2.next();
               a = aliases.toLowerCase();
               if (s.equals(a)) {
                  return true;
               }

               var10001 = this.getCommand().getPlugin().getName().toLowerCase();
            } while(!s.equals(var10001 + ":" + a));

            return true;
         }
      }

      return true;
   }

   public void setAliases(String... aliases) {
      this.getCommand().setAliases(Arrays.stream(aliases).toList());
   }

   public void setAliases(List<String> aliases) {
      this.getCommand().setAliases(aliases);
   }

   public PluginCommand getCommand() {
      return this.plugin.getCommand(this.getCommandLabel());
   }

   public SpigotPlugin getPlugin() {
      return this.plugin;
   }

   public CommandInstance setEmptyTabCompleter() {
      this.getCommand().setTabCompleter(new EmptyTabCompleter(this));
      return this;
   }

   public CommandInstance setTabCompleter(TabCompleter tabCompleter) {
      this.getCommand().setTabCompleter(tabCompleter);
      return this;
   }
}
