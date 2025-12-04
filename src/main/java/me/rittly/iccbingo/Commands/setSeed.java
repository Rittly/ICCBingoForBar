package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.ICCBingo;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.checkerframework.checker.units.qual.N;
import org.jetbrains.annotations.NotNull;

public class setSeed implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {

        if (commandSender instanceof Player p)
        {
            try {
                long seed = Long.parseLong(strings[0]);
                ICCBingo.getPlugin().getConfig().set("seed", seed);
                ICCBingo.getPlugin().saveConfig();

                p.sendMessage(Component.text("Seed set to: " + seed).color(NamedTextColor.GREEN));
                p.sendMessage(Component.text("restart for changes!").color(NamedTextColor.YELLOW));
            } catch (NumberFormatException e) {
                p.sendMessage(Component.text("Invalid seed. Must be a number.").color(NamedTextColor.RED));
            }
        }
        return true;
    }
}
