package dev.tonyd365.stagedesk.desk;

import java.util.LinkedHashMap;
import java.util.Map;

/** Softkey words added after the first keys: key name -> {printed label ("\n" splits two lines), help text, example}. */
final class Extra {
    static final Map<String, String[]> KEYS = new LinkedHashMap<>();

    private static void k(String key, String label, String help, String example) {
        KEYS.put(key, new String[] {label, help, example});
    }

    static {
        k("BREAKNEST", "Break\nNested", "Break Nested: Update of a preset takes the values out of the palettes nested in it.", "Update Preset 3 Break Nested Enter");
        k("DISCRETE", "Discrete", "Discrete: gives the selected channels their own copy of the data of a By Type palette's leader channel.", "CP 3 Discrete Enter");
        k("CLEANUP", "Cleanup", "Cleanup: removes the discrete data of a By Type palette that equals the leader channel's.", "CP 3 Cleanup Enter");
        k("ATTRSONLY", "Attrs\nOnly", "Attributes Only: Copy To takes a sub's attributes (kind, priority, timing) and not its contents.", "Sub 1 Copy To Sub 2 Attrs Only Enter");
        k("LABELSONLY", "Labels\nOnly", "Labels Only: Copy To takes only the label.", "Sub 1 Copy To Sub 2 Labels Only Enter");
        k("ALLNPS", "All\nNPs", "AllNPs: Record Preset stores every non-intensity parameter of the selected channels, changed or not.", "1 Thru 4 Record Preset 5 All NPs Enter");
    }

    private Extra() {
    }
}
