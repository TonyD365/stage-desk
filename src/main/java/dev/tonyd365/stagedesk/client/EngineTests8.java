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
            sixteenBit();
            shows();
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
        expect("FP1 skipped count " + r.skipped() + " (broken, no slots, unknown, all spare, duplicate, built-in id, bad list item)", r.skipped() == 7);
        var t = r.profiles().get(0);
        expect("FP2 profiles are sorted by maker, model, mode: " + t.id(), t.id().equals("Acme|Beam|8ch") && r.profiles().get(1).maker().equals("Zed"));
        expect("FP3 slots map to parameters, spare is SPARE", t.slots()[0] == DeskEngine.PAN && t.slots()[3] == DeskEngine.SPARE && t.slots()[6] == DeskEngine.FOCUS && t.slots()[7] == DeskEngine.GOBOROT);
        expect("FP3 a range is read", t.range(DeskEngine.FOCUS)[0] == 5 && t.range(DeskEngine.FOCUS)[1] == 40);
        var again = FixtureProfiles.build(List.of(new FixtureProfiles.Source("list.json", "[{\"maker\":\"Zed\",\"model\":\"One\",\"slots\":[\"red\"]}]"), new FixtureProfiles.Source("good.json", GOOD)));
        expect("FP4 the order does not depend on the order of the files", again.profiles().get(0).id().equals("Acme|Beam|8ch"));
        var ids = new java.util.HashSet<String>();
        DeskEngine.BUILTIN.forEach(b -> ids.add(b.id()));
        expect("FP5 the built-in library has unique ids", ids.size() == DeskEngine.BUILTIN.size());
        var disc = FixtureProfiles.build(FixtureProfiles.discover(null, List.of()));
        expect("FP6 the Extra Lights profiles that ship with the mod load without a skip: " + disc.profiles().size() + "/" + disc.skipped(), disc.profiles().size() == 3 && disc.skipped() == 0);
        var vip = disc.profiles().stream().filter(p -> p.mode().equals("10ch Extended")).findFirst().orElseThrow();
        expect("FP6 Mac VIP 10ch is INT RGB zoom pan tilt and three spare", vip.slots().length == 10 && vip.slots()[4] == DeskEngine.FOCUS && vip.slots()[9] == DeskEngine.SPARE && vip.fixtureId().equals("theatricalextralights:mac_vip"));
        var p29 = disc.profiles().stream().filter(p -> p.slots().length == 29).findFirst().orElseThrow();
        expect("FP6 the 29ch profile has 16-bit dimmer, pan and tilt", p29.hasFine(DeskEngine.INT) && p29.hasFine(DeskEngine.PAN) && p29.hasFine(DeskEngine.TILT) && !p29.hasFine(DeskEngine.RED));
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
}
