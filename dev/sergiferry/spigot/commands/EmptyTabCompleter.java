package dev.sergiferry.spigot.commands;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

class EmptyTabCompleter implements TabCompleter {
   private CommandInstance commandInstance;

   public EmptyTabCompleter(CommandInstance commandInstance) {
      this.commandInstance = commandInstance;
   }

   public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
      return !this.commandInstance.isCommand(label) ? null : new ArrayList();
   }

   public CommandInstance getCommandInstance() {
      return this.commandInstance;
   }
}
