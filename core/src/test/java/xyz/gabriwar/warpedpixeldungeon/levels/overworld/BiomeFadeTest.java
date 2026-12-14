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
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.tiles.OverworldDress;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * The loose borders (WindowGenerator.fadeBorders): along some stretches of a border between two
 * grounds each wears tufts of the other over a few cells, along others they meet on a line as
 * before; a road, the town and a field take none; the same window is dressed the same twice.
 */
public class BiomeFadeTest {

	private static final long SEED = 0x5EED0F7EA7L;
	private static final int W = WindowGenerator.WIDTH, H = WindowGenerator.HEIGHT;

	private static boolean fade( int id ){
		return id >= OverworldDress.FADE && id < OverworldDress.FADE_END;
	}

	//a window's centre where sand meets grass with a loose reach, the nearest to the origin
	static int[] looseBeach(){
		for (int r = 120; r < 4000; r += 24){
			for (int i = -r; i <= r; i += 24){
				for (int[] p : new int[][]{ { i, -r }, { i, r }, { -r, i }, { r, i } }){
					if (WindowGenerator.fadeReach( SEED, p[0], p[1] ) < 3) continue;
					WorldModel.Sample s = WorldModel.sample( SEED, p[0], p[1], 0f, null );
					if (WorldModel.wildTerrain( SEED, p[0], p[1], s ) != Terrain.EMPTY_SP) continue;
					for (int d = 1; d <= 6; d++){
						WorldModel.Sample s2 = WorldModel.sample( SEED, p[0], p[1] + d, 0f, null );
						if (WorldModel.wildTerrain( SEED, p[0], p[1] + d, s2 ) == Terrain.GRASS) return p;
					}
				}
			}
		}
		return null;
	}

	@Test
	public void aLooseBorderWearsTuftsOfBothGrounds(){
		int[] at = looseBeach();
		assertNotNull( "sand by grass on a loose stretch within reach of the origin", at );
		System.out.println( "a loose beach at " + at[0] + "," + at[1] );
		int ox = at[0] - W / 2, oy = at[1] - H / 2;
		WindowGenerator.Window win = WindowGenerator.generate( SEED, 0, ox, oy, 0f );
		int[][] a = WindowGenerator.dress( SEED, ox, oy, win.terrain, win, GameCalendar.Season.SUMMER );
		int[][] b = WindowGenerator.dress( SEED, ox, oy, win.terrain, win, GameCalendar.Season.SUMMER );
		assertArrayEquals( a[0], b[0] );
		assertArrayEquals( a[1], b[1] );
		int[] byMaterial = new int[4], byLevel = new int[OverworldDress.FADE_LEVELS];
		int sharp = 0;
		for (int y = 1; y < H - 1; y++){
			for (int x = 1; x < W - 1; x++){
				int c = x + y * W, t = win.terrain[c];
				for (int layer = 0; layer < 2; layer++){
					int id = a[layer][c];
					if (!fade( id )) continue;
					int k = id - OverworldDress.FADE;
					byMaterial[k / 80]++;
					byLevel[k % 80 / 16]++;
					assertTrue( "on ground (" + t + ")", t != Terrain.DIRT_PATH && t != Terrain.WATER && t != Terrain.DEEP_WATER
							&& t != Terrain.WALL && t != Terrain.FURROWED_GRASS );
					assertTrue( "only where the border is loose", WindowGenerator.fadeReach( SEED, ox + x, oy + y ) >= 2 );
					if (layer == 1) assertTrue( "the edges layer only over a lapping edge", OverworldDress.isBlend( a[0][c] ) );
				}
				if (OverworldDress.isBlend( a[0][c] ) && WindowGenerator.fadeReach( SEED, ox + x, oy + y ) == 1){
					assertFalse( fade( a[1][c] ) );
					sharp++;
				}
			}
		}
		System.out.println( "fade tiles: snow " + byMaterial[0] + ", sand " + byMaterial[1] + ", grass " + byMaterial[2]
				+ ", earth " + byMaterial[3] + "; by level, thick to thin: " + java.util.Arrays.toString( byLevel )
				+ "; lapping edges on sharp stretches: " + sharp );
		assertTrue( "sand lies on the grass", byMaterial[1] > 0 );
		assertTrue( "grass lies on the sand", byMaterial[2] > 0 );
		assertTrue( "thick by the border, thin at the end", byLevel[0] > 0 && byLevel[OverworldDress.FADE_LEVELS - 1] > 0 );
	}

	@Test
	public void theTownTakesNone(){
		int ox = -W / 2, oy = -H / 2;
		WindowGenerator.Window win = WindowGenerator.generate( SEED, 0, ox, oy, 0f );
		int[][] a = WindowGenerator.dress( SEED, ox, oy, win.terrain, win, GameCalendar.Season.SUMMER );
		for (int c = 0; c < W * H; c++){
			if (WorldStructures.townCell( ox + c % W, oy + c / W ) == -1) continue;
			assertFalse( fade( a[0][c] ) || fade( a[1][c] ) );
		}
	}

	@Test
	public void theReachVaries(){
		int[] n = new int[WindowGenerator.FADE_MAX + 1];
		for (int y = -2000; y < 2000; y += 20){
			for (int x = -2000; x < 2000; x += 20) n[WindowGenerator.fadeReach( SEED, x, y )]++;
		}
		int all = 200 * 200;
		System.out.println( "reach 1 to " + WindowGenerator.FADE_MAX + ", cells of each: " + java.util.Arrays.toString( n ) );
		assertTrue( "sharp stretches stay", n[1] * 100 / all >= 20 );
		assertTrue( "loose ones are common", (n[3] + n[4] + n[5]) * 100 / all >= 20 );
		assertEquals( all, n[1] + n[2] + n[3] + n[4] + n[5] );
	}
}
