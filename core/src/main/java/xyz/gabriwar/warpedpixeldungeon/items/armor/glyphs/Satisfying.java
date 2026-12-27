/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2022 Evan Debenham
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

package xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hunger;
import xyz.gabriwar.warpedpixeldungeon.effects.Speck;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantFx;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantLooks;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ElementRows;
import xyz.gabriwar.warpedpixeldungeon.items.armor.Armor;
import xyz.gabriwar.warpedpixeldungeon.items.armor.Armor.Glyph;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality;
import xyz.gabriwar.warpedpixeldungeon.items.rings.RingOfArcana;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite.Glowing;
import com.watabou.utils.Random;

public class Satisfying extends Glyph {
	
	private static Glowing WHITE = new Glowing( 0xFFFFFF, 1.5f );
	
	@Override
	public int proc( Armor armor, Char attacker, Char defender, int damage) {

		int level = Math.max(0, armor.buffedLvl());
		
		// 25% fixed
		float procChance = 0.25f;
		procChance *= procChanceMultiplier(defender);
		float powerMulti = Math.max(1f, procChance);
		if (Random.Float() < procChance && defender == Dungeon.hero) {

			Buff.affect(Dungeon.hero, Hunger.class).affectHunger(Math.max(1, Math.round(damage*0.1*(level+1)*power())*powerMulti));
			Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.HUNGER), 1);
			//a weak answer: a meal's worth of warmth, never a blow's
			EnchantFx.ward( EnchantLooks.of( getClass() ), defender, attacker, ElementRows.SATISFYING, level(), Quality.isVestige( armor, this ) ? EnchantFx.ECHO : 0, ElementRows.satisfying() );

		}
		
		return damage;
	}

	@Override
	public Glowing glowing() {
		return WHITE;
	}
}
