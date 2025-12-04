package me.rittly.iccbingo.Listeners;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class Treecapitator {

    Block OGblock;
    Material material;
    int count = 0;
    FileConfiguration config = ICCBingo.getPlugin().getConfig();
    World world = Bukkit.getWorld(config.getString("world"));

    public Treecapitator(Block block, Player p)
    {
        OGblock = block;
        this.material = block.getType();

        lookForMore(block);

        if (count != 1)
            count--;
        //p.getInventory().addItem(new ItemStack(material, count));
        Item log = world.dropItem(p.getLocation().add(0,0.4,0), new ItemStack(material, count));
        log.setPickupDelay(0);
    }

    public void lookForMore(Block block)
    {
        count++;
        int blockx = block.getX();
        int blocky = block.getY();
        int blockz = block.getZ();

        for (int x = blockx-1; x <= blockx+1; x++)
        {
            for (int y = blocky-1; y <= blocky+1; y++)
            {
                for (int z = blockz-1; z <= blockz+1; z++)
                {
                    if (blockx == x && blocky == y && blockz == z) continue;

                    Block newBlock = world.getBlockAt(x,y,z);
                    if (newBlock.getType() == material)
                    {
                        newBlock.setType(Material.AIR);
                        lookForMore(newBlock);
                    }
                }
            }
        }
    }
}
