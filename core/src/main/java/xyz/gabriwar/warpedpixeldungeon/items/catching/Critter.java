/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Warped Pixel Dungeon
 * Copyright (C) 2026 Gabriel Duarte Guerra (gabriwar)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package xyz.gabriwar.warpedpixeldungeon.items.catching;

import xyz.gabriwar.warpedpixeldungeon.items.rarity.Rarity;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;

/**
 * The small critters the bug net takes (BugNet), each into its jar (CritterJar): the surface's
 * butterflies (their four colours, CritterSprite.Butterfly) and fireflies, and the dungeon's small
 * life (levels/ambience/DungeonLife: Fauna.Kind) that is small enough for a net - its moths (cream
 * by the torches, cinder in the halls, frost blue in the ice), the nest's flies, its beetles, roaches,
 * centipedes, silverfish, spiders and spiderlings, the sewers' snails, striders and frogs, the caves'
 * newts and the city's lizards. Never a bird, a hare, a mouse, a fish, a bat or a fire salamander.
 *
 * Each goes into one of three jars (the jar's picture), is one kind of bait (Bait), is netted at its
 * own chance (a snail never gets away, a lizard often does), and is worth a few coins. A glowing
 * one's jar glows in its colour. Saved by name: entries may be added, never renamed.
 */
public enum Critter {

	//                jar           bait        chance  value  glow
	CABBAGE_WHITE   ( Jar.WINGS,    Bait.FLY,   0.75f,  3,     0 ),
	BRIMSTONE       ( Jar.WINGS,    Bait.FLY,   0.75f,  3,     0 ),
	ORANGE_TIP      ( Jar.WINGS,    Bait.FLY,   0.75f,  3,     0 ),
	COMMON_BLUE     ( Jar.WINGS,    Bait.FLY,   0.75f,  3,     0 ),
	FIREFLY         ( Jar.WINGS,    Bait.GLOW,  0.65f,  4,     0xE8F060 ),
	MOTH            ( Jar.WINGS,    Bait.FLY,   0.80f,  2,     0 ),
	CINDER_MOTH     ( Jar.WINGS,    Bait.FLY,   0.80f,  3,     0 ),
	FROST_MOTH      ( Jar.WINGS,    Bait.FLY,   0.80f,  3,     0 ),
	FLY             ( Jar.WINGS,    Bait.FLY,   0.90f,  1,     0 ),
	BEETLE          ( Jar.CRAWLER,  Bait.GRUB,  0.85f,  2,     0 ),
	EMBER_BEETLE    ( Jar.CRAWLER,  Bait.GLOW,  0.80f,  4,     0xF08838 ),
	ROACH           ( Jar.CRAWLER,  Bait.GRUB,  0.60f,  1,     0 ),
	CENTIPEDE       ( Jar.CRAWLER,  Bait.GRUB,  0.70f,  2,     0 ),
	SILVERFISH      ( Jar.CRAWLER,  Bait.GRUB,  0.60f,  2,     0 ),
	SPIDER          ( Jar.CRAWLER,  Bait.GRUB,  0.80f,  2,     0 ),
	SPIDERLING      ( Jar.CRAWLER,  Bait.GRUB,  0.75f,  1,     0 ),
	SNAIL           ( Jar.CRAWLER,  Bait.GRUB,  1.00f,  2,     0 ),
	STRIDER         ( Jar.CRAWLER,  Bait.FLY,   0.60f,  2,     0 ),
	FROG            ( Jar.FROG,     Bait.LIVE,  0.60f,  3,     0 ),
	NEWT            ( Jar.FROG,     Bait.LIVE,  0.70f,  3,     0 ),
	LIZARD          ( Jar.FROG,     Bait.LIVE,  0.55f,  3,     0 ),

	//the rarer kinds (CritterVariants): one of the above caught in the right land, season or sky
	//turns out to be one of these. base, rarity, then as above
	MONARCH         ( CABBAGE_WHITE, Rarity.UNCOMMON,  Bait.FLY,  0.70f,  8,  0 ),
	SWALLOWTAIL     ( CABBAGE_WHITE, Rarity.UNCOMMON,  Bait.FLY,  0.70f,  8,  0 ),
	SAND_SKIPPER    ( CABBAGE_WHITE, Rarity.UNCOMMON,  Bait.FLY,  0.70f,  8,  0 ),
	MARSH_FRITILLARY( CABBAGE_WHITE, Rarity.RARE,      Bait.FLY,  0.65f, 18,  0 ),
	SNOW_APOLLO     ( CABBAGE_WHITE, Rarity.RARE,      Bait.FLY,  0.65f, 18,  0 ),
	PURPLE_EMPEROR  ( CABBAGE_WHITE, Rarity.RARE,      Bait.FLY,  0.60f, 22,  0 ),
	GHOSTWING       ( CABBAGE_WHITE, Rarity.LEGENDARY, Bait.GLOW, 0.50f, 60,  0xC8E8FF ),
	SUNDROP         ( CABBAGE_WHITE, Rarity.EXOTIC,    Bait.GLOW, 0.50f, 150, 0xFFD040 ),
	DRAGONFLY       ( FLY,           Rarity.UNCOMMON,  Bait.FLY,  0.60f,  7,  0 ),
	LUNA_MOTH       ( MOTH,          Rarity.RARE,      Bait.FLY,  0.70f, 18,  0xB8F0C0 ),
	DEATHS_HEAD     ( MOTH,          Rarity.RARE,      Bait.FLY,  0.70f, 20,  0 ),
	LANTERN_FLY     ( FIREFLY,       Rarity.RARE,      Bait.GLOW, 0.60f, 20,  0xFFF0A0 ),
	WISP            ( FIREFLY,       Rarity.LEGENDARY, Bait.GLOW, 0.50f, 65,  0x80FFE0 ),
	BLOOD_SPARK     ( FIREFLY,       Rarity.EXOTIC,    Bait.GLOW, 0.50f, 160, 0xFF3030 ),
	STAG_BEETLE     ( BEETLE,        Rarity.UNCOMMON,  Bait.GRUB, 0.80f,  7,  0 ),
	JEWEL_SCARAB    ( BEETLE,        Rarity.RARE,      Bait.GRUB, 0.75f, 25,  0 ),
	GOLD_SCARAB     ( BEETLE,        Rarity.LEGENDARY, Bait.GRUB, 0.60f, 90,  0xFFD860 ),
	MAGMA_SCARAB    ( EMBER_BEETLE,  Rarity.RARE,      Bait.GLOW, 0.70f, 24,  0xFF5020 ),
	ORB_WEAVER      ( SPIDER,        Rarity.UNCOMMON,  Bait.GRUB, 0.75f,  7,  0 ),
	PEARL_SNAIL     ( SNAIL,         Rarity.RARE,      Bait.GRUB, 1.00f, 22,  0 ),
	TREE_FROG       ( FROG,          Rarity.UNCOMMON,  Bait.LIVE, 0.55f,  9,  0 ),
	GOLDEN_FROG     ( FROG,          Rarity.LEGENDARY, Bait.LIVE, 0.45f, 80,  0xFFD860 ),
	FIRE_NEWT       ( NEWT,          Rarity.RARE,      Bait.LIVE, 0.60f, 24,  0xFF7030 ),
	HORNED_LIZARD   ( LIZARD,        Rarity.UNCOMMON,  Bait.LIVE, 0.50f,  9,  0 );

	/** The jar a critter is kept in: what its item looks like. */
	public enum Jar { WINGS, CRAWLER, FROG }

	public final Jar jar;
	public final Bait bait;
	/** The share of swings at it that net it, before the stretch of land grows wary (CritterCatch.thinned). */
	public final float chance;
	/** A jar of it is worth this many coins. */
	public final int value;
	/** Its glow (0xRRGGBB), 0 for none. */
	public final int glow;

	/** How rare it is, on the gear's own tiers: a rarer one on the hook draws a finer fish
	 *  (FishingRules.baitLuck). */
	public final Rarity rarity;
	/** The common kind a rarer one is found as (CritterVariants), null for a common kind. */
	public final Critter base;

	Critter( Jar jar, Bait bait, float chance, int value, int glow ){
		this.rarity = Rarity.COMMON;
		this.base = null;
		this.jar = jar;
		this.bait = bait;
		this.chance = chance;
		this.value = value;
		this.glow = glow;
	}

	Critter( Critter base, Rarity rarity, Bait bait, float chance, int value, int glow ){
		this.rarity = rarity;
		this.base = base;
		this.jar = base.jar;
		this.bait = bait;
		this.chance = chance;
		this.value = value;
		this.glow = glow;
	}

	/** Does it live through a volcano's lava on a hook? The ember beetle and its kin, the fire newt. */
	public boolean heatproof(){
		return this == EMBER_BEETLE || this == MAGMA_SCARAB || this == FIRE_NEWT || this == BLOOD_SPARK;
	}

	/** Its jar's picture. */
	public int image(){
		switch (jar){
			case CRAWLER: return ItemSpriteSheet.JAR_CRAWLER;
			case FROG:    return ItemSpriteSheet.JAR_FROG;
			default:      return ItemSpriteSheet.JAR_WINGS;
		}
	}

	//the butterflies by their colour's place in CritterSprite.Butterfly's: cabbage white,
	//brimstone, orange tip, common blue
	private static final Critter[] BUTTERFLIES = { CABBAGE_WHITE, BRIMSTONE, ORANGE_TIP, COMMON_BLUE };

	/** A butterfly by its colour (CritterSprite.Butterfly.colour()). */
	public static Critter butterfly( int colour ){
		return BUTTERFLIES[Math.max( 0, Math.min( BUTTERFLIES.length - 1, colour ) )];
	}

	/** The colour a butterfly of this kind is drawn in (CritterSprite.Butterfly.COLOURS), -1 for none. */
	public int butterflyColour(){
		for (int i = 0; i < BUTTERFLIES.length; i++) if (BUTTERFLIES[i] == this) return i;
		//a rarer butterfly is drawn as the kind it was found as
		if (base != null && jar == Jar.WINGS) return base.butterflyColour();
		return -1;
	}

	/** A name stored in a save, or the plainest critter when it is no longer known. */
	public static Critter named( String name ){
		if (name != null){
			for (Critter c : values()) if (c.name().equals( name )) return c;
		}
		return BEETLE;
	}
}
