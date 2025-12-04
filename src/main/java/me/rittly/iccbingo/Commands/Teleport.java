package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

public class Teleport implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p)
        {
            GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());
            if (gamePlayer.getTeleportCooldown() != 0)
            {
                p.sendMessage(Component.text("(").color(NamedTextColor.RED).append(Component.text("\uF91D").color(NamedTextColor.WHITE)).append(Component.text(") Teleport cooldown: ").color(NamedTextColor.RED)).append(Component.text(gamePlayer.getTeleportCooldown()).color(TextColor.color(255, 200, 200))));
            }
            else if (command.getName().equalsIgnoreCase("bingospawn"))
            {
                p.teleport(setStartingCords.convertCords());
                setCooldown(GamePlayer.getOrCreateDefault(p.getUniqueId()));
                p.sendMessage(Component.text("Teleported to Spawn").color(NamedTextColor.YELLOW));
            }
            else
            {
                if (strings.length == 1)
                {
                    Player teleport = Bukkit.getPlayer(strings[0]);
                    GamePlayer teleportGameplayer = GamePlayer.getOrCreateDefault(teleport.getUniqueId());

                    if (teleportGameplayer.getTeam() == gamePlayer.getTeam()) {
                        p.teleport(teleport);
                        setCooldown(gamePlayer);
                        p.sendMessage(Component.text("Teleported to ").color(NamedTextColor.YELLOW).append(teleportGameplayer.toComponent()));
                    }
                }
            }
        }
        return true;
    }

    public static void setCooldown(GamePlayer p)
    {
        p.setTeleportCooldown(30);
        new BukkitRunnable(){
            @Override
            public void run() {
                p.setTeleportCooldown(p.getTeleportCooldown()-1);
                if (p.getTeleportCooldown() == 0)
                {
                    cancel();
                }
            }
        }.runTaskTimer(ICCBingo.getPlugin(), 20, 20);
    }
}
