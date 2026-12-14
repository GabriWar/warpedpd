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

package xyz.gabriwar.warpedpixeldungeon.items;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import xyz.gabriwar.warpedpixeldungeon.items.potions.PotionOfHealing;
import xyz.gabriwar.warpedpixeldungeon.items.quest.CeremonialCandle;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.darts.Dart;
import xyz.gabriwar.warpedpixeldungeon.plants.Sungrass;

import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** A stack is thrown at once only when it simply lands (Item.throwableAsStack). */
public class ThrowAsStackTest {

	@BeforeClass
	public static void boot(){
		xyz.gabriwar.warpedpixeldungeon.levels.rooms.WarpedRoomsTest.boot();
	}

	//an onThrow of its own that still only lands the item where it falls
	private static boolean plainLanding( Class<?> declaring ){
		return declaring == Item.class || declaring == CeremonialCandle.class;
	}

	private static Class<?> onThrowDeclaredBy( Class<?> c ){
		for (Class<?> k = c; k != null; k = k.getSuperclass()){
			try {
				k.getDeclaredMethod( "onThrow", int.class );
				return k;
			} catch (NoSuchMethodException e){
				//not here: its parent's
			}
		}
		return null;
	}

	/** Every item that does something of its own when thrown (a potion shattering, a seed taking
	 *  root, a bomb going off, a weapon hitting) is thrown one at a time. */
	@Test
	public void onlyWhatSimplyLandsIsThrownAsAStack() throws Exception {
		Path root = new File( Item.class.getProtectionDomain().getCodeSource().getLocation().toURI() ).toPath();
		List<String> wrong = new ArrayList<>();
		int checked = 0;
		try (Stream<Path> files = Files.walk( root )) {
			for (Path f : (Iterable<Path>) files::iterator) {
				String rel = root.relativize( f ).toString();
				if (!rel.endsWith( ".class" )) continue;
				String name = rel.substring( 0, rel.length() - 6 ).replace( File.separatorChar, '.' );
				Class<?> c;
				try {
					c = Class.forName( name, false, Item.class.getClassLoader() );
				} catch (Throwable t) {
					continue;
				}
				if (!Item.class.isAssignableFrom( c ) || Modifier.isAbstract( c.getModifiers() )) continue;
				Class<?> declaring = onThrowDeclaredBy( c );
				if (plainLanding( declaring )) continue;
				Item item;
				try {
					item = (Item) c.getDeclaredConstructor().newInstance();
				} catch (Throwable t) {
					continue;   //nothing in the game can make it either
				}
				checked++;
				if (item.throwableAsStack()) wrong.add( c.getName() + " (onThrow in " + declaring.getSimpleName() + ")" );
			}
		}
		assertTrue( "items checked", checked > 20 );
		assertEquals( "thrown as a stack though they act on landing: " + wrong, 0, wrong.size() );
	}

	@Test
	public void theCommonCases(){
		assertTrue( "a candle lands", new CeremonialCandle().throwableAsStack() );
		assertFalse( "a dart is a weapon", new Dart().throwableAsStack() );
		assertFalse( "a potion shatters", new PotionOfHealing().throwableAsStack() );
		assertFalse( "a seed takes root", new Sungrass.Seed().throwableAsStack() );
	}
}
