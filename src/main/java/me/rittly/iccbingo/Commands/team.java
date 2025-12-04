package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class team implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (strings.length == 3)
        {
            Player p = Bukkit.getPlayer(strings[2]);
            GameTeam team = GameTeam.getFromContains(strings[1]);
            if (p != null)
            {
                GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());
                if (team != null)
                {
                    if (strings[0].equalsIgnoreCase("add"))
                    {
                        team.addPlayer(gamePlayer);
                    }
                    else if (strings[0].equalsIgnoreCase("remove"))
                    {
                        team.removePlayer(gamePlayer);
                    }
                    else if (commandSender instanceof Player p2)
                        p2.sendMessage(ChatColor.RED + "You need to enter valid arguments! ex: /team (add/remove) (playerName) (teamName)");
                }
                else if (commandSender instanceof Player p2)
                    p2.sendMessage(ChatColor.RED + "You need to enter a valid team!");
            }
            else if (commandSender instanceof Player p2)
                p2.sendMessage(ChatColor.RED + "You need to enter a valid player!");
        }
        return true;
    }
}
