package com.dmz.zenkai;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(DragonMineZZenkai.MOD_ID)
public class DragonMineZZenkai {
    public static final String MOD_ID = "dmzzenkai";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public DragonMineZZenkai() {
        LOGGER.info("[dmzzenkai] Iniciando Dragon Mine Z: Demon Zenkai...");
        ZenkaiConfig.load();
        // ZenkaiEventHandler y ZenkaiCommands se registran solos gracias a
        // @Mod.EventBusSubscriber, no hace falta registrarlos aquí a mano.
        LOGGER.info("[dmzzenkai] Mod cargado correctamente.");
    }
}
