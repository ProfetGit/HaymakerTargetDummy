package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.entity.Dummy;
import io.github.profetgit.whimsydummy.net.HitPayload;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.phys.Vec3;

/** The streak above a dummy: total, damage per second, last hit and hit count of whoever hit it last. */
public final class Tally {
    private static final double QUIET = 4, LINGER = 2, FADE = 0.5;

    private static final class Streak {
        double total, length, quiet;
        float last;
        int hits;
    }

    private static final class Board {
        final Map<Integer, Streak> streaks = new HashMap<>();
        int latest;
    }

    private static final Map<Integer, Board> BOARDS = new HashMap<>();
    /** Self-test: the lines drawn last frame. */
    public static String lastDrawn;

    private Tally() {}

    static void add(HitPayload hit) {
        Board board = BOARDS.computeIfAbsent(hit.dummy(), id -> new Board());
        Streak s = board.streaks.get(hit.attacker());
        if (s == null || s.quiet >= QUIET) board.streaks.put(hit.attacker(), s = new Streak());
        else s.length += s.quiet;
        s.quiet = 0;
        s.total += hit.amount();
        s.last = hit.amount();
        s.hits++;
        board.latest = hit.attacker();
    }

    public static void reset(int dummy) {
        BOARDS.remove(dummy);
    }

    static void clear() {
        BOARDS.clear();
    }

    static void draw(HudPass pass) {
        lastDrawn = null;
        Minecraft mc = Minecraft.getInstance();
        BOARDS.values().forEach(board -> board.streaks.values().forEach(s -> s.quiet += pass.dt));
        BOARDS.values().removeIf(board -> board.streaks.get(board.latest).quiet > QUIET + LINGER);
        if (pass.hidden() || mc.level == null) return;
        BOARDS.forEach((id, board) -> {
            if (!(mc.level.getEntity(id) instanceof Dummy dummy) || !dummy.showsTally() || !mc.player.hasLineOfSight(dummy)) return;
            if (mc.gui.screen() instanceof DummyEditor) return;
            Streak s = board.streaks.get(board.latest);
            Vec3 above = dummy.position().add(0, 2.65, 0);
            double[] at = pass.project(above);
            if (at == null) return;
            double scale = Math.clamp(0.4 * at[2] / 8.0, 0.6, 1.5);
            double alpha = Math.clamp((QUIET + LINGER - s.quiet) / FADE, 0, 1);
            String top = I18n.get("whimsy_dummy.tally.damage", HitNumbers.format((float) s.total),
                HitNumbers.format((float) (s.total / Math.max(1, s.length))));
            String bottom = I18n.get("whimsy_dummy.tally.hits", HitNumbers.format(s.last), s.hits);
            if (board.streaks.size() > 1 && mc.level.getEntity(board.latest) != null) {
                bottom = mc.level.getEntity(board.latest).getName().getString() + ": " + bottom;
            }
            pass.digits(top, -1, at[0], at[1] - 11 * scale, scale, 0xFFE9B0, alpha);
            pass.digits(bottom, -1, at[0], at[1], scale, 0xD8D8D8, alpha);
            lastDrawn = top + " | " + bottom;
        });
    }
}
