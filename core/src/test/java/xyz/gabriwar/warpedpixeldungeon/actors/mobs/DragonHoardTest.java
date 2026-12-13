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

import org.junit.Test;
import xyz.gabriwar.warpedpixeldungeon.homestead.stations.Forge;
import xyz.gabriwar.warpedpixeldungeon.homestead.stations.StationRecipe;
import xyz.gabriwar.warpedpixeldungeon.homestead.stations.StationRecipes;
import xyz.gabriwar.warpedpixeldungeon.items.Generator;
import xyz.gabriwar.warpedpixeldungeon.items.Gold;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.ore.CopperOre;
import xyz.gabriwar.warpedpixeldungeon.items.ore.Deepsilver;
import xyz.gabriwar.warpedpixeldungeon.items.ore.Diamond;
import xyz.gabriwar.warpedpixeldungeon.items.ore.Gem;
import xyz.gabriwar.warpedpixeldungeon.items.ore.GoldOre;
import xyz.gabriwar.warpedpixeldungeon.items.ore.Ore;
import xyz.gabriwar.warpedpixeldungeon.items.ore.SilverOre;
import xyz.gabriwar.warpedpixeldungeon.items.ore.Skyiron;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.Shuriken;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.ThrowingHammer;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.ThrowingSpike;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/**
 * What the world's hardest fight pays (OverworldDragon.hoard), and what the forge makes of the
 * metals that had no use but the smith's crucible.
 */
public class DragonHoardTest {

	@Test
	public void aSlainLairDragonLeavesAHoardWorthTheFight(){
		Generator.fullReset();
		for (int run = 0; run < 20; run++){
			ArrayList<Item> hoard = OverworldDragon.hoard();
			int gold = 0, piles = 0, diamonds = 0, gems = 0, deep = 0, sky = 0, prizes = 0;
			for (Item i : hoard){
				assertNotNull( i );
				if (i instanceof Gold){
					piles++;
					gold += i.quantity();
					assertTrue( i.quantity() >= OverworldDragon.HOARD_GOLD_MIN && i.quantity() <= OverworldDragon.HOARD_GOLD_MAX );
				} else if (i instanceof Diamond) diamonds += i.quantity();
				else if (i instanceof Gem) gems += i.quantity();
				else if (i instanceof Deepsilver) deep += i.quantity();
				else if (i instanceof Skyiron) sky += i.quantity();
				else {
					assertTrue( i.getClass().getSimpleName(), !(i instanceof Ore) );
					prizes++;
				}
			}
			assertEquals( OverworldDragon.HOARD_PILES, piles );
			//far more than the three piles of 200 to 600 round the lair
			assertTrue( "gold " + gold, gold >= 1600 );
			assertEquals( 2, diamonds );
			assertEquals( 3, gems );
			assertEquals( 3, deep );
			assertEquals( 3, sky );
			assertEquals( "an artifact, or a ring once they are all found", 1, prizes );
		}
	}

	@Test
	public void theForgeWorksCopperSilverAndGold(){
		Object[][] want = {
				{ "copper_spikes", CopperOre.class, ThrowingSpike.class, 4 },
				{ "silver_shuriken", SilverOre.class, Shuriken.class, 3 },
				{ "gold_hammers", GoldOre.class, ThrowingHammer.class, 2 } };
		for (Object[] w : want){
			StationRecipe r = StationRecipes.byId( (String) w[0] );
			assertNotNull( (String) w[0], r );
			assertSame( Forge.class, r.station );
			boolean ore = false;
			for (StationRecipe.Input in : r.inputs) ore |= in.kinds().contains( w[1] );
			assertTrue( w[0] + " takes its ore", ore );
			Item made = r.output.sample();
			assertSame( w[2], made.getClass() );
			assertEquals( ((Integer) w[3]).intValue(), made.quantity() );
			StationRecipes.validate( r );
		}
	}
}
