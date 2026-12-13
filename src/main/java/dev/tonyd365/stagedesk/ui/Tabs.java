package dev.tonyd365.stagedesk.ui;

import static dev.tonyd365.stagedesk.desk.DeskLayout.*;

import dev.tonyd365.stagedesk.desk.ColorPicker;
import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.DeskLayout;
import dev.tonyd365.stagedesk.desk.DeskLayout.Hit;
import dev.tonyd365.stagedesk.desk.Displays;

/**
 * One builder per migrated tab: a pure function of the engine state returning the box tree that the renderer draws and that
 * {@link DeskLayout#screen} hit-tests. A tab that has no builder yet gives null and still uses the old hand-made geometry.
 */
public final class Tabs {
    private Tabs() {
    }

    private static final int ORANGE = 0xF0A030, GREY = 0x9AA0A8;

    /** The part of a monitor a tab may draw in: between the top bar and the tab bar (monitor 2's sits above its CIA and softkeys). */
    public static double[] area(int m) {
        return new double[] {0, 46, TAB_S1 + off(m) + 0.15, TOP_S0};
    }

    /** The box tree of {@code tab} on monitor {@code m}, or null while the tab is not migrated. */
    public static Box root(DeskEngine e, int m, int tab) {
        Box r = switch (tab) {
            case Displays.BROWSER -> browser(e, m);
            case Displays.MLCTRL -> mlControls(e, m);
            case Displays.COLOR -> colorPicker(e, m);
            default -> null;
        };
        if (r == null) {
            return null;
        }
        double[] a = area(m);
        return r.layout(a[0], a[1], a[2], a[3]);
    }

    /** The drawing area every tab is clipped to. */
    private static Box rootBox(Hit none) {
        Box b = new Box();
        b.hit = (x, s) -> none;
        return b;
    }

    private static Box text(double x0, double x1, double sTop, double size, int align, int color, String t) {
        return Box.at(x0, x1, sTop - size - 0.05, sTop).text(t, size, align, color).paint("text", null);
    }

    // ---- Displays browser ----

    public static Box browser(DeskEngine e, int m) {
        Box root = rootBox(new Hit("dlist", m, null, 0)).flags(Box.WHEEL);
        root.add(text(1, 1 + 2 * BR_COL_W - 0.2, 24.6, 0.7, 0, GREY, "Displays"));
        root.add(text(1 + 2 * BR_COL_W, 1 + 3 * BR_COL_W, 24.6, 0.7, 0, GREY, "Controls"));
        int[] row = new int[3];
        int most = 0;
        // the list fills from the top of the lists down to the tab bar
        Box list = Box.list(BR_ROW_H, BR_COL_W, 0, e.displays.scroll[m]).bar();
        for (Displays.Def d : Displays.ALL) {
            int c = d.column(), r = row[c]++;
            most = Math.max(most, row[c]);
            list.add(Box.at(0, 0, 0, 0).cell(r, c).paint("brItem", d).hit(new Hit("dopen", m * 1000 + d.tab(), null, 0)));
        }
        list.total = most;
        list.x0 = 1;
        list.x1 = 1 + 3 * BR_COL_W;
        list.s1 = BR_TOP;
        list.s0 = TAB_S1 + off(m) + 0.2;
        root.data = list;
        root.add(list);
        return root;
    }

    /** The list of the Displays browser (to scroll it): rows that fit, most rows. */
    public static Box browserList(DeskEngine e, int m) {
        Box r = browser(e, m);
        double[] a = area(m);
        r.layout(a[0], a[1], a[2], a[3]);
        return (Box) r.data;
    }

    // ---- ML Controls ----

    public static Box mlControls(DeskEngine e, int m) {
        Box root = rootBox(new Hit("none", 0, null, 0));
        Box sc = root;
        double bottom = TAB_S1 + off(m) + 0.2;
        int[] sel = e.selection;
        int ch0 = sel.length == 0 ? -1 : sel[0];
        sc.add(text(0.5, 20, CONTENT_S1 - 0.05, 0.7, 0, ORANGE, "ML Controls"));
        sc.add(text(14, 45.5, CONTENT_S1 - 0.05, 0.6, 2, GREY, sel.length == 0 ? "No channels selected"
                : "Chan " + (ch0 + 1) + (sel.length > 1 ? " + " + (sel.length - 1) : "") + "   " + e.fixture(ch0).name()));
        java.util.List<Integer> shown = mlPages(e);
        for (MlCell c : mlCells(e, m)) {
            Box b = Box.at(c.x0(), c.x1(), c.s0(), c.s1()).paint("ml" + c.kind(), c).noClip();
            b.hit = switch (c.kind()) {
                case "rail" -> (x, s) -> new Hit("mlrail", c.page(), null, 0);
                case "homeall" -> (x, s) -> new Hit("mlhome", -1, null, 0);
                case "allnps" -> (x, s) -> new Hit("mlall", 0, null, 0);
                case "head" -> (x, s) -> {
                    double y = c.s1() - ML_TITLE;
                    if (s > y) {
                        return new Hit("mlrail", c.page(), null, 0);
                    }
                    int k = (int) ((y - s) / ML_BTN);
                    if (k == 0) {
                        return new Hit("mlhome", c.page(), null, 0);
                    }
                    String[] bs = mlHeadButtons(c.page());
                    return k - 1 < bs.length ? new Hit("mlbtn", c.page(), bs[k - 1], 0) : null;
                };
                case "tool" -> (x, s) -> {
                    double b0 = c.s0() + 0.2 + (c.page() == 1 ? ML_BTN : 0), b1 = c.s1() - ML_TITLE;
                    if (c.page() == 1 && s < b0) {
                        return new Hit("mlbtn", 1, x < (c.x0() + c.x1()) / 2 ? "Home Focus" : "Flip", 0);
                    }
                    double u = Math.max(0, Math.min(1, (x - c.x0() - 0.2) / (c.x1() - c.x0() - 0.4)));
                    double v = Math.max(0, Math.min(1, (s - b0) / (b1 - b0)));
                    return new Hit("mltool", c.page(), null, Math.round(u * 1000) * 1000 + Math.round(v * 1000), Box.DRAG);
                };
                default -> (x, s) -> {
                    double[] z = stripZones(c);
                    if (s > z[0]) {
                        return null; // name and value
                    }
                    if (s > z[1]) {
                        return new Hit("mlset", c.q(), null, c.q() == DeskEngine.INT ? 0 : DeskEngine.HOME[c.q()]);
                    }
                    if (s > z[2]) {
                        return new Hit("mlset", c.q(), null, 100);
                    }
                    if (s < z[4]) {
                        return new Hit("mlset", c.q(), null, 0);
                    }
                    double v = (s - z[4]) / (z[3] - z[4]);
                    return new Hit("mlslide", c.q(), null, Math.round(Math.max(0, Math.min(1, v)) * 100), Box.DRAG);
                };
            };
            sc.add(b);
        }
        if (shown.isEmpty()) {
            sc.add(text(ML_X0, ML_X1, (ML_ROW1_S1 + bottom) / 2, 0.55, 1, 0x6E737B,
                    sel.length == 0 ? "Select channels to see their parameters (or AllNPs)" : "The selection has no non-intensity parameters"));
        }
        return root;
    }

    // ---- Color Picker ----

    /** The first box under {@code b} with this painter. */
    public static Box find(Box b, String paint) {
        if (paint.equals(b.paint)) {
            return b;
        }
        for (Box k : b.kids) {
            Box f = find(k, paint);
            if (f != null) {
                return f;
            }
        }
        return null;
    }

    /** The scrolling library list of the Color Picker on monitor {@code m} (to scroll it with the wheel). */
    public static Box colorLibList(DeskEngine e, int m) {
        Box r = root(e, m, Displays.COLOR);
        return find(r, "cpLibList");
    }

    /**
     * The Color Picker as real layout: the chart keeps its true aspect (x 0.80 by y 0.90 as on the first monitor) and takes the
     * height that is left above the three value rows; the brightness bar, the buttons (tools fixed, libraries a scrolling list)
     * and the swatch grid follow to the right, the swatches using all the width that remains. Text keeps its size.
     */
    public static Box colorPicker(DeskEngine e, int m) {
        Box root = rootBox(new Hit("none", 0, null, 0));
        double top = ColorPicker.CH_S1, bottom = area(m)[2] + 0.1, fieldsH = 3 * ColorPicker.FIELD_ROW;
        double chH = top - bottom - fieldsH - 0.14;
        double chW = Math.min(ColorPicker.CH_X1 - ColorPicker.CH_X0, chH * (ColorPicker.CH_X1 - ColorPicker.CH_X0) / (ColorPicker.CH_S1 - ColorPicker.CH_S0));
        double cx0 = ColorPicker.CH_X0, cx1 = cx0 + chW, bx0 = cx1 + 0.2, bx1 = bx0 + 1.0, tx0 = bx1 + 0.2, tx1 = tx0 + 2.2, sx0 = tx1 + 0.6, sx1 = 45.6;
        double chS0 = top - chH;
        // the chart
        root.add(Box.at(cx0, cx1, chS0, top).paint("cpChart", null).noClip().hit((x, s) -> {
            double px = (x - cx0) / (cx1 - cx0) * ColorPicker.XMAX;
            double py = (s - chS0) / (top - chS0) * ColorPicker.YMAX;
            return new Hit("cpick", (int) Math.round(px * 10000) * 10000 + (int) Math.round(py * 10000), null, 0, Box.DRAG);
        }));
        // brightness column: its white swatch, the bar, the gamut buttons under it
        int ng = ColorPicker.GAMUTS.length;
        Box br = Box.col().gap(0.1);
        br.x0 = bx0;
        br.x1 = bx1;
        br.s0 = chS0;
        br.s1 = top;
        br.add(Box.at(0, 0, 0, 0).fixed(0.6).paint("cpWhite", null));
        br.add(Box.at(0, 0, 0, 0).paint("cpBright", null).noClip().min(2).hit((x, s) -> null));
        br.add(Box.at(0, 0, 0, 0).fixed(ng * ColorPicker.GAM_ROW).paint("cpGamut", null).noClip());
        root.add(br);
        Box bar = br.kids.get(1), gam = br.kids.get(2);
        bar.hit = (x, s) -> new Hit("cbright", 0, null, (s - bar.s0) / (bar.s1 - bar.s0) * 100);
        gam.hit = (x, s) -> {
            int g = (int) Math.floor((gam.s1 - s) / ColorPicker.GAM_ROW);
            return g >= 0 && g < ng ? new Hit("cgamut", g, null, 0) : null;
        };
        // buttons: the tools fixed at the top, the libraries below as a list that scrolls when they do not all fit
        Box btns = Box.col();
        btns.x0 = tx0;
        btns.x1 = tx1;
        btns.s0 = bottom;
        btns.s1 = top;
        btns.noClip(); // the library list draws its scroll bar just outside its box
        int nt = ColorPicker.TOOLS.length;
        Box tools = Box.col().fixed(nt * ColorPicker.BTN_ROW);
        for (int r = 0; r < nt; r++) {
            tools.add(Box.at(0, 0, 0, 0).fixed(ColorPicker.BTN_ROW).paint("cpBtn", r).noClip().hit(new Hit("ctool", r, null, 0)));
        }
        btns.add(tools);
        int nl = ColorPicker.LIBRARIES.length;
        Box libs = Box.list(ColorPicker.BTN_ROW, 0, nl, e.displays.scroll[m]).bar().flags(Box.WHEEL).paint("cpLibList", null);
        for (int r = 0; r < nl; r++) {
            libs.add(Box.at(0, 0, 0, 0).cell(r, 0).paint("cpBtn", nt + r).noClip().hit(new Hit("clib", r, Integer.toString(m), 0)));
        }
        btns.add(libs);
        root.add(btns);
        // gels of the chosen library: a grid of swatches over the width that is left, a tap anywhere in it names its place
        int shown = Math.min(36, e.gels().size());
        int cols = Math.max(2, (int) ((sx1 - sx0) / 5.2));
        int rws = Math.max(1, (shown + cols - 1) / cols);
        double rowH = Math.min(3.0, Math.max(1.4, (top - bottom) / rws)), gw = (sx1 - sx0) / cols;
        root.add(Box.at(sx0, sx1, bottom, top).paint("cpGels", new double[] {cols, rowH}).noClip().hit((x, s) -> {
            int col = Math.min(cols - 1, (int) ((x - sx0) / gw));
            int row = (int) Math.floor((top - s) / rowH);
            return new Hit("cgel", row * cols + col, null, 0);
        }));
        // brightness, x, y fields: three rows, the bar part of each is a slider
        Box fields = Box.col();
        fields.x0 = 0.2;
        fields.x1 = bx1;
        fields.s0 = bottom;
        fields.s1 = bottom + fieldsH;
        for (int f = 0; f < 3; f++) {
            int ff = f;
            Box fb = Box.at(0, 0, 0, 0).fixed(ColorPicker.FIELD_ROW).paint("cpField", f).noClip();
            fb.hit = (x, s) -> x >= fb.x0 + 2.4 ? new Hit("cfield", ff, null, (x - fb.x0 - 2.4) / (fb.x1 - fb.x0 - 2.4)) : null;
            fields.add(fb);
        }
        root.add(fields);
        return root;
    }
}
