package me.rittly.iccbingo.Player;

import me.rittly.iccbingo.bingoBoard.BoardManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.UUID;
import java.util.stream.Collectors;

public class GamePlayer {

    UUID uuid;

    public void setPlayer(Player p) {
        this.p = p;
    }

    Player p;
    GameScoreboard scoreboard;
    double score = 0;

    GameTeam team;

    public int getTeleportCooldown() {
        return teleportCooldown;
    }

    public void setTeleportCooldown(int teleportCooldown) {
        this.teleportCooldown = teleportCooldown;
    }

    int teleportCooldown = 0;

    int challenges = 0;

    static HashMap<UUID, GamePlayer> playerIDs = new HashMap<>();
    static ArrayList<GamePlayer> players = new ArrayList<>();

    public GamePlayer(UUID uuid)
    {
        this.uuid = uuid;
        p = Bukkit.getPlayer(uuid);
        scoreboard = new GameScoreboard(this);

        playerIDs.put(uuid, this);
        players.add(this);
    }

    public static GamePlayer getOrCreateDefault(UUID uuid)
    {
        if (playerIDs.containsKey(uuid)) {
            return playerIDs.get(uuid);
        }
        return new GamePlayer(uuid);
    }

    public Player getPlayer() {
        return p;
    }

    public UUID getUuid() {
        return uuid;
    }

    public double getScore() {
        return score;
    }

    public void changeScore(double change) {
        score += change;
    }

    public GameTeam getTeam() {
        return team;
    }

    public void setTeam(GameTeam team) {
        this.team = team;
    }

    public GameScoreboard getScoreboard() {
        return scoreboard;
    }

    public static ArrayList<GamePlayer> getPlayers() {
        return players.stream().filter(p-> p.getPlayer().isOnline()).collect(Collectors.toCollection(ArrayList::new));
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

    public Component toComponent()
    {
        String icon = "";
        NamedTextColor color = NamedTextColor.WHITE;
        if (team != null) {
            icon = team.getIcon() + " ";
            color = team.getColor();
        }
        return Component.text(icon).color(NamedTextColor.WHITE).append(Component.text(p.getName()).color(color));
    }

}
