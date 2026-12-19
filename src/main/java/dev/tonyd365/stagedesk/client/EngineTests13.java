package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.Gap4;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/**
 * Engine-only self tests, Eos gap batch 4: Staging Mode in Blind and the Stage LED (G1), Data + parameter tiles (D4), Tab
 * Configuration (C4), playback filters and Exclude flags (F4), priority marks and the Mark prompt (M4), the Blind Spreadsheet
 * (B4), CSV and USITT ASCII (X4), computer-keyboard shortcuts (K4), Frames and Magic Sheet tools (Y4). Run from {@link SelfTest}.
 */
final class EngineTests13 {

    private EngineTests13() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    private static DeskEngine fresh() {
        DeskEngine e = new DeskEngine();
        for (int i = 0; i < 10; i++) {
            e.type[i] = 3; // moving lights
        }
        return e;
    }

    private static void tick(DeskEngine e, int n) {
        for (int i = 0; i < n; i++) {
            e.tick();
        }
    }

    static void run() {
        staging();
    }

    /** G1: Staging Mode in Blind, orange parameters, the Stage LED. */
    private static void staging() {
        DeskEngine e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE 1 ENTER");
        fk(e, "CLR CLR BLIND CUE 1 ENTER");
        expect("G1a Blind on cue 1 " + e.blind + " " + e.blindKey, e.blind && e.blindKey == 1000);
        fk(e, "STAGE");
        expect("G1b Stage works in Blind", e.staging && e.g4.stageLed() == 1);
        fk(e, "1 AT 8 0 ENTER");
        expect("G1c the Blind edit is staged, the cue is not changed " + e.stagedLevel(0) + " " + e.blindValue(0, DeskEngine.INT), e.stagedLevel(0) == 80 && e.blindValue(0, DeskEngine.INT) == 50);
        e.selection = new int[] {0};
        e.setParam(DeskEngine.PAN, 33);
        expect("G1d a staged parameter " + e.stagedParam(0, DeskEngine.PAN) + " " + e.blindValue(0, DeskEngine.PAN), e.stagedParam(0, DeskEngine.PAN) == 33 && e.blindValue(0, DeskEngine.PAN) != 33);
        e.encoder(0, 5);
        expect("G1e a staged encoder turn keeps adding to the buffer " + e.stagedParam(0, DeskEngine.PAN) + " " + e.stagedCount(), e.stagedCount() == 1);
        fk(e, "STAGE");
        expect("G1f leaving with content: the LED blinks", !e.staging && e.g4.stageLed() == 2);
        fk(e, "STAGE");
        fk(e, "COPY ENTER");
        expect("G1g Copy To Enter commits to the Blind cue " + e.blindValue(0, DeskEngine.INT) + " " + e.blindValue(0, DeskEngine.PAN) + " " + e.stagedCount(),
                e.blindValue(0, DeskEngine.INT) == 80 && e.blindValue(0, DeskEngine.PAN) >= 33 && e.stagedCount() == 0);
        expect("G1h still staging after the commit: the LED is lit", e.g4.stageLed() == 1);
        fk(e, "STAGE");
        expect("G1i dark when not staging and the buffer is empty", e.g4.stageLed() == 0);
        // Live too
        fk(e, "LIVE");
        e.selection = new int[] {1};
        fk(e, "STAGE");
        e.setParam(DeskEngine.TILT, 44);
        expect("G1j a staged parameter in Live, not manual " + e.stagedParam(1, DeskEngine.TILT) + " " + e.progP[1][DeskEngine.TILT], e.stagedParam(1, DeskEngine.TILT) == 44 && e.progP[1][DeskEngine.TILT] < 0);
    }
}
