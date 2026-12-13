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

import org.junit.Test;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.tiles.OverworldDress;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * The surface's openings onto the caves (WorldModel.openingDepth): a ravine or a sinkhole is open
 * air on the surface and on every cave slice it is cut through, and floor on the slice it ends at,
 * so a fall lands on ground; the view down shows that floor; nothing else claims its cells.
 */
public class OpeningsTest {

	private static final long SEED = 0x5EED0F7EA7L;
	private static final int W = WindowGenerator.WIDTH, H = WindowGenerator.HEIGHT;

	//the nearest cell to the origin cut this deep, or null
	private static int[] nearest( int depth ){
		for (int r = 0; r < 6000; r += 2){
			for (int i = -r; i <= r; i += 2){
				int[][] ring = { { i, -r }, { i, r }, { -r, i }, { r, i } };
				for (int[] p : ring) if (WorldModel.openingDepth( SEED, p[0], p[1] ) == depth) return p;
			}
		}
		return null;
	}

	@Test
	public void theSurfaceAndTheCavesAgreeOnEveryOpening(){
		int[] at = nearest( WorldModel.OPENING_MAX );
		assertNotNull( "a ravine cut to its full depth within reach of the origin", at );
		int ox = at[0] - W / 2, oy = at[1] - H / 2;
		WindowGenerator.Window surface = WindowGenerator.generate( SEED, 0, ox, oy, 0f );
		WindowGenerator.Window[] caves = new WindowGenerator.Window[WorldModel.OPENING_MAX + 2];
		for (int k = 1; k < caves.length; k++) caves[k] = WindowGenerator.generate( SEED, -k, ox, oy, 0f );
		WindowGenerator.Views view = WindowGenerator.belowLayers( SEED, ox, oy, surface );
		assertNotNull( "the surface looks down through its openings", view );
		int[][] dress = WindowGenerator.dress( SEED, ox, oy, surface.terrain, surface,
				xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar.Season.SUMMER );
		int open = 0, rims = 0;
		int[] byDepth = new int[WorldModel.OPENING_MAX + 1];
		for (int y = 1; y < H - 1; y++){
			for (int x = 1; x < W - 1; x++){
				int c = x + y * W, wx = ox + x, wy = oy + y;
				int d = WorldModel.openingDepth( SEED, wx, wy );
				assertTrue( d >= 0 && d <= WorldModel.OPENING_MAX );
				if (surface.terrain[c] == Terrain.CHASM){
					assertTrue( "a drop of the surface is an opening", d > 0 );
					assertTrue( "it shows the caves", surface.below[c] >= 0 );
					assertTrue( "its floor is as deep as it is cut, or deeper through a pit", surface.belowDepth[c] >= d );
					open++;
					byDepth[d]++;
					if (dress[1][c] >= OverworldDress.RIM && dress[1][c] < OverworldDress.LEDGE) rims++;
				}
				if (d == 0) continue;
				assertFalse( "no cave mouth in an opening", surface.link[c] == WindowGenerator.LINK_MOUTH );
				for (int k = 1; k <= d; k++){
					int t = caves[k].terrain[c];
					assertTrue( "open rock under an opening, slice -" + k, WorldModel.caveOpen( SEED, wx, wy, -k ) );
					assertEquals( "no ladder in an opening", WindowGenerator.LINK_NONE, caves[k].link[c] );
					if (k < d){
						assertEquals( "air where it is cut deeper, slice -" + k, Terrain.CHASM, t );
						assertTrue( WindowGenerator.pitAt( SEED, -k, wx, wy ) );
					} else {
						assertTrue( "ground to land on at its floor, terrain " + t + " site " + (caves[k].sites != null), (Terrain.flags[t] & Terrain.SOLID) == 0 || t == Terrain.BOULDER
								|| t == Terrain.MINE_BOULDER );
						assertTrue( "a fall lands here", WindowGenerator.pitFromAbove( SEED, -k, wx, wy ) );
					}
				}
			}
		}
		assertTrue( "open cells " + open, open > 20 );
		assertTrue( "every depth is there " + java.util.Arrays.toString( byDepth ), byDepth[1] > 0 && byDepth[2] > 0 && byDepth[3] > 0 );
		assertTrue( "the rims are dressed " + rims, rims > 10 );
	}

	@Test
	public void openingsAreRareAndNeverInTheSea(){
		int land = 0, cut = 0;
		for (int y = -3000; y < 3000; y += 7){
			for (int x = -3000; x < 3000; x += 7){
				int d = WorldModel.openingDepth( SEED, x, y );
				if (d > 0){
					cut++;
					assertTrue( "on land", WorldModel.elevation( SEED, x, y ) >= WorldModel.SEA );
					assertEquals( "below the mountains", 0, WorldLayers.band( WorldModel.elevation( SEED, x, y ) ) );
				}
				land++;
			}
		}
		float share = cut / (float) land;
		System.out.println( "[openings] " + cut + " of " + land + " cells: " + share );
		assertTrue( "share of the world cut open " + share, share > 0.0005f && share < 0.02f );
	}
}
