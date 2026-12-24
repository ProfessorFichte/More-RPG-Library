package com.mrpg_lib.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mrpg_lib.MRPGCMod;
import com.mrpg_lib.api.hud.Badge;
import com.mrpg_lib.api.hud.BadgeIcon;
import com.mrpg_lib.api.hud.HudPresets;
import com.mrpg_lib.api.hud.HudText;
import com.mrpg_lib.api.hud.RpgHudServer;
import com.mrpg_lib.api.hud.Tracker;
import com.mrpg_lib.api.hud.TrackerLine;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Collection;
import java.util.List;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** /mrpg_hud: try the HUD texts and badges in game, also usable from datapacks. */
public final class HudCommand {
    private static final int PERMISSION_LEVEL = 2;
    private static final Identifier SOURCE = Identifier.of(MRPGCMod.MOD_ID, "command");
    private static final List<Identifier> PRESETS = List.of(HudPresets.NONE, HudPresets.FADE, HudPresets.TYPEWRITER,
            HudPresets.SLIDE, HudPresets.BOUNCE, HudPresets.ICICLE_FALL, HudPresets.LEVEL_UP,
            HudPresets.FADE_OUT, HudPresets.FLY_OUT, HudPresets.FALL_OUT);

    private HudCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("mrpg_hud")
                .requires(source -> source.hasPermissionLevel(PERMISSION_LEVEL))
                .then(literal("test")
                        .then(literal("badge").executes(context -> test(context, "badge")))
                        .then(literal("text").executes(context -> test(context, "text")))
                        .then(literal("levelup").executes(context -> test(context, "levelup")))
                        .then(literal("tracker").executes(context -> test(context, "tracker")))
                        .then(literal("tracker_clear").executes(context -> test(context, "tracker_clear"))))
                .then(literal("text")
                        .then(argument("targets", EntityArgumentType.players())
                                .then(argument("preset", IdentifierArgumentType.identifier())
                                        .suggests((context, builder) -> CommandSource.suggestIdentifiers(PRESETS, builder))
                                        .then(argument("message", StringArgumentType.greedyString())
                                                .executes(HudCommand::text))))));
    }

    private static int test(CommandContext<ServerCommandSource> context, String kind) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        String key = "hud." + MRPGCMod.MOD_ID + ".test.";
        switch (kind) {
            case "badge" -> RpgHudServer.sendBadge(player, Badge.builder(SOURCE, "test")
                    .icon(BadgeIcon.item(new ItemStack(Items.BLAZE_POWDER)))
                    .title(Text.translatable(key + "badge"))
                    .value(Text.translatable("hud." + MRPGCMod.MOD_ID + ".badge.sample.value", player.getRandom().nextBetween(1, 30)))
                    .progress(player.getRandom().nextFloat())
                    .color(0xFF8020)
                    .build());
            case "tracker" -> RpgHudServer.sendTracker(player, Tracker.builder(SOURCE, "test")
                    .title(Text.translatable(key + "tracker"))
                    .subtitle(Text.translatable(key + "tracker.subtitle"))
                    .color(0x55AAFF)
                    .line(TrackerLine.counted(BadgeIcon.item(new ItemStack(Items.IRON_SWORD)), Text.translatable(key + "tracker.kill"), 2, 10))
                    .line(TrackerLine.counted(BadgeIcon.item(new ItemStack(Items.DIAMOND)), Text.translatable(key + "tracker.collect"), 1, 3))
                    .line(TrackerLine.counted(BadgeIcon.item(new ItemStack(Items.EMERALD)), Text.translatable(key + "tracker.done"), 1, 1))
                    .build());
            case "tracker_clear" -> RpgHudServer.clearTracker(player, SOURCE, "test");
            case "levelup" -> {
                RpgHudServer.sendBadge(player, Badge.builder(SOURCE, "test")
                        .icon(BadgeIcon.item(new ItemStack(Items.BLAZE_POWDER)))
                        .title(Text.translatable(key + "badge"))
                        .value(Text.translatable("hud." + MRPGCMod.MOD_ID + ".badge.sample.value", 10))
                        .progress(0f)
                        .color(0xFF8020)
                        .levelUp(true)
                        .build());
                RpgHudServer.sendText(player, HudText.builder(SOURCE, Text.translatable("hud." + MRPGCMod.MOD_ID + ".badge.level_up"))
                        .animation(HudPresets.LEVEL_UP, HudPresets.FLY_OUT)
                        .gradient(0xFFE060, 0xFF9020)
                        .timing(25, 30, 12)
                        .priority(10)
                        .sound(SoundEvents.ENTITY_PLAYER_LEVELUP)
                        .build());
            }
            default -> RpgHudServer.sendText(player, HudText.builder(SOURCE, Text.translatable(key + "text"))
                    .animation(HudPresets.ICICLE_FALL, HudPresets.FALL_OUT)
                    .gradient(0xA0E8FF, 0xFFFFFF)
                    .outline(0x10305A)
                    .icon(BadgeIcon.item(new ItemStack(Items.BLUE_ICE)), 32)
                    .timing(20, 50, 15)
                    .build());
        }
        return 1;
    }

    private static int text(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        Collection<ServerPlayerEntity> targets = EntityArgumentType.getPlayers(context, "targets");
        Identifier preset = IdentifierArgumentType.getIdentifier(context, "preset");
        String message = StringArgumentType.getString(context, "message");
        Identifier exit = preset.equals(HudPresets.NONE) ? HudPresets.NONE : HudPresets.FADE_OUT;
        HudText text = HudText.builder(SOURCE, Text.literal(message))
                .animation(preset, exit)
                .timing(20, 50, 12)
                .build();
        targets.forEach(player -> RpgHudServer.sendText(player, text));
        context.getSource().sendFeedback(() -> Text.translatable("commands." + MRPGCMod.MOD_ID + ".hud.sent", targets.size()), false);
        return targets.size();
    }
}
