package dev.tonyd365.stagedesk.desk;

import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;

/**
 * A cue list on a fader, as Eos's playback faders: its own current and pending cue and its own fade. The fader is a
 * proportional master for the list's intensity; the go button runs the pending cue, the select button is Stop/Back.
 * Between playbacks the latest move takes precedence (LTP, Eos's default for cue lists).
 */
public final class Playback {

    public final int list;
    public int current = -1, pending = -1;
    public final float[] play = new float[DeskEngine.CHANNELS];
    public final float[][] playP = new float[DeskEngine.CHANNELS][DeskEngine.NP];
    /** When this playback last moved each channel (the engine's move counter; 0 never): the latest wins. */
    public final long[] moved = new long[DeskEngine.CHANNELS];
    private final float[] from = new float[DeskEngine.CHANNELS], to = new float[DeskEngine.CHANNELS];
    private final float[][] fromP = new float[DeskEngine.CHANNELS][DeskEngine.NP], toP = new float[DeskEngine.CHANNELS][DeskEngine.NP];
    private int up, down, delay, ticks;
    private float elapsed;
    public boolean paused;

    public Playback(int list) {
        this.list = list;
        for (float[] p : playP) {
            System.arraycopy(homeF(), 0, p, 0, DeskEngine.NP);
        }
    }

    private static float[] homeF() {
        float[] h = new float[DeskEngine.NP];
        for (int q = 0; q < DeskEngine.NP; q++) {
            h[q] = DeskEngine.HOME[q];
        }
        return h;
    }

    public boolean fading() {
        return ticks > 0 && elapsed < ticks;
    }

    public float progress() {
        return ticks <= 0 ? 1 : Math.min(1, elapsed / ticks);
    }

    /** Fades to {@code key} of the list in the cue's own times (scaled by its rate). */
    public void fadeTo(DeskEngine e, int key, long stamp) {
        TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(list);
        DeskEngine.Cue c = cues == null ? null : cues.get(key);
        if (c == null) {
            return;
        }
        int r = Math.max(1, c.rate);
        up = c.up * 200 / r;
        down = c.down * 200 / r;
        delay = c.delay * 200 / r;
        for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
            from[ch] = play[ch];
            to[ch] = e.trackedLevel(cues, key, ch);
            boolean moves = c.expl[ch] || c.asserted;
            for (int q = 0; q < DeskEngine.NP; q++) {
                fromP[ch][q] = playP[ch][q];
                toP[ch][q] = e.trackedParam(cues, key, ch, q);
                moves |= c.explP[ch * DeskEngine.NP + q];
            }
            // an out-of-sequence cue (or the first one) takes every channel it holds; in sequence only its moves
            if (moves || current < 0 || key != nextAfter(cues, current)) {
                if (moves || to[ch] > 0) {
                    moved[ch] = stamp;
                }
            }
        }
        ticks = Math.max(1, delay + Math.max(up, down));
        elapsed = 0;
        paused = false;
        current = key;
        pending = c.linkKey >= 0 && (c.linkList < 0 || c.linkList == list) && cues.containsKey(c.linkKey) ? c.linkKey : -1;
    }

    private static Integer nextAfter(TreeMap<Integer, DeskEngine.Cue> cues, int k) {
        Integer n = cues.higherKey(k);
        return n == null ? Integer.MIN_VALUE : n;
    }

    /** The cue Go runs next. */
    public Integer pending(DeskEngine e) {
        TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(list);
        if (cues == null || cues.isEmpty()) {
            return null;
        }
        if (pending >= 0 && cues.containsKey(pending)) {
            return pending;
        }
        return current < 0 ? cues.firstKey() : cues.higherKey(current);
    }

    public String go(DeskEngine e, long stamp) {
        if (fading() && paused) {
            paused = false;
            return "List " + list + ": resumed";
        }
        Integer k = pending(e);
        if (k == null) {
            return "List " + list + ": no pending cue";
        }
        fadeTo(e, k, stamp);
        return "Go " + list + "/" + DeskEngine.cueName(k);
    }

    /** Stop/Back: holds a running fade, else goes back one cue. */
    public String stopBack(DeskEngine e, long stamp) {
        if (fading() && !paused) {
            paused = true;
            return "List " + list + ": fade held";
        }
        TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(list);
        Integer prev = cues == null || current < 0 ? null : cues.lowerKey(current);
        if (prev == null) {
            // Eos: Back with nothing before the cue fades to Cue Out (every intensity to 0 in the back time)
            up = down = e.backTime * 2;
            delay = 0;
            for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
                from[ch] = play[ch];
                to[ch] = 0;
                fromP[ch] = playP[ch].clone();
                toP[ch] = playP[ch].clone();
                if (play[ch] > 0) {
                    moved[ch] = stamp;
                }
            }
            ticks = Math.max(1, up);
            elapsed = 0;
            paused = false;
            current = -1;
            pending = -1;
            return "Back " + list + ": Cue Out";
        }
        fadeTo(e, prev, stamp);
        return "Back " + list + "/" + DeskEngine.cueName(prev);
    }

    /** One tick (20 a second). */
    public boolean tick() {
        if (!fading() || paused) {
            return false;
        }
        elapsed = Math.min(ticks, elapsed + 1);
        for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
            boolean dn = to[ch] < from[ch];
            float t = part(elapsed, delay, dn ? down : up);
            play[ch] = from[ch] + (to[ch] - from[ch]) * t;
            float tp = part(elapsed, delay, up);
            for (int q = 0; q < DeskEngine.NP; q++) {
                playP[ch][q] = fromP[ch][q] + (toP[ch][q] - fromP[ch][q]) * tp;
            }
        }
        return true;
    }

    private static float part(float el, int delay, int dur) {
        if (el < delay) {
            return 0;
        }
        return dur <= 0 ? 1 : Math.min(1, (el - delay) / dur);
    }

    public void save(CompoundTag t) {
        t.putInt("list", list);
        t.putIntArray("state", new int[] {current, pending});
        long[] mv = moved.clone();
        t.putLongArray("moved", mv);
    }

    /** Rebuilds a playback from its saved list and cue: it stands at that cue (no fade). */
    public static Playback load(DeskEngine e, CompoundTag t) {
        Playback p = new Playback(t.getInt("list"));
        int[] st = t.getIntArray("state");
        p.current = st.length == 2 ? st[0] : -1;
        p.pending = st.length == 2 ? st[1] : -1;
        long[] mv = t.getLongArray("moved");
        System.arraycopy(mv, 0, p.moved, 0, Math.min(mv.length, DeskEngine.CHANNELS));
        TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(p.list);
        if (cues != null && p.current >= 0 && cues.containsKey(p.current)) {
            for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
                p.play[ch] = e.trackedLevel(cues, p.current, ch);
                for (int q = 0; q < DeskEngine.NP; q++) {
                    p.playP[ch][q] = e.trackedParam(cues, p.current, ch, q);
                }
            }
        }
        return p;
    }
}
