package xyz.gabriwar.warpedpixeldungeon.levels;

import com.watabou.utils.PathFinder;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroAction;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.Blacksmith;
import xyz.gabriwar.warpedpixeldungeon.items.Generator;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.Artifact;
import xyz.gabriwar.warpedpixeldungeon.items.quest.Pickaxe;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.PerHeroStore;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dark gold from the walls of the caves and the mines, and the teleports that count up in floors. */
public class DarkGoldVeinsTest {

	private int depth, branch;
	private Level level;
	private boolean deep;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void setUp(){
		depth = Dungeon.depth; branch = Dungeon.branch; level = Dungeon.level; deep = WorldLayers.deep;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.seed = 0x0771L;
		Dungeon.init();
	}

	@After
	public void tearDown(){
		Dungeon.depth = depth; Dungeon.branch = branch; Dungeon.level = level;
		WorldLayers.deep = deep; //Dungeon.init sets it for its run
		Actor.clear();
	}

	private static Level floor( int depth ){
		Dungeon.depth = depth; Dungeon.branch = 0;
		Actor.clear();
		Dungeon.level = Dungeon.newLevel();
		Dungeon.hero.pos = Dungeon.level.entrance();
		Dungeon.hero.fieldOfView = new boolean[Dungeon.level.length()];
		return Dungeon.level;
	}

	@SuppressWarnings("unchecked")
	private static void smithsJobDone() throws Exception {
		Field f = Blacksmith.Quest.class.getDeclaredField( "progress" );
		f.setAccessible( true );
		Blacksmith.Quest.HeroProgress hp = new Blacksmith.Quest.HeroProgress();
		hp.heroId = Dungeon.hero.id();
		hp.given = hp.completed = true;
		((PerHeroStore<Blacksmith.Quest.HeroProgress>) f.get( null )).put( hp );
	}

	//the veins the hero can stand beside
	private static int[] veins( Level l ){
		PathFinder.setMapSize( l.width(), l.height() );
		PathFinder.buildDistanceMap( l.entrance(), l.passable );
		int[] reach = PathFinder.distance.clone();
		int n = 0;
		int[] found = new int[l.length()];
		for (int i = 0; i < l.length(); i++){
			if (!Dungeon.hero.darkGoldVein( i )) continue;
			for (int o : PathFinder.NEIGHBOURS8){
				if (reach[i + o] != Integer.MAX_VALUE){ found[n++] = i; break; }
			}
		}
		return Arrays.copyOf( found, n );
	}

	@Test
	public void theCavesVeinsOpenOnceTheSmithsJobIsDone() throws Exception {
		int total = 0;
		for (int d = 11; d <= 14; d++){
			assertEquals( "before the job", 0, veins( floor( d ) ).length );
		}
		smithsJobDone();
		for (int d = 11; d <= 14; d++) total += veins( floor( d ) ).length;
		assertTrue( "one reinforcing's worth in the caves: " + total, total >= 50 );
	}

	@Test
	public void theMinesUnderTheTownAlwaysGive(){
		int total = 0;
		for (int d = 56; d <= 64; d++){
			int found = veins( floor( d ) ).length;
			assertTrue( "no veins on " + d, found > 0 );
			total += found;
		}
		assertTrue( "one reinforcing's worth in the mines: " + total, total >= 50 );
	}

	@Test
	public void aPickIsNeededAndATapMines(){
		Level l = floor( 56 );
		int vein = veins( l )[0];
		Dungeon.hero.handle( vein );
		assertFalse( Dungeon.hero.curAction instanceof HeroAction.Mine );
		assertTrue( new Pickaxe().collect( Dungeon.hero.belongings.backpack ) );
		Dungeon.hero.handle( vein );
		assertTrue( Dungeon.hero.curAction instanceof HeroAction.Mine );
	}

	@Test
	public void magicThatLiftsKeepsToFloors(){
		Dungeon.depth = 13;
		assertEquals( 12, Dungeon.liftedDepth( 12 ) );
		Dungeon.depth = 60;
		assertEquals( 59, Dungeon.liftedDepth( 59 ) );
		assertEquals( 56, Dungeon.liftedDepth( 0 ) );
		for (int a : new int[]{ 10, 1, 0, -1, -7, -12 }){
			Dungeon.depth = WorldLayers.depthOf( a );
			assertEquals( "slice " + a, WorldLayers.SURFACE_DEPTH, Dungeon.liftedDepth( Dungeon.depth - 1 ) );
		}
		for (int d : new int[]{ 27, 36, 51, 66, 67, 99 }){
			Dungeon.depth = d;
			assertEquals( "depth " + d, -1, Dungeon.liftedDepth( d - 1 ) );
		}
	}

	@Test
	public void aHoleInTheRockHasAWayOut(){
		OverworldLevel ow = new OverworldLevel( -7 );
		ow.setSize( 32, 32 );
		ow.mobs = new HashSet<>();
		ow.transitions = new java.util.ArrayList<>();
		Arrays.fill( ow.map, Terrain.WALL );
		Arrays.fill( ow.passable, false );
		int hole = 5 + 5 * 32, ladder = 20 + 20 * 32;
		for (int c : new int[]{ hole, ladder, ladder + 1 }) ow.passable[c] = true;
		ow.transitions.add( new xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition(
				ow, ladder, xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.REGULAR_ENTRANCE ) );
		PathFinder.setMapSize( 32, 32 );
		PathFinder.buildDistanceMap( hole, ow.passable );
		assertEquals( ladder, ow.wayOutOf( PathFinder.distance ) );
		PathFinder.buildDistanceMap( ladder + 1, ow.passable );
		assertEquals( "a hero with a ladder in reach stays where he is", -1, ow.wayOutOf( PathFinder.distance ) );
	}

	//a player's report of a run without artifacts
	@Test
	public void artifactsStillTurnUpAmongRandomItems(){
		Generator.fullReset();
		int artifacts = 0;
		for (int i = 0; i < 700; i++) if (Generator.random() instanceof Artifact) artifacts++;
		assertTrue( "artifacts in 700 items: " + artifacts, artifacts >= 5 );
	}
}
