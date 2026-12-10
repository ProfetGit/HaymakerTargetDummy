package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.profetsettings.Ctx;
import io.github.profetgit.profetsettings.Gfx;
import io.github.profetgit.profetsettings.ModDef;
import io.github.profetgit.profetsettings.Preview;
import io.github.profetgit.profetsettings.ProfetSettings;
import io.github.profetgit.profetsettings.Setting;
import io.github.profetgit.whimsydummy.Config;
import io.github.profetgit.whimsydummy.Tune;
import io.github.profetgit.whimsydummy.WhimsyDummy;
import net.minecraft.client.resources.language.I18n;

/** This mod's page on the shared Profet Settings screen. */
public final class DummySettings {
    private DummySettings() {}

    public static ModDef create() {
        ModDef m = new ModDef(WhimsyDummy.ID, "Haymaker Target Dummy", "Haymaker", ProfetSettings.modVersion(WhimsyDummy.ID), t("tagline"),
            WhimsyDummy.ID + ":icon.png");
        m.onChange = Config::save;
        m.group(t("group.look"),
            Setting.choice("eyes", t("setting.eyes"), t("setting.eyes.desc"),
                Config.EYES.stream().map(e -> t("eyes." + e)).toArray(String[]::new),
                () -> Config.EYES.indexOf(Config.get().eyes),
                i -> Config.get().eyes = Config.EYES.get(i), 0).preview("face"),
            Setting.choice("reaction", t("setting.reaction"), t("setting.reaction.desc"),
                Config.REACTIONS.stream().map(r -> t("reaction." + r)).toArray(String[]::new),
                () -> Config.REACTIONS.indexOf(Config.get().reaction),
                i -> Config.get().reaction = Config.REACTIONS.get(i), 2).preview("face"),
            Setting.range("numberSize", t("setting.numberSize"), t("setting.numberSize.desc"), 50, 200,
                () -> (int) Math.round(Tune.get(Tune.NUM_SIZE) * 100),
                v -> Config.get().tune.put(Tune.NUM_SIZE, v / 100.0), 100).format(v -> v + "%"));
        m.scene("face", d -> new Face());
        m.preset(t("preset.default"));
        return m;
    }

    private static String t(String key) {
        return I18n.get("whimsy_dummy." + key);
    }

    /** The front of the dummy's head with the chosen eyes. */
    private static final class Face extends Preview {
        @Override
        public void render(Gfx g, Ctx c, int x, int y, int w, int h) {
            int scale = Math.max(1, Math.min(w / 12, h / 10));
            g.blit(DummyRenderer.texture(), x + (w - 10 * scale) / 2, y + (h - 8 * scale) / 2, 180, 10,
                10 * scale, 8 * scale, 10, 8, 256, 128, 0xFFFFFFFF);
        }
    }
}
