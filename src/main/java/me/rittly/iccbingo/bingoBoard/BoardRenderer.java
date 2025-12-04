package me.rittly.iccbingo.bingoBoard;

import me.rittly.iccbingo.Player.GamePlayer;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BoardRenderer extends MapRenderer {

    boolean done = false;

    @Override
    public void render(@NotNull MapView mapView, @NotNull MapCanvas mapCanvas, @NotNull Player player) {
        if (done) return;

        BoardIcon[][] tasks = GamePlayer.getOrCreateDefault(player.getUniqueId()).getTeam().getTasks();

        if (tasks[0][0] == null)
        {
            for (int x = 0; x < 5; x++)
            {
                for (int y = 0; y < 5; y++)
                {
                    tasks[x][y] = new BoardIcon(mapCanvas, x, y);
                }
            }
        }
        else
        {
            for (int x = 0; x < 5; x++)
            {
                for (int y = 0; y < 5; y++)
                {
                    tasks[x][y].updateBoard(mapCanvas);
                }
            }
        }
        done = true;
    }
}
