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

package xyz.gabriwar.warpedpixeldungeon.levels.rooms;

import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.BloodMoon;
import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.RitualSite;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.PitFavour;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.PactShade;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat;
import xyz.gabriwar.warpedpixeldungeon.items.Ankh;
import xyz.gabriwar.warpedpixeldungeon.items.Gold;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.potions.PotionOfHealing;
import xyz.gabriwar.warpedpixeldungeon.items.rings.Ring;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.CrimsonPhase;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Sword;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.painters.Painter;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * The four rituals and the blood moon, with no screen: each ritual site driven turn by
 * turn on a bare floor, by day and after dark, and the hunt's bookkeeping.
 */
public class RitualsTest {

	@BeforeClass
	public static void boot(){
		WarpedRoomsTest.boot();
	}

	private Level level;
	private int cell;

	@Before
	public void setUp(){
		Actor.clear();
		Dungeon.depth = 3;
		Dungeon.branch = 0;
		Dungeon.hero = new Hero();
		Level l = new Level(){
			@Override protected boolean build(){ return true; }
			@Override protected void createMobs(){ }
			@Override protected void createItems(){ }
		};
		l.setSize( 20, 20 );
		l.mobs = new HashSet<>();
		l.heaps = new SparseArray<>();
		l.blobs = new HashMap<>();
		l.plants = new SparseArray<>();
		l.traps = new SparseArray<>();
		l.customTiles = new ArrayList<>();
		l.customTerrain = new ArrayList<>();
		l.customWalls = new ArrayList<>();
		l.transitions = new ArrayList<>();
		level = l;
		Dungeon.level = level;
		Painter.fill( level, 1, 1, 18, 18, Terrain.EMPTY );
		level.buildFlagMaps();
		cell = 10 + 10 * level.width();
		Dungeon.hero.pos = cell + 3;
		Actor.add( Dungeon.hero );
		if (ClimateManager.isLunarEclipse()) ClimateManager.debugToggleLunarEclipse();
		BloodMoon.initForRun();
		night( false );
	}

	@After
	public void tearDown(){
		DayNightCycle.debugPhaseOverride = null;
		if (ClimateManager.isLunarEclipse()) ClimateManager.debugToggleLunarEclipse();
		Actor.clear();
	}

	private static void night( boolean on ){
		DayNightCycle.debugPhaseOverride = on ? DayNightCycle.Phase.NIGHT : DayNightCycle.Phase.DAY;
	}

	private RitualSite site( int kind ){
		return Blob.seed( cell, kind, RitualSite.class, level );
	}

	@Test
	public void theBoneShrineBlessesAnAnkhOnlyAfterDark(){
		RitualSite shrine = site( RitualSite.BONE );
		Ankh ankh = new Ankh();
		level.drop( ankh, cell );

		shrine.act();
		assertFalse( "blessed by day", ankh.isBlessed() );
		assertFalse( shrine.spent( cell ) );

		night( true );
		shrine.act();
		assertTrue( "the dead bless the ankh at night", ankh.isBlessed() );
		assertTrue( shrine.spent( cell ) );
		assertEquals( "the ankh is still lying there", ankh, level.heaps.get( cell ).peek() );

		//once only: a second ankh gets nothing
		level.heaps.get( cell ).pickUp();
		Ankh second = new Ankh();
		level.drop( second, cell );
		shrine.act();
		assertFalse( second.isBlessed() );
	}

	@Test
	public void theShrineWantsAnAnkhAndNothingElse(){
		RitualSite shrine = site( RitualSite.BONE );
		night( true );
		level.drop( new PotionOfHealing(), cell );
		shrine.act();
		assertFalse( shrine.spent( cell ) );
	}

	@Test
	public void thePactTakesItsPriceAndSendsAShade(){
		RitualSite altar = site( RitualSite.PACT );
		night( true );
		int price = RitualSite.pactPrice();
		assertEquals( "a hundred gold on the first chapter", 100, price );

		level.drop( new Gold( price - 1 ), cell );
		altar.act();
		assertFalse( "short of the price", altar.spent( cell ) );
		level.heaps.get( cell ).pickUp();

		level.drop( new Gold( price + 40 ), cell );
		altar.act();
		assertTrue( altar.spent( cell ) );
		assertEquals( "the change is left on the slab", 40, level.heaps.get( cell ).peek().quantity() );

		int shades = 0;
		for (Mob m : level.mobs){
			if (m instanceof PactShade){
				shades++;
				assertEquals( Mob.Alignment.ALLY, m.alignment );
				assertEquals( "beside the altar", 1, level.distance( cell, m.pos ) );
			}
		}
		assertTrue( "one shade, or two on Shadowday: " + shades, shades == 1 || shades == 2 );
	}

	@Test
	public void theShadeIsGoneAtDawn() throws Exception {
		night( true );
		PactShade shade = new PactShade();
		shade.pos = cell;
		level.mobs.add( shade );
		Actor.add( shade );
		night( false );
		java.lang.reflect.Method act = PactShade.class.getDeclaredMethod( "act" );
		act.setAccessible( true );
		act.invoke( shade );
		assertFalse( "the shade outlived the night", shade.isAlive() );
		assertFalse( level.mobs.contains( shade ) );
	}

	@Test
	public void thePitSwallowsGearAndPaysInKills(){
		RitualSite pit = site( RitualSite.PIT );
		level.drop( new Sword(), cell );
		pit.act();
		assertNotNull( "swallowed by day", level.heaps.get( cell ) );

		night( true );
		pit.act();
		assertNull( "the gift is gone", level.heaps.get( cell ) );
		PitFavour favour = Dungeon.hero.buff( PitFavour.class );
		assertNotNull( favour );
		assertEquals( RitualSite.PIT_KILLS, favour.kills() );

		//a kill worth experience leaves one thing more, and uses the favour up one by one
		Rat rat = new Rat();
		rat.pos = cell + 5;
		PitFavour.onKill( rat );
		assertNotNull( "nothing more was left", level.heaps.get( rat.pos ) );
		assertEquals( RitualSite.PIT_KILLS - 1, favour.kills() );

		//one long outgrown leaves nothing and costs nothing
		Dungeon.hero.lvl = 30;
		Rat weak = new Rat();
		weak.pos = cell + 6;
		PitFavour.onKill( weak );
		assertNull( level.heaps.get( weak.pos ) );
		assertEquals( RitualSite.PIT_KILLS - 1, favour.kills() );
	}

	@Test
	public void aCursedGiftPaysThePitBetter(){
		RitualSite pit = site( RitualSite.PIT );
		night( true );
		Item sword = new Sword();
		sword.cursed = true;
		level.drop( sword, cell );
		pit.act();
		assertEquals( RitualSite.PIT_KILLS_CURSED, Dungeon.hero.buff( PitFavour.class ).kills() );
	}

	@Test
	public void theObeliskCallsTheBloodMoonForBloodSpiltBesideIt(){
		RitualSite obelisk = site( RitualSite.OBELISK );
		Hero hero = Dungeon.hero;
		hero.HT = hero.HP = 40;
		night( true );

		//bleeding far from the stone feeds nothing
		obelisk.act();
		hero.HP -= 20;
		obelisk.act();
		assertFalse( obelisk.spent( cell ) );

		hero.pos = cell + 1;
		obelisk.act();
		hero.HP -= 4;
		obelisk.act();
		assertFalse( "four of the eight it wants", obelisk.spent( cell ) );
		hero.HP -= 4;
		obelisk.act();
		assertTrue( obelisk.spent( cell ) );
		assertTrue( "the moon did not go red", ClimateManager.isLunarEclipse() );
	}

	@Test
	public void theObeliskDrinksNothingByDay(){
		RitualSite obelisk = site( RitualSite.OBELISK );
		Hero hero = Dungeon.hero;
		hero.HT = hero.HP = 40;
		hero.pos = cell + 1;
		obelisk.act();
		hero.HP -= 30;
		obelisk.act();
		assertFalse( obelisk.spent( cell ) );
		assertFalse( ClimateManager.isLunarEclipse() );
	}

	@Test
	public void aSpentSiteStaysSpentThroughASave(){
		RitualSite pit = site( RitualSite.PIT );
		night( true );
		level.drop( new Sword(), cell );
		pit.act();
		assertTrue( pit.spent( cell ) );

		Bundle bundle = new Bundle();
		pit.storeInBundle( bundle );
		RitualSite loaded = new RitualSite();
		loaded.restoreFromBundle( bundle );
		assertTrue( loaded.spent( cell ) );
	}

	// ---------------------------------------------------------------- the blood moon

	@Test
	public void theHuntWaitsForAFloorItCanBeRunOnAndEndsWithTheMoon(){
		BloodMoon.onHeroTurn();
		ClimateManager.startLunarEclipse( BloodMoon.DURATION );
		//a bare floor has no monsters of its own: the hunt holds off, and nothing breaks
		for (int i = 0; i < BloodMoon.HUNT_DELAY + 5; i++) BloodMoon.onHeroTurn();
		assertTrue( level.mobs.isEmpty() );
		ClimateManager.debugToggleLunarEclipse();
		BloodMoon.onHeroTurn();
		assertTrue( level.mobs.isEmpty() );
	}

	@Test
	public void theFirstHunterLeavesTheCrimsonPhaseAndLaterOnesARing(){
		BloodMoon.hunterSlain( cell );
		assertTrue( level.heaps.get( cell ).peek() instanceof CrimsonPhase );
		BloodMoon.hunterSlain( cell + 1 );
		assertTrue( level.heaps.get( cell + 1 ).peek() instanceof Ring );

		//and the run remembers that through a save
		Bundle bundle = new Bundle();
		BloodMoon.storeInBundle( bundle );
		BloodMoon.initForRun();
		BloodMoon.restoreFromBundle( bundle );
		BloodMoon.hunterSlain( cell + 2 );
		assertTrue( level.heaps.get( cell + 2 ).peek() instanceof Ring );
	}

	@Test
	public void theObelisksCallDoesNotStackOnARedMoon(){
		ClimateManager.startLunarEclipse( 7 );
		BloodMoon.call();
		assertTrue( ClimateManager.isLunarEclipse() );
	}

	@Test
	public void theCrimsonPhaseMendsOnlyAtNight(){
		assertEquals( 1f, CrimsonPhase.nightRegenMultiplier( -1 ), 0.001f );
		assertEquals( 1.5f, CrimsonPhase.nightRegenMultiplier( 0 ), 0.001f );
		assertEquals( 2.25f, CrimsonPhase.nightRegenMultiplier( 3 ), 0.001f );
		night( false );
		assertEquals( "by day it does nothing", 1f, CrimsonPhase.regenMultiplier(), 0.001f );
	}
}
