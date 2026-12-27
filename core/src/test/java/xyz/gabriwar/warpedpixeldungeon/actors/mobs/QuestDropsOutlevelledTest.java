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
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.quest.Embers;
import xyz.gabriwar.warpedpixeldungeon.items.armor.Armor;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.plants.Rotberry;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * What a mob is owed on its death is not the hero's to out-level. The wandmaker's seed and embers
 * (a rot heart, a newborn fire elemental) and an animated statue's weapon and armor came with the
 * kill when the game was first made. They had come to wait behind Mob.rollToDropLoot's level cap
 * (a hero past maxLvl + 2 gets nothing from a mob that is no boss): a newborn elemental, maxLvl 20,
 * paid nothing past level 22, and the heart and the statues, at the default 29, nothing past 31.
 */
public class QuestDropsOutlevelledTest {

	private int lvl;
	private Level level;
	private int depth, branch;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void up(){
		depth = Dungeon.depth; branch = Dungeon.branch; level = Dungeon.level;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.init();
		Actor.clear();
		Dungeon.depth = 7; Dungeon.branch = 0;
		Dungeon.level = Dungeon.newLevel();
		lvl = Dungeon.hero.lvl;
	}

	@After
	public void down(){
		Dungeon.hero.lvl = lvl;
		Dungeon.depth = depth; Dungeon.branch = branch; Dungeon.level = level;
		Actor.clear();
	}

	private static int freeCell( Level l ){
		for (int i = 0; i < l.length(); i++){
			if (l.passable[i] && Actor.findChar( i ) == null && l.findMob( i ) == null && l.heaps.get( i ) == null) return i;
		}
		throw new IllegalStateException( "no free cell" );
	}

	private static <T extends Mob> T place( T mob ){
		mob.pos = freeCell( Dungeon.level );
		Dungeon.level.mobs.add( mob );
		//a heap with a sprite already on its cell, as the scene would give a drop's (the drop is
		//`level.drop( item, pos ).sprite.drop()`; headless there is no scene to make the sprite)
		Heap heap = new Heap();
		heap.pos = mob.pos;
		heap.sprite = new ItemSprite(){
			@Override public void place( int cell ){ }
			@Override public void drop(){ }
		};
		Dungeon.level.heaps.put( mob.pos, heap );
		return mob;
	}

	/** What lies on the floor after the roll (a drop may settle a cell off). */
	private static boolean dropped( Class<? extends Item> what ){
		for (Heap h : Dungeon.level.heaps.valueList()){
			for (Item i : h.items) if (what.isInstance( i )) return true;
		}
		return false;
	}


	private static int countItems(){
		int items = 0;
		for (Heap h : Dungeon.level.heaps.valueList()) items += h.items.size();
		return items;
	}

	private void outlevel(){
		Dungeon.hero.lvl = 45;
	}

	// ---- the wandmaker's quest ----

	@Test
	public void aRotHeartGivesItsSeedToAHeroWhoOutgrewIt(){
		outlevel();
		RotHeart heart = place( new RotHeart() );
		assertTrue( "the hero is past the heart's cap", Dungeon.hero.lvl > heart.maxLvl + 2 );
		heart.rollToDropLoot();
		assertTrue( "the rotberry seed", dropped( Rotberry.Seed.class ) );
	}

	@Test
	public void aNewbornElementalGivesItsEmbersToAHeroWhoOutgrewIt(){
		outlevel();
		Elemental.NewbornFireElemental elemental = place( new Elemental.NewbornFireElemental() );
		assertEquals( "the elemental's own cap", 20, elemental.maxLvl );
		assertTrue( Dungeon.hero.lvl > elemental.maxLvl + 2 );
		elemental.rollToDropLoot();
		assertTrue( "the embers", dropped( Embers.class ) );
	}

	@Test
	public void theQuestItemsStillComeAtAnyLowerLevel(){
		Dungeon.hero.lvl = 7;
		place( new RotHeart() ).rollToDropLoot();
		place( new Elemental.NewbornFireElemental() ).rollToDropLoot();
		assertTrue( dropped( Rotberry.Seed.class ) );
		assertTrue( dropped( Embers.class ) );
	}

	@Test
	public void anAlliedNewbornElementalLeavesNoEmbersToKeep(){
		outlevel();
		Elemental.AllyNewBornElemental ally = place( new Elemental.AllyNewBornElemental() );
		ally.setSummonedALly();
		ally.alignment = Char.Alignment.ALLY;
		assertEquals( Char.Alignment.ALLY, ally.alignment );
		ally.rollToDropLoot();
		assertFalse( "the quest's embers are the enemy's alone", dropped( Embers.class ) );
	}

	// ---- animated statues ----

	@Test
	public void aStatueGivesItsWeaponToAHeroWhoOutgrewIt(){
		outlevel();
		Statue statue = place( new Statue() );
		statue.createWeapon( false );
		Weapon weapon = statue.weapon();
		assertTrue( Dungeon.hero.lvl > statue.maxLvl + 2 );
		statue.rollToDropLoot();
		assertTrue( "its weapon", dropped( Weapon.class ) );
		boolean thatOne = false;
		for (Heap h : Dungeon.level.heaps.valueList()) if (h.items.contains( weapon )) thatOne = true;
		assertTrue( "the very weapon it carried", thatOne );
	}

	@Test
	public void anArmoredStatueGivesItsWeaponAndItsArmor() throws Exception {
		outlevel();
		ArmoredStatue statue = place( new ArmoredStatue() );
		statue.createWeapon( false );
		statue.rollToDropLoot();
		assertTrue( "its weapon", dropped( Weapon.class ) );
		assertTrue( "and its armor", dropped( Armor.class ) );
	}

	@Test
	public void aStatueDropsNothingMoreThanItCarried(){
		outlevel();
		Statue statue = place( new Statue() );
		statue.createWeapon( false );
		int before = countItems();
		statue.rollToDropLoot();
		assertEquals( "one weapon, and only it", 1, countItems() - before );
	}

	// ---- what the level cap is still for ----

	@Test
	public void anOrdinaryMobsLootIsStillOutLevelled(){
		assertFalse( new Rat().extraLootIgnoresLevel() );
		assertFalse( new Gnoll().extraLootIgnoresLevel() );
		assertNotNull( new Statue().getClass() );
		assertTrue( new Statue().extraLootIgnoresLevel() );
		assertTrue( new RotHeart().extraLootIgnoresLevel() );
		assertTrue( new Elemental.NewbornFireElemental().extraLootIgnoresLevel() );
		//the ordinary fire elemental's loot is its potion, not the quest's embers
		assertFalse( new Elemental.FireElemental().extraLootIgnoresLevel() );
	}
}
