package me.rittly.iccbingo.Listeners;

import me.rittly.iccbingo.Commands.start;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

public class PVP implements Listener {

    @EventHandler
    public void damage(EntityDamageEvent e)
    {
        if (!start.getGoing())
            e.setCancelled(true);
    }

    @EventHandler
    public void pvp(EntityDamageByEntityEvent e)
    {
        if (!start.getGoing()) {
            e.setCancelled(true);
        }
        else
        {
            if (e.getDamager() instanceof Player && e.getEntity() instanceof Player)
            {
                e.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFireworkDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Firework) {
            event.setCancelled(true);
        }
    }
}
