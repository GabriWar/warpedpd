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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.Statistics;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.Room;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.special.PitRoom;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.special.WeakFloorRoom;
import com.watabou.utils.FileUtils;

import java.util.ArrayList;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import static org.junit.Assert.assertNull;
import org.junit.Test;

/**
 * The dungeon's floors as one stack (levels/DungeonStack): a chasm's floor below is built ahead
 * without changing what any floor is or counting an arrival, a fall lands under where it began and
 * goes on through chasms, a living boss's floor stops it, and a weak floor drops into its pit room.
 * The floors are made and entered the way InterlevelScene does it, on a save slot of the test's own.
 */
public class DungeonStackTest {

	private static final int SLOT = 8;

	private Level savedLevel;
	private Hero savedHero;
	private int depth, branch, slot, deepest, version;
	//the floor arrive() entered, as it was made or read, before the arrival touched it
	private static int[] asMade;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void setUp(){
		savedLevel = Dungeon.level;
		savedHero = Dungeon.hero;
		depth = Dungeon.depth;
		branch = Dungeon.branch;
		slot = GamesInProgress.curSlot;
		deepest = Statistics.deepestFloor;
		GamesInProgress.curSlot = SLOT;
		//a floor is stamped with the game's version and one older than 3.1.1 is refused: the tests' is 0
		version = com.watabou.noosa.Game.versionCode;
		com.watabou.noosa.Game.versionCode = xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon.v3_1_1;
		wipe();
	}

	@After
	public void tearDown(){
		wipe();
		Actor.clear();
		DungeonStack.reset();
		DungeonStack.buildsAhead = true;
		Dungeon.generatedLevels.clear();
		Dungeon.level = savedLevel;
		Dungeon.hero = savedHero;
		Dungeon.depth = depth;
		Dungeon.branch = branch;
		GamesInProgress.curSlot = slot;
		com.watabou.noosa.Game.versionCode = version;
		Statistics.deepestFloor = deepest;
	}

	private static void wipe(){
		for (String f : FileUtils.filesInDir( GamesInProgress.gameFolder( SLOT ) )){
			FileUtils.deleteFile( GamesInProgress.gameFolder( SLOT ) + "/" + f );
		}
	}

	private static void start( long seed ){
		wipe();
		DungeonStack.buildsAhead = true;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = seed;
		Dungeon.init();
		Dungeon.level = null;
		Actor.clear();
	}

	//as InterlevelScene.descend: the floor loaded or made, then entered
	private static Level arrive( int d ) throws Exception {
		if (Dungeon.level != null) Dungeon.saveAll();
		Dungeon.depth = d;
		Dungeon.branch = 0;
		Level level = Dungeon.levelHasBeenGenerated( d, 0 ) ? Dungeon.loadLevel( SLOT ) : Dungeon.newLevel();
		//(laid over its cave as it is made: a floor built ahead is saved so)
		DungeonStack.embed( level, d );
		asMade = level.map.clone();
		Dungeon.switchLevel( level, -1 );
		return level;
	}

	private static boolean hasChasm( Level level ){
		for (int t : level.map) if (t == Terrain.CHASM) return true;
		return false;
	}

	private static final long[] SEEDS = { 31337L, 777L, 5L, 99L, 20261212L, 424242L, 1234567L, 86L, 9001L, 3L };

	/**
	 * Building a floor ahead changes no floor: the same seed gives the same maps either way, on
	 * every floor of the dungeon. One seed as a rule; -Dstack.seeds=N (up to 10) walks N of them:
	 *
	 *   ./gradlew core:test --tests '*DungeonStackTest.floorsBuiltAhead*' -Dstack.seeds=10
	 */
	@Test
	public void floorsBuiltAheadAreTheFloorsTheRunWouldHaveHad() throws Exception {
		int seeds = Math.max( 1, Math.min( SEEDS.length, Integer.getInteger( "stack.seeds", 1 ) ) );
		final int last = DungeonStack.LAST;
		for (long seed : java.util.Arrays.copyOf( SEEDS, seeds )){
			//the run walked floor by floor with nothing built ahead, as it always was
			start( seed );
			int[][] plain = new int[last + 1][];
			DungeonStack.buildsAhead = false;
			try {
				for (int d = 1; d <= last; d++){
					arrive( d );
					plain[d] = asMade.clone();
				}
			} finally {
				DungeonStack.buildsAhead = true;
			}
			assertTrue( "nothing was built ahead", DungeonStack.pregenerated.isEmpty() );

			//the same run walked floor by floor
			start( seed );
			int ahead = 0;
			for (int d = 1; d <= last; d++){
				boolean was = DungeonStack.pregenerated.contains( d );
				if (was) ahead++;
				Level level = arrive( d );
				//(floor 1 has cells no seed decides - made twice the same way it differs there too - and
				//is never built ahead: nothing lies over it)
				if (d > 1) assertArrayEquals( "seed " + seed + " floor " + d + (was ? " (built ahead)" : ""), plain[d], asMade );
				else assertEquals( plain[d].length, asMade.length );
				assertTrue( "an arrival, built ahead or not", Dungeon.firstArrival );
				assertEquals( "the deepest floor is the one he stands on", d, Statistics.deepestFloor );
				assertFalse( DungeonStack.pregenerated.contains( d ) );
				if (hasChasm( level ) && d < DungeonStack.LAST){
					assertNotNull( "a chasm's floor has the floor below", DungeonStack.plan( d + 1 ) );
					assertFalse( "which the hero has not arrived on", Dungeon.levelHasBeenGenerated( d + 1, 0 ) );
				}
			}
			System.out.println( "seed " + seed + ": " + ahead + " of " + last + " floors were built ahead" );
		}
	}

	/** Every chasm cell shows ground: the first floor below that is not a chasm there. */
	@Test
	public void aChasmShowsTheGroundUnderIt() throws Exception {
		int shown = 0, floors = 0, cells = 0, open = 0;
		for (long seed = 1; seed <= 6 && floors < 6; seed++){
			start( seed * 104729L );
			for (int d = 1; d <= 9; d++){
				Level level = arrive( d );
				if (!hasChasm( level )) continue;
				floors++;
				DungeonStack.Plan top = DungeonStack.plan( d );
				for (int c = 0; c < level.length(); c++){
					if (level.map[c] != Terrain.CHASM){
						assertFalse( "only a chasm looks down", level.seesBelow( c ) );
						continue;
					}
					cells++;
					int wx = top.ox + c % top.w, wy = top.oy + c / top.w;
					//the ground under it: the first floor down that is no chasm there
					boolean ground = false;
					for (int b = d + 1; b <= DungeonStack.LAST; b++){
						DungeonStack.Plan p = DungeonStack.plan( b );
						assertNotNull( "seed " + seed + " floor " + d + ": floor " + b + " under a chasm is built", p );
						if (p.terrain( wx, wy ) != Terrain.CHASM){
							ground = true;
							if (!DungeonStack.rock( p.terrain( wx, wy ) )) open++;
							break;
						}
					}
					assertEquals( "seed " + seed + " floor " + d + " cell " + c, ground, level.seesBelow( c ) );
					if (ground) shown++;
				}
			}
		}
		assertTrue( "floors with chasms were met: " + floors, floors >= 3 );
		System.out.println( "chasm cells: " + cells + ", showing the floor below: " + shown + ", open ground of it: " + open );
		assertEquals( "every chasm shows the floor below", cells, shown );
		assertTrue( "and most of them open ground, not rock (the floors are slid for it): " + open + " of " + cells, open * 2 > cells );
	}

	/** -Dstack.dump=DIR: floors with chasms written out for tools/stack_preview.py to draw. */
	@Test
	public void dumpViews() throws Exception {
		String dir = System.getProperty( "stack.dump" );
		if (dir == null) return;
		int n = 0;
		for (long seed = 1; seed <= 8 && n < 8; seed++){
			start( seed * 104729L );
			for (int d = 1; d <= 24 && n < 8; d++){
				Level level = arrive( d );
				DungeonStack.View v = DungeonStack.view( level, d );
				if (v == null) continue;
				int shown = 0;
				for (int c = 0; c < level.length(); c++) if (level.seesBelow( c )) shown++;
				if (shown < 12) continue;
				StringBuilder sb = new StringBuilder( "{" );
				sb.append( "\"depth\":" ).append( d ).append( ",\"w\":" ).append( level.width() ).append( ",\"h\":" ).append( level.height() );
				int[] top = new int[level.length()];
				for (int c = 0; c < top.length; c++){
					int t = level.map[c];
					if (t == Terrain.CHASM){
						int chasm = xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet.stitchChasmTile( c > level.width() ? level.map[c - level.width()] : -1 );
						top[c] = level.seesBelow( c ) ? xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet.pitFace( chasm ) : chasm;
						if (level.seesBelow( c ) && top[c] == xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet.CHASM) top[c] = -1;
					} else if (t == Terrain.WATER){
						top[c] = -2;
					} else {
						Integer flat = xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet.directFlatVisuals.get( t );
						Integer direct = xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet.directVisuals.get( t );
						top[c] = flat != null ? flat : direct != null ? direct : 0;
					}
				}
				sb.append( ",\"top\":" ).append( java.util.Arrays.toString( top ) );
				sb.append( ",\"shade\":" ).append( java.util.Arrays.toString( v.shade ) );
				sb.append( ",\"layers\":[" );
				for (int l = 0; l < DungeonStack.LAYERS; l++){
					if (l > 0) sb.append( "," );
					sb.append( "{\"depth\":" ).append( v.depth[l] ).append( ",\"tiles\":" ).append( java.util.Arrays.toString( v.tiles[l] ) )
							.append( ",\"shores\":" ).append( java.util.Arrays.toString( v.shores[l] ) ).append( "}" );
				}
				sb.append( "]}" );
				java.nio.file.Files.createDirectories( java.nio.file.Paths.get( dir ) );
				java.nio.file.Files.write( java.nio.file.Paths.get( dir, "stack_" + n + "_d" + d + ".json" ), sb.toString().getBytes() );
				System.out.println( "dumped floor " + d + " of seed " + seed + ": " + shown + " cells show ground" );
				n++;
			}
		}
	}

	/** A fall lands under where it began, on ground the floor's entrance can be walked to from. */
	@Test
	public void aFallLandsUnderWhereItBegan() throws Exception {
		int falls = 0, exact = 0, through = 0;
		for (long seed = 1; seed <= 12 && falls < 8; seed++){
			start( seed * 7919L );
			for (int d = 1; d <= 8 && falls < 8; d++){
				Level level = arrive( d );
				if (Dungeon.bossLevel( d + 1 )) continue;
				int from = -1;
				for (int c = 0; c < level.length() && from == -1; c++){
					if (level.map[c] == Terrain.CHASM && !(((RegularLevel) level).room( c ) instanceof WeakFloorRoom)) from = c;
				}
				if (from == -1) continue;
				DungeonStack.Plan top = DungeonStack.plan( d );
				int wx = top.ox + from % top.w, wy = top.oy + from / top.w;
				//the floors the fall goes through: every one that is a chasm under him
				int lands = d + 1;
				while (lands < DungeonStack.LAST && !Dungeon.bossLevel( lands )
						&& DungeonStack.plan( lands ).terrain( wx, wy ) == Terrain.CHASM) lands++;

				//as InterlevelScene.fall
				Dungeon.saveAll();
				DungeonStack.fallFrom = from;
				Level below = DungeonStack.fall( false );
				assertNotNull( below );
				assertEquals( "seed " + seed + " from floor " + d, lands, Dungeon.depth );
				assertEquals( lands - d, DungeonStack.floorsFallen );
				if (lands - d > 1) through++;
				int cell = DungeonStack.landingCell;
				Dungeon.switchLevel( below, cell );
				falls++;
				if (Dungeon.bossLevel( lands )){
					assertTrue( DungeonStack.stoppedByMagic );
					assertEquals( below.entrance(), Dungeon.hero.pos );
				} else {
					assertEquals( cell, Dungeon.hero.pos );
					assertTrue( "open ground", below.passable[cell] && below.map[cell] != Terrain.CHASM );
					DungeonStack.Plan p = DungeonStack.plan( lands );
					int under = p.cell( wx, wy );
					int dx = cell % p.w - (wx - p.ox), dy = cell / p.w - (wy - p.oy);
					//straight under him when that cell can be stood on and walked out of
					if (under == cell) exact++;
					else assertTrue( "seed " + seed + " floor " + lands + ": the cell under him is no landing, or this is no nearer one",
							under == -1 || !below.passable[under] || below.traps.get( under ) != null
								|| below.findMob( under ) != null || below.getTransition( under ) != null
								|| !walkable( below, under ) );
					assertTrue( "it can be walked out of", walkable( below, cell ) );
					assertTrue( "near where he fell: " + dx + "," + dy, Math.abs( dx ) < p.w && Math.abs( dy ) < p.h );
				}
				d = lands;
				DungeonStack.floorsFallen = 0;
				DungeonStack.stoppedByMagic = false;
			}
		}
		System.out.println( "falls: " + falls + ", straight under: " + exact + ", through more than one floor: " + through );
		assertTrue( "falls were made: " + falls, falls >= 5 );
	}

	//can the floor's entrance be walked to from this cell?
	private static boolean walkable( Level level, int cell ){
		com.watabou.utils.PathFinder.setMapSize( level.width(), level.height() );
		com.watabou.utils.PathFinder.buildDistanceMap( level.entrance(), level.passable );
		return com.watabou.utils.PathFinder.distance[cell] != Integer.MAX_VALUE;
	}

	/** A living boss's floor ends the fall at its entrance; a dead boss's floor is ground like any other. */
	@Test
	public void aLivingBossStopsTheFall() throws Exception {
		start( 4242L );
		for (int d = 1; d <= 4; d++) arrive( d );
		Level four = Dungeon.level;
		int from = four.randomRespawnCell( null );
		Dungeon.saveAll();
		DungeonStack.fallFrom = from;
		Level boss = DungeonStack.fall( false );
		assertEquals( 5, Dungeon.depth );
		assertTrue( "the boss lives: its magic ends the fall", DungeonStack.stoppedByMagic );
		assertEquals( boss.entrance(), DungeonStack.landingCell );
		Dungeon.switchLevel( boss, DungeonStack.landingCell );

		//the boss dead (the run's score has its kill): the same fall lands under where it began
		Statistics.bossScores[0] = 1000;
		try {
			arrive( 4 );
			Dungeon.saveAll();
			DungeonStack.fallFrom = from;
			boss = DungeonStack.fall( false );
			assertEquals( 5, Dungeon.depth );
			assertFalse( DungeonStack.stoppedByMagic );
			assertTrue( boss.passable[DungeonStack.landingCell] );
			Dungeon.switchLevel( boss, DungeonStack.landingCell );
		} finally {
			Statistics.bossScores[0] = 0;
		}
	}

	/** The pit room lies under the weak floor that drops into it, and that fall lands in it. */
	@Test
	public void aWeakFloorDropsIntoItsPitRoom() throws Exception {
		int found = 0;
		for (long seed = 1; seed <= 60 && found < 2; seed++){
			start( seed * 15485863L );
			for (int d = 1; d <= 9 && found < 2; d++){
				Level level = arrive( d );
				Room weak = null;
				for (Room r : ((RegularLevel) level).rooms()) if (r instanceof WeakFloorRoom) weak = r;
				if (weak == null) continue;
				int from = -1;
				for (int c = 0; c < level.length() && from == -1; c++){
					if (level.map[c] == Terrain.CHASM && ((RegularLevel) level).room( c ) == weak) from = c;
				}
				assertTrue( from != -1 );
				DungeonStack.Plan top = DungeonStack.plan( d ), under = DungeonStack.plan( d + 1 );
				assertNotNull( "the weak floor's chasm has the floor below built", under );

				Dungeon.saveAll();
				DungeonStack.fallFrom = from;
				Level below = DungeonStack.fall( true );
				assertEquals( d + 1, Dungeon.depth );
				Room pit = null;
				for (Room r : ((RegularLevel) below).rooms()) if (r instanceof PitRoom) pit = r;
				assertNotNull( "seed " + seed + " floor " + (d + 1) + " has the pit room", pit );
				int cell = DungeonStack.landingCell;
				assertTrue( "the fall lands in the pit room", ((RegularLevel) below).room( cell ) == pit );
				//the two rooms' centres over each other, in the world's cells
				DungeonStack.Plan p = DungeonStack.plan( d + 1 );
				assertEquals( top.ox + (weak.left + weak.right) / 2, p.ox + (pit.left + pit.right) / 2 );
				assertEquals( top.oy + (weak.top + weak.bottom) / 2, p.oy + (pit.top + pit.bottom) / 2 );
				Dungeon.switchLevel( below, cell );
				found++;
				d++;
			}
		}
		assertTrue( "weak floors were met: " + found, found >= 1 );
	}

	/** The floors built ahead are the save's to keep: a game saved and loaded still knows them. */
	@Test
	public void theSaveKeepsTheFloorsBuiltAhead() throws Exception {
		start( 31337L );
		int d = 1;
		while (d <= 12 && DungeonStack.pregenerated.isEmpty()) arrive( d++ );
		assertFalse( "a floor was built ahead", DungeonStack.pregenerated.isEmpty() );
		int ahead = DungeonStack.pregenerated.get( 0 );
		Dungeon.saveAll();
		DungeonStack.reset();
		Dungeon.loadGame( SLOT );
		assertTrue( DungeonStack.pregenerated.contains( ahead ) );
		assertNotNull( "its plan is read from its file", DungeonStack.plan( ahead ) );
	}

	/** A few walls of a floor a cave lies behind are cracked; a blast that breaks one leaves a way
	 *  onto that cave cell, once. */
	private static long world(){
		return xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel.worldSeedOf( Dungeon.seed );
	}

	/** The dungeon is dropped on the cave: nothing of the floor changes, the rock round and between
	 *  its rooms is the cave slice's own ground, cell for world cell. */
	@Test
	public void aFloorIsLaidOverItsCaveAndIsOtherwiseItself() throws Exception {
		int m = DungeonStack.MARGIN;
		for (int d : new int[]{ 1, 2, 3, 4, 6 }){
			start( 20261212L );
			DungeonStack.embedded = false;
			DungeonStack.buildsAhead = false;
			Level plain = null;
			for (int i = 1; i <= d; i++) plain = arrive( i );
			int[] was = plain.map.clone();
			int pw = plain.width(), ph = plain.height();

			start( 20261212L );
			DungeonStack.buildsAhead = false;
			Level level = null;
			for (int i = 1; i <= d; i++) level = arrive( i );
			assertNotNull( "floor " + d + " lies over its cave", level.cave );
			assertEquals( pw + 2 * m, level.width() );
			assertEquals( ph + 2 * m, level.height() );
			DungeonStack.Plan p = DungeonStack.plan( d );
			int caveOpen = 0, skeleton = 0;
			for (int y = 0; y < level.height(); y++){
				for (int x = 0; x < level.width(); x++){
					int c = x + y * level.width();
					boolean inside = x >= m && y >= m && x < m + pw && y < m + ph;
					int old = inside ? was[(x - m) + (y - m) * pw] : plain.map[0];
					//(the rooms and corridors are the same; what is strewn in them is rolled over a
					//wider floor, so water, grass and wall ornaments fall differently)
					boolean rock = level.map[c] == Terrain.WALL || level.map[c] == Terrain.WALL_DECO;
					//(a floor of the void has void for rock: beyond its own outline that is rock again)
					boolean wasRock = old == Terrain.WALL || old == Terrain.WALL_DECO
							|| (old == Terrain.CHASM && (x < m || y < m || x >= m + pw || y >= m + ph));
					if (!level.cave[c]){
						assertEquals( "floor " + d + ": the dungeon's own cell " + x + "," + y + " is rock or open as it was made", wasRock, rock );
						skeleton++;
						continue;
					}
					assertTrue( "only rock gave way to the cave", wasRock );
					old = Terrain.WALL;
					if (x == 0 || y == 0 || x == level.width() - 1 || y == level.height() - 1){
						assertEquals( Terrain.WALL, level.map[c] );
						continue;
					}
					int cave = DungeonStack.caveTerrain( world(), d, p.ox + x, p.oy + y );
					assertEquals( "floor " + d + ": the cave's own ground at " + x + "," + y + " (was " + was[Math.max(0,Math.min(was.length-1,(x - m) + (y - m) * pw))] + ", inside " + inside + ")", cave == Terrain.WALL ? old : cave, level.map[c] );
					if (level.passable[c]) caveOpen++;
				}
			}
			assertTrue( "the floor is there", skeleton > 200 );
			assertTrue( "floor " + d + ": open cave lies round it (" + caveOpen + ")", caveOpen > 100 );
			//no cave cell touches the dungeon's open ground: a wall always stands between
			for (int c = level.width(); c < level.length() - level.width(); c++){
				if (level.cave[c] || level.map[c] == Terrain.WALL || level.map[c] == Terrain.WALL_DECO) continue;
				for (int n : PathFinder.NEIGHBOURS8) assertFalse( "floor " + d + ": the floor is open to the cave at " + c, level.cave[c + n] );
			}
			System.out.println( "floor " + d + ": " + level.width() + "x" + level.height() + ", open cave cells " + caveOpen
					+ ", cracks " + DungeonStack.cracks( level ).size() );
		}
	}

	/** A wall with the floor on one side and open cave on the other is cracked; a bomb opens it and
	 *  the hero can walk out to where the floor's level ends. */
	@Test
	public void aCrackedWallBlastedLetsTheHeroOutIntoTheCave() throws Exception {
		start( 20261212L );
		int opened = 0, floors = 0;
		for (int d = 1; d <= 9 && opened < 3; d++){
			Level level = arrive( d );
			if (level.cave == null) continue;
			floors++;
			int w = level.width();
			for (int c : DungeonStack.cracks( level )){
				assertEquals( "a crack is a wall", Terrain.WALL, level.map[c] );
				boolean between = false;
				for (int n : new int[]{ -w, 1, w, -1 }){
					between |= !level.cave[c + n] && level.passable[c + n] && level.cave[c - n] && level.passable[c - n];
				}
				assertTrue( "floor " + d + ": the floor on one side of " + c + ", open cave on the other", between );
			}
			PathFinder.setMapSize( level.width(), level.height() );
			PathFinder.buildDistanceMap( level.entrance(), level.passable );
			for (int c = 0; c < level.length(); c++){
				if (level.cave[c] && level.passable[c]) assertEquals( "floor " + d + ": no cave is open to the floor before a wall falls",
						Integer.MAX_VALUE, PathFinder.distance[c] );
			}
			java.util.ArrayList<Integer> cracks = DungeonStack.cracks( level );
			if (cracks.isEmpty()) continue;
			int c = cracks.get( 0 ), side = -1;
			for (int n : new int[]{ -w, 1, w, -1 }) if (!level.cave[c + n] && level.passable[c + n]) side = c + n;
			java.util.Arrays.fill( level.heroFOV, false );
			new xyz.gabriwar.warpedpixeldungeon.items.bombs.Bomb().explode( side );
			assertTrue( "floor " + d + ": the wall is down", level.passable[c] );
			assertFalse( "its mark with it", DungeonStack.cracks( level ).contains( c ) );
			PathFinder.buildDistanceMap( level.entrance(), level.passable );
			int out = 0;
			for (int i = 0; i < level.length(); i++){
				if (level.cave[i] && level.passable[i] && PathFinder.distance[i] != Integer.MAX_VALUE) out++;
			}
			assertTrue( "floor " + d + ": the cave beyond is walked (" + out + " cells)", out > 0 );
			opened++;
		}
		assertTrue( "cracked walls on the first floors (" + opened + " of " + floors + ")", opened >= 2 );
	}

	/** The cave slice wears the floor: its window has the floor's ground where the floor stands, the
	 *  floors down to it are built for that, and a hero there is the floor's. */
	@Test
	public void theCaveSliceWearsItsFloor() throws Exception {
		start( 20261212L );
		int d = 3;
		assertNull( "floor " + d + " is not built yet", DungeonStack.plan( d ) );
		DungeonStack.standFor( xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.depthOf( -d ), 0 );
		DungeonStack.Plan p = DungeonStack.plan( d );
		assertNotNull( "the floors down to the slice's own stand before it is walked", p );
		for (int i = 1; i <= d; i++) assertNotNull( DungeonStack.plan( i ) );
		int W = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.WIDTH;
		xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.Window win =
				xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.generate( world(), -d, p.ox - 10, p.oy - 10, 0f );
		int e = DungeonStack.EDGE, same = 0, open = 0;
		for (int y = e; y < p.h - e; y++){
			for (int x = e; x < p.w - e; x++){
				int wx = x + 10, wy = y + 10;
				if (wx <= 0 || wy <= 0 || wx >= W - 1 || wy >= xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.HEIGHT - 1) continue;
				int t = win.terrain[wx + wy * W], f = p.map[x + y * p.w];
				if (!p.cave[x + y * p.w]){
					assertEquals( "the floor's own rooms and walls are solid on the slice at " + x + "," + y, Terrain.WALL, t );
				} else if ((Terrain.flags[f] & Terrain.PASSABLE) != 0){
					assertTrue( "the cave's open ground is open on both at " + x + "," + y, (Terrain.flags[t] & Terrain.PASSABLE) != 0 );
					open++;
				} else {
					assertEquals( "the cave's rock is rock on both", Terrain.WALL, t );
				}
				assertEquals( "no way between slices in the floor's ground", xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.LINK_NONE, win.link[wx + wy * W] );
				assertEquals( "no ore", 0, win.veins[wx + wy * W] );
				same++;
			}
		}
		assertTrue( same > 1000 && open > 100 );
		assertEquals( "deep in the floor's ground", d, DungeonStack.floorAt( -d, p.ox + p.w / 2, p.oy + p.h / 2 ) );
		assertEquals( "from its first own cell in", d, DungeonStack.floorAt( -d, p.ox + e, p.oy + p.h / 2 ) );
		assertEquals( "its outer cells are the slice's", 0, DungeonStack.floorAt( -d, p.ox + e - 1, p.oy + p.h / 2 ) );
		assertEquals( "no other slice", 0, DungeonStack.floorAt( -d - 1, p.ox + p.w / 2, p.oy + p.h / 2 ) );
		//the floor's outer cells seen from the floor are the slice's ground too
		Level level = arrive( d );
		int row = (level.height() / 2) * level.width();
		assertTrue( "the hero is handed to the slice two cells before its ground ends", DungeonStack.edge( level, e - 3 + row ) );
		assertFalse( "and not on the cells the slice hands him back from", DungeonStack.edge( level, e + row ) );
		assertFalse( DungeonStack.edge( level, level.entrance() ) );
		//in from the slice onto a wall or a pocket shut in between rooms: set down on cave ground that runs out to the slice
		for (int c : new int[]{ level.entrance(), e + row, level.width() / 2 + row }){
			DungeonStack.arrival = c;
			int at = DungeonStack.takeArrival( level );
			assertTrue( "an arrival from the slice stands on the cave's ground", at >= 0 && level.cave[at] && level.passable[at] );
			assertFalse( DungeonStack.edge( level, at ) );
			PathFinder.setMapSize( level.width(), level.height() );
			PathFinder.buildDistanceMap( at, level.passable );
			boolean out = false;
			for (int i = 0; i < level.length(); i++) out |= PathFinder.distance[i] != Integer.MAX_VALUE && DungeonStack.edge( level, i );
			assertTrue( "and can walk out to the slice from " + at, out );
		}
	}

	/** A boss floor is no part of its slice; a run begun before all this keeps its dungeon. */
	@Test
	public void bossFloorsAndOlderRunsAreLeftAlone() throws Exception {
		start( 20261212L );
		assertTrue( DungeonStack.embeds( 4, 0 ) );
		assertFalse( DungeonStack.embeds( 5, 0 ) );
		assertFalse( DungeonStack.embeds( 4, 1 ) );
		Bundle b = new Bundle();
		DungeonStack.storeInBundle( b );
		DungeonStack.restoreFromBundle( b );
		assertTrue( "kept by the save", DungeonStack.embedded );
		DungeonStack.restoreFromBundle( new Bundle() );
		assertFalse( "a save without it is an older run", DungeonStack.embedded );
		assertEquals( 0, DungeonStack.margin() );
		Level level = arrive( 1 );
		assertNull( level.cave );
	}

	/** The world's other dungeons stand in the caves as the main one does: the Nth floor of a
	 *  barrow in slice -N, under its own stairway, built before the hero finds it. */
	@Test
	public void aBarrowStandsInTheCavesUnderItsStairway() throws Exception {
		start( 20261212L );
		long ws = world();
		int bx = 0, by = 0;
		boolean found = false;
		for (int r = 1; r <= 12 && !found; r++){
			for (int sy = -r; sy <= r && !found; sy++){
				for (int sx = -r; sx <= r && !found; sx++){
					if (xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteType( ws, sx, sy )
							!= xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.Site.DUNGEON) continue;
					//(one well clear of the main dungeon: floors that would run into each other are not shared)
					if (Math.abs( xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteX( ws, sx, sy ) - DungeonStack.ANCHOR_X ) < 400
							&& Math.abs( xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteY( ws, sx, sy ) - DungeonStack.ANCHOR_Y ) < 400) continue;
					bx = sx; by = sy; found = true;
				}
			}
		}
		assertTrue( "a barrow within twelve sectors of the town", found );
		int gx = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteX( ws, bx, by );
		int gy = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteY( ws, bx, by );
		assertNull( "not opened yet", xyz.gabriwar.warpedpixeldungeon.levels.Delves.bySector( bx, by ) );
		java.lang.reflect.Field pending = xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel.class.getDeclaredField( "pendingArrival" );
		pending.setAccessible( true );
		try {
			//the hero is about to come out on slice -2 a little way from its stairway (no Amulet on him)
			xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel.arriveAt( gx + 40, gy );
			DungeonStack.standFor( xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.depthOf( -2 ), 0 );
		} finally {
			pending.setBoolean( null, false );
		}
		xyz.gabriwar.warpedpixeldungeon.levels.Delves.Entry e = xyz.gabriwar.warpedpixeldungeon.levels.Delves.bySector( bx, by );
		assertNotNull( "the barrow stands before it is found", e );
		int d = e.depthOf( 1 );
		assertEquals( "its second floor is slice -2's", -2, DungeonStack.slice( d, e.branch ) );
		DungeonStack.Plan p = DungeonStack.plan( d, e.branch );
		assertNotNull( "built", p );
		assertNotNull( "and laid over the cave", p.cave );
		assertEquals( "under its stairway", gx, p.ox + p.w / 2 );
		assertEquals( gy, p.oy + p.h / 2 );
		assertEquals( "the slice hands a hero there to it", d, DungeonStack.floorAt( -2, gx, gy ) );
		assertEquals( "and to no floor a little way off", 0, DungeonStack.floorAt( -2, gx + p.w, gy ) );
		assertEquals( "nor on another slice", 0, DungeonStack.floorAt( -3, gx, gy ) );
		DungeonStack.Stamp st = DungeonStack.stampAt( -2, gx, gy );
		assertEquals( e.branch, st.branch );
		//the main dungeon's floor 2 stands in the same slice, under the town
		DungeonStack.Plan main = DungeonStack.plan( 2 );
		assertNotNull( main );
		assertEquals( 2, DungeonStack.floorAt( -2, main.ox + main.w / 2, main.oy + main.h / 2 ) );
		assertEquals( 0, DungeonStack.stampAt( -2, main.ox + main.w / 2, main.oy + main.h / 2 ).branch );

		//the hero walks in from the slice: the floor built ahead is the floor he gets
		Dungeon.depth = d;
		Dungeon.branch = e.branch;
		Level level = Dungeon.newLevel();
		assertNotNull( level.cave );
		assertEquals( p.w, level.width() );
		DungeonStack.arrival = p.w / 2 + (p.h / 2) * p.w;
		int at = DungeonStack.takeArrival( level );
		assertTrue( "set down on the cave's ground", at >= 0 && level.cave[at] && level.passable[at] );
		int open = 0;
		for (int c = 0; c < level.length(); c++) if (level.cave[c] && level.passable[c]) open++;
		System.out.println( "barrow at sector " + bx + "," + by + ": floor " + d + " of branch " + e.branch + ", " + level.width() + "x" + level.height()
				+ ", open cave cells " + open + ", cracks " + DungeonStack.cracks( level ).size() );
		//its own walls are sealed against a blast until the hero carries the Amulet; the cave's rock is not
		Dungeon.level = level;
		int wall = -1, rock = -1;
		for (int c = 0; c < level.length(); c++){
			if (level.map[c] != Terrain.WALL) continue;
			if (!level.cave[c] && wall == -1) wall = c;
			if (level.cave[c] && rock == -1) rock = c;
		}
		assertTrue( "the barrow's wall is sealed", DungeonStack.sealed( level, wall ) );
		assertFalse( "the cave's rock is not", DungeonStack.sealed( level, rock ) );
		new xyz.gabriwar.warpedpixeldungeon.items.Amulet().collect( Dungeon.hero.belongings.backpack );
		assertFalse( "the Amulet weakens the seal", DungeonStack.sealed( level, wall ) );
		Dungeon.level = null;
		Dungeon.branch = 0;
		assertFalse( "the main dungeon has no seal", DungeonStack.sealed( arrive( 1 ), 0 ) );
	}

	/** (Here for the floor this class knows how to enter.) A disarming trap on a floor with no cell
	 *  to send the weapon to gives up: it searched for good, and the game froze (a player's report). */
	@Test(timeout = 20000)
	public void aDisarmingTrapWithNowhereToSendTheWeaponGivesUp() throws Exception {
		start( 20261212L );
		Level level = arrive( 3 );
		Dungeon.hero.pos = level.entrance();
		xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Sword sword = new xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Sword();
		Dungeon.hero.belongings.weapon = sword;
		//every cell in the hero's sight: randomRespawnCell has none to give
		java.util.Arrays.fill( level.heroFOV, true );
		assertEquals( -1, level.randomRespawnCell( null ) );
		xyz.gabriwar.warpedpixeldungeon.levels.traps.DisarmingTrap trap = new xyz.gabriwar.warpedpixeldungeon.levels.traps.DisarmingTrap();
		trap.pos = Dungeon.hero.pos;
		trap.activate();
		assertTrue( "the weapon stays in hand", Dungeon.hero.belongings.weapon == sword );
	}

	/** (Here for the run this class knows how to start.) A potion of harvest turns only plain
	 *  ground into soil: shattered on the stairs, it leaves them (a player's softlock report). */
	@Test
	public void aPotionOfHarvestLeavesTheStairs() throws Exception {
		start( 20261214L );
		Level level = arrive( 3 );
		int exit = level.exit();
		int was = level.map[exit];
		new xyz.gabriwar.warpedpixeldungeon.items.potions.PotionOfHarvest().shatter( exit );
		assertEquals( "the stairs stay", was, level.map[exit] );
		boolean soil = false;
		for (int i : PathFinder.NEIGHBOURS8){
			int t = level.map[exit + i];
			if (t == Terrain.SOIL_CORNWHEAT || t == Terrain.SOIL_WATERWHEAT
					|| t == Terrain.SOIL_STRAWWHEAT || t == Terrain.SOIL_GREENWHEAT) soil = true;
			else assertTrue( "nothing but plain ground turns", asMade[exit + i] == t );
		}
		assertTrue( "the plain ground around turns to soil", soil );
	}

	/** (Here for the run this class knows how to start.) The norn-stone altar stands in the church
	 *  and keeps there through a save. (Its forging is not run here: its sparks need a scene.) */
	@Test
	public void theChurchHasTheAltar() throws Exception {
		start( 20261214L );
		Dungeon.depth = 1;
		Dungeon.branch = 6;
		Level church = Dungeon.newLevel();
		assertTrue( church instanceof TownChurchLevel );
		Dungeon.level = church;
		Bundle b = new Bundle();
		b.put( "level", church );
		church = (Level) b.get( "level" );
		Dungeon.level = church;
		xyz.gabriwar.warpedpixeldungeon.actors.blobs.Alter alter = (xyz.gabriwar.warpedpixeldungeon.actors.blobs.Alter)
				church.blobs.get( xyz.gabriwar.warpedpixeldungeon.actors.blobs.Alter.class );
		assertNotNull( "the altar is in the church", alter );
		assertEquals( 1, alter.cur[TownChurchLevel.NORN_ALTAR] );
	}

	/** (Here for the run this class knows how to start.) Every Sokoban portal, a switch set or
	 *  not, sends the hero to a cell that takes him and is no portal itself. Such a far side
	 *  is often out of a walk's reach, which is why the portal teleports across
	 *  (ScrollOfTeleportation.teleportAcross): through teleportToLocation they all refused. */
	@Test
	public void everySokobanPortalLandsTheHero() throws Exception {
		start( 20261214L );
		int unreachable = 0, portals = 0;
		for (int d : new int[]{ 51, 52, 53, 54, 66 }){
			Level level = arrive( d );
			int[] spots = (int[]) level.getClass().getField( "teleportspots" ).get( level );
			java.util.List<Integer> dests = new ArrayList<>();
			for (int v : (int[]) level.getClass().getField( "destinationspots" ).get( level )) dests.add( v );
			for (int v : (int[]) level.getClass().getField( "destinationassign" ).get( level )) dests.add( v );
			for (int i = 0; i < spots.length; i++){
				if (spots[i] <= 0) continue;
				PathFinder.buildDistanceMap( spots[i], com.watabou.utils.BArray.or( level.passable, level.avoid, null ) );
				for (int dest : dests){
					if (dest <= 0) continue;
					portals++;
					String at = level.getClass().getSimpleName() + " portal " + spots[i] + " -> " + dest;
					assertTrue( at + ": the far side takes him", level.passable[dest] || level.avoid[dest] );
					assertFalse( at + ": no portal on the far side", level.map[dest] == Terrain.PORT_WELL );
					if (PathFinder.distance[dest] == Integer.MAX_VALUE) unreachable++;
				}
			}
		}
		assertTrue( "portals checked", portals > 0 );
		assertTrue( "some far sides lie out of a walk's reach (the bug this guards)", unreachable > 0 );
	}

	/** (Here for the run this class knows how to start.) The first potion of strength of a run
	 *  gives two points, the next ones one; every tenth level gives one. */
	@Test
	public void theFirstStrengthPotionGivesTwoAndEveryTenthLevelOne(){
		start( 20261213L );
		Hero hero = Dungeon.hero;
		int str = hero.STR;
		xyz.gabriwar.warpedpixeldungeon.items.potions.PotionOfStrength.strengthen( hero );
		assertEquals( "the first gives two", str + 2, hero.STR );
		xyz.gabriwar.warpedpixeldungeon.items.potions.PotionOfStrength.strengthen( hero );
		assertEquals( "the second gives one", str + 3, hero.STR );
		str = hero.STR;
		while (hero.lvl < 9) hero.earnExp( hero.maxExp(), getClass() );
		assertEquals( "nothing before the tenth level", str, hero.STR );
		while (hero.lvl < 20) hero.earnExp( hero.maxExp(), getClass() );
		assertEquals( "one at level 10, one at level 20", str + 2, hero.STR );
		//a potion of muscle's point is a buff: one point, however many are drunk, and none for good
		int shown = hero.STR();
		for (int i = 0; i < 2; i++){
			xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff.prolong( hero,
					xyz.gabriwar.warpedpixeldungeon.actors.buffs.MuscleTonic.class,
					xyz.gabriwar.warpedpixeldungeon.actors.buffs.MuscleTonic.DURATION );
		}
		assertEquals( "one point while it lasts", shown + 1, hero.STR() );
		assertEquals( "none of it permanent", str + 2, hero.STR );
		hero.buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.MuscleTonic.class ).detach();
		assertEquals( "gone with the buff", shown, hero.STR() );
	}
}
