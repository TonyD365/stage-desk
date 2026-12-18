package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;
import dev.tonyd365.stagedesk.desk.FixtureProfiles;
import java.util.List;
import net.minecraft.nbt.CompoundTag;

/** Engine-only self tests of the fixture profiles: parsing, duplicate ids, 16-bit slots, saved shows. */
final class EngineTests8 {

    private EngineTests8() {
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    private static final String GOOD = "{\"maker\":\"Acme\",\"model\":\"Beam\",\"mode\":\"8ch\",\"slots\":[\"pan\",\"pan fine\",\"tilt\",\"spare\",\"intensity\",\"Intensity_Fine\",\"zoom\",\"gobo rotation\"],"
        + "\"ranges\":{\"zoom\":[5,40]}}";

    static void run() {
        var saved = DeskEngine.LIBRARY;
        try {
            parsing();
            typingPhrases();
            sixteenBit();
            shows();
            gobos();
            packs();
            readyPack();
            reload();
            framing();
            oldParams();
            shutterStrobe();
        } finally {
            DeskEngine.LIBRARY = saved;
        }
    }

    private static void parsing() {
        var r = FixtureProfiles.build(List.of(
            new FixtureProfiles.Source("good.json", GOOD),
            new FixtureProfiles.Source("broken.json", "{ not json"),
            new FixtureProfiles.Source("noslots.json", "{\"maker\":\"A\",\"model\":\"B\",\"slots\":[]}"),
            new FixtureProfiles.Source("unknown.json", "{\"maker\":\"A\",\"model\":\"C\",\"slots\":[\"red\",\"sparkle\"]}"),
            new FixtureProfiles.Source("allspare.json", "{\"maker\":\"A\",\"model\":\"D\",\"slots\":[\"spare\"]}"),
            new FixtureProfiles.Source("dup.json", GOOD),
            new FixtureProfiles.Source("builtin.json", "{\"maker\":\"Generic\",\"model\":\"Dimmer\",\"mode\":\"Intensity\",\"slots\":[\"intensity\"]}"),
            new FixtureProfiles.Source("list.json", "[{\"maker\":\"Zed\",\"model\":\"One\",\"slots\":[\"red\",\"green\",\"blue\"]},{\"maker\":\"Zed\"}]")));
        expect("FP1 a valid profile loads, a list holds several; bad ones are skipped, never thrown", r.profiles().size() == 2);
        expect("FP1 skipped count " + r.skipped() + " (broken, no slots, unknown, all spare, built-in id, bad list item; the same profile twice counts once)", r.skipped() == 6);
        var t = r.profiles().get(0);
        expect("FP2 profiles are sorted by maker, model, mode: " + t.id(), t.id().equals("Acme|Beam|8ch") && r.profiles().get(1).maker().equals("Zed"));
        expect("FP3 slots map to parameters, spare is SPARE", t.slots()[0] == DeskEngine.PAN && t.slots()[3] == DeskEngine.SPARE && t.slots()[6] == DeskEngine.FOCUS && t.slots()[7] == DeskEngine.GOBOROT);
        expect("FP3 a range is read", t.range(DeskEngine.FOCUS)[0] == 5 && t.range(DeskEngine.FOCUS)[1] == 40);
        var again = FixtureProfiles.build(List.of(new FixtureProfiles.Source("list.json", "[{\"maker\":\"Zed\",\"model\":\"One\",\"slots\":[\"red\"]}]"), new FixtureProfiles.Source("good.json", GOOD)));
        expect("FP4 the order does not depend on the order of the files", again.profiles().get(0).id().equals("Acme|Beam|8ch"));
        var ids = new java.util.HashSet<String>();
        DeskEngine.BUILTIN.forEach(b -> ids.add(b.id()));
        expect("FP5 the built-in library has unique ids", ids.size() == DeskEngine.BUILTIN.size());
        var disc = FixtureProfiles.build(bundled());
        expect("FP6 the Mac VIP profiles built into the mod load without a skip: " + disc.profiles().size() + "/" + disc.skipped(), disc.profiles().size() == 2 && disc.skipped() == 0);
        var vip = disc.profiles().stream().filter(p -> p.mode().equals("10ch - Extended")).findFirst().orElseThrow();
        expect("FP6 Mac VIP 10ch is INT RGB zoom pan tilt and three spare, in the mod's own mode name", vip.slots().length == 10 && vip.slots()[4] == DeskEngine.FOCUS && vip.slots()[9] == DeskEngine.SPARE && vip.fixtureId().equals("theatricalextralights:mac_vip"));
        expect("FP6 an old id of the profile still finds it", vip.aliases().contains("Theatrical Extra Lights|Mac VIP|10ch Extended"));
        var lib0 = DeskEngine.LIBRARY;
        List<DeskEngine.FixtureType> lib1 = new java.util.ArrayList<>(DeskEngine.BUILTIN);
        lib1.addAll(disc.profiles());
        DeskEngine.LIBRARY = List.copyOf(lib1);
        expect("FP6 a show saved with the old id finds the renamed mode", DeskEngine.indexOfId("Theatrical Extra Lights|Mac VIP|10ch Extended") == DeskEngine.indexOfId(vip.id()) && DeskEngine.indexOfId(vip.id()) > 0);
        DeskEngine.LIBRARY = lib0;
    }

    private static FixtureProfiles.Found bundledFound() {
        var f = new FixtureProfiles.Found();
        FixtureProfiles.addBundled(f);
        return f;
    }

    private static List<FixtureProfiles.Source> bundled() {
        return bundledFound().sources;
    }

    private static void sixteenBit() {
        var ft = FixtureProfiles.build(List.of(new FixtureProfiles.Source("good.json", GOOD))).profiles().get(0);
        DeskEngine.LIBRARY = List.of(DeskEngine.BUILTIN.get(0), ft);
        DeskEngine e = new DeskEngine();
        e.type[0] = 1;
        e.patch[0] = 1;
        e.key("1");
        e.key("AT");
        e.key("5");
        e.key("0");
        e.key("ENTER");
        e.tick();
        byte[] d = e.dmxAll();
        int pan = Byte.toUnsignedInt(d[0]) * 256 + Byte.toUnsignedInt(d[1]);
        expect("FP7 pan at home (50 %) is 16-bit 32768 on the coarse and fine slots: " + pan, Math.abs(pan - 32768) <= 1);
        expect("FP7 a spare slot stays 0", d[3] == 0);
        int in = Byte.toUnsignedInt(d[4]) * 256 + Byte.toUnsignedInt(d[5]);
        expect("FP7 intensity 50 % is 16-bit about 32768: " + in, Math.abs(in - 32768) <= 1);
    }

    private static void shows() {
        var ft = FixtureProfiles.build(List.of(new FixtureProfiles.Source("good.json", GOOD))).profiles().get(0);
        List<DeskEngine.FixtureType> lib = new java.util.ArrayList<>(DeskEngine.BUILTIN);
        lib.add(ft);
        DeskEngine.LIBRARY = List.copyOf(lib);
        int idx = lib.size() - 1;
        DeskEngine e = new DeskEngine();
        e.type[4] = idx;
        e.type[5] = 14;
        CompoundTag t = new CompoundTag();
        e.save(t, true);
        expect("FS1 a show names the fixture type, not only its index", t.getCompound("typeId").getString("4").equals("Acme|Beam|8ch"));
        // the library changes: the profile moves one place (another profile sorted in before it)
        var other = new DeskEngine.FixtureType("Aaa Zero", null, new int[] {DeskEngine.INT}, "Aaa", "Zero", "", null);
        List<DeskEngine.FixtureType> lib2 = new java.util.ArrayList<>(DeskEngine.BUILTIN);
        lib2.add(other);
        lib2.add(ft);
        DeskEngine.LIBRARY = List.copyOf(lib2);
        DeskEngine e2 = new DeskEngine();
        e2.load(t);
        expect("FS2 the type is found by its id after the library changed", e2.type[4] == idx + 1 && e2.fixture(4).id().equals("Acme|Beam|8ch") && e2.type[5] == 14);
        // the profile is gone
        DeskEngine.LIBRARY = DeskEngine.BUILTIN;
        DeskEngine e3 = new DeskEngine();
        e3.load(t);
        expect("FS3 a missing type falls back to Dimmer and says so: " + e3.message, e3.type[4] == 0 && e3.message.contains("Acme Beam 8ch") && e3.type[5] == 14);
        // a show from before ids: only the index
        CompoundTag old = t.copy();
        old.remove("typeId");
        old.remove("chPartIds");
        DeskEngine.LIBRARY = List.copyOf(lib);
        DeskEngine e4 = new DeskEngine();
        e4.load(old);
        expect("FS4 a show saved before ids still loads by index", e4.type[4] == idx && e4.type[5] == 14);
        // parts
        DeskEngine e5 = new DeskEngine();
        e5.chParts.computeIfAbsent(9, x -> new java.util.TreeMap<>()).put(1, new int[] {idx, 33});
        CompoundTag t5 = new CompoundTag();
        e5.save(t5, true);
        DeskEngine.LIBRARY = List.copyOf(lib2);
        DeskEngine e6 = new DeskEngine();
        e6.load(t5);
        expect("FS5 a part's type is also saved by id", e6.chParts.get(9).get(1)[0] == idx + 1 && e6.chParts.get(9).get(1)[1] == 33);
    }

    private static final String SPOT = "{\"maker\":\"Acme\",\"model\":\"Spot\",\"mode\":\"4ch\",\"slots\":[\"intensity\",\"gobo\",\"spare\",\"spare\"],"
        + "\"gobos\":[{\"name\":\"Open\",\"range\":[0,20]},{\"name\":\"Stars\",\"range\":[21,60],\"image\":\"acme:stars\"},{\"name\":\"Ring\",\"value\":200,\"image\":\"ring\"}]}";

    private static void gobos() {
        var r = FixtureProfiles.build(List.of(new FixtureProfiles.Source("spot.json", SPOT),
            new FixtureProfiles.Source("bad.json", "{\"maker\":\"Acme\",\"model\":\"Bad\",\"slots\":[\"gobo\"],\"gobos\":[{\"name\":\"X\",\"range\":[9,3]}]}")));
        expect("GB1 a profile with a good gobo list loads and one with a backwards range is skipped", r.profiles().size() == 1 && r.skipped() == 1);
        var ft = r.profiles().get(0);
        expect("GB2 the entries are read, a bare picture name is in the stagedesk namespace", ft.gobos().size() == 3 && ft.gobos().get(2).image().equals("stagedesk:ring") && ft.gobos().get(1).hi() == 60);
        expect("GB3 a DMX value selects its entry, a value between entries selects none", ft.goboAt(0) == 0 && ft.goboAt(21) == 1 && ft.goboAt(201) == 2 && ft.goboAt(203) == -1 && ft.goboAt(100) == -1);
        boolean ok = true;
        for (int i = 0; i < 3; i++) {
            ok &= ft.goboAt(Math.round(ft.goboPercent(i) * 255 / 100F)) == i;
        }
        expect("GB4 picking an entry sends a DMX value inside its range", ok);
        DeskEngine.LIBRARY = List.of(DeskEngine.BUILTIN.get(0), ft);
        DeskEngine e = new DeskEngine();
        e.type[0] = 1;
        e.patch[0] = 1;
        e.key("1");
        e.key("ENTER");
        e.mlTool(4, 0.30, 0.75); // second column, top row: Stars
        e.tick();
        int g = Byte.toUnsignedInt(e.dmxAll()[1]);
        expect("GB5 tapping the Stars picture on the Image tool sends a value in its range: " + g, g >= 21 && g <= 60 && e.message.equals("Gobo: Stars"));
        expect("GB6 the gobo's value shows as its name", e.unitText(0, DeskEngine.GOBO, 100F * g / 255).equals("Stars"));
        var bm = FixtureProfiles.bake(readPng());
        expect("GB7 a picture bakes into a 16 x 16 bitmap that is lit in the middle and dark in the corner", bm != null && (bm[8] & (1 << 7)) != 0 && (bm[0] & (1 << 15)) == 0);
    }

    /** A 32 x 32 PNG: a lit disc on a black background. */
    private static byte[] readPng() {
        var im = new java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 32; x++) {
                im.setRGB(x, y, (x - 16) * (x - 16) + (y - 16) * (y - 16) < 144 ? 0xFFFFFFFF : 0xFF000000);
            }
        }
        var out = new java.io.ByteArrayOutputStream();
        try {
            javax.imageio.ImageIO.write(im, "png", out);
        } catch (java.io.IOException ex) {
            return new byte[0];
        }
        return out.toByteArray();
    }

    /** The ready pack in the repository, when the game runs from a checkout (run/1.20.1): every profile loads, has its mode's channel count, key channels sit at the right address, every gobo has its picture. */
    private static void readyPack() {
        java.nio.file.Path pack = java.nio.file.Path.of("../../fixture-packs/theatrical-extra-lights");
        if (!java.nio.file.Files.isDirectory(pack)) {
            return;
        }
        var f = new FixtureProfiles.Found();
        FixtureProfiles.addPack(pack, f);
        var r = FixtureProfiles.build(f.sources);
        boolean pics = true, counts = true;
        for (var t : r.profiles()) {
            var m = java.util.regex.Pattern.compile("^(\\d+)").matcher(t.mode());
            counts &= m.find() && Integer.parseInt(m.group(1)) == t.slots().length;
            for (var g : t.gobos()) {
                pics &= f.pngs.containsKey(g.image()) && FixtureProfiles.bake(f.pngs.get(g.image())) != null;
            }
        }
        expect("RP1 the Extra Lights pack loads: " + r.profiles().size() + " profiles, " + r.skipped() + " skipped", r.profiles().size() > 60 && r.skipped() == 0);
        expect("RP2 every gobo of the pack has its picture and each wheel spans DMX 0-255", pics && r.profiles().stream().allMatch(t -> t.gobos().isEmpty() || t.gobos().get(0).lo() == 0 && t.gobos().get(t.gobos().size() - 1).hi() == 255));
        expect("RP3 every profile has as many slots as its mode name says", counts);
        // key addresses (1-based): the order is the one of the mod's jar
        var p29 = pack("Profile 3 Spot (Gobos)", "29ch - Profile 16bit", r);
        var p19 = pack("Profile 3 Spot (Gobos)", "19ch - Framing Shutters", r);
        var p10 = pack("Profile 3 Spot (Gobos)", "10-Channel Mode", r);
        var vip = pack("Mac Vip", "7ch - Standard", r);
        expect("RP4 29ch: strobe 1, intensity 2, red 4, gobo 7, zoom 14, pan 16, pan fine 17, tilt 18",
            p29 != null && p29.slots()[0] == DeskEngine.SHUTTER_STROBE && p29.slots()[1] == DeskEngine.INT && p29.slots()[3] == DeskEngine.RED && p29.slots()[6] == DeskEngine.GOBO
            && p29.slots()[13] == DeskEngine.FOCUS && p29.slots()[15] == DeskEngine.PAN && p29.slots()[16] == DeskEngine.fineOf(DeskEngine.PAN) && p29.slots()[17] == DeskEngine.TILT && !p29.gobos().isEmpty());
        expect("RP5 10ch: intensity 1, blue 4, zoom 5, pan 6, tilt 7, three spare; 19ch: the same 10, blades 1a-4b at 11-18, framing rotation 19, 19 channels, no gobo entries",
            p10 != null && p10.slots()[0] == DeskEngine.INT && p10.slots()[3] == DeskEngine.BLUE && p10.slots()[4] == DeskEngine.FOCUS && p10.slots()[5] == DeskEngine.PAN && p10.slots()[6] == DeskEngine.TILT && p10.slots()[9] == DeskEngine.SPARE
            && p19 != null && p19.slots().length == 19 && p19.slots()[5] == DeskEngine.PAN && p19.slots()[10] == DeskEngine.PUSHROD && p19.slots()[17] == DeskEngine.PUSHROD - 7 && p19.slots()[18] == DeskEngine.FRAMEROT && p19.gobos().isEmpty());
        expect("RP8 29ch: prism rotation 10, animation 11, animation rotation 12, pan/tilt speed 20 spare, frame a1 21, b4 28, framing rotation 29",
            p29 != null && p29.slots()[9] == DeskEngine.PRISMROT && p29.slots()[10] == DeskEngine.ANIM && p29.slots()[11] == DeskEngine.ANIMROT && p29.slots()[19] == DeskEngine.SPARE
            && p29.slots()[20] == DeskEngine.PUSHROD && p29.slots()[27] == DeskEngine.PUSHROD - 7 && p29.slots()[28] == DeskEngine.FRAMEROT);
        expect("RP6 Mac VIP 7ch: zoom 5, pan 6, tilt 7", vip != null && vip.slots().length == 7 && vip.slots()[4] == DeskEngine.FOCUS && vip.slots()[5] == DeskEngine.PAN && vip.slots()[6] == DeskEngine.TILT);
        boolean three = true;
        for (String n : new String[] {"Profile 3 Spot (Gobos)", "Pro Spot LX (Gobos)", "Xtreme Spot (Gobos)", "VL6C Spot (Gobos)", "Iris 700 Spot (Gobos)", "Mini Spot Gobos", "Mini Scan Gobos", "Moving Scan (Gobos)", "Moving VL2 (Gobos)"}) {
            three &= pack(n, "10-Channel Mode", r) != null && pack(n, "19ch - Framing Shutters", r) != null && pack(n, "29ch - Profile 16bit", r) != null;
        }
        expect("RP7 all nine gobo and beam heads have the three modes", three);
    }

    /** A shutter channel that is closed at DMX 0: Strobe home must open it. */
    private static void shutterStrobe() {
        var ft = FixtureProfiles.build(List.of(new FixtureProfiles.Source("s.json",
            "{\"maker\":\"Acme\",\"model\":\"Shut\",\"mode\":\"2ch\",\"slots\":[\"shutter strobe\",\"intensity\"]}"))).profiles().get(0);
        DeskEngine.LIBRARY = List.of(DeskEngine.BUILTIN.get(0), ft);
        DeskEngine e = new DeskEngine();
        e.type[0] = 1;
        e.patch[0] = 1;
        e.selection = new int[] {0};
        expect("ST1 the channel has Strobe", e.hasParam(0, DeskEngine.STROBE));
        expect("ST1 Strobe home sends 255, shutter open", out(e, 1) == 255);
        e.setParam(DeskEngine.STROBE, 50);
        expect("ST1 Strobe 50 sends a strobe value: " + out(e, 1), out(e, 1) > 1 && out(e, 1) < 254);
        expect("ST1 the desk's 1-100 is 1-10 Hz", DeskEngine.shutterStrobeDmx(1) == 14 && DeskEngine.shutterStrobeDmx(100) == 254);
    }

    private static int out(DeskEngine e, int addr) {
        e.tick();
        return Byte.toUnsignedInt(e.dmxAll()[addr - 1]);
    }

    /** Framing shutters: Thrust and Angle on the desk, two insertions per blade on the wire. */
    /** Height y of the shutter graphic (0 bottom, 1 top) as the tool's own v. */
    private static double graphic(double y) {
        double b = dev.tonyd365.stagedesk.desk.DeskLayout.SHUT_BTN;
        return b + y * (1 - b);
    }

    private static void framing() {
        String json = "{\"maker\":\"Acme\",\"model\":\"Frame\",\"mode\":\"10ch\",\"slots\":[\"intensity\",\"shutter 1a\",\"shutter 1b\",\"shutter 2a\",\"shutter 2b\",\"framing rotation\",\"prism rotation\",\"animation\",\"animation rotation\",\"shutter c thrust\"]}";
        var ft = FixtureProfiles.build(List.of(new FixtureProfiles.Source("frame.json", json))).profiles().get(0);
        DeskEngine.LIBRARY = List.of(DeskEngine.BUILTIN.get(0), ft);
        DeskEngine e = new DeskEngine();
        e.type[0] = 1;
        e.patch[0] = 1;
        e.selection = new int[] {0};
        expect("SH1 every parameter has a name and a home value", DeskEngine.PARAMS.length == DeskEngine.HOME.length && DeskEngine.NP == 25);
        expect("SH1 pushrod slots give the channel both Thrust and Angle", e.hasParam(0, DeskEngine.THRUST_A) && e.hasParam(0, DeskEngine.ANGLE_A) && !e.hasParam(0, DeskEngine.THRUST_D));
        expect("SH2 at home every blade is out, prism rotation and animation are at 0", out(e, 2) == 0 && out(e, 3) == 0 && out(e, 7) == 0 && out(e, 8) == 0 && out(e, 9) == 0);
        expect("SH2 framing rotation is centred at home: " + out(e, 6), Math.abs(out(e, 6) - 127) <= 1);
        e.setParam(DeskEngine.THRUST_A, 40);
        expect("SH3 Thrust A 40 pushes frame a1 and b1 in equally", out(e, 2) == 102 && out(e, 3) == 102 && out(e, 4) == 0);
        e.setParam(DeskEngine.ANGLE_A, 70);
        expect("SH3 Angle A 70 pushes a1 in further than b1", out(e, 2) == 153 && out(e, 3) == 51);
        e.setParam(DeskEngine.THRUST_C, 100);
        expect("SH3 a thrust/angle slot carries Thrust itself", out(e, 10) == 255);
        e.encKey(3);
        expect("SH4 the Shutter category has pages of four encoders", e.encPageCount() >= 2 && e.encParams().length == 4 && e.encParams()[0] == DeskEngine.THRUST_A);
        e.encKey(3);
        expect("SH4 pressing Shutter again turns the page", e.encSub == 1);
        e.shutterTool(0.95, 0.05);
        expect("SH5 A>D puts the Thrusts together on the first page", e.shutterAD && e.encParams()[1] == DeskEngine.THRUST_B);
        e.shutterTool(0.5, graphic(0.5));
        e.shutterTool(0.1, 0.05);
        expect("SH5 Thrust Home takes every blade out", e.progP[0][DeskEngine.THRUST_A] == 0 && e.progP[0][DeskEngine.THRUST_C] == 0 && e.progP[0][DeskEngine.ANGLE_A] == 70);
        e.shutterTool(0.5, 0.05);
        expect("SH5 Angle Home squares them", e.progP[0][DeskEngine.ANGLE_A] == 50);
        e.shutterTool(0.5, graphic(0.75));
        expect("SH6 a tap in the top quarter of the aperture pushes blade A: " + e.progP[0][DeskEngine.THRUST_A], e.progP[0][DeskEngine.THRUST_A] > 5 && e.progP[0][DeskEngine.THRUST_A] < 40);
        e.shutterTool(0.8, graphic(0.97));
        expect("SH6 the > beside A turns blade A", e.progP[0][DeskEngine.ANGLE_A] == 55);
    }

    /** A show saved when a channel had 13 parameters loads with them unchanged and the new ones at home. */
    private static void oldParams() {
        int os = 13, n = new DeskEngine().prog.length;
        CompoundTag t = new CompoundTag();
        new DeskEngine().save(t, true);
        t.putInt("np", os);
        byte[] pp = new byte[n * os], pl = new byte[n * os];
        java.util.Arrays.fill(pp, (byte) -1);
        for (int i = 0; i < pl.length; i++) {
            pl[i] = (byte) DeskEngine.HOME[i % os];
        }
        pp[2 * os + DeskEngine.PRISM] = 40;
        pp[3 * os + DeskEngine.PAN] = 77;
        t.putByteArray("progP", pp);
        t.putByteArray("playP", pl);
        DeskEngine e = new DeskEngine();
        e.load(t);
        expect("SH7 an old show keeps its parameters in place", e.progP[2][DeskEngine.PRISM] == 40 && e.progP[3][DeskEngine.PAN] == 77);
        expect("SH7 the new parameters are unset and play at home", e.progP[2][DeskEngine.PRISMROT] == -1 && e.playP[2][DeskEngine.THRUST_A] == 0 && e.playP[2][DeskEngine.ANGLE_A] == 50 && e.playP[2][DeskEngine.FRAMEROT] == 50);
    }

    private static DeskEngine.FixtureType pack(String model, String mode, FixtureProfiles.Result r) {
        return r.profiles().stream().filter(t -> t.model().equals(model) && t.mode().equals(mode)).findFirst().orElse(null);
    }

    private static void packs() {
        try {
            java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("sdpack");
            java.nio.file.Path folder = dir.resolve("packs").resolve("folderpack");
            java.nio.file.Files.createDirectories(folder.resolve("assets/acme/stagedesk/fixtures"));
            java.nio.file.Files.createDirectories(folder.resolve("assets/acme/textures/stagedesk/gobos"));
            java.nio.file.Files.writeString(folder.resolve("assets/acme/stagedesk/fixtures/spot.json"), SPOT);
            java.nio.file.Files.write(folder.resolve("assets/acme/textures/stagedesk/gobos/stars.png"), readPng());
            java.nio.file.Files.writeString(folder.resolve("assets/acme/stagedesk/fixtures/broken.json"), "nope");
            try (var zo = new java.util.zip.ZipOutputStream(java.nio.file.Files.newOutputStream(dir.resolve("packs").resolve("zippack.zip")))) {
                zo.putNextEntry(new java.util.zip.ZipEntry("pack.mcmeta"));
                zo.write("{\"pack\":{\"pack_format\":15,\"description\":\"t\"}}".getBytes());
                zo.putNextEntry(new java.util.zip.ZipEntry("assets/zed/stagedesk/fixtures/one.json"));
                zo.write("{\"maker\":\"Zed\",\"model\":\"One\",\"slots\":[\"red\",\"green\",\"blue\"]}".getBytes());
                zo.putNextEntry(new java.util.zip.ZipEntry("assets/zed/textures/stagedesk/gobos/dot.png"));
                zo.write(readPng());
            }
            java.nio.file.Files.writeString(dir.resolve("packs").resolve("notapack.zip"), "not a zip");
            var f = new FixtureProfiles.Found();
            FixtureProfiles.addConfig(dir, f);
            // addConfig looks in <dir>/stagedesk/packs
            expect("PK1 no packs are found outside config/stagedesk/packs", f.sources.isEmpty());
            java.nio.file.Path cfg = dir.resolve("cfg");
            java.nio.file.Files.createDirectories(cfg.resolve("stagedesk"));
            java.nio.file.Files.move(dir.resolve("packs"), cfg.resolve("stagedesk").resolve("packs"));
            java.nio.file.Files.createDirectories(cfg.resolve("stagedesk/fixtures"));
            java.nio.file.Files.writeString(cfg.resolve("stagedesk/fixtures/quick.json"), "{\"maker\":\"Quick\",\"model\":\"Edit\",\"slots\":[\"intensity\"]}");
            var found = new FixtureProfiles.Found();
            FixtureProfiles.addConfig(cfg, found);
            var res = FixtureProfiles.build(found.sources);
            expect("PK2 a pack folder, a pack zip and the quick-edit folder are all read: " + res.profiles().size() + " profiles, " + res.skipped() + " skipped",
                res.profiles().size() == 3 && res.skipped() == 2);
            expect("PK3 the pictures of a folder pack and of a zip pack are found by namespace:name", found.pngs.containsKey("acme:stars") && found.pngs.containsKey("zed:dot"));
        } catch (java.io.IOException ex) {
            expect("PK0 the pack test could not make its files: " + ex, false);
        }
    }

    private static void reload() {
        var ft = FixtureProfiles.build(List.of(new FixtureProfiles.Source("good.json", GOOD))).profiles().get(0);
        var spot = FixtureProfiles.build(List.of(new FixtureProfiles.Source("spot.json", SPOT))).profiles().get(0);
        List<DeskEngine.FixtureType> lib = new java.util.ArrayList<>(DeskEngine.BUILTIN);
        lib.add(ft);
        lib.add(spot);
        DeskEngine.setLibrary(List.copyOf(lib));
        DeskEngine e = new DeskEngine();
        e.type[2] = lib.size() - 2;
        e.type[3] = lib.size() - 1;
        e.type[4] = 14;
        // the pack list changes: the Spot profile goes, another one is sorted in before Beam
        var other = new DeskEngine.FixtureType("Aaa Zero", null, new int[] {DeskEngine.INT}, "Aaa", "Zero", "", null);
        List<DeskEngine.FixtureType> lib2 = new java.util.ArrayList<>(DeskEngine.BUILTIN);
        lib2.add(other);
        lib2.add(ft);
        DeskEngine.setLibrary(List.copyOf(lib2));
        expect("RL1 after a resource reload a channel keeps its fixture (found by id)", e.fixture(2).id().equals("Acme|Beam|8ch") && e.type[4] == 14);
        expect("RL2 a type that left the library is a Dimmer meanwhile", e.type[3] == 0);
        CompoundTag t = new CompoundTag();
        e.save(t, true);
        expect("RL3 the show still names the missing type", t.getCompound("typeId").getString("3").equals("Acme|Spot|4ch"));
        DeskEngine.setLibrary(List.copyOf(lib));
        expect("RL4 when the pack comes back the channel gets its type back", e.fixture(3).id().equals("Acme|Spot|4ch") && e.fixture(2).id().equals("Acme|Beam|8ch"));
    }

    /** Typing "go to cue" on the keyboard: "go" and "go to" are held back as the start of [Go To Cue]. */
    private static void typingPhrases() {
        expect("TY1 \"go\" starts a key name of more words", DeskEngine.typedPhraseStart(java.util.List.of("go")));
        expect("TY1 \"Go To\" too", DeskEngine.typedPhraseStart(java.util.List.of("Go", "To")));
        expect("TY1 \"thru\" does not", !DeskEngine.typedPhraseStart(java.util.List.of("thru")));
        expect("TY1 \"go to cue\" names a key", DeskEngine.typedKey("go to cue") && DeskEngine.typedKey("Go To Cue"));
        DeskEngine e = new DeskEngine();
        e.typeWord("go to cue");
        e.typeWord("5");
        expect("TY2 the typed words reach the command line as Go To Cue 5: " + e.commandLine(), e.commandLine().replace(" ", "").equalsIgnoreCase("GoToCue5"));
    }
}
