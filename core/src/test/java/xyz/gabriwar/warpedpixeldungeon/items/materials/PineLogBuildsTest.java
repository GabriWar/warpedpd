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

package xyz.gabriwar.warpedpixeldungeon.items.materials;

import org.junit.BeforeClass;
import org.junit.Test;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** A pine log "builds just as an oak log does": a cost in logs counts and takes either. */
public class PineLogBuildsTest {

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Test
	public void pineLogsPayForLogs(){
		Hero saved = Dungeon.hero;
		try {
			Hero hero = new Hero();
			Dungeon.hero = hero;
			hero.belongings.backpack.items.add( new PineLog().quantity( 3 ) );
			hero.belongings.backpack.items.add( new Log().quantity( 1 ) );
			assertEquals( "oak and pine together", 4, Material.count( hero, Log.class ) );
			assertEquals( "pine alone is still pine", 3, Material.count( hero, PineLog.class ) );
			assertFalse( Material.spend( hero, Log.class, 5 ) );
			assertTrue( Material.spend( hero, Log.class, 4 ) );
			assertEquals( 0, Material.count( hero, Log.class ) );
			assertEquals( 0, Material.count( hero, PineLog.class ) );
		} finally {
			Dungeon.hero = saved;
		}
	}
}
