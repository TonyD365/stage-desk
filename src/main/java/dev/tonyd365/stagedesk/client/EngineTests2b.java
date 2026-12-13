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
}
