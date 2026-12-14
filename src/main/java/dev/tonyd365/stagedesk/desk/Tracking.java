package dev.tonyd365.stagedesk.desk;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Moving lights that follow a player (modelled on Eos Focus Points and RTTrP trackables).
 *
 * <p>Every player who has been online is a <b>trackable</b>, numbered in the order they were first seen. A <b>Focus Point</b> is
 * a place in the world: fixed (x, y, z) or linked to a trackable, with a height above the player's feet. Channels sent to a
 * Focus Point (effect 9000 + n, see {@link Effects#TRACK_BASE}) get Pan and Tilt computed from the patched position of their
 * fixture each tick. Pan 0 degrees is the way the block faces, positive clockwise seen from above; Tilt 0 is level, positive
 * looking down.
 */
public final class Tracking {

    public static final class Point {
        public double x, y, z;
        /** The trackable this point follows, 0 = fixed. */
        public int track;
        /** Height above the feet of the player followed (blocks). */
        public double height = 1.2;
        public String label = "";
    }

    public static final class Trackable {
        public int num;
        public String name = "";
        public UUID id;
        public double x, y, z;
        public boolean online;
    }

    public final TreeMap<Integer, Point> points = new TreeMap<>();
    public final TreeMap<Integer, Trackable> trackables = new TreeMap<>();
    /** The Focus Point the command line works on, 0 none. */
    public int cur;
    /** Where the operator stands (Record Focus Point puts a fixed point here). */
    public double opX, opY, opZ;
    public boolean opKnown;
    /** The desk's position, for the Trackables list's distance. */
    public double deskX, deskY, deskZ;

    /** Position of each channel's fixture (x, y, z of the beam origin, yaw of the way it faces); null where unknown. */
    public final double[][] fixture = new double[DeskEngine.CHANNELS][];
    /** What each channel was last told (pan, tilt in percent), kept when the player is gone or out of reach. */
    private final float[][] held = new float[DeskEngine.CHANNELS][];
    private final DeskEngine e;

    public Tracking(DeskEngine e) {
        this.e = e;
    }

    /** The online players, as the block entity sees them: refreshes the trackables (numbers stay with the player). */
    public void players(List<UUID> ids, List<String> names, List<double[]> pos) {
        for (Trackable t : trackables.values()) {
            t.online = false;
        }
        for (int i = 0; i < ids.size(); i++) {
            Trackable t = null;
            for (Trackable x : trackables.values()) {
                if (x.id != null && x.id.equals(ids.get(i))) {
                    t = x;
                }
            }
            if (t == null) {
                t = new Trackable();
                t.num = trackables.isEmpty() ? 1 : trackables.lastKey() + 1;
                t.id = ids.get(i);
                trackables.put(t.num, t);
            }
            t.name = names.get(i);
            t.x = pos.get(i)[0];
            t.y = pos.get(i)[1];
            t.z = pos.get(i)[2];
            t.online = true;
        }
    }

    public Trackable byName(String n) {
        for (Trackable t : trackables.values()) {
            if (t.name.equalsIgnoreCase(n)) {
                return t;
            }
        }
        return null;
    }

    /** What a Focus Point looks at, as text: "Track 2 (Steve) +1.2", "Fixed 10 / 64 / -3". */
    public String describe(int n) {
        Point p = points.get(n);
        if (p == null) {
            return "";
        }
        if (p.track > 0) {
            Trackable t = trackables.get(p.track);
            return "Track " + p.track + (t == null ? "" : " (" + t.name + ")") + " +" + fmt(p.height);
        }
        return "Fixed " + fmt(p.x) + " / " + fmt(p.y) + " / " + fmt(p.z);
    }

    public static String fmt(double d) {
        return d == Math.rint(d) ? Long.toString((long) d) : String.format("%.1f", d);
    }

    /** The place Focus Point p looks at now, or null (a followed player who is not online: the last place seen is used). */
    public double[] target(Point p) {
        if (p.track > 0) {
            Trackable t = trackables.get(p.track);
            return t == null ? null : new double[] {t.x, t.y + p.height, t.z};
        }
        return new double[] {p.x, p.y, p.z};
    }

    /** Pan and Tilt (degrees) of a fixture at {@code f} (x, y, z, facing yaw) to look at {@code t}. */
    public static double[] angles(double[] f, double[] t) {
        double dx = t[0] - f[0], dy = t[1] - f[1], dz = t[2] - f[2];
        double yaw = Math.toDegrees(Math.atan2(-dx, dz));
        double pan = ((yaw - f[3]) % 360 + 540) % 360 - 180;
        double tilt = Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)));
        return new double[] {pan, tilt};
    }

    /** The Pan (what 0) or Tilt (what 1) of channel ch in percent to look at Focus Point fp; the held value when it cannot. */
    public float aim(int ch, int fp, int what, float v) {
        Point p = points.get(fp);
        double[] f = fixture[ch];
        if (p == null || f == null || !e.fixture(ch).has(what == 0 ? DeskEngine.PAN : DeskEngine.TILT)) {
            return v;
        }
        return aimAt(ch, target(p), what, v);
    }

    /** As {@link #aim} for a point in space instead of a Focus Point. */
    public float aimAt(int ch, double[] t, int what, float v) {
        double[] f = fixture[ch];
        if (f == null || !e.fixture(ch).has(what == 0 ? DeskEngine.PAN : DeskEngine.TILT)) {
            return v;
        }
        float[] h = held[ch];
        if (t == null) {
            return h == null ? v : h[what];
        }
        double[] a = angles(f, t);
        int q = what == 0 ? DeskEngine.PAN : DeskEngine.TILT;
        double[] r = e.unitRange(ch, q);
        double deg = a[what];
        if (what == 0) {
            // the fixture may turn past 180 degrees: take the way round that fits its range
            if (deg < r[0]) {
                deg += 360;
            } else if (deg > r[1]) {
                deg -= 360;
            }
        }
        if (deg < r[0] || deg > r[1]) {
            // out of reach: stay where it was
            return h == null ? v : h[what];
        }
        float pct = (float) ((deg - r[0]) / (r[1] - r[0]) * 100);
        if (h == null) {
            h = new float[] {50, 50};
            held[ch] = h;
        }
        h[what] = pct;
        return pct;
    }

    // ---- saving ----

    public void save(CompoundTag tag) {
        ListTag pl = new ListTag();
        points.forEach((n, p) -> {
            CompoundTag c = new CompoundTag();
            c.putInt("n", n);
            c.putDouble("x", p.x);
            c.putDouble("y", p.y);
            c.putDouble("z", p.z);
            c.putInt("track", p.track);
            c.putDouble("h", p.height);
            c.putString("label", p.label);
            pl.add(c);
        });
        tag.put("fpoints", pl);
        ListTag tl = new ListTag();
        trackables.forEach((n, t) -> {
            CompoundTag c = new CompoundTag();
            c.putInt("n", n);
            c.putString("name", t.name);
            if (t.id != null) {
                c.putUUID("id", t.id);
            }
            c.putDouble("x", t.x);
            c.putDouble("y", t.y);
            c.putDouble("z", t.z);
            tl.add(c);
        });
        tag.put("trackables", tl);
    }

    public void load(CompoundTag tag) {
        points.clear();
        trackables.clear();
        for (Tag g : tag.getList("fpoints", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) g;
            Point p = new Point();
            p.x = c.getDouble("x");
            p.y = c.getDouble("y");
            p.z = c.getDouble("z");
            p.track = c.getInt("track");
            p.height = c.contains("h") ? c.getDouble("h") : 1.2;
            p.label = c.getString("label");
            points.put(c.getInt("n"), p);
            e.fx.ensureTrack(c.getInt("n"));
        }
        for (Tag g : tag.getList("trackables", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) g;
            Trackable t = new Trackable();
            t.num = c.getInt("n");
            t.name = c.getString("name");
            t.id = c.hasUUID("id") ? c.getUUID("id") : null;
            t.x = c.getDouble("x");
            t.y = c.getDouble("y");
            t.z = c.getDouble("z");
            trackables.put(t.num, t);
        }
    }

    /** Channels that follow Focus Point fp now. */
    public List<Integer> followers(int fp) {
        List<Integer> l = new ArrayList<>();
        for (var r : e.fx.running) {
            if (r.effect() == Effects.TRACK_BASE + fp) {
                for (int c : r.chans()) {
                    l.add(c);
                }
            }
        }
        return l;
    }
}
