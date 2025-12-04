package me.rittly.iccbingo.bingoBoard;

import me.rittly.iccbingo.ICCBingo;
import org.bukkit.map.MapCanvas;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.InputStream;

public class BoardIcon {

    int xindex;
    int yindex;
    MapCanvas canvas;

    boolean completed = false;
    int teamsLeft = 10;



    public BoardIcon(MapCanvas canvas, int xindex, int yindex)
    {
        this.xindex = xindex;
        this.yindex = yindex;
        this.canvas = canvas;

        setPercentCompleted();
    }

    public void updateBoard(MapCanvas canvas)
    {
        this.canvas = canvas;

        if (completed)
            addCheckMark();
        else
            setPercentCompleted();
    }

    public void addCheckMark() {
        completed = true;

        //removes unneeded line
        int xStart = 4 + (xindex*25);
        int yStart = 4 + (yindex*25);

        for (int x = xStart; x < xStart+20; x++)
            canvas.setPixelColor(x, yStart, new Color(39,33,47));

        //creates checkmark

        xStart = 2 + (xindex*25);
        yStart = 2 + (yindex*25);

        try(InputStream in = ICCBingo.getPlugin().getResource("checkmark.png"))
        {
            if (in != null)
                canvas.drawImage(xStart,yStart, ImageIO.read(in));
        }
        catch (Exception ignored) {}
    }

    public void setPercentCompleted()
    {
        if (!completed)
        {
            int xStart = 4 + (xindex*25);
            int yStart = 4 + (yindex*25);

            int i = 0;
            for (int x = xStart; x < xStart+20; x++) {
                i += 1;
                canvas.setPixelColor(x, yStart, new Color(250, 237, 92));

                if (i > teamsLeft*2)
                    canvas.setPixelColor(x, yStart, new Color(38, 36, 56));
            }
        }
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
        BoardManager.updateBoard();
    }

    public void setTeamsLeft(int teamsLeft) {
        this.teamsLeft = teamsLeft;
    }

    public boolean isCompleted() {
        return completed;
    }

    public int getTeamsLeft() {
        return teamsLeft;
    }
}
