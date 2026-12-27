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

import com.watabou.utils.PathFinder;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.armor.Armor;
import xyz.gabriwar.warpedpixeldungeon.items.food.PhantomMeat;
import xyz.gabriwar.warpedpixeldungeon.items.quest.GooBlob;
import xyz.gabriwar.warpedpixeldungeon.items.quest.MetalShard;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.Scroll;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.MissileWeapon;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * What a rare variant is for. Each of them leaves one thing of its own where it falls (an armored
 * brute its armor, a caustic slime a goo blob...), and those used to wait behind Mob.rollToDropLoot's
 * level cap, or behind a cap of their own: three of them (the caustic slime, the spectral
 * necromancer, the DM201) returned before dropping anything at all, their common loot with it.
 * A hero past the mob's maxLvl + 2 now still gets the thing it is for, and a sure drop stays
 * sure through summer's 80% (Mob.lootChance).
 */
public class RareVariantDropsTest {

	private int lvl, cycle;
	private Level level;
	private int depth, branch;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void up(){
		depth = Dungeon.depth; branch = Dungeon.branch; level = Dungeon.level; cycle = Dungeon.cycleTurn;
		GamesInProgress.selectedClass = HeroClass.WARRIOR;
		Dungeon.init();
		Actor.clear();
		Dungeon.depth = 7; Dungeon.branch = 0;
		Dungeon.level = Dungeon.newLevel();
		lvl = Dungeon.hero.lvl;
		Dungeon.hero.lvl = 45;
	}

	@After
	public void down(){
		Dungeon.hero.lvl = lvl;
		Dungeon.cycleTurn = cycle;
		Dungeon.depth = depth; Dungeon.branch = branch; Dungeon.level = level;
		Actor.clear();
	}

	//a cell with open ground all round it: these mobs drop on a neighbouring cell too
	private static int roomyCell( Level l ){
		for (int i = 0; i < l.length(); i++){
			if (!l.passable[i] || Actor.findChar( i ) != null || l.findMob( i ) != null || l.heaps.get( i ) != null) continue;
			boolean open = true;
			for (int n : PathFinder.NEIGHBOURS8){
				if (!l.passable[i + n] || l.heaps.get( i + n ) != null) open = false;
			}
			if (open) return i;
		}
		throw new IllegalStateException( "no roomy cell" );
	}

	private static <T extends Mob> T place( T mob ){
		mob.pos = roomyCell( Dungeon.level );
		Dungeon.level.mobs.add( mob );
		//a heap with a sprite already on every cell it may drop on, as the scene would give a drop's
		//(a drop is `level.drop( item, cell ).sprite.drop()`; headless there is no scene to make one)
		for (int n : PathFinder.NEIGHBOURS9){
			Heap heap = new Heap();
			heap.pos = mob.pos + n;
			heap.sprite = new ItemSprite(){
				@Override public void place( int cell ){ }
				@Override public void drop(){ }
				@Override public void drop( int from ){ }
			};
			Dungeon.level.heaps.put( heap.pos, heap );
		}
		return mob;
	}

	private static int items( Class<? extends Item> what ){
		int n = 0;
		for (Heap h : Dungeon.level.heaps.valueList()){
			for (Item i : h.items) if (what.isInstance( i )) n += i.quantity();
		}
		return n;
	}

	private static int allItems(){
		int n = 0;
		for (Heap h : Dungeon.level.heaps.valueList()) n += h.items.size();
		return n;
	}

	private static void assertOutlevelled( Mob mob ){
		assertTrue( mob.getClass().getSimpleName() + ": the hero is past its cap",
				Dungeon.hero.lvl > mob.maxLvl + 2 );
	}

	// ---- one thing of their own ----

	@Test
	public void aCausticSlimeLeavesAGooBlob(){
		CausticSlime m = place( new CausticSlime() );
		assertOutlevelled( m );
		int before = items( GooBlob.class );
		m.rollToDropLoot();
		assertEquals( 1, items( GooBlob.class ) - before );
	}

	@Test
	public void aSpectralNecromancerLeavesAScrollOfRemoveCurse(){
		SpectralNecromancer m = place( new SpectralNecromancer() );
		assertOutlevelled( m );
		int before = items( ScrollOfRemoveCurse.class );
		m.rollToDropLoot();
		assertEquals( 1, items( ScrollOfRemoveCurse.class ) - before );
	}

	@Test
	public void aDM201LeavesAMetalShard(){
		DM201 m = place( new DM201() );
		assertOutlevelled( m );
		int before = items( MetalShard.class );
		m.rollToDropLoot();
		assertEquals( 1, items( MetalShard.class ) - before );
	}

	@Test
	public void aHermitCrabLeavesItsArmor(){
		HermitCrab m = place( new HermitCrab() );
		assertOutlevelled( m );
		int before = items( Armor.class );
		m.rollToDropLoot();
		assertTrue( "armor", items( Armor.class ) > before );
	}

	@Test
	public void aGnollExileLeavesTwoOrThreeThings(){
		GnollExile m = place( new GnollExile() );
		assertOutlevelled( m );
		int before = allItems();
		m.rollToDropLoot();
		int dropped = allItems() - before;
		assertTrue( "2 or 3 random items, got " + dropped, dropped >= 2 && dropped <= 3 );
	}

	@Test
	public void anArmoredBruteLeavesArmor(){
		ArmoredBrute m = place( new ArmoredBrute() );
		assertOutlevelled( m );
		int before = items( Armor.class );
		m.rollToDropLoot();
		assertTrue( "armor", items( Armor.class ) > before );
	}

	@Test
	public void aPhantomPiranhaLeavesPhantomMeat(){
		PhantomPiranha m = place( new PhantomPiranha() );
		assertOutlevelled( m );
		int before = items( PhantomMeat.class );
		m.rollToDropLoot();
		assertTrue( "phantom meat", items( PhantomMeat.class ) > before );
	}

	@Test
	public void aChaosElementalLeavesAScroll(){
		Elemental.ChaosElemental m = place( new Elemental.ChaosElemental() );
		assertOutlevelled( m );
		int before = items( Scroll.class );
		m.rollToDropLoot();
		//a scroll of transmutation, or its exotic kind when the hero has the crystals for it
		assertTrue( "a scroll", items( Scroll.class ) > before );
	}

	@Test
	public void theQuestGnollTricksterLeavesItsDarts(){
		GnollTrickster m = place( new GnollTrickster() );
		assertOutlevelled( m );
		int before = items( MissileWeapon.class );
		m.rollToDropLoot();
		assertTrue( "missile weapons", items( MissileWeapon.class ) > before );
	}

	// ---- a sure drop stays sure ----

	//a day of the year the calendar's summer cuts every drop by a fifth
	private static void intoSummer(){
		for (int day = 0; day < 400; day++){
			Dungeon.cycleTurn = day * xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle.FULL_CYCLE + 300;
			if (GameCalendar.seasonLootMultiplier() < 1f) return;
		}
		throw new AssertionError( "no summer day found" );
	}

	@Test
	public void aSureDropIsSureEvenInSummer(){
		intoSummer();
		assertTrue( "it is a summer day", GameCalendar.seasonLootMultiplier() < 1f );
		assertEquals( 1f, new ArmoredBrute().lootChance(), 0f );
		assertEquals( 1f, new PhantomPiranha().lootChance(), 0f );
		assertEquals( 1f, new Elemental.ChaosElemental().lootChance(), 0f );
		assertEquals( 1f, new GnollTrickster().lootChance(), 0f );
	}

	@Test
	public void aDropThatIsNotSureStillFollowsTheSeason(){
		intoSummer();
		Rat rat = new Rat();
		rat.rollToDropLoot();   //(no effect on the chance; only here to be sure it does not crash)
		float summer = new Gnoll().lootChance();
		Dungeon.cycleTurn = 0;
		for (int day = 0; day < 400; day++){
			Dungeon.cycleTurn = day * xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle.FULL_CYCLE + 300;
			if (GameCalendar.seasonLootMultiplier() > 1f) break;
		}
		float autumn = new Gnoll().lootChance();
		assertTrue( "a gnoll's gold is less likely in summer than in autumn: " + summer + " vs " + autumn,
				summer < autumn );
		assertFalse( "and neither is sure", summer >= 1f || autumn >= 1f );
	}
}
