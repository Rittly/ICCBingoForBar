package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameScoreboard;
import me.rittly.iccbingo.Player.GameTeam;
import me.rittly.iccbingo.TeleportPearl;
import me.rittly.iccbingo.bingoBoard.BoardManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.stream.Collectors;

public class start implements CommandExecutor {
    public static Boolean getGoing() {
        return going;
    }

    static Boolean going = false;
    static FileConfiguration config = ICCBingo.getPlugin().getConfig();
    static ArrayList<Block> barriers = new ArrayList<>();

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {


        ReadyCheck.runReadyCheck();

        new BukkitRunnable()
        {
            @Override
            public void run() {
                if (ReadyCheck.ready)
                {
                    ReadyCheck.ready = false;
                    startGame();
                }
            }
        }.runTaskTimer(ICCBingo.getPlugin(),0,5);
        return true;
    }

    public static void startGame()
    {
        Location location = setStartingCords.convertCords();
        GamePlayer.getPlayers().forEach(p -> {
            Player player = p.getPlayer();
            player.teleport(location);
            player.setGameMode(GameMode.ADVENTURE);
            player.sendMessage(Component.text("[").color(NamedTextColor.AQUA).append(Component.text("\uE007").color(NamedTextColor.WHITE)).append(Component.text("] Stand by for the game to begin...")));
        });

        final int[] timer = new int[]{55};
        GameScoreboard.updateBossBars(timer[0], "gamestarting");

        going = true;

        new BukkitRunnable(){
            @Override
            public void run() {

                if (!pause.isPaused())
                {
                    if (timer[0] == 0) {
                        gameRunning();
                        cancel();
                    }
                    else if (skipintro.skip)
                    {
                        skipintro.skip = false;
                        timer[0] = 11;
                    }

                    GameScoreboard.updateBossBars(timer[0]);

                    if (timer[0] <= 10 && timer[0] != 0)
                    {
                        NamedTextColor color = NamedTextColor.WHITE;
                        if (timer[0] == 3) {
                            color = NamedTextColor.RED;
                            for (GamePlayer p : GamePlayer.getPlayers())
                                p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.countdown.123", 1, 1);
                        }
                        else if (timer[0] == 2) {
                            color = NamedTextColor.YELLOW;
                            for (GamePlayer p : GamePlayer.getPlayers())
                                p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.countdown.123", 1, 1);
                        }
                        else if (timer[0] == 1) {
                            color = NamedTextColor.GREEN;
                            for (GamePlayer p : GamePlayer.getPlayers())
                                p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.countdown.123", 1, 1);
                        }
                        else if (timer[0] == 10)
                        {
                            for (GamePlayer p : GamePlayer.getPlayers())
                                p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:music.global.gameintro", 1, 1);
                        }

                        for (GamePlayer p : GamePlayer.getPlayers())
                            p.getPlayer().showTitle(Title.title(Component.text("Starting in").color(NamedTextColor.AQUA), Component.text("►" + timer[0] + "◄").color(color), Title.Times.times(Duration.ofSeconds(0), Duration.ofMillis(1100), Duration.ofSeconds(0))));
                    }

                    timer[0]--;
                }
            }
        }.runTaskTimer(ICCBingo.getPlugin(), 0, 20);
    }

    public static void gameRunning()
    {

        FileConfiguration config = ICCBingo.getPlugin().getConfig();
        for (GamePlayer p : GamePlayer.getPlayers()) {
            p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.countdown.go", 1, 1);
            p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:music.global.bingo_but_fast", 1, 1);
        }
        World world = Bukkit.getWorld(config.getString("world", "world"));
        world.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);

        for (Block b : barriers)
            b.setType(Material.AIR);

        for (GamePlayer p : GamePlayer.getPlayers())
        {
            if (p.getTeam() != null)
                p.getPlayer().setGameMode(GameMode.SURVIVAL);
        }

        final int[] timer = new int[]{600};
        GameScoreboard.updateBossBars(timer[0], "timer");

        new BukkitRunnable(){
            @Override
            public void run() {

                if (timer[0] == 0) {
                    gameEnd();
                    cancel();
                }
                else if (skipintro.skipGame)
                {
                    skipintro.skipGame = false;
                    timer[0] = 30;
                }

                if (timer[0] == 27)
                {
                    for (GamePlayer p : GamePlayer.getPlayers()) {
                        p.getPlayer().stopAllSounds();
                        p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:music.global.overtime_intro_music", SoundCategory.VOICE,1, 1);
                    }
                }
                else if (timer[0] == 24)
                {
                    for (GamePlayer p : GamePlayer.getPlayers())
                        p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:music.global.overtime_loop_music", SoundCategory.VOICE ,1, 1);
                }

                if (timer[0] != 600  && timer[0] % 15 == 0)
                {
                    for (GamePlayer p : GamePlayer.getPlayers())
                        p.getPlayer().getInventory().addItem(getRockets(1));
                }

                GameScoreboard.updateBossBars(timer[0]);

                timer[0]--;
            }
        }.runTaskTimer(ICCBingo.getPlugin(), 0, 20);
    }

    public static void gameEnd()
    {
        final int[] timer = new int[]{55};
        GameScoreboard.updateBossBars(timer[0], "backtohub");

        going = false;


        for (GamePlayer p : GamePlayer.getPlayers())
        {
            if (p.getPlayer().getGameMode() == GameMode.SURVIVAL)
                p.getPlayer().setGameMode(GameMode.ADVENTURE);
            p.getPlayer().stopAllSounds();
            p.getPlayer().showTitle(Title.title(Component.text("Game Over!").color(NamedTextColor.RED).decorate(TextDecoration.BOLD), Component.empty(), Title.Times.times(Duration.ofSeconds(0), Duration.ofSeconds(3), Duration.ofSeconds(1))));
            p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.timer.round_end", SoundCategory.VOICE, 1, 1);
            p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:music.global.gameendmusic", SoundCategory.VOICE, 1, 1);
        }

        new BukkitRunnable(){
            @Override
            public void run() {

                if (timer[0] == 0) {
                    cancel();
                }
                else if (timer[0] == 50)
                    gameResults();

                GameScoreboard.updateBossBars(timer[0]);


                timer[0]--;
            }
        }.runTaskTimer(ICCBingo.getPlugin(), 0, 20);
    }

    public static void setStartingRoom()
    {
        Location location = setStartingCords.convertCords();

        World world = Bukkit.getWorld(config.getString("world"));

        int blockX = location.getBlockX();
        int blockY = location.getBlockY();
        int blockZ = location.getBlockZ();

        for (int x = blockX-15; x <= blockX+15; x++)
        {
            for (int z = blockZ-15; z <= blockZ+15; z++)
            {
                world.setType(x,blockY-1,z, Material.BEDROCK);
                world.setType(x, blockY+10,z, Material.BARRIER);
                barriers.add(world.getBlockAt(x,blockY+10,z));
                if (x == blockX-15 || x == blockX+15 || z == blockZ-15 || z == blockZ+15)
                {
                    int newx = x;
                    int newz = z;

                    if (x == blockX-15) newx = x-1;
                    else if (x == blockX+15) newx = x+1;
                    else if (z == blockZ-15) newz = z-1;
                    else if (z == blockZ+15) newz = z+1;

                    for (int y = blockY; y <= blockY+10; y++)
                    {
                        world.setType(newx,y,newz, Material.BARRIER);
                        barriers.add(world.getBlockAt(newx,y,newz));
                        boolean b = x == blockX + 15 || x == blockX - 15;
                        if (b && z == blockZ-15)
                        {
                            world.setType(x,y,z-1, Material.BARRIER);
                            barriers.add(world.getBlockAt(x,y,z-1));
                        }
                        else if (b && z == blockZ+15)
                        {
                            world.setType(x,y,z+1, Material.BARRIER);
                            barriers.add(world.getBlockAt(x,y,z+1));
                        }
                    }
                }
            }
        }

        WorldBorder border = world.getWorldBorder();
        border.setCenter(location);
        border.setSize(config.getInt("borderRadius") * 2);

    }

    public static void givePlayerInventory(GamePlayer player)
    {
        Player p = player.getPlayer();

        ItemStack pic = new ItemStack(Material.NETHERITE_PICKAXE);
        pic.editMeta(m-> {
            m.addEnchant(Enchantment.EFFICIENCY, 4, true);
            m.setUnbreakable(true);
        });

        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD);
        sword.editMeta(m-> {
            m.addEnchant(Enchantment.SHARPNESS, 3, true);
            m.setUnbreakable(true);
        });

        ItemStack axe = new ItemStack(Material.NETHERITE_AXE);
        axe.editMeta(m-> {
            m.addEnchant(Enchantment.EFFICIENCY, 4, true);
            m.setUnbreakable(true);
        });

        ItemStack shovel = new ItemStack(Material.NETHERITE_SHOVEL);
        shovel.editMeta(m-> {
            m.addEnchant(Enchantment.EFFICIENCY, 4, true);
            m.setUnbreakable(true);
        });


        ItemStack rockets = getRockets(2);

        p.getInventory().setItem(0, pic);
        p.getInventory().setItem(1, sword);
        p.getInventory().setItem(2, axe);
        p.getInventory().setItem(3, shovel);
        p.getInventory().setItem(4, rockets);


        TeleportPearl.getPlayerPearl(player);
        BoardManager.giveMap(player);
    }

    public static void givePlayerArmor(GamePlayer player)
    {
        Color color = Color.WHITE;
        GameTeam team = player.getTeam();
        if (team != null)
            color = team.getActualColor();

        ItemStack helmet = new ItemStack(Material.LEATHER_HELMET);
        LeatherArmorMeta helmetMeta = (LeatherArmorMeta) helmet.getItemMeta();
        helmetMeta.setColor(color);
        helmetMeta.addEnchant(Enchantment.PROTECTION, 3, true);
        helmetMeta.setUnbreakable(true);
        helmet.setItemMeta(helmetMeta);

        ItemStack elytra = new ItemStack(Material.ELYTRA);
        elytra.editMeta(m-> {
            m.addEnchant(Enchantment.PROTECTION, 3, true);
            m.setUnbreakable(true);
        });

        ItemStack leggings = new ItemStack(Material.LEATHER_LEGGINGS);
        LeatherArmorMeta leggingsMeta = (LeatherArmorMeta) leggings.getItemMeta();
        leggingsMeta.setColor(color);
        leggingsMeta.addEnchant(Enchantment.PROTECTION, 3, true);
        leggingsMeta.setUnbreakable(true);
        leggings.setItemMeta(leggingsMeta);

        ItemStack boots = new ItemStack(Material.LEATHER_BOOTS);
        LeatherArmorMeta bootsMeta = (LeatherArmorMeta) boots.getItemMeta();
        bootsMeta.setColor(color);
        bootsMeta.addEnchant(Enchantment.PROTECTION, 3, true);
        bootsMeta.addEnchant(Enchantment.FEATHER_FALLING, 3, true);
        bootsMeta.addEnchant(Enchantment.DEPTH_STRIDER, 3, true);
        bootsMeta.setUnbreakable(true);
        boots.setItemMeta(bootsMeta);

        Player p = player.getPlayer();

        p.getInventory().setHelmet(helmet);
        p.getInventory().setChestplate(elytra);
        p.getInventory().setLeggings(leggings);
        p.getInventory().setBoots(boots);
    }

    public static ItemStack getRockets(int amount)
    {
        ItemStack rockets = new ItemStack(Material.FIREWORK_ROCKET, amount);
        FireworkMeta rocketMeta = (FireworkMeta) rockets.getItemMeta();
        rocketMeta.setPower(1);
        rockets.setItemMeta(rocketMeta);
        return rockets;
    }

    public static void gameResults()
    {
        String space = "､､";
        String coin = ICCBingo.getCoin();
        Bukkit.broadcast(Component.text("\nEach team scored this game:").color(NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true)); //50
        ArrayList<GameTeam> sorted = GameScoreboard.sortScoreboard();

        new BukkitRunnable(){
            @Override
            public void run() {
                for (int i = 1; i <= sorted.size(); i++)
                {
                    GameTeam team = sorted.get(i-1);
                    if (i < 10)
                        Bukkit.broadcast(Component.text(space + i + ". ").append(format(team)).append(Component.text(Math.round(team.getScore()) + coin)));
                    else
                        Bukkit.broadcast(Component.text(i + ". ").append(format(team)).append(Component.text(Math.round(team.getScore()) + coin)));
                }
            }
        }.runTaskLater(ICCBingo.getPlugin(), 2 * 20); //48

        new BukkitRunnable(){
            @Override
            public void run() {
                Bukkit.broadcast(Component.text("\nTop 5 players this game:").color(NamedTextColor.WHITE).decoration(TextDecoration.BOLD, true));
            }
        }.runTaskLater(ICCBingo.getPlugin(), 7 * 20); //43

        new BukkitRunnable(){
            @Override
            public void run() {
                ArrayList<GamePlayer> sortedPlayers = sortScoreboard(GamePlayer.getPlayers());
                int count = 5;
                if (sortedPlayers.size() < 5)
                    count = sortedPlayers.size();
                for (int i = 1; i <= count; i++)
                {
                    GamePlayer p = sortedPlayers.get(i-1);
                    Bukkit.broadcast(Component.text(i + ". ").append(format(p)).append(Component.text(p.getChallenges() + " Challenges")));
                }
            }
        }.runTaskLater(ICCBingo.getPlugin(), 9 * 20); //41
    }

    public static Component format(GameTeam team)
    {
        String name = team.getName();
        int score = (int) Math.round(team.getScore());
        int offsetChars = 120;
        String offset = "ￜ";

        //4 offsets in 1 space
        //letters slightly off: k, f, l, SPACES
        final HashMap<String, Integer> values = new HashMap<>();
        values.put("i!,.", 1); //2 offset
        values.put("tI _", 2); //4 offset (1 space)
        values.put("abcdeghjmnopqrsuvwxyzABCDEFGHJKLMNOPQRSTUVWXYZ0123456789", 3); // 6 offsets (1 space and 2 offset)
        values.put("kf", 5); // 5 offset(1 space and 1 offset)
        values.put("l", 6); //3 offsets

        String tempName = name + score;
        for (char i : tempName.toCharArray())
        {
            for (java.util.Map.Entry<String, Integer> e : values.entrySet())
            {
                if (e.getKey().contains(String.valueOf(i))) {
                    int value = e.getValue();
                    if (value == 5)
                        offsetChars -= 5;
                    else if (value == 6)
                        offsetChars -= 3;
                    else if (value == 3)
                        offsetChars -= 6;
                    else if (value == 1)
                        offsetChars -= 2;
                    else if (value == 2)
                        offsetChars -= 4;
                    break;
                }
            }
        }

        Component last = team.toComponent();
        for (int i = 1; i <= offsetChars; i++)
        {
            last = last.append(Component.text(offset).color(NamedTextColor.GRAY));
        }
        return last;
    }

    public static Component format(GamePlayer player)
    {
        String name = player.getPlayer().getName();
        int score = player.getChallenges();
        int offsetChars = 97;
        String offset = "ￜ";

        //4 offsets in 1 space
        //letters slightly off: k, f, l, SPACES
        final HashMap<String, Integer> values = new HashMap<>();
        values.put("i!,.", 1); //2 offset
        values.put("tI ", 2); //1 space
        values.put("abcdeghjmnopqrsuvwxyzABCDEFGHJKLMNOPQRSTUVWXYZ0123456789_", 3); // 1 space and 2 offset
        values.put("kf", 5); //1 space and 1 offset
        values.put("l", 6); //3 offsets

        String tempName = name + score;
        for (char i : tempName.toCharArray())
        {
            for (java.util.Map.Entry<String, Integer> e : values.entrySet())
            {
                if (e.getKey().contains(String.valueOf(i))) {
                    int value = e.getValue();
                    if (value == 5)
                        offsetChars -= 5;
                    else if (value == 6)
                        offsetChars -= 3;
                    else if (value == 3)
                        offsetChars -= 6;
                    else if (value == 1)
                        offsetChars -= 2;
                    else if (value == 2)
                        offsetChars -= 4;
                    break;
                }
            }
        }

        Component last = player.toComponent();
        for (int i = 1; i <= offsetChars; i++)
        {
            last = last.append(Component.text(offset).color(NamedTextColor.GRAY));
        }
        return last;
    }

    public static ArrayList<GamePlayer> sortScoreboard(ArrayList<GamePlayer> players)
    {
        return players.stream().sorted(Comparator.comparing(GamePlayer::getScore).reversed()).collect(Collectors.toCollection(ArrayList::new));
    }
}
