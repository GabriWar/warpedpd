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

import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hunger;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;

/**
 * The fish a rod brings up (FishingRod, CaughtFish), and how readily each takes a hook: in which
 * waters it lives (FishingWaters.Kind), which bait it takes best (Bait), at which hour, in which
 * season and in which weather it bites. FishingRules multiplies them into a weight, and the fish on
 * the hook is drawn by weight. In the caves' pools there is no hour, no season and no weather: there
 * only the water and the bait count; in a volcano's lava the hour alone is added.
 *
 * Every fish has a length it runs between (cm: the catch's own length is drawn inside it by its
 * grade, FishingRules.length), a size (how much it feeds and how hard it fights), and what eating it
 * cooked does besides feeding (Perk).
 *
 * The waters' own:
 *   rivers     brook trout, salmon (the autumn run), eel (by night, in rain and storms)
 *   lakes      perch, pike, carp, now and then a catfish or a burbot
 *   the sea    mackerel, cod (winter), tuna (big, on live bait, in summer)
 *   swamps     catfish, bowfin, eel, pike
 *   the ice    arctic char, burbot (by night), perch, cod
 *   caves      cave fish
 *   tarns      brook trout, arctic char
 *   oases      desert pupfish, carp
 *   lava       cinderfin, glassback, magma eel: only a bait the heat does not burn reaches them
 *
 * The legends (legend): one of a kind to a water, rare at the best of times and biting only under
 * their own sky - the stormback sturgeon of lakes and rivers in rain and storms, the moon koi of
 * still water on a full moon's night, the tide king of the sea on Tideday, the pale elder of the
 * caves, the phoenix koi of the lava by night (far likelier under a blood moon). They are never
 * less than legendary in grade.
 *
 * Saved by name: entries may be added, never renamed.
 */
public enum FishSpecies {

	//       image, value, size, cm from..to, perk
	//       RIVER LAKE SEA SWAMP ICE CAVE TARN OASIS LAVA
	//       WORM GRUB FLY LIVE GLOW MAGMA
	//       DAWN DAY DUSK NIGHT
	//       SPRING SUMMER AUTUMN WINTER
	//       FAIR RAIN SNOW STORM
	TROUT   ( ItemSpriteSheet.FISH_TROUT,     10, Size.MEDIUM, 20, 55, Perk.HASTE,
			w( 10, 2, 0, 0, 0, 0, 10, 0, 0 ),
			w( 1, 1.5f, 3, 0.5f, 0.5f, 0.2f ),
			w( 2, 1, 2, 0.3f ),
			w( 1.5f, 0.8f, 1.3f, 0.6f ),
			w( 1, 1.5f, 0.8f, 0.5f ) ),
	PERCH   ( ItemSpriteSheet.FISH_PERCH,      6, Size.SMALL, 12, 40, Perk.NONE,
			w( 6, 10, 0, 3, 3, 0, 0, 4, 0 ),
			w( 2.5f, 2, 1, 0.7f, 0.5f, 0.2f ),
			w( 1, 1.5f, 1, 0.3f ),
			w( 1, 1.5f, 1, 0.7f ),
			w( 1.2f, 1, 0.8f, 0.5f ) ),
	PIKE    ( ItemSpriteSheet.FISH_PIKE,      18, Size.LARGE, 45, 130, Perk.MIGHT,
			w( 2, 4, 0, 4, 2, 0, 0, 0, 0 ),
			w( 0.5f, 0.5f, 0.3f, 4, 0.5f, 0.2f ),
			w( 1.5f, 0.8f, 2, 0.5f ),
			w( 1, 0.8f, 1.8f, 1.2f ),
			w( 1, 1.2f, 1, 0.6f ) ),
	CATFISH ( ItemSpriteSheet.FISH_CATFISH,   10, Size.MEDIUM, 30, 120, Perk.NONE,
			w( 4, 3, 0, 10, 0, 1, 0, 2, 0 ),
			w( 2, 1.5f, 0.5f, 1, 1, 0.2f ),
			w( 0.7f, 0.4f, 1.5f, 2.5f ),
			w( 1, 1.6f, 1, 0.5f ),
			w( 1, 1.5f, 0.7f, 1.2f ) ),
	MACKEREL( ItemSpriteSheet.FISH_MACKEREL,   6, Size.SMALL, 20, 45, Perk.NONE,
			w( 0, 0, 10, 0, 0, 0, 0, 0, 0 ),
			w( 1.5f, 1.5f, 1, 1.2f, 1, 0.2f ),
			w( 1.3f, 1.5f, 1, 0.5f ),
			w( 1, 1.4f, 1, 0.7f ),
			w( 1.2f, 1, 0.8f, 0.4f ) ),
	CHAR    ( ItemSpriteSheet.FISH_CHAR,      14, Size.MEDIUM, 25, 70, Perk.WARMTH,
			w( 0, 0, 0, 0, 10, 0, 4, 0, 0 ),
			w( 2, 1, 0.5f, 1, 2.5f, 0.2f ),
			w( 1.3f, 1, 1.3f, 0.7f ),
			w( 0.8f, 0.6f, 1, 2 ),
			w( 1, 1, 1, 0.8f ) ),
	CAVEFISH( ItemSpriteSheet.FISH_CAVEFISH,  16, Size.SMALL, 6, 14, Perk.SIGHT,
			w( 0, 0, 0, 0, 0, 10, 0, 0, 0 ),
			w( 1, 1.5f, 0.5f, 1, 4, 0.5f ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ) ),

	SALMON  ( ItemSpriteSheet.FISH_SALMON,    16, Size.LARGE, 55, 120, Perk.HASTE,
			w( 6, 0, 3, 0, 0, 0, 2, 0, 0 ),
			w( 1, 0.8f, 2.5f, 1.5f, 0.6f, 0.2f ),
			w( 2, 1, 1.5f, 0.4f ),
			w( 0.8f, 0.6f, 3, 0.5f ),
			w( 1, 1.4f, 0.8f, 0.6f ) ),
	EEL     ( ItemSpriteSheet.FISH_EEL,       14, Size.MEDIUM, 40, 110, Perk.CHARGE,
			w( 3, 2, 2, 4, 0, 0, 0, 0, 0 ),
			w( 2.5f, 1.5f, 0.3f, 2, 1, 0.2f ),
			w( 0.7f, 0.2f, 1.5f, 3 ),
			w( 1, 1.3f, 1.2f, 0.5f ),
			w( 0.8f, 1.5f, 0.6f, 2 ) ),
	CARP    ( ItemSpriteSheet.FISH_CARP,       9, Size.MEDIUM, 30, 90, Perk.NONE,
			w( 2, 7, 0, 2, 0, 0, 0, 6, 0 ),
			w( 2, 2.5f, 0.8f, 0.3f, 0.5f, 0.2f ),
			w( 1, 1.3f, 1.2f, 0.6f ),
			w( 1.1f, 1.5f, 1, 0.4f ),
			w( 1.2f, 1, 0.7f, 0.6f ) ),
	COD     ( ItemSpriteSheet.FISH_COD,       12, Size.MEDIUM, 40, 120, Perk.WARMTH,
			w( 0, 0, 7, 0, 1, 0, 0, 0, 0 ),
			w( 1.5f, 1.5f, 0.5f, 2, 1, 0.2f ),
			w( 1.2f, 1, 1.2f, 0.8f ),
			w( 0.9f, 0.6f, 1.3f, 2 ),
			w( 1, 1.1f, 1.2f, 0.6f ) ),
	TUNA    ( ItemSpriteSheet.FISH_TUNA,      30, Size.LARGE, 90, 240, Perk.VIGOUR,
			w( 0, 0, 2.5f, 0, 0, 0, 0, 0, 0 ),
			w( 0.2f, 0.2f, 0.2f, 4, 1.5f, 0.2f ),
			w( 1.5f, 1.5f, 1, 0.4f ),
			w( 1, 1.8f, 1, 0.5f ),
			w( 1.2f, 0.8f, 0.6f, 0.3f ) ),
	BURBOT  ( ItemSpriteSheet.FISH_BURBOT,    13, Size.MEDIUM, 30, 90, Perk.WARMTH,
			w( 1, 2, 0, 0, 5, 0, 2, 0, 0 ),
			w( 2, 1, 0.3f, 2, 1.5f, 0.2f ),
			w( 0.8f, 0.3f, 1.2f, 3 ),
			w( 0.7f, 0.3f, 1, 2.5f ),
			w( 1, 1, 1.3f, 1 ) ),
	BOWFIN  ( ItemSpriteSheet.FISH_BOWFIN,    11, Size.MEDIUM, 35, 80, Perk.MIGHT,
			w( 0, 1, 0, 7, 0, 0, 0, 0, 0 ),
			w( 1.5f, 1.5f, 0.6f, 2.5f, 0.8f, 0.2f ),
			w( 1.2f, 0.8f, 1.5f, 1 ),
			w( 1, 1.5f, 1, 0.5f ),
			w( 1, 1.3f, 0.7f, 1 ) ),
	PUPFISH ( ItemSpriteSheet.FISH_PUPFISH,    8, Size.SMALL, 4, 9, Perk.COOL,
			w( 0, 0, 0, 0, 0, 0, 0, 10, 0 ),
			w( 1.5f, 2, 2.5f, 0.3f, 1, 0.2f ),
			w( 1.2f, 1.5f, 1.2f, 0.5f ),
			w( 1, 1, 1, 1 ),
			w( 1.2f, 1, 1, 0.6f ) ),

	CINDERFIN ( ItemSpriteSheet.FISH_CINDERFIN, 24, Size.SMALL, 15, 35, Perk.FIRE,
			w( 0, 0, 0, 0, 0, 0, 0, 0, 10 ),
			w( 0, 0, 0, 1, 1.5f, 2 ),
			w( 1, 1, 1, 1.2f ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ) ),
	GLASSBACK ( ItemSpriteSheet.FISH_GLASSBACK, 40, Size.MEDIUM, 35, 75, Perk.FIRE,
			w( 0, 0, 0, 0, 0, 0, 0, 0, 5 ),
			w( 0, 0, 0, 2.5f, 1, 2 ),
			w( 1.2f, 0.8f, 1.2f, 1 ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ) ),
	MAGMA_EEL ( ItemSpriteSheet.FISH_MAGMA_EEL, 70, Size.LARGE, 80, 190, Perk.FIRE,
			w( 0, 0, 0, 0, 0, 0, 0, 0, 2 ),
			w( 0, 0, 0, 4, 1, 1.5f ),
			w( 0.8f, 0.4f, 1.2f, 2 ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ) ),

	STURGEON  ( ItemSpriteSheet.FISH_STURGEON, 150, Size.LARGE, 180, 340, Perk.VIGOUR, Legend.PLAIN,
			w( 0.5f, 0.5f, 0, 0, 0, 0, 0, 0, 0 ),
			w( 1.5f, 1, 0.3f, 3, 1, 0.2f ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 0.6f ),
			w( 0, 1, 0, 4 ) ),
	MOON_KOI  ( ItemSpriteSheet.FISH_MOON_KOI, 160, Size.MEDIUM, 50, 95, Perk.BLESSING, Legend.FULL_MOON,
			w( 0, 0.5f, 0, 0, 0, 0, 0.6f, 0.8f, 0 ),
			w( 1, 1, 2, 0.5f, 3, 0.2f ),
			w( 0, 0, 0, 1 ),
			w( 1, 1, 1, 1 ),
			w( 1, 0.6f, 0.6f, 0 ) ),
	TIDE_KING ( ItemSpriteSheet.FISH_TIDE_KING, 220, Size.LARGE, 200, 420, Perk.MIGHT, Legend.TIDEDAY,
			w( 0, 0, 0.6f, 0, 0, 0, 0, 0, 0 ),
			w( 0.3f, 0.3f, 0.2f, 4, 2, 0.2f ),
			w( 1.3f, 1, 1.3f, 1 ),
			w( 1, 1, 1, 1 ),
			w( 1, 1.2f, 1, 1.5f ) ),
	PALE_ELDER( ItemSpriteSheet.FISH_PALE_ELDER, 140, Size.MEDIUM, 40, 80, Perk.SIGHT, Legend.PLAIN,
			w( 0, 0, 0, 0, 0, 0.4f, 0, 0, 0 ),
			w( 0.5f, 1, 0.3f, 1, 4, 0.5f ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ) ),
	PHOENIX_KOI( ItemSpriteSheet.FISH_PHOENIX_KOI, 300, Size.MEDIUM, 45, 90, Perk.PHOENIX, Legend.BLOOD_MOON,
			w( 0, 0, 0, 0, 0, 0, 0, 0, 0.3f ),
			w( 0, 0, 0, 2, 2, 2 ),
			w( 0, 0, 0.5f, 1 ),
			w( 1, 1, 1, 1 ),
			w( 1, 1, 1, 1 ) );

	private static float[] w( float... values ){
		return values;
	}

	/** How much a fish feeds, raw and cooked (CookedFish), and how many times it must be reeled in
	 *  (FishingLine: the fight). */
	public enum Size {
		SMALL ( Hunger.HUNGRY / 4f, Hunger.HUNGRY / 2f, 1 ),
		MEDIUM( Hunger.HUNGRY / 3f, Hunger.HUNGRY * 3f / 4f, 2 ),
		LARGE ( Hunger.HUNGRY * 5f / 12f, Hunger.HUNGRY, 3 );

		public final float raw, cooked;
		public final int fight;

		Size( float raw, float cooked, int fight ){
			this.raw = raw;
			this.cooked = cooked;
			this.fight = fight;
		}
	}

	/** What eating one cooked does besides feeding (CookedFish.satisfy). */
	public enum Perk { NONE, HASTE, MIGHT, WARMTH, COOL, SIGHT, CHARGE, VIGOUR, FIRE, BLESSING, PHOENIX }

	/** The sky a legend bites under; null for an ordinary fish. PLAIN asks no more than its tables. */
	public enum Legend { PLAIN, FULL_MOON, TIDEDAY, BLOOD_MOON }

	public final int image;
	/** A raw common one is worth this many coins (CaughtFish.value: its grade multiplies it). */
	public final int value;
	public final Size size;
	/** The lengths it runs between, cm. */
	public final int minLength, maxLength;
	public final Perk perk;
	/** Its sky if it is one of the legends, else null. */
	public final Legend legend;
	//by FishingWaters.Kind, Bait, DayNightCycle.Phase, GameCalendar.Season and VillageRoutine.Weather,
	//in their order
	final float[] waters, baits, hours, seasons, skies;

	FishSpecies( int image, int value, Size size, int minLength, int maxLength, Perk perk,
			float[] waters, float[] baits, float[] hours, float[] seasons, float[] skies ){
		this( image, value, size, minLength, maxLength, perk, null, waters, baits, hours, seasons, skies );
	}

	FishSpecies( int image, int value, Size size, int minLength, int maxLength, Perk perk, Legend legend,
			float[] waters, float[] baits, float[] hours, float[] seasons, float[] skies ){
		this.image = image;
		this.value = value;
		this.size = size;
		this.minLength = minLength;
		this.maxLength = maxLength;
		this.perk = perk;
		this.legend = legend;
		this.waters = waters;
		this.baits = baits;
		this.hours = hours;
		this.seasons = seasons;
		this.skies = skies;
	}

	/** Does it live in these waters at all? */
	public boolean livesIn( FishingWaters.Kind water ){
		return waters[water.ordinal()] > 0f;
	}

	/** One of the legends? */
	public boolean legend(){
		return legend != null;
	}

	/** The water it is commonest in. */
	public FishingWaters.Kind home(){
		int best = 0;
		for (int i = 1; i < waters.length; i++) if (waters[i] > waters[best]) best = i;
		return FishingWaters.Kind.values()[best];
	}

	/** The bait it takes best. */
	public Bait favourite(){
		int best = 0;
		for (int i = 1; i < baits.length; i++) if (baits[i] > baits[best]) best = i;
		return Bait.values()[best];
	}

	/** A name stored in a save, or the commonest fish when it is no longer known. */
	public static FishSpecies named( String name ){
		if (name != null){
			for (FishSpecies f : values()) if (f.name().equals( name )) return f;
		}
		return PERCH;
	}
}
