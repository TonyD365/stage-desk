package dev.tonyd365.stagedesk.desk;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;

/**
 * A cue list on a fader, as Eos's playback faders: its own current and pending cue and its own fades. The fader is a
 * proportional master for the list's intensity; the go button runs the pending cue, the select button is Stop/Back.
 * Between playbacks the latest move takes precedence (LTP, Eos's default for cue lists).
 *
 * The cue is played by the same code as the master's ({@link CueRun}, {@link Fades}): follow and hang, link and loop with a
 * loop count, rate, curve, AllFade, category and discrete times, parts, down delay, the back time, preheat, mark and
 * assert, an Execute macro and effects that track through the cues all work for a fader's list too.
 */
public final class Playback {

    public final int list;
    public int current = -1, pending = -1;
    public final float[] play = new float[DeskEngine.CHANNELS];
    public final float[][] playP = new float[DeskEngine.CHANNELS][DeskEngine.NP];
    /** When this playback last moved each channel (the engine's move counter; 0 never): the latest wins. */
    public final long[] moved = new long[DeskEngine.CHANNELS];
    public final Fades fades = new Fades(play, playP);
    private final Map<Integer, Integer> loopsLeft = new HashMap<>();
    private int sinceGo, autoGoAt = -1;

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
        return fades.fading();
    }

    public boolean paused() {
        return fades.paused;
    }

    /** Runs cue {@code key} of the list in the given times (tenths): the cue's own for Go, the back time for Back. */
    public void fadeTo(DeskEngine e, int key, long stamp, int up, int down, int delay) {
        TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(list);
        DeskEngine.Cue c = cues == null ? null : cues.get(key);
        if (c == null) {
            return;
        }
        boolean ownTimes = up == c.up && down == c.down && delay == c.delay;
        if (c.allFade) {
            e.allFade(cues, key, ownTimes && c.rate != 100 && c.rate > 0 ? down * 100 / c.rate : down);
        }
        // {Link/Loop}: the linked cue goes to pending (a loop only so many times)
        pending = DeskEngine.linkAfter(cues, list, key, loopsLeft);
        Integer after = current < 0 ? null : cues.higherKey(current);
        boolean inSeq = after != null && after == key;
        fades.paused = false;
        if (c.asserted) {
            e.clearManual(c);
        }
        int longest = CueRun.run(e, fades, moved, stamp, cues, list, key, inSeq, up, down, delay);
        e.syncFx(list, cues, key);
        e.queueMacro(c.execMacro);
        current = key;
        sinceGo = 0;
        // follow counts from Go, hang from the end of the fade (a negative hang lets the next cue overlap)
        autoGoAt = c.follow >= 0 ? c.follow * 2 : c.hang != -1 ? Math.max(0, longest + c.hang * 2) : -1;
        if (!fades.fading()) {
            CueRun.mark(e, fades, cues, current);
        }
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
        Integer p = current < 0 ? cues.firstKey() : cues.higherKey(current);
        return p == null && e.listProp(list, DeskEngine.L_WRAP) ? cues.firstKey() : p;
    }

    public String go(DeskEngine e, long stamp) {
        if (fades.fading() && fades.paused) {
            fades.paused = false;
            return "List " + list + ": resumed";
        }
        Integer k = pending(e);
        if (k == null) {
            return "List " + list + ": no pending cue";
        }
        DeskEngine.Cue c = e.lists.get(list).get(k);
        fadeTo(e, k, stamp, c.up, c.down, c.delay);
        return "Go " + list + "/" + DeskEngine.cueName(k);
    }

    /** Stop/Back: holds a running fade, else goes back one cue in the back time. */
    public String stopBack(DeskEngine e, long stamp) {
        if (fades.fading() && !fades.paused) {
            fades.paused = true;
            return "List " + list + ": fade held";
        }
        TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(list);
        Integer prev = cues == null || current < 0 ? null : cues.lowerKey(current);
        autoGoAt = -1;
        if (prev == null) {
            // Eos: Back with nothing before the cue fades to Cue Out (every intensity to 0 in the back time)
            for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
                if (play[ch] > 0) {
                    moved[ch] = stamp;
                }
            }
            e.fadeAllOut(fades, e.backTime, false);
            e.syncFx(list, cues == null ? new TreeMap<>() : cues, null);
            current = -1;
            pending = -1;
            return "Back " + list + ": Cue Out";
        }
        fadeTo(e, prev, stamp, e.backTime, e.backTime, 0);
        autoGoAt = -1;
        return "Back " + list + "/" + DeskEngine.cueName(prev);
    }

    /** One tick (20 a second). */
    public boolean tick(DeskEngine e) {
        if (autoGoAt >= 0 && !fades.paused && ++sinceGo >= autoGoAt) {
            autoGoAt = -1;
            go(e, ++e.moveStamp);
            return true;
        }
        if (!fades.fading() || fades.paused) {
            return false;
        }
        fades.tick(1, e.userCurve);
        if (!fades.fading()) {
            TreeMap<Integer, DeskEngine.Cue> cues = e.lists.get(list);
            if (cues != null) {
                CueRun.mark(e, fades, cues, current);
            }
        }
        return true;
    }

    public void save(CompoundTag t) {
        t.putInt("list", list);
        t.putIntArray("state", new int[] {current, pending});
        long[] mv = moved.clone();
        t.putLongArray("moved", mv);
        fades.save(t, "fades");
    }

    /** Rebuilds a playback from its saved list and cue: it stands at that cue, with the fades that were running. */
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
        p.fades.load(t, "fades");
        return p;
    }
}
