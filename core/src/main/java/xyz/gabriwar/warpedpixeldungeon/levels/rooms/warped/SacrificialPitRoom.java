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
import xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles;

/**
 * The Sacrificial Pit: a stone-rimmed shaft with no bottom to it. A weapon, a suit of
 * armor, a ring, an artifact or a wand left on its mouth after dark is swallowed, and the
 * hero's next kills leave more than they would have; a cursed gift pays best
 * (RitualSite.PIT, PitFavour).
 */
public class SacrificialPitRoom extends RitualRoom {

	@Override
	protected int kind(){ return RitualSite.PIT; }
	@Override
	protected int frame(){ return WarpedRoomTiles.RITUAL_PIT; }
	@Override
	protected String key(){ return "ritual_pit"; }
}
