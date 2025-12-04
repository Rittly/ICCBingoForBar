package me.rittly.iccbingo.Player;

import com.github.retrooper.packetevents.protocol.chat.ChatCompletionAction;
import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.nametag.NameTagManager;
import me.rittly.iccbingo.Commands.start;
import me.rittly.iccbingo.TeamGlow.glow;
import me.rittly.iccbingo.bingoBoard.BoardIcon;
import me.rittly.iccbingo.bingoBoard.BoardManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.scoreboard.Team;

import java.awt.*;
import java.util.ArrayList;
import java.util.stream.Collectors;

public class GameTeam {

    static final NameTagManager nameTagManager = TabAPI.getInstance().getNameTagManager();


    String name;
    String icon;
    double coins = 0;
    int challenges = 0;

    public int getBonusesGotten() {
        return bonusesGotten;
    }

    public void setBonusesGotten(int bonusesGotten) {
        this.bonusesGotten = bonusesGotten;
    }

    public void addBonusesGotten() {
        bonusesGotten++;
    }

    int bonusesGotten = 0;

    public org.bukkit.Color getActualColor() {
        return actualColor;
    }

    org.bukkit.Color actualColor;

    public NamedTextColor getColor() {
        return color;
    }

    NamedTextColor color;

    public ChatColor getChatColor() {
        return chatColor;
    }

    ChatColor chatColor;

    ArrayList<GamePlayer> players = new ArrayList<>();
    Team team;

    public BoardManager getManager() {
        return manager;
    }

    BoardManager manager = new BoardManager();

    final BoardIcon[][] tasks = new BoardIcon[5][5];


    public static ArrayList<GameTeam> getTeams() {
        return teams;
    }

    static ArrayList<GameTeam> teams = new ArrayList<>();

    public GameTeam(String icon, String name, NamedTextColor color, ChatColor chatColor)
    {
        this.icon = icon;
        this.name = name;
        this.color = color;
        this.chatColor = chatColor;

        team = Bukkit.getScoreboardManager().getMainScoreboard().registerNewTeam(name);
        team.color(color);

        actualColor = Color.fromRGB(color.red(), color.green(), color.blue());

        teams.add(this);
    }

    public Boolean hasPlayer(GamePlayer p)
    {
        return players.contains(p);
    }

    public static Boolean hasPlayerOnAnyTeam(GamePlayer p)
    {
        return teams.stream().anyMatch(t->t.hasPlayer(p));
    }

    public void changeScore(double add) {
        coins += add;
    }

    public double getScore() {
        return coins;
    }

    public static GameTeam getFromContains(String s)
    {
        return teams.stream().filter(t -> t.name.toUpperCase().contains(s.toUpperCase())).findFirst().orElse(null);
    }

    public Component toComponent()
    {
        return Component.text(icon + " ").color(NamedTextColor.WHITE).append(Component.text(getName().replaceAll("_", " ")).color(color));
    }

    public static ArrayList<GameTeam> getActiveTeams()
    {
        return teams.stream().filter(t -> !t.players.isEmpty()).collect(Collectors.toCollection(ArrayList::new));
    }

    public void addPlayer(GamePlayer p)
    {
        if (p.getTeam() != null)
            p.getTeam().removePlayer(p);
        team.addPlayer(p.getPlayer());
        players.add(p);
        p.setTeam(this);

        for (GamePlayer player : players) {
            glow.showGlow(player, p);
            glow.showGlow(p, player);
        }

        TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(p.getPlayer().getUniqueId());

        p.getPlayer().playerListName(p.toComponent());
        p.getPlayer().customName(p.toComponent());
        p.getPlayer().setCustomNameVisible(true);
        nameTagManager.setPrefix(tabPlayer, ChatColor.WHITE + icon + chatColor + " ");

        p.getPlayer().getInventory().clear();
        start.givePlayerArmor(p);
        start.givePlayerInventory(p);
        GameScoreboard scoreboard = p.getScoreboard();
        scoreboard.updatePlacements();
        scoreboard.updateChallenges();
        scoreboard.updateBossBar(scoreboard.getSavedTime());
    }

    public void removePlayer(GamePlayer p)
    {
        team.removePlayer(p.getPlayer());
        players.remove(p);
        p.setTeam(null);

        for (GamePlayer player : players) {
            glow.removeGlow(player, p);
            glow.removeGlow(p, player);
        }

        start.givePlayerArmor(p);

        TabPlayer tabPlayer = TabAPI.getInstance().getPlayer(p.getPlayer().getUniqueId());

        p.getPlayer().playerListName(p.toComponent());
        p.getPlayer().customName(p.toComponent());
        p.getPlayer().setCustomNameVisible(true);
        nameTagManager.setPrefix(tabPlayer, ChatColor.WHITE + "");

        p.getScoreboard().updatePlacements();
    }

    public static GameTeam getGameTeam(String s)
    {
        return teams.stream().filter(t -> t.name.equalsIgnoreCase(s)).findFirst().orElse(null);
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public BoardIcon[][] getTasks() {
        return tasks;
    }

    public ArrayList<GamePlayer> getPlayers() {
        return players;
    }

    public int getChallenges() {
        return challenges;
    }

    public void setChallenges(int challenges) {
        this.challenges = challenges;
    }

    public void addChallenge()
    {
        challenges++;
    }
}
