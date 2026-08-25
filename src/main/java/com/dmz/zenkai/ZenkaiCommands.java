package com.dmz.zenkai;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * Comandos de administración:
 *   /dmzrace set <jugador> <raza>   -> asigna una raza (ej: demon)
 *   /dmzrace get <jugador>          -> muestra la raza actual
 *   /dmzrace clear <jugador>        -> quita la raza
 *   /dmzzenkai reload               -> recarga config/dmzzenkai_passives.json sin reiniciar
 */
@Mod.EventBusSubscriber(modid = DragonMineZZenkai.MOD_ID)
public class ZenkaiCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("dmzrace")
                .requires(source -> source.hasPermission(2))
                .then(literal("set")
                        .then(argument("jugador", EntityArgument.player())
                                .then(argument("raza", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "jugador");
                                            String race = StringArgumentType.getString(ctx, "raza");
                                            RaceManager.setRace(target, race);
                                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.dmzzenkai.race.set.success", race, target.getName().getString()
                                            ), true);
                                            return 1;
                                        }))))
                .then(literal("get")
                        .then(argument("jugador", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "jugador");
                                    String race = RaceManager.getRace(target)
                                            .orElse(Component.translatable("command.dmzzenkai.race.none").getString());
                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                            "command.dmzzenkai.race.get", target.getName().getString(), race
                                    ), false);
                                    return 1;
                                })))
                .then(literal("clear")
                        .then(argument("jugador", EntityArgument.player())
                                .executes(ctx -> {
                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "jugador");
                                    RaceManager.clearRace(target);
                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                            "command.dmzzenkai.race.cleared", target.getName().getString()
                                    ), true);
                                    return 1;
                                })))
        );

        dispatcher.register(literal("dmzzenkai")
                .requires(source -> source.hasPermission(2))
                .then(literal("reload")
                        .executes(ctx -> {
                            int count = ZenkaiConfig.load();
                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                    "command.dmzzenkai.reload.success", String.valueOf(count)
                            ), true);
                            return 1;
                        }))
        );
    }
}
