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
        psd();
        directSelects();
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

    private static void psd() {
        DeskEngine e = new DeskEngine();
        e.displays.focus = 1;
        fk(e, "REC CUE 1 ENTER");
        fk(e, "FORMAT");
        expect("B5 [Format] on the PSD steps to Split PSD", e.psdFormat == 1 && e.message.contains("Split PSD"));
        expect("B5 [Format] on the PSD does not touch the Live view", !e.format);
        var box = dev.tonyd365.stagedesk.ui.Tabs.root(e, 1, Displays.PSD);
        expect("B5 Split PSD has the status panel", dev.tonyd365.stagedesk.ui.Tabs.find(box, "psdStatus") != null);
        var st = dev.tonyd365.stagedesk.ui.Tabs.find(box, "psdStatus");
        var h = box.hit((st.x0 + st.x1) / 2, (st.s0 + st.s1) / 2);
        expect("B5 a tap on the status panel is the time toggle", h != null && h.kind().equals("psdtime"));
        expect("B5 Split PSD keeps cue rows", dev.tonyd365.stagedesk.ui.Tabs.psdRows(1, 1) >= 1 && dev.tonyd365.stagedesk.ui.Tabs.psdRows(1, 1) < dev.tonyd365.stagedesk.ui.Tabs.psdRows(1, 0) + 1);
        fk(e, "FORMAT");
        expect("B5 [Format] again: Fader Display", e.psdFormat == 2);
        box = dev.tonyd365.stagedesk.ui.Tabs.root(e, 1, Displays.PSD);
        var fd = dev.tonyd365.stagedesk.ui.Tabs.find(box, "psdFaders");
        expect("B5 Fader Display draws ten faders", fd != null);
        h = box.hit(fd.x1 - 1, (fd.s0 + fd.s1) / 2);
        expect("B5 the right arrow pages the faders", h != null && h.kind().equals("psdpage") && h.index() == 1);
        fk(e, "FORMAT");
        expect("B5 [Format] a third time: back to the Expanded Cue List", e.psdFormat == 0);
        expect("B5 PSD Time Countdown is a Setup item", java.util.Arrays.stream(DeskEngine.SETUP).anyMatch(x -> x[0].equals("psdCountdown")));
        e.setupTap("psdCountdown");
        CompoundTag t = new CompoundTag();
        e.save(t, true);
        DeskEngine e2 = new DeskEngine();
        e2.load(t);
        expect("B5 PSD countdown is kept in the show", e2.psdCountdown);
    }

    private static void collect(dev.tonyd365.stagedesk.ui.Box b, String paint, java.util.List<dev.tonyd365.stagedesk.ui.Box> out) {
        if (paint.equals(b.paint)) {
            out.add(b);
        }
        for (var k : b.kids) {
            collect(k, paint, out);
        }
    }

    private static void directSelects() {
        DeskEngine e = new DeskEngine();
        for (int g = 1; g <= 40; g++) {
            e.groups.put(DeskEngine.tkey(g), new int[] {g});
        }
        e.dsBanks[0] = 0;
        var root = dev.tonyd365.stagedesk.ui.Tabs.root(e, 1, Displays.DIRECT);
        var cells = new java.util.ArrayList<dev.tonyd365.stagedesk.ui.Box>();
        collect(root, "dsCell", cells);
        expect("B5 Direct Selects is a grid of buttons " + cells.size(), cells.size() >= 9);
        var c0 = cells.get(0);
        var h = root.hit((c0.x0 + c0.x1) / 2, (c0.s0 + c0.s1) / 2);
        expect("B5 the first button of bank 1 gives dsbtn 0", h != null && h.kind().equals("dsbtn") && h.index() == 0);
        e.selection = new int[0];
        e.directSelect(h.index() / 1000, h.index() % 1000);
        expect("B5 pressing a group button selects its channels ", e.selection.length == 1 && e.selection[0] == 1);
        expect("B5 a group that holds the selection is a solid button", e.dsStateKey("GROUP 1 ENTER") == 1);
        e.key("GROUP");
        e.key("2");
        expect("B5 the target on the command line is outlined", e.dsOnLine("GROUP 2 ENTER") && !e.dsOnLine("GROUP 3 ENTER"));
        e.key("CLR");
        e.key("CLR");
        var pages = new java.util.ArrayList<dev.tonyd365.stagedesk.ui.Box>();
        collect(root, "dsPager", pages);
        var next = pages.stream().filter(p -> ">".equals(p.data)).findFirst().orElseThrow();
        h = root.hit((next.x0 + next.x1) / 2, (next.s0 + next.s1) / 2);
        expect("B5 the page arrow of bank 1", h != null && h.kind().equals("dspage") && h.index() == 1);
        e.dsPage[0] = 1;
        var root2 = dev.tonyd365.stagedesk.ui.Tabs.root(e, 1, Displays.DIRECT);
        var cells2 = new java.util.ArrayList<dev.tonyd365.stagedesk.ui.Box>();
        collect(root2, "dsCell", cells2);
        var c1 = cells2.get(0);
        h = root2.hit((c1.x0 + c1.x1) / 2, (c1.s0 + c1.s1) / 2);
        expect("B5 page 2 starts after the first page", h != null && h.kind().equals("dsbtn") && h.index() > 0);
        // Custom Direct Select: the empty tiles are there to be filled
        var ct = dev.tonyd365.stagedesk.ui.Tabs.root(e, 1, Displays.CUSTOMDS);
        var cc = new java.util.ArrayList<dev.tonyd365.stagedesk.ui.Box>();
        collect(ct, "dsCell", cc);
        expect("B5 Custom Direct Select shows a grid of tiles", cc.size() >= 8);
        e.key("GROUP");
        e.key("5");
        e.key("REC");
        e.directCustom(1);
        expect("B5 an empty Custom tile takes the target on the line", e.customDs.containsKey(1));
    }
}
