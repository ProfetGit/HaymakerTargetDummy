package io.github.profetgit.whimsydummy.selftest;

/** Scene `hand`: one still of the dummy holding each kind of weapon. */
final class HandScene {
    private static final String[] ITEMS = {"iron_sword", "iron_axe", "iron_pickaxe", "iron_shovel", "iron_hoe", "mace",
        "trident", "iron_spear", "bow", "crossbow", "shield", "fishing_rod"};

    private HandScene() {}

    static void add(Script s) {
        Stage.open(s);
        Stage.camera(s, 0.9, 1.7, 3.0, 1.15);
        for (String item : ITEMS) {
            s.server(server -> Arena.cmd(server, "item replace entity @e[tag=wd_d,limit=1] weapon.mainhand with minecraft:" + item))
                .waitTicks(20);
            Stage.still(s, "hand_" + item);
        }
        Stage.close(s);
    }
}
