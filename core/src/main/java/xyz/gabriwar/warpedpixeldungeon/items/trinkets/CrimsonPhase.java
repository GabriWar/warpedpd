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

package xyz.gabriwar.warpedpixeldungeon.items.trinkets;

import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;

/**
 * The blood moon hunter's prize (actors/BloodMoon): a crescent of red glass that mends
 * its bearer faster after dark. It is never rolled by a trinket catalyst - the hunt is
 * the only place it comes from - but it is worked up in the alchemy pot as any trinket is.
 */
public class CrimsonPhase extends Trinket {

	{
		image = ItemSpriteSheet.CRIMSON_PHASE;
	}

	@Override
	protected int upgradeEnergyCost(){
		//6 -> 8(14) -> 10(24) -> 12(36)
		return 6 + 2 * level();
	}

	@Override
	public String statsDesc(){
		return Messages.get( this, "stats_desc",
				Messages.decimalFormat( "#.##", 100 * (nightRegenMultiplier( buffedLvl() ) - 1f) ) );
	}

	/** how much faster the hero's health comes back now: 1 by day or without the trinket */
	public static float regenMultiplier(){
		if (!DayNightCycle.isNight()) return 1f;
		return nightRegenMultiplier( trinketLevel( CrimsonPhase.class ) );
	}

	public static float nightRegenMultiplier( int level ){
		if (level == -1) return 1f;
		return 1.5f + 0.25f * level;
	}
}
