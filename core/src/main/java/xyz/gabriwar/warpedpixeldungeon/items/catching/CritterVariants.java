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

import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldModel;

/**
 * The rarer critters (Critter's second half): what a netted one turns out to be. The net swings at
 * the common kinds the game draws - a butterfly, a beetle, a firefly, a frog; in the right land, at
 * the right season or under the right sky, the one in the net is now and then a rarer kin of it,
 * worth more to a trader and better on a hook (a rarer bait draws a finer fish). Pure: the kind
 * netted, where and when, and one roll in [0, 1).
 *
 *   any butterfly   monarch (meadows and plains, summer and autumn), swallowtail (forests, spring
 *                   and summer), sand skipper (deserts and beaches), marsh fritillary (swamps), snow
 *                   apollo (the cold lands and the heights), purple emperor (anywhere, seldom),
 *                   ghostwing (anywhere, very seldom), sundrop (at dawn, hardly ever)
 *   fly             dragonfly (swamps, rivers and shores)
 *   moth            luna moth (a full moon), death's-head (the deep floors, 16 and below)
 *   firefly         lantern fly (a full moon), wisp (swamps), blood spark (a blood moon)
 *   beetle          stag beetle, jewel scarab, gold scarab
 *   ember beetle    magma scarab (the deep floors, 21 and below)
 *   spider          orb weaver
 *   snail           pearl snail
 *   frog            tree frog (forests and swamps), golden frog
 *   newt            fire newt (the hot floors, 21 and below)
 *   lizard          horned lizard (deserts)
 */
public final class CritterVariants {

	private CritterVariants(){}

	/** Where and when a net came down. */
	public static final class Scene {
		/** The surface's biome there, null off the surface (the dungeon, the caves, the peaks). */
		public final WorldModel.Biome biome;
		/** The dungeon floor, 0 on the world's slices. */
		public final int depth;
		public final DayNightCycle.Phase phase;
		public final GameCalendar.Season season;
		public final boolean fullMoon, bloodMoon;

		public Scene( WorldModel.Biome biome, int depth, DayNightCycle.Phase phase, GameCalendar.Season season,
				boolean fullMoon, boolean bloodMoon ){
			this.biome = biome;
			this.depth = depth;
			this.phase = phase;
			this.season = season;
			this.fullMoon = fullMoon;
			this.bloodMoon = bloodMoon;
		}
	}

	//a variant's chance where its land, season and sky are right
	private static final float UNCOMMON = 0.12f, RARE = 0.06f, SELDOM = 0.03f, LEGENDARY = 0.008f, OMEN = 0.4f;

	/** What a netted critter of a common kind turns out to be: itself, or a rarer kin. */
	public static Critter of( Critter netted, Scene at, float roll ){
		Critter base = netted.base != null ? netted.base : netted;
		//the four butterflies share their rarer kin
		if (base == Critter.BRIMSTONE || base == Critter.ORANGE_TIP || base == Critter.COMMON_BLUE) base = Critter.CABBAGE_WHITE;
		float edge = 0f;
		for (Critter c : Critter.values()){
			if (c.base != base) continue;
			edge += chance( c, at );
			if (roll < edge) return c;
		}
		return netted;
	}

	/** The chance a netted one of its base is this rarer kind there and then (0: never). */
	public static float chance( Critter c, Scene at ){
		WorldModel.Biome b = at.biome;
		GameCalendar.Season s = at.season;
		switch (c){
			case MONARCH:
				return (b == WorldModel.Biome.MEADOW || b == WorldModel.Biome.PLAINS)
						&& (s == GameCalendar.Season.SUMMER || s == GameCalendar.Season.AUTUMN) ? UNCOMMON : 0f;
			case SWALLOWTAIL:
				return b == WorldModel.Biome.FOREST
						&& (s == GameCalendar.Season.SPRING || s == GameCalendar.Season.SUMMER) ? UNCOMMON : 0f;
			case SAND_SKIPPER:
				return b == WorldModel.Biome.DESERT || b == WorldModel.Biome.BEACH ? UNCOMMON : 0f;
			case MARSH_FRITILLARY:
				return b == WorldModel.Biome.SWAMP ? RARE : 0f;
			case SNOW_APOLLO:
				return b == WorldModel.Biome.TUNDRA || b == WorldModel.Biome.SNOWFIELD
						|| b == WorldModel.Biome.FOOTHILLS || b == WorldModel.Biome.MOUNTAIN ? RARE : 0f;
			case PURPLE_EMPEROR:
				return SELDOM;
			case GHOSTWING:
				return LEGENDARY;
			case SUNDROP:
				return at.phase == DayNightCycle.Phase.DAWN ? LEGENDARY / 2f : 0f;
			case DRAGONFLY:
				return b == WorldModel.Biome.SWAMP || b == WorldModel.Biome.RIVER || b == WorldModel.Biome.BEACH ? UNCOMMON * 2 : 0f;
			case LUNA_MOTH:
				return at.fullMoon ? UNCOMMON : SELDOM / 3f;
			case DEATHS_HEAD:
				return at.depth >= 16 ? RARE : 0f;
			case LANTERN_FLY:
				return at.fullMoon ? UNCOMMON * 2 : 0f;
			case WISP:
				return b == WorldModel.Biome.SWAMP ? SELDOM : LEGENDARY / 2f;
			case BLOOD_SPARK:
				return at.bloodMoon ? OMEN : 0f;
			case STAG_BEETLE:
				return UNCOMMON;
			case JEWEL_SCARAB:
				return SELDOM;
			case GOLD_SCARAB:
				return LEGENDARY;
			case MAGMA_SCARAB:
				return at.depth >= 21 ? UNCOMMON : 0f;
			case ORB_WEAVER:
				return UNCOMMON;
			case PEARL_SNAIL:
				return SELDOM;
			case TREE_FROG:
				return b == WorldModel.Biome.FOREST || b == WorldModel.Biome.SWAMP || at.depth > 0 ? UNCOMMON : 0f;
			case GOLDEN_FROG:
				return LEGENDARY;
			case FIRE_NEWT:
				return at.depth >= 21 ? UNCOMMON : 0f;
			case HORNED_LIZARD:
				return b == WorldModel.Biome.DESERT || at.depth > 0 ? UNCOMMON : 0f;
			default:
				return 0f;
		}
	}
}
