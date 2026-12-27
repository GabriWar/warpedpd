/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Sprouted Pixel Dungeon
 * Copyright (C) 2015 dachhack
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

import xyz.gabriwar.warpedpixeldungeon.actors.blobs.ConfusionGas;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.CorruptGas;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.ParalyticGas;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.StenchGas;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.ToxicGas;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.BrokenRobot;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Eye;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Warlock;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.YogFist;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.ui.BuffIndicator;

public class MagicImmunity extends FlavourBuff {

	public static final float DURATION = 10f;

	{
		type = buffType.POSITIVE;
		immunities.add(ParalyticGas.class);
		immunities.add(ToxicGas.class);
		immunities.add(ConfusionGas.class);
		immunities.add(StenchGas.class);
		immunities.add(CorruptGas.class);
		immunities.add(Burning.class);
		immunities.add(Poison.class);
		immunities.add(Warlock.class);
		immunities.add(Warlock.DarkBolt.class);
		immunities.add(Eye.class);
		immunities.add(Eye.DeathGaze.class);
		immunities.add(xyz.gabriwar.warpedpixeldungeon.actors.mobs.DM100.LightningBolt.class);
		immunities.add(xyz.gabriwar.warpedpixeldungeon.actors.mobs.Shaman.EarthenBolt.class);
		immunities.add(YogFist.BrightFist.LightBeam.class);
		immunities.add(YogFist.DarkFist.DarkBolt.class);
		immunities.add(YogFist.BurningFist.class);
		immunities.add(BrokenRobot.class);
	}

	@Override
	public int icon() {
		return BuffIndicator.IMMUNITY;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}
}
