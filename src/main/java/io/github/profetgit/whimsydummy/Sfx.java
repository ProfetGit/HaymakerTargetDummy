package io.github.profetgit.whimsydummy;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** The block sounds borrowed from vanilla; 26.4 moved them into per-block sets. */
public final class Sfx {
    private Sfx() {}

    //? if >=26.4 {
    /*public static final SoundEvent GRASS_BREAK = SoundEvents.GRASS.breakSound().orElseThrow().value();
    public static final SoundEvent GRASS_PLACE = SoundEvents.GRASS.placeSound().orElseThrow().value();
    public static final SoundEvent GRASS_HIT = SoundEvents.GRASS.hitSound().orElseThrow().value();
    public static final SoundEvent WOOD_HIT = SoundEvents.WOOD.hitSound().orElseThrow().value();
    public static final SoundEvent WOOL_BREAK = SoundEvents.WOOL.breakSound().orElseThrow().value();
    public static final SoundEvent CHAIN_HIT = SoundEvents.CHAIN.hitSound().orElseThrow().value();
    public static final SoundEvent SLIME_BLOCK_HIT = SoundEvents.SLIME_BLOCK.hitSound().orElseThrow().value();
    *///?} else {
    public static final SoundEvent GRASS_BREAK = SoundEvents.GRASS_BREAK;
    public static final SoundEvent GRASS_PLACE = SoundEvents.GRASS_PLACE;
    public static final SoundEvent GRASS_HIT = SoundEvents.GRASS_HIT;
    public static final SoundEvent WOOD_HIT = SoundEvents.WOOD_HIT;
    public static final SoundEvent WOOL_BREAK = SoundEvents.WOOL_BREAK;
    public static final SoundEvent CHAIN_HIT = SoundEvents.CHAIN_HIT;
    public static final SoundEvent SLIME_BLOCK_HIT = SoundEvents.SLIME_BLOCK_HIT;
    //?}
}
