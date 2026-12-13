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

package xyz.gabriwar.warpedpixeldungeon.actors.buffs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.spells.SpiritForm;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.Artifact;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.ChaliceOfBlood;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.ChaoticCenser;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.SaltCube;
import com.watabou.utils.Bundle;

public class Regeneration extends Buff {
	
	{
		//unlike other buffs, this one acts after the hero and takes priority against other effects
		//healing is much more useful if you get some of it off before taking damage
		actPriority = HERO_PRIO - 1;
	}

	private float partialRegen = 0f;

	private static final float REGENERATION_DELAY = 10; //1HP every 10 turns
	
	@Override
	public boolean act() {
		if (target.isAlive()) {

			//if other trinkets ever get buffs like this should probably make the buff attaching
			// behaviour more like wands/rings/artifacts
			if (ChaoticCenser.averageTurnsUntilGas() != -1){
				Buff.affect(Dungeon.hero, ChaoticCenser.CenserGasTracker.class);
			}

			//alpha Mending keeps ticking at full health and banks it as a barrier instead
			boolean overflow = xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.regenOverflow( (Hero) target );
			if (regenOn() && (target.HP < regencap() || overflow) && !((Hero)target).isStarving()) {
				boolean chaliceCursed = false;
				int chaliceLevel = -1;
				if (target.buff(MagicImmune.class) == null) {
					if (Dungeon.hero.buff(ChaliceOfBlood.chaliceRegen.class) != null) {
						chaliceCursed = Dungeon.hero.buff(ChaliceOfBlood.chaliceRegen.class).isCursed();
						chaliceLevel = Dungeon.hero.buff(ChaliceOfBlood.chaliceRegen.class).itemLevel();
					} else if (Dungeon.hero.buff(SpiritForm.SpiritFormBuff.class) != null
							&& Dungeon.hero.buff(SpiritForm.SpiritFormBuff.class).artifact() instanceof ChaliceOfBlood) {
						chaliceLevel = SpiritForm.artifactLevel();
					}
				}

				float delay = REGENERATION_DELAY;
				if (chaliceLevel != -1 && target.buff(MagicImmune.class) == null) {
					if (chaliceCursed) {
						delay *= 1.5f;
					} else {
						//15% boost at +0, scaling to a 500% boost at +10
						delay -= 1.33f + chaliceLevel*0.667f;

						//affected by recharge speed boosts
						delay /= Artifact.rechargeSpeedMultiplier(target);

					}
				}

				//salt cube is turned off while regen is disabled.
				if (target.buff(LockedFloor.class) == null) {
					delay /= SaltCube.healthRegenMultiplier();
				}

				//the blood moon hunter's trinket, after dark
				delay /= xyz.gabriwar.warpedpixeldungeon.items.trinkets.CrimsonPhase.regenMultiplier();

				// Weekday healing bonus (Tideday)
				delay /= GameCalendar.weekdayHealingMultiplier();

				//robes and sustaining gear
				//capped at x4 so robes, sustaining artifacts and trinkets cannot run away together
				delay /= 1f + Math.min(2f, xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.heroBonus(target, xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.Stat.REGEN));

				//skill tree: Warrior's Regeneration
				int skillRegen = Dungeon.hero.heroSkills.allHealthRegen();
				if (skillRegen > 0) delay /= Math.pow( 1.2, skillRegen );

				//thin air on the world's high slices (Breathless)
				Breathless thin = target.buff( Breathless.class );
				if (thin != null) delay /= thin.regenFactor();

				//a night in a homestead's bed, and a shrine's blessing (homestead/rooms)
				delay /= xyz.gabriwar.warpedpixeldungeon.homestead.rooms.WellRested.regenFactor( target )
						* xyz.gabriwar.warpedpixeldungeon.homestead.rooms.ShrineBlessing.regenFactor( target );

				partialRegen += 1f / delay;

				if (partialRegen >= 1) {
					int healed = (int)partialRegen;
					partialRegen -= healed;
					if (target.HP < regencap()) {
						target.HP += healed;
						if (target.HP >= regencap()) {
							target.HP = regencap();
							((Hero) target).resting = false;
						}
						xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.regenTick( (Hero) target );
					} else {
						xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.bankRegen( (Hero) target, healed );
					}
				}

			}

			spend( TICK );
			
		} else {
			
			diactivate();
			
		}
		
		return true;
	}
	
	public int regencap(){
		return target.HT;
	}

	public static boolean regenOn(){
		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !lock.regenOn()){
			return false;
		}
		return true;
	}

	public static final String PARTIAL_REGEN = "partial_regen";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PARTIAL_REGEN, partialRegen);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		partialRegen = bundle.getFloat(PARTIAL_REGEN);
	}
}
