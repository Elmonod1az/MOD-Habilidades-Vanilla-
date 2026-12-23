package com.habilidades.core;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class ProgressionConfig {
    public int maxLevel = 100;
    public int pointsPerLevel = 1;
    /** XP para pasar de nivel L: base + lineal*L + cuadratico*L*L */
    public double skillBase = 50, skillLinear = 10, skillQuadratic = 0.5;
    private final Map<Skill, Double> multiplier = new EnumMap<>(Skill.class);
    private final Map<Skill, Double> bonus = new EnumMap<>(Skill.class);
    private final Set<Skill> disabled = EnumSet.noneOf(Skill.class);

    public double multiplier(Skill s) { return multiplier.getOrDefault(s, 1.0); }
    public boolean enabled(Skill s) { return !disabled.contains(s); }
    public void setEnabled(Skill s, boolean on) { if (on) disabled.remove(s); else disabled.add(s); }

    public long skillXpToNext(int level) {
        return Math.max(1, Math.round(skillBase + skillLinear * level + skillQuadratic * level * level));
    }

    public float maxBonus(Skill s) { return bonus.getOrDefault(s, (double) s.defaultBonus).floatValue(); }
    public void setMaxBonus(Skill s, double value) { bonus.put(s, value); }

    /** Lee el archivo (si existe), corrige valores fuera de rango y lo reescribe completo. */
    public static ProgressionConfig load(Path file) throws IOException {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) { p.load(r); }
        }
        ProgressionConfig c = new ProgressionConfig();
        c.maxLevel = (int) num(p, "max_level", c.maxLevel, 1, 100);
        c.pointsPerLevel = (int) num(p, "points_per_general_level", c.pointsPerLevel, 0, 20);
        c.skillBase = num(p, "skill_curve_base", c.skillBase, 1, 1e6);
        c.skillLinear = num(p, "skill_curve_linear", c.skillLinear, 0, 1e5);
        c.skillQuadratic = num(p, "skill_curve_quadratic", c.skillQuadratic, 0, 1e4);
        for (Skill s : Skill.values()) {
            c.setMaxBonus(s, num(p, s.id() + ".max_bonus", s.defaultBonus, 0, s.defaultBonus * 3));
            c.multiplier.put(s, num(p, s.id() + ".xp_multiplier", 1, 0, 100));
            c.setEnabled(s, !"false".equalsIgnoreCase(p.getProperty(s.id() + ".enabled", "true").trim()));
        }

        Properties out = new Properties();
        out.setProperty("max_level", "" + c.maxLevel);
        out.setProperty("points_per_general_level", "" + c.pointsPerLevel);
        out.setProperty("skill_curve_base", "" + c.skillBase);
        out.setProperty("skill_curve_linear", "" + c.skillLinear);
        out.setProperty("skill_curve_quadratic", "" + c.skillQuadratic);
        for (Skill s : Skill.values()) {
            out.setProperty(s.id() + ".max_bonus", "" + c.maxBonus(s));
            out.setProperty(s.id() + ".xp_multiplier", "" + c.multiplier(s));
            out.setProperty(s.id() + ".enabled", "" + c.enabled(s));
        }
        if (file.getParent() != null) Files.createDirectories(file.getParent());
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) { out.store(w, "Habilidades RPG"); }
        return c;
    }

    private static double num(Properties p, String key, double def, double min, double max) {
        try {
            double v = Double.parseDouble(p.getProperty(key, "" + def).trim());
            return Double.isNaN(v) ? def : Math.max(min, Math.min(max, v));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
