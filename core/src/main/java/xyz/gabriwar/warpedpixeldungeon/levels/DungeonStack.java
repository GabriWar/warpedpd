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

package xyz.gabriwar.warpedpixeldungeon.levels;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.Statistics;
import xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.Room;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.special.PitRoom;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.special.WeakFloorRoom;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * The dungeon's floors as one stack: floors 1 to 25 lie one over the other in the world's own
 * cells, under the town's north gate, so a chasm of a floor is a hole onto the cells straight
 * below it. A chasm shows the floor below (and through that floor's chasms the ones under it),
 * a fall lands under where it began and goes on through every chasm it lands in, and a floor
 * with a chasm has the floor below built ahead of the hero so there is something to show.
 * <p>
 * A floor's place: under the anchor, slid by up to SLIDE cells either way to where the most of
 * the chasms of the floor above open onto its open ground and the least onto its rock; a floor
 * with a pit room lies with that room under the weak floor that drops into it. The floor is
 * moved, nothing in it is, and once placed it stays (the places are saved). The stairs are not
 * lined up: a staircase runs as long as it has to.
 * <p>
 * A plan is what is known of a floor without loading it: its size, its place and its terrain.
 * Plans are a cache, never saved: one is taken from the floor as it is saved or made, or read
 * from the floor's file. The game keeps the floors' places and the list of floors built ahead.
 */
public class DungeonStack {

	/** the stack's floors, on branch 0 */
	public static final int FIRST = 1, LAST = 25;
	/** how many floors down a chasm shows apart (GameScene.BelowGround's hazes); deeper ground is drawn as the last */
	public static final int LAYERS = 2;
	/** false: no floor is built ahead (the tests' own walk of a run as it was before the stack) */
	public static boolean buildsAhead = true;

	/** the world cell the stack is centred under: the town's north gate, the dungeon's front door */
	public static final int ANCHOR_X = WorldStructures.townWorldX( WorldStructures.TOWN_DUNGEON_GATE );
	public static final int ANCHOR_Y = WorldStructures.townWorldY( WorldStructures.TOWN_DUNGEON_GATE );

	public static class Plan {
		public int w, h;
		/** the world cell of the floor's cell 0 */
		public int ox, oy;
		public int[] map;
		/** the cells that are the cave's (Level.cave), null for a floor not laid over one */
		public boolean[] cave;
		//the weak floor's room and the pit room, {left, top, right, bottom} walls included, or null
		int[] weak, pit;

		/** the floor's cell under this world cell, -1 outside the floor */
		public int cell( int wx, int wy ){
			int x = wx - ox, y = wy - oy;
			return x < 0 || y < 0 || x >= w || y >= h ? -1 : x + y * w;
		}

		/** the terrain there: solid rock outside the floor */
		public int terrain( int wx, int wy ){
			int c = cell( wx, wy );
			return c == -1 ? Terrain.WALL : map[c];
		}
	}

	private static final SparseArray<Plan> plans = new SparseArray<>();
	//where each floor was put: {ox, oy, w, h} by depth, kept for good (a floor's ground changes as it
	//is played on, and its place must not)
	private static final SparseArray<int[]> places = new SparseArray<>();
	/** how far a floor may be slid off the anchor to bring its open ground under the chasms above */
	public static final int SLIDE = 12;
	/** floors built ahead that the hero has not arrived on yet: their file exists, Dungeon.generatedLevels lacks them */
	public static final ArrayList<Integer> pregenerated = new ArrayList<>();
	/** a floor is being built ahead: Dungeon.newLevel counts no arrival */
	public static boolean pregenerating;

	/** A floor of the stack? */
	public static boolean stacked( int depth, int branch ){
		return branch == 0 && depth >= FIRST && depth <= LAST;
	}

	public static void reset(){
		plans.clear();
		places.clear();
		fellFrom.clear();
		pregenerated.clear();
		pregenerating = false;
		arrival = -1;
		crossing = false;
		crossed = false;
		embedded = false;
		xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.deep = false;
		stamps = new Stamp[xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.DEEP_BELOW + 1][];
	}

	/** Dungeon.init: a run that begins now has its dungeon in the caves. */
	public static void begin(){
		reset();
		embedded = true;
		//...and a cave slice beside every floor of it, as dangerous as the floor
		xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.deep = true;
	}

	private static final String PREGENERATED = "stack_pregenerated";
	private static final String PLACES = "stack_places";
	private static final String EMBEDDED = "stack_embedded";

	public static void storeInBundle( Bundle bundle ){
		int[] arr = new int[pregenerated.size()];
		for (int i = 0; i < arr.length; i++) arr[i] = pregenerated.get( i );
		bundle.put( PREGENERATED, arr );
		int[] depths = places.keyArray();
		int[] flat = new int[depths.length * 5];
		for (int i = 0; i < depths.length; i++){
			int[] at = places.get( depths[i] );
			flat[i * 5] = depths[i];
			System.arraycopy( at, 0, flat, i * 5 + 1, 4 );
		}
		bundle.put( PLACES, flat );
		bundle.put( EMBEDDED, embedded );
	}

	public static void restoreFromBundle( Bundle bundle ){
		reset();
		if (bundle.contains( PREGENERATED )){
			for (int d : bundle.getIntArray( PREGENERATED )) pregenerated.add( d );
		}
		if (bundle.contains( PLACES )){
			int[] flat = bundle.getIntArray( PLACES );
			for (int i = 0; i + 4 < flat.length; i += 5){
				places.put( flat[i], new int[]{ flat[i + 1], flat[i + 2], flat[i + 3], flat[i + 4] } );
			}
		}
		//(a run begun before the dungeon stood in the caves keeps the dungeon it has)
		embedded = bundle.getBoolean( EMBEDDED );
		xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.deep = embedded;
	}

	// ------------------------------------------------------------------ plans

	/** The floor's plan taken from the floor itself (as it is saved, made or arrived on). */
	public static Plan record( Level level, int depth ){
		return record( level, depth, 0 );
	}

	//the main dungeon's floors by their depth; another dungeon's (levels/Delves) by its branch too
	private static int key( int depth, int branch ){
		return branch * 1000 + depth;
	}

	public static Plan record( Level level, int depth, int branch ){
		Plan p = new Plan();
		p.w = level.width();
		p.h = level.height();
		p.map = level.map.clone();
		p.cave = level.cave == null ? null : level.cave.clone();
		if (level instanceof RegularLevel && ((RegularLevel) level).rooms() != null){
			for (Room r : ((RegularLevel) level).rooms()){
				if (r instanceof WeakFloorRoom) p.weak = new int[]{ r.left, r.top, r.right, r.bottom };
				else if (r instanceof PitRoom)  p.pit  = new int[]{ r.left, r.top, r.right, r.bottom };
			}
		}
		place( p, depth, branch );
		plans.put( key( depth, branch ), p );
		return p;
	}

	/** The plan of a floor, or null when the floor does not exist yet. */
	public static Plan plan( int depth ){
		return plan( depth, 0 );
	}

	public static Plan plan( int depth, int branch ){
		if (branch == 0 && (depth < FIRST || depth > LAST)) return null;
		Plan p = plans.get( key( depth, branch ) );
		if (p != null) return p;
		if (!Dungeon.levelHasBeenGenerated( depth, branch ) && !pregenerated.contains( key( depth, branch ) )) return null;
		try {
			String file = GamesInProgress.depthFile( GamesInProgress.curSlot, depth, branch );
			if (!FileUtils.fileExists( file )) return null;
			//read without building the floor: a Level restored sets the path finder's size for itself
			Bundle level = FileUtils.bundleFromFile( file ).getBundle( "level" );
			p = new Plan();
			p.w = level.getInt( "width" );
			p.h = level.getInt( "height" );
			p.map = level.getIntArray( "map" );
			if (p.map == null || p.map.length != p.w * p.h) return null;
			if (level.contains( "stack_cave" )) p.cave = level.getBooleanArray( "stack_cave" );
			if (level.contains( "rooms" )){
				for (Bundlable b : level.getCollection( "rooms" )){
					if (!(b instanceof Room)) continue;
					Room r = (Room) b;
					if (r instanceof WeakFloorRoom) p.weak = new int[]{ r.left, r.top, r.right, r.bottom };
					else if (r instanceof PitRoom)  p.pit  = new int[]{ r.left, r.top, r.right, r.bottom };
				}
			}
			place( p, depth, branch );
			plans.put( key( depth, branch ), p );
			return p;
		} catch (Exception e){
			WarpedPixelDungeon.reportException( e );
			return null;
		}
	}

	//the floor's place: the one it was given, or (a floor never placed, or made anew at another
	//size) worked out now and kept
	private static void place( Plan p, int depth, int branch ){
		int[] at = places.get( key( depth, branch ) );
		if (at != null && at[2] == p.w && at[3] == p.h){
			p.ox = at[0];
			p.oy = at[1];
			return;
		}
		if (branch != 0){
			//another dungeon of the world: every floor centred under its own stairway
			xyz.gabriwar.warpedpixeldungeon.levels.Delves.Entry e = xyz.gabriwar.warpedpixeldungeon.levels.Delves.byBranch( branch );
			long seed = worldSeed();
			p.ox = (e == null ? ANCHOR_X : xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteX( seed, e.sx, e.sy )) - p.w / 2;
			p.oy = (e == null ? ANCHOR_Y : xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteY( seed, e.sx, e.sy )) - p.h / 2;
			places.put( key( depth, branch ), new int[]{ p.ox, p.oy, p.w, p.h } );
			return;
		}
		p.ox = ANCHOR_X - p.w / 2;
		p.oy = ANCHOR_Y - p.h / 2;
		Plan above = plan( depth - 1 );
		if (above != null && p.pit != null && above.weak != null){
			//the pit room centred under the weak floor that drops into it
			p.ox = above.ox + (above.weak[0] + above.weak[2]) / 2 - (p.pit[0] + p.pit[2]) / 2;
			p.oy = above.oy + (above.weak[1] + above.weak[3]) / 2 - (p.pit[1] + p.pit[3]) / 2;
		} else if (above != null){
			slideUnder( p, above );
		}
		places.put( key( depth, branch ), new int[]{ p.ox, p.oy, p.w, p.h } );
	}

	//slid to where the most chasm cells of the floor above have open ground of this floor under
	//them; of the slides as good, the shortest
	private static void slideUnder( Plan p, Plan above ){
		int n = 0;
		int[] cx = new int[above.map.length], cy = new int[above.map.length];
		for (int c = 0; c < above.map.length; c++){
			if (above.map[c] != Terrain.CHASM) continue;
			cx[n] = above.ox + c % above.w;
			cy[n++] = above.oy + c / above.w;
		}
		if (n == 0) return;
		int bx = 0, by = 0;
		long best = Long.MIN_VALUE;
		for (int sy = -SLIDE; sy <= SLIDE; sy++){
			for (int sx = -SLIDE; sx <= SLIDE; sx++){
				int open = 0;
				for (int i = 0; i < n; i++){
					int x = cx[i] - p.ox - sx, y = cy[i] - p.oy - sy;
					if (x >= 0 && y >= 0 && x < p.w && y < p.h && !rock( p.map[x + y * p.w] )) open++;
				}
				long score = open * 10000L - (sx * sx + sy * sy);
				if (score > best){
					best = score;
					bx = sx;
					by = sy;
				}
			}
		}
		p.ox += bx;
		p.oy += by;
	}

	/** Rock seen from above: the top of a wall shows there, and nothing lands on it. */
	public static boolean rock( int terrain ){
		return terrain == Terrain.WALL || terrain == Terrain.WALL_DECO || terrain == Terrain.SECRET_DOOR;
	}

	// ------------------------------------------------------------------ built ahead

	/**
	 * Called as a floor is about to be entered (Dungeon.switchLevel, nothing live yet): its plan
	 * is taken, and while a chasm of it opens onto a floor that does not exist, that floor is
	 * built and saved, so the chasm has ground to show and a fall has somewhere to pass.
	 */
	public static void prepare( Level level ){
		if (level == null || level.netMirror || !stacked( Dungeon.depth, Dungeon.branch )) return;
		int depth = Dungeon.depth;
		embed( level, depth );
		Plan top = record( level, depth );
		try {
			//the world cells still falling: the floor's chasms, then those of them over a chasm below
			ArrayList<int[]> open = new ArrayList<>();
			for (int c = 0; c < top.map.length; c++){
				if (top.map[c] == Terrain.CHASM) open.add( new int[]{ top.ox + c % top.w, top.oy + c / top.w } );
			}
			//(as far down as the view shows: a fall builds what it passes itself)
			for (int d = depth + 1; buildsAhead && d <= Math.min( LAST, depth + LAYERS ) && !open.isEmpty(); d++){
				Plan p = plan( d );
				if (p == null){
					pregenerate( d );
					p = plan( d );
					if (p == null) break;
				}
				ArrayList<int[]> deeper = new ArrayList<>();
				for (int[] at : open) if (p.terrain( at[0], at[1] ) == Terrain.CHASM) deeper.add( at );
				open = deeper;
			}
		} catch (Exception e){
			//the floor below stays unbuilt: its chasms show the dark, as they always did
			WarpedPixelDungeon.reportException( e );
		}
	}

	//the floor at this depth built as the hero's arrival would build it, and saved; no arrival is counted
	private static void pregenerate( int depth ) throws java.io.IOException {
		pregenerate( depth, 0 );
	}

	private static void pregenerate( int depth, int branch ) throws java.io.IOException {
		if (Dungeon.levelHasBeenGenerated( depth, branch ) || pregenerated.contains( key( depth, branch ) )) return;
		int was = Dungeon.depth, wasBranch = Dungeon.branch;
		boolean first = Dungeon.firstArrival;
		pregenerating = true;
		try {
			Dungeon.depth = depth;
			Dungeon.branch = branch;
			Level level = Dungeon.newLevel();
			Dungeon.level = level;
			embed( level, depth );
			record( level, depth, branch );
			Dungeon.saveLevel( GamesInProgress.curSlot );
			pregenerated.add( key( depth, branch ) );
		} finally {
			pregenerating = false;
			Dungeon.level = null;
			Actor.clear();
			Dungeon.depth = was;
			Dungeon.branch = wasBranch;
			Dungeon.firstArrival = first;
		}
	}

	/** Dungeon.newLevel: the floor built ahead for this depth, read back from its file, or null. */
	public static Level takePregenerated( int depth, int branch ){
		if (pregenerating || !pregenerated.contains( key( depth, branch ) )) return null;
		pregenerated.remove( Integer.valueOf( key( depth, branch ) ) );
		try {
			Bundle bundle = FileUtils.bundleFromFile( GamesInProgress.depthFile( GamesInProgress.curSlot, depth, branch ) );
			return (Level) bundle.get( "level" );
		} catch (Exception e){
			//its file is gone or broken: the floor is built now, as it would have been
			WarpedPixelDungeon.reportException( e );
			return null;
		}
	}

	// ------------------------------------------------------------------ the dungeon in the caves

	/**
	 * A run begun with this has its dungeon standing IN the caves of the world: cave slice -d is
	 * the rock floor d is built in. A floor is made as ever, with MARGIN cells of rock left round
	 * it (RegularPainter), and is then laid over the cave (embed): every cell that is not the
	 * floor's skeleton (its open cells and the one wall round them) takes the cave slice's own
	 * terrain for its world cell. So the cave runs up to the dungeon's walls and round them, and
	 * through the rock between its rooms; only the skeleton overwrites it.
	 *
	 * A wall with the floor on one side and open cave on the other is CRACKED, and a bomb's blast
	 * breaks it as it breaks any wall: the hero walks out into the cave, on the same floor, on the
	 * same screen. On some floors (WarpedRooms.caveBreach) one such wall is a barricade instead.
	 *
	 * The floor's level ends MARGIN cells out. A hero who walks to within EDGE cells of its end is
	 * handed to the cave slice's own level on the same world cell (edge, leave), and one who walks
	 * the slice into a floor's ground is handed to the floor (enter): the outer EDGE cells of the
	 * floor's level are the slice's ground, seen from the floor; the rest is the floor's, and the
	 * slice wears it (stamp). Boss floors are not embedded: the slice has solid rock there.
	 */
	public static boolean embedded;
	public static final int MARGIN = 24, EDGE = 12;
	public static final String CRACK = "cave_crack";

	private static long worldSeed(){
		return xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel.worldSeedOf( Dungeon.seed );
	}

	/** Is this floor laid over its cave slice? */
	public static boolean embeds( int depth, int branch ){
		return embedded && slice( depth, branch ) != 0;
	}

	/** The cave slice a floor stands in (its altitude, below 0), or 0 for a floor that stands in
	 *  none: the main dungeon's floor N in slice -N (not its boss floors), the Nth floor of another
	 *  dungeon of the world (a barrow, a buried temple) in slice -N under its stairway. */
	public static int slice( int depth, int branch ){
		int alt = 0;
		if (branch == 0){
			if (stacked( depth, 0 ) && !Dungeon.bossLevel( depth )) alt = -depth;
		} else {
			xyz.gabriwar.warpedpixeldungeon.levels.Delves.Entry e = xyz.gabriwar.warpedpixeldungeon.levels.Delves.byBranch( branch );
			int f = e == null ? -1 : e.floorOf( depth );
			if (f >= 0) alt = -(f + 1);
		}
		return alt != 0 && xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.exists( alt ) ? alt : 0;
	}

	/** RegularPainter: the rock left round the floor being made, for the cave to lie in. */
	public static int margin(){
		return embeds( Dungeon.depth, Dungeon.branch ) ? MARGIN : 0;
	}


	/** The cave slice's ground on a world cell as a floor wears it: rock, floor, rubble or water. */
	public static int caveTerrain( long seed, int depth, int wx, int wy ){
		//(depth: how many slices down, the main dungeon's floor number)
		if (!xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldModel.caveOpen( seed, wx, wy, -depth )) return Terrain.WALL;
		int t = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.caveGround( seed, -depth, wx, wy );
		if (t == Terrain.WATER || t == Terrain.EMPTY || t == Terrain.EMPTY_DECO) return t;
		return (Terrain.flags[t] & Terrain.SOLID) != 0 && (Terrain.flags[t] & Terrain.PASSABLE) == 0 ? Terrain.WALL : Terrain.EMPTY_DECO;
	}

	/**
	 * The cave's ground close under a floor's walls is part paved: the floor's own flagstones run
	 * out a few cells into it, thinning (most cells beside the wall, some at two, a few at three),
	 * so the two grounds meet in a ragged fringe and never on a line. Looks only: such a cell is
	 * drawn from the floor's own tiles (DungeonTerrainTilemap.CaveGround leaves it be).
	 */
	public static boolean paved( Level level, int cell ){
		boolean[] cave = level.cave;
		if (cave == null || !cave[cell]) return false;
		int t = level.map[cell];
		if (t != Terrain.EMPTY && t != Terrain.EMPTY_DECO) return false;
		boolean[] p = level.cavePaved;
		if (p == null || p.length != cave.length){
			p = new boolean[cave.length];
			int w = level.width(), h = level.height();
			for (int c = 0; c < p.length; c++){
				if (!cave[c]) continue;
				int x = c % w, y = c / w, near = 4;
				for (int dy = -3; dy <= 3; dy++){
					for (int dx = -3; dx <= 3; dx++){
						int ox = x + dx, oy = y + dy;
						if (ox < 0 || oy < 0 || ox >= w || oy >= h || cave[ox + oy * w]) continue;
						near = Math.min( near, Math.max( Math.abs( dx ), Math.abs( dy ) ) );
					}
				}
				if (near > 3) continue;
				int roll = (int) Math.floorMod( mix( Dungeon.seed ^ 0x9A7EDL, c + 7919 * Dungeon.depth ), 100 );
				p[c] = roll < (near == 1 ? 72 : near == 2 ? 40 : 16);
			}
			level.cavePaved = p;
		}
		return p[cell];
	}

	private static boolean masonry( int terrain ){
		return terrain == Terrain.WALL || terrain == Terrain.WALL_DECO;
	}

	/**
	 * A floor just made (built ahead, or entered with none made) is laid over its cave slice, once.
	 */
	public static void embed( Level level, int depth ){
		final int branch = Dungeon.branch, k = -slice( depth, branch );
		if (level == null || level.netMirror || level.cave != null || !embedded || k == 0) return;
		if (!(level instanceof RegularLevel) || level.width() <= 2 * MARGIN || level.height() <= 2 * MARGIN) return;
		Plan p = record( level, depth, branch );
		long seed = worldSeed();
		int w = level.width(), h = level.height();
		//(a floor of the void is made with void for its rock: out in the margin that is rock again,
		//so the void is the dungeon's own and the cave lies beyond a rim of wall)
		for (int c = 0; c < level.length(); c++){
			int x = c % w, y = c / w;
			if (level.map[c] == Terrain.CHASM && (x < MARGIN || y < MARGIN || x >= w - MARGIN || y >= h - MARGIN)) level.map[c] = Terrain.WALL;
		}
		boolean[] open = new boolean[level.length()];
		for (int c = 0; c < open.length; c++) open[c] = !masonry( level.map[c] );
		boolean[] cave = new boolean[level.length()];
		for (int y = 0; y < h; y++){
			for (int x = 0; x < w; x++){
				int c = x + y * w;
				if (x == 0 || y == 0 || x == w - 1 || y == h - 1){
					cave[c] = true;
					continue;
				}
				boolean skeleton = false;
				for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) skeleton |= open[c + dx + dy * w];
				if (skeleton) continue;
				cave[c] = true;
				int t = caveTerrain( seed, k, p.ox + x, p.oy + y );
				if (t != Terrain.WALL) level.map[c] = t;
			}
		}
		level.cave = cave;

		//the walls with the floor on one side and open cave on the other
		boolean[] ok = reachable( level );
		ArrayList<Integer> found = new ArrayList<>();
		for (int y = 2; y < h - 2; y++){
			for (int x = 2; x < w - 2; x++){
				int c = x + y * w;
				if (cave[c] || level.map[c] != Terrain.WALL) continue;
				for (int n : new int[]{ -w, 1, w, -1 }){
					int in = c + n, out = c - n;
					if (!ok[in] || !plainFloor( level, in ) || !cave[out] || level.map[out] == Terrain.WALL) continue;
					Room r = ((RegularLevel) level).room( in );
					if (r instanceof xyz.gabriwar.warpedpixeldungeon.levels.rooms.special.SpecialRoom
							|| r instanceof xyz.gabriwar.warpedpixeldungeon.levels.rooms.secret.SecretRoom) continue;
					found.add( c );
					break;
				}
			}
		}
		//by the seed's own order, those that stand apart
		final long salt = seed ^ depth * 0x9E3779B97F4A7C15L;
		java.util.Collections.sort( found, (a, b) -> Long.compare( mix( salt, a ), mix( salt, b ) ) );
		boolean barricade = branch == 0 && xyz.gabriwar.warpedpixeldungeon.levels.rooms.warped.WarpedRooms.caveBreach( Dungeon.seed, depth );
		ArrayList<Integer> kept = new ArrayList<>();
		for (int c : found){
			boolean apart = true;
			for (int o : kept) apart &= Math.max( Math.abs( c % w - o % w ), Math.abs( c / w - o / w ) ) >= 4;
			if (!apart) continue;
			kept.add( c );
			if (barricade){
				//the floor's own way out, shut with planks: fire opens it
				level.map[c] = Terrain.BARRICADE;
				barricade = false;
			} else {
				xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles.placeWall( level, c,
						xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles.CAVE_CRACK, CRACK );
			}
		}
		level.buildFlagMaps();
		level.cleanWalls();
		record( level, depth, branch );
	}

	private static long mix( long salt, int cell ){
		long v = salt + cell * 0xBF58476D1CE4E5B9L;
		v ^= v >>> 31;
		v *= 0x94D049BB133111EBL;
		return v ^ (v >>> 29);
	}

	/** The cracked walls of a floor, in no order. */
	public static ArrayList<Integer> cracks( Level level ){
		ArrayList<Integer> out = new ArrayList<>();
		for (xyz.gabriwar.warpedpixeldungeon.tiles.CustomTilemap t : level.customWalls){
			if (t instanceof xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles.Deco
					&& CRACK.equals( ((xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles.Deco) t).key )){
				out.add( t.tileX + t.tileY * level.width() );
			}
		}
		return out;
	}

	/**
	 * A barrow stands in the caves whether or not the hero may enter it, and while he does not
	 * carry the Amulet its own walls are sealed: no blast breaks them (Bomb), from outside or in.
	 * The Amulet weakens the seal, as it opens the barrow's stairway. A buried temple has none.
	 */
	public static boolean sealed( Level level, int cell ){
		if (level == null || level.cave == null || cell < 0 || cell >= level.cave.length || level.cave[cell]) return false;
		xyz.gabriwar.warpedpixeldungeon.levels.Delves.Entry e = xyz.gabriwar.warpedpixeldungeon.levels.Delves.byBranch( Dungeon.branch );
		if (e == null || e.temple) return false;
		return Dungeon.hero == null || Dungeon.hero.belongings == null
				|| Dungeon.hero.belongings.getItem( xyz.gabriwar.warpedpixeldungeon.items.Amulet.class ) == null;
	}
	/** a blast just now met a sealed wall (told once, by blasted) */
	public static boolean sealHeld;

	/** Bomb.explode, the walls its blast broke (floor now): a cracked one loses its mark. */
	public static void blasted( Level level, java.util.Collection<Integer> walls ){
		if (sealHeld){
			sealHeld = false;
			xyz.gabriwar.warpedpixeldungeon.utils.GLog.w( xyz.gabriwar.warpedpixeldungeon.messages.Messages.get( DungeonStack.class, "seal_holds" ) );
		}
		if (level == null || level.netMirror || level.cave == null || level.customWalls.isEmpty()) return;
		ArrayList<Integer> cracked = cracks( level );
		boolean any = false;
		for (int c : walls){
			if (!cracked.contains( c )) continue;
			xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles.removeWall( level, c, CRACK );
			any = true;
		}
		if (any) xyz.gabriwar.warpedpixeldungeon.utils.GLog.p( xyz.gabriwar.warpedpixeldungeon.messages.Messages.get( DungeonStack.class, "crack_open" ) );
	}

	private static boolean plainFloor( Level level, int c ){
		int t = level.map[c];
		return (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.EMBERS)
				&& level.traps.get( c ) == null && level.heaps.get( c ) == null && level.plants.get( c ) == null
				&& level.getTransition( c ) == null;
	}

	// ---- between a floor and its slice

	/** Has the hero, on this cell of a floor laid over its cave, walked out to the slice's ground? */
	public static boolean edge( Level level, int cell ){
		if (level.cave == null || !level.cave[cell]) return false;
		int x = cell % level.width(), y = cell / level.width();
		//(two cells short of where the slice hands him back: no stepping to and fro on the line)
		int out = EDGE - 2;
		return x < out || y < out || x >= level.width() - out || y >= level.height() - out;
	}

	/**
	 * Hero.act, his turn: is he across the line between a floor and its slice? Then the other
	 * level is on its way (true: his turn waits for it, as on a stair). Not in a shared game.
	 */
	public static boolean handOver( xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero hero ){
		if (crossing) return true;
		Level level = Dungeon.level;
		if (!embedded || level == null || level.netMirror || hero != Dungeon.hero
				|| xyz.gabriwar.warpedpixeldungeon.net.NetManager.isActive()) return false;
		if (level.cave != null){
			if (!edge( level, hero.pos )) return false;
			leave( level, hero.pos );
			return crossing;
		}
		if (level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
			xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel ow = (xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) level;
			if (ow.altitude() >= 0 || ow.isMirror()) return false;
			int wx = ow.worldX() + hero.pos % ow.width(), wy = ow.worldY() + hero.pos / ow.width();
			Stamp s = stampAt( ow.altitude(), wx, wy );
			if (s == null) return false;
			//(a march under way ends here: it would walk him out and in again)
			ow.clearWaypoint();
			enter( ow, hero.pos, s, wx, wy );
			return crossing;
		}
		return false;
	}

	/** The hero has walked off a floor's ground (Level.occupyCell): on with the cave slice's own
	 *  level, on the same world cell, with no curtain. */
	public static void leave( Level level, int cell ){
		Plan p = plan( Dungeon.depth, Dungeon.branch );
		int alt = slice( Dungeon.depth, Dungeon.branch );
		if (p == null || p.w != level.width() || alt == 0) return;
		xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel.arriveAt( p.ox + cell % p.w, p.oy + cell / p.w );
		cross( new xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition( level, cell,
				xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.BRANCH_EXIT, xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.depthOf( alt ), 0,
				xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.BRANCH_ENTRANCE ), true );
	}

	/** The floor whose own ground this world cell of a cave slice is, or null (the hero who
	 *  stands there is handed to the floor: handOver). */
	public static Stamp stampAt( int altitude, int wx, int wy ){
		Stamp[] here = altitude < 0 && -altitude < stamps.length ? stamps[-altitude] : null;
		if (here == null) return null;
		for (Stamp s : here){
			int x = wx - s.ox, y = wy - s.oy, in = EDGE;
			if (x >= in && y >= in && x < s.w - in && y < s.h - in) return s;
		}
		return null;
	}

	/** ...its depth number, or 0. */
	public static int floorAt( int altitude, int wx, int wy ){
		Stamp s = stampAt( altitude, wx, wy );
		return s == null ? 0 : s.depth;
	}

	/** The hero has walked a cave slice into a floor's ground: on with the floor, same world cell. */
	public static void enter( Level slice, int cell, Stamp s, int wx, int wy ){
		arrival = (wx - s.ox) + (wy - s.oy) * s.w;
		cross( new xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition( slice, cell,
				xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.BRANCH_ENTRANCE, s.depth, s.branch,
				xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.BRANCH_EXIT ), false );
	}

	/** the level switch under way is a step across the line between a floor and its slice: no
	 *  curtain, and no arrival's events (InterlevelScene, GameScene) */
	public static boolean crossing;
	/** ...and the one being finished is (Dungeon.switchLevel, GameScene.create: no arrival is told or counted) */
	public static boolean crossed;

	private static void cross( xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition way, boolean down ){
		if (crossing) return;
		crossing = true;
		Level.beforeTransition();
		xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene.curTransition = way;
		xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene.mode = down
				? xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene.Mode.DESCEND
				: xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene.Mode.ASCEND;
		com.watabou.noosa.Game.switchScene( xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene.class );
	}

	/** Where the hero comes out on a floor, in from its slice: his own world cell there. -1: none. */
	public static int arrival = -1;

	/** InterlevelScene.ascend, the floor made or loaded: the cell, when the cave there runs out to
	 *  the slice (never a pocket shut in between the rooms), else the nearest such ground; -1 for
	 *  the scene's own place. */
	public static int takeArrival( Level level ){
		int at = arrival;
		arrival = -1;
		if (at < 0 || at >= level.length() || level.cave == null) return -1;
		//the cave's ground a walk from the level's rim reaches
		int w = level.width(), n = level.length();
		boolean[] out = new boolean[n];
		int[] queue = new int[n];
		int head = 0, tail = 0;
		for (int c = 0; c < n; c++){
			int x = c % w, y = c / w;
			if ((x == 1 || y == 1 || x == w - 2 || y == level.height() - 2) && level.cave[c] && level.passable[c]){
				out[c] = true;
				queue[tail++] = c;
			}
		}
		while (head < tail){
			int c = queue[head++];
			for (int d : new int[]{ -w, 1, w, -1 }){
				int o = c + d;
				if (o < 0 || o >= n || out[o] || !level.cave[o] || !level.passable[o]) continue;
				out[o] = true;
				queue[tail++] = o;
			}
		}
		int best = -1;
		for (int c = 0; c < n; c++){
			if (!out[c] || level.findMob( c ) != null || edge( level, c )) continue;
			if (best == -1 || level.trueDistance( c, at ) < level.trueDistance( best, at )) best = c;
		}
		return best;
	}

	// ---- the floor as its slice wears it

	/** A floor's own ground on its cave slice: its place and its terrain as last saved. Read by the
	 *  window generator's threads, so each is whole and never changed once made. */
	public static final class Stamp {
		public int depth, branch;
		public int ox, oy, w, h;
		public int[] terrain;
	}
	//by how many slices down: the floors that stand in that slice
	private static volatile Stamp[][] stamps = new Stamp[xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.DEEP_BELOW + 1][];

	/**
	 * Dungeon.newLevel/loadLevel, before a level is made or read, nothing live: a cave slice is
	 * about to be walked, so the floors down to its own stand (built in their order, as the hero's
	 * descent would have built them) and the slice has its floor to wear.
	 */
	public static void standFor( int depth, int branch ){
		if (!embedded || branch != 0 || pregenerating || xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient()) return;
		int alt = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers.altitudeOf( depth );
		if (alt == Integer.MIN_VALUE || alt >= 0 || -alt >= stamps.length) return;
		final int k = -alt;
		ArrayList<Stamp> here = new ArrayList<>();
		try {
			if (k <= LAST){
				for (int d = FIRST; d <= k; d++) pregenerate( d );
				Stamp s = stampOf( k, 0 );
				if (s != null) here.add( s );
			}
			//the world's other dungeons: those round where the hero comes out are opened and
			//their floor of this slice built (each floor of one has its own seed), so they
			//stand before he finds them; any other shows the floor it already has
			long seed = worldSeed();
			ArrayList<xyz.gabriwar.warpedpixeldungeon.levels.Delves.Entry> near = new ArrayList<>();
			int[] at = xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel.pendingArrivalCell();
			if (at != null){
				int sx0 = Math.floorDiv( at[0], xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.SECTOR ), sy0 = Math.floorDiv( at[1], xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.SECTOR );
				for (int sy = sy0 - 1; sy <= sy0 + 1; sy++){
					for (int sx = sx0 - 1; sx <= sx0 + 1; sx++){
						xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.Site type = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.siteType( seed, sx, sy );
						if (type == xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.Site.DUNGEON && xyz.gabriwar.warpedpixeldungeon.levels.Delves.floors( seed, sx, sy ) >= k){
							near.add( xyz.gabriwar.warpedpixeldungeon.levels.Delves.open( seed, sx, sy ) );
						} else if (type == xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures.Site.BURIED_TEMPLE && xyz.gabriwar.warpedpixeldungeon.levels.Delves.templeFloors( seed, sx, sy ) >= k){
							near.add( xyz.gabriwar.warpedpixeldungeon.levels.Delves.openTemple( seed, sx, sy ) );
						}
					}
				}
			}
			for (xyz.gabriwar.warpedpixeldungeon.levels.Delves.Entry e : xyz.gabriwar.warpedpixeldungeon.levels.Delves.opened()){
				if (e.floors < k) continue;
				int d = e.depthOf( k - 1 );
				if (slice( d, e.branch ) != alt) continue;
				if (near.contains( e )) pregenerate( d, e.branch );
				Stamp s = stampOf( d, e.branch );
				if (s == null) continue;
				//(two dungeons whose floors would run into each other: the first has the ground,
				//the other stays a place of its own, entered by its stairs)
				boolean clear = true;
				for (Stamp o : here) clear &= s.ox >= o.ox + o.w || o.ox >= s.ox + s.w || s.oy >= o.oy + o.h || o.oy >= s.oy + s.h;
				if (clear) here.add( s );
			}
		} catch (Exception e){
			WarpedPixelDungeon.reportException( e );
		}
		Stamp[][] next = stamps.clone();
		next[k] = here.toArray( new Stamp[0] );
		stamps = next;
	}

	private static Stamp stampOf( int depth, int branch ){
		Plan p = plan( depth, branch );
		if (p == null) return null;
		Stamp s = new Stamp();
		s.depth = depth; s.branch = branch;
		s.ox = p.ox; s.oy = p.oy; s.w = p.w; s.h = p.h;
		s.terrain = new int[p.map.length];
		for (int c = 0; c < p.map.length; c++){
			int t = p.map[c];
			//the floor's own rooms, corridors and walls are solid on the slice: nothing of the
			//slice's walks, spawns or lands in them (a boss floor is solid throughout). Only the
			//cave's ground is the same ground on both
			if (p.cave == null || c >= p.cave.length || !p.cave[c]) t = Terrain.WALL;
			else if (t != Terrain.WALL && t != Terrain.EMPTY && t != Terrain.EMPTY_DECO && t != Terrain.WATER){
				t = (Terrain.flags[t] & Terrain.PASSABLE) != 0 ? Terrain.EMPTY : Terrain.WALL;
			}
			s.terrain[c] = t;
		}
		return s;
	}

	/** WindowGenerator, a cave slice's window worked out: the floor's own ground laid into it, and
	 *  no way between slices on it (the slice keeps the outer EDGE cells of the floor's level:
	 *  they are its ground). Called again once the ore is worked out (veins): none in the floor. */
	public static void stamp( xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.Window win, int ox, int oy, int width, int height, boolean veins ){
		Stamp[] here = win.altitude < 0 && -win.altitude < stamps.length ? stamps[-win.altitude] : null;
		if (here == null) return;
		int in = EDGE;
		for (Stamp s : here){
			for (int y = Math.max( 0, s.oy + in - oy ); y < Math.min( height, s.oy + s.h - in - oy ); y++){
				for (int x = Math.max( 0, s.ox + in - ox ); x < Math.min( width, s.ox + s.w - in - ox ); x++){
					int c = x + y * width;
					if (veins){
						if (win.veins != null) win.veins[c] = 0;
						continue;
					}
					win.terrain[c] = s.terrain[(ox + x - s.ox) + (oy + y - s.oy) * s.w];
					if (win.link != null) win.link[c] = xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.LINK_NONE;
				}
			}
		}
	}

	// ------------------------------------------------------------------ falls

	/** how many floors the last fall went through, and whether a boss floor's magic ended it (Chasm.heroLand) */
	public static int floorsFallen;
	public static boolean stoppedByMagic;

	/** The boss of this floor is dead: the hero has been deeper, or its kill is in the run's scores. */
	public static boolean bossDead( int depth ){
		//(a dungeon that stands in the caves can be entered below a boss that still lives)
		if (!embedded && Statistics.deepestFloor > depth) return true;
		int i = depth / 5 - 1;
		return i >= 0 && i < Statistics.bossScores.length && Statistics.bossScores[i] != 0;
	}

	/** Does a fall off this floor go by the stack? (the floor below is one of its floors) */
	public static boolean fallsByPlace( int depth, int branch ){
		return stacked( depth, branch ) && depth < LAST;
	}

	/** the cell the hero is falling from (Chasm.heroFall), -1: where he stands */
	public static int fallFrom = -1;
	/** where DungeonStack.fall put him down */
	public static int landingCell;

	/**
	 * The hero's fall off a floor of the stack (InterlevelScene.fall, the floor he left saved): down
	 * under where he fell, on through every chasm he comes down in, floor after floor, to the first
	 * ground. A boss floor whose boss lives stops him at its entrance whatever lies under him. The
	 * floors passed are made if they were not, and left as they are. Leaves Dungeon.depth on the
	 * floor he lands on and returns it, its landing in landingCell; null (nothing touched) when the
	 * floor he fell from has no plan.
	 */
	public static Level fall( boolean intoPit ) throws java.io.IOException {
		int from = Dungeon.depth;
		Plan top = plan( from );
		floorsFallen = 0;
		stoppedByMagic = false;
		if (top == null) return null;
		int cell = fallFrom >= 0 && fallFrom < top.map.length ? fallFrom : Dungeon.hero.pos;
		fallFrom = -1;
		if (cell < 0 || cell >= top.map.length) return null;
		int wx = top.ox + cell % top.w, wy = top.oy + cell / top.w;
		for (int d = from + 1; ; d++){
			Dungeon.depth = d;
			boolean made = !Dungeon.levelHasBeenGenerated( d, 0 );
			Level level = made ? Dungeon.newLevel() : Dungeon.loadLevel( GamesInProgress.curSlot );
			Plan p = record( level, d );
			floorsFallen++;
			if (Dungeon.bossLevel( d ) && !bossDead( d )){
				stoppedByMagic = true;
				landingCell = level.entrance();
				return level;
			}
			int c = p.cell( wx, wy );
			if (!intoPit && d < LAST && c != -1 && level.map[c] == Terrain.CHASM){
				//through it: the floor is left as it is (saved, when it was only just made)
				if (made){
					Dungeon.level = level;
					Dungeon.saveLevel( GamesInProgress.curSlot );
					Dungeon.level = null;
					Actor.clear();
				}
				continue;
			}
			landingCell = landing( level, p, wx, wy, intoPit, Dungeon.hero );
			if (landingCell == -1) landingCell = level.fallCell( false );
			return level;
		}
	}

	//the world cell each item fell from that waits to land on the floor below (Dungeon.droppedItems).
	//Not saved: after a load what still waits lands anywhere open, as it always did
	private static final java.util.IdentityHashMap<Object, int[]> fellFrom = new java.util.IdentityHashMap<>();

	/** Dungeon.dropToChasm: an item went down a chasm of the floor the hero is on, at this cell. */
	public static void itemFell( Object item, int cell ){
		if (!fallsByPlace( Dungeon.depth, Dungeon.branch ) || Dungeon.level == null) return;
		Plan p = plans.get( Dungeon.depth );
		if (p == null || cell < 0 || cell >= p.w * p.h) return;
		fellFrom.put( item, new int[]{ p.ox + cell % p.w, p.oy + cell / p.w } );
	}

	/** GameScene, as what fell lands: the cell under where this item fell, or -1 (anywhere open). */
	public static int itemLanding( Level level, Object item ){
		int[] at = fellFrom.remove( item );
		if (at == null || !stacked( Dungeon.depth, Dungeon.branch )) return -1;
		Plan p = plans.get( Dungeon.depth );
		return p == null ? -1 : landing( level, p, at[0], at[1], false, null );
	}

	/** Chasm.fallThrough: the world cell under a floor's cell, or null off the stack. */
	public static int[] worldCell( int cell ){
		if (!fallsByPlace( Dungeon.depth, Dungeon.branch )) return null;
		Plan p = plans.get( Dungeon.depth );
		if (p == null || cell < 0 || cell >= p.w * p.h) return null;
		return new int[]{ p.ox + cell % p.w, p.oy + cell / p.w };
	}

	/** FallenMob.land: the cell under where a monster fell, or -1 (anywhere open). */
	public static int mobLanding( Level level, xyz.gabriwar.warpedpixeldungeon.actors.Char mob, int wx, int wy ){
		if (!stacked( Dungeon.depth, Dungeon.branch )) return -1;
		Plan p = plans.get( Dungeon.depth );
		return p == null ? -1 : landing( level, p, wx, wy, false, mob );
	}

	/**
	 * Where on this floor a fall from the world cell comes down: the open cell nearest under it
	 * that the floor's entrance can be walked to from (never behind a locked door, in a hidden
	 * room or behind a barricade: nothing there could let the hero out). A fall through a weak
	 * floor lands in the pit room. -1: nowhere (the caller falls back on Level.fallCell).
	 */
	public static int landing( Level level, Plan p, int wx, int wy, boolean intoPit, xyz.gabriwar.warpedpixeldungeon.actors.Char who ){
		int w = level.width(), h = level.height();
		int tx = Math.max( 0, Math.min( w - 1, wx - p.ox ) ), ty = Math.max( 0, Math.min( h - 1, wy - p.oy ) );
		if (intoPit && p.pit != null){
			int best = nearest( level, tx, ty, null, p.pit, who );
			if (best != -1) return best;
		}
		return nearest( level, tx, ty, reachable( level ), null, who );
	}

	private static int nearest( Level level, int tx, int ty, boolean[] within, int[] rect, xyz.gabriwar.warpedpixeldungeon.actors.Char who ){
		int w = level.width(), best = -1, bestDist = Integer.MAX_VALUE;
		for (int c = 0; c < level.length(); c++){
			if (!level.passable[c] || level.pit[c] || level.map[c] == Terrain.CHASM) continue;
			if (within != null && !within[c]) continue;
			int x = c % w, y = c / w;
			if (rect != null && (x <= rect[0] || x >= rect[2] || y <= rect[1] || y >= rect[3])) continue;
			if (level.traps.get( c ) != null || level.findMob( c ) != null) continue;
			if (who == Dungeon.hero && level.invalidHeroPos( c )) continue;
			if (who != Dungeon.hero && Dungeon.hero != null && c == Dungeon.hero.pos) continue;
			if (level.getTransition( c ) != null) continue;
			int d = (x - tx) * (x - tx) + (y - ty) * (y - ty);
			if (d < bestDist){
				bestDist = d;
				best = c;
			}
		}
		return best;
	}

	//the cells the floor's entrance can be walked to from, doors that open by themselves included
	private static boolean[] reachable( Level level ){
		int n = level.length(), w = level.width();
		boolean[] seen = new boolean[n];
		int start = level.entrance();
		if (start <= 0 || start >= n){
			//a floor with no entrance of its own: anywhere open is as good
			Arrays.fill( seen, true );
			return seen;
		}
		int[] queue = new int[n];
		int head = 0, tail = 0;
		queue[tail++] = start;
		seen[start] = true;
		while (head < tail){
			int c = queue[head++];
			int x = c % w;
			for (int dy = -1; dy <= 1; dy++){
				for (int dx = -1; dx <= 1; dx++){
					if (dx == 0 && dy == 0) continue;
					if (x + dx < 0 || x + dx >= w) continue;
					int nc = c + dx + dy * w;
					if (nc < 0 || nc >= n || seen[nc] || !level.passable[nc]) continue;
					seen[nc] = true;
					queue[tail++] = nc;
				}
			}
		}
		return seen;
	}

	// ------------------------------------------------------------------ the view down

	/** What a floor's chasms show: per layer the tiles of the ground below and its water's shores,
	 *  each cell on one layer or none (-1), and the shade the rims cast. Tiles of the tileset of
	 *  the floor they belong to. */
	public static class View {
		public final int[][] tiles = new int[LAYERS][], shores = new int[LAYERS][];
		public int[] shade;
		/** the floor each layer's ground belongs to (its tileset), 0: none */
		public final int[] depth = new int[LAYERS];
	}

	/** The view down this floor's chasms, or null when it shows nothing. */
	public static View view( Level level, int depth ){
		if (level == null || level.netMirror || !stacked( depth, 0 ) || depth >= LAST) return null;
		Plan top = plans.get( depth );
		if (top == null || top.w != level.width() || top.h != level.height()) top = record( level, depth );
		int n = level.length(), w = level.width(), h = level.height();
		View v = new View();
		int[][] terrain = new int[LAYERS][];
		for (int l = 0; l < LAYERS; l++){
			v.tiles[l] = filled( n );
			v.shores[l] = filled( n );
			terrain[l] = filled( n );
		}
		v.shade = filled( n );
		int[] layer = filled( n );
		boolean any = false;
		for (int c = 0; c < n; c++){
			if (level.map[c] != Terrain.CHASM) continue;
			int wx = top.ox + c % w, wy = top.oy + c / w;
			//the floor below, and through a chasm of it the one under that, darker; no further
			for (int d = depth + 1; d <= Math.min( LAST, depth + LAYERS ); d++){
				Plan p = plan( d );
				if (p == null) break;
				int t = p.terrain( wx, wy );
				if (t == Terrain.CHASM) continue;
				int l = Math.min( LAYERS - 1, d - depth - 1 );
				//one floor's ground per layer: ground deeper than the layers reach joins the last
				//only where that layer is still free or already this floor's
				if (v.depth[l] != 0 && v.depth[l] != d && region( v.depth[l] ) != region( d )) break;
				if (v.depth[l] == 0) v.depth[l] = d;
				v.tiles[l][c] = viewTile( t );
				terrain[l][c] = t;
				layer[c] = l;
				any = true;
				break;
			}
		}
		if (!any) return null;
		for (int c = 0; c < n; c++){
			int l = layer[c];
			if (l == -1) continue;
			int x = c % w, y = c / w;
			//the rims: the neighbours that stand higher than this ground (the floor itself, a nearer layer)
			int mask = 0;
			for (int i = 0; i < 8; i++){
				int nx = x + RIM_DX[i], ny = y + RIM_DY[i];
				if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
				int nl = layer[nx + ny * w];
				if (nl == -1 ? level.map[nx + ny * w] != Terrain.CHASM : nl < l) mask |= 1 << i;
			}
			if (mask != 0) v.shade[c] = DungeonTileSheet.belowShade( mask );
			//the water's banks, against the ground of its own layer
			int t = terrain[l][c];
			if (t == Terrain.WATER || t == Terrain.DEEP_WATER){
				int bank = 0;
				for (int side = 0; side < 4; side++){
					int nx = x + (side == 1 ? 1 : side == 3 ? -1 : 0), ny = y + (side == 0 ? -1 : side == 2 ? 1 : 0);
					if (nx < 0 || ny < 0 || nx >= w || ny >= h) continue;
					int nt = terrain[l][nx + ny * w];
					if (nt != -1 && nt != Terrain.WATER && nt != Terrain.DEEP_WATER) bank |= 1 << side;
				}
				if (bank != 0) v.shores[l][c] = DungeonTileSheet.WATER + bank;
			}
		}
		return v;
	}

	//the eight neighbours in the order of DungeonTileSheet.belowShade's mask: N NE E SE S SW W NW
	private static final int[] RIM_DX = { 0, 1, 1, 1, 0, -1, -1, -1 };
	private static final int[] RIM_DY = { -1, -1, 0, 1, 1, 1, 0, -1 };

	private static int[] filled( int n ){
		int[] a = new int[n];
		Arrays.fill( a, -1 );
		return a;
	}

	/** the dungeon's five regions, by floor */
	public static int region( int depth ){
		return Math.max( 0, Math.min( 4, (depth - 1) / 5 ) );
	}

	//a terrain seen from straight above, far down: the flat tiles, and still water
	private static int viewTile( int terrain ){
		//solid rock: its top, as the walls draw the inside of a wall
		if (rock( terrain )) return DungeonTileSheet.WALLS_INTERNAL;
		if (terrain == Terrain.WATER || terrain == Terrain.DEEP_WATER) return DungeonTileSheet.BELOW_WATER;
		Integer flat = DungeonTileSheet.directFlatVisuals.get( terrain );
		if (flat != null) return flat;
		Integer direct = DungeonTileSheet.directVisuals.get( terrain );
		if (direct != null) return direct;
		return (Terrain.flags[terrain] & Terrain.SOLID) != 0 ? DungeonTileSheet.FLAT_WALL : DungeonTileSheet.FLOOR;
	}
}
