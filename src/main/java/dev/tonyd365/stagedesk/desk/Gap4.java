package dev.tonyd365.stagedesk.desk;

import dev.tonyd365.stagedesk.desk.DeskEngine.Cue;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.nbt.CompoundTag;

/**
 * Eos gap batch 4 (kept apart from {@link DeskEngine}): Staging Mode in Blind and its Stage key LED, parameter tile hiding with
 * [Data], the Tab Configuration menus, playback filters and the Exclude flags of cue lists and submasters, priority marks, the
 * mark prompt, the Blind Spreadsheet and CSV / USITT ASCII import and export.
 */
public final class Gap4 {
    private final DeskEngine e;

    Gap4(DeskEngine e) {
        this.e = e;
    }

    private static final int NP = DeskEngine.NP;
    private static final int CH = DeskEngine.CHANNELS;

    // ---- Staging Mode in Blind ----

    private Cue sCue;
    private int[] sPal, sPalCopy;
    private int sSub = -1;
    private byte[] sSubI, sSubP;
    private byte[] cLev, cPar;
    private boolean[] cExp, cExpP;

    /** Copies the data of the Blind target, to put it back after a staged edit. */
    void blindSnapshot() {
        sCue = null;
        sPal = null;
        sSub = -1;
        if (DeskEngine.palKind(e.blindKind) >= 0) {
            sPal = e.palettes.get(e.blindKind).get(e.blindKey);
            sPalCopy = sPal == null ? null : sPal.clone();
        } else if (e.blindKind.equals("SUB")) {
            sSub = e.blindKey;
            sSubI = e.subContent[sSub].clone();
            sSubP = e.sp(sSub).clone();
        } else {
            sCue = e.blindCues().get(e.blindKey);
            if (sCue != null) {
                cLev = sCue.levels.clone();
                cPar = sCue.params.clone();
                cExp = sCue.expl.clone();
                cExpP = sCue.explP.clone();
            }
        }
    }

    /** The snapshotted target as one array (channel x intensity and parameters), -1 where it holds nothing. */
    int[] blindRaw() {
        int[] r = new int[CH * (NP + 1)];
        java.util.Arrays.fill(r, -1);
        for (int ch = 0; ch < CH; ch++) {
            for (int sl = 0; sl <= NP; sl++) {
                int i = ch * (NP + 1) + sl, q = sl - 1;
                if (sCue != null) {
                    r[i] = sl == 0 ? (sCue.expl[ch] ? sCue.levels[ch] : -1) : sCue.explP[ch * NP + q] ? sCue.params[ch * NP + q] : -1;
                } else if (sPal != null) {
                    r[i] = sPal[i];
                } else if (sSub >= 0) {
                    r[i] = sl == 0 ? (e.subContent[sSub][ch] != 0 ? e.subContent[sSub][ch] : -1) : e.sp(sSub)[ch * NP + q];
                }
            }
        }
        return r;
    }

    void blindRestore() {
        if (sCue != null) {
            System.arraycopy(cLev, 0, sCue.levels, 0, cLev.length);
            System.arraycopy(cPar, 0, sCue.params, 0, cPar.length);
            System.arraycopy(cExp, 0, sCue.expl, 0, cExp.length);
            System.arraycopy(cExpP, 0, sCue.explP, 0, cExpP.length);
        } else if (sPal != null && sPalCopy != null) {
            System.arraycopy(sPalCopy, 0, sPal, 0, sPalCopy.length);
        } else if (sSub >= 0) {
            System.arraycopy(sSubI, 0, e.subContent[sSub], 0, sSubI.length);
            System.arraycopy(sSubP, 0, e.sp(sSub), 0, sSubP.length);
        }
    }

    /** The [Stage] key LED: 0 dark, 1 lit (in Staging Mode), 2 blinking (out of it, with content in the buffer). */
    public int stageLed() {
        return e.staging ? 1 : e.stagedCount() > 0 ? 2 : 0;
    }

    // ---- Data + parameter tile: hide or show a parameter in the table and the spreadsheet ----

    /** Parameters hidden from the Table and the Blind Spreadsheet (bit per parameter index). */
    public long hiddenParams;
    /** [Shift] & [Format] in the Blind Spreadsheet: intensity only. */
    public boolean sheetIntOnly;

    /** [Data] held and a parameter button pressed: that parameter is hidden, or shown again. */
    public void toggleHidden(int q) {
        if (q < 0 || q >= NP) {
            return;
        }
        hiddenParams ^= 1L << q;
        e.message = DeskEngine.PARAMS[q] + ((hiddenParams & (1L << q)) != 0 ? " hidden" : " shown");
    }

    public boolean hidden(int q) {
        return q >= 0 && q < NP && (hiddenParams & (1L << q)) != 0;
    }

    /** What the table's column layout is told: the collapsed categories (bits 0-2) and the hidden parameters above them. */
    public long tableFold() {
        return e.collapsedCats | hiddenParams << 3;
    }

    // ---- save / load ----

    void save(CompoundTag tag) {
        tag.putLong("g4hidden", hiddenParams);
        tag.putBoolean("g4sheetInt", sheetIntOnly);
    }

    void load(CompoundTag tag) {
        hiddenParams = tag.getLong("g4hidden");
        sheetIntOnly = tag.getBoolean("g4sheetInt");
    }

    void reset() {
        hiddenParams = 0;
        sheetIntOnly = false;
    }
}
