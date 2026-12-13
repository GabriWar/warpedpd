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

import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.food.Food;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Rarity;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.Locale;

/**
 * A fish fresh off the hook (FishingRod), of its species (FishSpecies): eaten raw it feeds a little
 * (its size's raw share); cooked it feeds far better and heals a little (CookedFish) - grilled on a
 * lit hearth or in any fire (Heap.burn), poached in a cooking pot (CatchRecipes). The villages'
 * fishers buy it fresh (FisherTrade). One stack per species.
 */
public class CaughtFish extends Food {

	public FishSpecies species = FishSpecies.PERCH;
	/** Its grade, on the gear's own tiers: a finer fish is longer, worth more and feeds more
	 *  (FishingRules.grade, WORTH, FEEDS). */
	public Rarity grade = Rarity.COMMON;

	{
		energy = species.size.raw;
		image = species.image;
		bones = false;
	}

	public CaughtFish(){
	}

	public CaughtFish( FishSpecies species ){
		species( species );
	}

	public CaughtFish( FishSpecies species, Rarity grade ){
		this.grade = grade;
		species( species );
	}

	public CaughtFish species( FishSpecies species ){
		this.species = species;
		energy = species.size.raw * FishingRules.FEEDS[grade.ordinal()];
		image = species.image;
		return this;
	}

	@Override
	public int image(){
		return species.image;
	}

	//a rare fish or better shines in its grade's colour
	@Override
	public ItemSprite.Glowing glowing(){
		return grade.ordinal() >= Rarity.RARE.ordinal() ? new ItemSprite.Glowing( grade.color, 2f ) : null;
	}

	/** Its species' name, as the catch's messages and its cooked self call it. */
	public static String speciesName( FishSpecies species ){
		return Messages.get( CaughtFish.class, species.name().toLowerCase( Locale.ENGLISH ) );
	}

	/** A species' name with its grade before it (a common one's is left plain). */
	public static String gradedName( FishSpecies species, Rarity grade ){
		String n = speciesName( species );
		return grade == Rarity.COMMON ? n : Messages.get( CaughtFish.class, "graded", grade.title().toLowerCase( Locale.ENGLISH ), n );
	}

	@Override
	public String name(){
		if (customName != null && !customName.isEmpty()) return customName;
		String n = gradedName( species, grade );
		if (seed != null) return n + " " + Messages.get( Food.class, "spiced_with" ).toLowerCase( Locale.ENGLISH ) + " " + seed.name();
		return n;
	}

	@Override
	public String desc(){
		return Messages.get( CaughtFish.class, species.name().toLowerCase( Locale.ENGLISH ) + "_desc" )
				+ "\n\n" + Messages.get( CaughtFish.class, "grade_" + grade.name().toLowerCase( Locale.ENGLISH ) )
				+ "\n\n" + Messages.get( CaughtFish.class, "raw" )
				+ (species.perk != FishSpecies.Perk.NONE ? " " + Messages.get( CookedFish.class, "perk_" + species.perk.name().toLowerCase( Locale.ENGLISH ) ) : "")
				+ spiceDescription();
	}

	/** The same fish cooked: grilled on a fire, or poached in a pot. Its spice and grade come with it. */
	public CookedFish cooked( boolean poached ){
		CookedFish c = new CookedFish( species, poached, grade );
		c.quantity( quantity );
		c.seed = seed;
		return c;
	}

	@Override
	public boolean isSimilar( Item item ){
		return super.isSimilar( item ) && ((CaughtFish) item).species == species && ((CaughtFish) item).grade == grade;
	}

	@Override
	public int value(){
		return Math.round( species.value * FishingRules.WORTH[grade.ordinal()] ) * quantity;
	}

	private static final String SPECIES = "species", GRADE = "grade";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( SPECIES, species.name() );
		bundle.put( GRADE, grade.name() );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		grade = gradeNamed( bundle.contains( GRADE ) ? bundle.getString( GRADE ) : null );
		species( FishSpecies.named( bundle.contains( SPECIES ) ? bundle.getString( SPECIES ) : null ) );
	}

	/** A grade stored in a save, common when there is none (a fish from before the grades). */
	public static Rarity gradeNamed( String name ){
		if (name != null){
			for (Rarity r : Rarity.values()) if (r.name().equals( name )) return r;
		}
		return Rarity.COMMON;
	}
}
