# Dragon Mine Z: Demon Zenkai (versión Forge)

Mod para **Minecraft Java Edition 1.20.1 (Forge)** que añade una pasiva estilo
"Zenkai" para la raza **Demon**: cuando un jugador con esa raza sobrevive con
poca vida, obtiene bonos de estadísticas **permanentes** (no un multiplicador
temporal). Incluye español e inglés, y un sistema de config para crear tus
propias pasivas copiando y pegando.

---

## ⚠️ Importante: cómo generar el .jar

Este proyecto te lo entrego como **código fuente completo**, no puedo compilar
el `.jar` yo mismo porque no tengo conexión a internet en este entorno (se
necesita descargar Minecraft, Forge (MCP/mappings) y sus librerías la primera
vez). Compilarlo tú toma literalmente **un solo comando** y unos minutos:

### Requisitos
- **Java 17** o superior instalado ([Adoptium](https://adoptium.net/))
- Conexión a internet (solo la primera vez, para descargar dependencias)

### Pasos
1. Abre una terminal dentro de la carpeta del proyecto (`dragonminez-zenkai-forge/`).
2. Ejecuta:
   - Windows: `gradlew.bat build`
   - Mac/Linux: `./gradlew build`
3. Si es la primera vez que usas ForgeGradle en tu PC, este comando descargará
   automáticamente Gradle, Minecraft 1.20.1, Forge y todas las librerías
   necesarias (esto puede tardar varios minutos la primera vez).
4. Cuando termine, tu `.jar` estará en:
   `build/libs/dmz-demon-zenkai-forge-1.0.0.jar`
5. Copia ese archivo a la carpeta `mods/` de tu instancia de Forge 1.20.1.
   (No necesitas ninguna API extra, este mod no depende de nada más que Forge).

> 💡 Alternativa más fácil: abre la carpeta del proyecto con **IntelliJ IDEA**
> (versión Community, gratis) — al abrirla detectará que es un proyecto
> Gradle/Forge y te dejará compilar con un clic, sin usar la terminal.
> La primera vez que la abras, IntelliJ (o el propio Gradle) puede pedirte
> ejecutar la tarea `genIntellijRuns` o similar; solo acéptalo y espera a que
> termine de descargar todo.

---

## Cómo usarlo en el juego

1. Asigna la raza "demon" a un jugador (requiere ser operador, nivel de
   permiso 2 o superior):
   ```
   /dmzrace set NombreDelJugador demon
   ```
2. Cuando ese jugador vaya a bajar del 20% de su vida máxima en combate (y
   sobreviva al golpe), se activará la pasiva automáticamente y ganará
   estadísticas permanentes.
3. Comandos disponibles:
   - `/dmzrace set <jugador> <raza>` — asigna una raza
   - `/dmzrace get <jugador>` — muestra la raza actual
   - `/dmzrace clear <jugador>` — quita la raza
   - `/dmzzenkai reload` — recarga el archivo de configuración sin reiniciar

---

## Cómo crear tus propias pasivas (config)

Al iniciar el juego por primera vez, se genera el archivo:
```
config/dmzzenkai_passives.json
```

Contiene una lista `"passives"`. Para crear una nueva pasiva:

1. Copia un bloque completo (desde `{` hasta `}`) dentro de la lista.
2. Cambia el campo `"id"` por uno **único** (ej: `"demon_zenkai_v2"`).
3. Cambia `"race"` si la quieres para otra raza distinta a "demon".
4. Ajusta los valores como quieras.
5. Guarda el archivo y ejecuta `/dmzzenkai reload` en el juego (o reinicia).

```jsonc
{
  "id": "demon_zenkai_v2",          // identificador único, no lo repitas
  "race": "demon",                   // raza a la que aplica
  "enabled": true,                   // true/false para activar o desactivar
  "trigger_health_percent": 0.2,     // se activa si la vida baja de este % (0.2 = 20%)
  "cooldown_ticks": 6000,            // tiempo mínimo entre activaciones (20 ticks = 1 seg)
  "max_health_bonus": 4.0,           // vida máxima permanente que se suma
  "attack_damage_bonus": 1.0,        // daño de ataque permanente que se suma
  "movement_speed_bonus": 0.02,      // velocidad de movimiento permanente que se suma
  "armor_bonus": 0.0,                // armadura permanente que se suma
  "max_stacks": 20                   // veces máximas que se puede acumular (0 = infinito)
}
```

Cada activación **se suma** a las anteriores (son permanentes y acumulables),
tal como un Zenkai — pero en vez de ser un multiplicador temporal de combate,
queda fijo para siempre en las estadísticas del jugador.

---

## Diferencias clave respecto a la versión Fabric

- Usa `LivingDamageEvent` de Forge en vez de `ServerLivingEntityEvents.AFTER_DAMAGE`.
- Los comandos se registran con `RegisterCommandsEvent` en vez del callback de Fabric API.
- El mod NO depende de ninguna librería externa (ni Fabric API, ni Forge Config API Port),
  solo del propio Forge — así que no necesitas instalar nada más en la carpeta `mods/`.

---

## Estructura del proyecto

```
dragonminez-zenkai-forge/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── src/main/java/com/dmz/zenkai/
│   ├── DragonMineZZenkai.java     (entrypoint del mod, anotado @Mod)
│   ├── RaceManager.java           (asigna/lee la raza del jugador)
│   ├── ZenkaiPassive.java         (modelo de una pasiva)
│   ├── ZenkaiPassiveList.java
│   ├── ZenkaiConfig.java          (carga/guarda el JSON de config)
│   ├── ZenkaiStackTracker.java    (guarda cuántas veces se activó, persistente)
│   ├── ZenkaiEventHandler.java    (detecta el daño y activa la pasiva)
│   └── ZenkaiCommands.java        (comandos /dmzrace y /dmzzenkai)
└── src/main/resources/
    ├── META-INF/mods.toml
    ├── pack.mcmeta
    ├── config/dmzzenkai_passives.json   (plantilla de ejemplo)
    └── assets/dmzzenkai/lang/
        ├── en_us.json
        └── es_es.json
```
