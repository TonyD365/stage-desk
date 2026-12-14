package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.DeskLayout;
import dev.tonyd365.stagedesk.desk.Displays;
import net.minecraft.nbt.CompoundTag;

/** Engine-only self tests of the Eos audit batch 5 (displays). */
final class EngineTests6 {

    private EngineTests6() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    static void run() {
        browser();
        topBar();
    }

    private static void browser() {
        DeskEngine e = new DeskEngine();
        expect("B5 no Tab 41 / 42 in the Displays list", Displays.ALL.stream().noneMatch(d -> d.tab() == 41 || d.tab() == 42));
        fk(e, "DISPLAYS");
        expect("B5 Displays opens the list on Tab 0", e.displays.current(0) == Displays.BROWSER);
        e.displays.focus = 0;
        expect("B5 the Displays list has a Browser softkey", DeskLayout.softkeys(e)[0].equals("BROWSERK"));
        fk(e, "BROWSERK");
        expect("B5 {Browser} opens the CIA browser on monitor 2", e.displays.cia && e.displays.current(1) == Displays.FILE);
        expect("B5 the browser takes no tab slot", e.displays.tabs.get(1).size() == 1);
        fk(e, "DISPLAYS");
        expect("B5 [Displays] puts the browser away", !e.displays.cia && e.displays.current(1) == Displays.PSD);
        e.displays.openCia();
        e.displays.select(1, 0);
        expect("B5 a tab click closes the browser", !e.displays.cia);
        // a show saved with the old Tab 41 / 42 opens without them
        CompoundTag t = new CompoundTag();
        e.displays.save(t);
        t.putIntArray("tabs1", new int[] {2, 41, 42, 12});
        Displays d2 = new Displays();
        d2.load(t);
        expect("B5 old Tab 41 / 42 are dropped from a saved show", d2.tabs.get(1).equals(java.util.List.of(2, 12)));
        e.displays.openCia();
        CompoundTag c = new CompoundTag();
        e.displays.save(c);
        Displays d3 = new Displays();
        d3.load(c);
        expect("B5 the open browser is part of the synced state", d3.cia);
    }

    private static void topBar() {
        DeskEngine e = new DeskEngine();
        double mid = (DeskLayout.TOP_S0 + DeskLayout.GLASS_S1) / 2;
        var h = DeskLayout.screen(DeskLayout.S1_U0 + 0.4 + 1.8 + 0.6, mid, e);
        expect("B5 the first Quick Access icon is a button", h != null && h.kind().equals("qa") && h.index() == 0);
        h = DeskLayout.screen(DeskLayout.S2_U0 + 0.4 + 1.8 + 1.6 + 1.6 + 0.6, mid, e);
        expect("B5 the third icon of monitor 2 is the camera", h != null && h.kind().equals("qa") && h.index() == 12);
        e.displays.togglePop(0, 0);
        expect("B5 the wand pops the Magic Sheet up over the front tab", e.displays.current(0) == Displays.SHEET && e.displays.tabs.get(0).size() == 1);
        e.displays.togglePop(0, 1);
        expect("B5 another icon changes the pop-up", e.displays.current(0) == Displays.MLCTRL);
        e.displays.togglePop(0, 1);
        expect("B5 the same icon again closes the pop-up", e.displays.current(0) == Displays.CHANNELS);
        e.displays.togglePop(0, 2);
        e.displays.select(0, 0);
        expect("B5 picking a tab closes the pop-up", e.displays.current(0) == Displays.CHANNELS);
        fk(e, "BLIND");
        h = DeskLayout.screen(DeskLayout.S1_U0 + 1.0, mid, e);
        expect("B5 the Blind label is a button for Live", e.blind && h != null && h.kind().equals("key") && "LIVE".equals(h.key()));
        e.key(h.key());
        expect("B5 pressing it goes back to Live", !e.blind);
    }
}
