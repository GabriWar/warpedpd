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

package xyz.gabriwar.warpedpixeldungeon.levels.overworld;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * A deep run's world: twenty-five cave slices, one beside each floor of the dungeon, each as
 * dangerous as its floor, carrying the twelve content steps of the old caves between them.
 */
public class DeepLayersTest {

	private static final long SEED = 0x5EED0F7EA7L;
	private static final int DEEP = WorldLayers.DEEP_BELOW;

	@Before
	public void deep(){
		WorldLayers.deep = true;
	}

	@After
	public void legacy(){
		WorldLayers.deep = false;
	}

	@Test
	public void twentyFiveSlicesAndNoMore(){
		assertEquals( 25, WorldLayers.maxBelow() );
		assertTrue( WorldLayers.exists( -DEEP ) );
		assertFalse( WorldLayers.exists( -DEEP - 1 ) );
		WorldLayers.deep = false;
		assertEquals( WorldLayers.MAX_BELOW, WorldLayers.maxBelow() );
		assertFalse( WorldLayers.exists( -WorldLayers.MAX_BELOW - 1 ) );
		assertFalse( WorldLayers.isLayerDepth( 100 + WorldLayers.MAX_BELOW + 1 ) );
	}

	@Test
	public void depthsRoundTripAndCollideWithNothing(){
		HashSet<Integer> depths = new HashSet<>();
		for (int a = WorldLayers.MAX_ABOVE; a >= -DEEP; a--){
			int depth = WorldLayers.depthOf( a );
			assertTrue( "two slices share depth " + depth, depths.add( depth ) );
			assertEquals( a, WorldLayers.altitudeOf( depth ) );
			assertTrue( WorldLayers.isLayerDepth( depth ) );
		}
		for (int k = 1; k <= DEEP; k++){
			assertEquals( 100 + k, WorldLayers.depthOf( -k ) );
			assertTrue( WorldLayers.depthOf( -k ) > WorldLayers.SURFACE_DEPTH );
		}
		assertFalse( WorldLayers.isLayerDepth( 100 ) );
		assertFalse( WorldLayers.isLayerDepth( 100 + DEEP + 1 ) );
	}

	@Test
	public void tierSpreadsTheTwelveStepsOverTheSlices(){
		HashSet<Integer> tiers = new HashSet<>();
		int last = 0;
		for (int k = 1; k <= DEEP; k++){
			int t = WorldLayers.tier( -k );
			assertTrue( "tier climbs back up at -" + k, t <= last );
			assertTrue( "tier skips a step at -" + k, t >= last - 1 );
			tiers.add( t );
			last = t;
		}
		assertEquals( -1, WorldLayers.tier( -1 ) );
		assertEquals( -WorldLayers.MAX_BELOW, WorldLayers.tier( -DEEP ) );
		assertEquals( WorldLayers.MAX_BELOW, tiers.size() );
		for (int a = 0; a <= WorldLayers.MAX_ABOVE; a++) assertEquals( a, WorldLayers.tier( a ) );

		WorldLayers.deep = false;
		for (int a = WorldLayers.MAX_ABOVE; a >= -DEEP; a--) assertEquals( a, WorldLayers.tier( a ) );
	}

	@Test
	public void aSliceIsAsDangerousAsItsFloor(){
		for (int k = 1; k <= DEEP; k++){
			assertEquals( k, WorldLayers.statDepth( -k ) );
			assertEquals( k, OverworldFauna.statDepth( -k ) );
		}
		assertEquals( -1, WorldLayers.statDepth( 0 ) );
		assertEquals( 14, WorldLayers.statDepth( 1 ) );
		assertEquals( 28, WorldLayers.statDepth( WorldLayers.MAX_ABOVE ) );

		WorldLayers.deep = false;
		assertEquals( 14, WorldLayers.statDepth( -1 ) );
		assertEquals( 30, WorldLayers.statDepth( -WorldLayers.MAX_BELOW ) );
	}

	@Test
	public void everySliceHasOreFaunaAndAWindow(){
		for (int k = 1; k <= DEEP; k++){
			int share = 0;
			for (Ores.Kind kind : Ores.Kind.values()) share += Ores.weight( -k, kind );
			assertEquals( "the ore row of -" + k, 100, share );
			assertTrue( "ore density at -" + k, Ores.density( -k ) >= 600 && Ores.density( -k ) <= 820 );
			assertNotNull( Ores.rollGem( -k, 50 ) );
			assertFalse( "no fauna at -" + k, OverworldFauna.kindsAt( -k ).isEmpty() );

			WindowGenerator.Window w = WindowGenerator.generate( SEED, -k, 300 + 7 * k, -200, 0f );
			assertNotNull( w );
			assertEquals( WindowGenerator.WIDTH * WindowGenerator.HEIGHT, w.terrain.length );
		}
		assertEquals( 0, Ores.density( -DEEP - 1 ) );
		assertTrue( OverworldFauna.kindsAt( -DEEP - 1 ).isEmpty() );
		//the content of the two ends is what the old caves' ends had
		assertEquals( 100, Ores.weight( -1, Ores.Kind.COPPER ) );
		assertTrue( Ores.weight( -DEEP, Ores.Kind.DEEPSILVER ) > 0 );
		assertEquals( 820, Ores.density( -DEEP ) );
	}

	@Test
	public void theNewSlicesAreCavesOfTheirOwn(){
		final int R = 96;
		boolean[][] open = new boolean[DEEP + 1][R * R];
		for (int k = 13; k <= DEEP; k++){
			int n = 0;
			for (int i = 0; i < R * R; i++){
				open[k][i] = WorldModel.caveOpen( SEED, i % R, i / R, -k );
				if (open[k][i]) n++;
			}
			assertTrue( "slice -" + k + " is all rock or all air: " + n, n > R * R / 20 && n < R * R * 19 / 20 );
		}
		for (int a = 13; a <= DEEP; a++){
			for (int b = a + 1; b <= DEEP; b++){
				int differ = 0;
				for (int i = 0; i < R * R; i++) if (open[a][i] != open[b][i]) differ++;
				assertTrue( "-" + a + " and -" + b + " are the same cave (" + differ + " cells apart)", differ > R * R / 50 );
			}
		}
	}

	@Test
	public void aPitLeadsToTheLastSliceAndNothingBelowIt(){
		boolean pit = false;
		for (int y = -400; y < 400 && !pit; y++){
			for (int x = -400; x < 400 && !pit; x++){
				if (!WindowGenerator.pitAt( SEED, -DEEP + 1, x, y )) continue;
				pit = true;
				assertTrue( WorldModel.caveOpen( SEED, x, y, -DEEP ) );
				assertTrue( "the pit's landing is not told", WindowGenerator.pitFromAbove( SEED, -DEEP, x, y ) );
			}
		}
		assertTrue( "no pit from -24 to -25 in 800x800 cells", pit );

		for (int y = -150; y < 150; y++){
			for (int x = -150; x < 150; x++){
				assertFalse( WindowGenerator.pitAt( SEED, -DEEP, x, y ) );
			}
		}
		WindowGenerator.Window w = WindowGenerator.generate( SEED, -DEEP, 0, 0, 0f );
		for (int t : w.terrain) assertFalse( "the last slice has a way down", t == xyz.gabriwar.warpedpixeldungeon.levels.Terrain.EXIT
				|| t == xyz.gabriwar.warpedpixeldungeon.levels.Terrain.CHASM );
	}
}
