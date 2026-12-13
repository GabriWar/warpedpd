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
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles;

/**
 * The Blood Obelisk: a black needle with a groove down its face and a dry cup at its
 * foot. A hero who loses a fifth of their health standing beside it after dark has filled
 * the cup, and the obelisk calls the blood moon down, hunt and all (RitualSite.OBELISK,
 * actors/BloodMoon).
 */
public class BloodObeliskRoom extends RitualRoom {

	@Override
	protected int kind(){ return RitualSite.OBELISK; }
	@Override
	protected int frame(){ return WarpedRoomTiles.BLOOD_OBELISK; }
	@Override
	protected String key(){ return "blood_obelisk"; }
	@Override
	protected boolean solid(){ return true; }

	@Override
	protected void dress( Level level ){
		sigils( level );
	}
}
