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
        k("STEPK", "Step", "Step: in the effect editor, Step n selects, adds or edits a row of the chart (Step 2 Chan 1 Thru 3 Dwell 1).", "Step 1 Chan 1 Thru 3 Step Time 2 Enter");
        k("STEPPAR", "Param", "Param: the parameter a chart row moves (0 Intensity, 1 Pan, 2 Tilt, 3-5 Red Green Blue, 6 Zoom, 7 Gobo, 8 Color).", "Step 1 Param 1 Enter");
        k("STEPTIME", "Step\nTime", "Step Time: seconds from the start of this chart row to the next.", "Step 1 Step Time 2 Enter");
        k("INTIME", "In\nTime", "In Time (Absolute chart: Time): seconds to fade in to the On state or level.", "Step 1 In Time 0 . 5 Enter");
        k("DWELL", "Dwell", "Dwell: seconds the row stays at its On state (0: until the step time ends).", "Step 1 Dwell 1 Enter");
        k("DECAY", "Decay", "Decay: seconds to fade from the On to the Off state after the dwell.", "Step 1 Decay 1 Enter");
        k("ONSTATE", "On\nState", "On State: the value a Step row takes: a number, + / - / / n from the background value, Variable n, or nothing for the background.", "Step 1 On State 8 0 Enter");
        k("OFFSTATE", "Off\nState", "Off State: the value a Step row falls back to.", "Step 1 Off State + 2 0 Enter");
        k("LEVELK", "Level", "Level: the value an Absolute row moves its parameter to: a number, Variable n or a palette (CP 3).", "Step 2 Level CP 3 Enter");
        k("VARIABLE", "Variable", "Variable: one of the effect's ten variables (0-100), usable in On, Off and Level states.", "Variable 1 At 6 0 Enter");
        k("FORM", "Form", "Form: puts a basic wave in the pattern graph (0 sine, 1 ramp, 2 square, 3 triangle, 4 ramp down).", "Form 2 Enter");
        k("SCALE", "Scale", "Scale: multiplies the pattern graph by a percentage.", "Scale 5 0 Enter");
        k("GAMMA", "Gamma", "Gamma: bends the pattern graph (above 1 lifts the middle).", "Gamma 2 Enter");
        k("SIZEK", "Size", "Size: makes the peak of the pattern graph that percent.", "Size 8 0 Enter");
        k("ROTATE", "Rotate", "Rotate: starts the pattern graph that percent of a cycle later.", "Rotate 2 5 Enter");
        k("SMOOTH", "Smooth", "Smooth: rounds the pattern graph (the number is the passes).", "Smooth 2 Enter");
        k("SUBDIV", "Subdivide", "Subdivide: repeats the pattern graph n times in one cycle.", "Subdivide 2 Enter");
        k("DRAW", "Draw", "Draw: sets one point of the pattern graph (Draw 12 At 50).", "Draw 1 2 At 5 0 Enter");
        k("FOCUSPT", "Focus\nPoint", "Focus Point: a place that moving lights look at, fixed or following a player. Focus Point n makes it; 1 Thru 4 Focus Point 1 Enter points those channels at it.", "1 Thru 4 Focus Point 1 Enter");
        k("TRACKK", "Track", "Track: links the Focus Point to a trackable (a player from the Trackables list); Track alone makes it fixed again.", "Focus Point 1 Track 2 Enter");
        k("HEIGHTK", "Height", "Height: how many blocks above the player's feet a tracked Focus Point looks (chest height 1.2 by default).", "Focus Point 1 Height 1 . 6 Enter");
        k("FIXEDK", "Fixed", "Fixed: puts the Focus Point at a place, x / y / z in blocks (Minus for negative).", "Focus Point 2 Fixed 1 0 / 6 5 / Minus 3 Enter");
        k("SNMON", "Monitors", "Monitors: the tabs of both monitors. Record Snapshot n {Faders} ... adds elements; Snapshot n {Monitors} Enter switches one on or off.", "Record Snapshot 1 Faders Enter");
        k("SNFAD", "Faders", "Faders: the fader page and what is loaded on the faders.", "Record Snapshot 1 Faders Enter");
        k("SNENC", "Encoders", "Encoders: the encoder page.", "Record Snapshot 1 Encoders Enter");
        k("SNDS", "Direct\nSelects", "Direct Selects: what the three Direct Selects banks show.", "Record Snapshot 1 Direct Selects Enter");
        k("CURPOINTS", "Points", "Points: sets how many points the curve has (2 to 100); the shape is kept.", "Points 1 0 Enter");
        k("CURSTEP", "Stepped", "Stepped: the curve holds each point's value until the next one.", "Stepped");
        k("CURINTERP", "Inter-\npolated", "Interpolated: straight lines between the points of the curve.", "Interpolated");
    }

    private Extra() {
    }
}
