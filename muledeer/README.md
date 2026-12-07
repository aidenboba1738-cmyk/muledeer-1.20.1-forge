# Mule Deer (Forge 1.20.1)

Build: `gradle build` (JDK 17, Gradle 8.1.1) -> `build/libs/muledeer-1.0.0.jar`
Or push to GitHub: the included Actions workflow builds the jar (Actions tab -> artifact).
Drop the jar in your instance's `mods` folder.

## Sounds
Put your files (mono .ogg) in `src/main/resources/assets/muledeer/sounds/mule_deer/`:
ambient, fawn, hurt, death, snort, rut_call, antler_clash (.ogg). Missing files = silent for that event.
