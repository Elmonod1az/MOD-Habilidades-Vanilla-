package com.habilidades.core;

import java.util.EnumMap;
import java.util.Map;

/** Progreso de un jugador. Sin dependencias de Minecraft. Solo lo modifica el servidor. */
public final class PlayerProgress {
    public static final int MAX_GENERAL_LEVEL = 10_000;
    private static final long MAX_GRANT = 1_000_000;

    public static final class SkillData {
        private int level;      // ganado con experiencia real
        private long xp;        // hacia el siguiente nivel
        private int points;     // puntos asignados
        public int level() { return level; }
        public long xp() { return xp; }
        public int points() { return points; }
    }

    private final Map<Skill, SkillData> skills = new EnumMap<>(Skill.class);
    private int generalLevel;
    private int freePoints;

    public PlayerProgress() {
        for (Skill s : Skill.values()) skills.put(s, new SkillData());
    }

    public SkillData skill(Skill s) { return skills.get(s); }
    /** Nivel de experiencia de Minecraft más alto ya recompensado. */
    public int generalLevel() { return generalLevel; }
    public int freePoints() { return freePoints; }

    public int effectiveLevel(Skill s, ProgressionConfig c) {
        SkillData d = skill(s);
        return Math.min(c.maxLevel, d.level + d.points);
    }

    /** Devuelve false si la habilidad está desactivada o la cantidad no es válida. */
    public boolean addXp(Skill s, long amount, ProgressionConfig c) {
        if (amount <= 0 || !c.enabled(s)) return false;
        SkillData d = skill(s);
        if (d.level >= c.maxLevel) return false;   // habilidad dominada: no alimenta el nivel general
        long gain = Math.round(Math.min(amount, MAX_GRANT) * c.multiplier(s));
        if (gain <= 0) return false;
        d.xp += gain;
        while (d.level < c.maxLevel && d.xp >= c.skillXpToNext(d.level)) {
            d.xp -= c.skillXpToNext(d.level);
            d.level++;
        }
        if (d.level >= c.maxLevel) d.xp = 0;
        refundExcess(d, c);
        return true;
    }

    /**
     * Da puntos por cada nivel vanilla nuevo. No gasta experiencia; encantar o morir
     * y volver a subir los mismos niveles no repite la recompensa.
     */
    public boolean creditVanillaLevel(int level, ProgressionConfig c) {
        int reached = Math.min(level, MAX_GENERAL_LEVEL);
        if (reached <= generalLevel) return false;
        freePoints += (reached - generalLevel) * c.pointsPerLevel;
        generalLevel = reached;
        return true;
    }

    /** Asigna puntos (todo o nada). */
    public boolean allocate(Skill s, int n, ProgressionConfig c) {
        SkillData d = skill(s);
        if (n <= 0 || !c.enabled(s) || n > freePoints || n > c.maxLevel - d.level - d.points) return false;
        d.points += n;
        freePoints -= n;
        return true;
    }

    /** Recupera puntos asignados; nunca toca los niveles ganados con experiencia. */
    public boolean refund(Skill s, int n) {
        SkillData d = skill(s);
        if (n <= 0 || n > d.points) return false;
        d.points -= n;
        freePoints += n;
        return true;
    }

    public void refundAll() {
        for (Skill s : Skill.values()) refund(s, skill(s).points);
    }

    private void refundExcess(SkillData d, ProgressionConfig c) {
        int excess = Math.min(d.points, d.level + d.points - c.maxLevel);
        if (excess > 0) { d.points -= excess; freePoints += excess; }
    }

    // --- carga desde disco: se sanean los valores ---
    public void restoreGeneral(int level, int points) {
        generalLevel = Math.max(0, Math.min(MAX_GENERAL_LEVEL, level));
        freePoints = Math.max(0, points);
    }

    /** Llamar después de restoreGeneral. Si se bajó max_level, devuelve los puntos sobrantes. */
    public void restoreSkill(Skill s, int level, long xp, int points, ProgressionConfig c) {
        SkillData d = skill(s);
        // El nivel ganado no se recorta: si vuelve a subirse max_level, no se pierde nada.
        d.level = Math.max(0, Math.min(100, level));
        d.xp = Math.max(0, xp);
        d.points = Math.max(0, points);
        refundExcess(d, c);
    }
}
