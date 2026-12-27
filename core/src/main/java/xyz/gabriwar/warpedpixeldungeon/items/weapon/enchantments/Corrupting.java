/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments;

import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Adrenaline;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Corruption;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.items.armor.curses.Multiplicity;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ShadowRows;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality;
import com.watabou.utils.Random;

public class Corrupting extends Weapon.Enchantment {
	
	private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x440066 );
	
	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max( 0, weapon.buffedLvl() );

		// lvl 0 - 25%
		// lvl 1 ~ 28.5%
		// lvl 2 ~ 32%
		float procChance = (level+5f)/(level+20f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance
				&& attacker.alignment == Char.Alignment.ALLY //enemies cannot inflict corruption
				&& !defender.isImmune(Corruption.class)
				&& defender.buff(Corruption.class) == null
				&& defender instanceof Mob
				&& defender.isAlive()){

			//we use a tracker so that anything that kills the enemy as part of this attack triggers
			CorruptingTracker tracker = Buff.affect(defender, CorruptingTracker.class);
			tracker.powerMulti = Math.max(1f, procChance);
			tracker.power = power(); //scales with enchantment level
			tracker.echo = Quality.isVestige( weapon, this );
			ShadowRows.corruptMark( defender, tracker.echo );

		}
		
		return damage;
	}

	public static class CorruptingTracker extends Buff {

		{
			actPriority = Actor.VFX_PRIO;
		}

		float powerMulti = 1f;
		float power = 1f;
		//a vestige's (the picture's echo; never saved: it lives for one blow)
		transient boolean echo;

		@Override
		public boolean act() {
			detach();
			return true;
		}

		@Override
		public void detach() {
			if (!target.isAlive()){

				//detach now so that corruption tracker isn't duplicated into the corrupted copy
				super.detach();

				Mob corrupted = Multiplicity.duplicate((Mob)target);

				if (corrupted != null) {
					ShadowRows.corruptCollapse( target.sprite, echo );
					target.sprite.killAndErase();

					corrupted.timeToNow();
					corrupted.pos = target.pos;
					GameScene.add(corrupted);
					ShadowRows.corruptRise( corrupted, echo );

					Corruption.corruptionHeal(corrupted);
					Buff.affect(corrupted, Corruption.class);

					if (powerMulti > 1.1f) {
						//1 turn of adrenaline for each 20% above 100% proc rate
						Buff.affect(corrupted, Adrenaline.class, Math.round(5 * (powerMulti - 1f) * power));
					}
				}

			} else {
				super.detach();
			}
		}
	}
	
	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}
