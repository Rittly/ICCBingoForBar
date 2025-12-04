package me.rittly.iccbingo;

import me.rittly.iccbingo.Player.GamePlayer;
import org.bukkit.Bukkit;
import org.bukkit.FireworkEffect;
import org.bukkit.Particle;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;

public class Fireworks {
    public static void spawnFirework(GamePlayer p)
    {
        Firework firework = (Firework) Bukkit.getWorld("world").spawnEntity(p.getPlayer().getLocation().add(0,2,0), EntityType.FIREWORK_ROCKET);

        FireworkMeta meta = firework.getFireworkMeta();
        meta.setPower(0);

        FireworkEffect effect = FireworkEffect.builder()
                .withColor(p.getTeam().getActualColor())
                .build();

        meta.addEffect(effect);
        firework.setFireworkMeta(meta);
        firework.detonate();
    }

    public static void spawnCoin(GamePlayer p)
    {
        Bukkit.getWorld("world").spawnParticle(Particle.END_ROD, p.getPlayer().getLocation().add(0,2,0), 75, 0.001, 0.001, 0.001, 0.2);
    }
}
