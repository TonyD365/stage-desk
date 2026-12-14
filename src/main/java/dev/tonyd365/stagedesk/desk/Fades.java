package dev.tonyd365.stagedesk.desk;

import net.minecraft.nbt.CompoundTag;

/**
 * The running fades of one playback (the master or a fader's cue list): every channel intensity and every parameter has its
 * OWN fade (from, to, start, delay, duration, curve). A Go only (re)starts the fades of the values the cue moves; every
 * other fade runs on to its end in its own time. A new move on a value that is mid-fade redirects from where it is now.
 * The values themselves live in the arrays given at construction ({@code out} intensity, {@code outP} parameters).
 */
public final class Fades {

    /** The shape of a fade curve: output 0-100 for input 0-100 (the desk's built-in and user curves). */
    public interface CurveFn {
        float out(int curve, float v);
    }


    private static final int CH = DeskEngine.CHANNELS, NP = DeskEngine.NP;

    public final float[] out;
    public final float[][] outP;
    private final boolean[] iAct = new boolean[CH];
    private final float[] iFrom = new float[CH], iTo = new float[CH], iStart = new float[CH], iDelay = new float[CH], iDur = new float[CH];
    private final int[] iCurve = new int[CH];
    private final boolean[] pAct = new boolean[CH * NP];
    private final float[] pFrom = new float[CH * NP], pTo = new float[CH * NP], pStart = new float[CH * NP], pDelay = new float[CH * NP],
        pDur = new float[CH * NP];
    /** Colour path per channel (0 straight RGB, 1 hue circle, 2 via a colour) and its via colour. */
    private final int[] path = new int[CH];
    private final boolean[] hueRev = new boolean[CH];
    private final float[][] via = new float[CH][3];
    private float clock;
    private int active;
    /** Stop/Back held every running fade. */
    public boolean paused;
    /** Go To Cue {At} n: new moves go only this far (0-1) from where they start. */
    public float partial = 1;

    public Fades(float[] out, float[][] outP) {
        this.out = out;
        this.outP = outP;
    }

    /** Whether any value is still fading. */
    public boolean fading() {
        return active > 0;
    }

    public boolean fadingI(int ch) {
        return iAct[ch];
    }

    public boolean fadingP(int ch, int q) {
        return pAct[ch * NP + q];
    }

    /** Where the intensity is heading (its value when it does not fade). */
    public float targetI(int ch) {
        return iAct[ch] ? iTo[ch] : out[ch];
    }

    public float targetP(int ch, int q) {
        return pAct[ch * NP + q] ? pTo[ch * NP + q] : outP[ch][q];
    }

    /** Ticks left until every running fade is done. */
    public float remaining() {
        float r = 0;
        for (int i = 0; i < CH; i++) {
            if (iAct[i]) {
                r = Math.max(r, iStart[i] + iDelay[i] + iDur[i] - clock);
            }
        }
        for (int i = 0; i < CH * NP; i++) {
            if (pAct[i]) {
                r = Math.max(r, pStart[i] + pDelay[i] + pDur[i] - clock);
            }
        }
        return r;
    }

    private void setIAct(int ch, boolean on) {
        if (iAct[ch] != on) {
            iAct[ch] = on;
            active += on ? 1 : -1;
        }
    }

    private void setPAct(int k, boolean on) {
        if (pAct[k] != on) {
            pAct[k] = on;
            active += on ? 1 : -1;
        }
    }

    /** Starts (or redirects, from the value it has now) the intensity fade of a channel. Times in ticks, curve -1 none. */
    public void moveI(int ch, float to, float delay, float dur, int curve) {
        if (partial < 1) {
            to = out[ch] + (to - out[ch]) * partial;
        }
        if (delay + dur <= 1) {
            snapI(ch, to);
            return;
        }
        iFrom[ch] = out[ch];
        iTo[ch] = to;
        iStart[ch] = clock;
        iDelay[ch] = delay;
        iDur[ch] = dur;
        iCurve[ch] = curve;
        setIAct(ch, true);
    }

    public void moveP(int ch, int q, float to, float delay, float dur) {
        int k = ch * NP + q;
        if (partial < 1) {
            to = outP[ch][q] + (to - outP[ch][q]) * partial;
        }
        if (delay + dur <= 1) {
            snapP(ch, q, to);
            return;
        }
        pFrom[k] = outP[ch][q];
        pTo[k] = to;
        pStart[k] = clock;
        pDelay[k] = delay;
        pDur[k] = dur;
        setPAct(k, true);
    }

    /** The colour path of the channel's colour fades that start now (0 straight, 1 hue circle, 2 via {@code v}). */
    public void setPath(int ch, int p, int[] v) {
        hueRev[ch] = p == 3;
        if (p == 3 || p == 7) {
            p = p == 3 ? 1 : 2;
            if (p == 2) {
                v = new int[] {70, 70, 70}; // desaturate through a pale grey
            }
        } else if (p >= 4 && p <= 6) {
            v = p == 4 ? new int[] {100, 100, 100} : p == 5 ? new int[] {0, 0, 0} : new int[] {50, 50, 50};
            p = 2;
        }
        path[ch] = p;
        if (p == 2) {
            for (int k = 0; k < 3; k++) {
                via[ch][k] = v[k];
            }
        }
    }

    /** Sets the value now and ends its fade. */
    public void snapI(int ch, float v) {
        out[ch] = v;
        setIAct(ch, false);
    }

    public void snapP(int ch, int q, float v) {
        outP[ch][q] = v;
        setPAct(ch * NP + q, false);
    }

    /** Ends the fade of a parameter where it stands. */
    public void holdP(int ch, int q) {
        setPAct(ch * NP + q, false);
    }

    /** Ends every fade where it stands. */
    public void clear() {
        for (int i = 0; i < CH; i++) {
            iAct[i] = false;
        }
        for (int i = 0; i < CH * NP; i++) {
            pAct[i] = false;
        }
        active = 0;
        paused = false;
    }

    /** Ends every fade at its target. */
    public void finish() {
        for (int i = 0; i < CH; i++) {
            if (iAct[i]) {
                out[i] = iTo[i];
            }
        }
        for (int i = 0; i < CH * NP; i++) {
            if (pAct[i]) {
                outP[i / NP][i % NP] = pTo[i];
            }
        }
        clear();
    }

    private static float part(float el, float delay, float dur) {
        if (el < delay) {
            return 0;
        }
        return dur <= 0 ? 1 : Math.min(1, (el - delay) / dur);
    }

    /** One tick; {@code factor} scales the time (the rate wheel). True if a value moved. */
    public boolean tick(float factor, CurveFn curves) {
        if (active == 0 || paused) {
            return false;
        }
        clock += factor;
        for (int ch = 0; ch < CH; ch++) {
            if (iAct[ch]) {
                float el = clock - iStart[ch];
                float t = part(el, iDelay[ch], iDur[ch]);
                if (iCurve[ch] >= 0) {
                    t = curves.out(iCurve[ch], t * 100) / 100F;
                }
                out[ch] = iFrom[ch] + (iTo[ch] - iFrom[ch]) * t;
                if (el >= iDelay[ch] + iDur[ch]) {
                    out[ch] = iTo[ch];
                    setIAct(ch, false);
                }
            }
            boolean pathed = false;
            for (int q = 0; q < NP; q++) {
                int k = ch * NP + q;
                if (!pAct[k]) {
                    continue;
                }
                float el = clock - pStart[k];
                float t = part(el, pDelay[k], pDur[k]);
                outP[ch][q] = pFrom[k] + (pTo[k] - pFrom[k]) * t;
                pathed |= path[ch] != 0 && q >= DeskEngine.RED && q <= DeskEngine.BLUE;
                if (el >= pDelay[k] + pDur[k]) {
                    outP[ch][q] = pTo[k];
                    setPAct(k, false);
                }
            }
            if (pathed) {
                colourPath(ch);
            }
        }
        return true;
    }

    /** The colour (R G B, 0-100) {@code tp} (0-1) of the way along a colour path: 0 straight, 1 around the hue circle (the long way
     * when {@code rev}), 2 through the colour {@code via}. The colour fades and the Color Path display use the same maths. */
    public static float[] pathAt(int path, boolean rev, float[] via, float[] from, float[] to, float tp) {
        float[] r = new float[3];
        if (path == 2) {
            for (int c = 0; c < 3; c++) {
                float v = via[c];
                r[c] = tp < 0.5F ? from[c] + (v - from[c]) * tp * 2 : v + (to[c] - v) * (tp * 2 - 1);
            }
        } else if (path == 1) {
            float[] a = java.awt.Color.RGBtoHSB(Math.round(from[0] * 2.55F), Math.round(from[1] * 2.55F), Math.round(from[2] * 2.55F), null);
            float[] z = java.awt.Color.RGBtoHSB(Math.round(to[0] * 2.55F), Math.round(to[1] * 2.55F), Math.round(to[2] * 2.55F), null);
            float dh = z[0] - a[0];
            dh -= Math.round(dh);
            if (rev) {
                dh = dh > 0 ? dh - 1 : dh + 1;
            }
            int c = java.awt.Color.HSBtoRGB(a[0] + dh * tp, a[1] + (z[1] - a[1]) * tp, a[2] + (z[2] - a[2]) * tp);
            r[0] = ((c >> 16) & 255) / 2.55F;
            r[1] = ((c >> 8) & 255) / 2.55F;
            r[2] = (c & 255) / 2.55F;
        } else {
            for (int c = 0; c < 3; c++) {
                r[c] = from[c] + (to[c] - from[c]) * tp;
            }
        }
        return r;
    }

    /** The path and via colour as {@link #setPath} would store them for a path number (0-7) and a user via colour. */
    public static Object[] resolvePath(int p, int[] v) {
        boolean rev = p == 3;
        if (p == 3 || p == 7) {
            p = p == 3 ? 1 : 2;
            if (p == 2) {
                v = new int[] {70, 70, 70};
            }
        } else if (p >= 4 && p <= 6) {
            v = p == 4 ? new int[] {100, 100, 100} : p == 5 ? new int[] {0, 0, 0} : new int[] {50, 50, 50};
            p = 2;
        }
        return new Object[] {p, rev, v};
    }

    /** A colour fade that does not go straight: through the user's via colour, or around the hue circle. */
    private void colourPath(int ch) {
        int kr = ch * NP + DeskEngine.RED;
        float el = clock - pStart[kr];
        float tp = part(el, pDelay[kr], pDur[kr]);
        if (!pAct[kr] && el < pDelay[kr] + pDur[kr]) {
            return;
        }
        int[] rgb = {DeskEngine.RED, DeskEngine.GREEN, DeskEngine.BLUE};
        float[] from = new float[3], to = new float[3];
        for (int c = 0; c < 3; c++) {
            from[c] = pFrom[ch * NP + rgb[c]];
            to[c] = pTo[ch * NP + rgb[c]];
        }
        float[] at = pathAt(path[ch], hueRev[ch], via[ch], from, to, tp);
        for (int c = 0; c < 3; c++) {
            outP[ch][rgb[c]] = at[c];
        }
        if (tp >= 1) {
            for (int c : rgb) {
                outP[ch][c] = pTo[ch * NP + c];
            }
        }
    }

    // ---- saving: the running fades, with the time they have run (the clock restarts at 0 on loading) ----

    public void save(CompoundTag t, String name) {
        int n = 0;
        int[] a = new int[active * 8 + 8];
        for (int ch = 0; ch < CH && n + 8 <= a.length; ch++) {
            if (iAct[ch]) {
                n = put(a, n, ch, iFrom[ch], iTo[ch], clock - iStart[ch], iDelay[ch], iDur[ch], iCurve[ch]);
            }
        }
        for (int k = 0; k < CH * NP && n + 8 <= a.length; k++) {
            if (pAct[k]) {
                n = put(a, n, CH + k, pFrom[k], pTo[k], clock - pStart[k], pDelay[k], pDur[k], -1);
            }
        }
        int[] r = new int[n];
        System.arraycopy(a, 0, r, 0, n);
        t.putIntArray(name, r);
        t.putBoolean(name + "Paused", paused);
    }

    private static int put(int[] a, int n, int id, float from, float to, float el, float delay, float dur, int curve) {
        a[n++] = id;
        a[n++] = Math.round(from * 100);
        a[n++] = Math.round(to * 100);
        a[n++] = Math.round(el * 100);
        a[n++] = Math.round(delay * 100);
        a[n++] = Math.round(dur * 100);
        a[n++] = curve;
        a[n++] = 0;
        return n;
    }

    public void load(CompoundTag t, String name) {
        clear();
        clock = 0;
        int[] a = t.getIntArray(name);
        for (int n = 0; n + 8 <= a.length; n += 8) {
            int id = a[n];
            if (id < CH) {
                iFrom[id] = a[n + 1] / 100F;
                iTo[id] = a[n + 2] / 100F;
                iStart[id] = -a[n + 3] / 100F;
                iDelay[id] = a[n + 4] / 100F;
                iDur[id] = a[n + 5] / 100F;
                iCurve[id] = a[n + 6];
                setIAct(id, true);
            } else if (id - CH < CH * NP) {
                int k = id - CH;
                pFrom[k] = a[n + 1] / 100F;
                pTo[k] = a[n + 2] / 100F;
                pStart[k] = -a[n + 3] / 100F;
                pDelay[k] = a[n + 4] / 100F;
                pDur[k] = a[n + 5] / 100F;
                setPAct(k, true);
            }
        }
        paused = t.getBoolean(name + "Paused");
    }
}
