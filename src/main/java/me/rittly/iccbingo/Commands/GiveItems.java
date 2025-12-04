package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.Player.GamePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class GiveItems implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        GamePlayer p = GamePlayer.getOrCreateDefault(Bukkit.getPlayer(strings[0]).getUniqueId());

        if (p.getTeam() != null)
        {
            start.givePlayerArmor(p);
            start.givePlayerInventory(p);
        }
        return true;
    }
}
