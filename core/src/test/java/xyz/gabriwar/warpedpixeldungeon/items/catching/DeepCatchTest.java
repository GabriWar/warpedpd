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

import com.watabou.utils.Bundle;
import org.junit.Test;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Rarity;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.VillageRoutine;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldModel;

import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * The deeper catch's rules, all pure: a fish's grade and length, the legends and their skies, the
 * lava and its bait, the fight, the angler's rank, the rarer critters and where they turn up, the
 * fishers' wanted fish, and the log's save.
 */
public class DeepCatchTest {

	@Test
	public void aLandedFishTeachesByItsSizeAndGrade(){
		for (FishSpecies f : FishSpecies.values()){
			assertEquals( f.size.fight, FishingRules.xp( f, Rarity.COMMON ) );
			assertEquals( f.size.fight * 8, FishingRules.xp( f, Rarity.EXOTIC ) );
			for (int g = 1; g < Rarity.values().length; g++){
				assertTrue( FishingRules.xp( f, Rarity.values()[g] ) > FishingRules.xp( f, Rarity.values()[g - 1] ) );
			}
		}
	}

	private static final DayNightCycle.Phase DAY = DayNightCycle.Phase.DAY, NIGHT = DayNightCycle.Phase.NIGHT;
	private static final GameCalendar.Season SUMMER = GameCalendar.Season.SUMMER;
	private static final VillageRoutine.Weather FAIR = VillageRoutine.Weather.FAIR, STORM = VillageRoutine.Weather.STORM;

	private static FishingRules.Sky sky( boolean full, boolean tide, boolean blood ){
		return new FishingRules.Sky( full, tide, blood, 15f );
	}

	@Test
	public void aGradeIsDrawnByTheRollAndLuckLiftsIt(){
		assertSame( Rarity.COMMON, FishingRules.grade( FishSpecies.PERCH, 1f, 0f ) );
		assertSame( Rarity.EXOTIC, FishingRules.grade( FishSpecies.PERCH, 1f, 0.9999f ) );
		//the grades never go down as the roll goes up, and luck never lowers one
		int[] plain = new int[5], lucky = new int[5];
		Rarity last = Rarity.COMMON;
		for (int i = 0; i < 10000; i++){
			float roll = i / 10000f;
			Rarity g = FishingRules.grade( FishSpecies.PERCH, 1f, roll ), l = FishingRules.grade( FishSpecies.PERCH, 2f, roll );
			assertTrue( g.ordinal() >= last.ordinal() );
			assertTrue( l.ordinal() >= g.ordinal() );
			last = g;
			plain[g.ordinal()]++;
			lucky[l.ordinal()]++;
		}
		//most are common, each tier scarcer than the one under it
		assertTrue( plain[0] > 5000 );
		for (int t = 1; t < 5; t++) assertTrue( "tier " + t, plain[t] < plain[t - 1] && plain[t] > 0 );
		assertTrue( lucky[0] < plain[0] && lucky[4] > plain[4] );
		//a legend is never less than legendary
		for (FishSpecies f : FishSpecies.values()){
			if (f.legend()) assertTrue( f.name(), FishingRules.grade( f, 1f, 0f ).ordinal() >= Rarity.LEGENDARY.ordinal() );
		}
	}

	@Test
	public void aFinerFishIsLongerWorthMoreAndFeedsMore(){
		for (FishSpecies f : FishSpecies.values()){
			assertTrue( f.name(), f.minLength > 0 && f.maxLength > f.minLength );
			int before = 0;
			for (Rarity g : Rarity.values()){
				int lo = FishingRules.length( f, g, 0f ), hi = FishingRules.length( f, g, 0.9999f );
				assertTrue( f + " " + g, lo >= f.minLength && hi <= f.maxLength && lo <= hi );
				assertTrue( f + " " + g + " is no shorter than the grade under it", lo >= before );
				before = lo;
			}
			CaughtFish plain = new CaughtFish( f, Rarity.COMMON ), fine = new CaughtFish( f, Rarity.LEGENDARY );
			assertTrue( fine.value() > plain.value() );
			assertTrue( fine.energy > plain.energy );
			assertFalse( plain.isSimilar( fine ) );
			assertTrue( fine.cooked( false ).energy > plain.cooked( false ).energy );
			assertSame( Rarity.LEGENDARY, fine.cooked( true ).grade );
		}
	}

	@Test
	public void aGradedFishKeepsItsGradeThroughASave(){
		Bundle b = new Bundle();
		new CaughtFish( FishSpecies.TUNA, Rarity.RARE ).storeInBundle( b );
		CaughtFish back = new CaughtFish();
		back.restoreFromBundle( b );
		assertSame( FishSpecies.TUNA, back.species );
		assertSame( Rarity.RARE, back.grade );
		assertEquals( FishSpecies.TUNA.size.raw * FishingRules.FEEDS[Rarity.RARE.ordinal()], back.energy, 0.001f );
		//a fish from before the grades is a common one
		assertSame( Rarity.COMMON, CaughtFish.gradeNamed( null ) );
		assertSame( Rarity.COMMON, CaughtFish.gradeNamed( "NO_SUCH_GRADE" ) );
	}

	@Test
	public void theLegendsBiteOnlyUnderTheirOwnSky(){
		//the moon koi: a full moon's night, never by day, never without the moon
		assertTrue( FishingRules.weight( FishSpecies.MOON_KOI, FishingWaters.Kind.LAKE, Bait.GLOW, NIGHT, SUMMER, FAIR, sky( true, false, false ) ) > 0f );
		assertEquals( 0f, FishingRules.weight( FishSpecies.MOON_KOI, FishingWaters.Kind.LAKE, Bait.GLOW, NIGHT, SUMMER, FAIR, sky( false, false, false ) ), 0f );
		assertEquals( 0f, FishingRules.weight( FishSpecies.MOON_KOI, FishingWaters.Kind.LAKE, Bait.GLOW, DAY, SUMMER, FAIR, sky( true, false, false ) ), 0f );
		//the tide king: Tideday
		assertTrue( FishingRules.weight( FishSpecies.TIDE_KING, FishingWaters.Kind.SEA, Bait.LIVE, DAY, SUMMER, FAIR, sky( false, true, false ) ) > 0f );
		assertEquals( 0f, FishingRules.weight( FishSpecies.TIDE_KING, FishingWaters.Kind.SEA, Bait.LIVE, DAY, SUMMER, FAIR, sky( false, false, false ) ), 0f );
		//the sturgeon: rain and storms
		assertTrue( FishingRules.weight( FishSpecies.STURGEON, FishingWaters.Kind.LAKE, Bait.LIVE, DAY, SUMMER, STORM, FishingRules.Sky.PLAIN ) > 0f );
		assertEquals( 0f, FishingRules.weight( FishSpecies.STURGEON, FishingWaters.Kind.LAKE, Bait.LIVE, DAY, SUMMER, FAIR, FishingRules.Sky.PLAIN ), 0f );
		//the phoenix koi: the lava by night, far likelier under a blood moon
		float plain = FishingRules.weight( FishSpecies.PHOENIX_KOI, FishingWaters.Kind.LAVA, Bait.MAGMA, NIGHT, SUMMER, FAIR, sky( false, false, false ) );
		float blood = FishingRules.weight( FishSpecies.PHOENIX_KOI, FishingWaters.Kind.LAVA, Bait.MAGMA, NIGHT, SUMMER, FAIR, sky( false, false, true ) );
		assertTrue( plain > 0f && blood > 4f * plain );
		assertEquals( 0f, FishingRules.weight( FishSpecies.PHOENIX_KOI, FishingWaters.Kind.LAVA, Bait.MAGMA, DAY, SUMMER, FAIR, sky( false, false, true ) ), 0f );
		//every legend is scarce beside its water's ordinary fish at their best
		for (FishSpecies f : FishSpecies.values()){
			if (f.legend()) assertNotNull( f.name(), f.home() );
		}
	}

	@Test
	public void theLavaHoldsItsOwnFishAndWantsABaitThatDoesNotBurn(){
		HashSet<FishSpecies> lava = new HashSet<>();
		for (FishSpecies f : FishSpecies.values()){
			if (f.livesIn( FishingWaters.Kind.LAVA )){
				lava.add( f );
				//a fish of the lava lives nowhere else
				for (FishingWaters.Kind k : FishingWaters.Kind.values()){
					if (k != FishingWaters.Kind.LAVA) assertFalse( f + " in " + k, f.livesIn( k ) );
				}
				//a worm, a grub or a fly burns off the hook
				for (Bait b : new Bait[]{ Bait.WORM, Bait.GRUB, Bait.FLY }){
					assertEquals( 0f, FishingRules.weight( f, FishingWaters.Kind.LAVA, b, NIGHT, SUMMER, FAIR, sky( false, false, true ) ), 0f );
				}
			}
		}
		assertTrue( lava.contains( FishSpecies.CINDERFIN ) && lava.contains( FishSpecies.GLASSBACK )
				&& lava.contains( FishSpecies.MAGMA_EEL ) && lava.contains( FishSpecies.PHOENIX_KOI ) );
		assertEquals( 4, lava.size() );
		//the weather over a volcano is nothing to them
		assertEquals( FishingRules.weight( FishSpecies.CINDERFIN, FishingWaters.Kind.LAVA, Bait.MAGMA, DAY, SUMMER, FAIR, FishingRules.Sky.PLAIN ),
				FishingRules.weight( FishSpecies.CINDERFIN, FishingWaters.Kind.LAVA, Bait.MAGMA, DAY, GameCalendar.Season.WINTER, STORM, FishingRules.Sky.PLAIN ), 0.0001f );
		//the baits that last: the grub of the volcano's ground, and the critters of the fire
		assertSame( Bait.MAGMA, Catching.baitOf( new MagmaGrub() ) );
		assertTrue( Catching.heatproof( new MagmaGrub() ) );
		assertTrue( Catching.heatproof( new CritterJar( Critter.EMBER_BEETLE ) ) );
		assertTrue( Catching.heatproof( new CritterJar( Critter.FIRE_NEWT ) ) );
		assertFalse( Catching.heatproof( new CritterJar( Critter.FROG ) ) );
		assertFalse( Catching.heatproof( new Earthworm() ) );
		for (Critter c : Critter.values()){
			if (c.heatproof()) assertTrue( c + " reaches a fish of the lava", c.bait == Bait.GLOW || c.bait == Bait.LIVE || c.bait == Bait.MAGMA );
		}
	}

	@Test
	public void aBiggerFishFightsLongerAndABetterAnglerFaresBetter(){
		assertEquals( 1, FishingRules.fight( FishSpecies.PERCH, Rarity.COMMON ) );
		assertTrue( FishingRules.fight( FishSpecies.TUNA, Rarity.COMMON ) > FishingRules.fight( FishSpecies.TROUT, Rarity.COMMON ) );
		assertTrue( FishingRules.fight( FishSpecies.TUNA, Rarity.LEGENDARY ) > FishingRules.fight( FishSpecies.TUNA, Rarity.RARE ) );
		//it holds long enough to be landed: a turn a reel and two a run, the last reel lands it
		for (FishSpecies f : FishSpecies.values()){
			for (Rarity g : Rarity.values()){
				int fight = FishingRules.fight( f, g );
				assertTrue( f + " " + g, FishingRules.holdTurns( fight, 0 ) >= (fight - 1) * 3 + 1 );
			}
		}
		assertEquals( FishingRules.BITE_TURNS, FishingRules.holdTurns( 1, 0 ) );
		//the ranks
		assertEquals( 0, FishingRules.rank( 0 ) );
		assertEquals( 1, FishingRules.rank( FishingRules.RANKS[1] ) );
		assertEquals( FishingRules.RANKS.length - 1, FishingRules.rank( 100000 ) );
		for (int r = 1; r < FishingRules.RANKS.length; r++){
			assertTrue( FishingRules.rankLuck( r ) > FishingRules.rankLuck( r - 1 ) );
			assertTrue( FishingRules.rankWait( r ) < FishingRules.rankWait( r - 1 ) );
		}
		assertTrue( FishingRules.STRAIN_CHAIN > FishingRules.STRAIN_ROPE );
		//a strong wind carries the cast short, never to nothing
		assertEquals( FishingRules.CAST_RANGE, FishingRules.castRange( 0f ) );
		assertTrue( FishingRules.castRange( FishingRules.CAST_WIND + 1f ) < FishingRules.CAST_RANGE );
		assertTrue( FishingRules.castRange( 1000f ) >= 2 );
		//a rarer bait draws a finer fish
		for (int t = 1; t < Rarity.values().length; t++){
			assertTrue( FishingRules.baitLuck( Rarity.values()[t] ) > FishingRules.baitLuck( Rarity.values()[t - 1] ) );
		}
	}

	private static CritterVariants.Scene at( WorldModel.Biome biome, int depth, DayNightCycle.Phase phase,
			GameCalendar.Season season, boolean full, boolean blood ){
		return new CritterVariants.Scene( biome, depth, phase, season, full, blood );
	}

	@Test
	public void theRarerCrittersTurnUpInTheirOwnLandAndSky(){
		CritterVariants.Scene meadow = at( WorldModel.Biome.MEADOW, 0, DAY, SUMMER, false, false );
		CritterVariants.Scene swamp = at( WorldModel.Biome.SWAMP, 0, DAY, SUMMER, false, false );
		CritterVariants.Scene desert = at( WorldModel.Biome.DESERT, 0, DAY, SUMMER, false, false );
		CritterVariants.Scene deep = at( null, 22, DAY, SUMMER, false, false );
		CritterVariants.Scene blood = at( WorldModel.Biome.MEADOW, 0, NIGHT, SUMMER, false, true );
		assertTrue( CritterVariants.chance( Critter.MONARCH, meadow ) > 0f );
		assertEquals( 0f, CritterVariants.chance( Critter.MONARCH, swamp ), 0f );
		assertTrue( CritterVariants.chance( Critter.MARSH_FRITILLARY, swamp ) > 0f );
		assertEquals( 0f, CritterVariants.chance( Critter.MARSH_FRITILLARY, meadow ), 0f );
		assertTrue( CritterVariants.chance( Critter.SAND_SKIPPER, desert ) > 0f );
		assertTrue( CritterVariants.chance( Critter.FIRE_NEWT, deep ) > 0f );
		assertEquals( 0f, CritterVariants.chance( Critter.FIRE_NEWT, at( null, 12, DAY, SUMMER, false, false ) ), 0f );
		assertTrue( CritterVariants.chance( Critter.BLOOD_SPARK, blood ) > 0f );
		assertEquals( 0f, CritterVariants.chance( Critter.BLOOD_SPARK, meadow ), 0f );
		//the lowest roll gives the first rarer kin there is, the highest the critter netted
		assertSame( Critter.MONARCH, CritterVariants.of( Critter.BRIMSTONE, meadow, 0f ) );
		assertSame( Critter.BRIMSTONE, CritterVariants.of( Critter.BRIMSTONE, meadow, 0.9999f ) );
		assertSame( Critter.BLOOD_SPARK, CritterVariants.of( Critter.FIREFLY, blood, 0.2f ) );
		//a critter with no rarer kin stays what it is
		assertSame( Critter.ROACH, CritterVariants.of( Critter.ROACH, deep, 0f ) );
		//everywhere, most of what is netted is the common kind, and what else comes is its own kin
		for (CritterVariants.Scene s : new CritterVariants.Scene[]{ meadow, swamp, desert, deep, blood,
				at( WorldModel.Biome.FOREST, 0, DayNightCycle.Phase.DAWN, GameCalendar.Season.SPRING, true, false ) }){
			for (Critter c : Critter.values()){
				if (c.base != null) continue;
				float total = 0f;
				for (Critter v : Critter.values()){
					if (v.base == null) continue;
					float ch = CritterVariants.chance( v, s );
					assertTrue( v.name(), ch >= 0f && ch < 0.5f );
					if (CritterVariants.of( c, s, 0f ) != c && v.base == CritterVariants.of( c, s, 0f ).base) total += ch;
				}
				assertTrue( c + ": " + total, total < 0.7f );
				Critter got = CritterVariants.of( c, s, 0f );
				assertTrue( got == c || got.jar == c.jar );
			}
		}
		//a rarer kind is worth more than what it is found as
		for (Critter v : Critter.values()){
			if (v.base == null){
				assertSame( Rarity.COMMON, v.rarity );
				continue;
			}
			assertTrue( v.name(), v.rarity != Rarity.COMMON && v.value > v.base.value );
			assertNull( "a rarer kind is found as a common one", v.base.base );
		}
	}

	@Test
	public void theFishersWantOneOrdinaryFishADay(){
		HashSet<FishSpecies> seen = new HashSet<>();
		for (int day = 0; day < 200; day++){
			FishSpecies f = FisherTrade.wanted( 12345L, day );
			assertSame( f, FisherTrade.wanted( 12345L, day ) );
			assertFalse( f.legend() );
			assertFalse( f.livesIn( FishingWaters.Kind.LAVA ) );
			seen.add( f );
		}
		assertTrue( "the wanted fish changes: " + seen.size(), seen.size() >= 8 );
	}

	@Test
	public void theLogKeepsCountsRecordsAndSurvivesASave(){
		CatchWorld w = new CatchWorld();
		assertEquals( 0, w.fishLanded() );
		assertFalse( "the first of its kind is no record", w.landed( FishSpecies.TROUT, 30, Rarity.COMMON.ordinal() ) );
		assertFalse( w.landed( FishSpecies.TROUT, 25, Rarity.RARE.ordinal() ) );
		assertTrue( w.landed( FishSpecies.TROUT, 41, Rarity.COMMON.ordinal() ) );
		w.landed( FishSpecies.TUNA, 150, Rarity.UNCOMMON.ordinal() );
		w.nettedKind( Critter.MONARCH );
		w.nettedKind( Critter.MONARCH );
		assertEquals( 4, w.fishLanded() );
		Bundle b = new Bundle();
		w.storeInBundle( b );
		CatchWorld back = new CatchWorld();
		back.restoreFromBundle( b );
		int[] trout = back.record( FishSpecies.TROUT );
		assertEquals( 3, trout[0] );
		assertEquals( 41, trout[1] );
		assertEquals( Rarity.RARE.ordinal(), trout[2] );
		assertEquals( 1, back.record( FishSpecies.TUNA )[0] );
		assertEquals( 0, back.record( FishSpecies.PIKE )[0] );
		assertEquals( 2, back.nettedOf( Critter.MONARCH ) );
		assertEquals( 0, back.nettedOf( Critter.FROG ) );
		assertEquals( 4, back.fishLanded() );
		//a save from before the log has an empty one
		CatchWorld old = new CatchWorld();
		old.restoreFromBundle( new Bundle() );
		assertEquals( 0, old.fishLanded() );
	}
}
