package com.dmz.zenkai;

/**
 * Representa una definición de pasiva tipo "Zenkai" leída desde el config.
 * Puedes tener tantas instancias de esta clase como entradas existan en
 * config/dmzzenkai_passives.json.
 */
public class ZenkaiPassive {
    public String id = "demon_zenkai";
    public String race = "demon";
    public boolean enabled = true;

    // Porcentaje de vida (0.0 - 1.0) por debajo del cual se puede activar la pasiva.
    public double trigger_health_percent = 0.2;

    // Tiempo mínimo (en ticks, 20 ticks = 1 segundo) entre activaciones para el mismo jugador.
    public long cooldown_ticks = 6000;

    // Bonos PERMANENTES que se suman cada vez que se activa la pasiva.
    public double max_health_bonus = 4.0;
    public double attack_damage_bonus = 1.0;
    public double movement_speed_bonus = 0.02;
    public double armor_bonus = 0.0;

    // Límite de veces que esta pasiva puede acumularse en un mismo jugador (0 = sin límite).
    public int max_stacks = 20;

    public boolean isValid() {
        return id != null && !id.isBlank() && race != null && !race.isBlank();
    }
}
