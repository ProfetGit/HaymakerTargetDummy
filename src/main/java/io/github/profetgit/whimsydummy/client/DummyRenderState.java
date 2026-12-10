package io.github.profetgit.whimsydummy.client;

import io.github.profetgit.whimsydummy.client.react.DummyPose;
import io.github.profetgit.whimsydummy.client.react.Reaction;
import io.github.profetgit.whimsydummy.entity.StuckArrow;
import java.util.List;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public final class DummyRenderState extends LivingEntityRenderState {
    final DummyPose react = new DummyPose();
    boolean moving;
    List<Reaction.Piece> chips = List.of();
    List<StuckArrow> arrows = List.of();
}
