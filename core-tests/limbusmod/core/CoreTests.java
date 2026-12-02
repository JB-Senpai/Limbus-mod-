package limbusmod.core;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class CoreTests {
    private static int passed, failed;

    private static void check(boolean ok, String name) {
        if (ok) { passed++; } else { failed++; System.out.println("FAIL: " + name); }
    }

    private static void eq(Object actual, Object expected, String name) {
        boolean ok = actual == null ? expected == null : actual.equals(expected);
        if (!ok) System.out.println("   expected=" + expected + " actual=" + actual);
        check(ok, name);
    }

    private static void throwsIdData(String json, String name) {
        try { IdLoader.parse(json); check(false, name + " (no exception)"); }
        catch (IdDataException e) { check(true, name); }
        catch (RuntimeException e) { System.out.println("   wrong exception: " + e); check(false, name + " (wrong exception type)"); }
    }

    private static IdDef def;

    private static RodionUnit unit() { return new RodionUnit(def); }
    private static Combatant dummy() { return new Combatant(1_000_000, 0); }

    public static void main(String[] args) throws Exception {
        String path = args.length > 0 ? args[0] : "src/main/resources/data/limbusmod/ids/house_of_spiders_thumb_nursefather_rodion.json";
        String text = Files.readString(Path.of(path));
        def = IdLoader.parse(text);

        // ---- loader ----
        eq(def.hp, 263, "hp");
        eq(def.skills.size(), 6, "6 skills");
        eq(def.slashRes, 0.5, "slash res");
        eq(def.bluntRes, 2.0, "blunt res");
        eq(def.staggerAtHpPct, 60, "stagger pct");
        throwsIdData("", "empty json");
        throwsIdData("[]", "root not object");
        throwsIdData("{\"schema\":1}", "missing id");
        throwsIdData(text + "x", "trailing data");
        throwsIdData(text.replace("\"status\": \"burn\"", "\"status\": \"nope\""), "unknown status");
        throwsIdData(text.replace("\"slot\": 1", "\"slot\": 9"), "slot out of range");
        throwsIdData(text.replace("\"hp\": 263", "\"hp\": -5"), "negative hp");
        throwsIdData(text.replace("\"id\": \"disposal\"", "\"id\": \"sezionatura_di_cervo\""), "duplicate skill id");
        throwsIdData(text.replace("\"coins\": [\n        { \"onHit\": [ { \"status\": \"burn\", \"potency\": 1 }", "\"coins\": [] , \"x\": [\n        { \"onHit\": [ { \"status\": \"burn\", \"potency\": 1 }"), "empty coins");

        // ---- damage maths ----
        check(Math.abs(DamageCalc.resistanceMod(0.5) + 0.25) < 1e-9, "ineff mod -0.25");
        check(Math.abs(DamageCalc.resistanceMod(2.0) - 1.0) < 1e-9, "fatal mod +1");
        check(Math.abs(DamageCalc.levelAdvantage(67, 65) - 2.0 / 27.0) < 1e-9, "level advantage");
        check(Math.abs(DamageCalc.headsChance(100) - 0.95) < 1e-9, "heads clamp high");
        check(Math.abs(DamageCalc.headsChance(-100) - 0.05) < 1e-9, "heads clamp low");

        // ---- published damage ranges (same-level target, no conditions) ----
        range("colpi_di_taglio", 6, 20);
        range("ill_gladly_blast_a_hole_through_ya", 12, 40);
        range("sezionatura_di_elefante", 20, 52);
        range("sezionatura_di_coniglio", 8, 22);
        range("sezionatura_di_cervo", 12, 40);
        range("disposal", 30, 81);

        // ---- statuses ----
        StatusBag b = new StatusBag();
        b.inflict(StatusId.BURN, 5, 0);
        eq(b.potency(StatusId.BURN), 5, "burn potency");
        eq(b.count(StatusId.BURN), 1, "burn initial count");
        b.inflict(StatusId.BURN, 0, 2);
        eq(b.count(StatusId.BURN), 3, "count only adds");
        eq(b.turnEnd(), 5, "burn tick damage");
        eq(b.count(StatusId.BURN), 2, "burn count decays");
        StatusBag b2 = new StatusBag();
        b2.inflict(StatusId.TREMOR, 0, 3);
        check(!b2.has(StatusId.TREMOR), "count-only on absent does nothing");
        b2.inflict(StatusId.TREMOR, 500, 500);
        eq(b2.potency(StatusId.TREMOR), 99, "potency cap 99");
        eq(b2.count(StatusId.TREMOR), 99, "count cap 99");
        b2.reduceCount(StatusId.TREMOR, 200);
        check(!b2.has(StatusId.TREMOR), "removed at count 0");

        // ---- turn clock ----
        List<String> log = new ArrayList<>();
        TurnClock clock = new TurnClock(3, new TurnClock.Listener() {
            public void onTurnEnd(int t) { log.add("E" + t); }
            public void onTurnStart(int t) { log.add("S" + t); }
        });
        clock.begin();
        for (int i = 0; i < 6; i++) clock.tick();
        eq(String.join(",", log), "S0,E0,S1,E1,S2", "clock order");

        // ---- Eye / Overheat ----
        EyeOfPrecognition eye = new EyeOfPrecognition(30, 10);
        eq(eye.stacks(), 30, "eye start");
        eq(eye.lose(30), 30, "eye lose all");
        check(eye.isOverheat(), "overheat after 0");
        eye.onTurnStart(); eq(eye.stacks(), 10, "overheat +10");
        eye.onTurnStart(); eye.onTurnStart();
        check(!eye.isOverheat() && eye.stacks() == 30, "back to eye at 30");
        EyeOfPrecognition e2 = new EyeOfPrecognition(30, 10);
        check(e2.onUnopposedHit() && e2.stacks() == 27, "unopposed: precog + lose 3");
        check(!e2.onClashLostVsAttack() && e2.stacks() == 27, "precog once per turn");
        e2.onTurnStart();
        check(e2.onClashLostVsAttack() && e2.stacks() == 22, "clash lost: lose 5");

        // ---- Shin triggers ----
        RodionUnit u = unit();
        u.loseEye(30);
        check(u.shin.isPending() && !u.shin.isActive(), "shin pending after eye 0");
        u.onTurnStart();
        check(u.shin.isActive(), "shin active next turn");
        u.onTurnStart();
        check(!u.shin.isActive(), "shin lasts one turn");

        RodionUnit u2 = unit();
        u2.takeDamage(110); // 263 -> 153 (<= 60%)
        check(u2.isStaggered() && u2.shin.isPending(), "stagger grants shin");
        u2.onTurnEnd();
        check(!u2.isStaggered(), "first stagger by damage recovers at turn end");
        u2.takeDamage(10);
        check(!u2.isStaggered(), "threshold is consumed, no second stagger");

        RodionUnit u3 = unit();
        u3.onAllyDefeated("some_other_id");
        check(!u3.shin.isPending(), "other ally death ignored");
        u3.onAllyDefeated(RodionUnit.HEATHCLIFF_ID);
        check(u3.shin.isPending(), "heathcliff death grants shin");
        RodionUnit u4 = unit();
        u4.onSubstituteIn(true);
        u4.onTurnStart();
        check(u4.shin.isActive(), "substitute-in with dead heathcliff");

        // Overheat entry: reload once per encounter + Disposal queued
        RodionUnit u5 = unit();
        u5.ammo.set(0);
        u5.loseEye(30);
        u5.onTurnEnd();
        check(u5.disposalQueued, "disposal queued after overheat");
        eq(u5.ammo.value(), 5, "reload to 5 on overheat");
        eq(u5.shinSpeedBonus(), 0, "no shin speed before it is active");
        u5.onTurnStart();
        eq(u5.shinSpeedBonus(), 1, "shin speed +1");

        // ---- skill behaviour ----
        RodionUnit s = unit();
        s.ammo.set(5);
        Combatant t = dummy();
        SkillExecutor.Result r = SkillExecutor.execute(def.skill("ill_gladly_blast_a_hole_through_ya"), s, t, fixed(0.5), false);
        eq(s.ammo.value(), 3, "skill 2 spends 2 ammo");
        eq(r.ammoSpent, 2, "ammo spent reported");
        eq(s.status.potency(StatusId.POISE), 4, "poise from ammo spent");
        check(t.status.potency(StatusId.BURN) == 2 && t.status.potency(StatusId.TREMOR) >= 2, "skill 2 inflicts burn/tremor");

        RodionUnit s2 = unit();
        s2.shin.grantNextTurn(); s2.onTurnStart();
        Combatant t2 = dummy();
        SkillExecutor.execute(def.skill("colpi_di_taglio"), s2, t2, fixed(0.5), false);
        eq(t2.status.potency(StatusId.BURN), 2, "shin: +1 burn potency on base skill (coin 1: 1+1; coin 2 is count-only)");

        Combatant t3 = new Combatant(1000, 50);
        t3.hp = 520;
        t3.status.inflict(StatusId.TREMOR, 30, 3);
        SkillExecutor.tremorBurst(t3);
        check(t3.stagger.isStaggered(), "tremor burst raises threshold -> stagger");
        eq(t3.status.count(StatusId.TREMOR), 3, "tremor count after burst (initial 1 + 3 - 1)");

        Combatant t4 = dummy();
        t4.scorch = true;
        t4.status.inflict(StatusId.TREMOR, 10, 1);
        t4.status.inflict(StatusId.BURN, 20, 1);
        SkillExecutor.tremorBurst(t4);
        eq(t4.hp, 1_000_000 - 15, "scorch damage (10+20)/2");

        RodionUnit k = unit();
        k.ammo.set(0);
        Combatant weak = new Combatant(5, 0);
        weak.hp = 1;
        weak.gameTarget = true;
        SkillExecutor.Result kr = SkillExecutor.execute(def.skill("disposal"), k, weak, fixed(0.5), false);
        check(kr.killed && weak.isDead(), "disposal kills");
        check(k.disposalQueued, "kill of game target queues disposal");
        eq(k.ammo.value(), 5, "kill reloads");
        RodionUnit k2 = unit();
        Combatant weak2 = new Combatant(5, 0); weak2.hp = 1; weak2.gameTarget = true;
        SkillExecutor.execute(def.skill("disposal"), k2, weak2, fixed(0.5), true);
        check(!k2.disposalQueued, "added disposal does not re-queue");

        RodionUnit c = unit();
        c.ammo.set(0);
        eq(c.resolveSlot(2).id, "sezionatura_di_cervo", "no ammo -> cervo");
        c.ammo.set(2);
        eq(c.resolveSlot(2).id, "ill_gladly_blast_a_hole_through_ya", "ammo -> skill 2");

        List<Combatant> enemies = new ArrayList<>();
        Combatant e1 = new Combatant(100, 0); e1.hp = 80;
        Combatant e3 = new Combatant(100, 0); e3.hp = 30;
        enemies.add(e1); enemies.add(e3);
        RodionUnit g = unit();
        g.assignGameTarget(enemies, e1);
        check(e3.gameTarget && !e1.gameTarget, "game target = lowest HP without disposal");
        g.disposalQueued = true;
        g.assignGameTarget(enemies, e1);
        check(e1.gameTarget && !e3.gameTarget, "game target = last attacked with disposal");


        // ---- enfriamientos ----
        eq(def.skill("colpi_di_taglio").cooldownTicks, 60, "cooldown skill 1 = 3 s");
        eq(def.skill("disposal").cooldownTicks, 240, "cooldown disposal = 12 s");
        CooldownTracker cdt = new CooldownTracker();
        check(cdt.isReady(1, 0), "cooldown listo al inicio");
        cdt.start(1, 100, 60);
        check(!cdt.isReady(1, 159) && cdt.isReady(1, 160), "cooldown 60 ticks");
        eq(cdt.remaining(1, 130), 30L, "cooldown restante");
        check(cdt.isReady(2, 100), "las ranuras son independientes");
        try { cdt.isReady(4, 0); check(false, "slot 4"); } catch (IllegalArgumentException ex) { check(true, "slot invalido rechazado"); }
        List<String> evts = new ArrayList<>();
        TurnClock c2 = new TurnClock(100, new TurnClock.Listener() {
            public void onTurnEnd(int t) { }
            public void onTurnStart(int t) { }
        });
        c2.begin();
        eq(c2.ticksLeft(), 100, "ticksLeft al inicio");
        for (int i = 0; i < 30; i++) c2.tick();
        eq(c2.ticksLeft(), 70, "ticksLeft tras 30 ticks");

        // ---- guardado ----
        RodionUnit sv = unit();
        sv.loseEye(12);
        sv.ammo.set(7);
        sv.status.inflict(StatusId.POISE, 9, 4);
        sv.disposalQueued = true;
        sv.sp = 20;
        java.util.Map<String, UnitSnapshot> m = new java.util.LinkedHashMap<>();
        m.put("11111111-2222-3333-4444-555555555555", sv.snapshot());
        String js = StateStore.toJson(m);
        List<String> warn = new ArrayList<>();
        java.util.Map<String, UnitSnapshot> back = StateStore.fromJson(js, warn);
        eq(back.size(), 1, "guardado: 1 jugador");
        check(warn.isEmpty(), "guardado: sin avisos");
        RodionUnit rs = unit();
        rs.restore(back.get("11111111-2222-3333-4444-555555555555"));
        eq(rs.eye.stacks(), 18, "restaurado: ojo");
        eq(rs.ammo.value(), 7, "restaurado: municion");
        eq(rs.status.potency(StatusId.POISE), 9, "restaurado: poise potency");
        eq(rs.status.count(StatusId.POISE), 5, "restaurado: poise count");
        check(rs.disposalQueued, "restaurado: disposal en cola");
        eq(rs.sp, 20, "restaurado: sp");
        RodionUnit ov = unit();
        ov.loseEye(30);
        RodionUnit ov2 = unit();
        ov2.restore(ov.snapshot());
        check(ov2.eye.isOverheat() && ov2.eye.stacks() == 0, "restaurado: overheat");
        java.util.Map<String, UnitSnapshot> empty = StateStore.fromJson(StateStore.toJson(new java.util.LinkedHashMap<>()), null);
        eq(empty.size(), 0, "guardado vacio");
        try { StateStore.fromJson("{ esto no es json", null); check(false, "json roto"); } catch (IdDataException ex) { check(true, "json roto rechazado"); }
        try { StateStore.fromJson("[]", null); check(false, "raiz invalida"); } catch (IdDataException ex) { check(true, "raiz invalida rechazada"); }
        List<String> w2 = new ArrayList<>();
        java.util.Map<String, UnitSnapshot> part = StateStore.fromJson(
                "{\"schema\":1,\"players\":{\"a\":{\"id\":\"x\"},\"b\":{\"id\":\"x\",\"eye\":1,\"overheat\":false,\"ammo\":1,\"poisePotency\":0,\"poiseCount\":0,\"disposalQueued\":false,\"sp\":0}}}", w2);
        check(part.size() == 1 && part.containsKey("b") && w2.size() == 1, "entrada invalida se omite, la valida se conserva");
        RodionUnit wild = unit();
        wild.restore(new UnitSnapshot("x", 9999, false, 9999, 9999, 9999, false, 9999));
        check(wild.eye.stacks() <= 30 && wild.ammo.value() <= 10 && wild.sp <= 45
                && wild.status.potency(StatusId.POISE) <= 99, "valores absurdos se recortan");
        RodionUnit neg = unit();
        neg.restore(new UnitSnapshot("x", -5, true, -3, -1, -1, false, -999));
        check(neg.eye.stacks() >= 0 && neg.ammo.value() >= 0 && neg.sp >= -45 && !neg.status.has(StatusId.POISE), "valores negativos se recortan");

        // ---- robustness ----
        try { SkillExecutor.execute(null, unit(), dummy(), fixed(0.5), false); check(false, "null skill"); }
        catch (IllegalArgumentException ex) { check(true, "null skill rejected"); }
        fuzz();

        System.out.println("passed=" + passed + " failed=" + failed);
        if (failed > 0) System.exit(1);
    }

    private static Rng fixed(double v) { return () -> v; }

    private static void range(String id, int min, int max) {
        SkillDef sk = def.skill(id);
        int lo = runFixed(sk, -45), hi = runFixed(sk, 45);
        if (lo != min || hi != max) System.out.println("   " + id + " got " + lo + "-" + hi + ", expected " + min + "-" + max);
        check(lo == min && hi == max, "range " + id);
    }

    private static int runFixed(SkillDef sk, int sp) {
        RodionUnit u = unit();
        u.ammo.set(0);
        u.sp = sp;
        return SkillExecutor.execute(sk, u, dummy(), fixed(0.5), false).totalDamage;
    }

    private static void fuzz() {
        Random rnd = new Random(12345);
        Rng rng = Rng.of(rnd);
        int runs = 0;
        try {
            for (int n = 0; n < 200_000; n++) {
                RodionUnit u = unit();
                u.sp = rnd.nextInt(200) - 100;
                u.ammo.set(rnd.nextInt(11));
                u.palermoOwned = rnd.nextBoolean();
                if (rnd.nextInt(4) == 0) { u.shin.grantNextTurn(); u.onTurnStart(); }
                if (rnd.nextInt(5) == 0) u.loseEye(rnd.nextInt(40));
                u.status.inflict(StatusId.POISE, rnd.nextInt(30), rnd.nextInt(30));
                Combatant t = new Combatant(1 + rnd.nextInt(3000), rnd.nextInt(101));
                t.hp = 1 + rnd.nextInt(t.maxHp);
                t.status.inflict(StatusId.BURN, rnd.nextInt(100), rnd.nextInt(100));
                t.status.inflict(StatusId.TREMOR, rnd.nextInt(100), rnd.nextInt(100));
                t.gameTarget = rnd.nextBoolean();
                t.scorch = rnd.nextBoolean();
                for (int q = 0; q < 4; q++) {
                    SkillDef sk = new ArrayList<>(def.skills.values()).get(rnd.nextInt(def.skills.size()));
                    SkillExecutor.Result r = SkillExecutor.execute(sk, u, t, rng, rnd.nextBoolean());
                    for (int d : r.rolls) if (d < 1) throw new IllegalStateException("damage < 1");
                    if (t.hp < 0 || u.ammo.value() < 0 || u.ammo.value() > 10) throw new IllegalStateException("bad state");
                    for (StatusId id : StatusId.values()) {
                        int p = t.status.potency(id), cc = t.status.count(id);
                        if (p < 0 || p > 99 || cc < 0 || cc > 99) throw new IllegalStateException("status out of range");
                        int sp2 = u.status.potency(id), sc2 = u.status.count(id);
                        if (sp2 < 0 || sp2 > 99 || sc2 < 0 || sc2 > 99) throw new IllegalStateException("self status out of range");
                    }
                    u.onTurnEnd(); t.onTurnEnd(); u.onTurnStart();
                    runs++;
                }
            }
            check(true, "fuzz " + runs + " skill runs without error");
        } catch (RuntimeException e) {
            e.printStackTrace();
            check(false, "fuzz threw " + e);
        }
    }
}
