package me.rittly.iccbingo.Listeners;

import me.rittly.iccbingo.Commands.setStartingCords;
import me.rittly.iccbingo.Commands.start;
import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;

public class PlayerJoin implements Listener {

    @EventHandler
    public void playerJoin(PlayerJoinEvent e)
    {
        Player p = e.getPlayer();
        UUID uuid = p.getUniqueId();

        GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(uuid);
        gamePlayer.setPlayer(p);
        p.setScoreboard(gamePlayer.getScoreboard().getScoreboard());
        p.showBossBar(gamePlayer.getScoreboard().getBossBar());
        FileConfiguration config = ICCBingo.getPlugin().getConfig();

        ArrayList<String> teams = new ArrayList<>(Arrays.asList("red", "orange", "yellow", "lime", "green", "cyan", "aqua", "blue", "purple", "pink"));
        for (String i : teams)
        {
            if (config.getStringList( i+ "-team-members").contains(p.getName())) {
                GameTeam.getFromContains(i).addPlayer(gamePlayer);
            }
        }

        givePotions(e.getPlayer());

        Location location = setStartingCords.convertCords();
        if (!start.getGoing()) {
            p.setGameMode(GameMode.ADVENTURE);
            p.teleport(location);
            p.getInventory().clear();
            if (gamePlayer.getTeam() != null)
                start.givePlayerInventory(gamePlayer);
                start.givePlayerArmor(gamePlayer);
        }
        else
        {
            if (gamePlayer.getTeam() == null)
                p.setGameMode(GameMode.SPECTATOR);
            else
                p.setGameMode(GameMode.SURVIVAL);
        }
    }

    @EventHandler
    public void playerRespawn(PlayerRespawnEvent e)
    {
        new BukkitRunnable(){
            @Override
            public void run() {
                Location location = setStartingCords.convertCords();
                e.getPlayer().teleport(location);
                givePotions(e.getPlayer());
            }
        }.runTaskLater(ICCBingo.getPlugin(), 2);
    }

    public void givePotions(Player p)
    {
        p.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 1, false, false));
        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 1, false, false));
    }

    @EventHandler
    public void onAdvancement(PlayerAdvancementDoneEvent e) {
            e.message(null);
    }
}
