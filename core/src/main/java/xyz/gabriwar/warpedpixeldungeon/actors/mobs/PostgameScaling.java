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

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;

/**
 * Enemies keep up with a hero who has outgrown the dungeon (a player's report: past the
 * Amulet everything was a walkover). Two slow factors, both exactly 1 up to depth and hero
 * level 26, so crossing either line is no jump:
 *
 *  - the hero's level past 26: health, damage and armour grow 2% a level, a little faster
 *    the further he goes (1.24 at level 36, 1.56 at 46, 2 at 76); accuracy and evasion 1%
 *    a level. Levels never stop coming (Hero.earnExp), so neither does this.
 *  - the postgame floors, depths 27 to 33: 4% a floor for health, damage and armour, 2% for
 *    accuracy and evasion (1.28 and 1.14 on depth 33). The other depths past 26 are slots
 *    for places of their own (boss dens, Otiluke's rooms, the mines), not deeper floors.
 *
 * Only enemies: allies, pets and the hero's summons are left as they are. Read through
 * AscensionChallenge.statModifier / skillModifier, which every monster's health (on its first
 * add), damage, armour, accuracy and evasion already pass through.
 */
public class PostgameScaling {

	public static final int FROM = 26;

	private static boolean scaled( Char ch ){
		return ch instanceof Mob && ch.alignment == Char.Alignment.ENEMY && Dungeon.hero != null;
	}

	/** The health / damage / armour factor on a char. */
	public static float power( Char ch ){
		if (!scaled( ch )) return 1f;
		return powerAt( Dungeon.hero.lvl, postgameDepth() );
	}

	/** The accuracy / evasion factor on a char. */
	public static float skill( Char ch ){
		if (!scaled( ch )) return 1f;
		return skillAt( Dungeon.hero.lvl, postgameDepth() );
	}

	//how many postgame floors down the hero is (0 off them)
	private static int postgameDepth(){
		return Dungeon.branch == 0 && Dungeon.depth > FROM && Dungeon.depth <= 33 ? Dungeon.depth - FROM : 0;
	}

	/** Pure, for the tests: at a hero level and that many postgame floors down. */
	public static float powerAt( int heroLvl, int floors ){
		int x = Math.max( 0, heroLvl - FROM );
		return (1f + 0.02f * x + 0.0004f * x * x) * (1f + 0.04f * Math.max( 0, floors ));
	}

	public static float skillAt( int heroLvl, int floors ){
		int x = Math.max( 0, heroLvl - FROM );
		return (1f + 0.01f * x) * (1f + 0.02f * Math.max( 0, floors ));
	}
}
