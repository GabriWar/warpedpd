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

import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;

import java.util.ArrayList;

/**
 * The volcanoes: rare cones of ash and scorched rock on the land, a crater of open lava at the heart
 * of each and a stream of it running out to the north. Laid on the sector grid of WorldStructures in
 * the sectors every other place of the land left empty (WorldStructures.landType), a pure function
 * of (seed, sector, cell) like the rest.
 *
 * Where one may stand (site): the sector's own hash asking for it (a share of the empty sectors that goes by the biome: odds),
 * its site candidate on dry land at the annual mean, and its whole reach and a ring round it dry
 * land of the surface's band - no sea, river, swamp or beach - clear of every road, of every place
 * the cascade laid and of every cell a cave mouth would open on. Nothing that stood before moves.
 *
 * Its cells (terrain): the LAVA of the crater and the stream is CUSTOM_DECO (solid, seen over), drawn
 * by tiles/VolcanoArt; round it a ring of scorched ground (EMBERS) with FUMAROLES steaming here and
 * there (CUSTOM_DECO_EMPTY), then ash (EMPTY) strewn with basalt (BOULDER) thinning out to the land
 * it stands on. The way up from the south is kept clear.
 *
 * What the lava does is elsewhere: the air's heat (OverworldLevel.volcanoAir, TileTemperature), the
 * scorching beside it, the obsidian it throws out and its spitting (VolcanoLife), and the fish in it
 * (items/catching: FishingWaters.Kind.LAVA).
 */
public final class Volcanoes {

	private Volcanoes(){}

	static final long VOLCANO_SALT = 0x701CA20EL;
	private static final long SHAPE_SALT = 0xC2A7E2L, CELL_SALT = 0xA5BEDL, ROCK_SALT = 0xBA5A17L,
			VENT_SALT = 0xF0A201EL, LOOK_SALT = 0x1A7A100CL;

	/** The share of empty sectors that ask for a volcano, by the land at the sector's site, before
	 *  the ground itself has its say (odds): as in the world outside, they stand where the land
	 *  rises (foothills and mountain country), in the cold volcanic north (tundra and snowfields,
	 *  where one is a warm place in the snow) and in the deserts, and only seldom on the plains, in a
	 *  meadow or a forest. A coast within COAST cells doubles it: the fire runs along the sea's edge. */
	public static final float ODDS_HIGHLAND = 0.16f, ODDS_COLD = 0.09f, ODDS_DESERT = 0.06f, ODDS_LOWLAND = 0.01f;
	public static final float COAST_FACTOR = 2f;
	public static final int COAST = 40;

	/** How far a volcano's cells reach from its site, Chebyshev. */
	public static final int REACH = 9;

	/** How far the stream runs out of the crater, in cells from the site. */
	static final int STREAM_LEN = 6;

	static long hash( long seed, long x, long y ){
		long h = seed ^ 0x3C6EF372L;
		h ^= x * 0x9E3779B97F4A7C15L;
		h = Long.rotateLeft( h, 27 );
		h ^= y * 0xC2B2AE3D27D4EB4FL;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		h *= 0xC4CEB9FE1A85EC53L;
		h ^= h >>> 33;
		return h;
	}

	// ------------------------------------------------------------------ placement

	/** The volcano of a sector every other place left empty (WorldStructures.landType), or NONE. */
	static WorldStructures.Site site( long seed, int sx, int sy ){
		if (!rolled( seed, sx, sy )) return WorldStructures.Site.NONE;
		int cx = WorldStructures.siteX( seed, sx, sy ), cy = WorldStructures.siteY( seed, sx, sy );
		if (Math.abs( cx ) < WorldModel.TOWN_IN + 48 && Math.abs( cy ) < WorldModel.TOWN_IN + 48) return WorldStructures.Site.NONE;
		WorldModel.Sample smp = new WorldModel.Sample();
		WorldModel.Biome biome = WorldModel.sample( seed, cx, cy, 0f, smp ).biome;
		if (!dry( biome )) return WorldStructures.Site.NONE;
		if (roll( seed, sx, sy ) >= odds( biome, coastal( seed, cx, cy, smp ) )) return WorldStructures.Site.NONE;
		if (!clearOfPlaces( seed, sx, sy, cx, cy )) return WorldStructures.Site.NONE;
		if (!landClear( seed, cx, cy, REACH + 1, smp )) return WorldStructures.Site.NONE;
		if (!clearOfRoads( seed, cx, cy, REACH + 1 )) return WorldStructures.Site.NONE;
		return WorldStructures.Site.VOLCANO;
	}

	//what the sector's own hash asks for, before the land is looked at
	static boolean rolled( long seed, int sx, int sy ){
		return roll( seed, sx, sy ) < ODDS_HIGHLAND * COAST_FACTOR;
	}

	//the sector's own roll, in [0, 1)
	static float roll( long seed, int sx, int sy ){
		return (hash( seed ^ VOLCANO_SALT, sx, sy ) >>> 40) / (float) (1 << 24);
	}

	/** The share of empty sectors on this land that ask for a volcano. */
	public static float odds( WorldModel.Biome biome, boolean coastal ){
		float odds;
		switch (biome){
			case FOOTHILLS: case MOUNTAIN:  odds = ODDS_HIGHLAND; break;
			case TUNDRA: case SNOWFIELD:    odds = ODDS_COLD; break;
			case DESERT:                    odds = ODDS_DESERT; break;
			case PLAINS: case MEADOW: case FOREST: odds = ODDS_LOWLAND; break;
			default: return 0f;
		}
		return coastal ? odds * COAST_FACTOR : odds;
	}

	//is the sea within COAST cells of a site, along the eight winds?
	private static boolean coastal( long seed, int cx, int cy, WorldModel.Sample smp ){
		for (int dy = -1; dy <= 1; dy++){
			for (int dx = -1; dx <= 1; dx++){
				if (dx == 0 && dy == 0) continue;
				for (int d = COAST / 2; d <= COAST; d += COAST / 2){
					if (WorldModel.sample( seed, cx + dx * d, cy + dy * d, 0f, smp ).biome == WorldModel.Biome.OCEAN) return true;
				}
			}
		}
		return false;
	}

	//land a cone can stand on: no water, no bog, no shore
	private static boolean dry( WorldModel.Biome b ){
		return b != WorldModel.Biome.OCEAN && b != WorldModel.Biome.RIVER
				&& b != WorldModel.Biome.SWAMP && b != WorldModel.Biome.BEACH;
	}

	private static boolean landClear( long seed, int cx, int cy, int r, WorldModel.Sample smp ){
		for (int y = cy - r; y <= cy + r; y++){
			for (int x = cx - r; x <= cx + r; x++){
				WorldModel.sample( seed, x, y, 0f, smp );
				if (!dry( smp.biome ) || WorldLayers.band( smp.elev ) != 0) return false;
				if (WindowGenerator.mouthCandidate( seed, x, y )) return false;
			}
		}
		return true;
	}

	private static boolean clearOfRoads( long seed, int cx, int cy, int r ){
		for (int y = cy - r; y <= cy + r; y++){
			for (int x = cx - r; x <= cx + r; x++){
				if (WorldStructures.onRoad( seed, x, y )) return false;
			}
		}
		return true;
	}

	//clear of the grounds of every place the cascade laid round it (a village's with its fields)
	private static boolean clearOfPlaces( long seed, int sx, int sy, int cx, int cy ){
		for (int dy = -2; dy <= 2; dy++){
			for (int dx = -2; dx <= 2; dx++){
				if (dx == 0 && dy == 0) continue;
				WorldStructures.Site t = WorldStructures.baseType( seed, sx + dx, sy + dy );
				if (t == WorldStructures.Site.NONE) continue;
				int other = t == WorldStructures.Site.VILLAGE
						? WorldStructures.settlementLayout( seed, sx + dx, sy + dy )[0] + WorldStructures.FIELD_REACH + 1
						: WorldStructures.SITE_REACH;
				int d = Math.max( Math.abs( WorldStructures.siteX( seed, sx + dx, sy + dy ) - cx ),
						Math.abs( WorldStructures.siteY( seed, sx + dx, sy + dy ) - cy ) );
				if (d <= other + REACH + 2) return false;
			}
		}
		return true;
	}

	// ------------------------------------------------------------------ the cells

	/** The crater's half-widths, east-west and north-south. */
	static float[] craterRadii( long seed, int sx, int sy ){
		long h = hash( seed ^ SHAPE_SALT, sx, sy );
		float a = 2.4f + ((h >>> 8) & 7) * 0.13f, b = 2.0f + ((h >>> 12) & 7) * 0.11f;
		return ((h >>> 16) & 1) == 0 ? new float[]{ a, b } : new float[]{ b, a };
	}

	//how far a cell lies out from the crater's middle, its rim at 1, roughened by the cell's hash
	private static float norm( long seed, float rx, float ry, int dx, int dy, int wx, int wy ){
		float ex = dx / rx, ey = dy / ry;
		float wob = ((hash( seed ^ CELL_SALT, wx, wy ) >>> 24) & 0xFF) / 255f * 0.2f - 0.1f;
		return (float) Math.sqrt( ex * ex + ey * ey ) + wob;
	}

	//the stream's column, in cells east of the site, on the row dy (north of the crater): it wanders
	//a cell either way as it runs
	private static int streamX( long seed, int sx, int sy, int dy ){
		long h = hash( seed ^ SHAPE_SALT, sx * 31L + dy, sy );
		int lean = (int)((hash( seed ^ SHAPE_SALT, sx, sy ) >>> 20) & 1) == 0 ? 1 : -1;
		return lean * ((-dy) / 3) + (int)(Math.floorMod( h, 3 )) - 1;
	}

	private static boolean stream( long seed, int sx, int sy, int dx, int dy ){
		return dy < 0 && dy >= -STREAM_LEN && dx == streamX( seed, sx, sy, dy );
	}

	/** Is this cell of the volcano in sector (sx, sy) open lava: its crater or its stream? */
	static boolean lavaOf( long seed, int sx, int sy, int wx, int wy ){
		int cx = WorldStructures.siteX( seed, sx, sy ), cy = WorldStructures.siteY( seed, sx, sy );
		int dx = wx - cx, dy = wy - cy;
		if (Math.abs( dx ) > REACH || Math.abs( dy ) > REACH) return false;
		float[] r = craterRadii( seed, sx, sy );
		return norm( seed, r[0], r[1], dx, dy, wx, wy ) < 1f || stream( seed, sx, sy, dx, dy );
	}

	//the scorched ring's outer edge and the ash's, in cells out from the rim
	private static final float SCORCH = 2.2f, ASH = 5.6f;

	//how many cells a cell lies out from the lava: from the crater's rim, or from the stream
	private static float out( long seed, int sx, int sy, float[] r, int dx, int dy, int wx, int wy ){
		float n = norm( seed, r[0], r[1], dx, dy, wx, wy );
		float d = (n - 1f) * (r[0] + r[1]) * 0.5f;
		for (int y = -STREAM_LEN; y < 0; y++){
			int x = streamX( seed, sx, sy, y );
			d = Math.min( d, Math.max( Math.abs( dx - x ), Math.abs( dy - y ) ) - 0.2f );
		}
		return d;
	}

	//the way up to the crater from the south: no rock in it
	private static boolean approach( int dx, int dy ){
		return dy > 0 && Math.abs( dx ) <= 1;
	}

	/** The terrain a volcano lays on a world cell, -1 where it lays none. */
	static int terrain( long seed, int sx, int sy, int wx, int wy ){
		int cx = WorldStructures.siteX( seed, sx, sy ), cy = WorldStructures.siteY( seed, sx, sy );
		int dx = wx - cx, dy = wy - cy;
		if (Math.abs( dx ) > REACH || Math.abs( dy ) > REACH) return -1;
		if (lavaOf( seed, sx, sy, wx, wy )) return Terrain.CUSTOM_DECO;
		//the thermal spring: a pool of hot water on the ash, open ground all round it
		int sd = springDist( seed, sx, sy, dx, dy );
		if (sd <= 1) return Terrain.WATER;
		if (sd == 2) return Terrain.EMPTY;
		float[] r = craterRadii( seed, sx, sy );
		float d = out( seed, sx, sy, r, dx, dy, wx, wy );
		if (d < SCORCH){
			//a fumarole now and then, never on the way up and never two side by side
			if (!approach( dx, dy ) && Math.floorMod( hash( seed ^ VENT_SALT, wx, wy ), 11 ) == 0
					&& Math.floorMod( hash( seed ^ VENT_SALT, wx - 1, wy ), 11 ) != 0
					&& Math.floorMod( hash( seed ^ VENT_SALT, wx, wy - 1 ), 11 ) != 0) return Terrain.CUSTOM_DECO_EMPTY;
			return Terrain.EMBERS;
		}
		//the ash thins out towards the land it lies on
		long h = hash( seed ^ ROCK_SALT, wx, wy );
		float edge = ASH + ((h >>> 16) & 0xFF) / 255f * 2.4f - 1.2f;
		if (d >= edge) return -1;
		if (!approach( dx, dy ) && Math.floorMod( h, 7 ) == 0) return Terrain.BOULDER;
		return Terrain.EMPTY;
	}

	// ------------------------------------------------------------------ the thermal spring

	/** How far the spring's middle lies from the site, east or west of the crater by the sector's
	 *  hash: clear of the scorched ring, so no one soaking in it is beside the lava. */
	public static final int SPRING_OUT = 7;

	//which side the spring lies on: -1 west, 1 east
	static int springSide( long seed, int sx, int sy ){
		return ((hash( seed ^ SHAPE_SALT, sx, sy ) >>> 20) & 1) == 0 ? -1 : 1;
	}

	//the Chebyshev distance of a cell (by its offset from the site) from the spring's middle
	private static int springDist( long seed, int sx, int sy, int dx, int dy ){
		return Math.max( Math.abs( dx - springSide( seed, sx, sy ) * SPRING_OUT ), Math.abs( dy - 1 ) );
	}

	/** Is this world cell the hot water of a volcano's thermal spring? */
	public static boolean spring( long seed, int wx, int wy ){
		Place p = placeAt( seed, wx, wy );
		return p != null && springDist( seed, p.sx, p.sy, wx - p.cx, wy - p.cy ) <= 1;
	}

	/** The middle of a volcano's spring. */
	public static int[] springCell( long seed, Place p ){
		return new int[]{ p.cx + springSide( seed, p.sx, p.sy ) * SPRING_OUT, p.cy + 1 };
	}

	/** The world cell a hero walks up to a volcano from: on the ash south of its crater. */
	public static int[] approach( long seed, Place p ){
		//south from the crater's heart to the first cell that is not lava, and one more: near enough
		//to cast into it, not so near that it scorches
		int dy = 1;
		while (dy < REACH - 1 && lavaOf( seed, p.sx, p.sy, p.cx, p.cy + dy )) dy++;
		return new int[]{ p.cx, p.cy + dy + 1 };
	}

	// ------------------------------------------------------------------ the places of an area

	/** A volcano: its sector and its site. */
	public static final class Place {
		public final int sx, sy, cx, cy;

		Place( int sx, int sy, int cx, int cy ){
			this.sx = sx;
			this.sy = sy;
			this.cx = cx;
			this.cy = cy;
		}

		/** The key it is kept by (WorldStructures.sectorOf). */
		public long key(){
			return WorldStructures.sectorOf( sx, sy );
		}
	}

	private static Place placeOf( long seed, int sx, int sy ){
		return new Place( sx, sy, WorldStructures.siteX( seed, sx, sy ), WorldStructures.siteY( seed, sx, sy ) );
	}

	/** Every volcano whose reach meets the world rect [wx0, wx1] x [wy0, wy1]. */
	public static ArrayList<Place> places( long seed, int wx0, int wy0, int wx1, int wy1 ){
		ArrayList<Place> out = new ArrayList<>();
		int sx0 = Math.floorDiv( wx0, WorldStructures.SECTOR ) - 1, sy0 = Math.floorDiv( wy0, WorldStructures.SECTOR ) - 1;
		int sx1 = Math.floorDiv( wx1, WorldStructures.SECTOR ) + 1, sy1 = Math.floorDiv( wy1, WorldStructures.SECTOR ) + 1;
		for (int sy = sy0; sy <= sy1; sy++){
			for (int sx = sx0; sx <= sx1; sx++){
				if (!rolled( seed, sx, sy ) || WorldStructures.siteType( seed, sx, sy ) != WorldStructures.Site.VOLCANO) continue;
				Place p = placeOf( seed, sx, sy );
				int r = REACH + 1;
				if (p.cx + r < wx0 || p.cx - r > wx1 || p.cy + r < wy0 || p.cy - r > wy1) continue;
				out.add( p );
			}
		}
		return out;
	}

	/** The volcano whose own cells hold this world cell (not merely its reach), or null. */
	public static Place placeAt( long seed, int wx, int wy ){
		int sx0 = Math.floorDiv( wx, WorldStructures.SECTOR ), sy0 = Math.floorDiv( wy, WorldStructures.SECTOR );
		for (int sy = sy0 - 1; sy <= sy0 + 1; sy++){
			for (int sx = sx0 - 1; sx <= sx0 + 1; sx++){
				if (!rolled( seed, sx, sy ) || WorldStructures.siteType( seed, sx, sy ) != WorldStructures.Site.VOLCANO) continue;
				if (terrain( seed, sx, sy, wx, wy ) == -1) continue;
				return placeOf( seed, sx, sy );
			}
		}
		return null;
	}

	/** Is this world cell open lava? */
	public static boolean lava( long seed, int wx, int wy ){
		int sx0 = Math.floorDiv( wx, WorldStructures.SECTOR ), sy0 = Math.floorDiv( wy, WorldStructures.SECTOR );
		for (int sy = sy0 - 1; sy <= sy0 + 1; sy++){
			for (int sx = sx0 - 1; sx <= sx0 + 1; sx++){
				if (!rolled( seed, sx, sy ) || WorldStructures.siteType( seed, sx, sy ) != WorldStructures.Site.VOLCANO) continue;
				if (lavaOf( seed, sx, sy, wx, wy )) return true;
			}
		}
		return false;
	}

	/** The volcanoes within `sectors` sectors of a world cell, nearest first. */
	public static ArrayList<Place> near( long seed, int wx, int wy, int sectors ){
		int sx0 = Math.floorDiv( wx, WorldStructures.SECTOR ), sy0 = Math.floorDiv( wy, WorldStructures.SECTOR );
		ArrayList<Place> out = new ArrayList<>();
		for (int sy = sy0 - sectors; sy <= sy0 + sectors; sy++){
			for (int sx = sx0 - sectors; sx <= sx0 + sectors; sx++){
				//the cheap hash first: most sectors never ask the land
				if (!rolled( seed, sx, sy ) || WorldStructures.siteType( seed, sx, sy ) != WorldStructures.Site.VOLCANO) continue;
				out.add( placeOf( seed, sx, sy ) );
			}
		}
		out.sort( (a, b) -> Long.compare( dist2( a, wx, wy ), dist2( b, wx, wy ) ) );
		return out;
	}

	private static long dist2( Place p, int wx, int wy ){
		long dx = p.cx - wx, dy = p.cy - wy;
		return dx * dx + dy * dy;
	}

	// ------------------------------------------------------------------ heat

	/** The degrees a volcano adds to the air: beside the lava and on the scorched ring, and out on
	 *  the ash. */
	public static final int HEAT_NEAR = 30, HEAT_FAR = 12;

	/** The window cells a volcano warms, in degrees (HEAT_NEAR, HEAT_FAR); null when there is none. */
	public static byte[] heat( long seed, int ox, int oy, int w, int h ){
		byte[] out = null;
		for (Place p : places( seed, ox, oy, ox + w - 1, oy + h - 1 )){
			float[] r = craterRadii( seed, p.sx, p.sy );
			for (int wy = p.cy - REACH; wy <= p.cy + REACH; wy++){
				for (int wx = p.cx - REACH; wx <= p.cx + REACH; wx++){
					int x = wx - ox, y = wy - oy;
					if (x < 0 || y < 0 || x >= w || y >= h) continue;
					float d = out( seed, p.sx, p.sy, r, wx - p.cx, wy - p.cy, wx, wy );
					//the spring's water is as warm as the scorched ring, the ground round it as the ash
					int sd = springDist( seed, p.sx, p.sy, wx - p.cx, wy - p.cy );
					if (d >= ASH + 1.2f && sd > 2) continue;
					if (out == null) out = new byte[w * h];
					out[x + y * w] = (byte)(d < SCORCH + 0.5f || sd <= 1 ? HEAT_NEAR : HEAT_FAR);
				}
			}
		}
		return out;
	}

	// ------------------------------------------------------------------ the look

	//the tiles of environment/custom_tiles/volcano.png (tools/assets/volcano_art.py draws them)
	public static final int ART_LAVA = 0;        //0 + side mask (1 N, 2 E, 4 S, 8 W): the sides that meet the rock, crusted
	public static final int ART_FUMAROLE = 16;   //2 versions
	public static final int ART_SPRING = 18;     //2 versions: the steam over the spring's water

	/**
	 * The lava and the fumaroles of the volcanoes a window holds, for tiles/VolcanoArt: a tile of
	 * volcano.png per window cell, -1 for none; null when no volcano reaches the window. A tile shows
	 * only while its cell still holds what the volcano laid. Pure: a network mirror lays the host's.
	 */
	public static int[] art( long seed, int ox, int oy, int[] map, int w, int h ){
		ArrayList<Place> ps = places( seed, ox, oy, ox + w - 1, oy + h - 1 );
		if (ps.isEmpty()) return null;
		int[] ground = new int[w * h];
		java.util.Arrays.fill( ground, -1 );
		for (Place p : ps){
			for (int wy = p.cy - REACH; wy <= p.cy + REACH; wy++){
				for (int wx = p.cx - REACH; wx <= p.cx + REACH; wx++){
					int x = wx - ox, y = wy - oy;
					if (x < 0 || y < 0 || x >= w || y >= h) continue;
					int cell = x + y * w;
					int t = terrain( seed, p.sx, p.sy, wx, wy );
					if (t == -1 || map[cell] != t) continue;
					if (t == Terrain.CUSTOM_DECO){
						int mask = 0;
						if (!lavaOf( seed, p.sx, p.sy, wx, wy - 1 )) mask |= 1;
						if (!lavaOf( seed, p.sx, p.sy, wx + 1, wy )) mask |= 2;
						if (!lavaOf( seed, p.sx, p.sy, wx, wy + 1 )) mask |= 4;
						if (!lavaOf( seed, p.sx, p.sy, wx - 1, wy )) mask |= 8;
						ground[cell] = ART_LAVA + mask;
					} else if (t == Terrain.CUSTOM_DECO_EMPTY){
						ground[cell] = ART_FUMAROLE + (int)(hash( seed ^ LOOK_SALT, wx, wy ) & 1);
					} else if (t == Terrain.WATER){
						ground[cell] = ART_SPRING + (int)(hash( seed ^ LOOK_SALT, wx, wy ) & 1);
					}
				}
			}
		}
		return ground;
	}
}
