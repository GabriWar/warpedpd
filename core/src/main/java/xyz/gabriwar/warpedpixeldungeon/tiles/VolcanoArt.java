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

package xyz.gabriwar.warpedpixeldungeon.tiles;

import com.watabou.noosa.Tilemap;
import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.Volcanoes;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;

import java.util.Arrays;

/**
 * The lava and the fumaroles of the volcanoes (levels/overworld/Volcanoes) on the overworld: one
 * window-sized layer from its own sheet (custom_tiles/volcano.png, drawn by
 * tools/assets/volcano_art.py), laid and slid with the window as the desert's props are
 * (DrylandsArt), among the custom tiles, so it names the cells it covers when they are examined.
 * Never bundled: OverworldLevel lays it from the world again.
 */
public class VolcanoArt extends CustomTilemap {

	{
		texture = Assets.Environment.VOLCANO_PROPS;
	}

	private int[] data;

	public void setData( int[] data ){
		this.data = data;
	}

	/** The tile on one window cell, -1 for none. */
	public int get( int cell ){
		int[] d = data;
		return d == null || cell < 0 || cell >= d.length ? -1 : d[cell];
	}

	/** One cell's tile changed in play: written into the data drawn from, that cell alone rebuilt. */
	public void setCell( int cell, int tile ){
		int[] d = data;
		if (d == null || cell < 0 || cell >= d.length || d[cell] == tile) return;
		d[cell] = tile;
		if (vis != null && vis.alive){
			int x = cell % tileW, y = cell / tileW;
			vis.updateMapRect( new com.watabou.utils.Rect( x, y, x + 1, y + 1 ) );
		}
	}

	@Override
	public Tilemap create(){
		int[] d = data;
		if (d == null){
			d = new int[tileW * tileH];
			Arrays.fill( d, -1 );
		}
		return create( d, tileW );
	}

	private static String kind( int tile ){
		if (tile < 0) return null;
		return tile >= Volcanoes.ART_SPRING ? "spring" : tile >= Volcanoes.ART_FUMAROLE ? "fumarole" : "lava";
	}

	@Override
	public String name( int tileX, int tileY ){
		String k = kind( get( tileX + tileY * tileW ) );
		return k == null ? null : Messages.get( VolcanoArt.class, k );
	}

	@Override
	public String desc( int tileX, int tileY ){
		String k = kind( get( tileX + tileY * tileW ) );
		return k == null ? null : Messages.get( VolcanoArt.class, k + "_desc" );
	}
}
