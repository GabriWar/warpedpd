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
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.items.Generator;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/**
 * What the sacrificial pit gives for a gift (RitualSite.PIT): the next few enemies the
 * hero's side kills each leave one thing more than they would have. Only kills that are
 * worth experience count, so nothing summoned or long outgrown can be farmed for it.
 */
public class PitFavour extends Buff {

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	private int kills = 0;

	public void grant( int amount ){
		kills += amount;
	}

	public int kills(){
		return kills;
	}

	/** Called from Mob.die for every enemy that dies while the favour is held. */
	public static void onKill( Mob mob ){
		if (Dungeon.hero == null) return;
		PitFavour favour = Dungeon.hero.buff( PitFavour.class );
		if (favour == null || mob.EXP <= 0 || Dungeon.hero.lvl > mob.maxLvl + 2) return;

		Item gift = Generator.random();
		Heap heap = Dungeon.level.drop( gift, mob.pos );
		if (heap.sprite != null) heap.sprite.drop();

		if (--favour.kills <= 0) favour.detach();
	}

	@Override
	public int icon(){
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon( Image icon ){
		icon.hardlight( 0xD82828 );
	}

	@Override
	public String iconTextDisplay(){
		return Integer.toString( kills );
	}

	@Override
	public String desc(){
		return Messages.get( this, "desc", kills );
	}

	private static final String KILLS = "kills";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( KILLS, kills );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		kills = bundle.getInt( KILLS );
	}
}
