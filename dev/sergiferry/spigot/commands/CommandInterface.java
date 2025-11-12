package dev.sergiferry.spigot.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

interface CommandInterface {
   void onExecute(CommandSender var1, Command var2, String var3, String[] var4);
}
