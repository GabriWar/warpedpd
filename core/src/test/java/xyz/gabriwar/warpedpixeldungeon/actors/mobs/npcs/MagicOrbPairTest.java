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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import com.watabou.utils.SparseArray;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.painters.Painter;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.WarpedRoomsTest;

/**
 * Two magic orbs in view: each passes a blow on to every monster the hero sees, and they passed it
 * to each other until the stack overflowed (7 crash reports).
 */
public class MagicOrbPairTest {

	@BeforeClass
	public static void boot(){
		WarpedRoomsTest.boot();
	}

	@After
	public void tearDown(){
		Actor.clear();
	}

	@Test
	public void twoOrbsInViewDoNotStrikeEachOtherForEver(){
		Actor.clear();
		Dungeon.depth = 3;
		Dungeon.branch = 0;
		Dungeon.hero = new Hero();
		Level l = new Level(){
			@Override protected boolean build(){ return true; }
			@Override protected void createMobs(){ }
			@Override protected void createItems(){ }
		};
		l.setSize( 12, 12 );
		l.mobs = new HashSet<>();
		l.heaps = new SparseArray<>();
		l.blobs = new HashMap<>();
		l.plants = new SparseArray<>();
		l.traps = new SparseArray<>();
		l.customTiles = new ArrayList<>();
		l.customTerrain = new ArrayList<>();
		l.customWalls = new ArrayList<>();
		l.transitions = new ArrayList<>();
		Dungeon.level = l;
		Painter.fill( l, 1, 1, 10, 10, Terrain.EMPTY );
		l.buildFlagMaps();
		Arrays.fill( l.heroFOV, true );

		MagicOrb a = new MagicOrb(), b = new MagicOrb();
		a.pos = 5 + 5 * l.width();
		b.pos = 7 + 5 * l.width();
		l.mobs.add( a );
		l.mobs.add( b );

		a.damage( 1, this );
	}
}
