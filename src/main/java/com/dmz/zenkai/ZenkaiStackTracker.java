package com.dmz.zenkai;

import net.minecraft.network.chat.Component;
import net.minecraft.server.ServerScoreboard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ObjectiveCriteria;
import net.minecraft.world.scores.Score;

/**
 * Guarda cuántas veces se ha activado cada pasiva en cada jugador,
 * usando el scoreboard interno de vanilla (esto SÍ persiste al reiniciar
 * el servidor/mundo, a diferencia de un mapa en memoria).
 */
public class ZenkaiStackTracker {

    private static String objectiveName(String passiveId) {
        // Los nombres de objetivo tienen límite de caracteres, así que generamos
        // un nombre corto y estable a partir del id de la pasiva.
        String hash = Integer.toHexString(passiveId.hashCode());
        return "dmzst_" + hash;
    }

    private static Objective getOrCreateObjective(ServerPlayer player, String passiveId) {
        ServerScoreboard scoreboard = player.getServer().getScoreboard();
        String name = objectiveName(passiveId);
        Objective objective = scoreboard.getObjective(name);
        if (objective == null) {
            objective = scoreboard.addObjective(
                    name,
                    ObjectiveCriteria.DUMMY,
                    Component.literal("DMZ Zenkai Stacks: " + passiveId),
                    ObjectiveCriteria.RenderType.INTEGER
            );
        }
        return objective;
    }

    public static int getStacks(ServerPlayer player, String passiveId) {
        ServerScoreboard scoreboard = player.getServer().getScoreboard();
        Objective objective = getOrCreateObjective(player, passiveId);
        Score score = scoreboard.getOrCreatePlayerScore(player.getScoreboardName(), objective);
        return score.getScore();
    }

    public static int incrementStacks(ServerPlayer player, String passiveId) {
        ServerScoreboard scoreboard = player.getServer().getScoreboard();
        Objective objective = getOrCreateObjective(player, passiveId);
        Score score = scoreboard.getOrCreatePlayerScore(player.getScoreboardName(), objective);
        score.add(1);
        return score.getScore();
    }
}
