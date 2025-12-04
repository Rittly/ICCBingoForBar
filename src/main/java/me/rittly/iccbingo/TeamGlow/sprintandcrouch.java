package me.rittly.iccbingo.TeamGlow;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class sprintandcrouch implements Listener {

    @EventHandler
    public void crouch(PlayerToggleSneakEvent e)
    {

        glow(GamePlayer.getOrCreateDefault(e.getPlayer().getUniqueId()));
    }

    @EventHandler
    public void sprint(PlayerToggleSprintEvent e)
    {
        glow(GamePlayer.getOrCreateDefault(e.getPlayer().getUniqueId()));
    }

    public static void glow(GamePlayer p)
    {
        new BukkitRunnable(){
            @Override
            public void run() {
                if (GameTeam.hasPlayerOnAnyTeam(p))
                {
                    for (GamePlayer player : p.getTeam().getPlayers()) {
                        if (player != p)
                        {
                            glow.showGlow(player, p);
                        }
                    }
                }
            }
        }.runTaskLater(ICCBingo.getPlugin(), 2);
    }
}
