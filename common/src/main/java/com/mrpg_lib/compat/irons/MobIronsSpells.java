package com.mrpg_lib.compat.irons;

import com.mrpg_lib.entity.ISpellCasterEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.Registries;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Lets your mobs cast Iron's Spells 'n Spellbooks spells. Call {@link #add} from the mob's goal setup with the
 * spell IDs and ranges, and give per-spell level and cooldown through {@link #registerSettings}.
 * Spells never hurt entities the mob counts as allies. Without Iron's (or on Fabric) every call here does nothing.
 */
public final class MobIronsSpells {
    private static final String ICE_TOMB = "irons_spellbooks:ice_tomb";

    public record Spec(String spellId, double minRange, double maxRange, int channelTicks, float maxHealthRatio) {
        public Spec(String spellId, double minRange, double maxRange, int channelTicks) {
            this(spellId, minRange, maxRange, channelTicks, 1.0F);
        }
    }

    public interface CastAnimation {
        void start(int castTicks);

        default void release() {
        }

        void stop();
    }

    public record Options(BooleanSupplier gate, Runnable onFinish, int customCastTicks, @Nullable CastAnimation animation) {
        public static Options of(BooleanSupplier gate) {
            return new Options(gate, () -> {}, 0, null);
        }

        public Options onFinish(Runnable action) {
            return new Options(gate, action, customCastTicks, animation);
        }

        public Options customCasting(int castTicks, CastAnimation animation) {
            return new Options(gate, onFinish, castTicks, animation);
        }
    }

    public record Settings(boolean enabled, int minLevel, int maxLevel, int cooldownTicks) {
        public static final Settings DEFAULT = new Settings(true, 1, 1, 200);
    }

    @FunctionalInterface
    public interface SettingsResolver {
        Settings get(MobEntity mob, String spellId);
    }

    @ApiStatus.Internal
    public interface Factory {
        Goal create(ISpellCasterEntity caster, Spec spec, Options options, BooleanSupplier abort);
    }

    private static final Map<String, SettingsResolver> RESOLVERS = new HashMap<>();
    private static final Set<MobEntity> CASTERS = Collections.newSetFromMap(new WeakHashMap<>());
    @Nullable
    private static Factory factory;
    @Nullable
    private static Consumer<MobEntity> canceller;

    private MobIronsSpells() {}

    @ApiStatus.Internal
    public static void install(Factory factory, Consumer<MobEntity> canceller) {
        MobIronsSpells.factory = factory;
        MobIronsSpells.canceller = canceller;
    }

    public static void add(GoalSelector selector, int priority, ISpellCasterEntity caster, List<Spec> specs,
                           Options options, BooleanSupplier abort) {
        if (factory == null) return;
        CASTERS.add(caster.asMobEntity());
        for (Spec spec : specs) {
            selector.add(priority, factory.create(caster, spec, options, abort));
        }
    }

    public static void cancel(MobEntity mob) {
        if (canceller != null) canceller.accept(mob);
    }

    /** Level, cooldown and on/off for every mob whose entity type lives in {@code entityNamespace}. */
    public static void registerSettings(String entityNamespace, SettingsResolver resolver) {
        RESOLVERS.put(entityNamespace, resolver);
    }

    public static boolean isEncased(Entity entity) {
        Entity vehicle = entity.getVehicle();
        return vehicle != null && ICE_TOMB.equals(Registries.ENTITY_TYPE.getId(vehicle.getType()).toString());
    }

    @ApiStatus.Internal
    public static Settings settings(MobEntity mob, String spellId) {
        SettingsResolver resolver = RESOLVERS.get(Registries.ENTITY_TYPE.getId(mob.getType()).getNamespace());
        return resolver == null ? Settings.DEFAULT : resolver.get(mob, spellId);
    }

    @ApiStatus.Internal
    public static boolean isCaster(Entity entity) {
        return entity instanceof MobEntity mob && CASTERS.contains(mob);
    }
}
