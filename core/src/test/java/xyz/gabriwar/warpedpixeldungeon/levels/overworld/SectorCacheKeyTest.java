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

package xyz.gabriwar.warpedpixeldungeon.levels.overworld;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;

import org.junit.Test;

/**
 * The key WorldStructures' sector caches are read by. A Long hashes as its two halves xored, and the
 * plain packed sector gave a window's sectors a handful of hashes between them: the maps' bins grew
 * into trees and four generating threads queued in them until a step froze the game for 20 s.
 */
public class SectorCacheKeyTest {

	@Test
	public void everySectorHasItsOwnKeyAndNoBinIsCrowded(){
		HashSet<Long> keys = new HashSet<>();
		//the bins of a ConcurrentHashMap grown to hold these sectors, filled as it fills them
		int[] bins = new int[16384];
		int n = 0, fullest = 0;
		for (int sy = -48; sy < 48; sy++){
			for (int sx = -48; sx < 48; sx++){
				Long key = WorldStructures.cacheKey( sx, sy );
				keys.add( key );
				int h = key.hashCode();
				fullest = Math.max( fullest, ++bins[(h ^ (h >>> 16)) & (bins.length - 1)] );
				n++;
			}
		}
		assertEquals( "a key per sector", n, keys.size() );
		//a bin of 8 becomes a tree; the packed sector put 192 of these 9216 sectors in one
		assertTrue( "fullest bin: " + fullest, fullest < 8 );
	}

	@Test
	public void farSectorsKeepTheirOwnKeys(){
		HashSet<Long> keys = new HashSet<>();
		int[] far = { Integer.MIN_VALUE, -1000000, -1, 0, 1, 1000000, Integer.MAX_VALUE };
		for (int sx : far) for (int sy : far) keys.add( WorldStructures.cacheKey( sx, sy ) );
		assertEquals( far.length * far.length, keys.size() );
	}
}
