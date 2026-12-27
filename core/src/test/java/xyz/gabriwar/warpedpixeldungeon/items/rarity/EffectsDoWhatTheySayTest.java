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

package xyz.gabriwar.warpedpixeldungeon.items.rarity;

import org.junit.After;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEventsTest;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Dehydrated;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.DewInfusion;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hunger;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MagicImmunity;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Weakness;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SpringBloom;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Warlock;
import xyz.gabriwar.warpedpixeldungeon.items.potions.exotic.PotionOfCleansing;
import xyz.gabriwar.warpedpixeldungeon.items.wands.Wand;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfBlink;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.SpiritBow;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Crystal;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Crossbow;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.MiniGun;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.gun.FT.FT;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.gun.Gun;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.darts.Dart;

import static org.junit.Assert.*;

/** Effects whose text once promised something no code did. */
public class EffectsDoWhatTheySayTest {

	private xyz.gabriwar.warpedpixeldungeon.levels.Level savedLevel;
	private Hero savedHero, hero;
	private String savedVersion;

	@BeforeClass
	public static void boot() throws Exception {
		WorldEventsTest.boot();
	}

	@Before
	public void setUp(){
		savedLevel = Dungeon.level;
		savedHero = Dungeon.hero;
		savedVersion = Game.version;
		Game.version = "test";
		hero = QualitySourceTest.arena();
	}

	@After
	public void tearDown(){
		Actor.clear();
		Dungeon.level = savedLevel;
		Dungeon.hero = savedHero;
		Game.version = savedVersion;
		if (savedLevel != null) PathFinder.setMapSize( savedLevel.width(), savedLevel.height() );
	}

	@Test
	public void wellspringStoresChargesAndEveryZapCostsOne(){
		WandOfBlink wand = new WandOfBlink();
		Quality.roll( wand, Rarity.RARE, ItemType.ALPHA, 0 );
		wand.updateLevel();
		int over = GearPerk.overcharge( wand );
		assertTrue( over > 0 );
		wand.curCharges = wand.maxCharges;
		GearPerk.wandZapped( wand );
		assertEquals( "a zap gives nothing back", wand.maxCharges, wand.curCharges );
		wand.partialCharge = 10;
		wand.charge( hero );
		for (Buff b : hero.buffs()) if (b instanceof Wand.Charger) b.act();
		assertEquals( wand.maxCharges + over, wand.curCharges );
	}

	@Test
	public void dewAndPetalsHealTurnByTurn(){
		hero.HP = 50;
		Buff.affect( hero, DewInfusion.class ).set( 5 );
		DewInfusion dew = hero.buff( DewInfusion.class );
		for (int i = 0; i < 5; i++) dew.act();
		assertEquals( 55, hero.HP );
		assertNull( hero.buff( DewInfusion.class ) );

		SpringBloom bloom = Buff.affect( hero, SpringBloom.class );
		for (int i = 0; i < 10; i++){
			bloom.set( SpringBloom.DURATION );
			bloom.act();
		}
		assertEquals( 56, hero.HP );
	}

	@Test
	public void waterEndsDehydration(){
		Dehydrated dry = Buff.affect( hero, Dehydrated.class );
		dry.set( 10 );
		dry.act();
		assertNotNull( hero.buff( Dehydrated.class ) );
		Dungeon.level.water[hero.pos] = true;
		dry.act();
		assertNull( hero.buff( Dehydrated.class ) );
	}

	@Test
	public void cleansingAGlyphsWayIsNoMeal(){
		Hunger hunger = Buff.affect( hero, Hunger.class );
		hunger.affectHunger( -200 );
		int before = hunger.hunger();
		Buff.prolong( hero, Weakness.class, 5 );
		PotionOfCleansing.cleanseHarms( hero, 1 );
		assertNull( hero.buff( Weakness.class ) );
		assertEquals( before, hunger.hunger() );
		PotionOfCleansing.cleanse( hero, 1 );
		assertEquals( 0, hunger.hunger() );
	}

	@Test
	public void magicImmunityStopsAWarlocksBolt(){
		Buff.affect( hero, MagicImmunity.class );
		assertTrue( hero.isImmune( Warlock.DarkBolt.class ) );
	}

	@Test
	public void anAmplifiedGunDoublesItsMagic(){
		FT gun = new FT();
		hero.belongings.thrownWeapon = gun.knockBullet();
		float plain = Weapon.Enchantment.genericProcChanceMultiplier( hero );
		gun.enchantMod = Gun.EnchantMod.AMP_ENCHANT;
		assertEquals( 2 * plain, Weapon.Enchantment.genericProcChanceMultiplier( hero ), 0.001f );
		hero.belongings.thrownWeapon = null;
	}

	@Test
	public void shotsCountTheirLauncher(){
		MiniGun mini = new MiniGun();
		mini.level( 4 );
		assertEquals( mini.buffedLvl(), mini.knockShot().buffedLvl() );
		SpiritBow bow = new SpiritBow();
		assertSame( bow, bow.knockArrow().magicSource() );

		//a dart with a quality of its own is still aimed by the crossbow in hand
		Crossbow crossbow = new Crossbow();
		Quality.roll( crossbow, Rarity.RARE, ItemType.ALPHA, 0 );
		hero.belongings.weapon = crossbow;
		Dart dart = new Dart();
		Quality.roll( dart, Rarity.COMMON, ItemType.GAMMA, 0 );
		assertSame( crossbow, Quality.aimed( dart, hero ) );
		Char far = QualitySourceTest.dummy( hero.pos + 8, Char.Alignment.ENEMY, 50 );
		assertTrue( Quality.sureHit( dart, hero, far ) );
		assertTrue( Quality.drPierce( hero, far ) >= 0f );
	}

	@Test
	public void crystalKeepsItsLevelInASave(){
		Crystal crystal = new Crystal();
		crystal.level( 3 );
		Bundle b = new Bundle();
		crystal.storeInBundle( b );
		Crystal loaded = new Crystal();
		loaded.restoreFromBundle( b );
		assertEquals( 3, loaded.level() );
	}
}
