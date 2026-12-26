package dev.vantix;

import java.util.ArrayList;
import java.util.List;

public enum Module {
    KILL_AURA("KillAura", Category.COMBAT, false),
    ESP("ESP", Category.VISUALS, true),
    GLOW("GlowESP", Category.VISUALS, true),
    NAMETAGS("NameTags", Category.VISUALS, true),
    TRACERS("Tracers", Category.VISUALS, false),
    ITEM_ESP("ItemESP", Category.VISUALS, false),
    FULLBRIGHT("FullBright", Category.VISUALS, false),
    CROSSHAIR("Crosshair", Category.VISUALS, false),
    WATERMARK("Watermark", Category.HUD, true),
    ARRAY_LIST("ArrayList", Category.HUD, true),
    INFO("Info", Category.HUD, true),
    RADAR("Radar", Category.HUD, true),
    TARGET_HUD("TargetHUD", Category.HUD, true);

    public enum Category { COMBAT, VISUALS, HUD }

    public static final class Setting {
        public final String name;
        public final double min;
        public final double max;
        public final double step;
        private double value;

        Setting(String name, double min, double max, double step, double value) {
            this.name = name;
            this.min = min;
            this.max = max;
            this.step = step;
            this.value = value;
        }

        public double get() {
            return value;
        }

        public void set(double next) {
            if (!Double.isFinite(next)) return;
            double snapped = Math.round(next / step) * step;
            value = Math.max(min, Math.min(max, snapped));
        }
    }

    public final String title;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public boolean enabled;

    Module(String title, Category category, boolean enabled) {
        this.title = title;
        this.category = category;
        this.enabled = enabled;
    }

    static {
        KILL_AURA.settings.add(new Setting("Range", 2.0, 3.0, 0.1, 3.0));
        KILL_AURA.settings.add(new Setting("FOV", 30, 360, 5, 120));
        KILL_AURA.settings.add(new Setting("Turn deg/tick", 5, 90, 1, 30));
        KILL_AURA.settings.add(new Setting("Passive mobs", 0, 1, 1, 0));
        ESP.settings.add(new Setting("Distance", 16, 128, 8, 64));
        RADAR.settings.add(new Setting("Range", 16, 96, 8, 48));
    }
}
