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

import xyz.gabriwar.warpedpixeldungeon.actors.blobs.RitualSite;
import xyz.gabriwar.warpedpixeldungeon.items.Generator;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles;

/**
 * The Bone Shrine: a pile of skulls with two of the dead who kept it lying where they
 * fell, what they carried still on them. An ankh left on the pile after dark is blessed
 * by the morning's worth of water it would otherwise cost (RitualSite.BONE).
 */
public class BoneShrineRoom extends RitualRoom {

	@Override
	protected int kind(){ return RitualSite.BONE; }
	@Override
	protected int frame(){ return WarpedRoomTiles.SKULL_PILE; }
	@Override
	protected String key(){ return "skull_pile"; }

	@Override
	protected void dress( Level level ){
		int w = level.width();
		for (int cell : new int[]{ site - 2 * w, site + 2 * w }){
			Heap remains = level.drop( Generator.random(), cell );
			remains.type = Heap.Type.SKELETON;
		}
	}
}
