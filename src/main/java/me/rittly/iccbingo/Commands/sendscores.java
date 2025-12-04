package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class sendscores implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {

        if (commandSender instanceof Player p)
        {
            FileConfiguration config = ICCBingo.getPlugin().getConfig();
            String copy = "/update " + Math.round(GameTeam.getGameTeam("Red_Rabbits").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Orange_Ocelots").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Yellow_Yaks").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Lime_Llamas").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Green_Geckos").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Cyan_Coyotes").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Aqua_Axolotls").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Blue_Bats").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Purple_Pandas").getScore()) + " "
                    + Math.round(GameTeam.getGameTeam("Pink_Parrots").getScore()) + " ";
            for (GamePlayer player : GamePlayer.getPlayers())
            {
                if (GameTeam.hasPlayerOnAnyTeam(player))
                    copy += player.getPlayer().getName() + " " + Math.round(player.getScore()) + " ";
            }

            copy = copy.substring(0, copy.length()-1);

            Component text = Component.text("click me to copy").color(TextColor.color(0, 255, 131)).decorate(TextDecoration.BOLD).clickEvent(ClickEvent.copyToClipboard(copy)).hoverEvent(HoverEvent.showText(Component.text("click me no kissy no cap").color(NamedTextColor.GREEN)));

            p.sendMessage(text);
        }
        return true;
    }
}
