package dev.tonyd365.stagedesk.desk;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The Show File Archive of the world, as on Eos: every desk in the world sees the same shows. Each show has a name and its
 * saved versions, newest first; every save adds a version stamped with the date and time.
 */
public final class ShowStore extends SavedData {

    /** Old numbered slots (before the archive), read once and moved into the archive as "Show n". */
    public static final int SLOTS = 8;
    private final CompoundTag archive;

    private ShowStore(CompoundTag archive) {
        this.archive = archive;
    }

    public static ShowStore get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(ShowStore::read, () -> new ShowStore(new CompoundTag()), "stagedesk_shows");
    }

    private static ShowStore read(CompoundTag t) {
        ShowStore s = new ShowStore(t.getCompound("archive"));
        CompoundTag old = t.getCompound("shows");
        for (String k : old.getAllKeys()) {
            CompoundTag o = old.getCompound(k);
            s.save("Show " + k, o.getCompound("show"), "imported");
        }
        return s;
    }

    /** Names in the archive, alphabetically. */
    public List<String> names() {
        List<String> l = new ArrayList<>(archive.getAllKeys());
        l.sort(String.CASE_INSENSITIVE_ORDER);
        return l;
    }

    /** Version time stamps of a show, newest first. */
    public List<String> versions(String name) {
        List<String> l = new ArrayList<>();
        ListTag v = archive.getList(name, Tag.TAG_COMPOUND);
        for (int i = v.size() - 1; i >= 0; i--) {
            l.add(v.getCompound(i).getString("ts"));
        }
        return l;
    }

    /** A saved version (0 = newest), or null. */
    public CompoundTag show(String name, int version) {
        ListTag v = archive.getList(name, Tag.TAG_COMPOUND);
        int i = v.size() - 1 - version;
        return i < 0 || i >= v.size() ? null : v.getCompound(i).getCompound("show");
    }

    /** Saves a new version of a show under its name. */
    public void save(String name, CompoundTag show, String stamp) {
        ListTag v = archive.getList(name, Tag.TAG_COMPOUND);
        CompoundTag e = new CompoundTag();
        e.putString("ts", stamp);
        e.put("show", show);
        v.add(e);
        archive.put(name, v);
        setDirty();
    }

    /** Deletes one version (or the whole show when it was the last). */
    public void delete(String name, int version) {
        ListTag v = archive.getList(name, Tag.TAG_COMPOUND);
        int i = v.size() - 1 - version;
        if (i >= 0 && i < v.size()) {
            v.remove(i);
        }
        if (v.isEmpty()) {
            archive.remove(name);
        } else {
            archive.put(name, v);
        }
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("archive", archive);
        return tag;
    }
}
