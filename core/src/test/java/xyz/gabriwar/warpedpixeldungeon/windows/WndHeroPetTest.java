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

package xyz.gabriwar.warpedpixeldungeon.windows;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.PET;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.RedDragon;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Spider;
import xyz.gabriwar.warpedpixeldungeon.items.food.Blackberry;
import xyz.gabriwar.warpedpixeldungeon.items.food.ChargrilledMeat;
import xyz.gabriwar.warpedpixeldungeon.items.food.MonsterMeat;
import xyz.gabriwar.warpedpixeldungeon.items.food.Nut;
import xyz.gabriwar.warpedpixeldungeon.items.food.ToastedNut;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.WarpedRoomsTest;
import xyz.gabriwar.warpedpixeldungeon.plants.Sungrass;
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

/**
 * Sprouted's pet tab in the hero window: it is there only for the hero's own pet, Call and
 * Stay/Release set the pet's orders as Sprouted's did, and Feed takes only food the pet likes,
 * only while it stands beside the hero.
 */
public class WndHeroPetTest {

	private static final int W = 10;

	private int depth;
	private Level savedLevel;
	private Hero savedHero;

	@BeforeClass
	public static void boot(){
		WarpedRoomsTest.boot();
	}

	@Before
	public void setUp(){
		depth = Dungeon.depth;
		savedLevel = Dungeon.level;
		savedHero = Dungeon.hero;
		Actor.clear();
		Dungeon.depth = 3;
		floor();
		Dungeon.hero = new Hero();
		Dungeon.hero.pos = 2 + 2 * W;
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

	private static PET place( PET pet, int cell ){
		pet.spawn( 1 );
		pet.HP = pet.HT; //at full health feeding shows nothing on its (absent) sprite
		pet.pos = cell;
		Dungeon.level.mobs.add( pet );
		Actor.add( pet );
		return pet;
	}

	@Test
	public void noPetNoTab(){
		assertNull( WndHero.localPet() );
	}

	@Test
	public void theHerosPetHasTheTab(){
		PET pet = place( new RedDragon(), Dungeon.hero.pos + 1 );
		Dungeon.hero.haspet = true;
		assertSame( pet, WndHero.localPet() );
	}

	@Test
	public void aPetTheHeroDoesNotOwnHasNoTab(){
		place( new RedDragon(), Dungeon.hero.pos + 1 );
		Dungeon.hero.haspet = false;
		assertNull( WndHero.localPet() );
	}

	@Test
	public void callAndStayFlipTheOrders(){
		PET pet = place( new RedDragon(), Dungeon.hero.pos + 1 );

		WndHero.toggleStay( pet );
		assertTrue( pet.stay );
		WndHero.toggleStay( pet ); //Release
		assertFalse( pet.stay );

		WndHero.toggleStay( pet );
		WndHero.callPet( pet );
		assertTrue( pet.callback );
		assertFalse( "calling ends a stay", pet.stay );
	}

	@Test
	public void eachPetEatsItsOwnFood(){
		assertTrue( WndHero.petLikes( 1, new Nut() ) );
		assertTrue( "a toasted nut is a nut", WndHero.petLikes( 1, new ToastedNut() ) );
		assertFalse( WndHero.petLikes( 1, new MonsterMeat() ) );
		assertTrue( WndHero.petLikes( 2, new Blackberry() ) );
		assertTrue( WndHero.petLikes( 3, new Sungrass.Seed() ) );
		assertTrue( WndHero.petLikes( 4, new ChargrilledMeat() ) );
		assertFalse( WndHero.petLikes( 4, new Blackberry() ) );
		assertTrue( WndHero.petLikes( 12, new Blackberry() ) );
		assertTrue( WndHero.petLikes( 12, new MonsterMeat() ) );
	}

	@Test
	public void feedingTakesOneLikedFoodFromBeside(){
		PET pet = place( new RedDragon(), Dungeon.hero.pos + 1 );
		Dungeon.hero.haspet = true;
		pet.cooldown = 500;
		MonsterMeat meat = new MonsterMeat();
		meat.quantity( 2 );
		Dungeon.hero.belongings.backpack.items.add( meat );

		WndHero.feedPet( pet, meat );

		assertEquals( 1, pet.cooldown );
		assertEquals( 1, meat.quantity() );
	}

	@Test
	public void aPetRefusesFoodItDoesNotLikeOrFromAfar(){
		PET pet = place( new Spider(), Dungeon.hero.pos + 1 );
		pet.cooldown = 500;
		MonsterMeat meat = new MonsterMeat();
		Dungeon.hero.belongings.backpack.items.add( meat );

		WndHero.feedPet( pet, meat );
		assertEquals( 500, pet.cooldown );
		assertTrue( Dungeon.hero.belongings.backpack.items.contains( meat ) );

		Nut nut = new Nut();
		Dungeon.hero.belongings.backpack.items.add( nut );
		Actor.remove( pet );
		pet.pos = Dungeon.hero.pos + 4;
		Actor.add( pet );
		WndHero.feedPet( pet, nut );
		assertEquals( 500, pet.cooldown );
		assertTrue( Dungeon.hero.belongings.backpack.items.contains( nut ) );
	}

	private static void floor(){
		Level l = new Level(){
			@Override protected boolean build(){ return true; }
			@Override protected void createMobs(){ }
			@Override protected void createItems(){ }
		};
		l.setSize( W, W );
		l.mobs = new HashSet<>();
		l.heaps = new SparseArray<>();
		l.blobs = new HashMap<>();
		l.plants = new SparseArray<>();
		l.traps = new SparseArray<>();
		l.customTiles = new ArrayList<>();
		l.customTerrain = new ArrayList<>();
		l.customWalls = new ArrayList<>();
		l.transitions = new ArrayList<>();
		Arrays.fill( l.map, Terrain.EMPTY );
		for (int x = 0; x < W; x++) l.map[x] = l.map[x + (W - 1) * W] = Terrain.WALL;
		for (int y = 0; y < W; y++) l.map[y * W] = l.map[W - 1 + y * W] = Terrain.WALL;
		l.buildFlagMaps();
		PathFinder.setMapSize( W, W );
		Dungeon.level = l;
	}
}
