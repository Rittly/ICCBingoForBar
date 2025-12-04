package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.ICCBingo;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class setStartingCords implements CommandExecutor {

    public static FileConfiguration config = ICCBingo.getPlugin().getConfig();

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        if (commandSender instanceof Player p)
        {
            if (command.getName().equalsIgnoreCase("setstartingcords")) {
                Location location = p.getLocation();
                config.set("startingCords", List.of(location.getX(), location.getY(), location.getZ()));
                config.set("world", p.getWorld().getName());
                ICCBingo.getPlugin().saveConfig();
                p.sendMessage(Component.text("Successfully set the starting cords!").color(NamedTextColor.GREEN));
            }
            else
            {
                config.set("borderRadius", Integer.parseInt(strings[0]));
                ICCBingo.getPlugin().saveConfig();
                p.sendMessage(Component.text("Successfully set border radius!").color(NamedTextColor.GREEN));
            }
        }
        return true;
    }

    public static Location convertCords()
    {
        List<Double> list = config.getDoubleList("startingCords");
        World world = Bukkit.getWorld(config.getString("world"));
        if (list.isEmpty())
            return new Location(world, 0, 0, 0);
        return new Location(world, list.get(0), list.get(1), list.get(2));
    }
}
