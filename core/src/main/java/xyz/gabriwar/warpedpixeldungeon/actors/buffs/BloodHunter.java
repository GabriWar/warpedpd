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

package xyz.gabriwar.warpedpixeldungeon.actors.buffs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.BloodMoon;
import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;

/**
 * The mark on the monster a blood moon sends after the hero (actors/BloodMoon): one of
 * the floor's own, a third harder to hurt and hitting a third harder, that knows where
 * the hero is. Killed while the moon is still red it leaves the hunt's prize. When the
 * moon clears the mark goes, and what is left is an ordinary monster.
 */
public class BloodHunter extends ChampionEnemy {

	{
		color = 0xD81818;
		rays = 6;
	}

	@Override
	public boolean act(){
		if (!ClimateManager.isLunarEclipse()){
			if (Dungeon.level.heroFOV[target.pos]) GLog.i( Messages.get( this, "fades" ) );
			detach();
			return true;
		}
		spend( TICK );
		return true;
	}

	@Override
	public float meleeDamageFactor(){
		return 1.33f;
	}

	@Override
	public float damageTakenFactor(){
		return 0.67f;
	}

	@Override
	public void detach(){
		//buffs come off a body as it dies: dead under the red moon, the hunt is won
		if (target != null && !target.isAlive() && ClimateManager.isLunarEclipse()){
			BloodMoon.hunterSlain( target.pos );
		}
		super.detach();
	}
}
