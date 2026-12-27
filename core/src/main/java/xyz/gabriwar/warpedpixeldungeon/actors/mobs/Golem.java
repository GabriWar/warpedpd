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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MagicImmune;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.PinCushion;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.Imp;
import xyz.gabriwar.warpedpixeldungeon.items.Generator;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.ore.IronOre;
import xyz.gabriwar.warpedpixeldungeon.items.ore.SilverOre;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.ScrollOfTeleportation;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.GolemSprite;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Golem extends Mob {
	
	{
		spriteClass = GolemSprite.class;
		
		HP = HT = 120;
		defenseSkill = 15;
		
		EXP = 12;
		maxLvl = 22;

		loot = Random.oneOf(Generator.Category.WEAPON, Generator.Category.ARMOR);
		lootChance = 0.2f; //initially, see lootChance()

		properties.add(Property.INORGANIC);
		properties.add(Property.LARGE);

		immunities.add(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Amok.class);
		immunities.add(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Terror.class);
		immunities.add(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Sleep.class);

		WANDERING = new Wandering();
		HUNTING = new Hunting();

		//no metabolism to disturb: only the extremes reach it
		thermal = Thermal.INSENSATE;

		//the world's caves only (dropExtraLoot)
		declareExtraLoot( IronOre.class, IRON_CHANCE );
		declareExtraLoot( SilverOre.class, SILVER_CHANCE );
	}

	//a golem of the world's caves is half made of the rock it walks through: broken, it may leave
	//a lump of it - at these odds, halved for every lump the slice's beasts already gave today
	//(OverworldLevel.oreDropChance), so the rock stays where the ore is
	private static final float IRON_CHANCE = 0.20f, SILVER_CHANCE = 0.06f;

	@Override
	protected boolean extraLootIgnoresLevel() {
		return true;
	}

	@Override
	protected void dropExtraLoot() {
		if (!(Dungeon.level instanceof OverworldLevel) || ((OverworldLevel) Dungeon.level).altitude() >= 0) return;
		OverworldLevel ow = (OverworldLevel) Dungeon.level;
		if (Random.Float() < ow.oreDropChance( IRON_CHANCE )){
			ow.oreDropped();
			trackedDrop( new IronOre(), 0 );
		}
		if (Random.Float() < ow.oreDropChance( SILVER_CHANCE )){
			ow.oreDropped();
			trackedDrop( new SilverOre(), 1 );
		}
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 20, 60 );
	}
	
	@Override
	public int attackSkill( Char target ) {
		return 28;
	}
	
	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 12);
	}

	@Override
	public float lootChance() {
		//each drop makes future drops 1/3 as likely
		// so loot chance looks like: 1/5, 1/15, 1/45, 1/135, etc.
		return super.lootChance() * (float)Math.pow(1/3f, Dungeon.LimitedDrops.GOLEM_EQUIP.count);
	}

	@Override
	public void rollToDropLoot() {
		Imp.Quest.oldProcess( this );
		super.rollToDropLoot();
	}

	public Item createLoot() {
		Dungeon.LimitedDrops.GOLEM_EQUIP.count++;
		//uses probability tables for demon halls
		if (loot == Generator.Category.WEAPON){
			return Generator.randomWeapon(5, true);
		} else {
			return Generator.randomArmor(5);
		}
	}

	private boolean teleporting = false;
	private int selfTeleCooldown = 0;
	private int enemyTeleCooldown = 0;

	private static final String TELEPORTING = "teleporting";
	private static final String SELF_COOLDOWN = "self_cooldown";
	private static final String ENEMY_COOLDOWN = "enemy_cooldown";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TELEPORTING, teleporting);
		bundle.put(SELF_COOLDOWN, selfTeleCooldown);
		bundle.put(ENEMY_COOLDOWN, enemyTeleCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		teleporting = bundle.getBoolean( TELEPORTING );
		selfTeleCooldown = bundle.getInt( SELF_COOLDOWN );
		enemyTeleCooldown = bundle.getInt( ENEMY_COOLDOWN );
	}

	@Override
	protected boolean act() {
		selfTeleCooldown--;
		enemyTeleCooldown--;
		if (teleporting){
			//always pick a fresh target each time, in case of level changes (e.g. via ally stasis)
			target = Dungeon.level.randomDestination(this);
			((GolemSprite)sprite).teleParticles(false);
			if (!selfTeleport(target)){
				//try one more time
				target = Dungeon.level.randomDestination(this);
				selfTeleport(target);
			}
			teleporting = false;
			spend(TICK);
			return true;
		}
		return super.act();
	}

	private boolean selfTeleport( int cell ){
		if (Actor.findChar(cell) == null && Dungeon.level.openSpace[cell]) {
			PinCushion pin = buff(PinCushion.class);
			if (pin != null){
				pin.detach();
			}
			ScrollOfTeleportation.appear(this, cell);
			selfTeleCooldown = 100;
			return true;
		}
		return false;
	}

	public void onZapComplete(){
		teleportEnemy();
		next();
	}

	public void teleportEnemy(){
		spend(TICK);

		int bestPos = enemy.pos;
		for (int i : PathFinder.NEIGHBOURS8){
			if (Dungeon.level.passable[pos + i]
				&& Actor.findChar(pos+i) == null
				&& (Dungeon.level.openSpace[pos+i] || !Char.hasProp(enemy, Property.LARGE))
				&& Dungeon.level.trueDistance(pos+i, enemy.pos) > Dungeon.level.trueDistance(bestPos, enemy.pos)){
				bestPos = pos+i;
			}
		}

		if (enemy.buff(MagicImmune.class) != null){
			bestPos = enemy.pos;
		}

		if (bestPos != enemy.pos){
			ScrollOfTeleportation.appear(enemy, bestPos);
			if (enemy instanceof Hero){
				((Hero) enemy).interrupt();
				Dungeon.observe();
				GameScene.updateFog();
			}
		}

		enemyTeleCooldown = 20;
	}

	private boolean canTele(int target){
		if (enemyTeleCooldown > 0) return false;
		PathFinder.buildDistanceMap(target, BArray.not(Dungeon.level.solid, null), Dungeon.level.distance(pos, target)+1);
		//zaps can go around blocking terrain, but not through it
		if (PathFinder.distance[pos] == Integer.MAX_VALUE){
			return false;
		}
		return true;
	}

	private class Wandering extends Mob.Wandering{

		@Override
		protected boolean continueWandering() {
			enemySeen = false;

			int oldPos = pos;
			if (target != -1 && getCloser( target )) {
				spend( 1 / speed() );
				return moveSprite( oldPos, pos );
			} else if (!Dungeon.bossLevel() && target != -1 && target != pos && selfTeleCooldown <= 0) {
				((GolemSprite)sprite).teleParticles(true);
				teleporting = true;
				spend( 2*TICK );
			} else {
				target = randomDestination();
				spend( TICK );
			}

			return true;
		}
	}

	private class Hunting extends Mob.Hunting{

		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (!enemyInFOV || canAttack(enemy)) {
				return super.act(enemyInFOV, justAlerted);
			} else {

				if (handleRecentAttackers()){
					return act( true, justAlerted );
				}

				enemySeen = true;
				target = enemy.pos;

				int oldPos = pos;

				if (distance(enemy) >= 1 && Random.Int(100/distance(enemy)) == 0
						&& !Char.hasProp(enemy, Property.IMMOVABLE) && canTele(target)){
					if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
						sprite.zap( enemy.pos );
						return false;
					} else {
						teleportEnemy();
						return true;
					}

				} else if (getCloser( target )) {
					spend( 1 / speed() );
					return moveSprite( oldPos,  pos );

				} else if (!Char.hasProp(enemy, Property.IMMOVABLE) && canTele(target)) {
					if (sprite != null && (sprite.visible || enemy.sprite.visible)) {
						sprite.zap( enemy.pos );
						return false;
					} else {
						teleportEnemy();
						return true;
					}

				} else {
					//attempt to swap targets if the current one can't be reached or teleported
					return handleUnreachableTarget(enemyInFOV, justAlerted);
				}

			}
		}

		@Override
		protected boolean handleUnreachableTarget(boolean enemyInFOV, boolean justAlerted) {
			boolean result = super.handleUnreachableTarget(enemyInFOV, justAlerted);

			//try to self-teleport in these cases, unless we're in stealth gameplay (no random TP there)
			if (state == WANDERING && !(state instanceof Mob.StealthGameplayWandering)){
				target =  Dungeon.level.randomDestination( Golem.this );
				if (!Dungeon.bossLevel() && target != -1 && target != pos && selfTeleCooldown <= 0) {
					((GolemSprite)sprite).teleParticles(true);
					teleporting = true;
					spend( TICK ); //already spent a turn swapping states, so just 1 here
				}
			}

			return result;
		}
	}

}
