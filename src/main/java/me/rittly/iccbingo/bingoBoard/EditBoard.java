package me.rittly.iccbingo.bingoBoard;

import me.rittly.iccbingo.Player.GamePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class EditBoard implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p)
        {
            ItemManager.openPlayer(GamePlayer.getOrCreateDefault(p.getUniqueId()));
        }
        return true;
    }
}
