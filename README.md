# Habilidades RPG (Minecraft 1.16.5, Fabric) — v0.2.0

## Estado v0.3.0
- Puntos: 1 por cada nivel de experiencia de Minecraft alcanzado por primera vez (no se gasta).
- Cada habilidad sube además practicándola. Las 20 tienen experiencia y bono.
- Icono en el inventario, tecla K, borde morado, español e inglés.
- Probado solo el núcleo Java; lo nuevo de 0.3.0 está sin compilar.
- Límites: bloques movidos por pistón pueden repetir XP; las granjas de monstruos no se filtran; sin historial de niveles.
- Config: borra `config/habilidadesrpg.properties` de 0.2.0 si quieres un archivo limpio (no es obligatorio).

## Compilar
- GitHub: sube el contenido de esta carpeta (incluida `.github`) a un repositorio; pestaña Actions > build > descarga `mod-jar`.
- PC: JDK 17 y Gradle 8.8, luego `gradle build`. JAR en `build/libs/` (usa el que NO termina en `-sources`).

Instalar junto con Fabric Loader y Fabric API 0.42.0+1.16.

## Probar (con trucos activados para `xp`)
    K                             abrir el menú
    /rpg                          ver progreso en el chat
    /rpg xp mineria 1000          dar XP a una habilidad (operador)
    /xp add @s 10 levels          subir niveles para recibir puntos
    /rpg sumar tala 2             asignar puntos
    /rpg restar tala 1            recuperar
    /rpg reiniciar                recuperar todos

Config: `config/habilidadesrpg.properties` (se crea sola; reiniciar tras editar).
