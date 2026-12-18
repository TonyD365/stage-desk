package dev.tonyd365.stagedesk.desk;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.tonyd365.stagedesk.desk.DeskEngine.FixtureType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fixture profiles: lights described in JSON files, so the library grows without code. A file holds one profile
 * object, an array of them, or {@code {"profiles": [...]}}. See docs/guide/fixture-profiles.md for the format.
 * Nothing here throws on bad input: a file or profile that is wrong is logged and skipped.
 */
public final class FixtureProfiles {

    private static final Logger LOG = LoggerFactory.getLogger("StageDesk");
    /** Folder inside a mod jar (under data/&lt;namespace&gt;/) that holds profiles. */
    public static final String DIR = "stagedesk_fixtures";

    private FixtureProfiles() {
    }

    /** What a load did. */
    public record Result(List<FixtureType> profiles, int files, int skipped) {
    }

    /** One profile file's text with a name for the log. */
    public record Source(String name, String text) {
    }

    /** What the places searched held: profile files, and gobo pictures by id ("namespace:name"). */
    public static final class Found {
        public final List<Source> sources = new ArrayList<>();
        public final Map<String, byte[]> pngs = new java.util.TreeMap<>();
    }

    /** Gobo pictures as 16 x 16 bitmaps (a row is a 16-bit mask, bit 15 = left), by id. Replaced with the library. */
    private static volatile Map<String, int[]> images = Map.of();

    /** The bitmap of a gobo picture id, or null. */
    public static int[] bitmap(String id) {
        return id == null ? null : images.get(id);
    }

    /** Where {@link #reload} looks on disk (config folder, mod jars); set once at startup. */
    private static volatile java.util.function.Supplier<Found> disk = Found::new;

    /** A PNG as a 16 x 16 bitmap: a cell is lit when most of it is bright and not transparent. Null when it cannot be read. */
    public static int[] bake(byte[] png) {
        try {
            java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(png));
            if (im == null || im.getWidth() < 1 || im.getHeight() < 1) {
                return null;
            }
            int[] rows = new int[16];
            for (int cy = 0; cy < 16; cy++) {
                for (int cx = 0; cx < 16; cx++) {
                    int x0 = cx * im.getWidth() / 16, x1 = Math.max(x0 + 1, (cx + 1) * im.getWidth() / 16);
                    int y0 = cy * im.getHeight() / 16, y1 = Math.max(y0 + 1, (cy + 1) * im.getHeight() / 16);
                    double lit = 0;
                    int n = 0;
                    for (int y = y0; y < y1 && y < im.getHeight(); y++) {
                        for (int x = x0; x < x1 && x < im.getWidth(); x++) {
                            int argb = im.getRGB(x, y);
                            double lum = (((argb >> 16) & 255) * 0.299 + ((argb >> 8) & 255) * 0.587 + (argb & 255) * 0.114) / 255.0;
                            lit += ((argb >>> 24) / 255.0) * lum;
                            n++;
                        }
                    }
                    if (n > 0 && lit / n >= 0.5) {
                        rows[cy] |= 1 << (15 - cx);
                    }
                }
            }
            return rows;
        } catch (java.io.IOException | RuntimeException | LinkageError ex) {
            return null;
        }
    }

    private static final Map<String, Integer> PARAM_NAMES = Map.ofEntries(
        Map.entry("intensity", DeskEngine.INT), Map.entry("int", DeskEngine.INT), Map.entry("dimmer", DeskEngine.INT),
        Map.entry("pan", DeskEngine.PAN), Map.entry("tilt", DeskEngine.TILT), Map.entry("red", DeskEngine.RED),
        Map.entry("green", DeskEngine.GREEN), Map.entry("blue", DeskEngine.BLUE), Map.entry("zoom", DeskEngine.FOCUS),
        Map.entry("gobo", DeskEngine.GOBO), Map.entry("iris", DeskEngine.IRIS), Map.entry("edge", DeskEngine.EDGE),
        Map.entry("frost", DeskEngine.FROST), Map.entry("strobe", DeskEngine.STROBE), Map.entry("shutter", DeskEngine.STROBE),
        Map.entry("shutterstrobe", DeskEngine.SHUTTER_STROBE),
        Map.entry("goborot", DeskEngine.GOBOROT), Map.entry("goborotate", DeskEngine.GOBOROT), Map.entry("goborotation", DeskEngine.GOBOROT),
        Map.entry("prism", DeskEngine.PRISM),
        Map.entry("prismrot", DeskEngine.PRISMROT), Map.entry("prismrotation", DeskEngine.PRISMROT),
        Map.entry("animation", DeskEngine.ANIM), Map.entry("animationwheel", DeskEngine.ANIM),
        Map.entry("animrot", DeskEngine.ANIMROT), Map.entry("animationrotation", DeskEngine.ANIMROT),
        Map.entry("framerot", DeskEngine.FRAMEROT), Map.entry("framingrotation", DeskEngine.FRAMEROT),
        Map.entry("shutterathrust", DeskEngine.THRUST_A), Map.entry("shutteraangle", DeskEngine.ANGLE_A),
        Map.entry("shutterbthrust", DeskEngine.THRUST_B), Map.entry("shutterbangle", DeskEngine.ANGLE_B),
        Map.entry("shuttercthrust", DeskEngine.THRUST_C), Map.entry("shuttercangle", DeskEngine.ANGLE_C),
        Map.entry("shutterdthrust", DeskEngine.THRUST_D), Map.entry("shutterdangle", DeskEngine.ANGLE_D),
        Map.entry("shutter1a", DeskEngine.PUSHROD), Map.entry("shutter1b", DeskEngine.PUSHROD - 1),
        Map.entry("shutter2a", DeskEngine.PUSHROD - 2), Map.entry("shutter2b", DeskEngine.PUSHROD - 3),
        Map.entry("shutter3a", DeskEngine.PUSHROD - 4), Map.entry("shutter3b", DeskEngine.PUSHROD - 5),
        Map.entry("shutter4a", DeskEngine.PUSHROD - 6), Map.entry("shutter4b", DeskEngine.PUSHROD - 7));

    private static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replaceAll("[\\s_\\-]+", "");
    }

    /** The slot code of a JSON slot name ("red", "pan fine", "spare"), or throws IllegalArgumentException. */
    static int slot(String name) {
        String n = norm(name);
        if (n.isEmpty() || n.equals("spare") || n.equals("none") || n.equals("unused")) {
            return DeskEngine.SPARE;
        }
        boolean fine = n.endsWith("fine");
        if (fine && (DeskEngine.isPushrod(PARAM_NAMES.getOrDefault(n.substring(0, n.length() - 4), 0))
                || PARAM_NAMES.getOrDefault(n.substring(0, n.length() - 4), 0) == DeskEngine.SHUTTER_STROBE)) {
            throw new IllegalArgumentException("slot \"" + name + "\": this channel is 8-bit");
        }
        if (fine) {
            n = n.substring(0, n.length() - 4);
        }
        Integer q = PARAM_NAMES.get(n);
        if (q == null) {
            throw new IllegalArgumentException("unknown slot \"" + name + "\"");
        }
        return fine ? DeskEngine.fineOf(q) : q;
    }

    private static String str(JsonObject o, String key) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonPrimitive()) {
            throw new IllegalArgumentException("\"" + key + "\" is missing");
        }
        String s = e.getAsString().trim();
        if (s.isEmpty() || s.indexOf('|') >= 0) {
            throw new IllegalArgumentException("\"" + key + "\" must be text without a | in it");
        }
        return s;
    }

    /** The entries of a gobo wheel: [{"name", "value" or "range":[lo,hi] (DMX 0-255), "image"}]. */
    static List<DeskEngine.GoboEntry> gobos(JsonElement e) {
        if (!e.isJsonArray() || e.getAsJsonArray().isEmpty() || e.getAsJsonArray().size() > 64) {
            throw new IllegalArgumentException("\"gobos\" must be a list of 1 to 64 entries");
        }
        List<DeskEngine.GoboEntry> out = new ArrayList<>();
        for (JsonElement it : e.getAsJsonArray()) {
            if (!it.isJsonObject()) {
                throw new IllegalArgumentException("a gobo entry must be an object");
            }
            JsonObject g = it.getAsJsonObject();
            String name = str(g, "name");
            int lo, hi;
            if (g.has("range")) {
                JsonArray r = g.get("range").getAsJsonArray();
                if (r.size() != 2) {
                    throw new IllegalArgumentException("gobo \"" + name + "\": range must be [low, high]");
                }
                lo = r.get(0).getAsInt();
                hi = r.get(1).getAsInt();
            } else if (g.has("value")) {
                int v = g.get("value").getAsInt(); // the desk moves in whole percents (2.55 DMX): a single value gets 1 either side
                lo = Math.max(0, v - 1);
                hi = Math.min(255, v + 1);
            } else {
                throw new IllegalArgumentException("gobo \"" + name + "\" needs a value or a range");
            }
            if (lo < 0 || hi > 255 || lo > hi) {
                throw new IllegalArgumentException("gobo \"" + name + "\": DMX values are 0-255, low first");
            }
            String img = g.has("image") && g.get("image").isJsonPrimitive() ? g.get("image").getAsString().trim() : "";
            if (!img.isEmpty() && img.indexOf(':') < 0) {
                img = "stagedesk:" + img;
            }
            out.add(new DeskEngine.GoboEntry(name, lo, hi, img));
        }
        return out;
    }

    /** Parses one profile object. */
    static FixtureType profile(JsonObject o) {
        String maker = str(o, "maker"), model = str(o, "model");
        String mode = o.has("mode") ? o.get("mode").getAsString().trim() : "";
        if (mode.indexOf('|') >= 0) {
            throw new IllegalArgumentException("\"mode\" must not contain |");
        }
        String fid = o.has("fixtureId") && o.get("fixtureId").isJsonPrimitive() ? o.get("fixtureId").getAsString().trim() : null;
        if (fid != null && fid.isEmpty()) {
            fid = null;
        }
        JsonElement se = o.get("slots");
        if (se == null || !se.isJsonArray() || se.getAsJsonArray().isEmpty() || se.getAsJsonArray().size() > 512) {
            throw new IllegalArgumentException("\"slots\" must be a list of 1 to 512 names");
        }
        JsonArray sa = se.getAsJsonArray();
        int[] slots = new int[sa.size()];
        boolean any = false;
        Set<Integer> coarse = new HashSet<>();
        for (int i = 0; i < slots.length; i++) {
            slots[i] = slot(sa.get(i).getAsString());
            if (slots[i] != DeskEngine.SPARE && !DeskEngine.isFine(slots[i])) {
                coarse.add(slots[i]);
                any = true;
            }
        }
        for (int i = 0; i < slots.length; i++) { // a fine byte with no coarse byte, or a second fine byte, drives nothing
            if (DeskEngine.isFine(slots[i])) {
                int fn = slots[i];
                boolean dup = false;
                for (int j = 0; j < i; j++) {
                    dup |= slots[j] == fn;
                }
                if (dup || !coarse.contains(DeskEngine.paramOf(fn))) {
                    LOG.warn("Fixture profile {} {}: slot {} is a fine byte without its coarse byte; it is treated as spare", maker, model, i + 1);
                    slots[i] = DeskEngine.SPARE;
                }
            }
        }
        if (!any) {
            throw new IllegalArgumentException("no slot carries a parameter");
        }
        double[][] ranges = null;
        if (o.has("ranges") && o.get("ranges").isJsonObject()) {
            ranges = new double[DeskEngine.NP][];
            for (Map.Entry<String, JsonElement> en : o.getAsJsonObject("ranges").entrySet()) {
                int q = slot(en.getKey());
                if (q < 0 || !en.getValue().isJsonArray() || en.getValue().getAsJsonArray().size() != 2) {
                    throw new IllegalArgumentException("range \"" + en.getKey() + "\" must be [min, max] of a parameter");
                }
                double a = en.getValue().getAsJsonArray().get(0).getAsDouble(), b = en.getValue().getAsJsonArray().get(1).getAsDouble();
                if (!(a < b) || Double.isInfinite(a) || Double.isInfinite(b)) {
                    throw new IllegalArgumentException("range \"" + en.getKey() + "\" needs min < max");
                }
                ranges[q] = new double[] {a, b};
            }
        }
        List<DeskEngine.GoboEntry> gobos = List.of();
        if (o.has("gobos")) {
            if (!coarse.contains(DeskEngine.GOBO)) {
                LOG.warn("Fixture profile {} {}: \"gobos\" is ignored because no slot carries the gobo", maker, model);
            } else {
                gobos = gobos(o.get("gobos"));
            }
        }
        List<String> aliases = new ArrayList<>();
        if (o.has("aliases") && o.get("aliases").isJsonArray()) {
            o.getAsJsonArray("aliases").forEach(x -> aliases.add(x.getAsString()));
        }
        return new FixtureType(maker + " " + model + (mode.isEmpty() ? "" : " " + mode), fid, slots, maker, model, mode, ranges, gobos, List.copyOf(aliases));
    }

    /** Parses a file's text into profiles; wrong profiles are logged and counted in {@code bad[0]}. */
    static List<Object[]> parse(String name, String text, int[] bad) {
        List<Object[]> out = new ArrayList<>();
        List<JsonElement> items = new ArrayList<>();
        try {
            JsonElement root = JsonParser.parseString(text);
            if (root.isJsonArray()) {
                root.getAsJsonArray().forEach(items::add);
            } else if (root.isJsonObject() && root.getAsJsonObject().has("profiles")) {
                root.getAsJsonObject().getAsJsonArray("profiles").forEach(items::add);
            } else {
                items.add(root);
            }
        } catch (RuntimeException ex) {
            LOG.warn("Fixture profile file {} skipped: not valid JSON ({})", name, ex.getMessage());
            bad[0]++;
            return out;
        }
        int n = 0;
        for (JsonElement it : items) {
            n++;
            try {
                if (!it.isJsonObject()) {
                    throw new IllegalArgumentException("not an object");
                }
                out.add(new Object[] {profile(it.getAsJsonObject()), it.toString()});
            } catch (RuntimeException ex) {
                LOG.warn("Fixture profile {} in {} skipped: {}", n, name, ex.getMessage());
                bad[0]++;
            }
        }
        return out;
    }

    /**
     * Builds the library: the built-ins, then every valid profile from the sources, sorted by maker, model and mode
     * so every machine with the same files gets the same order. A profile whose id (maker|model|mode) is already
     * taken is skipped; the same profile found twice (a mod's assets seen by the jar and the resource manager) counts once.
     */
    public static Result build(List<Source> sources) {
        int[] bad = {0};
        List<Object[]> all = new ArrayList<>();
        for (Source s : sources) {
            for (Object[] p : parse(s.name(), s.text(), bad)) {
                all.add(new Object[] {p[0], s.name(), p[1]});
            }
        }
        all.sort(Comparator.<Object[], String>comparing(a -> ((FixtureType) a[0]).id().toLowerCase(Locale.ROOT))
            .thenComparing(a -> ((FixtureType) a[0]).id()).thenComparing(a -> (String) a[1]));
        Map<String, String> seen = new java.util.HashMap<>();
        DeskEngine.BUILTIN.forEach(t -> seen.put(t.id(), null));
        List<FixtureType> ok = new ArrayList<>();
        for (Object[] a : all) {
            FixtureType t = (FixtureType) a[0];
            if (!seen.containsKey(t.id())) {
                seen.put(t.id(), (String) a[2]);
                ok.add(t);
            } else if (!((String) a[2]).equals(seen.get(t.id()))) {
                LOG.warn("Fixture profile {} from {} skipped: the id {} is already in the library", t.name(), a[1], t.id());
                bad[0]++;
            }
        }
        return new Result(ok, sources.size(), bad[0]);
    }

    /** Sets the library to the built-ins plus the profiles found, and the gobo pictures. */
    public static Result apply(Found f) {
        Result r = build(f.sources);
        Map<String, int[]> im = new java.util.HashMap<>();
        f.pngs.forEach((id, png) -> {
            int[] b = bake(png);
            if (b != null) {
                im.put(id, b);
            } else {
                LOG.warn("Gobo picture {} could not be read as a PNG", id);
            }
        });
        images = Map.copyOf(im);
        List<FixtureType> lib = new ArrayList<>(DeskEngine.BUILTIN);
        lib.addAll(r.profiles());
        DeskEngine.setLibrary(List.copyOf(lib));
        for (FixtureType t : r.profiles()) {
            for (DeskEngine.GoboEntry g : t.gobos()) {
                if (!g.image().isEmpty() && !im.containsKey(g.image())) {
                    LOG.warn("Fixture profile {}: gobo \"{}\" has no picture {}", t.id(), g.name(), g.image());
                }
            }
        }
        LOG.info("Fixture library: {} built in, {} loaded from {} profile file(s), {} skipped; {} gobo picture(s)", DeskEngine.BUILTIN.size(), r.profiles().size(), r.files(), r.skipped(), im.size());
        return r;
    }

    /** Builds the library from the places on disk (see {@link #addDisk}) plus {@code extra} (the client's resource packs), or null. */
    public static Result reload(Found extra) {
        Found f = disk.get();
        if (extra != null) {
            f.sources.addAll(extra.sources);
            extra.pngs.forEach(f.pngs::putIfAbsent);
        }
        return apply(f);
    }

    /** Remembers where to look on disk, and builds the library from there. Never throws. */
    public static void start(Path configDir, List<Path> modAssetDirs, List<Path> modDataDirs) {
        disk = () -> {
            Found f = new Found();
            addBundled(f);
            modAssetDirs.forEach(p -> addAssets(p, f));
            modDataDirs.forEach(p -> addData(p, f));
            if (configDir != null) {
                addConfig(configDir, f);
            }
            return f;
        };
        reload(null);
    }

    private static List<Path> list(Path dir, String ext) {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> st = Files.list(dir)) {
            return st.filter(p -> p.getFileName().toString().endsWith(ext) && Files.isRegularFile(p)).sorted().toList();
        } catch (IOException ex) {
            LOG.warn("Folder {} could not be listed: {}", dir, ex.toString());
            return List.of();
        }
    }

    private static void readJson(Path dir, Found f) {
        for (Path p : list(dir, ".json")) {
            try {
                f.sources.add(new Source(p.toString(), Files.readString(p, StandardCharsets.UTF_8)));
            } catch (IOException | RuntimeException ex) {
                LOG.warn("Fixture profile file {} could not be read: {}", p, ex.toString());
                f.sources.add(new Source(p.toString(), "")); // counted as skipped (not valid JSON)
            }
        }
    }

    private static List<Path> dirs(Path dir) {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> st = Files.list(dir)) {
            return st.filter(Files::isDirectory).sorted().toList();
        } catch (IOException ex) {
            return List.of();
        }
    }

    /** An {@code assets} folder: {@code <ns>/stagedesk/fixtures/*.json} and {@code <ns>/textures/stagedesk/gobos/*.png}. */
    public static void addAssets(Path assets, Found f) {
        for (Path ns : dirs(assets)) {
            readJson(ns.resolve("stagedesk").resolve("fixtures"), f);
            for (Path png : list(ns.resolve("textures").resolve("stagedesk").resolve("gobos"), ".png")) {
                try {
                    String n = png.getFileName().toString();
                    f.pngs.putIfAbsent(ns.getFileName().toString().replace("/", "") + ":" + n.substring(0, n.length() - 4), Files.readAllBytes(png));
                } catch (IOException | RuntimeException ex) {
                    LOG.warn("Gobo picture {} could not be read: {}", png, ex.toString());
                }
            }
        }
    }

    /** A {@code data} folder: {@code <ns>/stagedesk_fixtures/*.json}. */
    public static void addData(Path data, Found f) {
        for (Path ns : dirs(data)) {
            readJson(ns.resolve(DIR), f);
        }
    }

    /** A resource pack: a folder, or a zip, with {@code assets/} (and {@code data/}) in it. */
    public static void addPack(Path pack, Found f) {
        try {
            if (Files.isDirectory(pack)) {
                addAssets(pack.resolve("assets"), f);
                addData(pack.resolve("data"), f);
            } else {
                try (java.nio.file.FileSystem fs = java.nio.file.FileSystems.newFileSystem(pack)) {
                    Path root = fs.getPath("/");
                    addAssets(root.resolve("assets"), f);
                    addData(root.resolve("data"), f);
                }
            }
        } catch (IOException | RuntimeException ex) {
            LOG.warn("Pack {} could not be read: {}", pack, ex.toString());
            f.sources.add(new Source(pack.toString(), ""));
        }
    }

    /** {@code config/stagedesk/fixtures/*.json} and every pack (zip or folder) in {@code config/stagedesk/packs}. */
    public static void addConfig(Path configDir, Found f) {
        Path base = configDir.resolve("stagedesk");
        readJson(base.resolve("fixtures"), f);
        Path packs = base.resolve("packs");
        if (Files.isDirectory(packs)) {
            try (Stream<Path> st = Files.list(packs)) {
                st.filter(p -> Files.isDirectory(p) || p.getFileName().toString().endsWith(".zip")).sorted().forEach(p -> addPack(p, f));
            } catch (IOException ex) {
                LOG.warn("Pack folder {} could not be listed: {}", packs, ex.toString());
            }
        }
    }

    /** The profiles and pictures inside StageDesk's own jar (listed in bundled.txt, so tests find them on the classpath too). */
    public static void addBundled(Found f) {
        String base = "/assets/stagedesk/";
        try (InputStream in = FixtureProfiles.class.getResourceAsStream(base + "bundled.txt")) {
            if (in == null) {
                return;
            }
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                String n = line.trim();
                if (n.isEmpty()) {
                    continue;
                }
                try (InputStream r = FixtureProfiles.class.getResourceAsStream(base + n)) {
                    if (r == null) {
                        continue;
                    }
                    byte[] data = r.readAllBytes();
                    if (n.endsWith(".json")) {
                        f.sources.add(new Source("stagedesk:" + n, new String(data, StandardCharsets.UTF_8)));
                    } else if (n.endsWith(".png")) {
                        String id = n.substring(n.lastIndexOf('/') + 1, n.length() - 4);
                        f.pngs.putIfAbsent("stagedesk:" + id, data);
                    }
                }
            }
        } catch (IOException ex) {
            LOG.warn("Built-in profiles could not be read: {}", ex.toString());
        }
    }
}
