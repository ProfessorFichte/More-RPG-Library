package com.mrpg_lib.fabric;

import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.client.particle.ColoredParticles;
import com.mrpg_lib.client.particle.MoreParticles;
import com.mrpg_lib.compat.MrpgCompat;
import com.mrpg_lib.compat.armory_rpgs.SmithingIngredients;
import com.mrpg_lib.compat.player_animator.api.MobAnimations;
import com.mrpg_lib.compat.player_animator.command.MobAnimationCommand;
import com.mrpg_lib.command.FxCommand;
import com.mrpg_lib.command.HudCommand;
import com.mrpg_lib.hud.BadgePayload;
import com.mrpg_lib.hud.TrackerClearPayload;
import com.mrpg_lib.hud.TrackerPayload;
import com.mrpg_lib.hud.HudTextPayload;
import com.mrpg_lib.command.MobGoalCommand;
import com.mrpg_lib.fx.FxPlayPayload;
import com.mrpg_lib.fx.FxStopPayload;
import com.mrpg_lib.compat.player_animator.network.MobAnimationPacket;
import com.mrpg_lib.compat.spell_engine.network.MobBeamPacket;
import com.mrpg_lib.compat.spell_engine.network.MobSpinPacket;
import com.mrpg_lib.compat.spell_engine.particle.MoreSpellParticles;
import com.mrpg_lib.fabric.network.MRPGCNetworkingImpl;
import com.mrpg_lib.item.MRPGCItemGroups;
import com.mrpg_lib.item.MRPGCItems;
import com.mrpg_lib.network.MRPGCNetworking;
import com.mrpg_lib.platform.MrpgPlatform;
import com.mrpg_lib.util.loot.MRPGCLootTableEntityModifiers;
import com.mrpg_lib.fabric.worldgen.FabricStructureBlockModifiers;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resource.ResourceType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import com.mrpg_lib.compat.spell_power.TavernPotions;
import net.minecraft.registry.Registries;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;

public final class FabricMod implements ModInitializer {
    @Override
    public void onInitialize() {
        MrpgPlatform.setUtil(new FabricPlatformUtil());
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new FabricStructureBlockModifiers());
        MRPGCNetworking.setSender(MRPGCNetworkingImpl::sendToPlayer);
        if (MrpgCompat.SPELL_ENGINE) {
            PayloadTypeRegistry.playS2C().register(MobBeamPacket.ID, MobBeamPacket.CODEC);
            PayloadTypeRegistry.playS2C().register(MobSpinPacket.ID, MobSpinPacket.CODEC);
        }
        MRPGCNetworking.setTrackingSender(MRPGCNetworkingImpl::sendToTracking);
        PayloadTypeRegistry.playS2C().register(FxPlayPayload.ID, FxPlayPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(FxStopPayload.ID, FxStopPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(HudTextPayload.ID, HudTextPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BadgePayload.ID, BadgePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TrackerPayload.ID, TrackerPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(TrackerClearPayload.ID, TrackerClearPayload.CODEC);
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> HudCommand.register(dispatcher));
        if (MrpgCompat.PLAYER_ANIMATOR) {
            PayloadTypeRegistry.playS2C().register(MobAnimationPacket.ID, MobAnimationPacket.CODEC);
            EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
                if (entity instanceof LivingEntity living) {
                    MobAnimations.resync(living, player);
                }
            });
        }
        if (MrpgPlatform.isDevelopmentEnvironment()) {
            CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
                MobAnimationCommand.register(dispatcher);
                MobGoalCommand.register(dispatcher);
                FxCommand.register(dispatcher);
            });
        }

        MRPGCMod.init();
        if (MrpgCompat.SPELL_POWER) {
            FabricBrewingRecipeRegistryBuilder.BUILD.register(TavernPotions::registerBrewing);
            if (MrpgPlatform.isModLoaded("village_taverns")) {
                ServerLifecycleEvents.SERVER_STARTING.register(server -> registerTavernTrades());
            }
        }

        MRPGCMod.registerLootFunction();
        MoreParticles.register();
        ColoredParticles.register();
        if (MrpgCompat.SPELL_ENGINE) {
            MoreSpellParticles.register();
        }
        MRPGCMod.registerSounds();
        MRPGCMod.registerItems();
        MRPGCMod.registerEffects();
        MRPGCMod.registerEntities();
        MRPGCMod.registerStructures();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            for (var item : MRPGCItems.INGREDIENTS_GROUP_ITEMS) {
                entries.addAfter(Items.RABBIT_HIDE, item);
            }
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(fabricEntries -> {
            ItemGroup.Entries entries = fabricEntries;
            for (var item : MRPGCItems.COMBAT_GROUP_ITEMS) {
                entries.add(item);
            }
        });
        ItemGroupEvents.modifyEntriesEvent(MRPGCItemGroups.ARMORY_KEY).register(entries -> {
            for (var item : SmithingIngredients.armoryGroupItems()) {
                entries.prepend(item);
            }
        });

        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            MRPGCMod.modifyLootTable(registries, key, tableBuilder::pool);
            MRPGCLootTableEntityModifiers.modifyLootEntityTables(key, tableBuilder::pool);
        });
    }

    private static boolean tavernTradesRegistered;

    private static void registerTavernTrades() {
        if (tavernTradesRegistered) {
            return;
        }
        tavernTradesRegistered = true;
        Registries.VILLAGER_PROFESSION.getOrEmpty(TavernPotions.BARTENDER).ifPresent(profession ->
                TradeOfferHelper.registerVillagerOffers(profession, TavernPotions.LEVEL,
                        factories -> factories.addAll(TavernPotions.offers())));
    }
}
