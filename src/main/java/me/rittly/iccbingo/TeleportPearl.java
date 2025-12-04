package me.rittly.iccbingo;

import me.rittly.iccbingo.Player.GamePlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.checkerframework.checker.units.qual.N;

import java.awt.*;
import java.util.List;

public class TeleportPearl implements Listener {

    static ItemStack pearl = new ItemStack(Material.ENDER_PEARL);

    public static void getPlayerPearl(GamePlayer p)
    {
        pearl.editMeta(m -> {
            m.displayName(Component.text("Teleportation Pearl").color(NamedTextColor.AQUA));
            m.lore(List.of(Component.text("Click the pearl to teleport").color(NamedTextColor.GRAY), Component.text("to your teammates.").color(NamedTextColor.GRAY)));
        });

        p.getPlayer().getInventory().setItem(7, pearl);
    }

    @EventHandler
    public void enderPearlUse(PlayerInteractEvent e)
    {
        ItemStack item = e.getItem();
        if (!e.getAction().isRightClick() || item == null || item.getType() != Material.ENDER_PEARL || !PlainTextComponentSerializer.plainText().serialize(item.displayName()).equalsIgnoreCase("[Teleportation Pearl]")) return;

        e.setCancelled(true);

        Player p = e.getPlayer();
        GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());

        if (gamePlayer.getTeleportCooldown() != 0)
        {
            p.sendMessage(Component.text("(").color(NamedTextColor.RED).append(Component.text("\uF91D").color(NamedTextColor.WHITE)).append(Component.text(") Teleport cooldown: ").color(NamedTextColor.RED)).append(Component.text(gamePlayer.getTeleportCooldown()).color(TextColor.color(255, 200, 200))));
            return;
        }

        TextComponent message = Component.text("--------------------------------------\n").decorate(TextDecoration.STRIKETHROUGH).color(TextColor.color(114, 226, 113))
                        .append(Component.text("[").color(NamedTextColor.AQUA).decoration(TextDecoration.STRIKETHROUGH, false).append(Component.text("\uE007").color(NamedTextColor.WHITE)).append(Component.text("] Click below to teleport!\n\n").color(NamedTextColor.AQUA)));

        for (GamePlayer player : gamePlayer.getTeam().getPlayers())
        {
            if (player == gamePlayer) continue;

            message = message.append(player.toComponent().append(Component.text("\n")).decoration(TextDecoration.STRIKETHROUGH, false).clickEvent(ClickEvent.runCommand("/bingoteleport " + player.getPlayer().getName())));
        }

        message = message.append(Component.text("\n[Teleport to Spawn]").color(NamedTextColor.YELLOW).decoration(TextDecoration.STRIKETHROUGH, false).clickEvent(ClickEvent.runCommand("/bingospawn")))
                .append(Component.text("\n\n--------------------------------------").decorate(TextDecoration.STRIKETHROUGH).color(TextColor.color(114, 226, 113)));

        p.sendMessage(message);
    }

    @EventHandler
    public void dropItem(PlayerDropItemEvent e)
    {
        ItemStack item = e.getItemDrop().getItemStack();
        Material material = item.getType();
        if ((material == Material.ENDER_PEARL && PlainTextComponentSerializer.plainText().serialize(item.displayName()).equalsIgnoreCase("[Teleportation Pearl]")) || material == Material.NETHERITE_SWORD || material == Material.NETHERITE_PICKAXE || material == Material.NETHERITE_AXE || material == Material.NETHERITE_SHOVEL ||
                material == Material.LEATHER_HELMET || material == Material.ELYTRA || material == Material.LEATHER_LEGGINGS || material == Material.LEATHER_BOOTS || (material == Material.FILLED_MAP && PlainTextComponentSerializer.plainText().serialize(item.displayName()).equalsIgnoreCase("[Bingo Card]")))
            e.setCancelled(true);
    }

/*    @EventHandler
    public void armorChange(InventoryClickEvent e)
    {
        if (e.getSlotType() == InventoryType.SlotType.ARMOR)
        {
            e.setCancelled(true);
        }
    }*/

    @EventHandler
    public void saturation(FoodLevelChangeEvent e)
    {
        e.setFoodLevel(20);
        e.setCancelled(true);
    }
}
