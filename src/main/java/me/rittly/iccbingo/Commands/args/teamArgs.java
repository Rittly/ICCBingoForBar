package me.rittly.iccbingo.Commands.args;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class teamArgs implements TabCompleter {

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String[] strings) {
        List<String> suggestions = new ArrayList<>();

        if (!(commandSender instanceof Player)) {
            return suggestions; // Only players should get tab completions
        }

        // Handle different argument indexes
        if (strings.length == 1) {
            // Add suggestions for the first argument
            suggestions.add("Add");
            suggestions.add("Remove");
        } else if (strings.length == 2) {
            // Add suggestions for the second argument, if any
            suggestions.add("Red");
            suggestions.add("Orange");
            suggestions.add("Yellow");
            suggestions.add("Lime");
            suggestions.add("Green");
            suggestions.add("Cyan");
            suggestions.add("Aqua");
            suggestions.add("Blue");
            suggestions.add("Purple");
            suggestions.add("Pink");
        }
        else if (strings.length == 3) {
            // Add suggestions for the second argument, if any
            for (Player player : Bukkit.getOnlinePlayers()) {
                suggestions.add(player.getName());
            }
        }

        String search = strings[strings.length - 1].toLowerCase();
        suggestions.removeIf(option -> !option.toLowerCase().startsWith(search));

        // Return the suggestions list
        return suggestions;
    }
}
