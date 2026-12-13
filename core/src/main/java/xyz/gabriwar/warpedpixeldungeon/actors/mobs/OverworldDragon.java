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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs;

import xyz.gabriwar.warpedpixeldungeon.sprites.CharSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.DragonVariantSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class OverworldDragon extends AdultDragonViolet {

	{
		//unlike the Sokoban guard it is ported from, the lair dragon is the world's boss
		properties.add( Property.BOSS );
	}

	public int tint = Random.Int( 6 );
	//the lair sector that spawned this dragon; slaying it retires the lair
	public long homeSector = Long.MIN_VALUE;

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) BossHealthBar.assignBoss( this );
	}

	@Override
	public void damage( int dmg, Object src ) {
		if (!BossHealthBar.isAssigned()) BossHealthBar.assignBoss( this );
		super.damage( dmg, src );
	}

	@Override
	public void die( Object cause ){
		int at = pos;
		super.die( cause );
		if (homeSector != Long.MIN_VALUE
				&& xyz.gabriwar.warpedpixeldungeon.Dungeon.level
						instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
			xyz.gabriwar.warpedpixeldungeon.levels.Level level = xyz.gabriwar.warpedpixeldungeon.Dungeon.level;
			((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) level).markSiteCleared( homeSector );
			//what it slept on: the gold round its lair was only what had rolled off the heap
			java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS9){
				int c = at + n;
				if (c >= 0 && c < level.length() && level.passable[c]) cells.add( c );
			}
			if (cells.isEmpty()) cells.add( at );
			int i = 0;
			for (xyz.gabriwar.warpedpixeldungeon.items.Item item : hoard()){
				xyz.gabriwar.warpedpixeldungeon.items.Heap h = level.drop( item, cells.get( i++ % cells.size() ) );
				if (h.sprite != null) h.sprite.drop();
			}
			xyz.gabriwar.warpedpixeldungeon.utils.GLog.p(
					xyz.gabriwar.warpedpixeldungeon.messages.Messages.get( OverworldDragon.class, "hoard" ) );
		}
	}

	/** The gold of a slain lair dragon's true hoard, in HOARD_PILES piles. */
	public static final int HOARD_PILES = 4, HOARD_GOLD_MIN = 400, HOARD_GOLD_MAX = 800;

	/**
	 * What a slain lair dragon leaves where it fell, the prize of the world's hardest fight: an
	 * artifact (a ring once every artifact has been found), 2 diamonds and 3 lesser gems, 3 lumps
	 * each of deepsilver and skyiron, and 4 piles of 400 to 800 gold.
	 */
	public static java.util.ArrayList<xyz.gabriwar.warpedpixeldungeon.items.Item> hoard(){
		java.util.ArrayList<xyz.gabriwar.warpedpixeldungeon.items.Item> out = new java.util.ArrayList<>();
		xyz.gabriwar.warpedpixeldungeon.items.Item prize = xyz.gabriwar.warpedpixeldungeon.items.Generator.random(
				xyz.gabriwar.warpedpixeldungeon.items.Generator.Category.ARTIFACT );
		if (prize != null) out.add( prize );
		out.add( new xyz.gabriwar.warpedpixeldungeon.items.ore.Diamond().quantity( 2 ) );
		Class<?>[] gems = { xyz.gabriwar.warpedpixeldungeon.items.ore.Amethyst.class, xyz.gabriwar.warpedpixeldungeon.items.ore.Garnet.class,
				xyz.gabriwar.warpedpixeldungeon.items.ore.Emerald.class, xyz.gabriwar.warpedpixeldungeon.items.ore.Sapphire.class };
		for (int i = 0; i < 3; i++){
			out.add( (xyz.gabriwar.warpedpixeldungeon.items.Item) com.watabou.utils.Reflection.newInstance( gems[Random.Int( gems.length )] ) );
		}
		out.add( new xyz.gabriwar.warpedpixeldungeon.items.ore.Deepsilver().quantity( 3 ) );
		out.add( new xyz.gabriwar.warpedpixeldungeon.items.ore.Skyiron().quantity( 3 ) );
		for (int i = 0; i < HOARD_PILES; i++){
			out.add( new xyz.gabriwar.warpedpixeldungeon.items.Gold( Random.IntRange( HOARD_GOLD_MIN, HOARD_GOLD_MAX ) ) );
		}
		return out;
	}

	@Override
	public CharSprite sprite() {
		return new DragonVariantSprite( tint );
	}

	private static final String TINT = "tint";
	private static final String HOME = "home_sector";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( TINT, tint );
		bundle.put( HOME, homeSector );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		tint = bundle.getInt( TINT );
		homeSector = bundle.contains( HOME ) ? bundle.getLong( HOME ) : Long.MIN_VALUE;
		if (enemySeen || HP < HT) BossHealthBar.assignBoss( this );
	}
}
