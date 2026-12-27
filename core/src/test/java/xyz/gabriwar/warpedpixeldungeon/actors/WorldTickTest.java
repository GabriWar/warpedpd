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

package xyz.gabriwar.warpedpixeldungeon.actors;

import xyz.gabriwar.warpedpixeldungeon.Challenges;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.net.TestParty;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * The world's clock is an actor of its own (WorldTick): one tick of Dungeon.cycleTurn for every
 * whole turn of game time, however the heroes spend it. It used to tick once per Hero.act(), so a
 * hero in haste wore the days away faster than he walked, and in a party the world went at the
 * pace of the host's hero.
 */
public class WorldTickTest {

	private int cycle, challenges;
	private Level level;
	private Thread loop;
	private Object savedThread;
	private boolean savedSwitching, savedRunning;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void up() throws Exception {
		cycle = Dungeon.cycleTurn;
		challenges = Dungeon.challenges;
		level = Dungeon.level;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.init();
		Dungeon.challenges = 0;
		Actor.clear();
		Dungeon.depth = 3; Dungeon.branch = 0;
		Dungeon.level = Dungeon.newLevel();
		Dungeon.cycleTurn = 1000;
		TestParty.leave();
	}

	@After
	public void down() throws Exception {
		TestParty.leave();
		if (loop != null){
			Actor.keepActorThreadAlive = false;
			//an interrupt can land before the loop is back in its wait: it is sent until it is out
			for (int i = 0; i < 20 && loop.isAlive(); i++){
				loop.interrupt();
				loop.join( 100 );
			}
			Actor.keepActorThreadAlive = true;
			field( GameScene.class, "actorThread" ).set( null, savedThread );
			field( GameScene.class, "running" ).setBoolean( null, savedRunning );
			field( Game.class, "requestedReset" ).setBoolean( Game.instance, savedSwitching );
		}
		Actor.clear();
		Dungeon.cycleTurn = cycle;
		Dungeon.challenges = challenges;
		Dungeon.level = level;
	}

	private static Field field( Class<?> c, String name ) throws Exception {
		Field f = c.getDeclaredField( name );
		f.setAccessible( true );
		return f;
	}

	private static int clocks(){
		int n = 0;
		for (Actor a : Actor.all()) if (a instanceof WorldTick) n++;
		return n;
	}

	//one tick, taken by hand
	private static WorldTick clock(){
		WorldTick.install();
		for (Actor a : Actor.all()) if (a instanceof WorldTick) return (WorldTick) a;
		throw new AssertionError( "no clock was installed" );
	}

	// ---- the tick itself ----

	@Test
	public void aTickMovesTheWorldOneTurnAndPaysForItself(){
		WorldTick tick = clock();
		float before = tick.cooldown();
		int turn = Dungeon.cycleTurn;
		assertTrue( tick.act() );
		assertEquals( "one turn of the world", turn + 1, Dungeon.cycleTurn );
		assertEquals( "and one turn of game time, or the loop would spin on it", before + Actor.TICK, tick.cooldown(), 0f );
	}

	@Test
	public void aRealClockRunKeepsItsOwnTime(){
		Dungeon.challenges = Challenges.REAL_CLOCK;
		WorldTick tick = clock();
		int turn = Dungeon.cycleTurn;
		assertTrue( tick.act() );
		assertEquals( "the world's turn count does not move on a real-clock run", turn, Dungeon.cycleTurn );
	}

	@Test
	public void noHeroOrFloorStillPaysForTheTurn(){
		WorldTick tick = clock();
		Dungeon.level = null;
		float before = tick.cooldown();
		int turn = Dungeon.cycleTurn;
		assertTrue( tick.act() );
		assertEquals( turn, Dungeon.cycleTurn );
		assertEquals( "the loop must not spin on a clock that did not pay", before + Actor.TICK, tick.cooldown(), 0f );
	}

	// ---- being on the floor ----

	@Test
	public void actorInitPutsOneClockOnTheFloor(){
		Actor.clear();
		Actor.init();
		assertEquals( 1, clocks() );
	}

	@Test
	public void aSecondInitWithoutAClearDoesNotRunTheWorldTwiceAsFast(){
		Actor.clear();
		Actor.init();
		Actor.init();
		WorldTick.install();
		assertEquals( 1, clocks() );
	}

	@Test
	public void aClearedFloorGetsANewClock(){
		Actor.clear();
		Actor.init();
		Actor.clear();
		assertEquals( 0, clocks() );
		Actor.init();
		assertEquals( 1, clocks() );
	}

	@Test
	public void aGuestsClientHasNoClockAndNoTick() throws Exception {
		TestParty.guest();
		Actor.clear();
		Actor.init();
		assertEquals( "a client takes the host's time from its snapshots", 0, clocks() );

		//and one that was somehow there would not move it either
		WorldTick tick = new WorldTick();
		int turn = Dungeon.cycleTurn;
		assertTrue( tick.act() );
		assertEquals( turn, Dungeon.cycleTurn );
	}

	@Test
	public void aHostHasOne() throws Exception {
		TestParty.join( Dungeon.hero );
		Actor.clear();
		Actor.init();
		assertEquals( 1, clocks() );
	}

	// ---- what can and cannot touch it ----

	@Test
	public void itIsNoCharAndNoBuffForNothingToActOn(){
		WorldTick tick = clock();
		Actor asActor = tick;
		assertFalse( asActor instanceof Char );
		assertFalse( asActor instanceof xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff );
		for (Char ch : Actor.chars()) assertNotEquals( ch, asActor );
		assertTrue( Actor.all().contains( tick ) );
	}

	@Test
	public void itActsJustAheadOfTheHeroesOnATurnItSharesWithThem(){
		WorldTick tick = clock();
		assertEquals( Actor.HERO_PRIO + 1, tick.actPriority() );
		assertTrue( tick.actPriority() > Dungeon.hero.actPriority() );
		//and ahead of the blobs, the mobs and the buffs that come after the hero
		assertTrue( tick.actPriority() > new xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat().actPriority() );
	}

	// ---- the point of it: the world's pace follows game time, not steps ----

	/** Runs the real turn loop until a stopper at the given game time ends it; returns the world turns that passed. */
	private int worldTurnsBy( final float until, final Actor... walkers ) throws Exception {
		savedThread = field( GameScene.class, "actorThread" ).get( null );
		savedRunning = field( GameScene.class, "running" ).getBoolean( null );
		savedSwitching = field( Game.class, "requestedReset" ).getBoolean( Game.instance );
		field( Game.class, "requestedReset" ).setBoolean( Game.instance, false );
		field( GameScene.class, "running" ).setBoolean( null, true );

		final AtomicBoolean done = new AtomicBoolean();
		Actor.clear();
		for (Actor w : walkers) Actor.add( w );
		WorldTick.install();
		//the end of the walk: it hands the loop back to the test and the loop waits
		Actor.addDelayed( new Actor(){
			@Override protected boolean act(){
				done.set( true );
				return false;
			}
		}, until );

		int start = Dungeon.cycleTurn;
		Actor.keepActorThreadAlive = true;
		loop = new Thread( Actor::process );
		loop.setDaemon( true );
		field( GameScene.class, "actorThread" ).set( null, loop );
		loop.start();

		long limit = System.currentTimeMillis() + 10000;
		while (!done.get() && System.currentTimeMillis() < limit) Thread.sleep( 5 );
		assertTrue( "the loop reached the end of the walk", done.get() );
		return Dungeon.cycleTurn - start;
	}

	private static Actor walker( final float cost ){
		return new Actor(){
			{ actPriority = 0; }
			@Override protected boolean act(){
				spend( cost );
				return true;
			}
		};
	}

	@Test
	public void aHundredQuickStepsAreTenTurnsOfTheWorldNotAHundred() throws Exception {
		int quick = worldTurnsBy( 10f, walker( 0.1f ) );
		assertEquals( "ticks at game time 0 through 10", 11, quick );
	}

	@Test
	public void aSlowWalkerAndAQuickOneAgeTheWorldAlike() throws Exception {
		int slow = worldTurnsBy( 10f, walker( 1f ) );
		assertEquals( 11, slow );
	}

	@Test
	public void aWalkerWhoIsSlowerThanATurnStillGetsTheWorldMoving() throws Exception {
		int slow = worldTurnsBy( 10f, walker( 2f ) );
		assertEquals( "the world does not wait on a hero's step", 11, slow );
	}

	@Test
	public void twoHeroesAtDifferentSpeedsMoveOneWorld() throws Exception {
		//a host in haste and a guest on foot, in the one loop: the world follows the game's time
		int turns = worldTurnsBy( 10f, walker( 0.05f ), walker( 1f ) );
		assertEquals( 11, turns );
	}
}
