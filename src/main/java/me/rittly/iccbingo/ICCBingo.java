package me.rittly.iccbingo;

import me.rittly.iccbingo.Commands.*;
import me.rittly.iccbingo.Commands.args.teamArgs;
import me.rittly.iccbingo.Listeners.*;
import me.rittly.iccbingo.Player.GameTeam;
import me.rittly.iccbingo.TeamGlow.sprintandcrouch;
import me.rittly.iccbingo.bingoBoard.BoardManager;
import me.rittly.iccbingo.bingoBoard.EditBoard;
import me.rittly.iccbingo.bingoBoard.ItemManager;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.codehaus.plexus.util.FileUtils;

import java.io.*;
import java.util.Properties;
import java.util.logging.Level;

import static org.codehaus.plexus.util.FileUtils.deleteDirectory;

public final class ICCBingo extends JavaPlugin{

    static ICCBingo plugin;

    public static ICCBingo getPlugin() {
        return plugin;
    }

    @Override
    public void onEnable() {
        plugin = this;
        saveResource("checkmark.png", false);
        saveResource("board.yml",false);
        saveDefaultConfig();

        ItemManager.createBoard();

        getServer().getPluginManager().registerEvents(new PlayerJoin(), this);
        getServer().getPluginManager().registerEvents(new ItemManager(), this);
        getServer().getPluginManager().registerEvents(new BingoListener(), this);
        getServer().getPluginManager().registerEvents(new TeleportPearl(), this);
        getServer().getPluginManager().registerEvents(new BlocksToInventory(), this);
        getServer().getPluginManager().registerEvents(new PVP(), this);
        getServer().getPluginManager().registerEvents(new sprintandcrouch(), this);
        getServer().getPluginManager().registerEvents(new chat(), this);



        getCommand("setSeed").setExecutor(new setSeed());
        getCommand("checkmark").setExecutor(new checkmark());
        getCommand("percentcomplete").setExecutor(new checkmark());
        getCommand("editboard").setExecutor(new EditBoard());
        getCommand("team").setExecutor(new team());
        getCommand("team").setTabCompleter(new teamArgs());
        getCommand("start").setExecutor(new start());
        getCommand("setstartingcords").setExecutor(new setStartingCords());
        getCommand("readycheck").setExecutor(new ReadyCheck());
        getCommand("respondYesReadyCheck").setExecutor(new ReadyCheck());
        getCommand("respondNoReadyCheck").setExecutor(new ReadyCheck());
        getCommand("bingospawn").setExecutor(new Teleport());
        getCommand("bingoteleport").setExecutor(new Teleport());
        getCommand("skipintro").setExecutor(new skipintro());
        getCommand("skipgame").setExecutor(new skipintro());
        getCommand("setborderradius").setExecutor(new setStartingCords());
        getCommand("pause").setExecutor(new pause());
        getCommand("sendscores").setExecutor(new sendscores());
        getCommand("giveitems").setExecutor(new GiveItems());

        new BukkitRunnable(){
            @Override
            public void run() {
                Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
                for (Team t : scoreboard.getTeams())
                    t.unregister();

                new GameTeam("豈", "Red_Rabbits", NamedTextColor.RED, ChatColor.RED);
                new GameTeam("更", "Orange_Ocelots", NamedTextColor.GOLD, ChatColor.GOLD);
                new GameTeam("車", "Yellow_Yaks", NamedTextColor.YELLOW, ChatColor.YELLOW);
                new GameTeam("賈", "Lime_Llamas", NamedTextColor.GREEN, ChatColor.GREEN);
                new GameTeam("滑", "Green_Geckos", NamedTextColor.DARK_GREEN, ChatColor.DARK_GREEN);
                new GameTeam("串", "Cyan_Coyotes", NamedTextColor.DARK_AQUA, ChatColor.DARK_AQUA);
                new GameTeam("句", "Aqua_Axolotls", NamedTextColor.AQUA, ChatColor.AQUA);
                new GameTeam("龜", "Blue_Bats", NamedTextColor.BLUE, ChatColor.BLUE);
                new GameTeam("龜", "Purple_Pandas", NamedTextColor.DARK_PURPLE, ChatColor.DARK_PURPLE);
                new GameTeam("契", "Pink_Parrots", NamedTextColor.LIGHT_PURPLE, ChatColor.LIGHT_PURPLE);

                start.setStartingRoom();

                World world = Bukkit.getWorld(getConfig().getString("world", "world"));
                world.setGameRule(GameRule.KEEP_INVENTORY, true);
                world.setGameRule(GameRule.KEEP_INVENTORY, true);

                world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
                world.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
                world.setGameRule(GameRule.DO_PATROL_SPAWNING, false);
                world.setGameRule(GameRule.DO_TRADER_SPAWNING, false);
                world.setGameRule(GameRule.DO_INSOMNIA, false);
                world.setGameRule(GameRule.DO_FIRE_TICK, false);
                world.setGameRule(GameRule.DO_VINES_SPREAD, false);
                world.setGameRule(GameRule.SEND_COMMAND_FEEDBACK, false);
                //NoxesiumUtils.getServerRules().getShowMapInUi().component2().invoke(0);
            }
        }.runTaskLater(this, 5);

    }

    @Override
    public void onDisable() {
        // 1) Unload worlds (if possible)
        // Main world
        String worldName = getConfig().getString("world", "world");
        long worldSeed = getConfig().getLong("seed", 0);

        World world = Bukkit.getWorld(worldName);
        if (world != null) {
            boolean unloaded = Bukkit.getServer().unloadWorld(world, false);
            getLogger().info("Unloaded world '" + worldName + "': " + unloaded);
        }
        // Nether world (usually named <worldName>_nether)
        World nether = Bukkit.getWorld(worldName + "_nether");
        if (nether != null) {
            boolean unloadedNether = Bukkit.getServer().unloadWorld(nether, false);
            getLogger().info("Unloaded nether: " + unloadedNether);
        }
        // End world (usually named <worldName>_the_end)
        World end = Bukkit.getWorld(worldName + "_the_end");
        if (end != null) {
            boolean unloadedEnd = Bukkit.getServer().unloadWorld(end, false);
            getLogger().info("Unloaded end: " + unloadedEnd);
        }

        // 2) Delete world directories
        File baseDir = getServer().getWorldContainer(); // server root folder
        deleteWorldFolder(new File(baseDir, worldName));
        deleteWorldFolder(new File(baseDir, worldName + "_nether"));
        deleteWorldFolder(new File(baseDir, worldName + "_the_end"));

        // 3) Ensure minimal folders exist to avoid save errors
        // (especially playerdata so Paper can save data without error:contentReference[oaicite:7]{index=7})
        createFolder(new File(baseDir, worldName + "/playerdata"));
        createFolder(new File(baseDir, worldName + "/region"));

        // 4) Update server.properties to preserve the seed for next generation:contentReference[oaicite:8]{index=8}
        try {
            File propsFile = new File(baseDir, "server.properties");
            Properties props = new Properties();
            try (FileReader reader = new FileReader(propsFile)) {
                props.load(reader);
            }
            props.setProperty("level-name", worldName); // ensure world name is correct
            props.setProperty("level-seed", Long.toString(worldSeed));
            try (FileWriter writer = new FileWriter(propsFile)) {
                props.store(writer, null);
            }
            getLogger().info("Updated server.properties with level-seed=" + worldSeed);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Failed to update server.properties", e);
        }
    }

    /**
     * Recursively deletes a directory and its contents.
     */
    private void deleteWorldFolder(File folder) {
        if (!folder.exists()) return;
        // Attempt to delete every file and subfolder
        for (File file : folder.listFiles()) {
            if (file.isDirectory()) {
                deleteWorldFolder(file);
            } else {
                file.deleteOnExit();
            }
        }
        // Now delete the directory itself
        folder.deleteOnExit();
    }

    /**
     * Creates a folder if it does not already exist.
     */
    private void createFolder(File folder) {
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }



    public static String getCoin() {return "烙";}
}
