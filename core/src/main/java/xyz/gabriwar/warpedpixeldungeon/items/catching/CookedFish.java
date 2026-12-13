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

package xyz.gabriwar.warpedpixeldungeon.items.catching;

import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.effects.FloatingText;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Bless;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Burning;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.FireImbue;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Adrenaline;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Haste;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Heatstroke;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MindVision;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Recharging;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.WarmthBuff;
import xyz.gabriwar.warpedpixeldungeon.items.food.Food;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Rarity;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.sprites.CharSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.Locale;

/**
 * A caught fish cooked (CaughtFish.cooked): grilled on a lit hearth or in any fire, or poached in a
 * cooking pot (a meal cooked in a kitchen keeps the hero fed longer: homestead/rooms/RoomTypes). It
 * feeds as its size does cooked (FishSpecies.Size) and, a fresh meal, heals a twentieth of the
 * hero's health, at least two, as the bridge fisherman's fish does a little more. One stack per
 * species and way of cooking.
 */
public class CookedFish extends Food {

	public FishSpecies species = FishSpecies.PERCH;
	public boolean poached = false;
	/** The grade of the fish it was (CaughtFish.grade). */
	public Rarity grade = Rarity.COMMON;

	{
		image = ItemSpriteSheet.COOKED_FISH;
		energy = species.size.cooked;
		bones = false;
	}

	public CookedFish(){
	}

	public CookedFish( FishSpecies species, boolean poached ){
		this( species, poached, Rarity.COMMON );
	}

	public CookedFish( FishSpecies species, boolean poached, Rarity grade ){
		this.species = species;
		this.poached = poached;
		this.grade = grade;
		energy = species.size.cooked * FishingRules.FEEDS[grade.ordinal()];
	}

	@Override
	public ItemSprite.Glowing glowing(){
		return grade.ordinal() >= Rarity.RARE.ordinal() ? new ItemSprite.Glowing( grade.color, 2f ) : null;
	}

	@Override
	public String name(){
		if (customName != null && !customName.isEmpty()) return customName;
		String n = Messages.get( CookedFish.class, poached ? "poached" : "grilled", CaughtFish.gradedName( species, grade ) );
		if (seed != null) return n + " " + Messages.get( Food.class, "spiced_with" ).toLowerCase( Locale.ENGLISH ) + " " + seed.name();
		return n;
	}

	@Override
	public String desc(){
		return Messages.get( CookedFish.class, poached ? "poached_desc" : "grilled_desc", CaughtFish.speciesName( species ) )
				+ (species.perk != FishSpecies.Perk.NONE ? "\n\n" + Messages.get( CookedFish.class, "perk_" + species.perk.name().toLowerCase( Locale.ENGLISH ) ) : "")
				+ spiceDescription() + (kitchenMade ? "\n\n" + Messages.get( Food.class, "kitchen_made" ) : "");
	}

	/** The turns a species' effect lasts for a common fish; a grade stretches it as it stretches the
	 *  meal (FishingRules.FEEDS). */
	public static final float PERK_TURNS = 20f;

	/** How long this one's effect lasts. */
	public float perkTurns(){
		return PERK_TURNS * FishingRules.FEEDS[grade.ordinal()];
	}

	@Override
	protected void satisfy( Hero hero ){
		super.satisfy( hero );
		heal( hero, Math.max( 2, hero.HT / 20 ) );
		float turns = perkTurns();
		switch (species.perk){
			case HASTE:    Buff.prolong( hero, Haste.class, turns / 2f ); break;
			case MIGHT:    Buff.prolong( hero, Adrenaline.class, turns / 2f ); break;
			case WARMTH:   Buff.prolong( hero, WarmthBuff.class, turns * 3f ); break;
			case COOL:     Buff.detach( hero, Heatstroke.class ); Buff.detach( hero, Burning.class ); break;
			case SIGHT:    Buff.prolong( hero, MindVision.class, turns ); break;
			case CHARGE:   Buff.prolong( hero, Recharging.class, turns ); break;
			case VIGOUR:   heal( hero, Math.max( 4, hero.HT / 6 ) ); break;
			case FIRE:     Buff.affect( hero, FireImbue.class ).set( turns * 2f ); break;
			case BLESSING: Buff.prolong( hero, Bless.class, turns * 2f ); break;
			case PHOENIX:
				Buff.affect( hero, FireImbue.class ).set( turns * 2f );
				heal( hero, hero.HT );
				break;
			default:
		}
	}

	private static void heal( Hero hero, int heal ){
		heal = Math.min( heal, hero.HT - hero.HP );
		if (heal <= 0) return;
		hero.HP += heal;
		if (hero.sprite != null) hero.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( heal ), FloatingText.HEALING );
	}

	@Override
	public boolean isSimilar( Item item ){
		return super.isSimilar( item ) && ((CookedFish) item).species == species && ((CookedFish) item).poached == poached
				&& ((CookedFish) item).grade == grade;
	}

	@Override
	public int value(){
		return (Math.round( species.value * FishingRules.WORTH[grade.ordinal()] ) + 4) * quantity;
	}

	private static final String SPECIES = "species", POACHED = "poached", GRADE = "grade";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( SPECIES, species.name() );
		bundle.put( POACHED, poached );
		bundle.put( GRADE, grade.name() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		species = FishSpecies.named( bundle.contains( SPECIES ) ? bundle.getString( SPECIES ) : null );
		poached = bundle.contains( POACHED ) && bundle.getBoolean( POACHED );
		grade = CaughtFish.gradeNamed( bundle.contains( GRADE ) ? bundle.getString( GRADE ) : null );
		energy = species.size.cooked * FishingRules.FEEDS[grade.ordinal()];
	}
}
