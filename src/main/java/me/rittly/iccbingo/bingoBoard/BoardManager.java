package me.rittly.iccbingo.bingoBoard;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import me.rittly.iccbingo.Player.GameTeam;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapFont;
import org.bukkit.map.MapView;
import org.bukkit.util.BlockVector;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class BoardManager {
    private ItemStack bingoMap;

    private BoardRenderer renderer;

    private MapView view;

    public static ArrayList<BoardManager> boards = new ArrayList<>();

    public BoardManager()
    {

        bingoMap = new ItemStack(Material.FILLED_MAP);
        MapMeta meta = (MapMeta) bingoMap.getItemMeta();

        view = Bukkit.createMap(Bukkit.getWorld("world"));
        view.setLocked(true);
        view.setTrackingPosition(false);
        view.getRenderers().clear();
        renderer = new BoardRenderer();
        view.addRenderer(renderer);
        meta.setMapView(view);
        meta.displayName(Component.text("Bingo Card").color(NamedTextColor.GOLD));
        bingoMap.setItemMeta(meta);
        boards.add(this);
    }

    public static void updateBoard()
    {
        for (BoardManager m : boards)
        {
            m.view.setTrackingPosition(false);
            m.view.getRenderers().clear();
            m.renderer = new BoardRenderer();
            m.view.addRenderer(m.renderer);
        }
    }

    public static void giveMap(GamePlayer p)
    {
        GameTeam team = p.getTeam();
        if (team != null)
            p.getPlayer().getInventory().setItem(8, team.getManager().bingoMap);
    }
}
