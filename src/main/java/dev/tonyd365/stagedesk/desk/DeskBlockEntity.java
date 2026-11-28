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

    public DeskBlockEntity(BlockPos pos, BlockState state) {
        super(StageDesk.DESK_BE, pos, state);
    }

    public UUID networkId() {
        return networkId;
    }

    public void setNetworkId(UUID id) {
        networkId = id;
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

    public void serverTick() {
        ticks++;
        if (engine.tick() && (ticks % 2 == 0 || !engine.fading())) {
            changed();
        }
        byte[] dmx = engine.dmx();
        if (lastDmx == null || !Arrays.equals(dmx, lastDmx) || ticks % 20 == 0) {
            send(dmx);
        }
    }

    private void send(byte[] dmx) {
        lastDmx = dmx;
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
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        engine.load(tag);
        networkId = tag.hasUUID("network") ? tag.getUUID("network") : null;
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
