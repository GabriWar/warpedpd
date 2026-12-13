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

package xyz.gabriwar.warpedpixeldungeon.items.materials;

import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;

/** A shard of volcanic glass (see Material): thrown out on a volcano's scorched ring every few days
 *  (levels/overworld/VolcanoLife) and now and then hooked out of its lava (items/catching). A
 *  workbench links it with iron fittings into an ember chain, the only line lava does not burn. */
public class Obsidian extends Material {

	{
		image = ItemSpriteSheet.OBSIDIAN;
	}

	@Override
	public int unitValue(){
		return 12;
	}
}
