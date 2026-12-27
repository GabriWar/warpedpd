/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Regeneration;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.effects.Splash;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ElementRows;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.DriedRose;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.MeleeWeapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.MissileWeapon;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.Random;

public class Crystal extends Weapon.Enchantment {

	private static ItemSprite.Glowing LIGHT_BLUE = new ItemSprite.Glowing( 0x0088FF );
	private static ItemSprite.Glowing FLAW = new ItemSprite.Glowing( 0x0088FF, 0.5f );
	private static ItemSprite.Glowing CRACK = new ItemSprite.Glowing( 0x0088FF, 0.25f );

	private float durability = 100;

	//used for displaying durability to the player, prevents message spam
	//essentially it has a 'lag' of up to 10 points while self-repairing
	private float visualDurability = 100;

	private boolean thrownWeapon = false;

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		if (attacker == Dungeon.hero || attacker instanceof DriedRose.GhostHero) {
			//a bow's or a gun's shot wears the weapon that fired it
			weapon = weapon.magicSource();
			if (weapon instanceof MissileWeapon) {
				setThrownWep(); //we piggyback on thrown weapon durability, don't change our own
			} else {
				thrownWeapon = false;
				//lasts for an average of 50 attacks at normal speed at +0...
				float avgUses = 50;
				//scaling down to 30 attacks at +6 (except spirit bow, which is always 50)
				if (weapon instanceof MeleeWeapon){
					avgUses -= Math.min(20, 20*weapon.buffedLvl()/6f);
				}
				durability -=  Random.NormalFloat(0.5f, 1.5f)*(100f/avgUses)*weapon.delayFactor(attacker);

				float prevHeuristicDur = visualDurability;
				visualDurability = GameMath.gate(durability-10, visualDurability, durability);

				if (prevHeuristicDur > 50 && visualDurability <= 50) {
					if (attacker instanceof Hero) {
						GLog.w(Messages.get(this, "alert_flawed"));
					} else if (attacker instanceof DriedRose.GhostHero){
						GLog.w(Messages.get(this, "alert_flawed_ghost"));
					}
				} else if (prevHeuristicDur > 10 && visualDurability <= 10) {
					//cannot go from flawed to shattered
					durability = Math.max(durability, 1);
					visualDurability = Math.max(visualDurability, 1);

					SpatialSound.play( Assets.Sounds.SHATTER, attacker );
					Splash.at(attacker.pos, 0x0088FF, 5);
					if (attacker instanceof Hero) {
						GLog.n(Messages.get(this, "alert_cracked"));
					} else if (attacker instanceof DriedRose.GhostHero){
						GLog.n(Messages.get(this, "alert_cracked_ghost"));
					}
				} else if (visualDurability <= 0) {
					SpatialSound.play( Assets.Sounds.SHATTER, attacker );
					Splash.at(attacker.pos, 0x0088FF, 15);
					ElementRows.crystalShatter( attacker );
					//the crystals are lost, the weapon is kept: only this slot is cleared, a second enchantment stays
					if (weapon.enchantment2 == this){
						weapon.enchantment2 = null;
					} else if (weapon.enchantment == this){
						weapon.enchantment = weapon.enchantment2;
						weapon.enchantment2 = null;
					}
					Item.updateQuickslot();
					if (attacker instanceof Hero) {
						GLog.n(Messages.get(this, "alert_shattered"));
					} else if (attacker instanceof DriedRose.GhostHero){
						GLog.n(Messages.get(this, "alert_shattered_ghost"));
					}
				}
			}
		}

		if (attacker instanceof Hero){
			Buff.affect(attacker, CrystalRepair.class);
		} else if (attacker instanceof DriedRose.GhostHero){
			Buff.affect(Dungeon.hero, CrystalRepair.class);
		}

		int magicDmg = (int)Math.ceil(damage * 0.33f * genericProcChanceMultiplier(attacker) * power());
		defender.damage(magicDmg, this);
		ElementRows.crystalHit( attacker, defender );

		return damage;
	}

	public void setThrownWep(){
		thrownWeapon = true;
	}

	public void setDurability(float amount){
		durability = visualDurability = amount;
	}

	public void repair(Weapon w, boolean inRose, float amount){
		if (w instanceof MissileWeapon){
			amount /= 2; //crystal thrown weapons repair more slowly
			if (((MissileWeapon) w).durabilityLeft() < 100) {
				((MissileWeapon) w).repair(amount);
				if (((MissileWeapon) w).durabilityLeft() == 100){
					GLog.p(Messages.get(this, "alert_fixed"));
				}
			}
		} else {

			durability = Math.min(100, durability + amount);
			float prevHeuristicDur = visualDurability;
			visualDurability = Math.max(visualDurability, durability-10);

			if (durability == 100){
				if (visualDurability == 90){
					if (!inRose) {
						GLog.p(Messages.get(this, "alert_fixed"));
					} else {
						GLog.p(Messages.get(this, "alert_fixed_ghost"));
					}
				}
				visualDurability = 100;
			} else if (prevHeuristicDur < 50 && visualDurability >= 50){
				if (!inRose) {
					GLog.p(Messages.get(this, "alert_noflaw"));
				} else {
					GLog.p(Messages.get(this, "alert_noflaw_ghost"));
				}
			}else if (prevHeuristicDur < 10 && visualDurability >= 10){
				if (!inRose) {
					GLog.p(Messages.get(this, "alert_nocrack"));
				} else {
					GLog.p(Messages.get(this, "alert_nocrack_ghost"));
				}
			}

		}
		Item.updateQuickslot();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (visualDurability > 50 || thrownWeapon){
			return LIGHT_BLUE;
		} else if (visualDurability > 10){
			return FLAW;
		} else {
			return CRACK;
		}
	}

	@Override
	public String desc() {
		String desc = super.desc();
		if (thrownWeapon){
			desc += " " + Messages.get(this, "desc_thrown");
		} else if (visualDurability == 100){
			desc += " " + Messages.get(this, "desc_perfect");
		}else if (visualDurability > 50){
			desc += " " + Messages.get(this, "desc_fine");
		} else if (visualDurability > 10){
			desc += " " + Messages.get(this, "desc_flawed");
		} else {
			desc += " _" + Messages.get(this, "desc_cracked") + "_";
		}
		return desc;
	}

	private static final String DURABILITY = "durability";
	private static final String VISUAL_DUR = "visual_dur";
	private static final String THROWN_WEP = "thrown_wep";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		durability = bundle.getFloat(DURABILITY);
		visualDurability = bundle.getFloat(VISUAL_DUR);
		thrownWeapon = bundle.getBoolean(THROWN_WEP);
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put(DURABILITY, durability);
		bundle.put(VISUAL_DUR, visualDurability);
		bundle.put(THROWN_WEP, thrownWeapon);
	}

	public static class CrystalRepair extends Buff {

		{
			revivePersists = true;
		}

		@Override
		public boolean act() {
			if (Regeneration.regenOn()){
				if (target instanceof Hero) {
					for (Weapon w : ((Hero) target).belongings.getAllItems(Weapon.class)) {
						if (w.enchantment instanceof Crystal) {
							((Crystal) w.enchantment).repair(w, false, 0.2f);
						} else if (w.enchantment2 instanceof Crystal) {
							((Crystal) w.enchantment2).repair(w, false, 0.2f);
						}
					}
					DriedRose rose = ((Hero) target).belongings.getItem(DriedRose.class);
					if (rose != null && rose.ghostWeapon() != null && rose.ghostWeapon().enchantment instanceof Crystal){
						((Crystal) rose.ghostWeapon().enchantment).repair(rose.ghostWeapon(), true, 0.2f);
					} else if (rose != null && rose.ghostWeapon() != null && rose.ghostWeapon().enchantment2 instanceof Crystal){
						((Crystal) rose.ghostWeapon().enchantment2).repair(rose.ghostWeapon(), true, 0.2f);
					}
				}
			}

			spend(TICK);
			return true;
		}
	}
}
