package io.github.profetgit.whimsydummy.client.react;

import io.github.profetgit.whimsydummy.net.HitPayload;

/** The motion a particular weapon or kind of damage gets, whatever style the dummy is set to. */
enum Move {
    FIST(0.8), SWORD(1.2), AXE(1.1), MACE(1.4), SPEAR(1.0), PICKAXE(0.9), SHOVEL(1.1), HOE(1.2),
    LAUNCH(1.9), KNOCKOUT(2.2), ARROW(0.8), BLAST(1.6), FIRE(1.1), MAGIC(1.5), POISON(1.4);

    final double seconds;

    Move(double seconds) {
        this.seconds = seconds;
    }

    /** Null for a hit with nothing special about it. */
    static Move of(HitPayload hit) {
        if (hit.weapon() != HitPayload.Weapon.NONE) return valueOf(hit.weapon().name());
        return switch (hit.kind()) {
            case PROJECTILE -> ARROW;
            case EXPLOSION -> BLAST;
            case FIRE -> FIRE;
            case MAGIC -> MAGIC;
            case POISON -> POISON;
            default -> null;
        };
    }
}
