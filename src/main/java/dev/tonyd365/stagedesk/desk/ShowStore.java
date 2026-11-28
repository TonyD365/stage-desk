package dev.tonyd365.stagedesk.desk;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Show files kept in the world save: slot number to a whole desk show. */
public final class ShowStore extends SavedData {

    public static final int SLOTS = 8;
    private final CompoundTag shows;

    private ShowStore(CompoundTag shows) {
        this.shows = shows;
    }

    public static ShowStore get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(t -> new ShowStore(t.getCompound("shows")), () -> new ShowStore(new CompoundTag()), "stagedesk_shows");
    }

    public CompoundTag show(int slot) {
        return shows.contains(Integer.toString(slot)) ? shows.getCompound(Integer.toString(slot)) : null;
    }

    public void put(int slot, CompoundTag show) {
        shows.put(Integer.toString(slot), show);
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("shows", shows);
        return tag;
    }
}
