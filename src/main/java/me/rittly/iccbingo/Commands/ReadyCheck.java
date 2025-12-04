package me.rittly.iccbingo.Commands;

import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class ReadyCheck implements CommandExecutor {

    static ArrayList<GameTeam> activeTeams;
    static int numactiveteams;
    static int count;

    public static boolean ready = false;

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {

        if (command.getName().equalsIgnoreCase("readycheck"))
        {
            runReadyCheck();
        }
        else if (command.getName().equalsIgnoreCase("respondYesReadyCheck"))
        {
            if (commandSender instanceof Player p)
            {
                GamePlayer player = GamePlayer.getOrCreateDefault(p.getUniqueId());
                if (GameTeam.hasPlayerOnAnyTeam(player))
                {
                    GameTeam team = player.getTeam();
                    if (activeTeams.contains(team))
                    {
                        activeTeams.remove(team);
                        count++;
                        Bukkit.getOnlinePlayers().forEach(player1 -> player1.sendMessage(team.toComponent().append(Component.text(" are ready!").color(NamedTextColor.GREEN)).append(Component.text(" (" + count + "/" + numactiveteams + ")").color(NamedTextColor.WHITE))));

                        if (count == numactiveteams)
                        {
                            Bukkit.getOnlinePlayers().forEach(player1 -> player1.sendMessage( ChatColor.GREEN + "All online teams are ready to play!"));
                            count = 0;
                            activeTeams = new ArrayList<>();
                            ready = true;
                        }
                    }
                    else
                        p.sendMessage(ChatColor.RED + "Your team already responded to the ready check!");
                }
                else
                    p.sendMessage(ChatColor.RED + "You need to be on a team to respond to the ready check!");
            }
        }
        else if (command.getName().equalsIgnoreCase("respondNoReadyCheck"))
        {
            if (commandSender instanceof Player p)
            {
                GamePlayer player = GamePlayer.getOrCreateDefault(p.getUniqueId());
                if (GameTeam.hasPlayerOnAnyTeam(player))
                {
                    GameTeam team = player.getTeam();
                    if (activeTeams.contains(team))
                    {
                        activeTeams = new ArrayList<>();
                        count = 0;
                        Bukkit.getOnlinePlayers().forEach(player1 -> player1.sendMessage(team.toComponent().append(Component.text(" are not ready! Ready check cancelled.").color(NamedTextColor.RED))));
                    }
                    else
                        p.sendMessage(ChatColor.RED + "Your team already responded to the ready check!");
                }
                else
                    p.sendMessage(ChatColor.RED + "You need to be on a team to respond to the ready check!");
            }
        }
        return true;
    }

    public static void runReadyCheck()
    {
        ready = false;

        TextComponent message = Component.text("--------------------------------------").decorate(TextDecoration.STRIKETHROUGH).color(TextColor.color(114, 226, 113))
                .append(Component.text("\n\n"))
                .append(Component.text("    Is everyone on your team ready?").color(NamedTextColor.WHITE).decoration(TextDecoration.STRIKETHROUGH, false))
                .append(Component.text("\n\n    ").decoration(TextDecoration.STRIKETHROUGH, false))
                .append(Component.text("Yes").color(TextColor.color(52, 245, 69)).decorate(TextDecoration.BOLD).decoration(TextDecoration.STRIKETHROUGH, false).clickEvent(ClickEvent.runCommand("/respondyesreadycheck")))
                .append(Component.text("                             ").decoration(TextDecoration.STRIKETHROUGH, false))
                .append(Component.text("No").color(TextColor.color(244, 70, 64)).decorate(TextDecoration.BOLD).decoration(TextDecoration.STRIKETHROUGH, false).clickEvent(ClickEvent.runCommand("/respondnoreadycheck")))
                .append(Component.text("\n\n\n"))
                .append(Component.text("--------------------------------------").decorate(TextDecoration.STRIKETHROUGH).color(TextColor.color(114, 226, 113)));

        Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(message));

        activeTeams = GameTeam.getActiveTeams();
        numactiveteams = activeTeams.size();
        count = 0;

    }
}
