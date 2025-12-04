package me.rittly.iccbingo.Player;

import me.rittly.iccbingo.ICCBingo;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.awt.*;
import java.util.*;
import java.util.stream.Collectors;

public class GameScoreboard {

    final static FileConfiguration config = ICCBingo.getPlugin().getConfig();
    final static private Component scoreboardName = Component.text("  ICC " + config.getString("ICCNumber") + ": ").color(NamedTextColor.YELLOW).font(Key.key("hud")).append(Component.text("BINGO BUT FAST").color(NamedTextColor.WHITE).font(Key.key("hud")));
    final static String coin = ICCBingo.getCoin();
    final static String space = "､､";
    static Component bossBarPrefix = Component.text("");
    static TextColor textColor = TextColor.color(255, 255, 0);
    Component bossBarChallenges = Component.text("");
    static String title = "";

    public int getSavedTime() {
        return savedTime;
    }

    int savedTime = 0;

    static ArrayList<GameScoreboard> scoreboards = new ArrayList<>();

    GamePlayer p;

    public Scoreboard getScoreboard() {
        return scoreboard;
    }

    Scoreboard scoreboard;

    public BossBar getBossBar() {
        return bossBar;
    }

    BossBar bossBar;
    Objective objective;

    public GameScoreboard(GamePlayer p)
    {
        this.p = p;
        scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        objective = scoreboard.registerNewObjective("my_score", "dummy", scoreboardName);
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        bossBar = BossBar.bossBar(Component.text(""), (float) 0, BossBar.Color.WHITE, BossBar.Overlay.PROGRESS);

        updateChallenges();
        updateBossBar(0, "gamestarting");

        bossBar.addViewer(p.getPlayer());
        updateScoreboard();

        scoreboards.add(this);
    }

    public void updateScoreboard()
    {
        Team map = scoreboard.getTeam("map");
        if (map == null) {
            map = scoreboard.registerNewTeam("map");
        }
        map.addEntry("§f");
        map.prefix(Component.text(space).append(Component.text("MAP: ").color(NamedTextColor.AQUA).font(Key.key("hud"))).append(Component.text(config.getString("mapName")).color(NamedTextColor.WHITE).font(Key.key("hud"))));
        objective.getScore("§f").setScore(10);

        objective.getScore(" ").setScore(9);

        Team gamecoins = scoreboard.getTeam("gamecoins");
        if (gamecoins == null) {
            gamecoins = scoreboard.registerNewTeam("gamecoins");
        }
        gamecoins.addEntry("§f§f§f§f");
        gamecoins.prefix(Component.text(space).append(Component.text("GAME COINS: ").color(NamedTextColor.YELLOW).font(Key.key("hud"))).append(Component.text("(X1.0)").color(NamedTextColor.WHITE).append(Component.text(":").color(NamedTextColor.YELLOW)).font(Key.key("hud"))));
        objective.getScore("§f§f§f§f").setScore(8);

        objective.getScore("  ").setScore(6);

        updatePlacements();

        objective.getScore("   ").setScore(2);

        p.getPlayer().setScoreboard(scoreboard);
    }

    public static void UpdateAllPlacements()
    {
        for (GamePlayer p : GamePlayer.getPlayers())
        {
            p.getScoreboard().updatePlacements();
        }
    }

    public void updatePlacements()
    {
        ArrayList<GameTeam> sortedTeams = sortScoreboard();
        final int place = getTeamPlace(sortedTeams, p);

        GameTeam team = null;
        if (place != -1)
            team = sortedTeams.get(place-1);

        final ArrayList<String> teamPlaces = new ArrayList<>(Arrays.asList("first", "second", "third", "forth"));
        String entry = "§c";

        for (String i : teamPlaces)
        {
            Team j = scoreboard.getTeam(i);
            if (j == null) {
                j = scoreboard.registerNewTeam(i);
            }
            j.addEntry(entry);

            entry += "§c";
        }

        Team first = scoreboard.getTeam("first");
        objective.getScore("§c").setScore(7);
        Team second = scoreboard.getTeam("second");
        objective.getScore("§c§c").setScore(5);
        Team third = scoreboard.getTeam("third");
        objective.getScore("§c§c§c").setScore(4);
        Team forth = scoreboard.getTeam("forth");
        objective.getScore("§c§c§c§c").setScore(3);

        if (place == 1)
            first.prefix(Component.text(space + "1. ").color(NamedTextColor.YELLOW).append(format(team)).append(Component.text(Math.round(team.getScore()))).color(NamedTextColor.YELLOW).append(Component.text(coin).color(NamedTextColor.WHITE)));
        else
            first.prefix(Component.text(space + "1. ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(0))).append(Component.text(Math.round(sortedTeams.get(0).getScore()) + coin)).color(NamedTextColor.WHITE));


        if (place == 1 || place == 2 || place == -1)
        {
            if (place == 2)
                second.prefix(Component.text(space + "2. ").color(NamedTextColor.YELLOW).append(format(team)).append(Component.text(Math.round(team.getScore()))).color(NamedTextColor.YELLOW).append(Component.text(coin).color(NamedTextColor.WHITE)));
            else
                second.prefix(Component.text(space + "2. ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(1))).append(Component.text(Math.round(sortedTeams.get(1).getScore()) + coin)).color(NamedTextColor.WHITE));
            third.prefix(Component.text(space + "3. ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(2))).append(Component.text(Math.round(sortedTeams.get(2).getScore()) + coin)).color(NamedTextColor.WHITE));
            forth.prefix(Component.text(space + "4. ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(3))).append(Component.text(Math.round(sortedTeams.get(3).getScore()) + coin)).color(NamedTextColor.WHITE));
        }
        else if (place == 10)
        {
            second.prefix(Component.text(space + "8. ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(7))).append(Component.text(Math.round(sortedTeams.get(7).getScore()) + coin)).color(NamedTextColor.WHITE));
            third.prefix(Component.text(space + "9. ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(8))).append(Component.text(Math.round(sortedTeams.get(8).getScore()) + coin)).color(NamedTextColor.WHITE));
            forth.prefix(Component.text("10. ").color(NamedTextColor.YELLOW).append(format(sortedTeams.get(9))).append(Component.text(Math.round(sortedTeams.get(9).getScore()))).color(NamedTextColor.YELLOW).append(Component.text(coin).color(NamedTextColor.WHITE)));
        }
        else
        {
            second.prefix(Component.text(space + (place-1) + ". ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(place-2))).append(Component.text(Math.round(sortedTeams.get(place-2).getScore()) + coin)).color(NamedTextColor.WHITE));
            third.prefix(Component.text(space + place + ". ").color(NamedTextColor.YELLOW).append(format(sortedTeams.get(place-1))).append(Component.text(Math.round(sortedTeams.get(place-1).getScore()))).color(NamedTextColor.YELLOW).append(Component.text(coin).color(NamedTextColor.WHITE)));
            if (place + 1 == 10)
                forth.prefix(Component.text(10 + ". ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(place))).append(Component.text(Math.round(sortedTeams.get(place).getScore()) + coin)).color(NamedTextColor.WHITE));
            else
                forth.prefix(Component.text(space + (place+1) + ". ").color(NamedTextColor.WHITE).append(format(sortedTeams.get(place))).append(Component.text(Math.round(sortedTeams.get(place).getScore()) + coin)).color(NamedTextColor.WHITE));
        }
    }

    public static Component format(GameTeam team)
    {
        String name = team.getName();
        int score = (int) Math.round(team.getScore());
        int periods = 70;
        int offsetChars = 0;

        //letters slightly off: k, f, l, SPACES
        final HashMap<String, Integer> values = new HashMap<>();
        values.put("i!,.", 1);
        values.put("tI _", 2);
        values.put("abcdeghjmnopqrsuvwxyzABCDEFGHJKLMNOPQRSTUVWXYZ0123456789", 3);
        values.put("kf", 5); //really 1 offset char and 1 period
        values.put("l", 6); //really 1 offset char

        String tempName = name + score;
        for (char i : tempName.toCharArray())
        {
            for (Map.Entry<String, Integer> e : values.entrySet())
            {
                if (e.getKey().contains(String.valueOf(i))) {
                    int value = e.getValue();
                    if (value == 5)
                    {
                        offsetChars++;
                        periods--;
                    }
                    else if (value == 6) {
                        offsetChars += 1;
                    }
                    else
                        periods -= e.getValue();
                    break;
                }
            }
        }
        periods -= (offsetChars / 2) * 3;
        offsetChars = (offsetChars % 2);

        Component last = team.toComponent();
        if (offsetChars == 0)
        {
            last = last.append(Component.text("､").color(NamedTextColor.GRAY));
        }
        for (int i = 1; i <= periods; i++)
        {
            last = last.append(Component.text(".").color(NamedTextColor.GRAY));
        }
        return last;
    }

    public static ArrayList<GameTeam> sortScoreboard()
    {
        return GameTeam.getTeams().stream().sorted(Comparator.comparing(GameTeam::getScore).reversed()).collect(Collectors.toCollection(ArrayList::new));
    }

    private static int getTeamPlace(ArrayList<GameTeam> teams, GamePlayer p)
    {
        for (int i = 0; i < teams.size(); i++)
        {
            GameTeam team = teams.get(i);
            if (team.hasPlayer(p))
            {
                return i+1;
            }
        }
        return -1;
    }

    public void updateBossBar(int time, String name)
    {
        Key padding = Key.key("padding_split");
        Key negPadding = Key.key("negative_padding_split");
        Key bossbar = Key.key("bossbar");
        Key offset3 = Key.key("hud_offset_3");


        title = "";
        String timerPadding = "\uE07D";
        String first = "\uE06B";
        String second = "\uE00D";

        if (name.equalsIgnoreCase("gamestarting"))
        {
            title = "GAME STARTING IN: ";
            textColor = TextColor.color(255, 255, 0);
        }
        else if (name.equalsIgnoreCase("backtohub"))
        {
            title = "BACK TO HUB IN: ";
            textColor = TextColor.color(255, 255, 0);
            timerPadding = "\uE075";
        }
        else if (name.equalsIgnoreCase("timer"))
        {
            textColor = NamedTextColor.WHITE;
            if (time <= 10)
                textColor = NamedTextColor.RED;
            timerPadding = "\uE01D";
            first = "\uE09C";
            second = "\uE00B";
        }
        bossBarPrefix = Component.text(first).font(padding)
                .append(Component.text(second).font(bossbar).color(TextColor.color(78, 92, 36)))
                .append(Component.text(timerPadding).font(negPadding))
                .append(Component.text(title).color(TextColor.color(NamedTextColor.WHITE)).font(offset3));
        updateBossBar(time);
    }

    public static Component getBossBarPrefix() {
        return bossBarPrefix;
    }

    public void updateBossBar(int time)
    {
        Key padding = Key.key("padding_split");
        Key negPadding = Key.key("negative_padding_split");
        Key bossbar = Key.key("bossbar");

        savedTime = time;

        String third = "\uE008";
        if (title.equalsIgnoreCase("")) {
            third = "\uE038";
            textColor = NamedTextColor.WHITE;
            if (time <= 10)
                textColor = NamedTextColor.RED;
        }
        else if (title.equalsIgnoreCase("BACK TO HUB IN: "))
            third = "\uE00E";

        int mins = time / 60;
        int secs = time % 60;

        String timeStr = "";
        String minsStr = mins >= 10 ? String.valueOf(mins) : "0" + mins;

        if (secs < 10)
            timeStr = minsStr +  ":0" + secs;
        else
            timeStr = minsStr +  ":" + secs;

        int num = (int) timeStr.chars().filter(c -> c == '1').count();
        Component end = Component.text("");

        for (int i = 0; i < num; i++)
            end = end.append(Component.text("\uE001"));


        bossBar.name(bossBarPrefix
                .append(Component.text(timeStr).color(textColor).font(Key.key("hud_offset_3")))
                .append(end.font(padding))
                .append(Component.text(third).font(padding))
                .append(Component.text("\uE024").color(TextColor.color(78, 92, 36)).font(bossbar))
                .append(Component.text("\uE016").font(negPadding))
                .append(bossBarChallenges));
                //.append(Component.text("\uE011").font(bossbar).color(TextColor.color(78, 92, 36)))
                //.append(Component.text("\uE031").font(negPadding)));
    }
    public static void updateBossBars(int time, String name)
    {
        for (GameScoreboard s : scoreboards)
            s.updateBossBar(time,name);
    }

    public static void updateBossBars(int time)
    {
        for (GameScoreboard s : scoreboards)
            s.updateBossBar(time);
    }

    public void updateChallenges()
    {
        Key padding = Key.key("padding_split");
        Key offset3 = Key.key("hud_offset_3");

        GameTeam team = p.getTeam();
        if (team == null) return;

        int challenges = team.getChallenges();

        int numchallenges = (int) String.valueOf(challenges).chars().filter(c -> c == '1').count();

        Component endchalleneges = Component.empty();

        for (int i = 0; i < numchallenges; i++)
            endchalleneges = endchalleneges.append(Component.text("\uE001"));

        bossBarChallenges = Component.text(challenges).font(offset3).color(NamedTextColor.WHITE)
                .append(endchalleneges.font(padding));
    }

    public void updateTeamChallenges()
    {
        GameTeam team = p.getTeam();
        if (team == null) return;

        for (GamePlayer player : team.getPlayers())
            player.getScoreboard().updateChallenges();
    }
}
