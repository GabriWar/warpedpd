/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package xyz.gabriwar.warpedpixeldungeon.tiles;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;

import java.util.HashSet;

public class DungeonWallsTilemap extends DungeonTilemap {

	public static HashSet<Integer> skipCells = new HashSet<>();

	/** Rebase fast path: skipCells hold window indices - slide them with the
	 *  window instead of leaving them stale over the shifted content. */
	public static void shiftSkipCells( int dcx, int dcy, int w, int h ){
		HashSet<Integer> shifted = new HashSet<>();
		for (int c : skipCells){
			int x = c % w - dcx, y = c / w - dcy;
			if (x > 0 && y > 0 && x < w-1 && y < h-1){
				shifted.add( x + y * w );
			}
		}
		skipCells.clear();
		skipCells.addAll( shifted );
	}

	public DungeonWallsTilemap(){
		super(Dungeon.level.tilesTex());
		skipCells.clear();
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	protected DungeonWallsTilemap( String tex ){
		super( tex );
		map( Dungeon.level.map, Dungeon.level.width() );
	}

	/** The rock of the cave a dungeon floor stands in (levels/DungeonStack.embed), over the
	 *  floor's own walls, from the caves' sheet: only the cells that are the cave's. */
	public static class CaveRock extends DungeonWallsTilemap {
		public CaveRock(){
			super( xyz.gabriwar.warpedpixeldungeon.Assets.Environment.TILES_CAVES );
		}
		@Override
		protected int getTileVisual(int pos, int tile, boolean flat) {
			boolean[] cave = Dungeon.level.cave;
			return cave != null && pos < cave.length && cave[pos] ? super.getTileVisual( pos, tile, flat ) : -1;
		}
	}

	private boolean wall(int cell){
		return DungeonTileSheet.wallStitcheable(map[cell]);
	}

	//a rock top drops away here: open ground, or a wall showing its face (nothing that
	//stitches as wall in front of it)
	private boolean drop(int cell){
		return !wall(cell) || (cell + mapWidth < size && !wall(cell + mapWidth));
	}

	private static boolean earthAt(int cell){
		return Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel
				&& ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).earthAt(cell);
	}

	@Override
	protected int getTileVisual(int pos, int tile, boolean flat){

		if (flat) return -1;

		//a built wall's top in its material, a built door's leaf edge-on under any wall
		int built = HomesteadVisuals.wallTop(map, mapWidth, size, pos, tile);
		if (built != HomesteadVisuals.NONE) return built;

		if (DungeonTileSheet.wallStitcheable(tile)) {
			if (pos + mapWidth < size && !DungeonTileSheet.wallStitcheable(map[pos + mapWidth])){

				if (map[pos + mapWidth] == Terrain.DOOR){
					return DungeonTileSheet.DOOR_SIDEWAYS;
				} else if (map[pos + mapWidth] == Terrain.LOCKED_DOOR) {
					return DungeonTileSheet.DOOR_SIDEWAYS_LOCKED;
				} else if (map[pos + mapWidth] == Terrain.HERO_LKD_DR){
					return DungeonTileSheet.DOOR_SIDEWAYS_LOCKED;
				} else if (map[pos + mapWidth] == Terrain.CRYSTAL_DOOR){
					return DungeonTileSheet.DOOR_SIDEWAYS_CRYSTAL;
				} else if (map[pos + mapWidth] == Terrain.OPEN_DOOR){
					return DungeonTileSheet.NULL_TILE;
				}

			} else {
				int internal = DungeonTileSheet.stitchInternalWallTile(
						tile,
						(pos+1) % mapWidth != 0 ?                           map[pos + 1] : -1,
						(pos+1) % mapWidth != 0 && pos + mapWidth < size ?  map[pos + 1 + mapWidth] : -1,
						pos + mapWidth < size ?                             map[pos + mapWidth] : -1,
						pos % mapWidth != 0 && pos + mapWidth < size ?      map[pos - 1 + mapWidth] : -1,
						pos % mapWidth != 0 ?                               map[pos - 1] : -1
				);
				//the overworld's rock seen from below: its top is drawn under (GameScene.addRockTops),
				//only its rims here
				if (Dungeon.level.rockTopAt(pos)){
					//the internal wall's own stitch, with a cliff face beside it counting as open
					//(its strip runs the face's whole height, since the face's foot is open); the
					//ground north of it carries the lip, as the dungeon's does
					boolean e = (pos+1) % mapWidth == 0 || drop(pos + 1);
					boolean w = pos % mapWidth == 0 || drop(pos - 1);
					boolean se = (pos+1) % mapWidth != 0 && pos + 1 + mapWidth < size && !wall(pos + 1 + mapWidth);
					boolean sw = pos % mapWidth != 0 && pos - 1 + mapWidth < size && !wall(pos - 1 + mapWidth);
					return DungeonTileSheet.rockRim((e ? DungeonTileSheet.RIM_EAST : 0) | (se ? DungeonTileSheet.RIM_EAST_BELOW : 0)
							| (sw ? DungeonTileSheet.RIM_WEST_BELOW : 0) | (w ? DungeonTileSheet.RIM_WEST : 0), earthAt(pos));
				}
				return internal;
			}

		}

		if (skipCells.contains(pos)){
			return -1;
		}

		//the lip of a built wall below in its material, the lintel over a built door
		built = HomesteadVisuals.lip(map, mapWidth, size, pos, tile);
		if (built != HomesteadVisuals.NONE) return built;

		if (map[pos] == Terrain.LOCKED_EXIT || map[pos] == Terrain.UNLOCKED_EXIT){
			return DungeonTileSheet.EXIT_UNDERHANG;
		} else if (pos + mapWidth < size && DungeonTileSheet.wallStitcheable(map[pos+mapWidth])) {

			int lip = DungeonTileSheet.stitchWallOverhangTile(
					tile,
					(pos+1) % mapWidth != 0 ?   map[pos + 1 + mapWidth] : -1,
												map[pos + mapWidth],
					pos % mapWidth != 0 ?       map[pos - 1 + mapWidth] : -1
			);
			//the lip over the overworld's rock: its roof is the ground on the rock's top, and an
			//earthen scarp's lip is earth
			if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
				int top = ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).topGroundAt(pos + mapWidth);
				if (top != -1) return DungeonTileSheet.rockTopLip(lip, top, earthAt(pos + mapWidth));
			}
			return lip;

		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.LOCKED_DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.HERO_LKD_DR ) {
			return DungeonTileSheet.DOOR_OVERHANG;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.OPEN_DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG_OPEN;
		} else if (Dungeon.level.insideMap(pos) && map[pos+mapWidth] == Terrain.CRYSTAL_DOOR ) {
			return DungeonTileSheet.DOOR_OVERHANG_CRYSTAL;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.STATUE){
			return DungeonTileSheet.STATUE_OVERHANG;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.STATUE_SP){
			return DungeonTileSheet.STATUE_SP_OVERHANG;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.REGION_DECO){
			return DungeonTileSheet.REGION_DECO_OVERHANG;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.REGION_DECO_ALT){
			return DungeonTileSheet.REGION_DECO_ALT_OVERHANG;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.MINE_CRYSTAL){
			return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.MINE_CRYSTAL_OVERHANG_BLUE, pos + mapWidth);
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.MINE_BOULDER){
			return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.MINE_BOULDER_OVERHANG, pos + mapWidth);
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.ALCHEMY){
			return DungeonTileSheet.ALCHEMY_POT_OVERHANG;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.BARRICADE){
			return DungeonTileSheet.BARRICADE_OVERHANG;
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.HIGH_GRASS){
			return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.HIGH_GRASS_OVERHANG, pos + mapWidth);
		} else if (pos + mapWidth < size && map[pos+mapWidth] == Terrain.FURROWED_GRASS
				&& !DungeonTileSheet.tilledSoil( pos + mapWidth )){
			//tilled soil and a village's field are flat farm ground - no grass overhang on the wall
			return DungeonTileSheet.getVisualWithAlts(DungeonTileSheet.FURROWED_OVERHANG, pos + mapWidth);
		}

		return -1;
	}

	@Override
	public boolean overlapsPoint( float x, float y ) {
		return true;
	}

	@Override
	public boolean overlapsScreenPoint( int x, int y ) {
		return true;
	}
	
}
