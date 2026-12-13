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
 * The Shadow Pact: a slab of black glass with an eye cut into it, inside a chalked ring.
 * Gold left on the slab after dark buys a shade that fights for the hero until dawn - two
 * of them on Shadowday (RitualSite.PACT).
 */
public class ShadowPactRoom extends RitualRoom {

	@Override
	protected int kind(){ return RitualSite.PACT; }
	@Override
	protected int frame(){ return WarpedRoomTiles.PACT_ALTAR; }
	@Override
	protected String key(){ return "pact_altar"; }

	@Override
	protected void dress( Level level ){
		sigils( level );
	}
}
