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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** The postgame's scaling starts at nothing on its line and grows slowly from it. */
public class PostgameScalingTest {

	@Test
	public void nothingUpToTwentySix(){
		for (int lvl = 1; lvl <= 26; lvl++){
			assertEquals( 1f, PostgameScaling.powerAt( lvl, 0 ), 1e-6f );
			assertEquals( 1f, PostgameScaling.skillAt( lvl, 0 ), 1e-6f );
		}
	}

	@Test
	public void noJumpAtTheLineAndSlowPastIt(){
		float prev = PostgameScaling.powerAt( 26, 0 );
		for (int lvl = 27; lvl <= 120; lvl++){
			float now = PostgameScaling.powerAt( lvl, 0 );
			assertTrue( "level " + lvl + " grows", now > prev );
			assertTrue( "level " + lvl + " grows by a little: " + (now - prev), now - prev < 0.1f );
			prev = now;
		}
		assertEquals( 1.00816f, PostgameScaling.powerAt( 27, 0 ), 1e-4f );
		assertEquals( 1.096f, PostgameScaling.powerAt( 36, 0 ), 1e-4f );
		assertEquals( 1.224f, PostgameScaling.powerAt( 46, 0 ), 1e-4f );
		assertEquals( 1.04f, PostgameScaling.skillAt( 36, 0 ), 1e-4f );
	}

	@Test
	public void thePostgameFloorsAddALittleEach(){
		assertEquals( 1.016f, PostgameScaling.powerAt( 20, 1 ), 1e-4f );
		assertEquals( 1.112f, PostgameScaling.powerAt( 20, 7 ), 1e-4f );
		assertEquals( 1.056f, PostgameScaling.skillAt( 20, 7 ), 1e-4f );
	}
}
