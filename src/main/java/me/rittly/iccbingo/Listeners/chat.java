package me.rittly.iccbingo.Listeners;

import me.rittly.iccbingo.Player.GamePlayer;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChatEvent;

public class chat implements Listener {

    @EventHandler
    public void chatMessages(PlayerChatEvent e)
    {
        Player p = e.getPlayer();
        GamePlayer player = GamePlayer.getOrCreateDefault(p.getUniqueId());
        ChatColor color = ChatColor.WHITE;
        String icon = "";
        if (player.getTeam() != null)
        {
            color = player.getTeam().getChatColor();
            icon = player.getTeam().getIcon();
        }
        String message = e.getMessage();
        String customMessage = icon + color + " " + p.getName() + ChatColor.WHITE + ": " + message;
        e.setFormat(customMessage);
    }
}
