package me.rittly.iccbingo.Listeners;

import me.rittly.iccbingo.ICCBingo;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public class BlocksToInventory implements Listener {

    FileConfiguration config = ICCBingo.getPlugin().getConfig();

    @EventHandler
    public void blockBreak(BlockBreakEvent e)
    {
        if (e.isDropItems() && !e.getBlock().getType().name().endsWith("_LOG"))
        {
            e.setDropItems(false);

            Block block = e.getBlock();
            Player player = e.getPlayer();

            ItemStack item = player.getInventory().getItemInMainHand();

            Collection<ItemStack> drops = block.getDrops(item);

            if (!drops.isEmpty())
            {
                for (ItemStack i : drops)
                {
                    dropItem(i, player);
                }
            }
            else if (block.getType() == Material.SNOW) {
                int layers = ((org.bukkit.block.data.type.Snow) block.getBlockData()).getLayers();
                int count = Math.max(1, layers);
                dropItem(new ItemStack(Material.SNOWBALL, count), player);
            }

            if (block.getState() instanceof InventoryHolder holder) {
                for (ItemStack i : holder.getInventory().getContents()) {
                    if (i != null && i.getType() != Material.AIR) {
                        dropItem(i.clone(), player);
                    }
                }
                holder.getInventory().clear();
            }
        }
    }

    public void dropItem(ItemStack drop, Player p)
    {
        if (drop == null) return;
        Item droppedItem = Bukkit.getWorld(config.getString("world")).dropItem(p.getLocation().add(0,0.4,0), drop);
        droppedItem.setPickupDelay(0);
    }

    @EventHandler
    public void treecapitator(BlockBreakEvent e)
    {
        if (e.getBlock().getType().name().endsWith("_LOG") || e.getBlock().getType().name().endsWith("_STEM"))
        {
            e.setDropItems(false);
            new Treecapitator(e.getBlock(), e.getPlayer());
        }
    }
}
