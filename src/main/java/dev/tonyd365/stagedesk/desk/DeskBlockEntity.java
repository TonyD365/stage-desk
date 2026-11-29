package dev.tonyd365.stagedesk.desk;

import dev.imabad.theatrical.dmx.DMXNetwork;
import dev.imabad.theatrical.dmx.DMXNetworkData;
import dev.tonyd365.stagedesk.StageDesk;
import java.util.Arrays;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The SD-1's show (on the front-left block). Outputs its universe to a Theatrical DMX network. */
public class DeskBlockEntity extends BlockEntity {

    public final DeskEngine engine = new DeskEngine();
    private UUID networkId;
    private byte[] lastDmx;
    private int ticks;
    /** Network dropdown: open, and the networks offered to the player who opened it. */
    public boolean netOpen;
    public final java.util.List<UUID> netIds = new java.util.ArrayList<>();
    public final java.util.List<String> netNames = new java.util.ArrayList<>();
    /** Name of the output network, for the closed dropdown. */
    public String netName = "";
    /** SD-X fader wing page (0-3: faders 1-10 ... 31-40). */
    public int xPage;
    /** SD-X target columns: the page (of ten) each shows. */
    public final int[] tkPage = new int[4];

    public boolean sdx() {
        return getBlockState().getBlock() instanceof SdxBlock;
    }

    public DeskBlockEntity(BlockPos pos, BlockState state) {
        super(StageDesk.DESK_BE, pos, state);
    }

    public UUID networkId() {
        return networkId;
    }

    public void setNetworkId(UUID id) {
        networkId = id;
        if (level instanceof ServerLevel sl) {
            DMXNetwork n = DMXNetworkData.getInstance(sl.getServer().overworld()).getNetwork(id);
            netName = n == null ? "" : n.name();
        }
        changed();
    }

    /**
     * Patches the Theatrical fixtures on the output universe: the channel already at a fixture's
     * start address (else the first unpatched one) gets the matching type, and channels inside its
     * footprint are unpatched.
     */
    public void autoPatch() {
        DMXNetwork net = networkId == null || !(level instanceof ServerLevel sl) ? null
                : DMXNetworkData.getInstance(sl.getServer().overworld()).getNetwork(networkId);
        var consumers = net == null ? null : net.getConsumers(engine.universe);
        int done = 0;
        if (consumers != null) {
            for (var c : java.util.List.copyOf(consumers)) {
                String id = String.valueOf(c.getFixtureId());
                int t = 0;
                for (int i = 0; i < DeskEngine.LIBRARY.size(); i++) {
                    if (id.equals(DeskEngine.LIBRARY.get(i).fixtureId())) {
                        t = i;
                    }
                }
                int start = Math.max(1, c.getChannelStart());
                int ch = -1;
                for (int i = 0; i < DeskEngine.CHANNELS && ch < 0; i++) {
                    if (engine.patch[i] == start) {
                        ch = i;
                    }
                }
                for (int i = 0; i < DeskEngine.CHANNELS && ch < 0; i++) {
                    if (engine.patch[i] == 0) {
                        ch = i;
                    }
                }
                if (ch < 0) {
                    continue;
                }
                engine.patch[ch] = start;
                engine.type[ch] = t;
                int len = DeskEngine.LIBRARY.get(t).slots().length;
                for (int i = 0; i < DeskEngine.CHANNELS; i++) {
                    if (i != ch && engine.patch[i] >= start && engine.patch[i] < start + len) {
                        engine.patch[i] = 0;
                    }
                }
                done++;
            }
        }
        engine.message = "Auto Patch: " + done + " fixture" + (done == 1 ? "" : "s");
        changed();
    }

    /** Names of the show files in the world (slot - 1), for the File display. */
    public final String[] showNames = new String[ShowStore.SLOTS];

    /** File display: saves this desk's show into a slot of the world, or loads it back. */
    public void showFile(int slot, boolean load) {
        if (slot < 1 || slot > ShowStore.SLOTS || !(level instanceof ServerLevel sl)) {
            return;
        }
        ShowStore store = ShowStore.get(sl);
        if (load) {
            CompoundTag show = store.show(slot);
            if (show == null) {
                engine.message = "Error: show slot " + slot + " is empty";
            } else {
                engine.load(show.getCompound("show"));
                engine.message = "Loaded show " + slot;
            }
        } else {
            CompoundTag show = new CompoundTag();
            CompoundTag body = new CompoundTag();
            engine.save(body, true);
            show.put("show", body);
            show.putString("name", "Show " + slot + "  (" + engine.cues.size() + " cues, " + engine.groups.size() + " groups)");
            store.put(slot, show);
            engine.message = "Saved show " + slot;
        }
        refreshShows();
        changed();
    }

    private void refreshShows() {
        if (level instanceof ServerLevel sl) {
            ShowStore store = ShowStore.get(sl);
            for (int i = 0; i < ShowStore.SLOTS; i++) {
                CompoundTag s = store.show(i + 1);
                showNames[i] = s == null ? "" : s.getString("name");
            }
        }
    }

    /** Networks a player may send DMX on: public ones and those where they have the send role. */
    public static boolean maySend(DMXNetwork n, net.minecraft.world.entity.player.Player p) {
        return n.mode() == dev.imabad.theatrical.dmx.DMXNetworkMode.PUBLIC || p != null && n.canSendDMX(p.getUUID());
    }

    /** Opens (listing the player's networks) or closes the network dropdown. */
    public void toggleNetworks(net.minecraft.world.entity.player.Player p) {
        netOpen = !netOpen;
        netIds.clear();
        netNames.clear();
        if (netOpen && level instanceof ServerLevel sl) {
            for (DMXNetwork n : DMXNetworkData.getInstance(sl.getServer().overworld()).getAllNetworks()) {
                if (maySend(n, p) && netIds.size() < 8) {
                    netIds.add(n.id());
                    netNames.add(n.name());
                }
            }
            engine.message = netIds.isEmpty() ? "No DMX network you can send on" : "Pick a DMX network";
        }
        changed();
    }

    /** Picks network {@code i} of the open list; the permission is checked here, never per tick. */
    public void pickNetwork(int i, net.minecraft.world.entity.player.Player p) {
        if (!netOpen || i >= netIds.size() || !(level instanceof ServerLevel sl)) {
            return;
        }
        DMXNetwork n = DMXNetworkData.getInstance(sl.getServer().overworld()).getNetwork(netIds.get(i));
        netOpen = false;
        if (n != null && maySend(n, p)) {
            setNetworkId(n.id());
            engine.message = "Output network: " + n.name();
        } else {
            engine.message = "Error: you can't send on that network";
        }
        changed();
    }

    /** The DMX bytes last sent (null before the first send). */
    public byte[] lastDmx() {
        return lastDmx;
    }

    /** Saves the change and sends the desk to the players watching it. */
    public void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    /** Fixtures on the output universe as seen from the desk: x, z (1/16 block, desk frame), channel; for the 3D View. */
    public int[] rig = new int[0];
    public int consumers, sends;

    public void serverTick() {
        ticks++;
        engine.dayTime(level.getDayTime());
        if (ticks % 40 == 0) {
            scanRig();
        }
        if (engine.tick() && (ticks % 4 == 0 || !engine.fading() && !engine.fx.active())) {
            changed();
        }
        byte[] dmx = engine.dmxGlide();
        if (lastDmx == null || !Arrays.equals(dmx, lastDmx) || ticks % 20 == 0) {
            send(dmx);
        }
    }

    private void scanRig() {
        if (networkId == null || !(level instanceof ServerLevel sl)) {
            return;
        }
        DMXNetwork net = DMXNetworkData.getInstance(sl.getServer().overworld()).getNetwork(networkId);
        var cs = net == null ? null : net.getConsumers(engine.universe);
        java.util.List<Integer> r = new java.util.ArrayList<>();
        consumers = cs == null ? 0 : cs.size();
        if (cs != null) {
            for (var c : java.util.List.copyOf(cs)) {
                if (c instanceof BlockEntity b) {
                    int ch = -1;
                    for (int i = 0; i < DeskEngine.CHANNELS; i++) {
                        if (engine.patch[i] == Math.max(1, c.getChannelStart())) {
                            ch = i;
                        }
                    }
                    r.add(b.getBlockPos().getX() - worldPosition.getX());
                    r.add(b.getBlockPos().getZ() - worldPosition.getZ());
                    r.add(ch);
                }
            }
        }
        int[] n = r.stream().mapToInt(Integer::intValue).toArray();
        if (!java.util.Arrays.equals(n, rig)) {
            rig = n;
            changed();
        }
    }

    private void send(byte[] dmx) {
        lastDmx = dmx;
        sends++;
        if (networkId == null || !(level instanceof ServerLevel sl)) {
            return;
        }
        DMXNetworkData data = DMXNetworkData.getInstance(sl.getServer().overworld());
        DMXNetwork net = data == null ? null : data.getNetwork(networkId);
        // Theatrical returns null for a universe nothing is patched on
        java.util.Collection<dev.imabad.theatrical.api.dmx.DMXConsumer> consumers = net == null ? null : net.getConsumers(engine.universe);
        if (consumers != null) {
            for (var c : java.util.List.copyOf(consumers)) {
                c.consume(dmx);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        engine.save(tag, true);
        if (networkId != null) {
            tag.putUUID("network", networkId);
        }
        tag.putString("netName", netName);
        tag.putInt("xPage", xPage);
        tag.putIntArray("tkPage", tkPage);
        tag.putIntArray("rig", rig);
        tag.putInt("consumers", consumers);
        if (showNames[0] == null) {
            refreshShows();
        }
        for (int i = 0; i < ShowStore.SLOTS; i++) {
            tag.putString("show" + i, showNames[i] == null ? "" : showNames[i]);
        }
        tag.putBoolean("netOpen", netOpen);
        net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < netIds.size(); i++) {
            CompoundTag c = new CompoundTag();
            c.putUUID("id", netIds.get(i));
            c.putString("name", netNames.get(i));
            l.add(c);
        }
        tag.put("netList", l);
    }

    /** Bumped each time the desk's data arrives or changes (the client redraws its kept picture then). */
    public int version;

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        version++;
        engine.load(tag);
        networkId = tag.hasUUID("network") ? tag.getUUID("network") : null;
        netName = tag.getString("netName");
        xPage = tag.getInt("xPage");
        int[] tp = tag.getIntArray("tkPage");
        System.arraycopy(tp, 0, tkPage, 0, Math.min(tp.length, tkPage.length));
        rig = tag.getIntArray("rig");
        consumers = tag.getInt("consumers");
        for (int i = 0; i < ShowStore.SLOTS; i++) {
            showNames[i] = tag.getString("show" + i);
        }
        netOpen = tag.getBoolean("netOpen");
        netIds.clear();
        netNames.clear();
        for (net.minecraft.nbt.Tag t : tag.getList("netList", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            netIds.add(c.getUUID("id"));
            netNames.add(c.getString("name"));
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
