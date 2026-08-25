package com.dmz.zenkai;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Escucha el evento de daño (LivingDamageEvent, se dispara justo antes de
 * restar la vida) y, si el jugador cumple las condiciones de alguna pasiva
 * Zenkai (raza correcta + vida por debajo del umbral tras el golpe + sin
 * estar en cooldown), le aplica los bonos permanentes.
 */
@Mod.EventBusSubscriber(modid = DragonMineZZenkai.MOD_ID)
public class ZenkaiEventHandler {

    // Cooldown en memoria: playerUUID + "_" + passiveId -> último tick del mundo en que se activó.
    // No necesita persistir en disco: al reconectar, en el peor caso el jugador podría
    // activarla un poco antes de lo previsto, lo cual no rompe el balance del juego.
    private static final Map<String, Long> lastTriggerTick = new HashMap<>();

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isDeadOrDying()) return;

        // Vida que le quedará justo después de este golpe (todavía no se ha restado).
        float healthAfterHit = player.getHealth() - event.getAmount();
        if (healthAfterHit <= 0) return; // no sobrevivió, la pasiva no aplica

        RaceManager.getRace(player).ifPresent(race -> {
            for (ZenkaiPassive passive : ZenkaiConfig.getPassivesForRace(race)) {
                tryTrigger(player, passive, healthAfterHit);
            }
        });
    }

    private static void tryTrigger(ServerPlayer player, ZenkaiPassive passive, float healthAfterHit) {
        float healthPercent = healthAfterHit / player.getMaxHealth();
        if (healthPercent > passive.trigger_health_percent) return;

        String cooldownKey = player.getStringUUID() + "_" + passive.id;
        long worldTime = player.level().getGameTime();
        Long last = lastTriggerTick.get(cooldownKey);
        if (last != null && (worldTime - last) < passive.cooldown_ticks) {
            return; // todavía en cooldown, no se activa
        }

        if (passive.max_stacks > 0) {
            int currentStacks = ZenkaiStackTracker.getStacks(player, passive.id);
            if (currentStacks >= passive.max_stacks) {
                return; // ya llegó al máximo de acumulaciones permitidas
            }
        }

        int newStackCount = ZenkaiStackTracker.incrementStacks(player, passive.id);
        lastTriggerTick.put(cooldownKey, worldTime);

        applyPermanentBonus(player, Attributes.MAX_HEALTH, passive.max_health_bonus, passive.id, newStackCount, "maxhealth");
        applyPermanentBonus(player, Attributes.ATTACK_DAMAGE, passive.attack_damage_bonus, passive.id, newStackCount, "attackdmg");
        applyPermanentBonus(player, Attributes.MOVEMENT_SPEED, passive.movement_speed_bonus, passive.id, newStackCount, "speed");
        applyPermanentBonus(player, Attributes.ARMOR, passive.armor_bonus, passive.id, newStackCount, "armor");

        // Si además le subimos la vida máxima, lo curamos un poco para que se note al instante.
        if (passive.max_health_bonus > 0) {
            player.heal((float) passive.max_health_bonus);
        }

        player.displayClientMessage(
                Component.translatable("dmzzenkai.passive.triggered", passive.id)
                        .withStyle(ChatFormatting.GOLD),
                true
        );
    }

    private static void applyPermanentBonus(ServerPlayer player, Attribute attribute, double amount,
                                             String passiveId, int stackCount, String statKey) {
        if (amount == 0) return;

        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;

        // UUID determinístico por pasiva + número de acumulación, así cada activación
        // añade un modificador NUEVO y permanente (no reemplaza al anterior).
        UUID modifierId = UUID.nameUUIDFromBytes((passiveId + "_" + statKey + "_" + stackCount).getBytes());

        if (instance.getModifier(modifierId) != null) return; // ya existe, evita duplicados

        AttributeModifier modifier = new AttributeModifier(
                modifierId,
                "dmzzenkai:" + passiveId + ":" + statKey + ":" + stackCount,
                amount,
                AttributeModifier.Operation.ADDITION
        );
        instance.addPermanentModifier(modifier);
    }
}
