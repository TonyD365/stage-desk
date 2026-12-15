package dev.tonyd365.stagedesk.client;

import dev.tonyd365.stagedesk.desk.DeskEngine;

/** Engine-only self tests of the second Eos audit (cue lists, playbacks, recording). Run from {@link SelfTest}. */
final class EngineTests2b {

    private EngineTests2b() {
    }

    private static void fk(DeskEngine e, String s) {
        for (String k : s.split(" ")) {
            e.key(k);
        }
    }

    private static void tk(DeskEngine e, int n) {
        for (int i = 0; i < n; i++) {
            e.tick();
        }
    }

    private static void expect(String what, boolean ok) {
        SelfTest.expect(what, ok);
    }

    /** Forgets what a Record into another list left on the master (its values go to the master's output): a clean stage. */
    private static void reset(DeskEngine e) {
        java.util.Arrays.fill(e.play, 0);
        for (int ch = 0; ch < DeskEngine.CHANNELS; ch++) {
            for (int q = 0; q < DeskEngine.NP; q++) {
                e.playP[ch][q] = DeskEngine.HOME[q];
            }
        }
        java.util.Arrays.fill(e.masterMoved, 0);
        e.fades.clear();
    }

    /** Records into another list and leaves the stage clean. */
    private static void rec(DeskEngine e, String keys) {
        fk(e, keys);
        reset(e);
    }

    private static DeskEngine fresh() {
        return new DeskEngine();
    }

    static void run() {
        playbackTests();
        recordingTests();
        storeTests();
        moreTests();
        saveTests();
    }

    private static void playbackTests() {
        DeskEngine e;
        e=fresh();
        fk(e,"1 AT 5 0 ENTER REC CUE 1 TIME 0 ENTER");
        fk(e,"1 EFFECT 2 ENTER");
        fk(e,"2 AT 5 0 ENTER REC CUE 2 TIME 0 ENTER");
        fk(e,"2 AT 6 0 ENTER REC CUE 3 TIME 0 ENTER");
        fk(e,"GOTOCUE 1 TIME ENTER"); tk(e,5);
        expect("no effect at cue 1", e.fx.running.stream().noneMatch(r -> r.src()==1));
        e.go(); tk(e,5);
        expect("cue 2 starts the effect", e.fx.running.stream().anyMatch(r -> r.src()==1));
        e.stopFx(2,null); tk(e,5);
        expect("stopped by hand", e.fx.running.stream().noneMatch(r -> r.src()==1));
        e.go(); tk(e,5);
        expect("F1: in-sequence Go to cue 3 keeps it stopped", e.fx.running.stream().noneMatch(r -> r.src()==1));
        fk(e,"GOTOCUE 2 TIME ENTER"); tk(e,5);
        expect("F1: out of sequence Go To Cue syncs", e.fx.running.stream().anyMatch(r -> r.src()==1));

        e=fresh();
        rec(e,"5 AT 8 0 ENTER REC CUE 2 SLASH 1 TIME 0 ENTER");
        rec(e,"CLR CLR 6 AT 7 0 ENTER REC CUE 3 SLASH 1 TIME 0 ENTER");
        rec(e,"CLR CLR 7 AT 5 0 ENTER REC CUE 1 SLASH 1 TIME 0 ENTER");
        fk(e,"CLR CLR");
        fk(e,"GOTOCUE 1 SLASH 1 ENTER"); // master list 1
        e.loadFader(2,3);  // list 3 on fader 3
        tk(e,130);
        fk(e,"GOTOCUE 2 SLASH 1 ENTER"); // bg
        e.faderGo(2); tk(e,130);
        expect("master 70? chan7 at 50", Math.round(e.output(6))==50);
        expect("fader list 3 plays chan 6 at 70", Math.round(e.output(5))==70);
        expect("bg list 2 plays chan 5 at 80", Math.round(e.output(4))==80);
        fk(e,"GOTOCUE 2 SLASH 0 ENTER"); tk(e,115);
        expect("2/0 acts on list 2 only", Math.round(e.output(4))==0 && Math.round(e.output(5))==70 && Math.round(e.output(6))==50);
        fk(e,"GOTOCUE 2 SLASH 1 ENTER"); tk(e,115);
        fk(e,"GOTOCUE 0 ENTER"); tk(e,115);
        expect("Go To Cue 0 acts on every list", Math.round(e.output(4))==0 && Math.round(e.output(5))==0 && Math.round(e.output(6))==0
            && e.fpb[2].current==-1 && e.current==-1 && e.bgpb.get(2).current==-1);
        e.faderGo(2); fk(e,"GOTOCUE 1 SLASH 1 ENTER"); tk(e,115);
        fk(e,"GOTOCUE 3 SLASH OUT ENTER"); tk(e,115);
        expect("3/Out acts on the fader list only", Math.round(e.output(5))==0 && Math.round(e.output(6))==50);
        fk(e,"GOTOCUE OUT ENTER"); tk(e,115);
        expect("Out: everything", Math.round(e.output(6))==0);

        e=fresh();
        rec(e,"5 AT 8 0 ENTER REC CUE 2 SLASH 1 TIME 0 ENTER");
        rec(e,"CLR CLR 5 AT 3 0 ENTER REC CUE 3 SLASH 1 TIME 0 ENTER");
        e.setListCfg(2, DeskEngine.LC_PRI, 8);
        reset(e);
        fk(e,"CLR CLR GOTOCUE 2 SLASH 1 ENTER"); tk(e,5);
        fk(e,"GOTOCUE 3 SLASH 1 ENTER"); tk(e,130);
        expect("higher priority list 2 keeps chan 5 (80), later list 3 loses", Math.round(e.output(4))==80);
        e.setListCfg(2, DeskEngine.LC_PRI, 4);
        e.setListCfg(3, DeskEngine.LC_PRI, 4);
        fk(e,"GOTOCUE 3 SLASH 1 ENTER"); tk(e,130);
        expect("equal priority: LTP", Math.round(e.output(4))==30);
        e=fresh();
        rec(e,"5 AT 8 0 ENTER REC CUE 2 SLASH 1 TIME 0 ENTER");
        rec(e,"CLR CLR 5 AT 3 0 ENTER REC CUE 3 SLASH 1 TIME 0 ENTER");
        e.toggleListProp(2, DeskEngine.L_BACKGROUND);
        reset(e);
        fk(e,"CLR CLR GOTOCUE 3 SLASH 1 ENTER"); tk(e,5);
        fk(e,"GOTOCUE 2 SLASH 1 ENTER"); tk(e,130);
        expect("background list 2 sits under list 3 (30)", Math.round(e.output(4))==30);
        fk(e,"GOTOCUE 3 SLASH 0 ENTER"); tk(e,115);
        expect("list 3 let go: background comes back (80)", Math.round(e.output(4))==80);
        e=fresh();
        fk(e,"1 AT 5 0 ENTER REC CUE 1 TIME 0 ENTER");
        fk(e,"1 AT 8 0 ENTER REC CUE 2 TIME 0 ENTER");
        fk(e,"CLR CLR GOTOCUE 2 TIME ENTER"); tk(e,5);
        e.go();
        expect("Go From Last Do Nothing", e.message.contains("No pending") && e.current==2000);
        e.cycleListCfg(1, DeskEngine.LC_GO); // 1 cue out
        e.go(); tk(e,115);
        expect("Go From Last Cue Out", e.current==-1 && Math.round(e.output(0))==0);
        e.cycleListCfg(1, DeskEngine.LC_GO); // 2 wrap
        fk(e,"GOTOCUE 2 TIME ENTER"); tk(e,5);
        e.go(); tk(e,5);
        expect("Go From Last Wrap", e.current==1000);
        e.stopBack(); 
        expect("Back From First Cue Out (default)", e.message.contains("Cue Out") || e.current==-1);
        e.setListCfg(1, DeskEngine.LC_BACK, 0);
        fk(e,"GOTOCUE 1 TIME ENTER"); tk(e,5);
        e.stopBack();
        expect("Back From First Do Nothing", e.message.contains("no previous") && e.current==1000);
        e.setListCfg(1, DeskEngine.LC_BACK, 2);
        e.stopBack(); tk(e,115);
        expect("Back From First Wrap goes to the last", e.current==2000);
        e=fresh();
        rec(e,"1 AT 5 0 ENTER REC CUE 5 SLASH 1 TIME 0 ENTER");
        rec(e,"1 AT 8 0 ENTER REC CUE 5 SLASH 2 TIME 2 ENTER");
        e.loadFader(0,5);
        e.faderButton(0,0); tk(e,5);
        expect("fader A = Go", e.fpb[0].current==1000);
        e.fBtnA[0]=3; e.fBtnB[0]=0; // freeze, go
        e.faderButton(0,1); tk(e,2);
        float mid=e.fpb[0].play[0];
        e.faderButton(0,0); tk(e,10);
        expect("freeze holds the fade", e.fpb[0].paused() && Math.abs(e.fpb[0].play[0]-mid)<0.01);
        e.faderButton(0,0); tk(e,115);
        expect("unfreeze runs on", Math.round(e.fpb[0].play[0])==80);
        e.fBtnA[0]=4; // off
        e.faderButton(0,0); tk(e,115);
        expect("Off: values out, first cue pending", Math.round(e.output(0))==0 && e.fpb[0].current==-1 && e.fpb[0].pending(e)==1000);
        e.fBtnA[0]=0; e.fBtnB[0]=6;
        e.faderButton(0,0); tk(e,130);
        e=fresh();
        rec(e,"1 AT 5 0 ENTER REC CUE 5 SLASH 1 TIME 0 ENTER");
        rec(e,"1 AT 1 0 0 ENTER REC CUE 5 SLASH 2 TIME 5 ENTER");
        e.setListCfg(5, DeskEngine.LC_MASTER, 2);
        e.loadFader(0,5); e.setSub(0,100);
        e.faderGo(0); tk(e,5);
        expect("manual master type; first Go at fader 100: timed", e.fpb[0].current==1000);
        e.setSub(0,0);
        e.faderGo(0); tk(e,5);
        expect("Go with fader at 0: held back (Man)", e.fpb[0].manual() && e.fpb[0].current==1000);
        e.setSub(0,50); tk(e,2);
        expect("fader 50 -> 75%", Math.abs(e.fpb[0].play[0]-75)<1);
        e.setSub(0,100); tk(e,2);
        expect("fader 100 -> cue complete", !e.fpb[0].manual() && e.fpb[0].current==2000 && Math.round(e.output(0))==100);
        e=fresh();
        rec(e,"1 AT 8 0 ENTER REC CUE 5 SLASH 1 TIME 0 ENTER");
        e.fType[0]=DeskEngine.FT_INTENSITY;
        e.loadFader(0,5); e.setSub(0,50); e.faderGo(0); tk(e,5);
        expect("fader 50% scales intensity", Math.round(e.output(0))==40);
        e=fresh();
        rec(e,"1 AT 1 0 0 ENTER REC CUE 5 SLASH 1 TIME 1 0 ENTER");
        e.fType[0]=DeskEngine.FT_RATE;
        e.loadFader(0,5); e.setSub(0,100); e.faderGo(0); tk(e,115);
        expect("rate master 200%: 10 s cue done in 5 s", Math.round(e.fpb[0].play[0])==100);
        e=fresh();
        rec(e,"5 AT 8 0 ENTER REC CUE 2 SLASH 1 TIME 0 ENTER");
        rec(e,"CLR CLR 5 AT 3 0 ENTER REC CUE 3 SLASH 1 TIME 0 ENTER");
        e.setListCfg(2, DeskEngine.LC_STOMP, 1);
        reset(e);
        fk(e,"CLR CLR GOTOCUE 2 SLASH 1 ENTER"); tk(e,5);
        fk(e,"GOTOCUE 3 SLASH 1 ENTER"); tk(e,115);
        expect("Stomp Off: list 2 went off once list 3 took its only channel", e.bgpb.get(2).current==-1 && Math.round(e.output(4))==30);
        e=fresh();
        fk(e,"1 AT 5 0 ENTER REC CUE 1 TIME 0 ENTER");
        fk(e,"1 AT 8 0 ENTER REC CUE 3 TIME 0 ENTER");
        fk(e,"CLR CLR GOTOCUE 1 TIME 0 ENTER"); tk(e,5); fk(e,"CUE 3 TIME 6 MASTERBTN");
        expect("Cue 3 Time 6 Load: pending with temp time", e.pendingKey==3000 && e.message.contains("6.0"));
        e.go(); tk(e,60);
        expect("runs in 6 s", e.fading() || Math.round(e.play[0])<80);
        tk(e,80);
        expect("done", Math.round(e.play[0])==80);
    }

    private static void recordingTests() {
        DeskEngine e = fresh();
        // B6 thousandths
        fk(e, "1 AT 5 0 ENTER REC CUE 5 . 0 0 1 ENTER");
        expect("Cue numbers to thousandths: Record Cue 5.001", e.cues.containsKey(5001) && DeskEngine.cueName(5001).equals("5.001"));
        expect("cueName prints without trailing zeros", DeskEngine.cueName(5000).equals("5") && DeskEngine.cueName(5500).equals("5.5")
            && DeskEngine.cueName(5050).equals("5.05"));
        // B5
        e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE 5 ENTER");
        fk(e, "2 AT 5 0 ENTER REC ENTER");
        expect("Record Enter after cue 5 records cue 6", e.cues.containsKey(6000));
        fk(e, "CLR CLR 3 AT 5 0 ENTER REC NEXT ENTER");
        expect("Record Next after cue 6 records cue 7", e.cues.containsKey(7000));
        fk(e, "GOTOCUE 5 ENTER");
        fk(e, "CLR CLR 4 AT 5 0 ENTER REC . 5 ENTER");
        expect("Record . 5 while on cue 5 records 5.5", e.cues.containsKey(5500));
        fk(e, "CLR CLR 4 AT 6 0 ENTER REC ENTER");
        expect("Record Enter after cue 5.5 records 5.6", e.cues.containsKey(5600));
        // B7 multi-cue
        e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE 5 PLUS 1 0 PLUS 1 5 ENTER");
        expect("Record Cue 5 + 10 + 15", e.cues.containsKey(5000) && e.cues.containsKey(10000) && e.cues.containsKey(15000));
        fk(e, "CUE 5 THRU 1 5 TIME 2 ENTER");
        expect("Cue 5 Thru 15 Time 2: attributes on the range", e.cues.get(5000).up == 20 && e.cues.get(10000).up == 20 && e.cues.get(15000).down == 20);
        fk(e, "CUE 5 PLUS 1 5 FOLLOW 3 ENTER");
        expect("Cue 5 + 15 Follow 3", e.cues.get(5000).follow == 30 && e.cues.get(15000).follow == 30 && e.cues.get(10000).follow < 0);
        fk(e, "CLR CLR 2 AT 8 0 ENTER UPDATE CUE 5 THRU 1 0 ENTER");
        expect("Update Cue 5 Thru 10 puts the value into both", e.cues.get(5000).levels[1] == 80 && e.cues.get(10000).levels[1] == 80 && e.cues.get(15000).levels[1] == 0);
        fk(e, "DEL CUE 5 THRU 1 0 ENTER ENTER");
        expect("Delete Cue 5 Thru 10 with one confirm", !e.cues.containsKey(5000) && !e.cues.containsKey(10000) && e.cues.containsKey(15000));
        // B23 times
        e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE 1 TIME 5 ENTER");
        fk(e, "CUE 1 TIME PLUS 3 ENTER");
        expect("Cue 1 Time + 3", e.cues.get(1000).up == 80 && e.cues.get(1000).down == 80);
        fk(e, "CUE 1 TIME MINUS 2 ENTER");
        expect("Cue 1 Time - 2", e.cues.get(1000).up == 60);
        fk(e, "CUE 1 TIME 9 9 5 9 ENTER");
        expect("Time up to 99:59", e.cues.get(1000).up == 59990);
        fk(e, "CUE 1 BP TIME 1 0 ENTER CUE 1 BP TIME MINUS 2 ENTER");
        expect("Beam Time - 2", e.cues.get(1000).btime == 80);
        fk(e, "CUE 1 TIME ENTER");
        expect("Cue 1 Time Enter resets to the Setup times", e.cues.get(1000).up == e.cueTime && e.cues.get(1000).down == e.downTime && e.cues.get(1000).btime == e.beamTime);
        // B19
        fk(e, "CUE 1 TIME MANUAL ENTER");
        expect("Cue 1 Time Manual", e.cues.get(1000).manualTime);
        fk(e, "CUE 1 TIMEDIS ENTER");
        expect("Time Disable flag", e.cues.get(1000).timeDis);
        // B24 notes
        fk(e, "CUE 1 NOTE ENTER");
        expect("Cue 1 Note opens the keyboard", e.labelTarget.startsWith("CUENOTE"));
        for (char ch : "Door open".toCharArray()) {
            e.key(String.valueOf(ch));
        }
        e.key("ENTER");
        expect("The note is stored", e.cues.get(1000).note.equals("Door open") && e.labelTarget.isEmpty());
        fk(e, "CUE 1 SCENEEND ENTER");
        expect("Scene End flag", e.cues.get(1000).sceneEnd);
        // B25
        e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE 1 SLASH 1 ENTER");
        fk(e, "2 AT 5 0 ENTER REC CUE 5 ENTER");
        fk(e, "CUE 5 EXECUTE CUE 2 SLASH 3 ENTER");
        expect("Execute Cue 2/3", e.cues.get(5000).execList == 2 && e.cues.get(5000).execCue == 3000);
        fk(e, "CUE 5 EXECUTE SNAPSHOT 4 ENTER");
        expect("Execute Snapshot 4", e.cues.get(5000).execSnap == 4);
        // B27
        e = fresh();
        fk(e, "1 AT 5 0 ENTER REC CUE");
        e.recordCueLoad(3);
        expect("Record Cue Load: cue 1 of the next free list on the fader", e.lists.containsKey(2) && e.lists.get(2).containsKey(1000) && e.fpb[3] != null && e.fpb[3].list == 2);
    }

    private static void storeTests() {
        int RED = DeskEngine.RED, PAN = DeskEngine.PAN;
        // B9 selective store by category, negative store, Rem Dim Record
        DeskEngine e = fresh();
        e.type[0] = 3; // a moving light
        e.prog[0] = 50;
        e.progP[0][RED] = 80;
        e.progP[0][PAN] = 30;
        fk(e, "1 CATCOLOR REC CUE 4 ENTER");
        var c = e.cues.get(4000);
        expect("Selective store: {Color} Record stores only the colour", c != null && c.explP[RED] && !c.explP[PAN] && !c.expl[0]);
        e = fresh();
        e.type[0] = 3;
        e.prog[0] = 50;
        e.progP[0][RED] = 80;
        e.progP[0][PAN] = 30;
        fk(e, "1 PARAM" + PAN + " REC CUE 4 ENTER");
        c = e.cues.get(4000);
        expect("A parameter token stores only that parameter", c != null && c.explP[PAN] && !c.explP[RED] && !c.expl[0]);
        e = fresh();
        e.type[0] = 3;
        e.prog[0] = 50;
        e.progP[0][RED] = 80;
        e.progP[0][PAN] = 30;
        fk(e, "MINUS CATCOLOR REC CUE 4 ENTER");
        c = e.cues.get(4000);
        expect("Negative store: - {Color} Record leaves the colour out", c != null && c.expl[0] && c.explP[PAN] && !c.explP[RED]);
        e = fresh();
        e.subContent[6][0] = 100;
        e.prog[0] = 50;
        e.prog[1] = 60;
        fk(e, "MINUS SUB 7 REC CUE 4 ENTER");
        c = e.cues.get(4000);
        expect("Negative store: - Sub 7 Record leaves the channels of sub 7 out", c != null && !c.expl[0] && c.expl[1]);
        e = fresh();
        e.prog[0] = 50;
        e.prog[1] = 60;
        fk(e, "REC CUE 1 ENTER");
        e.prog[0] = 50;
        fk(e, "1 REMDIM REC CUE 2 ENTER");
        c = e.cues.get(2000);
        expect("Rem Dim Record stores the channels not selected at 0", c != null && c.expl[1] && c.levels[1] == 0 && !c.expl[0]);
        // B10 Update modes
        e = fresh();
        e.type[0] = 3;
        e.progP[0][RED] = 80;
        fk(e, "1 REC CP 1 ENTER");
        fk(e, "CLR CLR 1 AT CP 1 ENTER");
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        expect("Palette values recorded as references", e.cues.get(1000).refs[1 + RED] >= 0);
        fk(e, "1 AT CP 1 ENTER");
        e.progP[0][RED] = 40;
        fk(e, "UPDATE REFONLY ENTER");
        int[] pv = e.palettes.get("CP").get(1);
        expect("Update Ref Only changes the palette, not the cue", pv[0 * (DeskEngine.NP + 1) + 1 + RED] == 40 && e.cues.get(1000).params[RED] == 80);
        e.progP[0][RED] = 30;
        fk(e, "UPDATE ENTER");
        expect("Update (Make Absolute) stores an absolute value in the cue", e.cues.get(1000).params[RED] == 30 && e.cues.get(1000).refs[1 + RED] < 0);
        e.updateMode = 1;
        expect("Setup Update Mode names the default", e.setupValue("updateMode").equals("Ref Only"));
        // B11 trace
        e = fresh();
        e.type[0] = 3;
        e.prog[0] = 50;
        e.progP[0][PAN] = 30;
        fk(e, "REC CUE 1 ENTER");
        e.prog[1] = 20;
        fk(e, "REC CUE 2 ENTER");
        e.prog[0] = 80;
        e.progP[0][PAN] = 70;
        fk(e, "REC CUE 3 TRACE ENTER");
        expect("Trace: intensity and parameters go back into the cue they tracked from",
            e.cues.get(1000).levels[0] == 80 && e.cues.get(1000).params[PAN] == 70 && !e.cues.get(3000).expl[0] && !e.cues.get(3000).explP[PAN]);
        e = fresh();
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        e.prog[0] = 60;
        fk(e, "REC CUE 2 ENTER");
        e.cues.get(2000).blockedCh[0] = true;
        e.prog[0] = 90;
        fk(e, "REC CUE 3 TRACE ENTER");
        expect("Trace stops at a block: cue 2 holds a block, the change stays a move in cue 3", e.cues.get(3000).expl[0] && e.cues.get(2000).levels[0] == 60);
        e = fresh();
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        e.prog[0] = 50;
        e.prog[1] = 10;
        fk(e, "REC CUE 2 ENTER");
        e.cues.get(2000).expl[0] = true;
        e.cues.get(2000).levels[0] = 50;
        e.prog[0] = 80;
        fk(e, "REC CUE 3 TRACE TRACE ENTER");
        expect("Trace Trace goes back through every cue of the tracking range", e.cues.get(1000).levels[0] == 80 && e.cues.get(2000).levels[0] == 80);
        // B13 AutoBlock
        e = fresh();
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        e.prog[0] = 80;
        fk(e, "REC CUE 2 ENTER");
        e.prog[0] = 80;
        fk(e, "UPDATE CUE 1 ENTER");
        fk(e, "GOTOCUE 2 TIME 0 ENTER");
        e.prog[0] = 80;
        fk(e, "REC CUE 2 ENTER ENTER");
        expect("AutoBlock: the move stays although it equals what tracks in", e.cues.get(2000).expl[0] && e.cues.get(2000).autoBlk[0]);
        fk(e, "ABCLEAN");
        expect("Autoblock Clean removes it", !e.cues.get(2000).expl[0] && !e.cues.get(2000).autoBlk[0]);
        // B31 At Enter then Update removes the move
        e = fresh();
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        fk(e, "1 AT ENTER");
        fk(e, "UPDATE ENTER");
        expect("1 At Enter then Update takes the channel's move out of the active cue", !e.cues.get(1000).expl[0]);
        // B38 Track forces values through later blocks and moves
        e = fresh();
        e.trackMode = false;
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        e.prog[0] = 70;
        fk(e, "REC CUE 2 ENTER");
        e.prog[0] = 60;
        fk(e, "REC CUE 3 ENTER");
        e.prog[0] = 90;
        fk(e, "RECONLY CUE 1 QONLY ENTER");
        expect("Track on Record Only: later moves take the value", e.cues.get(1000).levels[0] == 90 && e.cues.get(2000).levels[0] == 90 && e.cues.get(3000).levels[0] == 90);
        // B29 Go To Cue modifiers
        e = fresh();
        e.prog[0] = 100;
        fk(e, "REC CUE 1 ENTER");
        e.prog[0] = 0;
        e.prog[1] = 100;
        fk(e, "REC CUE 2 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        ticks(e, 3);
        fk(e, "GOTOCUE 2 AT 5 TIME 0 ENTER");
        expect("Go To Cue 2 At 5: half way there", Math.abs(e.play[0] - 50) < 1 && Math.abs(e.play[1] - 50) < 1);
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        ticks(e, 3);
        e.key("SHIFT");
        e.key("GO");
        ticks(e, 1);
        expect("Shift & Go is a cut", e.cues.containsKey(2000) && Math.round(e.play[1]) == 100 && Math.round(e.play[0]) == 0);
        e.key("SHIFT");
        e.key("BACK");
        ticks(e, 1);
        expect("Shift & Back is a cut back", Math.round(e.play[0]) == 100 && Math.round(e.play[1]) == 0);
    }

    private static void ticks(DeskEngine e, int n) {
        tk(e, n);
    }

    private static void moreTests() {
        // Blind: Cue 2 / only changes the Blind target
        DeskEngine e = fresh();
        e.prog[0] = 50;
        fk(e, "REC CUE 1 ENTER");
        e.prog[1] = 70;
        rec(e, "REC CUE 2 SLASH 1 ENTER");
        fk(e, "BLIND");
        fk(e, "CUE 2 SLASH ENTER");
        expect("Blind: Cue 2 / selects list 2 for Blind only", e.blind && e.list == 1 && e.blindList == 2 && e.blindKey == 1000);
        fk(e, "LIVE");
        // Levels Only plays no parameters, a Proportional master at 0 neither, an Intensity Master does
        e = fresh();
        e.type[0] = 3;
        e.progP[0][DeskEngine.RED] = 80;
        e.prog[0] = 100;
        rec(e, "REC CUE 5 SLASH 1 TIME 0 ENTER");
        e.fType[0] = DeskEngine.FT_LEVELS;
        e.loadFader(0, 5);
        e.faderGo(0);
        tk(e, 5);
        expect("Levels Only: the intensity plays, the colour does not", Math.round(e.output(0)) == 100 && e.paramOut(0, DeskEngine.RED) != 80);
        e.fType[0] = DeskEngine.FT_INTENSITY;
        e.setSub(0, 0);
        expect("Intensity Master at 0: the colour plays, the intensity is 0", e.paramOut(0, DeskEngine.RED) == 80 && Math.round(e.output(0)) == 0);
        e.fType[0] = DeskEngine.FT_MASTER;
        expect("Proportional master at 0: nothing of the list gets out", e.paramOut(0, DeskEngine.RED) != 80);
        // master take-over mid-fade
        e = fresh();
        e.prog[0] = 100;
        fk(e, "REC CUE 1 TIME 0 ENTER");
        e.prog[0] = 0;
        e.prog[1] = 100;
        fk(e, "REC CUE 2 TIME 1 0 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        tk(e, 3);
        e.go();
        tk(e, 40);
        float mid = e.play[1];
        e.setMaster(0, 0);
        e.setMaster(1, 0);
        expect("Master sliders to 0 mid-fade take the fade over", e.manual && !e.fading());
        tk(e, 40);
        expect("The held fade stays where it was", Math.abs(e.play[1] - mid) < 0.5);
        e.setMaster(0, 100);
        e.setMaster(1, 100);
        expect("Sliders up finish the cue", !e.manual && Math.round(e.play[1]) == 100 && e.current == 2000);
        // Manual time on a cue: Go with the sliders at 0 holds it back
        e = fresh();
        e.prog[0] = 100;
        fk(e, "REC CUE 1 TIME 0 ENTER");
        e.prog[0] = 0;
        fk(e, "REC CUE 2 TIME 5 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        tk(e, 3);
        fk(e, "CUE 2 TIME MANUAL ENTER");
        e.setMaster(0, 0);
        e.setMaster(1, 0);
        e.go();
        expect("Manual time on the master: Go holds the fade, the sliders run it", e.manual && e.manualCue() == 2000);
        // Time Disable: the cue is a cut
        e = fresh();
        e.prog[0] = 100;
        fk(e, "REC CUE 1 TIME 0 ENTER");
        e.prog[0] = 0;
        fk(e, "REC CUE 2 TIME 5 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        tk(e, 3);
        fk(e, "CUE 2 TIMEDIS ENTER");
        e.go();
        tk(e, 2);
        expect("Time Disable: the next Go is a cut", Math.round(e.play[0]) == 0 && e.current == 2000);
        // {Time Disable} then Load: the pending cue becomes a cut
        e = fresh();
        e.prog[0] = 100;
        fk(e, "REC CUE 1 TIME 0 ENTER");
        e.prog[0] = 0;
        fk(e, "REC CUE 2 TIME 5 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        tk(e, 3);
        fk(e, "CUE 2 TIMEDIS MASTERBTN");
        expect("{Time Disable} and Load: cue 2 is pending and a cut", e.cues.get(2000).timeDis && e.pendingKey == 2000);
        // Execute: a cue fires a cue of another list and a snapshot
        e = fresh();
        e.prog[3] = 80;
        rec(e, "REC CUE 2 SLASH 3 TIME 0 ENTER");
        e.prog[0] = 100;
        fk(e, "REC CUE 1 SLASH 1 TIME 0 ENTER");
        e.prog[0] = 0;
        fk(e, "REC CUE 1 SLASH 2 TIME 0 ENTER");
        fk(e, "CUE 1 SLASH 2 EXECUTE CUE 2 SLASH 3 ENTER");
        fk(e, "GOTOCUE 1 SLASH 1 TIME 0 ENTER");
        tk(e, 3);
        e.go();
        tk(e, 5);
        expect("Execute Cue 2/3: cue 2 of the master fires cue 3 of list 2 (in the background)", e.bgpb.containsKey(2) && Math.round(e.output(3)) == 80);
        // Go To Cue modifiers: Moves Only
        e = fresh();
        e.prog[0] = 100;
        e.prog[1] = 100;
        fk(e, "REC CUE 1 TIME 0 ENTER");
        e.prog[1] = 0;
        fk(e, "REC CUE 2 TIME 0 ENTER");
        fk(e, "GOTOCUE 1 TIME 0 ENTER");
        tk(e, 3);
        e.play[0] = 40; // chan 1 was changed by hand elsewhere: out of sequence Go To Cue fades it back, Moves Only does not
        fk(e, "GOTOCUE 2 MOVESONLY TIME 0 ENTER");
        tk(e, 3);
        expect("Go To Cue Moves Only plays only the channels the cue moves", Math.round(e.play[1]) == 0 && Math.round(e.play[0]) == 40);
        // Effect Rate / Size faders and Freeze
        e = fresh();
        e.prog[0] = 100;
        rec(e, "REC CUE 5 SLASH 1 TIME 0 ENTER");
        e.fType[0] = DeskEngine.FT_FXSIZE;
        e.loadFader(0, 5);
        e.setSub(0, 25);
        e.fx.start(1, new int[] {0}, 5);
        tk(e, 3);
        e.fx.freeze(5);
        expect("Freeze holds an effect", e.fx.frozen(5));
        e.fx.thaw(5);
        expect("Thaw lets it run on", !e.fx.frozen(5));
    }

    private static void saveTests() {
        DeskEngine e = fresh();
        e.prog[0] = 50;
        fk(e, "REC CUE 1 . 2 5 ENTER");
        fk(e, "CUE 1 . 2 5 NOTE ENTER");
        for (char ch : "Hi".toCharArray()) {
            e.key(String.valueOf(ch));
        }
        e.key("ENTER");
        fk(e, "CUE 1 . 2 5 TIME MANUAL ENTER");
        fk(e, "CUE 1 . 2 5 EXECUTE SNAPSHOT 3 ENTER");
        e.setListCfg(1, DeskEngine.LC_PRI, 7);
        e.toggleListProp(1, DeskEngine.L_BACKGROUND);
        e.setListCfg(1, DeskEngine.LC_STOMP, 2);
        e.fType[4] = DeskEngine.FT_FXRATE;
        e.fBtnA[4] = 5;
        e.updateMode = 2;
        fk(e, "GOTOCUE 1 SLASH 1 . 2 5 ENTER");
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        e.save(tag, true);
        DeskEngine f = fresh();
        f.load(tag);
        expect("Save: a cue number in thousandths, its note, manual time and Execute Snapshot",
            f.cues.containsKey(1250) && f.cues.get(1250).note.equals("Hi") && f.cues.get(1250).manualTime && f.cues.get(1250).execSnap == 3);
        expect("Save: list properties, fader type and button, Update Mode", f.priority(1) == 7 && f.listProp(1, DeskEngine.L_BACKGROUND)
            && f.listCfg(1, DeskEngine.LC_STOMP) == 2 && f.fType[4] == DeskEngine.FT_FXRATE && f.fBtnA[4] == 5 && f.updateMode == 2);
        // an older show (cues in tenths, no cueFmt) is converted on load
        net.minecraft.nbt.CompoundTag old = tag.copy();
        old.remove("cueFmt");
        net.minecraft.nbt.CompoundTag ls = old.getCompound("lists");
        for (String ln : ls.getAllKeys()) {
            for (net.minecraft.nbt.Tag t : ls.getList(ln, net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                net.minecraft.nbt.CompoundTag c = (net.minecraft.nbt.CompoundTag) t;
                c.putInt("n", c.getInt("n") / 100);
            }
        }
        old.putInt("current", old.getInt("current") / 100);
        old.putIntArray("cueSel", new int[] {-1, 13});
        DeskEngine g = fresh();
        g.load(old);
        expect("An older show: cue keys and references multiply by 100 on load", g.cues.containsKey(1200) && g.current == 1200 && g.selCue == 1300);
    }
}
