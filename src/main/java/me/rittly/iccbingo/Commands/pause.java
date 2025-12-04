package me.rittly.iccbingo.Commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class pause implements CommandExecutor {

    public static boolean isPaused() {
        return paused;
    }

    public static boolean paused = false;
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        paused = !paused;
        if (paused)
        {
            for (Player p : Bukkit.getOnlinePlayers())
                p.showTitle(Title.title(Component.empty(), Component.text("PAUSED").color(NamedTextColor.RED).decorate(TextDecoration.BOLD)));
        }
        return true;
    }
}
