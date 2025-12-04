package me.rittly.iccbingo.Commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class skipintro implements CommandExecutor {

    public static boolean skip = false;
    public static boolean skipGame = false;

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (command.getName().equalsIgnoreCase("skipintro"))
            skip = true;
        else
            skipGame = true;
        return true;
    }
}
