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

package xyz.gabriwar.warpedpixeldungeon.items.artifacts;

import xyz.gabriwar.warpedpixeldungeon.levels.rooms.WarpedRoomsTest;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * The alchemist's toolkit moved its energy from partialCharge to charge one unit at a time: a huge
 * gain (a big kill's experience) held the actor thread for 20 seconds and more (2 reports, 11261),
 * an endless one forever. Whole energy now moves in one step, and a gain that is no number is dropped.
 */
public class ToolkitHugeGainTest {

	@BeforeClass
	public static void boot(){
		WarpedRoomsTest.boot();
	}

	@Test(timeout = 2000)
	public void aHugeGainLandsAtOnce(){
		AlchemistsToolkit kit = new AlchemistsToolkit();
		kit.partialCharge = 3e9f;
		kit.settleCharge();
		assertEquals( Integer.MAX_VALUE, kit.charge );
		assertEquals( 0f, kit.partialCharge, 0f );
	}

	@Test(timeout = 2000)
	public void anOrdinaryGainKeepsItsFraction(){
		AlchemistsToolkit kit = new AlchemistsToolkit();
		kit.charge = 4;
		kit.partialCharge = 2.5f;
		kit.settleCharge();
		assertEquals( 6, kit.charge );
		assertEquals( 0.5f, kit.partialCharge, 0.0001f );
	}

	@Test(timeout = 2000)
	public void anEndlessGainIsDropped(){
		AlchemistsToolkit kit = new AlchemistsToolkit();
		kit.charge = 4;
		kit.partialCharge = Float.POSITIVE_INFINITY;
		kit.settleCharge();
		assertEquals( 4, kit.charge );
		assertEquals( 0f, kit.partialCharge, 0f );
	}
}
