package me.rittly.iccbingo.TeamGlow;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import me.rittly.iccbingo.Player.GamePlayer;

import java.util.ArrayList;
import java.util.List;

public class glow {

    //sendpacket will see the glow
    //glowingplayer will have the glow


    public static void showGlow(GamePlayer sendPacket, GamePlayer glowingPlayer) {

        int entityId = glowingPlayer.getPlayer().getEntityId();

        List<EntityData> data = new ArrayList<>();

        data.add(new EntityData(
                0,
                EntityDataTypes.BYTE,
                (byte) 0x40));

        WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(entityId, data);

        PacketEvents.getAPI().getPlayerManager().sendPacket(sendPacket.getPlayer(), packet);
    }

    public static void removeGlow(GamePlayer sendPacket, GamePlayer glowingPlayer) {

        int entityId = glowingPlayer.getPlayer().getEntityId();

        List<EntityData> data = new ArrayList<>();

        data.add(new EntityData(
                0,
                EntityDataTypes.BYTE,
                (byte) 0x0));

        WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(entityId, data);

        PacketEvents.getAPI().getPlayerManager().sendPacket(sendPacket.getPlayer(), packet);
    }
}
