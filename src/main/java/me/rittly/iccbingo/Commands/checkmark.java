package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import me.rittly.iccbingo.bingoBoard.BoardIcon;
import me.rittly.iccbingo.bingoBoard.BoardManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class checkmark implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p)
        {
            if (command.getName().equalsIgnoreCase("checkmark"))
            {
                int x = Integer.parseInt(strings[0]);
                int y = Integer.parseInt(strings[1]);
                GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());

                gamePlayer.getTeam().getTasks()[x][y].setCompleted(true);
            }
            else
            {
                int x = Integer.parseInt(strings[0]);
                int y = Integer.parseInt(strings[1]);
                int teamsleft = Integer.parseInt(strings[2]);
                GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());

                for (GameTeam team: GameTeam.getTeams())
                {
                    BoardIcon icon = team.getTasks()[x][y];
                    if (icon != null)
                        icon.setTeamsLeft(teamsleft);
                }

                BoardManager.updateBoard();
            }
        }
        return true;
    }
}
