package dev.tonyd365.stagedesk.desk;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Effects: step (channels take turns at full), absolute (a parameter steps through set values) and
 * relative (a wave added to the channels' own values, spread across them). An effect runs on the
 * channels it was applied to until it is stopped.
 */
public final class Effects {

    public static final String[] TYPES = {"Step", "Absolute", "Relative"};
    public static final String[] PATTERNS = {"Sine", "Ramp", "Square", "Circle"};
    public static final int STEP = 0, ABSOLUTE = 1, RELATIVE = 2, SINE = 0, RAMP = 1, SQUARE = 2, CIRCLE = 3;
    /** Parameter choices for an effect: intensity, then DeskEngine params; "Color" steps red/green/blue together. */
    public static final String[] PARAMS = {"Intensity", "Pan", "Tilt", "Red", "Green", "Blue", "Focus", "Gobo", "Color"};
    public static final int P_COLOR = 8;
    static final int[][] COLORS = {{100, 0, 0}, {0, 100, 0}, {0, 0, 100}, {100, 100, 0}, {100, 0, 100}, {0, 100, 100}, {100, 100, 100}, {100, 50, 0}};

    public static final class Effect {
        public int type = RELATIVE, pattern = SINE, param, size = 50, cycle = 20, steps = 4;
    }

    public record Run(int effect, int[] chans, long start) {
    }

    public final TreeMap<Integer, Effect> effects = new TreeMap<>();
    public final List<Run> running = new ArrayList<>();
    public long ticks;

    public Effects() {
        put(1, RELATIVE, SINE, 0, 50, 20, 4);
        put(2, RELATIVE, CIRCLE, 1, 30, 40, 4);
        put(3, STEP, SINE, 0, 100, 20, 4);
        put(4, ABSOLUTE, SINE, P_COLOR, 100, 30, 3);
        put(5, RELATIVE, RAMP, 0, 100, 10, 4);
        put(6, RELATIVE, SQUARE, 0, 100, 2, 4);
    }

    private void put(int n, int type, int pattern, int param, int size, int cycle, int steps) {
        Effect e = new Effect();
        e.type = type;
        e.pattern = pattern;
        e.param = param;
        e.size = size;
        e.cycle = cycle;
        e.steps = steps;
        effects.put(n, e);
    }

    /** Starts effect n on the channels (replacing it where it already runs on them). */
    public void start(int n, int[] chans) {
        stop(n, chans);
        running.add(new Run(n, chans.clone(), ticks));
    }

    /** Stops effect n (or all, n < 0) on the channels (or all, null). */
    public void stop(int n, int[] chans) {
        List<Run> keep = new ArrayList<>();
        for (Run r : running) {
            if (n >= 0 && r.effect() != n) {
                keep.add(r);
                continue;
            }
            if (chans != null) {
                List<Integer> left = new ArrayList<>();
                for (int c : r.chans()) {
                    boolean in = false;
                    for (int x : chans) {
                        in |= x == c;
                    }
                    if (!in) {
                        left.add(c);
                    }
                }
                if (!left.isEmpty()) {
                    keep.add(new Run(r.effect(), left.stream().mapToInt(Integer::intValue).toArray(), r.start()));
                }
            }
        }
        running.clear();
        running.addAll(keep);
    }

    private static double wave(int pattern, double ph) {
        ph -= Math.floor(ph);
        return switch (pattern) {
            case RAMP -> ph * 2 - 1;
            case SQUARE -> ph < 0.5 ? 1 : -1;
            default -> Math.sin(ph * 2 * Math.PI);
        };
    }

    /**
     * The value of {@code what} (-1 intensity, else a parameter) of a channel with effects applied.
     * {@code base} is the value without effects (0-100).
     */
    public float apply(int ch, int what, float base) {
        float v = base;
        for (Run r : running) {
            Effect e = effects.get(r.effect());
            if (e == null) {
                continue;
            }
            int idx = -1;
            for (int i = 0; i < r.chans().length; i++) {
                if (r.chans()[i] == ch) {
                    idx = i;
                }
            }
            if (idx < 0) {
                continue;
            }
            double cyc = Math.max(1, e.cycle * 2);
            double ph = (ticks - r.start()) / cyc;
            boolean color = e.param == P_COLOR;
            int target = e.param == 0 ? -1 : color ? -2 : e.param - 1;
            switch (e.type) {
                case STEP -> {
                    if (what == -1) {
                        int step = (int) Math.floor(ph * e.steps) % Math.max(1, e.steps);
                        v = idx % Math.max(1, e.steps) == step ? e.size : 0;
                    }
                }
                case ABSOLUTE -> {
                    int step = (int) Math.floor(ph * e.steps) % Math.max(1, e.steps);
                    if (color && what >= DeskEngine.RED && what <= DeskEngine.BLUE) {
                        int s2 = (step + idx) % COLORS.length;
                        v = COLORS[s2][what - DeskEngine.RED] * e.size / 100F;
                    } else if (target == what) {
                        v = (float) ((step + idx) % e.steps) / Math.max(1, e.steps - 1) * e.size;
                    }
                }
                default -> {
                    double spread = r.chans().length > 1 ? (double) idx / r.chans().length : 0;
                    if (e.pattern == CIRCLE && (what == DeskEngine.PAN || what == DeskEngine.TILT) && (target == DeskEngine.PAN || target == DeskEngine.TILT)) {
                        double a = (ph + spread) * 2 * Math.PI;
                        v += (float) ((what == DeskEngine.PAN ? Math.sin(a) : Math.cos(a)) * e.size / 2);
                    } else if (target == what || color && what >= DeskEngine.RED && what <= DeskEngine.BLUE) {
                        double off = color ? (what - DeskEngine.RED) / 3.0 : 0;
                        v += (float) (wave(e.pattern, ph + spread + off) * e.size / 2);
                    }
                }
            }
        }
        return Math.max(0, Math.min(100, v));
    }

    /** Every channel an effect runs on, as {channel, effect}, by channel. */
    public List<int[]> channelRows() {
        List<int[]> r = new ArrayList<>();
        for (Run run : running) {
            for (int c : run.chans()) {
                r.add(new int[] {c, run.effect()});
            }
        }
        r.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        return r;
    }

    public boolean active() {
        return !running.isEmpty();
    }

    public void save(CompoundTag tag) {
        CompoundTag ef = new CompoundTag();
        effects.forEach((n, e) -> ef.putIntArray(Integer.toString(n), new int[] {e.type, e.pattern, e.param, e.size, e.cycle, e.steps}));
        tag.put("effects", ef);
        ListTag rl = new ListTag();
        for (Run r : running) {
            CompoundTag c = new CompoundTag();
            c.putInt("fx", r.effect());
            c.putIntArray("chans", r.chans());
            c.putLong("start", r.start());
            rl.add(c);
        }
        tag.put("fxRunning", rl);
        tag.putLong("fxTicks", ticks);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains("effects", Tag.TAG_COMPOUND)) {
            return;
        }
        effects.clear();
        CompoundTag ef = tag.getCompound("effects");
        for (String k : ef.getAllKeys()) {
            int[] a = ef.getIntArray(k);
            if (a.length == 6) {
                put(Integer.parseInt(k), a[0], a[1], a[2], a[3], a[4], a[5]);
            }
        }
        running.clear();
        for (Tag t : tag.getList("fxRunning", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            running.add(new Run(c.getInt("fx"), c.getIntArray("chans"), c.getLong("start")));
        }
        ticks = tag.getLong("fxTicks");
    }
}
