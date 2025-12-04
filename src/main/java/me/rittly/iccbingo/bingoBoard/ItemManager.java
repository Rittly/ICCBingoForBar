package me.rittly.iccbingo.bingoBoard;

import me.rittly.iccbingo.ICCBingo;
import me.rittly.iccbingo.Player.GamePlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ItemManager implements Listener {

    static Inventory inventory = Bukkit.createInventory(null, 45, Component.text("Bingo Board Contents"));

    public static ItemStack[][] getItems() {
        return items;
    }

    static ItemStack[][] items = new ItemStack[5][5];
    static final ArrayList<Integer> validNums = new ArrayList<>(Arrays.asList(0,1,7,8));

    public static void createBoard()
    {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        glass.editMeta(m-> m.displayName(Component.empty()));

        for (int i = 0; i <= 44; i++)
        {
            if (validNums.contains(i%9))
                inventory.setItem(i, glass);
        }
        loadFromConfig();
    }

    public static void openPlayer(GamePlayer p)
    {
        p.getPlayer().openInventory(inventory);
    }

    @EventHandler
    public void inventoryInteract(InventoryClickEvent e)
    {
        if (e.getClickedInventory() == inventory)
        {
            if (validNums.contains(e.getSlot() % 9))
                e.setCancelled(true);
        }
    }

    @EventHandler
    public void inventoryclose(InventoryCloseEvent e) throws IOException {
        if (e.getInventory() == inventory)
        {
            int x = 0;
            int y = 0;
            for (int i = 0; i <= 44; i++)
            {
                if (!validNums.contains(i%9))
                {
                    items[x][y] = inventory.getItem(i);

                    if (x == 4)
                    {
                        x=-1;
                        y++;
                    }
                    x++;
                }
            }
            saveToConfig();
            e.getPlayer().sendMessage(Component.text("The bingo board has been successfully updated!").color(NamedTextColor.GREEN));
        }
    }

    public static void saveToConfig() throws IOException {
        File file = new File(ICCBingo.getPlugin().getDataFolder(), "board.yml");
        YamlConfiguration config = new YamlConfiguration();

        List<ItemStack> itemList = new ArrayList<>();

        for (ItemStack[] row : items) {
            itemList.addAll(Arrays.asList(row));
        }

        config.set("items", itemList);
        config.save(file);
    }

    public static void loadFromConfig()
    {
        File file = new File(ICCBingo.getPlugin().getDataFolder(), "board.yml");
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        List<?> rawList = config.getList("items");
        if (rawList == null || rawList.size() != 25) return;

        List<ItemStack> itemList = rawList.stream()
                .map(obj -> (ItemStack) obj)
                .toList();

        int x = 0;
        for (int i = 0; i < items.length; i++) {
            for (int j = 0; j < items[i].length; j++) {
                items[i][j] = itemList.get(x++);
            }
        }

        int y = -1;
        for (int j = 0; j <= 4; j++) {
            y++;
            x = -1;
            for (int i = 2; i <= 6; i++) {
                x++;
                inventory.setItem(i + (j * 9), items[x][y]);
            }
        }
    }
}
