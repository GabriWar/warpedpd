package xyz.gabriwar.warpedpixeldungeon.levels;

import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Otiluke;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Rat;
import xyz.gabriwar.warpedpixeldungeon.items.Gold;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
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
 * Otiluke's floor used to seal itself on the hero's first step, which shut the iron key out of
 * his two doors (the sealed-floor lock check) and the stairs, with nothing to unseal it. Now the
 * floor stays open until the hero is through the doors; they shut behind him and seal the floor,
 * and Otiluke's death opens them. Saves from the old version are released when they load.
 */
public class MinesBossDoorsTest {

    //the two iron doors in the wall at row 36 (see Layouts.MINE_BOSS)
    private static final int ROW = 36, LEFT = 20, RIGHT = 27;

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
        Dungeon.seed = 0x0771L;
        Dungeon.init();
        //the intro window is posted to the render thread: headless, nothing runs it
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
        Actor.clear();
    }

    private static MinesBossLevel floor(){
        Dungeon.depth = 65; Dungeon.branch = 0;
        Actor.clear();
        Dungeon.level = Dungeon.newLevel();
        return (MinesBossLevel) Dungeon.level;
    }

    private static int cell( Level l, int col, int row ){
        return col + row * l.width();
    }

    //the doors as they stand once the iron key has opened them
    private static void openDoors( Level l ){
        Level.set( cell( l, LEFT, ROW ), Terrain.OPEN_DOOR );
        Level.set( cell( l, RIGHT, ROW ), Terrain.OPEN_DOOR );
    }

    private static void heroStepsTo( Level l, int cell ){
        Dungeon.hero.pos = cell;
        l.occupyCell( Dungeon.hero );
    }

    @Test
    public void theFloorStaysOpenOnTheFirstStep(){
        MinesBossLevel l = floor();
        heroStepsTo( l, l.entrance() );

        assertFalse( "arriving does not seal the floor", l.locked );
        assertEquals( Terrain.LOCKED_DOOR, l.map[cell( l, LEFT, ROW )] );
        assertEquals( Terrain.LOCKED_DOOR, l.map[cell( l, RIGHT, ROW )] );
    }

    @Test
    public void theDoorsShutAndTheFloorSealsOnceTheHeroIsThrough(){
        MinesBossLevel l = floor();
        openDoors( l );
        heroStepsTo( l, cell( l, LEFT, ROW - 1 ) );

        assertTrue( l.locked );
        assertEquals( Terrain.LOCKED_DOOR, l.map[cell( l, LEFT, ROW )] );
        assertEquals( Terrain.LOCKED_DOOR, l.map[cell( l, RIGHT, ROW )] );
    }

    @Test
    public void nothingShutsWhileTheHeroIsInTheDoorwayOrBelowIt(){
        MinesBossLevel l = floor();
        openDoors( l );

        heroStepsTo( l, cell( l, LEFT, ROW + 1 ) );
        heroStepsTo( l, cell( l, LEFT, ROW ) );

        assertFalse( l.locked );
        assertEquals( Terrain.OPEN_DOOR, l.map[cell( l, LEFT, ROW )] );
        assertEquals( Terrain.OPEN_DOOR, l.map[cell( l, RIGHT, ROW )] );
    }

    @Test
    public void aDoorDoesNotShutOnSomeoneStandingInIt(){
        MinesBossLevel l = floor();
        openDoors( l );
        Rat rat = new Rat();
        rat.pos = cell( l, RIGHT, ROW );
        Actor.add( rat );

        heroStepsTo( l, cell( l, LEFT, ROW - 1 ) );
        assertFalse( "the doorway is blocked, so nothing shuts yet", l.locked );
        assertEquals( Terrain.OPEN_DOOR, l.map[cell( l, LEFT, ROW )] );

        Actor.remove( rat );
        heroStepsTo( l, cell( l, LEFT, ROW - 2 ) );
        assertTrue( "the next step shuts them", l.locked );
        assertEquals( Terrain.LOCKED_DOOR, l.map[cell( l, RIGHT, ROW )] );
    }

    @Test
    public void itemsInADoorwayAreMovedOutBeforeItShuts(){
        MinesBossLevel l = floor();
        openDoors( l );
        int door = cell( l, LEFT, ROW );
        l.drop( new Gold( 5 ), door );

        heroStepsTo( l, cell( l, LEFT, ROW - 2 ) );

        assertNull( "nothing is left inside the locked door", l.heaps.get( door ) );
        Heap moved = l.heaps.get( door - l.width() );
        assertNotNull( "it lies on the hero's side", moved );
    }

    @Test
    public void otilukesDeathOpensTheDoorsAndTheyStayOpen(){
        MinesBossLevel l = floor();
        openDoors( l );
        heroStepsTo( l, cell( l, LEFT, ROW - 1 ) );
        assertTrue( l.locked );

        l.unseal();
        assertFalse( l.locked );
        assertEquals( Terrain.DOOR, l.map[cell( l, LEFT, ROW )] );
        assertEquals( Terrain.DOOR, l.map[cell( l, RIGHT, ROW )] );

        heroStepsTo( l, cell( l, LEFT, ROW - 3 ) );
        assertFalse( "the floor does not seal a second time", l.locked );
        assertEquals( Terrain.DOOR, l.map[cell( l, LEFT, ROW )] );
    }

    @Test
    public void aSealedFloorIsStillSealedWhenLoaded(){
        MinesBossLevel l = floor();
        openDoors( l );
        heroStepsTo( l, cell( l, LEFT, ROW - 1 ) );

        MinesBossLevel loaded = reload( l, false );

        assertTrue( loaded.locked );
        assertEquals( Terrain.LOCKED_DOOR, loaded.map[cell( loaded, LEFT, ROW )] );

        //and after his death the loaded floor does not seal again
        Dungeon.level = loaded;
        loaded.unseal();
        heroStepsTo( loaded, cell( loaded, LEFT, ROW - 2 ) );
        assertFalse( loaded.locked );
    }

    @Test
    public void aFloorSealedByAnOlderVersionIsReleasedWhenLoaded(){
        MinesBossLevel l = floor();
        //the old version sealed on the first step and never recorded crossing the doors
        l.locked = true;

        MinesBossLevel loaded = reload( l, true );

        assertFalse( "the stuck floor is released", loaded.locked );
        assertEquals( Terrain.LOCKED_DOOR, loaded.map[cell( loaded, LEFT, ROW )] );
    }

    @Test
    public void aDeadGolemsFloorNeverSeals(){
        //he died before this version kept track of the doors, or before the hero went through them
        MinesBossLevel l = floor();
        openDoors( l );
        for (Mob m : l.mobs.toArray( new Mob[0] )) if (m instanceof Otiluke) l.mobs.remove( m );

        MinesBossLevel loaded = reload( l, true );
        Dungeon.level = loaded;
        heroStepsTo( loaded, cell( loaded, LEFT, ROW - 1 ) );

        assertFalse( "nothing is left to open it again", loaded.locked );
        assertEquals( Terrain.OPEN_DOOR, loaded.map[cell( loaded, LEFT, ROW )] );
    }

    //saved and loaded as a game of this version; the old version's saves have no "crossed" entry
    private static MinesBossLevel reload( MinesBossLevel l, boolean asOlderSave ){
        int versionCode = Game.versionCode;
        Game.versionCode = WarpedPixelDungeon.v4_0_0;
        try {
            Bundle b = new Bundle();
            l.storeInBundle( b );
            if (asOlderSave) b.remove( "crossed" );
            MinesBossLevel loaded = new MinesBossLevel();
            loaded.restoreFromBundle( b );
            return loaded;
        } finally {
            Game.versionCode = versionCode;
        }
    }
}