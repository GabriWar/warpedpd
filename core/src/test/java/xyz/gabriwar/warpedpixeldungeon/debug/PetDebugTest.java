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

package xyz.gabriwar.warpedpixeldungeon.debug;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.PET;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.RedDragon;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Spider;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.WarpedRoomsTest;
import com.watabou.noosa.Game;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** The debug Pets tab: a hatched pet stands beside the hero as his, replaces the one he had,
 *  levels within 1..20, and a dismissed one is gone without counting as lost. */
public class PetDebugTest {

	private static final int W = 10;

	private int depth;
	private Level savedLevel;
	private Hero savedHero;

	@BeforeClass
	public static void boot(){
		WarpedRoomsTest.boot();
		//NetManager reads it when first loaded (DeviceCompat.isDebug); another test may have cleared it
		if (Game.version == null) Game.version = "test";
	}

	@Before
	public void setUp(){
		depth = Dungeon.depth;
		savedLevel = Dungeon.level;
		savedHero = Dungeon.hero;
		Actor.clear();
		Dungeon.depth = 3;
		Level l = new Level(){
			@Override protected boolean build(){ return true; }
			@Override protected void createMobs(){ }
			@Override protected void createItems(){ }
		};
		l.setSize( W, W );
		Arrays.fill( l.map, Terrain.EMPTY );
		l.mobs = new HashSet<>();
		l.heaps = new SparseArray<>();
		l.blobs = new HashMap<>();
		l.plants = new SparseArray<>();
		l.traps = new SparseArray<>();
		l.customTiles = new ArrayList<>();
		l.customTerrain = new ArrayList<>();
		l.customWalls = new ArrayList<>();
		l.transitions = new ArrayList<>();
		l.buildFlagMaps();
		Dungeon.level = l;
		PathFinder.setMapSize( W, W );
		Dungeon.hero = new Hero();
		Dungeon.hero.pos = 4 + 4 * W;
		Actor.add( Dungeon.hero );
	}

	@After
	public void tearDown(){
		Actor.clear();
		Dungeon.depth = depth;
		Dungeon.level = savedLevel;
		Dungeon.hero = savedHero;
		if (savedLevel != null) PathFinder.setMapSize( savedLevel.width(), savedLevel.height() );
	}

	private static PET placed( PET pet ){
		return PetDebug.spawn( pet );
	}

	@Test
	public void aHatchedPetIsTheHerosBesideHim(){
		PET pet = placed( new RedDragon() );
		assertSame( pet, PetDebug.pet() );
		assertTrue( Dungeon.hero.haspet );
		assertTrue( Dungeon.level.adjacent( pet.pos, Dungeon.hero.pos ) );
		assertEquals( pet.HT, pet.HP );
	}

	@Test
	public void aSecondHatchReplacesTheFirst(){
		PET first = placed( new RedDragon() );
		PET second = placed( new Spider() );
		assertSame( second, PetDebug.pet() );
		assertFalse( Dungeon.level.mobs.contains( first ) );
		assertEquals( "sent away, not lost", 0, Dungeon.hero.petCount );
	}

	@Test
	public void levelsStayWithinOneToTwenty(){
		PET pet = placed( new RedDragon() );
		PetDebug.setLevel( pet, 99 );
		assertEquals( PetDebug.MAX_LEVEL, pet.level );
		assertEquals( pet.HT, pet.HP );
		PetDebug.setLevel( pet, 0 );
		assertEquals( 1, pet.level );
	}

	@Test
	public void dismissedIsGoneNotLost(){
		PET pet = placed( new RedDragon() );
		PetDebug.dismiss( pet );
		assertNull( PetDebug.pet() );
		assertFalse( Dungeon.hero.haspet );
		assertEquals( 0, Dungeon.hero.petCount );
	}
}
