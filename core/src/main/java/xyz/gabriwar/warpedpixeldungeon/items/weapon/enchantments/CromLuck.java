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

package xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments;

import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantFx;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantLooks;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ShadowRows;

public class CromLuck extends Weapon.Enchantment {

	private static ItemSprite.Glowing RED = new ItemSprite.Glowing(0x800000);

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max(0, weapon.buffedLvl());

		int dmg = damage;
		for (int i = 1; i <= level + 1 + level()/2; i++) { //scales with enchantment level
			dmg = Math.max(dmg, reroll( weapon, attacker ));
		}

		float gain = damage > 0 ? (dmg - damage) / (float)damage : 0f;
		if (gain >= 0.1f) EnchantFx.proc( EnchantLooks.of( getClass() ), attacker, defender, Math.min( 1f, gain ), level(), 0, ShadowRows.CROM );
		return dmg;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return RED;
	}

}
