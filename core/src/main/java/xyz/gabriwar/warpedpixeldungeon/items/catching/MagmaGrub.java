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

package xyz.gabriwar.warpedpixeldungeon.items.catching;

import com.watabou.utils.Random;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.bags.Bag;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;

/**
 * Magma grubs: fat, glowing grubs that live in the hot ground round a volcano's lava. A shovel turns
 * one or two up from its scorched ring or its ash, one spadeful in two (turnedUp, from
 * Gathering.dug). The bait of the lava: the heat that burns a worm off the hook does nothing to
 * them (Bait.MAGMA, Catching.heatproof). The fish of ordinary waters hardly look at one.
 */
public class MagmaGrub extends Item {

	public static final float CHANCE = 0.5f;
	public static final int MIN = 1, MAX = 2;

	{
		image = ItemSpriteSheet.MAGMA_GRUB;
		stackable = true;
		bones = false;
	}

	/** The grubs a spadeful of a volcano's ground turns up, or null. */
	public static MagmaGrub turnedUp(){
		if (Random.Float() >= CHANCE) return null;
		return (MagmaGrub) new MagmaGrub().quantity( Random.IntRange( MIN, MAX ) );
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return new ItemSprite.Glowing( 0xFF6020, 1.6f );
	}

	@Override
	public boolean collect( Bag container ){
		if (!super.collect( container )) return false;
		Catching.carried( this, container );
		return true;
	}

	@Override
	public boolean isUpgradable(){
		return false;
	}

	@Override
	public boolean isIdentified(){
		return true;
	}

	@Override
	public int value(){
		return 4 * quantity;
	}
}
