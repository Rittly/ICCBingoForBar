package me.rittly.iccbingo.Listeners;

import io.papermc.paper.event.player.PlayerPickItemEvent;
import me.rittly.iccbingo.Commands.start;
import me.rittly.iccbingo.Fireworks;
import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameScoreboard;
import me.rittly.iccbingo.Player.GameTeam;
import me.rittly.iccbingo.bingoBoard.BoardIcon;
import me.rittly.iccbingo.bingoBoard.BoardManager;
import me.rittly.iccbingo.bingoBoard.ItemManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.advancement.Advancement;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class BingoListener implements Listener {

    static final FileConfiguration config = ICCBingo.getPlugin().getConfig();

    @EventHandler
    public void itemPickUp(PlayerAttemptPickupItemEvent e){
        if (!start.getGoing()) return;

        Player p = e.getPlayer();
        GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());

        GameTeam team = gamePlayer.getTeam();

        if (team == null) return;

        ItemStack[][] items = ItemManager.getItems();

        ItemStack item = e.getItem().getItemStack();

       ArrayList<ItemStack> inventoryItem = Arrays.stream(p.getInventory().getContents()).filter(Objects::nonNull).filter(t -> t.getType() == item.getType()).collect(Collectors.toCollection(ArrayList::new));
       int inventoryCount = 0;
       for (ItemStack i : inventoryItem)
           inventoryCount += i.getAmount();

        for (int x = 0; x < items.length; x++)
        {
            for (int y = 0; y < items[x].length; y++)
            {
                if (items[x][y] == null) continue;
                if (items[x][y].getType() == item.getType() && item.getType() != Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE && item.getAmount() + inventoryCount >= items[x][y].getAmount())
                {
                    givePoints(gamePlayer, x, y);
                }
            }
        }
    }

    @EventHandler
    public void achievement(PlayerAdvancementDoneEvent e){
        if (!start.getGoing()) return;

        Player p = e.getPlayer();
        GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());

        GameTeam team = gamePlayer.getTeam();

        if (team == null) return;

        ItemStack[][] items = ItemManager.getItems();

        if (e.getAdvancement().getDisplay() == null) return;
        String advancement = PlainTextComponentSerializer.plainText().serialize(e.getAdvancement().getDisplay().displayName());

        for (int x = 0; x < items.length; x++)
        {
            for (int y = 0; y < items[x].length; y++)
            {
                ItemStack item = items[x][y];
                if (item == null) continue;
                if (item.getType() == Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                {
                    String neededAdvancement = PlainTextComponentSerializer.plainText().serialize(item.displayName());
                    if (neededAdvancement.equalsIgnoreCase(advancement)) {
                        givePoints(gamePlayer, x, y);
                    }
                }
            }
        }
    }

    @EventHandler
    public void craft(CraftItemEvent e){
        if (!start.getGoing()) return;

        Player p = (Player) e.getWhoClicked();
        GamePlayer gamePlayer = GamePlayer.getOrCreateDefault(p.getUniqueId());

        GameTeam team = gamePlayer.getTeam();

        if (team == null) return;

        ItemStack[][] items = ItemManager.getItems();

        ItemStack item = e.getRecipe().getResult();

        ArrayList<ItemStack> inventoryItem = Arrays.stream(p.getInventory().getContents()).filter(Objects::nonNull).filter(t -> t.getType() == item.getType()).collect(Collectors.toCollection(ArrayList::new));
        int inventoryCount = 0;
        for (ItemStack i : inventoryItem)
            inventoryCount += i.getAmount();

        for (int x = 0; x < items.length; x++)
        {
            for (int y = 0; y < items[x].length; y++)
            {
                if (items[x][y] == null) continue;
                if (items[x][y].getType() == item.getType() && item.getType() != Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                {
                    if (item.getAmount() + inventoryCount >= items[x][y].getAmount())
                        givePoints(gamePlayer, x, y);
                    else
                    {
                        int finalX = x;
                        int finalY = y;
                        new BukkitRunnable(){
                            @Override
                            public void run() {
                                if (items[finalX][finalY] == null) return;
                                ArrayList<ItemStack> inventoryItem = Arrays.stream(p.getInventory().getContents()).filter(Objects::nonNull).filter(t -> t.getType() == item.getType()).collect(Collectors.toCollection(ArrayList::new));
                                int inventoryCount = 0;
                                for (ItemStack i : inventoryItem)
                                    inventoryCount += i.getAmount();
                                if (items[finalX][finalY].getType() == item.getType() && item.getType() != Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE && inventoryCount >= items[finalX][finalY].getAmount())
                                    givePoints(gamePlayer, finalX, finalY);
                            }
                        }.runTaskLater(ICCBingo.getPlugin(), 2);
                    }
                }
            }
        }
    }

    public static void givePoints(GamePlayer p, int x, int y)
    {
        GameTeam team = p.getTeam();

        ItemStack[][] items = ItemManager.getItems();

        BoardIcon[][] icons = team.getTasks();

        if (icons[x][y].isCompleted()) return;

        icons[x][y].setCompleted(true);

        p.addChallenge();
        team.addChallenge();
        p.getScoreboard().updateTeamChallenges();

        Fireworks.spawnFirework(p);
        Fireworks.spawnCoin(p);
        p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.score.acquired", 1, 1);


        int left = icons[x][y].getTeamsLeft();

        double coins = config.getDoubleList("compCoins").get(10-left);
        double coinsPerPlayer = coins/4;

        left--;

        for (GameTeam t: GameTeam.getTeams())
        {
            BoardIcon icon = t.getTasks()[x][y];
            if (icon != null)
                icon.setTeamsLeft(left);
        }

        ArrayList<String> endings = new ArrayList<>(List.of("1st","2nd","3rd","4th","5th","6th","7th","8th","9th","10th"));

        Component baseMessage = Component.text("[").color(NamedTextColor.AQUA).append(Component.text("\uE007").color(NamedTextColor.WHITE))
                .append(Component.text("] ")).append(team.toComponent()).append(Component.text(" obtained ").color(NamedTextColor.AQUA)).append(items[x][y].displayName().color(NamedTextColor.WHITE));

        Component playerBaseMessage = Component.text("[").color(NamedTextColor.AQUA).append(Component.text("\uE007").color(NamedTextColor.WHITE))
                .append(Component.text("] ")).append(p.toComponent()).append(Component.text(" obtained ").color(NamedTextColor.AQUA)).append(items[x][y].displayName().color(NamedTextColor.WHITE));

        Component teamMessasge = playerBaseMessage.append(Component.text(" for your team!").color(NamedTextColor.AQUA));

        Component playerMessage = Component.text("[").color(NamedTextColor.AQUA).append(Component.text("\uE007").color(NamedTextColor.WHITE))
                .append(Component.text("]")).append(Component.text(" You obtained ").color(NamedTextColor.AQUA)).append(items[x][y].displayName().color(NamedTextColor.WHITE)).append(Component.text(" for your team!").color(NamedTextColor.AQUA));

        Component allPlayerMessage = baseMessage.append(Component.text(" [" + endings.get(9-left) + "]").color(NamedTextColor.AQUA));
        Component teamMessage2 = Component.text("[+" + coinsPerPlayer + ICCBingo.getCoin() + "] ").append(allPlayerMessage);

        team.changeScore(coins);

        for (GamePlayer player : GamePlayer.getPlayers())
        {
            GameTeam playersTeam = player.getTeam();
            Player normalPlayer = player.getPlayer();
            if (playersTeam != null && playersTeam == team)
            {
                player.changeScore(coinsPerPlayer);
                if (normalPlayer == p.getPlayer())
                    normalPlayer.sendMessage(playerMessage);
                else
                    normalPlayer.sendMessage(teamMessasge);
                normalPlayer.sendMessage(teamMessage2);
            }
            else {
                normalPlayer.sendMessage(allPlayerMessage);
                normalPlayer.playSound(p.getPlayer().getLocation(), "mcc:games.global.objective.enemy_completed", 1, 1);
            }
        }

        anyNewRows(team, x, y);

        BoardManager.updateBoard();
        GameScoreboard.UpdateAllPlacements();

    }

    public static void anyNewRows(GameTeam team, int foundx, int foundy)
    {
        BoardIcon[][] icons = team.getTasks();

        //check diagonals
        if (foundx + foundy == 4)
        {
            int count = 0;
            for (int x = 0; x <= 4; x++)
            {
                int y = 4-x;
                if (icons[x][y].isCompleted()) count++;
            }
            if (count == 5)
            {
                textFormat("diagonal", team);
            }
        }
        if (foundx == foundy)
        {
            int count = 0;
            for (int x = 0; x <= 4; x++)
            {
                if (icons[x][x].isCompleted()) count++;
            }
            if (count == 5)
            {
                textFormat("diagonal", team);
            }
        }

        //check rows and columns
        int count = 0;
        for (int x = 0; x <=4; x++)
        {
            if (icons[x][foundy].isCompleted()) count++;
        }

        if (count == 5)
        {
            textFormat("row", team);
        }

        count = 0;
        for (int y = 0; y <=4; y++)
        {
            if (icons[foundx][y].isCompleted()) count++;
        }

        if (count == 5)
        {
            textFormat("column", team);
        }
    }

    public static void textFormat(String type, GameTeam team)
    {
        team.addBonusesGotten();

        double coins = config.getDouble("firstFourLines");
        int bonuses = team.getBonusesGotten();

        if (bonuses >= 5)
            coins = config.getDouble("other8Lines");

        double coinsPerPlayer = coins/4;

        team.changeScore(coins);

        for (GamePlayer p : team.getPlayers()) {
            p.changeScore(coinsPerPlayer);
            p.getPlayer().playSound(p.getPlayer().getLocation(), "mcc:games.global.score.big_acquired", 1, 1);
            Fireworks.spawnFirework(p);
            Fireworks.spawnCoin(p);
            p.getPlayer().sendMessage(Component.text("[+" + coinsPerPlayer + ICCBingo.getCoin() + "] ")
                    .append(Component.text("[").color(NamedTextColor.AQUA)).append(Component.text("\uE007").color(NamedTextColor.WHITE))
                .append(Component.text("] Your team completed a " + type + "! ").color(NamedTextColor.AQUA)).append(Component.text("(" + bonuses + "/12)").color(NamedTextColor.WHITE)));
        }
    } //TextColor.color(142, 192, 190)
}
