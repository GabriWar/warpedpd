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

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.net.NetManager;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * An ember chain: fine links of iron and volcanic glass, made at a workbench from 2 iron fittings
 * and 3 obsidian (CatchRecipes). RIG it on a fishing rod in the pack and the rod keeps it for good:
 * the only line a volcano's lava does not burn, one that stands a pull more against a running fish,
 * and a little luckier with the grade of what it lands (FishingRod.chain).
 */
public class EmberChain extends Item {

	public static final String AC_RIG = "RIG";

	{
		image = ItemSpriteSheet.EMBER_CHAIN;
		defaultAction = AC_RIG;
		bones = false;
	}

	@Override
	public ArrayList<String> actions( Hero hero ){
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_RIG );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ){
		super.execute( hero, action );
		if (!action.equals( AC_RIG )) return;
		FishingRod rod = null;
		for (FishingRod r : hero.belongings.getAllItems( FishingRod.class )){
			if (!r.chain){
				rod = r;
				break;
			}
		}
		if (rod == null){
			NetManager.heroLog( hero, GLog.WARNING + Messages.get( EmberChain.class, "no_rod" ) );
			return;
		}
		if (hero.buff( FishingLine.class ) != null){
			NetManager.heroLog( hero, GLog.WARNING + Messages.get( EmberChain.class, "line_out" ) );
			return;
		}
		detach( hero.belongings.backpack );
		rod.chain = true;
		SpatialSound.play( Assets.Sounds.UNLOCK, hero, 0.8f, 1.2f );
		NetManager.heroLog( hero, GLog.POSITIVE + Messages.get( EmberChain.class, "rigged" ) );
		updateQuickslot();
		hero.sprite.operate( hero.pos );
		hero.spendAndNext( 2f );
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
		return 50;
	}
}
