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

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * The volcanoes (Volcanoes): rare but there to be found, laid the same every time, on dry land that
 * nothing else claimed and clear of the town, and made of lava with a way up to it.
 */
public class VolcanoesTest {

	private static final long[] SEEDS = { 0xBA77011L, 12345L, 987654321L, 42L };
	private static final int SPAN = 30;

	private static ArrayList<Volcanoes.Place> placesOf( long seed ){
		ArrayList<Volcanoes.Place> out = new ArrayList<>();
		for (int sy = -SPAN; sy <= SPAN; sy++){
			for (int sx = -SPAN; sx <= SPAN; sx++){
				if (WorldStructures.siteType( seed, sx, sy ) == WorldStructures.Site.VOLCANO){
					out.add( Volcanoes.placeAt( seed, WorldStructures.siteX( seed, sx, sy ), WorldStructures.siteY( seed, sx, sy ) ) );
				}
			}
		}
		return out;
	}

	@Test
	public void theyAreRareButThereToBeFound(){
		for (long seed : SEEDS){
			ArrayList<Volcanoes.Place> all = placesOf( seed );
			System.out.println( "[volcanoes] seed " + seed + ": " + all.size() + " in " + (2 * SPAN + 1) * (2 * SPAN + 1) + " sectors" );
			assertTrue( "seed " + seed + ": " + all.size(), all.size() >= 15 && all.size() <= 80 );
			//one within a long walk of the town: a fisher's rumour reaches it
			int near = Integer.MAX_VALUE;
			for (Volcanoes.Place p : all) near = Math.min( near, Math.max( Math.abs( p.sx ), Math.abs( p.sy ) ) );
			assertTrue( "seed " + seed + ": the nearest is " + near + " sectors off", near <= 10 );
			for (Volcanoes.Place p : all){
				assertNotNull( p );
				assertTrue( "clear of the town", Math.hypot( p.cx, p.cy ) > WorldModel.TOWN_IN + 48 );
			}
		}
	}

	@Test
	public void theyStandMostlyWhereTheLandIsTheirs(){
		//the land's own say, as in the world outside
		assertTrue( Volcanoes.odds( WorldModel.Biome.FOOTHILLS, false ) > Volcanoes.odds( WorldModel.Biome.TUNDRA, false ) );
		assertTrue( Volcanoes.odds( WorldModel.Biome.SNOWFIELD, false ) > Volcanoes.odds( WorldModel.Biome.DESERT, false ) );
		assertTrue( Volcanoes.odds( WorldModel.Biome.DESERT, false ) > 5f * Volcanoes.odds( WorldModel.Biome.FOREST, false ) );
		assertTrue( Volcanoes.odds( WorldModel.Biome.PLAINS, false ) > 0f );
		assertTrue( Volcanoes.odds( WorldModel.Biome.PLAINS, true ) > Volcanoes.odds( WorldModel.Biome.PLAINS, false ) );
		assertEquals( 0f, Volcanoes.odds( WorldModel.Biome.OCEAN, true ), 0f );
		assertEquals( 0f, Volcanoes.odds( WorldModel.Biome.SWAMP, false ), 0f );
		//and so most of them, over the seeds, are highland, cold or desert volcanoes
		java.util.EnumMap<WorldModel.Biome, Integer> by = new java.util.EnumMap<>( WorldModel.Biome.class );
		int total = 0, theirs = 0, snowy = 0;
		WorldModel.Sample smp = new WorldModel.Sample();
		for (long seed : SEEDS){
			for (Volcanoes.Place p : placesOf( seed )){
				WorldModel.Biome b = WorldModel.sample( seed, p.cx, p.cy, 0f, smp ).biome;
				by.merge( b, 1, Integer::sum );
				total++;
				if (b == WorldModel.Biome.TUNDRA || b == WorldModel.Biome.SNOWFIELD) snowy++;
				if (b != WorldModel.Biome.PLAINS && b != WorldModel.Biome.MEADOW && b != WorldModel.Biome.FOREST) theirs++;
			}
		}
		System.out.println( "[volcanoes] by biome: " + by );
		assertTrue( theirs + " of " + total, theirs * 3 >= total * 2 );
		assertTrue( "a volcano in the snow: " + snowy, snowy > 0 );
	}

	@Test
	public void theyMoveNothingThatStoodBefore(){
		for (long seed : SEEDS){
			for (int sy = -SPAN; sy <= SPAN; sy++){
				for (int sx = -SPAN; sx <= SPAN; sx++){
					WorldStructures.Site base = WorldStructures.baseType( seed, sx, sy );
					WorldStructures.Site site = WorldStructures.siteType( seed, sx, sy );
					if (base != WorldStructures.Site.NONE) assertEquals( base, site );
					if (site == WorldStructures.Site.VOLCANO) assertEquals( WorldStructures.Site.NONE, base );
				}
			}
		}
	}

	@Test
	public void theWorldLaysThemTheSameEveryTime(){
		for (long seed : SEEDS){
			ArrayList<String> first = describe( seed );
			WorldStructures.siteType( seed ^ 0x5A5AL, 0, 0 );
			assertEquals( first, describe( seed ) );
		}
	}

	private static ArrayList<String> describe( long seed ){
		ArrayList<String> out = new ArrayList<>();
		for (Volcanoes.Place p : placesOf( seed )){
			StringBuilder sb = new StringBuilder( p.sx + "," + p.sy + "@" + p.cx + "," + p.cy + ":" );
			for (int y = p.cy - Volcanoes.REACH; y <= p.cy + Volcanoes.REACH; y++){
				for (int x = p.cx - Volcanoes.REACH; x <= p.cx + Volcanoes.REACH; x++){
					sb.append( Volcanoes.terrain( seed, p.sx, p.sy, x, y ) ).append( ' ' );
				}
			}
			out.add( sb.toString() );
		}
		return out;
	}

	@Test
	public void aVolcanoIsLavaInScorchedGroundWithAWayUp(){
		int checked = 0;
		for (long seed : SEEDS){
			WorldModel.Sample smp = new WorldModel.Sample();
			for (Volcanoes.Place p : placesOf( seed )){
				checked++;
				//the heart of it is lava, and Volcanoes.lava says so
				assertEquals( Terrain.CUSTOM_DECO, Volcanoes.terrain( seed, p.sx, p.sy, p.cx, p.cy ) );
				assertTrue( Volcanoes.lava( seed, p.cx, p.cy ) );
				int lava = 0, embers = 0, fumaroles = 0;
				int r = Volcanoes.REACH;
				for (int y = p.cy - r; y <= p.cy + r; y++){
					for (int x = p.cx - r; x <= p.cx + r; x++){
						int t = Volcanoes.terrain( seed, p.sx, p.sy, x, y );
						if (t == Terrain.CUSTOM_DECO) lava++;
						else if (t == Terrain.EMBERS) embers++;
						else if (t == Terrain.CUSTOM_DECO_EMPTY) fumaroles++;
						assertEquals( t == Terrain.CUSTOM_DECO, Volcanoes.lava( seed, x, y ) );
						if (t >= 0){
							//it stands on dry lowland, off the roads
							WorldModel.sample( seed, x, y, 0f, smp );
							assertTrue( smp.biome + " under a volcano", smp.biome != WorldModel.Biome.OCEAN
									&& smp.biome != WorldModel.Biome.RIVER && smp.biome != WorldModel.Biome.SWAMP );
							assertFalse( WorldStructures.onRoad( seed, x, y ) );
						}
					}
				}
				assertTrue( "lava " + lava, lava >= 12 );
				assertTrue( "a scorched ring " + embers, embers >= 8 );
				//a walkable cell beside the lava, to fish from
				int[] ap = Volcanoes.approach( seed, p );
				int at = Volcanoes.terrain( seed, p.sx, p.sy, ap[0], ap[1] );
				assertTrue( "the approach is open ground: " + at, at == Terrain.EMBERS || at == Terrain.EMPTY );
				boolean beside = false;
				for (int dy = -1; dy <= 1; dy++){
					for (int dx = -1; dx <= 1; dx++) beside |= Volcanoes.lava( seed, ap[0] + dx, ap[1] + dy );
				}
				assertTrue( "the approach is within a cast of the lava", beside || lavaWithin( seed, ap[0], ap[1], 4 ) );
				//its thermal spring: nine cells of water clear of the lava, open ground all round
				int[] sp = Volcanoes.springCell( seed, p );
				for (int dy = -2; dy <= 2; dy++){
					for (int dx = -2; dx <= 2; dx++){
						int t = Volcanoes.terrain( seed, p.sx, p.sy, sp[0] + dx, sp[1] + dy );
						boolean pool = Math.abs( dx ) <= 1 && Math.abs( dy ) <= 1;
						assertEquals( pool ? Terrain.WATER : Terrain.EMPTY, t );
						assertEquals( pool, Volcanoes.spring( seed, sp[0] + dx, sp[1] + dy ) );
						if (pool) assertFalse( "no one soaks beside the lava", lavaWithin( seed, sp[0] + dx, sp[1] + dy, 1 ) );
					}
				}
				//outside its reach it is nothing
				assertEquals( -1, Volcanoes.terrain( seed, p.sx, p.sy, p.cx + r + 3, p.cy ) );
				assertFalse( Volcanoes.lava( seed, p.cx + r + 3, p.cy ) );
			}
			assertNull( Volcanoes.placeAt( seed, 0, 0 ) );
		}
		assertTrue( checked > 10 );
	}

	private static boolean lavaWithin( long seed, int x, int y, int range ){
		for (int dy = -range; dy <= range; dy++){
			for (int dx = -range; dx <= range; dx++) if (Volcanoes.lava( seed, x + dx, y + dy )) return true;
		}
		return false;
	}

	@Test
	public void theHeatAndTheArtFollowTheLava(){
		long seed = SEEDS[0];
		Volcanoes.Place p = placesOf( seed ).get( 0 );
		int w = 48, h = 48, ox = p.cx - 24, oy = p.cy - 24;
		byte[] heat = Volcanoes.heat( seed, ox, oy, w, h );
		int[] map = new int[w * h];
		for (int y = 0; y < h; y++){
			for (int x = 0; x < w; x++){
				int t = Volcanoes.terrain( seed, p.sx, p.sy, ox + x, oy + y );
				map[x + y * w] = t < 0 ? Terrain.GRASS : t;
			}
		}
		int[] art = Volcanoes.art( seed, ox, oy, map, w, h );
		int centre = 24 + 24 * w;
		assertEquals( Volcanoes.HEAT_NEAR, heat[centre] );
		assertEquals( 0, heat[0] );
		for (int c = 0; c < w * h; c++){
			boolean lava = map[c] == Terrain.CUSTOM_DECO;
			if (lava){
				assertTrue( art[c] >= Volcanoes.ART_LAVA && art[c] < Volcanoes.ART_LAVA + 16 );
				//a side is crusted exactly where the next cell is not lava
				int x = c % w, y = c / w;
				assertEquals( map[c - w] != Terrain.CUSTOM_DECO, (art[c] & 1) != 0 );
				assertEquals( map[c + 1] != Terrain.CUSTOM_DECO, (art[c] & 2) != 0 );
				assertEquals( map[c + w] != Terrain.CUSTOM_DECO, (art[c] & 4) != 0 );
				assertEquals( map[c - 1] != Terrain.CUSTOM_DECO, (art[c] & 8) != 0 );
				assertTrue( heat[c] > 0 );
			} else if (map[c] == Terrain.WATER){
				assertTrue( art[c] >= Volcanoes.ART_SPRING );
				assertEquals( Volcanoes.HEAT_NEAR, heat[c] );
			} else if (map[c] == Terrain.CUSTOM_DECO_EMPTY){
				assertTrue( art[c] >= Volcanoes.ART_FUMAROLE && art[c] < Volcanoes.ART_SPRING );
			} else {
				assertEquals( -1, art[c] );
			}
		}
	}
}
