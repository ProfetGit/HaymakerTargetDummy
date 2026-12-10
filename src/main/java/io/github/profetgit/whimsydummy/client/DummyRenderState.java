package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.client.react.DummyPose;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import java.util.List;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public final class DummyRenderState extends LivingEntityRenderState {
    final DummyPose react = new DummyPose();
    boolean moving;
    float drop;
    /** Where the rope's swing stands: an angle in radians toward x and toward z. */
    float swingX, swingZ;
    String eyes = "cross";
    int grip;
    List<Reaction.Piece> chips = List.of();
    List<StuckArrow> arrows = List.of();
    final ItemStackRenderState hand = new ItemStackRenderState();
    /** How the item in its hand has to be held. */
    enum Held { TOOL, TURNED, SHIELD, BOW, CROSSBOW }

    Held kind = Held.TOOL;
}
