package dev.tonyd365.stagedesk.compat;

import dev.imabad.theatrical.api.dmx.DMXConsumer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
//? if >=1.20 {
import dev.imabad.theatrical.dmx.DMXNetwork;
import dev.imabad.theatrical.dmx.DMXNetworkData;
import dev.imabad.theatrical.dmx.DMXNetworkMode;
//?} else
/*import dev.imabad.theatrical.dmx.DMXNetworkData;*/

/**
 * Theatrical's DMX networks, as the desk sees them. Theatrical for 1.20.1 has networks (each with its
 * members, mode and 1-based universes); Theatrical for 1.19.2 has none: one universe that every fixture
 * listens on, shown here as a single public network.
 */
public final class Dmx {
    /** The one network of Theatrical for 1.19.2. */
    public static final UUID SINGLE = new UUID(0x5354414745L, 1L);
    public static final String SINGLE_NAME = "Theatrical";

    /** A network: its id and name. */
    public record Net(UUID id, String name) {
    }

    private Dmx() {
    }

    /** Whether this Theatrical has DMX networks and universes (1.20.1) or one shared universe (1.19.2). */
    public static boolean networks() {
        //? if >=1.20 {
        return true;
        //?} else
        /*return false;*/
    }

    /** The network {@code id}, or null if there is none. */
    public static Net get(ServerLevel sl, UUID id) {
        if (id == null) {
            return null;
        }
        //? if >=1.20 {
        DMXNetwork n = DMXNetworkData.getInstance(sl.getServer().overworld()).getNetwork(id);
        return n == null ? null : new Net(n.id(), n.name());
        //?} else
        /*return SINGLE.equals(id) ? new Net(SINGLE, SINGLE_NAME) : null;*/
    }

    /** The network a player's new desk sends on. */
    public static UUID defaultFor(ServerLevel sl, Player p) {
        //? if >=1.20 {
        return DMXNetworkData.getInstance(sl.getServer().overworld()).getDefaultNetworkForPlayer(p).id();
        //?} else
        /*return SINGLE;*/
    }

    /** Whether {@code p} may send DMX on network {@code id}: public networks and those where they have the send role. */
    public static boolean maySend(ServerLevel sl, UUID id, Player p) {
        //? if >=1.20 {
        DMXNetwork n = DMXNetworkData.getInstance(sl.getServer().overworld()).getNetwork(id);
        return n != null && (n.mode() == DMXNetworkMode.PUBLIC || p != null && n.canSendDMX(p.getUUID()));
        //?} else
        /*return SINGLE.equals(id);*/
    }

    /** The networks {@code p} may send on. */
    public static List<Net> sendable(ServerLevel sl, Player p) {
        List<Net> out = new ArrayList<>();
        //? if >=1.20 {
        for (DMXNetwork n : DMXNetworkData.getInstance(sl.getServer().overworld()).getAllNetworks()) {
            if (maySend(sl, n.id(), p)) {
                out.add(new Net(n.id(), n.name()));
            }
        }
        //?} else
        /*out.add(new Net(SINGLE, SINGLE_NAME));*/
        return out;
    }

    /** A fixture's first DMX address, 1-based (Theatrical for 1.19.2 counts its start channel from 0). */
    public static int address(DMXConsumer c) {
        //? if >=1.20 {
        return Math.max(1, c.getChannelStart());
        //?} else
        /*return c.getChannelStart() + 1;*/
    }

    /** The start channel to give a fixture for 1-based address {@code a}. */
    public static int startFor(int a) {
        //? if >=1.20 {
        return a;
        //?} else
        /*return a - 1;*/
    }

    /** The fixtures listening on universe {@code u} (0-based) of network {@code id}; null when there are none. */
    public static Collection<DMXConsumer> consumers(ServerLevel sl, UUID id, int u) {
        if (id == null) {
            return null;
        }
        //? if >=1.20 {
        DMXNetworkData data = DMXNetworkData.getInstance(sl.getServer().overworld());
        DMXNetwork net = data == null ? null : data.getNetwork(id);
        return net == null ? null : net.getConsumers(u);
        //?} else
        /*return SINGLE.equals(id) && u == 0 ? DMXNetworkData.getInstance().getConsumers() : null;*/
    }
}
