package dev.tonyd365.stagedesk.desk;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/**
 * The two monitors' tabs. Every display has a fixed tab number (as listed in the Displays browser);
 * each monitor has its own open tabs, the active one, and a scroll offset for list displays.
 * The browser opens with the "+" at the end of a monitor's tab bar.
 */
public final class Displays {

    /** A display: its tab number, name, browser column (0-1 displays, 2 controls), and whether it works yet. */
    public record Def(int tab, String name, int column, boolean works) {
    }

    public static final int CHANNELS = 1, PSD = 2, VKEY = 7, PATCH = 12, SUBS = 15, CUES = 16, GROUPS = 17,
            FADERS = 28, ABOUT = 29, HISTORY = 30, OUTPUT = 37, IP = 22, FP = 23, CP = 24, BP = 25, PRESETS = 26, EFFECTS = 13, FXSTATUS = 6, PARK = 20, SNAPSHOTS = 19,
            MACROS = 18, DIRECT = 4, INUSE = 32, FILE = -42, COLOR = 27, CURVES = 21, SHEET = 3, VIEW3D = 38, PIXMAPS = 9, PIXPREVIEW = 10,
            SHOWCTRL = 11, DIAG = 99, MANUAL = 100, ENCMAPS = 40, FADERCFG = 36, FADERLIST = 35, PATHS = 33, CUSTOMDS = 39, SHEETLIST = 14,
            LAMP = 31, FXCHANS = 8, MLCTRL = 5, FOCUSPTS = 43, TRACKABLES = 44;

    /** The palette kind (index in DeskEngine.PAL_KINDS) a display lists, or -1. */
    public static int paletteKind(int tab) {
        return switch (tab) {
            case IP -> 0;
            case FP -> 1;
            case CP -> 2;
            case BP -> 3;
            case PRESETS -> 4;
            default -> -1;
        };
    }
    /** Pseudo-tab: the Displays browser. */
    public static final int BROWSER = 0;

    public static final List<Def> ALL = List.of(
        new Def(38, "Augment3d", 0, true), new Def(BP, "Beam Palettes", 0, true), new Def(CHANNELS, "Channels (Table)", 0, true),
        new Def(INUSE, "Channels In Use", 0, true), new Def(CP, "Color Palettes", 0, true), new Def(33, "Color Path", 0, true),
        new Def(CUES, "Cue List", 0, true), new Def(CURVES, "Curves", 0, true), new Def(39, "Custom Direct Select", 0, true),
        new Def(99, "Diagnostics", 0, true), new Def(FXCHANS, "Effect Channels", 0, true), new Def(EFFECTS, "Effects", 0, true),
        new Def(40, "Encoder Mapping", 0, true), new Def(35, "Fader List Display", 0, true), new Def(FP, "Focus Palettes", 0, true),
        new Def(GROUPS, "Groups", 1, true), new Def(IP, "Intensity Palettes", 1, true), new Def(MACROS, "Macros", 1, true),
        new Def(SHEET, "Magic Sheet", 1, true), new Def(14, "Magic Sheet List", 1, true), new Def(100, "User Manual", 1, true),
        new Def(PARK, "Park", 1, true), new Def(PATCH, "Patch", 1, true), new Def(9, "Pixel Maps", 1, true),
        new Def(PRESETS, "Presets", 1, true), new Def(PSD, "Playback Status Display", 1, true), new Def(OUTPUT, "sACN Output Viewer", 1, true),
        new Def(11, "Show Control", 1, true), new Def(SNAPSHOTS, "Snapshots", 1, true), new Def(SUBS, "Submaster List", 1, true),
        new Def(ABOUT, "About", 2, true), new Def(COLOR, "Color Picker", 2, true), new Def(HISTORY, "Command History", 2, true),
        new Def(DIRECT, "Direct Selects", 2, true), new Def(FXSTATUS, "Effect Status", 2, true), new Def(36, "Fader Configuration", 2, true),
        new Def(FADERS, "Virtual Faders", 2, true), new Def(31, "Lamp Controls", 2, true), new Def(5, "ML Controls", 2, true),
        new Def(10, "Pixel Preview", 2, true), new Def(VKEY, "Virtual Keyboard", 2, true),
        new Def(FOCUSPTS, "Focus Points", 0, true), new Def(TRACKABLES, "Trackables", 2, true));

    /** A second (third ...) instance of a display is stored as tab + 1000 * (instance - 1): Tab 1.2 = 1001. */
    public static int base(int raw) {
        return raw % 1000;
    }

    public static int instance(int raw) {
        return raw / 1000 + 1;
    }

    /** Displays that may have more instances (Eos: Live/Blind, PSD, Magic Sheet, Effect Channels, Park). */
    public static boolean multi(int tab) {
        return tab == CHANNELS || tab == PSD || tab == SHEET || tab == FXCHANS || tab == PARK;
    }

    /** The tab number as Eos writes it: "1", "1.2". */
    public static String number(int raw) {
        return base(raw) + (instance(raw) > 1 ? "." + instance(raw) : "");
    }

    public static Def def(int tab) {
        tab = base(tab);
        if (tab == FILE) {
            return new Def(FILE, "Browser", 2, true);
        }
        for (Def d : ALL) {
            if (d.tab() == tab) {
                return d;
            }
        }
        return new Def(tab, tab == BROWSER ? "Browser" : "Tab " + tab, 0, tab == BROWSER);
    }

    /** Short tab-bar name. */
    public static String tabName(int tab) {
        return switch (base(tab)) {
            case CHANNELS -> "Live Table";
            case BROWSER -> "Displays";
            default -> def(tab).name();
        };
    }

    /** The tab-bar text after the number: Tab 1 follows the live/blind mode and the view format. */
    public static String tabLabel(DeskEngine e, int tab) {
        if (base(tab) == CHANNELS) {
            String view = e.blind ? (e.format ? "Spreadsheet" : e.tableView ? "Table" : "Summary") : e.tableView ? "Table" : "Summary";
            return (e.blind ? "Blind " : "Live ") + view;
        }
        return tabName(tab);
    }

    public static final int MONITORS = 2, MAX_TABS = 6;
    public final List<List<Integer>> tabs = new ArrayList<>();
    public final int[] active = new int[MONITORS];
    public final int[] scroll = new int[MONITORS];
    /** The monitor whose front tab has focus (Eos: one focused tab, gold, across all monitors; keys act on it). */
    public int focus;

    public Displays() {
        tabs.add(new ArrayList<>(List.of(CHANNELS)));
        tabs.add(new ArrayList<>(List.of(PSD)));
    }

    public int current(int m) {
        return base(rawCurrent(m));
    }

    /** The Browser (Eos: a window in the CIA, opened with [Displays] {Browser}); it covers the front tab of monitor 2 while open. */
    public boolean cia;
    /** Quick Access pop-ups (Eos: the wand, the beams and the camera at the top of a monitor): a display shown over the front tab of
     * that monitor until the icon is pressed again or a tab is picked (0 none). */
    public final int[] pop = new int[MONITORS];
    /** Home (Eos: the Workspace Layout Menu): the part shown (0 Displays and Controls, 1 Layout Options, 2 Single Monitor Snapshots,
     * 3 Workspaces), the Single Monitor Snapshots, the workspace in use and what the other workspaces hold. */
    public int home;
    public static final String[] HOME_PARTS = {"Display and Control Icons", "Layout Options", "Single Monitor Snapshots", "Workspaces"};
    public static final int WORKSPACES = 4;

    /** A Single Monitor Snapshot: the tabs of one monitor. */
    public record MonSnap(String name, int[] tabs, int active) {
    }

    public final List<MonSnap> monSnaps = new ArrayList<>();
    public int workspace;
    /** The tabs of the workspaces that are not in use: per workspace tabs of monitor 1, monitor 2 and the two active tabs (null: untouched). */
    private final int[][][] wsSaved = new int[WORKSPACES][][];

    private int[] ints(List<Integer> l) {
        return l.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Layout Options > Close All Tabs In This Workspace: only Tab 1 and 2 stay. */
    public void closeAllTabs() {
        for (int m = 0; m < MONITORS; m++) {
            tabs.get(m).removeIf(Displays::closable);
            active[m] = 0;
            scroll[m] = 0;
            pop[m] = 0;
        }
        cia = false;
    }

    /** Layout Options > Reset This Workspace: the start-up layout, Live Table on monitor 1 and the PSD on monitor 2. */
    public void resetWorkspace() {
        for (int m = 0; m < MONITORS; m++) {
            tabs.get(m).clear();
            tabs.get(m).add(m == 0 ? CHANNELS : PSD);
            active[m] = 0;
            scroll[m] = 0;
            pop[m] = 0;
            locked[m] = false;
            zoom.clear();
        }
        newTabsMon = -1;
        cia = false;
        focus = 0;
    }

    /** Layout Options > Reset ALL Monitors & Workspaces. */
    public void resetAll() {
        resetWorkspace();
        java.util.Arrays.fill(wsSaved, null);
        workspace = 0;
    }

    /** Layout Options > Monitor Mapping: the two monitors swap their tabs. */
    public void swapMonitors() {
        List<Integer> a = new ArrayList<>(tabs.get(0));
        tabs.get(0).clear();
        tabs.get(0).addAll(tabs.get(1));
        tabs.get(1).clear();
        tabs.get(1).addAll(a);
        int t = active[0];
        active[0] = active[1];
        active[1] = t;
        cia = false;
        pop[0] = pop[1] = 0;
    }

    /** Switches to workspace {@code i}: the tabs of this one are kept and the other's come back (a new one starts as the start-up layout). */
    public void switchWorkspace(int i) {
        if (i == workspace || i < 0 || i >= WORKSPACES) {
            return;
        }
        wsSaved[workspace] = new int[][] {ints(tabs.get(0)), ints(tabs.get(1)), {active[0], active[1]}};
        int[][] to = wsSaved[i];
        workspace = i;
        if (to == null) {
            resetWorkspace();
            return;
        }
        for (int m = 0; m < MONITORS; m++) {
            tabs.get(m).clear();
            for (int x : to[m]) {
                tabs.get(m).add(x);
            }
            if (tabs.get(m).isEmpty()) {
                tabs.get(m).add(m == 0 ? CHANNELS : PSD);
            }
            active[m] = Math.max(0, Math.min(to[2][m], tabs.get(m).size() - 1));
            scroll[m] = 0;
            pop[m] = 0;
        }
        cia = false;
    }

    public boolean workspaceUsed(int i) {
        return i == workspace || wsSaved[i] != null;
    }

    /** Records the tabs of monitor m as a Single Monitor Snapshot. */
    /** Loads the monitors of a snapshot: mask 1 monitor 1 only, 2 monitor 2 only, 3 both (the other monitor keeps its tabs). */
    public void loadMonitors(net.minecraft.nbt.CompoundTag st, int mask) {
        if (mask == 3) {
            load(st.copy());
            return;
        }
        int keep = mask == 1 ? 1 : 0;
        List<Integer> kt = new ArrayList<>(tabs.get(keep));
        int ka = active[keep];
        load(st.copy());
        tabs.get(keep).clear();
        tabs.get(keep).addAll(kt);
        active[keep] = Math.max(0, Math.min(ka, kt.size() - 1));
    }

    public void recordMonSnap(int m) {
        monSnaps.add(new MonSnap("Snapshot " + (monSnaps.size() + 1), ints(tabs.get(m)), active[m]));
    }

    /** Puts a Single Monitor Snapshot on monitor m. */
    public void applyMonSnap(int m, int i) {
        if (i < 0 || i >= monSnaps.size()) {
            return;
        }
        MonSnap s = monSnaps.get(i);
        tabs.get(m).clear();
        for (int x : s.tabs()) {
            tabs.get(m).add(x);
        }
        if (tabs.get(m).isEmpty()) {
            tabs.get(m).add(m == 0 ? CHANNELS : PSD);
        }
        active[m] = Math.max(0, Math.min(s.active(), tabs.get(m).size() - 1));
        scroll[m] = 0;
        pop[m] = 0;
        if (m == 1) {
            cia = false;
        }
        focus = m;
    }

    /** The first column the Magic Sheet shows on each monitor (zoomed in, it shows part of its width). */
    public final int[] panX = new int[MONITORS];
    public static final int[] QUICK = {SHEET, MLCTRL, SNAPSHOTS};

    public void togglePop(int m, int i) {
        int tab = QUICK[i];
        pop[m] = pop[m] == tab ? 0 : tab;
        if (pop[m] != 0) {
            if (m == 1) {
                cia = false;
            }
            focus = m;
        }
    }

    public void openCia() {
        cia = true;
        focus = 1;
    }

    /** The front tab of monitor m with its instance (Tab 1.2 = 1001). */
    public int rawCurrent(int m) {
        if (cia && m == 1) {
            return FILE;
        }
        if (pop[m] != 0) {
            return pop[m];
        }
        List<Integer> t = tabs.get(m);
        return t.isEmpty() ? BROWSER : t.get(Math.min(active[m], t.size() - 1));
    }

    public boolean showing(int tab) {
        for (int m = 0; m < MONITORS; m++) {
            if (current(m) == tab) {
                return true;
            }
        }
        return false;
    }

    /** Opens {@code tab} on monitor m (or brings it forward if it is already open there). */
    public void open(int m, int tab) {
        pop[m] = 0;
        if (m == 1) {
            cia = false;
        }
        List<Integer> t = tabs.get(m);
        t.remove(Integer.valueOf(BROWSER));
        int i = t.indexOf(tab);
        if (i < 0) {
            if (t.size() >= MAX_TABS) {
                t.remove(0);
            }
            t.add(tab);
            i = t.size() - 1;
        }
        active[m] = i;
        scroll[m] = 0;
        focus = m;
    }

    public void select(int m, int i) {
        pop[m] = 0;
        if (m == 1) {
            cia = false;
        }
        if (i < tabs.get(m).size()) {
            active[m] = i;
            scroll[m] = 0;
            focus = m;
        }
    }

    /** [Tab] alone: focus moves to the next open tab, in tab-number order across the monitors. */
    public void nextFocus() {
        List<int[]> all = new ArrayList<>();
        for (int m = 0; m < MONITORS; m++) {
            for (int i = 0; i < tabs.get(m).size(); i++) {
                all.add(new int[] {tabs.get(m).get(i), m, i});
            }
        }
        if (all.isEmpty()) {
            return;
        }
        all.sort((a, b) -> a[0] != b[0] ? a[0] - b[0] : a[1] - b[1]);
        int cur = 0;
        for (int k = 0; k < all.size(); k++) {
            if (all.get(k)[1] == focus && all.get(k)[2] == Math.min(active[focus], tabs.get(focus).size() - 1)) {
                cur = k;
            }
        }
        int[] n = all.get((cur + 1) % all.size());
        active[n[1]] = n[2];
        focus = n[1];
    }

    /** [Shift]&[Tab]: closes every tab on monitor m but Tab 1 / 2 (a locked monitor keeps its tabs). */
    public void clearTabs(int m) {
        if (locked[m]) {
            return;
        }
        tabs.get(m).removeIf(Displays::closable);
        active[m] = Math.max(0, Math.min(active[m], tabs.get(m).size() - 1));
    }

    public void close(int m, int i) {
        List<Integer> t = tabs.get(m);
        if (i < t.size()) {
            t.remove(i);
            active[m] = Math.max(0, Math.min(active[m], t.size() - 1));
        }
    }

    /** Toggles a display: closes it where it is showing, else opens it on monitor 0. */
    public void toggle(int tab) {
        for (int m = 0; m < MONITORS; m++) {
            if (current(m) == tab) {
                close(m, active[m]);
                return;
            }
        }
        open(0, tab);
    }

    /** Tab tools: Lock Frame (no new tabs open on that monitor unless picked in the browser), Open New Tabs In This Frame. */
    public final boolean[] locked = new boolean[MONITORS];
    public int newTabsMon = -1;
    /** Tab tools Zoom: per monitor and tab (m * 1000 + tab), -2 (out) .. +2 (in). */
    public final java.util.Map<Integer, Integer> zoom = new java.util.HashMap<>();

    /** Setup > Popup Nav Lock: a pop-up Magic Sheet keeps the normal zoom and scroll. */
    public boolean navLock = true;

    public int zoomOf(int m) {
        if (pop[m] == SHEET && navLock) {
            return 0;
        }
        return zoom.getOrDefault(m * 1000 + current(m), 0);
    }

    /** Opens a display the console decides where (a key, a command): on the Open New Tabs In This Frame monitor if set,
     * and not on a locked monitor where the display is not open yet. */
    public void openAuto(int preferred, int tab) {
        int m = newTabsMon >= 0 ? newTabsMon : preferred;
        if (locked[m] && !tabs.get(m).contains(tab)) {
            int o = 1 - m;
            if (locked[o] && !tabs.get(o).contains(tab)) {
                return;
            }
            m = o;
        }
        open(m, tab);
    }

    /** Tabs 1 (Live / Blind) and 2 (PSD) cannot be closed on Eos. */
    public static boolean closable(int tab) {
        return tab != CHANNELS && tab != PSD;
    }

    public void save(CompoundTag tag) {
        for (int m = 0; m < MONITORS; m++) {
            tag.putIntArray("tabs" + m, tabs.get(m).stream().mapToInt(Integer::intValue).toArray());
        }
        tag.putIntArray("tabActive", active);
        tag.putIntArray("tabScroll", scroll);
        tag.putByteArray("tabLocked", new byte[] {(byte) (locked[0] ? 1 : 0), (byte) (locked[1] ? 1 : 0)});
        tag.putInt("newTabsMon", newTabsMon);
        tag.putInt("tabFocus", focus);
        tag.putBoolean("tabCia", cia);
        tag.putIntArray("tabPop", pop);
        tag.putIntArray("tabPanX", panX);
        tag.putInt("home", home);
        tag.putInt("workspace", workspace);
        CompoundTag ms = new CompoundTag();
        for (int i = 0; i < monSnaps.size(); i++) {
            CompoundTag c = new CompoundTag();
            c.putString("name", monSnaps.get(i).name());
            c.putIntArray("tabs", monSnaps.get(i).tabs());
            c.putInt("active", monSnaps.get(i).active());
            ms.put(Integer.toString(i), c);
        }
        tag.put("monSnaps", ms);
        CompoundTag ws = new CompoundTag();
        for (int i = 0; i < WORKSPACES; i++) {
            if (wsSaved[i] != null) {
                CompoundTag c = new CompoundTag();
                c.putIntArray("t0", wsSaved[i][0]);
                c.putIntArray("t1", wsSaved[i][1]);
                c.putIntArray("a", wsSaved[i][2]);
                ws.put(Integer.toString(i), c);
            }
        }
        tag.put("workspaces", ws);
        int[] z = new int[zoom.size() * 2];
        int i = 0;
        for (var en : zoom.entrySet()) {
            z[i++] = en.getKey();
            z[i++] = en.getValue();
        }
        tag.putIntArray("tabZoom", z);
    }

    public void load(CompoundTag tag) {
        if (!tag.contains("tabs0")) {
            return;
        }
        for (int m = 0; m < MONITORS; m++) {
            List<Integer> t = tabs.get(m);
            t.clear();
            for (int x : tag.getIntArray("tabs" + m)) {
                if (x != 41 && x != 42) { // Video Stream and File went into the CIA browser
                    t.add(x);
                }
            }
            if (t.isEmpty()) {
                t.add(m == 0 ? CHANNELS : PSD);
            }
        }
        System.arraycopy(tag.getIntArray("tabActive"), 0, active, 0, Math.min(MONITORS, tag.getIntArray("tabActive").length));
        System.arraycopy(tag.getIntArray("tabScroll"), 0, scroll, 0, Math.min(MONITORS, tag.getIntArray("tabScroll").length));
        byte[] lk = tag.getByteArray("tabLocked");
        for (int m = 0; m < MONITORS; m++) {
            locked[m] = m < lk.length && lk[m] != 0;
        }
        newTabsMon = tag.contains("newTabsMon") ? tag.getInt("newTabsMon") : -1;
        focus = Math.max(0, Math.min(MONITORS - 1, tag.getInt("tabFocus")));
        cia = tag.getBoolean("tabCia");
        java.util.Arrays.fill(pop, 0);
        java.util.Arrays.fill(panX, 0);
        home = Math.max(0, Math.min(HOME_PARTS.length - 1, tag.getInt("home")));
        workspace = Math.max(0, Math.min(WORKSPACES - 1, tag.getInt("workspace")));
        monSnaps.clear();
        CompoundTag ms = tag.getCompound("monSnaps");
        for (int i = 0; ms.contains(Integer.toString(i)); i++) {
            CompoundTag c = ms.getCompound(Integer.toString(i));
            monSnaps.add(new MonSnap(c.getString("name"), c.getIntArray("tabs"), c.getInt("active")));
        }
        java.util.Arrays.fill(wsSaved, null);
        CompoundTag ws = tag.getCompound("workspaces");
        for (int i = 0; i < WORKSPACES; i++) {
            if (ws.contains(Integer.toString(i))) {
                CompoundTag c = ws.getCompound(Integer.toString(i));
                wsSaved[i] = new int[][] {c.getIntArray("t0"), c.getIntArray("t1"), c.getIntArray("a").length == 2 ? c.getIntArray("a") : new int[2]};
            }
        }
        int[] px = tag.getIntArray("tabPanX");
        System.arraycopy(px, 0, panX, 0, Math.min(MONITORS, px.length));
        int[] pp = tag.getIntArray("tabPop");
        System.arraycopy(pp, 0, pop, 0, Math.min(MONITORS, pp.length));
        zoom.clear();
        int[] z = tag.getIntArray("tabZoom");
        for (int i = 0; i + 1 < z.length; i += 2) {
            zoom.put(z[i], z[i + 1]);
        }
    }
}
