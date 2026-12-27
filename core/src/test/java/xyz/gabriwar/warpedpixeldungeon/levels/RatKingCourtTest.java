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

package xyz.gabriwar.warpedpixeldungeon.levels;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.Statistics;
import xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.RatKingBoss;
import xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene;
import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Proxy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * The rat king's court on depth 39 (Rat King Adventure's fight): the way in is a stairway home, a
 * couple of steps in it shuts and the king rises, and his death opens it again with a second
 * stairway at the throne. Every stairway leads back to where he was met, never to depth 40.
 */
public class RatKingCourtTest {

	private long seed;
	private int depth, branch;
	private Level level;
	private Application app;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void setUp(){
		seed = Dungeon.seed; depth = Dungeon.depth; branch = Dungeon.branch; level = Dungeon.level;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 0x39L;
		Dungeon.init();
		app = Gdx.app;
		Gdx.app = (Application) Proxy.newProxyInstance( Application.class.getClassLoader(),
				new Class<?>[]{ Application.class }, (p, m, a) -> {
					Class<?> r = m.getReturnType();
					if (r == boolean.class) return false;
					if (r == int.class || r == long.class) return 0;
					return null;
				} );
	}

	@After
	public void tearDown(){
		Gdx.app = app;
		Dungeon.seed = seed; Dungeon.depth = depth; Dungeon.branch = branch; Dungeon.level = level;
		Statistics.ratKingSlain = false;
		Actor.clear();
	}

	private static RatKingBossLevel court(){
		Dungeon.depth = RatKingBossLevel.DEPTH; Dungeon.branch = 0;
		Actor.clear();
		Dungeon.level = Dungeon.newLevel();
		return (RatKingBossLevel) Dungeon.level;
	}

	//headless there is no scene for the effects (flames, banners) that follow the work
	private static void headless( Runnable r ){
		try {
			r.run();
		} catch (NullPointerException noScene){
			//the effects come after the state they show
		}
	}

	private static void heroStepsTo( Level l, int cell ){
		Dungeon.hero.pos = cell;
		headless( () -> l.occupyCell( Dungeon.hero ) );
	}

	//a cell of the hall at least two steps from the way in
	private static int inside( Level l ){
		for (int i = 0; i < l.length(); i++){
			if (l.passable[i] && l.distance( i, l.entrance() ) >= 2 && l.distance( i, l.entrance() ) <= 3) return i;
		}
		throw new AssertionError( "no floor near the way in" );
	}

	private static RatKingBoss king( Level l ){
		for (Mob m : l.mobs){
			if (m instanceof RatKingBoss) return (RatKingBoss) m;
		}
		return null;
	}

	@Test
	public void theWayInIsAStairwayHomeNotADescent(){
		RatKingBossLevel l = court();
		assertEquals( Terrain.ENTRANCE, l.map[l.entrance()] );
		assertEquals( 1, l.transitions.size() );
		assertEquals( LevelTransition.Type.REGULAR_ENTRANCE, l.transitions.get( 0 ).type );
		assertNull( "nothing waits before the hero walks in", king( l ) );
	}

	@Test
	public void twoStepsInTheWayShutsAndTheKingRises(){
		RatKingBossLevel l = court();
		heroStepsTo( l, l.entrance() );
		assertFalse( "standing on the stairs seals nothing", l.locked );

		heroStepsTo( l, inside( l ) );
		assertTrue( l.locked );
		assertEquals( Terrain.EMPTY_SP, l.map[l.entrance()] );
		assertNotNull( king( l ) );

		heroStepsTo( l, l.entrance() );
		int kings = 0;
		for (Mob m : l.mobs) if (m instanceof RatKingBoss) kings++;
		assertEquals( "he rises once", 1, kings );
	}

	@Test
	public void hisDeathOpensTwoWaysHomeAndEndsHisClaim(){
		RatKingBossLevel l = court();
		heroStepsTo( l, inside( l ) );
		RatKingBoss k = king( l );
		headless( () -> k.die( Dungeon.hero ) );
		assertTrue( Statistics.ratKingSlain );
		//die() opens the court through unseal(), after the banner a scene shows
		headless( l::unseal );

		assertFalse( l.locked );
		assertEquals( Terrain.ENTRANCE, l.map[l.entrance()] );
		assertEquals( 2, l.transitions.size() );
		for (LevelTransition t : l.transitions){
			assertEquals( LevelTransition.Type.REGULAR_ENTRANCE, t.type );
		}
	}

	@Test
	public void aLastStandThatRanOutWhileTheHeroWasAwayEndsHim() throws Exception {
		RatKingBossLevel l = court();
		heroStepsTo( l, inside( l ) );
		RatKingBoss k = king( l );
		k.phase3Notice = true;
		assertNull( Dungeon.hero.buff( RatKingBoss.LastStand.class ) );

		java.lang.reflect.Method act = RatKingBoss.class.getDeclaredMethod( "act" );
		act.setAccessible( true );
		try {
			act.invoke( k );
		} catch (java.lang.reflect.InvocationTargetException e){
			if (!(e.getCause() instanceof NullPointerException)) throw e;
		}

		assertTrue( "he died (die() marks him beaten first)", Statistics.ratKingSlain );
	}

	@Test
	public void everyStairwayGoesBackWhereHeWasMet(){
		RatKingBossLevel l = court();
		RatKingBossLevel.returnDepth = 5;
		RatKingBossLevel.returnBranch = 0;
		RatKingBossLevel.returnPos = 123;
		try {
			l.activateTransition( Dungeon.hero, l.transitions.get( 0 ) );
		} catch (NullPointerException headless){
			//no game to switch scenes in a test: the trip is set up before the switch
		}
		assertEquals( InterlevelScene.Mode.RETURN, InterlevelScene.mode );
		assertEquals( 5, InterlevelScene.returnDepth );
		assertEquals( 0, InterlevelScene.returnBranch );
		assertEquals( 123, InterlevelScene.returnPos );
	}

	@Test
	public void theWayHomeIsKeptInTheSave(){
		RatKingBossLevel l = court();
		RatKingBossLevel.returnDepth = 7;
		RatKingBossLevel.returnBranch = 2;
		RatKingBossLevel.returnPos = 456;
		int versionCode = Game.versionCode;
		Game.versionCode = WarpedPixelDungeon.v4_0_0;
		try {
			Bundle b = new Bundle();
			l.storeInBundle( b );

			RatKingBossLevel.returnDepth = 1;
			RatKingBossLevel.returnBranch = 0;
			RatKingBossLevel.returnPos = -1;
			new RatKingBossLevel().restoreFromBundle( b );
		} finally {
			Game.versionCode = versionCode;
		}
		assertEquals( 7, RatKingBossLevel.returnDepth );
		assertEquals( 2, RatKingBossLevel.returnBranch );
		assertEquals( 456, RatKingBossLevel.returnPos );
	}

	@Test
	public void theKingsDefeatIsKeptInTheSave(){
		Statistics.ratKingSlain = true;
		Bundle b = new Bundle();
		Statistics.storeInBundle( b );
		Statistics.ratKingSlain = false;
		Statistics.restoreFromBundle( b );
		assertTrue( Statistics.ratKingSlain );
	}

	@Test
	public void frostburnSlowsWhoeverBurns(){
		xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat plain = new xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat();
		xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat cold = new xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat();
		headless( () -> xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff.affect( cold,
				xyz.gabriwar.warpedpixeldungeon.actors.buffs.FrostBurn.class ).reignite( cold ) );
		plain.spendToWhole(); cold.spendToWhole();
		float p = spent( plain ), c = spent( cold );
		assertEquals( "eight turns of cold fire halve the pace", 2f * p, c, 1e-3f );
	}

	private static float spent( Mob m ){
		try {
			java.lang.reflect.Method spend = xyz.gabriwar.warpedpixeldungeon.actors.Char.class
					.getDeclaredMethod( "spend", float.class );
			spend.setAccessible( true );
			float before = m.cooldown();
			spend.invoke( m, 1f );
			return m.cooldown() - before;
		} catch (ReflectiveOperationException e){
			throw new AssertionError( e );
		}
	}

	@Test
	public void theHeavyDegradeNullifiesUpgrades(){
		xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Sword sword = new xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Sword();
		sword.level( 7 );
		Dungeon.hero.belongings.backpack.items.add( sword );
		int before = sword.buffedLvl();
		headless( () -> xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff.affect( Dungeon.hero,
				xyz.gabriwar.warpedpixeldungeon.actors.buffs.PowerfulDegrade.class, 5f ) );
		assertNotNull( Dungeon.hero.buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.PowerfulDegrade.class ) );
		assertEquals( "all seven upgrades gone", before - 7, sword.buffedLvl() );
	}

	@Test
	public void aFightLoadedFromASaveHasItsHealthBar(){
		RatKingBossLevel l = court();
		heroStepsTo( l, inside( l ) );
		RatKingBoss k = king( l );
		k.haventSeen = false;
		Bundle b = new Bundle();
		k.storeInBundle( b );
		xyz.gabriwar.warpedpixeldungeon.ui.BossHealthBar.assignBoss( null );
		RatKingBoss loaded = new RatKingBoss();
		loaded.restoreFromBundle( b );
		l.mobs.clear();
		l.mobs.add( loaded );
		assertTrue( xyz.gabriwar.warpedpixeldungeon.ui.BossHealthBar.isAssigned() );
		xyz.gabriwar.warpedpixeldungeon.ui.BossHealthBar.assignBoss( null );
	}
}
