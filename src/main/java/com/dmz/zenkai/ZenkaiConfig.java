package com.dmz.zenkai;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga config/dmzzenkai_passives.json y lo convierte en un mapa id -> ZenkaiPassive.
 * Si el archivo no existe (primera vez que se ejecuta el mod), se crea automáticamente
 * con la pasiva "demon_zenkai" de ejemplo.
 *
 * Para añadir una pasiva nueva desde el juego:
 *   1. Detén el servidor / cierra el juego.
 *   2. Abre config/dmzzenkai_passives.json.
 *   3. Copia un bloque completo dentro de "passives" (desde { hasta }).
 *   4. Cambia el campo "id" por uno nuevo y único (ej: "demon_zenkai_v2").
 *   5. Cambia "race" si quieres que aplique a otra raza distinta.
 *   6. Guarda el archivo y vuelve a iniciar el juego, o usa el comando
 *      "/dmzzenkai reload" para recargarlo sin reiniciar.
 */
public class ZenkaiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "dmzzenkai_passives.json";

    private static Map<String, ZenkaiPassive> passivesById = new HashMap<>();

    public static Path getConfigPath() {
        return FMLPaths.CONFIGDIR.get().resolve(FILE_NAME);
    }

    /** Carga (o crea si no existe) el archivo de configuración. */
    public static int load() {
        Path path = getConfigPath();

        if (!Files.exists(path)) {
            writeDefault(path);
        }

        ZenkaiPassiveList list;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            list = GSON.fromJson(reader, ZenkaiPassiveList.class);
        } catch (IOException e) {
            DragonMineZZenkai.LOGGER.error("[dmzzenkai] No se pudo leer el archivo de configuración: " + path, e);
            list = new ZenkaiPassiveList();
        }

        Map<String, ZenkaiPassive> map = new HashMap<>();
        if (list != null && list.passives != null) {
            for (ZenkaiPassive p : list.passives) {
                if (p == null || !p.isValid()) {
                    DragonMineZZenkai.LOGGER.warn("[dmzzenkai] Se ignoró una pasiva inválida en el config (falta id o race).");
                    continue;
                }
                if (map.containsKey(p.id)) {
                    DragonMineZZenkai.LOGGER.warn("[dmzzenkai] ID de pasiva duplicado '" + p.id + "', se ignora la repetida. Usa un id único.");
                    continue;
                }
                map.put(p.id, p);
            }
        }

        passivesById = map;
        DragonMineZZenkai.LOGGER.info("[dmzzenkai] " + passivesById.size() + " pasiva(s) cargada(s) desde el config.");
        return passivesById.size();
    }

    private static void writeDefault(Path path) {
        try {
            Files.createDirectories(path.getParent());
            ZenkaiPassiveList defaultList = new ZenkaiPassiveList();
            defaultList.passives.add(new ZenkaiPassive());
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(defaultList, writer);
            }
            DragonMineZZenkai.LOGGER.info("[dmzzenkai] Config no encontrado, se creó uno nuevo en: " + path);
        } catch (IOException e) {
            DragonMineZZenkai.LOGGER.error("[dmzzenkai] No se pudo crear el archivo de configuración por defecto.", e);
        }
    }

    public static Map<String, ZenkaiPassive> getPassivesById() {
        return passivesById;
    }

    /** Devuelve todas las pasivas habilitadas para una raza específica (en minúsculas). */
    public static Iterable<ZenkaiPassive> getPassivesForRace(String race) {
        String normalized = race.toLowerCase();
        return passivesById.values().stream()
                .filter(p -> p.enabled && p.race.equalsIgnoreCase(normalized))
                .toList();
    }
}
