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

package xyz.gabriwar.warpedpixeldungeon.levels.rooms.warped;

import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.RitualSite;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.painters.Painter;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.special.SpecialRoom;
import xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles;
import com.watabou.utils.Point;

/**
 * What the four ritual rooms share: a square chamber with one thing in the middle of it
 * that a ritual is done at (RitualSite), candles in the corners, and nothing that says
 * what the thing wants - only its picture and a line about it. Every ritual is the
 * night's: by day the room is furniture.
 */
public abstract class RitualRoom extends SpecialRoom {

	@Override
	public int minWidth(){ return 7; }
	@Override
	public int maxWidth(){ return 9; }
	@Override
	public int minHeight(){ return 7; }
	@Override
	public int maxHeight(){ return 9; }

	/** RitualSite's kind, the tile's asleep frame (lit is the next one) and its strings' key */
	protected abstract int kind();
	protected abstract int frame();
	protected abstract String key();

	//the obelisk stands; everything else lies on the floor and takes what is laid on it
	protected boolean solid(){ return false; }

	//the cell the ritual is done at, for the rooms that dress the floor around it
	protected int site;

	@Override
	public void paint( Level level ){
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1, Terrain.EMPTY_SP );

		Point c = new Point( (left + right) / 2, (top + bottom) / 2 );
		site = level.pointToCell( c );
		Painter.set( level, site, solid() ? Terrain.CUSTOM_DECO : Terrain.CUSTOM_DECO_EMPTY );
		WarpedRoomTiles.placeSwitch( level, site, frame(), frame() + 1, key() );
		Blob.seed( site, kind(), RitualSite.class, level );

		//a candle in every corner
		for (Point corner : new Point[]{ new Point( left + 1, top + 1 ), new Point( right - 1, top + 1 ),
				new Point( left + 1, bottom - 1 ), new Point( right - 1, bottom - 1 ) }){
			int cell = level.pointToCell( corner );
			Painter.set( level, cell, Terrain.CUSTOM_DECO_EMPTY );
			WarpedRoomTiles.place( level, cell, WarpedRoomTiles.CANDLE, "ritual_candle" );
		}

		dress( level );
		entrance().set( Door.Type.REGULAR );
	}

	/** the room's own furniture, after the site and the candles */
	protected void dress( Level level ){
	}

	//a chalk sigil on each of the four cells beside the site
	protected void sigils( Level level ){
		int w = level.width();
		for (int cell : new int[]{ site - w, site + w, site - 1, site + 1 }){
			Painter.set( level, cell, Terrain.CUSTOM_DECO_EMPTY );
			WarpedRoomTiles.place( level, cell, WarpedRoomTiles.SIGIL, "ritual_sigil" );
		}
	}

	@Override
	public boolean canPlaceWater( Point p ){
		return false;
	}

	@Override
	public boolean canPlaceGrass( Point p ){
		return false;
	}

	@Override
	public boolean canPlaceTrap( Point p ){
		return false;
	}
}
