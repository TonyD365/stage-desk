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

    private static final Map<String, Integer> PARAM_NAMES = Map.ofEntries(
        Map.entry("intensity", DeskEngine.INT), Map.entry("int", DeskEngine.INT), Map.entry("dimmer", DeskEngine.INT),
        Map.entry("pan", DeskEngine.PAN), Map.entry("tilt", DeskEngine.TILT), Map.entry("red", DeskEngine.RED),
        Map.entry("green", DeskEngine.GREEN), Map.entry("blue", DeskEngine.BLUE), Map.entry("zoom", DeskEngine.FOCUS),
        Map.entry("gobo", DeskEngine.GOBO), Map.entry("iris", DeskEngine.IRIS), Map.entry("edge", DeskEngine.EDGE),
        Map.entry("frost", DeskEngine.FROST), Map.entry("strobe", DeskEngine.STROBE), Map.entry("shutter", DeskEngine.STROBE),
        Map.entry("goborot", DeskEngine.GOBOROT), Map.entry("goborotate", DeskEngine.GOBOROT), Map.entry("goborotation", DeskEngine.GOBOROT),
        Map.entry("prism", DeskEngine.PRISM));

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
        return new FixtureType(maker + " " + model + (mode.isEmpty() ? "" : " " + mode), fid, slots, maker, model, mode, ranges);
    }

    /** Parses a file's text into profiles; wrong profiles are logged and counted in {@code bad[0]}. */
    static List<FixtureType> parse(String name, String text, int[] bad) {
        List<FixtureType> out = new ArrayList<>();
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
                out.add(profile(it.getAsJsonObject()));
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
     * taken is skipped.
     */
    public static Result build(List<Source> sources) {
        int[] bad = {0};
        List<Object[]> all = new ArrayList<>();
        for (Source s : sources) {
            for (FixtureType t : parse(s.name(), s.text(), bad)) {
                all.add(new Object[] {t, s.name()});
            }
        }
        all.sort(Comparator.<Object[], String>comparing(a -> ((FixtureType) a[0]).id().toLowerCase(Locale.ROOT))
            .thenComparing(a -> ((FixtureType) a[0]).id()).thenComparing(a -> (String) a[1]));
        Set<String> seen = new HashSet<>();
        DeskEngine.BUILTIN.forEach(t -> seen.add(t.id()));
        List<FixtureType> ok = new ArrayList<>();
        for (Object[] a : all) {
            FixtureType t = (FixtureType) a[0];
            if (seen.add(t.id())) {
                ok.add(t);
            } else {
                LOG.warn("Fixture profile {} from {} skipped: the id {} is already in the library", t.name(), a[1], t.id());
                bad[0]++;
            }
        }
        return new Result(ok, sources.size(), bad[0]);
    }

    /** Sets {@link DeskEngine#LIBRARY} to the built-ins plus the profiles of the sources. */
    public static Result apply(List<Source> sources) {
        Result r = build(sources);
        List<FixtureType> lib = new ArrayList<>(DeskEngine.BUILTIN);
        lib.addAll(r.profiles());
        DeskEngine.LIBRARY = List.copyOf(lib);
        LOG.info("Fixture library: {} built in, {} loaded from {} profile file(s), {} skipped", DeskEngine.BUILTIN.size(), r.profiles().size(), r.files(), r.skipped());
        return r;
    }

    private static void readDir(Path dir, List<Source> out) {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> st = Files.list(dir)) {
            st.filter(p -> p.getFileName().toString().endsWith(".json") && Files.isRegularFile(p)).sorted().forEach(p -> {
                try {
                    out.add(new Source(p.toString(), Files.readString(p, StandardCharsets.UTF_8)));
                } catch (IOException | RuntimeException ex) {
                    LOG.warn("Fixture profile file {} could not be read: {}", p, ex.toString());
                    out.add(new Source(p.toString(), "")); // counted as skipped (not valid JSON)
                }
            });
        } catch (IOException ex) {
            LOG.warn("Fixture profile folder {} could not be listed: {}", dir, ex.toString());
        }
    }

    /** The files of {@code config/stagedesk/fixtures}, and {@code data/<namespace>/stagedesk_fixtures} in each mod's {@code data} folder (not StageDesk's own). */
    public static List<Source> discover(Path configDir, List<Path> modDataDirs) {
        List<Source> out = new ArrayList<>();
        try (InputStream in = FixtureProfiles.class.getResourceAsStream("/data/stagedesk/" + DIR + "/theatrical_extra_lights.json")) {
            if (in != null) {
                out.add(new Source("stagedesk:theatrical_extra_lights.json", new String(in.readAllBytes(), StandardCharsets.UTF_8)));
            }
        } catch (IOException ex) {
            LOG.warn("Built-in profiles could not be read: {}", ex.toString());
        }
        for (Path root : modDataDirs) {
            Path data = root;
            if (!Files.isDirectory(data)) {
                continue;
            }
            try (Stream<Path> ns = Files.list(data)) {
                ns.filter(p -> !p.getFileName().toString().equals("stagedesk")).sorted().forEach(p -> readDir(p.resolve(DIR), out));
            } catch (IOException ex) {
                LOG.warn("Mod data folder {} could not be listed: {}", data, ex.toString());
            }
        }
        if (configDir != null) {
            readDir(configDir.resolve("stagedesk").resolve("fixtures"), out);
        }
        return out;
    }
}
