package com.mrpg_lib.neoforge.compat.irons;

import com.mrpg_lib.compat.irons.MobIronsSpells;
import com.mrpg_lib.entity.ISpellCasterEntity;
import com.mrpg_lib.entity.goal.MobFacing;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.capabilities.magic.SyncedSpellData;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

final class IronsSpellCastGoal extends Goal {
    private static final Map<MobEntity, IronsSpellCastGoal> ACTIVE = new WeakHashMap<>();

    private final ISpellCasterEntity caster;
    private final MobEntity mob;
    private final MobIronsSpells.Spec spec;
    private final MobIronsSpells.Options options;
    private final BooleanSupplier abort;
    private final MagicData magic = new MagicData(true);
    @Nullable
    private AbstractSpell spell;
    @Nullable
    private LivingEntity target;
    private CastType castType = CastType.INSTANT;
    private int spellLevel;
    private int ticks;
    private int begin;
    private long readyAt;
    private boolean active;
    private boolean casting;
    private boolean syncedDataSet;

    IronsSpellCastGoal(ISpellCasterEntity caster, MobIronsSpells.Spec spec, MobIronsSpells.Options options, BooleanSupplier abort) {
        this.caster = caster;
        this.mob = caster.asMobEntity();
        this.spec = spec;
        this.options = options;
        this.abort = abort;
        this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    static void cancel(MobEntity mob) {
        IronsSpellCastGoal goal = ACTIVE.get(mob);
        if (goal != null) {
            goal.finish(true);
        }
    }

    @Override
    public boolean canStart() {
        if (mob.getWorld().getTime() < readyAt || !options.gate().getAsBoolean() || abort.getAsBoolean()) {
            return false;
        }
        MobIronsSpells.Settings config = config();
        AbstractSpell resolved = spell();
        LivingEntity candidate = mob.getTarget();
        if (!config.enabled() || resolved == null || candidate == null || !candidate.isAlive()) {
            return false;
        }
        if (mob.getHealth() > mob.getMaxHealth() * spec.maxHealthRatio() || mob.hasVehicle()) {
            return false;
        }
        double distance = mob.distanceTo(candidate);
        if (distance < spec.minRange() || distance > spec.maxRange() || !mob.getVisibilityCache().canSee(candidate)) {
            return false;
        }
        int min = Math.max(1, Math.min(config.minLevel(), config.maxLevel()));
        int max = Math.min(resolved.getMaxLevel(), Math.max(config.minLevel(), config.maxLevel()));
        spellLevel = Math.max(1, min + (max > min ? mob.getRandom().nextInt(max - min + 1) : 0));
        if (resolved.shouldAIStopCasting(spellLevel, mob, candidate)) {
            return false;
        }
        target = candidate;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return active;
    }

    @Override
    public boolean canStop() {
        return !active;
    }

    @Override
    public boolean shouldRunEveryTick() {
        return true;
    }

    @Override
    public void start() {
        if (!syncedDataSet) {
            // Without a mob-bound SyncedSpellData, MagicData builds one for a null player and initiateCast fails.
            magic.setSyncedData(new SyncedSpellData(mob));
            syncedDataSet = true;
        }
        castType = spell.getCastType();
        int release = Math.max(1, options.customCastTicks());
        begin = release;
        if (castType == CastType.LONG) {
            int castTime = spell.getEffectiveCastTime(spellLevel, mob);
            release = Math.max(release, castTime);
            begin = release - castTime;
        }
        int animationTicks = release + (castType == CastType.CONTINUOUS ? spec.channelTicks() : 0);
        ticks = 0;
        casting = false;
        active = true;
        caster.startSpellCast(animationTicks);
        if (options.animation() != null) {
            options.animation().start(animationTicks);
        }
        mob.getNavigation().stop();
        ACTIVE.put(mob, this);
    }

    @Override
    public void tick() {
        if (!active || target == null || spell == null) {
            return;
        }
        MobFacing.face(mob, target);
        ticks++;
        if (abort.getAsBoolean() || !mob.isAlive() || !target.isAlive() || target.isRemoved()
                || (casting && spell.shouldAIStopCasting(spellLevel, mob, target))) {
            finish(true);
            return;
        }
        World world = mob.getWorld();
        if (!casting) {
            if (ticks < begin) {
                return;
            }
            // checkPreCastConditions is skipped: its target helper sends "X is targeting you" to the player.
            magic.setAdditionalCastData(new TargetEntityCastData(target));
            int duration = castType == CastType.CONTINUOUS ? spec.channelTicks() : spell.getEffectiveCastTime(spellLevel, mob);
            magic.initiateCast(spell, spellLevel, duration, CastSource.MOB, SpellSelectionManager.MAINHAND);
            spell.onServerPreCast(world, spellLevel, mob, magic);
            casting = true;
            if (options.animation() != null) {
                options.animation().release();
            }
            if (castType == CastType.INSTANT) {
                spell.onCast(world, spellLevel, mob, CastSource.MOB, magic);
                finish(false);
            }
            return;
        }
        magic.handleCastDuration();
        spell.onServerCastTick(world, spellLevel, mob, magic);
        if (magic.getCastDurationRemaining() <= 0) {
            if (castType == CastType.LONG) {
                spell.onCast(world, spellLevel, mob, CastSource.MOB, magic);
            }
            finish(false);
        } else if (castType == CastType.CONTINUOUS && (magic.getCastDurationRemaining() + 1) % 10 == 0) {
            spell.onCast(world, spellLevel, mob, CastSource.MOB, magic);
        }
    }

    @Override
    public void stop() {
        finish(true);
        if (options.animation() != null) {
            options.animation().stop();
        }
        caster.stopSpellCast();
        readyAt = mob.getWorld().getTime() + Math.max(0, config().cooldownTicks());
        options.onFinish().run();
        target = null;
    }

    private void finish(boolean cancelled) {
        if (casting && spell != null && magic.isCasting()) {
            spell.onServerCastComplete(mob.getWorld(), spellLevel, mob, magic, cancelled);
        }
        casting = false;
        active = false;
        ACTIVE.remove(mob);
    }

    @Nullable
    private AbstractSpell spell() {
        if (spell == null) {
            Identifier id = Identifier.tryParse(spec.spellId());
            AbstractSpell found = id == null ? null : SpellRegistry.getSpell(id);
            if (found == null || found == SpellRegistry.none()) {
                return null;
            }
            spell = found;
        }
        return spell.isEnabled() ? spell : null;
    }

    private MobIronsSpells.Settings config() {
        return MobIronsSpells.settings(mob, spec.spellId());
    }
}
