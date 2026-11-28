package dev.tonyd365.stagedesk.desk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * The SD-1's show and its command line: channels, patch, programmer, cue list with fades, and
 * submasters. Levels are percent (0-100). Keys are the strings in {@link DeskLayout}.
 *
 * <p>Command syntax: {@code Chan 1 Thru 10 @ Full Enter}, {@code Chan 5 + 7 @ 50 Enter},
 * {@code @ 30 Enter} (last selection), {@code Record Cue 1 Time 2.5 Enter}, {@code Record Enter}
 * (next cue), {@code Cue 3 Enter} (go to cue), {@code Cue 3 Time 5 Enter}, {@code Delete Cue 3 Enter},
 * {@code Record Sub 2 Enter}, {@code Delete Sub 2 Enter}. In patch mode {@code Chan 5 @ 101 Enter}
 * patches channel 5 to DMX address 101 ({@code @ Out} unpatches).
 */
public final class DeskEngine {

    public static final int CHANNELS = 48;
    public static final int SUBS = 12;
    /** Fade used by Back, in tenths of a second. */
    public static final int BACK_TIME = 10;

    public static final class Cue {
        public final byte[] levels = new byte[CHANNELS];
        /** Fade time in tenths of a second. */
        public int time = 30;
    }

    /** Manual levels, -1 = not in the programmer. */
    public final int[] prog = new int[CHANNELS];
    /** DMX address (1-512) of each channel, 0 = unpatched. */
    public final int[] patch = new int[CHANNELS];
    /** Cues by number in tenths (cue 1 = 10, cue 2.5 = 25). */
    public final TreeMap<Integer, Cue> cues = new TreeMap<>();
    public final float[] play = new float[CHANNELS];
    public final int[] subLevel = new int[SUBS];
    public final boolean[] subBump = new boolean[SUBS];
    public final byte[][] subContent = new byte[SUBS][CHANNELS];
    public int master = 100;
    public int universe;
    public boolean patchMode;
    /** Current cue (tenths), or -1. */
    public int current = -1;
    public final List<String> tokens = new ArrayList<>();
    public String message = "";
    public int[] selection = new int[0];

    private final float[] fadeFrom = new float[CHANNELS];
    private final float[] fadeTo = new float[CHANNELS];
    public int fadeTicks;
    public int fadeElapsed;
    public boolean fadePaused;

    public DeskEngine() {
        Arrays.fill(prog, -1);
        for (int i = 0; i < CHANNELS; i++) {
            patch[i] = i + 1;
        }
    }

    // ---- output ----

    /** Level of a channel from the programmer and playback, before submasters. */
    public float base(int ch) {
        return prog[ch] >= 0 ? prog[ch] : play[ch] * master / 100F;
    }

    public float sub(int ch) {
        float v = 0;
        for (int s = 0; s < SUBS; s++) {
            int f = subBump[s] ? 100 : subLevel[s];
            v = Math.max(v, subContent[s][ch] * f / 100F);
        }
        return v;
    }

    /** Final output level (highest takes precedence between base and submasters). */
    public float output(int ch) {
        return Math.max(base(ch), sub(ch));
    }

    public byte[] dmx() {
        byte[] out = new byte[512];
        for (int ch = 0; ch < CHANNELS; ch++) {
            int a = patch[ch];
            if (a >= 1 && a <= 512) {
                int v = Math.round(output(ch) * 255 / 100F);
                out[a - 1] = (byte) Math.max(v, Byte.toUnsignedInt(out[a - 1]));
            }
        }
        return out;
    }

    public boolean fading() {
        return fadeTicks > 0 && fadeElapsed < fadeTicks;
    }

    /** Advances a running fade by one tick; true if levels changed. */
    public boolean tick() {
        if (!fading() || fadePaused) {
            return false;
        }
        fadeElapsed++;
        float t = fadeElapsed / (float) fadeTicks;
        for (int i = 0; i < CHANNELS; i++) {
            play[i] = fadeFrom[i] + (fadeTo[i] - fadeFrom[i]) * t;
        }
        return true;
    }

    private void fadeTo(int cue, int tenths) {
        Cue c = cues.get(cue);
        current = cue;
        fadePaused = false;
        for (int i = 0; i < CHANNELS; i++) {
            fadeFrom[i] = play[i];
            fadeTo[i] = c.levels[i];
        }
        fadeTicks = Math.max(1, tenths * 2);
        fadeElapsed = 0;
        if (tenths == 0) {
            tick();
        }
    }

    // ---- playback ----

    public void go() {
        Integer next = current < 0 ? (cues.isEmpty() ? null : cues.firstKey()) : cues.higherKey(current);
        if (next == null) {
            message = "No next cue";
            return;
        }
        fadeTo(next, cues.get(next).time);
        message = "Go Cue " + cueName(next);
    }

    /** Stop/Back: holds a running fade, otherwise goes back one cue. */
    public void stopBack() {
        if (fading() && !fadePaused) {
            fadePaused = true;
            message = "Fade held";
            return;
        }
        Integer prev = current < 0 ? null : cues.lowerKey(current);
        if (prev == null) {
            message = "No previous cue";
            return;
        }
        fadeTo(prev, BACK_TIME);
        message = "Back to Cue " + cueName(prev);
    }

    public static String cueName(int tenths) {
        return tenths % 10 == 0 ? Integer.toString(tenths / 10) : (tenths / 10) + "." + (tenths % 10);
    }

    public void setSub(int s, int level) {
        subLevel[s] = Math.max(0, Math.min(100, level));
    }

    // ---- command line ----

    public String commandLine() {
        StringBuilder sb = new StringBuilder();
        for (String t : tokens) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(label(t));
        }
        return sb.toString();
    }

    public static String label(String t) {
        return switch (t) {
            case "CHAN" -> "Chan";
            case "AT" -> "@";
            case "THRU" -> "Thru";
            case "FULL" -> "Full";
            case "OUT" -> "Out";
            case "PLUS" -> "+";
            case "MINUS" -> "-";
            case "REC" -> "Record";
            case "CUE" -> "Cue";
            case "TIME" -> "Time";
            case "SUB" -> "Sub";
            case "DEL" -> "Delete";
            default -> t;
        };
    }

    private static boolean isNumber(String t) {
        return !t.isEmpty() && (Character.isDigit(t.charAt(0)) || t.charAt(0) == '.');
    }

    /** Presses one key of the command keypad, the screens' softkeys or the playback. */
    public void key(String k) {
        switch (k) {
            case "ENTER" -> execute();
            case "CLR" -> {
                if (tokens.isEmpty()) {
                    Arrays.fill(prog, -1);
                    message = "Programmer released";
                } else {
                    tokens.clear();
                    message = "";
                }
            }
            case "BKSP" -> {
                if (!tokens.isEmpty()) {
                    String last = tokens.remove(tokens.size() - 1);
                    if (isNumber(last) && last.length() > 1) {
                        tokens.add(last.substring(0, last.length() - 1));
                    }
                }
            }
            case "NEXT", "LAST" -> {
                int ch = selection.length > 0 ? selection[selection.length - 1] : -1;
                ch = Math.floorMod(ch + (k.equals("NEXT") ? 1 : -1), CHANNELS);
                selection = new int[] {ch};
                tokens.clear();
                tokens.add("CHAN");
                tokens.add(Integer.toString(ch + 1));
            }
            case "GO" -> go();
            case "BACK" -> stopBack();
            case "PATCH" -> {
                patchMode = !patchMode;
                tokens.clear();
                message = patchMode ? "Patch: Chan n @ address Enter" : "Live";
            }
            case "UNIV-" -> universe = Math.max(0, universe - 1);
            case "UNIV+" -> universe = Math.min(63, universe + 1);
            case "REL" -> {
                Arrays.fill(prog, -1);
                message = "Programmer released";
            }
            default -> {
                if (k.length() == 1 && (Character.isDigit(k.charAt(0)) || k.equals("."))) {
                    if (!tokens.isEmpty() && isNumber(tokens.get(tokens.size() - 1))) {
                        String last = tokens.remove(tokens.size() - 1);
                        if (last.length() < 5 && !(k.equals(".") && last.contains("."))) {
                            last += k;
                        }
                        tokens.add(last);
                    } else {
                        tokens.add(k);
                    }
                } else if (tokens.size() < 24) {
                    tokens.add(k);
                }
            }
        }
    }

    /** Appends "Chan n" (or "+ n" after a selection) for a tap on the channel grid. */
    public void tapChannel(int ch) {
        if (!tokens.isEmpty() && isNumber(tokens.get(tokens.size() - 1))) {
            tokens.add("PLUS");
        } else if (tokens.isEmpty()) {
            tokens.add("CHAN");
        }
        tokens.add(Integer.toString(ch + 1));
    }

    public void tapCue(int cue) {
        if (tokens.isEmpty() || !tokens.get(tokens.size() - 1).equals("CUE")) {
            tokens.add("CUE");
        }
        tokens.add(cueName(cue));
    }

    private void execute() {
        List<String> t = new ArrayList<>(tokens);
        String cmd = commandLine();
        tokens.clear();
        if (t.isEmpty()) {
            return;
        }
        try {
            switch (t.get(0)) {
                case "REC" -> record(t.subList(1, t.size()));
                case "CUE" -> cueCommand(t.subList(1, t.size()));
                case "DEL" -> delete(t.subList(1, t.size()));
                case "SUB" -> {
                    int s = subIndex(t, 1);
                    expect(t, 2, "AT");
                    setSub(s, level(t.subList(3, t.size())));
                }
                default -> levels(t);
            }
            if (message.isEmpty() || message.startsWith("Error")) {
                message = cmd;
            }
        } catch (IllegalArgumentException e) {
            message = "Error: " + e.getMessage() + " (" + cmd + ")";
        }
    }

    private static void expect(List<String> t, int i, String token) {
        if (i >= t.size() || !t.get(i).equals(token)) {
            throw new IllegalArgumentException("expected " + label(token));
        }
    }

    private static double number(List<String> t, int i) {
        if (i >= t.size() || !isNumber(t.get(i))) {
            throw new IllegalArgumentException("expected a number");
        }
        try {
            return Double.parseDouble(t.get(i));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("bad number");
        }
    }

    private static int cueKey(List<String> t, int i) {
        int k = (int) Math.round(number(t, i) * 10);
        if (k <= 0 || k > 99990) {
            throw new IllegalArgumentException("bad cue number");
        }
        return k;
    }

    private static int subIndex(List<String> t, int i) {
        int s = (int) number(t, i);
        if (s < 1 || s > SUBS) {
            throw new IllegalArgumentException("sub 1-" + SUBS);
        }
        return s - 1;
    }

    private static int level(List<String> t) {
        if (t.size() == 1 && t.get(0).equals("FULL")) {
            return 100;
        }
        if (t.size() == 1 && t.get(0).equals("OUT")) {
            return 0;
        }
        if (t.size() == 1) {
            return (int) Math.max(0, Math.min(100, Math.round(number(t, 0))));
        }
        throw new IllegalArgumentException("expected a level");
    }

    private void levels(List<String> t) {
        int at = t.indexOf("AT");
        List<String> sel = at < 0 ? t : t.subList(0, at);
        int[] chans = sel.isEmpty() ? selection : parseSelection(sel);
        if (chans.length == 0) {
            throw new IllegalArgumentException("no channels");
        }
        selection = chans;
        message = "";
        if (at < 0) {
            return;
        }
        List<String> value = t.subList(at + 1, t.size());
        if (patchMode) {
            int addr = value.size() == 1 && value.get(0).equals("OUT") ? 0 : (int) number(value, 0);
            if (addr < 0 || addr > 512) {
                throw new IllegalArgumentException("address 1-512");
            }
            for (int i = 0; i < chans.length; i++) {
                patch[chans[i]] = addr == 0 ? 0 : Math.min(512, addr + i);
            }
            return;
        }
        int v = level(value);
        for (int ch : chans) {
            prog[ch] = v;
        }
    }

    private static int[] parseSelection(List<String> t) {
        TreeSet<Integer> set = new TreeSet<>();
        int i = t.get(0).equals("CHAN") ? 1 : 0;
        boolean add = true;
        while (i < t.size()) {
            int a = (int) number(t, i++);
            int b = a;
            if (i < t.size() && t.get(i).equals("THRU")) {
                b = (int) number(t, i + 1);
                i += 2;
            }
            for (int c = Math.min(a, b); c <= Math.max(a, b); c++) {
                if (c >= 1 && c <= CHANNELS) {
                    if (add) {
                        set.add(c - 1);
                    } else {
                        set.remove(c - 1);
                    }
                }
            }
            if (i < t.size()) {
                String op = t.get(i++);
                if (op.equals("PLUS")) {
                    add = true;
                } else if (op.equals("MINUS")) {
                    add = false;
                } else {
                    throw new IllegalArgumentException("unexpected " + label(op));
                }
            }
        }
        return set.stream().mapToInt(Integer::intValue).toArray();
    }

    private void record(List<String> t) {
        if (!t.isEmpty() && t.get(0).equals("SUB")) {
            int s = subIndex(t, 1);
            for (int ch = 0; ch < CHANNELS; ch++) {
                subContent[s][ch] = (byte) Math.max(0, prog[ch]);
            }
            Arrays.fill(prog, -1);
            message = "Recorded Sub " + (s + 1);
            return;
        }
        int i = !t.isEmpty() && t.get(0).equals("CUE") ? 1 : 0;
        int key;
        if (i < t.size() && isNumber(t.get(i))) {
            key = cueKey(t, i++);
        } else {
            int last = current >= 0 ? current : (cues.isEmpty() ? 0 : cues.lastKey());
            key = (last / 10 + 1) * 10;
            while (cues.containsKey(key)) {
                key += 10;
            }
        }
        Cue c = new Cue();
        Cue old = cues.get(key);
        if (old != null) {
            c.time = old.time;
        }
        if (i < t.size()) {
            expect(t, i, "TIME");
            c.time = time(t, i + 1);
        }
        for (int ch = 0; ch < CHANNELS; ch++) {
            c.levels[ch] = (byte) Math.round(base(ch) * (prog[ch] >= 0 ? 1 : 100F / Math.max(1, master)));
            play[ch] = c.levels[ch];
        }
        cues.put(key, c);
        current = key;
        fadeTicks = 0;
        Arrays.fill(prog, -1);
        message = "Recorded Cue " + cueName(key) + " (" + c.time / 10F + "s)";
    }

    private static int time(List<String> t, int i) {
        int v = (int) Math.round(number(t, i) * 10);
        if (v < 0 || v > 6000) {
            throw new IllegalArgumentException("time 0-600s");
        }
        return v;
    }

    private void cueCommand(List<String> t) {
        int key = cueKey(t, 0);
        Cue c = cues.get(key);
        if (c == null) {
            throw new IllegalArgumentException("no cue " + cueName(key));
        }
        if (t.size() > 1) {
            expect(t, 1, "TIME");
            c.time = time(t, 2);
            message = "Cue " + cueName(key) + " time " + c.time / 10F + "s";
            return;
        }
        fadeTo(key, c.time);
        message = "Go To Cue " + cueName(key);
    }

    private void delete(List<String> t) {
        if (!t.isEmpty() && t.get(0).equals("SUB")) {
            int s = subIndex(t, 1);
            Arrays.fill(subContent[s], (byte) 0);
            message = "Deleted Sub " + (s + 1);
            return;
        }
        expect(t, 0, "CUE");
        int key = cueKey(t, 1);
        if (cues.remove(key) == null) {
            throw new IllegalArgumentException("no cue " + cueName(key));
        }
        if (current == key) {
            current = -1;
        }
        message = "Deleted Cue " + cueName(key);
    }

    // ---- saving ----

    /** @param full false leaves out the cues and submaster contents (live updates during a fade) */
    public void save(CompoundTag tag, boolean full) {
        byte[] p = new byte[CHANNELS];
        for (int i = 0; i < CHANNELS; i++) {
            p[i] = (byte) prog[i];
        }
        tag.putByteArray("prog", p);
        tag.putIntArray("patch", patch);
        int[] pl = new int[CHANNELS];
        for (int i = 0; i < CHANNELS; i++) {
            pl[i] = Math.round(play[i] * 10);
        }
        tag.putIntArray("play", pl);
        tag.putIntArray("subLevel", subLevel);
        byte[] bump = new byte[SUBS];
        for (int i = 0; i < SUBS; i++) {
            bump[i] = (byte) (subBump[i] ? 1 : 0);
        }
        tag.putByteArray("subBump", bump);
        tag.putInt("master", master);
        tag.putInt("universe", universe);
        tag.putBoolean("patchMode", patchMode);
        tag.putInt("current", current);
        tag.putString("cmd", String.join(" ", tokens));
        tag.putString("msg", message);
        tag.putIntArray("sel", selection);
        tag.putIntArray("fade", new int[] {fadeTicks, fadeElapsed, fadePaused ? 1 : 0});
        float[][] ft = {fadeFrom, fadeTo};
        for (int k = 0; k < 2; k++) {
            int[] a = new int[CHANNELS];
            for (int i = 0; i < CHANNELS; i++) {
                a[i] = Math.round(ft[k][i] * 10);
            }
            tag.putIntArray(k == 0 ? "fadeFrom" : "fadeTo", a);
        }
        if (!full) {
            return;
        }
        ListTag list = new ListTag();
        for (Map.Entry<Integer, Cue> e : cues.entrySet()) {
            CompoundTag c = new CompoundTag();
            c.putInt("n", e.getKey());
            c.putInt("time", e.getValue().time);
            c.putByteArray("levels", e.getValue().levels);
            list.add(c);
        }
        tag.put("cues", list);
        ListTag subs = new ListTag();
        for (int s = 0; s < SUBS; s++) {
            CompoundTag c = new CompoundTag();
            c.putByteArray("levels", subContent[s]);
            subs.add(c);
        }
        tag.put("subs", subs);
    }

    public void load(CompoundTag tag) {
        byte[] p = tag.getByteArray("prog");
        for (int i = 0; i < CHANNELS && i < p.length; i++) {
            prog[i] = p[i];
        }
        copy(tag.getIntArray("patch"), patch);
        int[] pl = tag.getIntArray("play");
        for (int i = 0; i < CHANNELS && i < pl.length; i++) {
            play[i] = pl[i] / 10F;
        }
        copy(tag.getIntArray("subLevel"), subLevel);
        byte[] bump = tag.getByteArray("subBump");
        for (int i = 0; i < SUBS && i < bump.length; i++) {
            subBump[i] = bump[i] != 0;
        }
        master = tag.contains("master") ? tag.getInt("master") : 100;
        universe = tag.getInt("universe");
        patchMode = tag.getBoolean("patchMode");
        current = tag.contains("current") ? tag.getInt("current") : -1;
        tokens.clear();
        String cmd = tag.getString("cmd");
        if (!cmd.isEmpty()) {
            tokens.addAll(List.of(cmd.split(" ")));
        }
        message = tag.getString("msg");
        selection = tag.getIntArray("sel");
        int[] f = tag.getIntArray("fade");
        if (f.length == 3) {
            fadeTicks = f[0];
            fadeElapsed = f[1];
            fadePaused = f[2] != 0;
        }
        int[] ff = tag.getIntArray("fadeFrom"), ftt = tag.getIntArray("fadeTo");
        for (int i = 0; i < CHANNELS && i < ff.length && i < ftt.length; i++) {
            fadeFrom[i] = ff[i] / 10F;
            fadeTo[i] = ftt[i] / 10F;
        }
        if (tag.contains("cues", Tag.TAG_LIST)) {
            cues.clear();
            for (Tag e : tag.getList("cues", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) e;
                Cue cue = new Cue();
                cue.time = c.getInt("time");
                byte[] l = c.getByteArray("levels");
                System.arraycopy(l, 0, cue.levels, 0, Math.min(l.length, CHANNELS));
                cues.put(c.getInt("n"), cue);
            }
        }
        if (tag.contains("subs", Tag.TAG_LIST)) {
            ListTag subs = tag.getList("subs", Tag.TAG_COMPOUND);
            for (int s = 0; s < SUBS && s < subs.size(); s++) {
                byte[] l = subs.getCompound(s).getByteArray("levels");
                Arrays.fill(subContent[s], (byte) 0);
                System.arraycopy(l, 0, subContent[s], 0, Math.min(l.length, CHANNELS));
            }
        }
    }

    private static void copy(int[] from, int[] to) {
        System.arraycopy(from, 0, to, 0, Math.min(from.length, to.length));
    }
}
