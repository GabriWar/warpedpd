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

package xyz.gabriwar.warpedpixeldungeon.debug;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Bee;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.BlueDragon;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Bunny;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Fairy;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.GreenDragon;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.PET;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.RedDragon;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Scorpion;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.ShadowDragon;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Spider;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.SugarplumFairy;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.Velocirooster;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.pets.VioletDragon;
import xyz.gabriwar.warpedpixeldungeon.net.NetManager;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.ui.Icons;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.windows.WndHero;
import com.watabou.utils.PathFinder;

import java.util.function.Supplier;

/**
 * The debug window's Pets tab: hatch any pet beside the hero (it takes the place of the one he
 * has), and order, heal, level, ready, kill or dismiss it without an egg or a fight.
 */
final class PetDebug {

	private PetDebug(){}

	static final int MAX_LEVEL = 20;

	static DebugMenu.Tab tab(){
		DebugMenu.Tab t = new DebugMenu.Tab( "Pets", Icons.TALENT );
		if (Dungeon.hero == null){
			t.text( "No hero yet: start or load a run first.", 6 );
			return t;
		}

		t.header( "Your pet", null );
		t.readout( "Your pet", PetDebug::describe, () -> 0xBBBBBB );
		t.action( "Open the pet tab", () -> {
			WndHero.lastIdx = 4;
			GameScene.show( new WndHero() );
		} ).closing().enabledIf( () -> pet() != null );

		t.header( "Hatch (replaces your pet)", null );
		hatch( t, "Red dragon",      RedDragon::new );
		hatch( t, "Blue dragon",     BlueDragon::new );
		hatch( t, "Green dragon",    GreenDragon::new );
		hatch( t, "Violet dragon",   VioletDragon::new );
		hatch( t, "Shadow dragon",   ShadowDragon::new );
		hatch( t, "Velocirooster",   Velocirooster::new );
		hatch( t, "Spider",          Spider::new );
		hatch( t, "Scorpion",        Scorpion::new );
		hatch( t, "Fairy",           Fairy::new );
		hatch( t, "Sugarplum fairy", SugarplumFairy::new );
		hatch( t, "Bee",             Bee::new );
		hatch( t, "Bunny",           Bunny::new );

		t.header( "Control", null );
		withPet( t.action( "Call", () -> { PET p = pet(); p.callback = true; p.stay = false; } ) ).half();
		t.toggle( "Stay", () -> pet() != null && pet().stay, () -> { PET p = pet(); if (p != null) p.stay = !p.stay; } )
				.enabledIf( () -> pet() != null ).half();
		withPet( t.action( "Full heal", () -> { PET p = pet(); p.HP = p.HT; p.syncToHero(); } ) ).half();
		withPet( t.action( "Special ready", () -> { PET p = pet(); p.cooldown = 1; p.syncToHero(); } ) ).half();
		withPet( t.action( "+1 level", () -> setLevel( pet(), pet().level + 1 ) ) ).half();
		withPet( t.action( "Level " + MAX_LEVEL, () -> setLevel( pet(), MAX_LEVEL ) ) ).half();
		withPet( t.action( "Kill", () -> pet().die( null ) ) ).half();
		withPet( t.action( "Dismiss", () -> dismiss( pet() ) ) ).half();
		return t;
	}

	private static DebugMenu.Control withPet( DebugMenu.Control c ){
		return c.enabledIf( () -> pet() != null );
	}

	private static void hatch( DebugMenu.Tab t, String label, Supplier<PET> make ){
		t.action( label, () -> {
			if (spawn( make.get() ) == null) GLog.w( "No free tile beside the hero." );
		} ).half().enabledIf( () -> !NetManager.isNetClient() );
	}

	/** The hero's pet on this floor, or null (a co-op client has none of its own). */
	static PET pet(){
		if (NetManager.isNetClient()) return null;
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.haspet || Dungeon.level == null) return null;
		return hero.checkpet();
	}

	/** Puts the pet on a free tile beside the hero, as a hatched egg does, after sending the one
	 *  he has away; null when no tile beside him is free. */
	static PET spawn( PET pet ){
		Hero hero = Dungeon.hero;
		int cell = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero.pos + n;
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.passable[c] && Actor.findChar( c ) == null){
				cell = c;
				break;
			}
		}
		if (cell == -1) return null;

		PET old = pet();
		if (old != null) dismiss( old );

		pet.spawn( 1 );
		pet.HP = pet.HT;
		pet.pos = cell;
		pet.state = pet.HUNTING;
		GameScene.add( pet );
		hero.haspet = true;
		pet.syncToHero();
		return pet;
	}

	static void setLevel( PET pet, int level ){
		pet.spawn( Math.max( 1, Math.min( MAX_LEVEL, level ) ) );
		pet.experience = 0;
		pet.HP = pet.HT;
		pet.syncToHero();
	}

	/** Gone without a death: it does not count as a pet lost. */
	static void dismiss( PET pet ){
		Dungeon.hero.haspet = false;
		pet.destroy();
		if (pet.sprite != null) pet.sprite.killAndErase();
	}

	private static String describe(){
		Hero hero = Dungeon.hero;
		if (hero == null) return "";
		PET p = pet();
		String lost = "Pets lost: " + hero.petCount;
		if (p == null){
			return (hero.haspet ? "Your pet is on another floor." : "No pet.") + "\n" + lost;
		}
		return p.name() + ", level " + p.level
				+ "\nHealth " + p.HP + "/" + p.HT
				+ "\nExperience " + p.experience + "/" + (p.level * (p.level + p.level))
				+ ", kills " + p.kills
				+ "\nSpecial cooldown " + p.cooldown
				+ "\n" + (p.stay ? "Staying" : p.callback ? "Coming back" : "Following")
				+ "\n" + lost;
	}
}
