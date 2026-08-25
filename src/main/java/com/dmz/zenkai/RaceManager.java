package com.dmz.zenkai;

import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * Guarda la raza de cada jugador usando "tags" de entidad de vanilla
 * (los mismos que usa /tag), con el prefijo "dmz_race_". Esto persiste
 * automáticamente en el NBT del jugador sin necesitar ninguna librería
 * externa ni mixins/eventos adicionales.
 *
 * Si tu mod base (ej. el mod principal de "Dragon Mine Z") ya tiene su
 * propio sistema de razas, puedes reemplazar la lógica de este archivo
 * para leer la raza desde ahí en vez de usar tags.
 */
public class RaceManager {
    private static final String PREFIX = "dmz_race_";

    public static void setRace(ServerPlayer player, String race) {
        clearRace(player);
        player.addTag(PREFIX + race.toLowerCase());
    }

    public static void clearRace(ServerPlayer player) {
        player.getTags().removeIf(tag -> tag.startsWith(PREFIX));
    }

    public static Optional<String> getRace(ServerPlayer player) {
        return player.getTags().stream()
                .filter(tag -> tag.startsWith(PREFIX))
                .map(tag -> tag.substring(PREFIX.length()))
                .findFirst();
    }

    public static boolean hasRace(ServerPlayer player, String race) {
        return getRace(player).map(r -> r.equalsIgnoreCase(race)).orElse(false);
    }
}
