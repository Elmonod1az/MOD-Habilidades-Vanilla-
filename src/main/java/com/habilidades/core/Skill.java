package com.habilidades.core;

import static com.habilidades.core.Category.*;

public enum Skill {
    ESPADAS(COMBATE, 5), HACHAS(COMBATE, 5), ARQUERIA(COMBATE, 5), DEFENSA(COMBATE, 5), CUERPO_A_CUERPO(COMBATE, 5),
    MINERIA(RECOLECCION, 10), EXCAVACION(RECOLECCION, 10), TALA(RECOLECCION, 10), RECOLECCION_NATURAL(RECOLECCION, 5),
    AGRICULTURA_CULTIVOS(AGRICULTURA, 5), GANADERIA(AGRICULTURA, 10), PESCA(AGRICULTURA, 10), HERBORISTERIA(AGRICULTURA, 5),
    RESISTENCIA(SUPERVIVENCIA, 10), VITALIDAD(SUPERVIVENCIA, 2), AGILIDAD(SUPERVIVENCIA, 5),
    FABRICACION(CONOCIMIENTO, 5), ALQUIMIA(CONOCIMIENTO, 10), ENCANTAMIENTO(CONOCIMIENTO, 10),
    EXPLORAR(EXPLORACION, 5);

    public final Category category;
    /** En %, salvo Vitalidad (corazones) y Exploración (puntos de experiencia). */
    public final float defaultBonus;

    Skill(Category category, float defaultBonus) {
        this.category = category;
        this.defaultBonus = defaultBonus;
    }

    /** Clave estable usada en guardado, comandos, config e idioma. No renombrar. */
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

    public static Skill byId(String id) {
        for (Skill s : values()) if (s.id().equals(id)) return s;
        return null;
    }
}
