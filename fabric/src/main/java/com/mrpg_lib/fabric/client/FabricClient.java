package com.mrpg_lib.fabric.client;

import com.mrpg_lib.client.MoreRPGClassesClient;
import com.mrpg_lib.client.fx.FxClient;
import com.mrpg_lib.client.hub.HubClient;
import com.mrpg_lib.client.hud.HudClient;
import com.mrpg_lib.hud.BadgePayload;
import com.mrpg_lib.hud.TrackerClearPayload;
import com.mrpg_lib.hud.TrackerPayload;
import com.mrpg_lib.hud.HudTextPayload;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import com.mrpg_lib.fx.FxPlayPayload;
import com.mrpg_lib.fx.FxStopPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.mrpg_lib.client.model.CustomModelHelper;
import com.mrpg_lib.compat.MrpgCompat;
import com.mrpg_lib.compat.player_animator.client.MobAnimationClientNetwork;
import com.mrpg_lib.compat.player_animator.network.MobAnimationPacket;
import com.mrpg_lib.compat.spell_engine.client.render.MobBeamTracker;
import com.mrpg_lib.compat.spell_engine.client.render.MobSpinTracker;
import com.mrpg_lib.compat.spell_engine.client.render.MobBeamWorldRenderer;
import com.mrpg_lib.compat.spell_engine.network.MobBeamPacket;
import com.mrpg_lib.compat.spell_engine.network.MobSpinPacket;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ParticleFactory;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public final class FabricClient implements ClientModInitializer {
    private static final float HUD_DEPTH = 5000f;

    @Override
    public void onInitializeClient() {
        MoreRPGClassesClient.init();

        ModelLoadingPlugin.register(context -> CustomModelHelper.modelIds().forEach(context::addModels));
        CustomModelHelper.setLookup(id -> MinecraftClient.getInstance().getBakedModelManager().getModel(id));

        MoreRPGClassesClient.registerEntityRenderers(new MoreRPGClassesClient.EntityRendererRegistrar() {
            @Override
            public <T extends Entity> void register(EntityType<? extends T> type, EntityRendererFactory<T> factory) {
                EntityRendererRegistry.register(type, factory);
            }
        });

        MoreRPGClassesClient.registerParticleAppearances(new MoreRPGClassesClient.ParticleFactoryRegistrar() {
            @Override
            public <T extends ParticleEffect> void register(ParticleType<T> type, ParticleFactory<T> factory) {
                ParticleFactoryRegistry.getInstance().register(type, factory);
            }

            @Override
            public <T extends ParticleEffect> void registerSpriteAware(ParticleType<T> type, MoreRPGClassesClient.SpriteAwareParticleFactory<T> factory) {
                ParticleFactoryRegistry.getInstance().register(type, factory::create);
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(FxPlayPayload.ID, (payload, context) ->
                context.client().execute(() -> FxClient.handle(payload)));
        ClientPlayNetworking.registerGlobalReceiver(FxStopPayload.ID, (payload, context) ->
                context.client().execute(() -> FxClient.handleStop(payload)));
        ClientTickEvents.END_CLIENT_TICK.register(FxClient::tick);

        HubClient.registerKey(KeyBindingHelper::registerKeyBinding);
        ClientTickEvents.END_CLIENT_TICK.register(HubClient::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) ->
                ScreenKeyboardEvents.allowKeyPress(screen).register((current, key, scancode, modifiers) ->
                        !HubClient.onScreenKey(current, key, scancode)));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FxClient.clear());

        ClientPlayNetworking.registerGlobalReceiver(HudTextPayload.ID, (payload, context) ->
                context.client().execute(() -> HudClient.showText(payload.text())));
        ClientPlayNetworking.registerGlobalReceiver(BadgePayload.ID, (payload, context) ->
                context.client().execute(() -> HudClient.pushBadge(payload.badge())));
        ClientPlayNetworking.registerGlobalReceiver(TrackerPayload.ID, (payload, context) ->
                context.client().execute(() -> HudClient.showTracker(payload.tracker())));
        ClientPlayNetworking.registerGlobalReceiver(TrackerClearPayload.ID, (payload, context) ->
                context.client().execute(() -> HudClient.clearTracker(payload.source(), payload.key())));
        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            // Vanilla HUD layers are stacked 200 apart in depth, without this the chat and titles hide parts of ours.
            context.getMatrices().push();
            context.getMatrices().translate(0, 0, HUD_DEPTH);
            HudClient.render(context);
            context.getMatrices().pop();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> HudClient.clear());

        if (MrpgCompat.PLAYER_ANIMATOR) {
            ClientPlayNetworking.registerGlobalReceiver(MobAnimationPacket.ID, (payload, context) ->
                    context.client().execute(() -> MobAnimationClientNetwork.handle(payload, context.client().world)));
        }

        if (MrpgCompat.SPELL_ENGINE) {
            ClientPlayNetworking.registerGlobalReceiver(MobBeamPacket.ID, (payload, context) ->
                    context.client().execute(() -> MobBeamTracker.handle(payload, context.client().world)));
            ClientPlayNetworking.registerGlobalReceiver(MobSpinPacket.ID, (payload, context) ->
                    context.client().execute(() -> MobSpinTracker.handle(payload, context.client().world)));

            WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
                    MobBeamWorldRenderer.render(context.matrixStack(), context.camera(), context.tickCounter().getTickDelta(true)));
            ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> MobBeamWorldRenderer.onDisconnect());
        }
    }
}
