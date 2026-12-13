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
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Rarity;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.VillageRoutine;
import com.watabou.utils.Random;

/**
 * The rules of fishing (FishingRod, FishingLine), pure so the tests pin them:
 *
 * - how readily a fish takes a hook (weight): where it lives, times the bait, the hour, the season and
 *   the weather it likes (FishSpecies' tables). In a cave's pool only the water and the bait count;
 * - what comes up (roll): now and then not a fish at all - an old boot, anywhere but the caves; a
 *   bottle with a message in it, mostly out of the sea and the rivers; a sodden purse - else a fish
 *   drawn by weight;
 * - how long the line waits for a bite (waitTurns): four to eight turns over the square root of how
 *   keen the fish here are now (the weights summed, over KEEN), never under WAIT_FLOOR nor over
 *   WAIT_CAP. A good bait at a good hour bites in two or three turns, the wrong one in a storm takes
 *   the most;
 * - how long a bite holds (BITE_TURNS): reel in within it or the fish is gone with the bait.
 */
public final class FishingRules {

	private FishingRules(){}

	/** What comes up instead of a fish. */
	public enum Junk { BOOT, BOTTLE, PURSE, OBSIDIAN }

	/** How far a line is cast (cells, any way); a hole in the ice is cut beside the hero. */
	public static final int CAST_RANGE = 4, ICE_RANGE = 1;
	/** Turns a bite holds on. */
	public static final int BITE_TURNS = 3;
	/** The wait's spread before the fish's keenness, and its bounds. */
	public static final int WAIT_MIN = 4, WAIT_MAX = 8, WAIT_FLOOR = 2, WAIT_CAP = 18;
	/** The summed weights that make an ordinary wait. */
	public static final float KEEN = 25f;

	/**
	 * The sky and the land a line is out under, beyond the hour, the season and the weather: a full
	 * moon, Tideday, a blood moon, the air's temperature over the water and the hero's luck with the
	 * grade (his bait's rarity, his rank, his line). PLAIN is none of them.
	 */
	public static final class Sky {
		public final boolean fullMoon, tideday, bloodMoon;
		/** The air over the water, degrees. */
		public final float temp;

		public Sky( boolean fullMoon, boolean tideday, boolean bloodMoon, float temp ){
			this.fullMoon = fullMoon;
			this.tideday = tideday;
			this.bloodMoon = bloodMoon;
			this.temp = temp;
		}

		public static final Sky PLAIN = new Sky( false, false, false, 15f );
	}

	/** A full moon's nights: every fish of the open waters keener by this. */
	public static final float FULL_MOON = 1.3f;
	/** Tideday: the sea's fish keener by this. */
	public static final float TIDEDAY = 1.5f;
	/** A blood moon: the lava's fish keener by this, its legend by BLOOD_LEGEND. */
	public static final float BLOOD_MOON = 1.5f, BLOOD_LEGEND = 8f;
	/** Open water under air hotter than HOT or colder than COLD: its fish sluggish by this. The ice,
	 *  the caves, the oases and the lava do not mind. */
	public static final float HOT = 32f, COLD = -8f, SLUGGISH = 0.7f;

	/** How readily a fish takes this bait in these waters at this hour, season and weather (0: never). */
	public static float weight( FishSpecies f, FishingWaters.Kind water, Bait bait,
			DayNightCycle.Phase phase, GameCalendar.Season season, VillageRoutine.Weather sky ){
		return weight( f, water, bait, phase, season, sky, Sky.PLAIN );
	}

	/** The same under a sky of its own (Sky). */
	public static float weight( FishSpecies f, FishingWaters.Kind water, Bait bait,
			DayNightCycle.Phase phase, GameCalendar.Season season, VillageRoutine.Weather sky, Sky more ){
		if (!f.livesIn( water )) return 0f;
		float w = f.waters[water.ordinal()] * f.baits[bait.ordinal()];
		boolean cave = water == FishingWaters.Kind.CAVE, lava = water == FishingWaters.Kind.LAVA;
		//down in the rock there is no hour, no season and no weather; the lava knows the hour alone
		if (lava){
			w *= f.hours[phase.ordinal()];
			if (more.bloodMoon) w *= f.legend == FishSpecies.Legend.BLOOD_MOON ? BLOOD_LEGEND : BLOOD_MOON;
		} else if (!cave){
			w *= f.hours[phase.ordinal()] * f.seasons[season.ordinal()] * f.skies[sky.ordinal()];
			if (more.fullMoon && phase == DayNightCycle.Phase.NIGHT) w *= FULL_MOON;
			if (more.tideday && water == FishingWaters.Kind.SEA) w *= TIDEDAY;
			if (water != FishingWaters.Kind.ICE && water != FishingWaters.Kind.OASIS
					&& (more.temp > HOT || more.temp < COLD)) w *= SLUGGISH;
		}
		//a legend's own sky, or nothing
		if (f.legend == FishSpecies.Legend.FULL_MOON && !more.fullMoon) return 0f;
		if (f.legend == FishSpecies.Legend.TIDEDAY && !more.tideday) return 0f;
		return w;
	}

	// ------------------------------------------------------------------ grades and lengths

	//how often a catch is of each grade before any luck: common, uncommon, rare, legendary, exotic
	private static final float[] GRADE_ODDS = { 60f, 28f, 10f, 1.7f, 0.3f };

	/** A grade multiplies a fish's worth by this, and what it feeds by FEEDS. */
	public static final float[] WORTH = { 1f, 1.5f, 2.5f, 5f, 10f }, FEEDS = { 1f, 1.1f, 1.25f, 1.5f, 2f };
	/** ...and landing it teaches the angler this much per size step (small 1, medium 2, large 3). */
	public static final int[] XP = { 1, 2, 3, 5, 8 };

	/** The experience landing this fish gives: 1 for a common small fish, 24 for an exotic large one. */
	public static int xp( FishSpecies fish, Rarity grade ){
		return fish.size.fight * XP[grade.ordinal()];
	}

	//the share of its species' range a grade's length is drawn from
	private static final float[][] LENGTHS = { { 0f, 0.45f }, { 0.35f, 0.65f }, { 0.55f, 0.82f }, { 0.75f, 0.95f }, { 0.92f, 1f } };

	/**
	 * The grade of a catch, on the gear's own tiers (Rarity), from a roll in [0, 1) and the angler's
	 * luck (1 is none): each tier above common is luck times likelier than the one below made it. A
	 * legend is never less than legendary.
	 */
	public static Rarity grade( FishSpecies f, float luck, float roll ){
		Rarity[] all = Rarity.values();
		float[] odds = new float[all.length];
		float sum = 0f, l = 1f;
		for (int i = 0; i < all.length; i++){
			odds[i] = f.legend() && i < Rarity.LEGENDARY.ordinal() ? 0f : GRADE_ODDS[i] * l;
			sum += odds[i];
			l *= Math.max( 0.1f, luck );
		}
		float at = roll * sum;
		for (int i = 0; i < all.length; i++){
			if (odds[i] <= 0f) continue;
			at -= odds[i];
			if (at < 0f) return all[i];
		}
		return f.legend() ? Rarity.LEGENDARY : Rarity.COMMON;
	}

	/** The length of a catch of this grade, cm, from a roll in [0, 1): inside the grade's share of
	 *  the species' range. */
	public static int length( FishSpecies f, Rarity grade, float roll ){
		float[] band = LENGTHS[grade.ordinal()];
		float t = band[0] + roll * (band[1] - band[0]);
		return Math.round( f.minLength + t * (f.maxLength - f.minLength) );
	}

	/** The luck a bait's rarity brings the grade: a rarer critter draws a finer fish. */
	public static float baitLuck( Rarity bait ){
		switch (bait){
			case UNCOMMON:  return 1.15f;
			case RARE:      return 1.3f;
			case LEGENDARY: return 1.6f;
			case EXOTIC:    return 2f;
			default:        return 1f;
		}
	}

	// ------------------------------------------------------------------ the angler's rank

	/** The fish landed that make each rank: novice, angler, fisher, old hand, master. */
	public static final int[] RANKS = { 0, 5, 20, 50, 100 };

	/** The rank of an angler who has landed this many fish, 0 to 4. */
	public static int rank( int landed ){
		int r = 0;
		for (int i = 1; i < RANKS.length; i++) if (landed >= RANKS[i]) r = i;
		return r;
	}

	/** A rank's luck with the grade, the share it takes off the wait and the turns it adds to a bite. */
	public static float rankLuck( int rank ){
		return 1f + 0.08f * rank;
	}

	public static float rankWait( int rank ){
		return 1f - 0.07f * rank;
	}

	public static int rankBite( int rank ){
		return rank >= 2 ? 1 : 0;
	}

	// ------------------------------------------------------------------ the fight

	/** How many times a hooked fish must be reeled in: its size's, one more for a legendary or exotic
	 *  one, one more again for a legend. */
	public static int fight( FishSpecies f, Rarity grade ){
		return f.size.fight + (grade.ordinal() >= Rarity.LEGENDARY.ordinal() ? 1 : 0) + (f.legend() ? 1 : 0);
	}

	/** The turns a fish with this many reels in it holds on. */
	public static int holdTurns( int fight, int rank ){
		return BITE_TURNS + 3 * (fight - 1) + rankBite( rank );
	}

	/** The pulls against a running fish a line stands before it parts: a rope's, a chain's. */
	public static final int STRAIN_ROPE = 1, STRAIN_CHAIN = 2;

	/** The wind (m/s) from which a cast falls a cell short. */
	public static final float CAST_WIND = 10f;

	/** How far a line is cast in this wind. */
	public static int castRange( float wind ){
		return wind >= CAST_WIND ? CAST_RANGE - 1 : CAST_RANGE;
	}

	/** Every fish's weight, in FishSpecies' order. */
	public static float[] weights( FishingWaters.Kind water, Bait bait,
			DayNightCycle.Phase phase, GameCalendar.Season season, VillageRoutine.Weather sky ){
		return weights( water, bait, phase, season, sky, Sky.PLAIN );
	}

	public static float[] weights( FishingWaters.Kind water, Bait bait,
			DayNightCycle.Phase phase, GameCalendar.Season season, VillageRoutine.Weather sky, Sky more ){
		FishSpecies[] all = FishSpecies.values();
		float[] out = new float[all.length];
		for (int i = 0; i < all.length; i++) out[i] = weight( all[i], water, bait, phase, season, sky, more );
		return out;
	}

	/** How keen the fish here are now: their weights summed. */
	public static float keenness( FishingWaters.Kind water, Bait bait,
			DayNightCycle.Phase phase, GameCalendar.Season season, VillageRoutine.Weather sky ){
		return keenness( water, bait, phase, season, sky, Sky.PLAIN );
	}

	public static float keenness( FishingWaters.Kind water, Bait bait,
			DayNightCycle.Phase phase, GameCalendar.Season season, VillageRoutine.Weather sky, Sky more ){
		float sum = 0f;
		for (float w : weights( water, bait, phase, season, sky, more )) sum += w;
		return sum;
	}

	/** The chance a catch is this piece of junk instead of a fish. */
	public static float junkChance( Junk junk, FishingWaters.Kind water ){
		//nothing but its own glass comes up out of the lava
		if (water == FishingWaters.Kind.LAVA) return junk == Junk.OBSIDIAN ? 0.12f : 0f;
		switch (junk){
			case BOOT:
				//nobody loses a boot down in the rock
				return water == FishingWaters.Kind.CAVE ? 0f : water == FishingWaters.Kind.ICE ? 0.015f : 0.03f;
			case BOTTLE:
				return water == FishingWaters.Kind.SEA ? 0.025f
						: water == FishingWaters.Kind.RIVER ? 0.01f
						: water == FishingWaters.Kind.LAKE ? 0.008f : 0f;
			case PURSE:
				return water == FishingWaters.Kind.CAVE ? 0.004f : 0.008f;
			default:
				return 0f;
		}
	}

	/**
	 * The turns until a bite for the fish's keenness here (keenness) and a roll in [0, 1): four to
	 * eight turns over the square root of keenness / KEEN, between WAIT_FLOOR and WAIT_CAP.
	 */
	public static int waitTurns( float keenness, float roll ){
		float base = WAIT_MIN + roll * (WAIT_MAX - WAIT_MIN + 1);
		float k = Math.max( 0.01f, keenness / KEEN );
		int turns = Math.round( (float)Math.floor( base ) / (float)Math.sqrt( k ) );
		return Math.max( WAIT_FLOOR, Math.min( WAIT_CAP, turns ) );
	}

	/** What a bite brings up: a fish or a piece of junk. */
	public static final class Catch {
		public final FishSpecies fish;
		public final Junk junk;

		private Catch( FishSpecies fish, Junk junk ){
			this.fish = fish;
			this.junk = junk;
		}

		public static Catch of( FishSpecies fish ){
			return new Catch( fish, null );
		}

		public static Catch of( Junk junk ){
			return new Catch( null, junk );
		}
	}

	/**
	 * What comes up, from two rolls in [0, 1): the first against the junk's chances (boot, bottle,
	 * purse, obsidian in turn), the second among the fish by weight. Null only where nothing lives at
	 * all.
	 */
	public static Catch pick( FishingWaters.Kind water, Bait bait, DayNightCycle.Phase phase,
			GameCalendar.Season season, VillageRoutine.Weather sky, float junkRoll, float fishRoll ){
		return pick( water, bait, phase, season, sky, Sky.PLAIN, junkRoll, fishRoll );
	}

	public static Catch pick( FishingWaters.Kind water, Bait bait, DayNightCycle.Phase phase,
			GameCalendar.Season season, VillageRoutine.Weather sky, Sky more, float junkRoll, float fishRoll ){
		float edge = 0f;
		for (Junk j : Junk.values()){
			edge += junkChance( j, water );
			if (junkRoll < edge) return Catch.of( j );
		}
		float[] w = weights( water, bait, phase, season, sky, more );
		float sum = 0f;
		for (float x : w) sum += x;
		if (sum <= 0f) return null;
		float at = fishRoll * sum;
		FishSpecies[] all = FishSpecies.values();
		for (int i = 0; i < all.length; i++){
			if (w[i] <= 0f) continue;
			at -= w[i];
			if (at < 0f) return Catch.of( all[i] );
		}
		//the roll's rounding at the very top: the last that lives here
		for (int i = all.length - 1; i >= 0; i--) if (w[i] > 0f) return Catch.of( all[i] );
		return null;
	}

	/** What comes up, on the game's own dice. */
	public static Catch roll( FishingWaters.Kind water, Bait bait, DayNightCycle.Phase phase,
			GameCalendar.Season season, VillageRoutine.Weather sky ){
		return roll( water, bait, phase, season, sky, Sky.PLAIN );
	}

	public static Catch roll( FishingWaters.Kind water, Bait bait, DayNightCycle.Phase phase,
			GameCalendar.Season season, VillageRoutine.Weather sky, Sky more ){
		return pick( water, bait, phase, season, sky, more, Random.Float(), Random.Float() );
	}
}
