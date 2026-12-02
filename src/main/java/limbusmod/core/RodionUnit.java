package limbusmod.core;

import java.util.List;

/** Runtime state of a Rodion (Thumb Nursefather) wearer. Pure logic: no Minecraft types. */
public final class RodionUnit {
    public static final String HEATHCLIFF_ID = "house_of_spiders_thumb_apprentice_heathcliff";

    public final IdDef def;
    public final int maxHp;
    public int hp;
    public int sp;
    public final StatusBag status = new StatusBag();
    public final EyeOfPrecognition eye;
    public final AmmoPool ammo;
    public final ShinDisgrace shin = new ShinDisgrace();
    public final StaggerTracker stagger;
    /** La Spada di Palermo (needs the owned-sin requirement in the original game; the mod decides how to grant it). */
    public boolean palermoOwned;
    public final CooldownTracker cooldowns = new CooldownTracker();
    /** "Disposal" waits on the dashboard for the next turn. */
    public boolean disposalQueued;
    private boolean firstStaggerRecoveryAvailable = true;
    private boolean reloadUsedThisTurn;
    private boolean reloadUsedThisEncounter;

    public RodionUnit(IdDef def) {
        if (def == null) throw new IllegalArgumentException("def is null");
        this.def = def;
        this.maxHp = def.hp;
        this.hp = def.hp;
        this.eye = new EyeOfPrecognition(def.param("eyeStart", 30), def.param("overheatGainPerTurn", 10));
        this.ammo = new AmmoPool(def.param("ammoMax", 10));
        this.ammo.set(def.param("ammoStart", 5));
        this.stagger = new StaggerTracker(def.staggerAtHpPct);
    }

    public boolean isDead() { return hp <= 0; }
    public boolean isStaggered() { return stagger.isStaggered(); }

    // ---- triggers that grant Shin next turn -------------------------------------------------

    public void takeDamage(int dmg) {
        if (dmg <= 0 || isDead()) return;
        hp = Math.max(0, hp - dmg);
        if (stagger.onHpChanged(hp, maxHp, 0)) shin.grantNextTurn();
    }

    /** Any Eye loss must go through here so that reaching 0 grants Shin. */
    public int loseEye(int n) {
        int lost = eye.lose(n);
        afterEyeChange();
        return lost;
    }

    public int loseEyeBeforeAttack(int n) {
        int lost = eye.loseUpTo(n);
        afterEyeChange();
        return lost;
    }

    public boolean onUnopposedHit() {
        boolean t = eye.onUnopposedHit();
        afterEyeChange();
        return t;
    }

    public boolean onClashLostVsAttack() {
        boolean t = eye.onClashLostVsAttack();
        afterEyeChange();
        return t;
    }

    public void onClash() {
        eye.onClash();
        afterEyeChange();
    }

    private void afterEyeChange() {
        if (eye.pollDroppedToZero()) shin.grantNextTurn();
    }

    public void onAllyDefeated(String idKey) {
        if (HEATHCLIFF_ID.equals(idKey)) shin.grantNextTurn();
    }

    /** Called when this unit substitutes in; if Heathcliff is already defeated, Shin is gained at the next Turn Start. */
    public void onSubstituteIn(boolean heathcliffAlreadyDefeated) {
        if (heathcliffAlreadyDefeated) shin.grantNextTurn();
    }

    // ---- guardado ----------------------------------------------------------------------------

    public UnitSnapshot snapshot() {
        return new UnitSnapshot(def.id, eye.stacks(), eye.isOverheat(), ammo.value(),
                status.potency(StatusId.POISE), status.count(StatusId.POISE), disposalQueued, sp);
    }

    /** Restaura un guardado (valores recortados a rangos válidos). */
    public void restore(UnitSnapshot s) {
        eye.restore(s.eyeStacks(), s.overheat());
        ammo.set(s.ammo());
        status.set(StatusId.POISE, s.poisePotency(), s.poiseCount());
        disposalQueued = s.disposalQueued();
        sp = Math.max(-45, Math.min(45, s.sp()));
    }

    // ---- turn flow ---------------------------------------------------------------------------

    public void onTurnStart() {
        eye.onTurnStart();
        shin.onTurnStart();
        reloadUsedThisTurn = false;
    }

    public void onTurnEnd() {
        if (eye.consumeConverted()) {
            if (!reloadUsedThisEncounter) {
                ammo.reloadTo(def.param("ammoReloadTo", 5));
                reloadUsedThisEncounter = true;
            }
            disposalQueued = true;
        }
        boolean early = firstStaggerRecoveryAvailable && stagger.isStaggered();
        if (early) firstStaggerRecoveryAvailable = false;
        stagger.onTurnEnd(early);
        takeDamage(status.turnEnd());
    }

    /** Turn Start passive: Game Target goes on the last attacked enemy if Disposal is queued, otherwise on the lowest-HP enemy. */
    public void assignGameTarget(List<Combatant> enemies, Combatant lastAttacked) {
        for (Combatant c : enemies) c.gameTarget = false;
        Combatant pick = null;
        if (disposalQueued && lastAttacked != null && enemies.contains(lastAttacked) && !lastAttacked.isDead()) pick = lastAttacked;
        if (pick == null) {
            for (Combatant c : enemies) {
                if (c.isDead()) continue;
                if (pick == null || c.hp < pick.hp) pick = c;
            }
        }
        if (pick != null) pick.gameTarget = true;
    }

    /** Skill 2 becomes Sezionatura di Cervo when there is no Acceleration Round at Turn Start. */
    public SkillDef resolveSlot(int slot) {
        for (SkillDef s : def.skills.values()) {
            if (s.slot == slot) {
                if (s.mod("convertToCervoWhenNoAmmo") > 0 && ammo.value() == 0) {
                    SkillDef cervo = def.skill("sezionatura_di_cervo");
                    if (cervo != null) return cervo;
                }
                return s;
            }
        }
        return null;
    }

    public void onKill(SkillDef skill, Combatant victim, boolean addedDisposal) {
        if (skill.mod("onKillQueueDisposal") > 0 && victim.gameTarget && !addedDisposal) disposalQueued = true;
        if (skill.mod("onKillReload") > 0 && !reloadUsedThisTurn) {
            ammo.reloadTo(def.param("ammoReloadTo", 5));
            reloadUsedThisTurn = true;
        }
    }

    public int shinSpeedBonus() { return shin.isActive() ? def.param("shinSpeed", 1) : 0; }
}
