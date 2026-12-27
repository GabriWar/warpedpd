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

package xyz.gabriwar.warpedpixeldungeon.actors;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Badges;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Electricity;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Fire;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.StormCloud;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.ToxicGas;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Adrenaline;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.AllyBuff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Amok;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.ArcaneArmor;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.AscensionChallenge;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Barkskin;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.BeetleInfected;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Berserk;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Bleeding;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Bless;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Blindness;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Burning;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.ChampionEnemy;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Charm;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Chill;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Cocoshield;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Corrosion;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Corruption;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Cripple;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Daze;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Dehydrated;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Doom;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Dread;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Drunk;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Feelers;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.FireImbue;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.HuntersFocus;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.StormCharge;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.WarmthBuff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Frost;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.FrostImbue;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Fury;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Haste;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.HeatAura;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hex;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Honeyed;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hunger;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.IceAura;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Invulnerability;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.IronSkin;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.LifeLink;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.LostInventory;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MagicalSleep;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MarkOfTheNut;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Momentum;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MonkEnergy;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Ooze;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Paralysis;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.ParasiticInfection;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.ParasiticSymbiosis;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Poison;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Preparation;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.RoseBarrier;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Shield;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.ShieldBuff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Sleep;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Slippery;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Slow;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SnipersMark;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SoakedShoes;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SoulFire;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SpaceTimePowers;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Speed;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Sprouting;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Stamina;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Stunned;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SugarRush;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SuperBalling;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Terror;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.TrailOfFire;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Vertigo;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Vulnerable;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Weakness;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Wither;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroSubClass;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Talent;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.abilities.duelist.Challenge;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.abilities.rogue.DeathMark;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.abilities.warrior.Endure;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.spells.AuraOfProtection;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.spells.BeamingRay;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.spells.GuidingLight;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.spells.LifeLinkSpell;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.spells.ShieldOfLight;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Brute;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.CrystalSpire;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.DwarfKing;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Elemental;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.GnollGeomancer;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Necromancer;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Tengu;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.MirrorImage;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.PrismaticImage;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.effects.FloatingText;
import xyz.gabriwar.warpedpixeldungeon.effects.Speck;
import xyz.gabriwar.warpedpixeldungeon.effects.Splash;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ElementRows;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.ShadowParticle;
import xyz.gabriwar.warpedpixeldungeon.items.BrokenSeal;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.armor.Armor;
import xyz.gabriwar.warpedpixeldungeon.items.armor.curses.Bulk;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.AntiMagic;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Brimstone;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Flow;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Obfuscation;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Potential;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Swiftness;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Viscosity;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.DriedRose;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.TimekeepersHourglass;
import xyz.gabriwar.warpedpixeldungeon.items.potions.exotic.PotionOfCleansing;
import xyz.gabriwar.warpedpixeldungeon.items.quest.Pickaxe;
import xyz.gabriwar.warpedpixeldungeon.items.rings.RingOfElements;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.ScrollOfRetribution;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.ScrollOfTeleportation;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.FerretTuft;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfBlastWave;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfFireblast;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfFrost;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfLightning;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfLivingEarth;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Blazing;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Grim;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Kinetic;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Shocking;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Vorpal;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.MeleeWeapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.Sickle;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.MissileWeapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.darts.ShockingDart;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.features.Chasm;
import xyz.gabriwar.warpedpixeldungeon.levels.features.Door;
import xyz.gabriwar.warpedpixeldungeon.levels.traps.GeyserTrap;
import xyz.gabriwar.warpedpixeldungeon.levels.traps.GnollRockfallTrap;
import xyz.gabriwar.warpedpixeldungeon.levels.traps.GrimTrap;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.plants.Earthroot;
import xyz.gabriwar.warpedpixeldungeon.plants.Swiftthistle;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.CharSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.MobSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.TargetHealthIndicator;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.TargetActTriggerBuff;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;

public abstract class Char extends Actor {
	
	public int pos = 0;
	
	public CharSprite sprite;
	
	public int HT;
	public int HP;
	
	protected float baseSpeed	= 1;
	protected PathFinder.Path path;

	public int paralysed	    = 0;
	public boolean rooted		= false;
	public boolean flying		= false;

	//frozen or paralysed in the air, a flier drops: flight is lost while any such lock
	//holds (Frost, Paralysis) and comes back when the last one ends. flightHeld is the
	//flight waiting to come back; flight buffs starting or ending while grounded only
	//change that, so a levitation that ran out mid-freeze is not handed back
	private int flightLocks = 0;
	private boolean flightHeld = false;

	/** A creature that flies by nature (a bat, a wisp) knocked out of the air: its sprite lies on the
	 *  floor until it takes off. Fliers held up by a buff (levitation, steam) have no raised art to drop. */
	public boolean groundedFlier(){
		return flightHeld && !(this instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero)
				&& buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.Levitation.class ) == null
				&& buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.Steaming.class ) == null;
	}

	/** A lock on flight starts: a flier lands, on whatever lies below - a chasm, a trap, water. */
	public void loseFlight(){
		if (flightLocks++ > 0 || !flying) return;
		flying = false;
		flightHeld = true;
		if (isAlive() && Dungeon.level != null && pos >= 0 && pos < Dungeon.level.length()
				&& xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon.scene() instanceof GameScene){
			Dungeon.level.occupyCell( this );
		}
	}

	/** A lock on flight ends: once none is left, a flier takes off again. */
	public void regainFlight(){
		if (flightLocks == 0 || --flightLocks > 0) return;
		if (flightHeld){
			flightHeld = false;
			flying = true;
		}
	}

	/** A flight buff starts (Levitation, Steaming): now, or once no lock holds. */
	public void grantFlight(){
		if (flightLocks > 0) flightHeld = true;
		else flying = true;
	}

	/** A flight buff ends: flight goes now, or is simply not given back later. */
	public void endFlight(){
		if (flightLocks > 0){
			//the flight it was waiting to get back is gone: it stays on the floor, sprite included
			flightHeld = false;
		} else {
			flying = false;
		}
	}
	public int invisible		= 0;

	/** Body temperature in °C — converges gradually toward feelsLikeAt(pos) each turn. NaN = uninitialized. */
	public float bodyTemp = Float.NaN;

	//these are relative to the hero
	public enum Alignment{
		ENEMY,
		NEUTRAL,
		ALLY
	}
	public Alignment alignment;
	
	public int viewDistance	= 8;
	
	public boolean[] fieldOfView = null;
	
	private LinkedHashSet<Buff> buffs = new LinkedHashSet<>();
	
	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		//throw any items that are on top of an immovable char
		if (properties().contains(Property.IMMOVABLE)){
			throwItems();
		}

		for (TargetActTriggerBuff b : buffs(TargetActTriggerBuff.class)){
			b.onTargetAct();
		}
		return false;
	}

	protected void throwItems(){
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null && heap.type == Heap.Type.HEAP
				&& !(heap.peek() instanceof Tengu.BombAbility.BombItem)
				&& !(heap.peek() instanceof Tengu.ShockerAbility.ShockerItem)) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				if (Dungeon.level.passable[pos+n]){
					candidates.add(pos+n);
				}
			}
			if (!candidates.isEmpty()){
				Dungeon.level.drop( heap.pickUp(), Random.element(candidates) ).sprite.drop( pos );
			}
		}
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public boolean canInteract(Char c){
		if (Dungeon.level.adjacent( pos, c.pos )){
			return true;
		} else if (c instanceof Hero
				&& alignment == Alignment.ALLY
				&& !hasProp(this, Property.IMMOVABLE)
				&& Dungeon.level.distance(pos, c.pos) <= 2*Dungeon.hero.pointsInTalent(Talent.ALLY_WARP)){
			return true;
		} else {
			return false;
		}
	}
	
	//swaps places by default
	public boolean interact(Char c){

		//don't allow char to swap onto hazard unless they're flying
		//you can swap onto a hazard though, as you're not the one instigating the swap
		if (!Dungeon.level.passable[pos] && !c.flying){
			return true;
		}

		//can't swap into a space without room
		if (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[c.pos]
			|| c.properties().contains(Property.LARGE) && !Dungeon.level.openSpace[pos]){
			return true;
		}

		//we do a little raw position shuffling here so that the characters are never
		// on the same cell when logic such as occupyCell() is triggered
		int oldPos = pos;
		int newPos = c.pos;

		//can't swap or ally warp if either char is immovable
		if (hasProp(this, Property.IMMOVABLE) || hasProp(c, Property.IMMOVABLE)){
			return true;
		}

		//warp instantly with allies in this case
		if (c == Dungeon.hero && Dungeon.hero.hasTalent(Talent.ALLY_WARP)){
			PathFinder.buildDistanceMap(c.pos, BArray.or(Dungeon.level.passable, Dungeon.level.avoid, null));
			if (PathFinder.distance[pos] == Integer.MAX_VALUE){
				return true;
			}
			pos = newPos;
			c.pos = oldPos;
			ScrollOfTeleportation.appear(this, newPos);
			ScrollOfTeleportation.appear(c, oldPos);
			Dungeon.observe();
			GameScene.updateFog();
			return true;
		}

		//can't swap places if one char has restricted movement
		if (paralysed > 0 || c.paralysed > 0 || rooted || c.rooted
				|| buff(Vertigo.class) != null || c.buff(Vertigo.class) != null
				|| buff(Drunk.class) != null || c.buff(Drunk.class) != null){
			return true;
		}

		c.pos = oldPos;
		moveSprite( oldPos, newPos );
		move( newPos );

		c.pos = newPos;
		c.sprite.move( newPos, oldPos );
		c.move( oldPos );
		
		c.spend( 1 / c.speed() );

		if (c == Dungeon.hero){
			if (Dungeon.hero.subClass == HeroSubClass.FREERUNNER){
				Buff.affect(Dungeon.hero, Momentum.class).gainStack();
			}

			Dungeon.hero.busy();
		}
		
		return true;
	}
	
	protected boolean moveSprite( int from, int to ) {
		
		//no sprite to move (one outside the game scene): the char's own step is already taken
		if (sprite == null) return true;

		if (sprite.isVisible() && sprite.parent != null && (Dungeon.level.heroFOV[from] || Dungeon.level.heroFOV[to])) {
			sprite.move( from, to );
			return true;
		} else {
			sprite.turnTo(from, to);
			sprite.place( to );
			return true;
		}
	}

	//the sound of a blow of this char's landing on the defender, from where it lands
	//a sound's pitch for a fight out of sight, off the seeded game RNG: that one is drawn only for
	//what the hero sees, as it always was
	private static float unseenPitch( float lo, float hi ){
		return lo + java.util.concurrent.ThreadLocalRandom.current().nextFloat() * (hi - lo);
	}

	public void hitSound( float pitch, Char defender ){
		SpatialSound.play(Assets.Sounds.HIT, defender, 1, pitch);
	}

	public boolean blockSound( float pitch ) {
		return false;
	}
	
	protected static final String POS       = "pos";
	protected static final String PREV_POS  = "prev_pos";
	protected static final String TAG_HP    = "HP";
	protected static final String TAG_HT    = "HT";
	protected static final String TAG_SHLD  = "SHLD";
	protected static final String BUFFS	    = "buffs";
	protected static final String BODY_TEMP = "bodyTemp";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		
		super.storeInBundle( bundle );
		
		bundle.put( POS, pos );
		bundle.put( PREV_POS, previousPos );
		bundle.put( TAG_HP, HP );
		bundle.put( TAG_HT, HT );
		bundle.put( BUFFS, buffs );
		if (!Float.isNaN(bodyTemp)) bundle.put( BODY_TEMP, bodyTemp );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		
		super.restoreFromBundle( bundle );
		
		pos = bundle.getInt( POS );
		previousPos = bundle.getInt( PREV_POS );
		HP = bundle.getInt( TAG_HP );
		HT = bundle.getInt( TAG_HT );
		
		for (Bundlable b : bundle.getCollection( BUFFS )) {
			if (b != null) {
				((Buff)b).attachTo( this );
			}
		}
		if (bundle.contains( BODY_TEMP )) bodyTemp = bundle.getFloat( BODY_TEMP );
	}

	final public boolean attack( Char enemy ){
		return attack(enemy, 1f, 0f, 1f);
	}
	
	public boolean attack( Char enemy, float dmgMulti, float dmgBonus, float accMulti ){
		xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.begin( this, enemy );
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.openBlow( this, enemy, dmgMulti, dmgBonus, accMulti );
		try {
			return attackInBlow( enemy, dmgMulti, dmgBonus, accMulti );
		} finally {
			//the damage ledger commits the blow before its presenter reads it for the card
			try {
				xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.closeBlow();
			} finally {
				xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.end();
			}
		}
	}

	private boolean attackInBlow( Char enemy, float dmgMulti, float dmgBonus, float accMulti ) {

		if (enemy == null) return false;
		
		boolean visibleFight = Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[enemy.pos];
		//a fight in sight scatters the surface's birds and hares and the dungeon's small life (pictures only)
		if (visibleFight){
			xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldCritters.noise( pos );
			xyz.gabriwar.warpedpixeldungeon.levels.ambience.DungeonLife.noise( pos );
		}

		if (enemy.isInvulnerable(getClass())) {

			if (visibleFight) {
				xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.mark( enemy, FloatingText.IMMUNE );

				SpatialSound.play(Assets.Sounds.HIT_PARRY, enemy, 1f, Random.Float(0.96f, 1.05f));
			} else {
				SpatialSound.playUnseen(Assets.Sounds.HIT_PARRY, enemy.pos, 1f, unseenPitch(0.96f, 1.05f));
			}

			return false;

		} else if (hit( this, enemy, accMulti, false )) {

			if (this == Dungeon.hero && Dungeon.debugOneHitKill){
				enemy.damage( 1_000_000, this );
				if (!enemy.isAlive()) return true;
			}
			
			int drRaw = enemy.drRoll();
			float drStat = AscensionChallenge.statModifier(enemy);
			float drPierce = xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.drPierce( this, enemy );
			int dr = Math.round(drRaw * drStat * (1f - drPierce));
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armor( enemy, drRaw, drPierce, dr );
			
			if (this instanceof Hero){
				Hero h = (Hero)this;
				if (h.belongings.attackingWeapon() instanceof MissileWeapon
						&& h.subClass == HeroSubClass.SNIPER
						&& !Dungeon.level.adjacent(h.pos, enemy.pos)){
					dr = 0;
					xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armorIgnored( enemy, h.subClass.title() );
				}

				//a gun's ammunition counts the target's armour its own way: none of it, or twice over
				if (h.belongings.attackingWeapon() instanceof xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.gun.Gun.Bullet){
					float counts = ((xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.gun.Gun.Bullet) h.belongings.attackingWeapon()).whatBullet().armorFactor();
					dr = Math.round( dr * counts );
					if (counts == 0f) xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armorIgnored( enemy, h.belongings.attackingWeapon() );
					else xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armor( enemy, drRaw, drPierce, dr );
				}

				//a bow's penetrating shot, from any distance but arm's length
				if (h.belongings.attackingWeapon() instanceof xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.bow.BowWeapon.Arrow
						&& h.buff(xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.bow.BowWeapon.PenetrationShotBuff.class) != null
						&& !Dungeon.level.adjacent(h.pos, enemy.pos)){
					dr = 0;
					xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armorIgnored( enemy, h.belongings.attackingWeapon() );
				}

				if (h.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null){
					dr = 0;
					xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armorIgnored( enemy, h.buff(MonkEnergy.class) );
				}

				//skill tree: Precision-style gaps in the target's guard
				if (h.heroSkills != null && h.heroSkills.anyIgnoresArmor(enemy)){
					dr = 0;
					xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.armorIgnored( enemy, h.heroSkills.cause );
				}
			}

			//we use a float here briefly so that we don't have to constantly round while
			// potentially applying various multiplier effects
			float dmg;
			Preparation prep = buff(Preparation.class);
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.beginBaseRoll();
			if (prep != null){
				dmg = prep.damageRoll(this);
				if (this == Dungeon.hero && Dungeon.hero.hasTalent(Talent.BOUNTY_HUNTER)) {
					Buff.affect(Dungeon.hero, Talent.BountyHunterTracker.class, 0.0f);
				}
			} else {
				dmg = damageRoll();
			}
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.endBaseRoll( dmg );

			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.multiplierLabel( this ), dmg, dmgMulti );

			//flat damage bonus is affected by multipliers
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.add( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.bonusLabel( this ), dmg, dmgBonus );

			if (enemy.buff(GuidingLight.Illuminated.class) != null){
				enemy.buff(GuidingLight.Illuminated.class).detach();
				if (this == Dungeon.hero && Dungeon.hero.hasTalent(Talent.SEARING_LIGHT)){
					dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.add( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, Talent.SEARING_LIGHT, dmg, Math.round((1 + 2*Dungeon.hero.pointsInTalent(Talent.SEARING_LIGHT)) * Talent.levelScale(Dungeon.hero)) );
				}
				if (this != Dungeon.hero && Dungeon.hero.subClass == HeroSubClass.PRIEST){
					enemy.damage(5+Dungeon.hero.lvl, GuidingLight.INSTANCE);
				}
			}

			Berserk berserk = buff(Berserk.class);
			if (berserk != null) dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.MUL, berserk, dmg, berserk.damageFactor(dmg) );

			if (buff( Fury.class ) != null) {
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff( Fury.class ), dmg, 1.5f );
			}

			if (buff( PowerOfMany.PowerBuff.class) != null){
				if (buff( BeamingRay.BeamingRayBoost.class) != null
					&& buff( BeamingRay.BeamingRayBoost.class).object == enemy.id()){
					dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff( BeamingRay.BeamingRayBoost.class ), dmg, 1.3f + 0.05f*Dungeon.hero.pointsInTalent(Talent.BEAMING_RAY) );
				} else {
					dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff( PowerOfMany.PowerBuff.class ), dmg, 1.25f );
				}
			}

			for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff, dmg, buff.meleeDamageFactor() );
			}

			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.WORLD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.POWER, dmg, AscensionChallenge.statModifier(this) );

			// Undead mobs deal more damage at night, and demons with them under a solar eclipse
			if (properties().contains(Property.UNDEAD) || (properties().contains(Property.DEMONIC)
					&& xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager.isSolarEclipse())) {
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.WORLD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.UNDEAD_NIGHT, dmg, DayNightCycle.undeadDamageMultiplier() );
			}

			// Season and weekday damage modifiers
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.WORLD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.SEASON, dmg, GameCalendar.seasonDamageMultiplier() );
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.WORLD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.WEEKDAY, dmg, GameCalendar.weekdayDamageMultiplier() );

			//the blood moon's fury: a hero under it hits demons harder
			if (this instanceof Hero && buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.BloodMoonBuff.class) != null
					&& enemy.properties().contains(Property.DEMONIC)){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.WORLD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.BLOOD_MOON, dmg, xyz.gabriwar.warpedpixeldungeon.actors.buffs.BloodMoonBuff.DEMONIC_DMG_MULT );
			}

			//friendly endure
			Endure.EndureTracker endure = buff(Endure.EndureTracker.class);
			if (endure != null) dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.MUL, endure, dmg, endure.damageFactor(dmg) );

			//enemy endure
			endure = enemy.buff(Endure.EndureTracker.class);
			if (endure != null){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.MUL, endure, dmg, endure.adjustDamageTaken(dmg) );
			}

			if (enemy.buff(ScrollOfChallenge.ChallengeArena.class) != null){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, enemy.buff(ScrollOfChallenge.ChallengeArena.class), dmg, 0.67f );
			}

			if (Dungeon.hero.alignment == enemy.alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(enemy.pos, Dungeon.hero.pos) <= 2 || enemy.buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, Dungeon.hero.buff(AuraOfProtection.AuraBuff.class), dmg, 0.9f - 0.1f*Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION) );
			}

			if (enemy.buff(MonkEnergy.MonkAbility.Meditate.MeditateTracker.class) != null
				&& enemy.buff(MonkEnergy.MonkAbility.Meditate.MeditateTracker.class).resisting){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, enemy.buff(MonkEnergy.MonkAbility.Meditate.MeditateTracker.class), dmg, 0.2f );
			}

			if ( buff(Weakness.class) != null ){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff(Weakness.class), dmg, 0.67f );
			}
			xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Demoralize.Demoralized demoralized =
					buff(xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Demoralize.Demoralized.class);
			if (demoralized != null) dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, demoralized, dmg, demoralized.factor );
			//a Lash's disarm: the first blow that lands after it is half a blow, and spends it
			xyz.gabriwar.warpedpixeldungeon.actors.buffs.Disarmed disarmed =
					buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Disarmed.class);
			if (disarmed != null){
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, disarmed, dmg, 0.5f );
				disarmed.detach();
				//the struck one's card shows the cause beside the halved number
				xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.chip( enemy, -(xyz.gabriwar.warpedpixeldungeon.ui.BuffIndicator.DISARMED + 1), 0 );
			}

			if ( buff(Feelers.class) != null ) dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff(Feelers.class), dmg, 2f );
			if ( buff(Wither.class) != null )  dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, buff(Wither.class), dmg, 0.5f );

			int rounded = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.round( enemy, dmg );
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.push( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.AUTO, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.DEFENSE.of( enemy ) );
			int effectiveDamage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.pop( enemy.defenseProc( this, rounded ) );
			//the defender's reaction (riposte, thorns, a glyph) killed the attacker: its blow never lands
			if (!isAlive()) return true;
			//do not trigger on-hit logic if defenseProc returned a negative value
			if (effectiveDamage >= 0) {
				effectiveDamage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.ARMOR, effectiveDamage, Math.max(effectiveDamage - dr, 0) );

				if (enemy.buff(Viscosity.ViscosityTracker.class) != null) {
					effectiveDamage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, new Viscosity(), effectiveDamage,
							enemy.buff(Viscosity.ViscosityTracker.class).deferDamage(effectiveDamage) );
					enemy.buff(Viscosity.ViscosityTracker.class).detach();
				}

				//vulnerable specifically applies after armor reductions
				if (enemy.buff(Vulnerable.class) != null) {
					int unhurt = effectiveDamage;
					effectiveDamage *= 1.33f;
					xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, enemy.buff(Vulnerable.class), unhurt, 1.33f, effectiveDamage );
				}

				xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.push( enemy, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.AUTO, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.ATTACK_EFFECT.of( this ) );
				effectiveDamage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.pop( attackProc(enemy, effectiveDamage) );
			}
			if (visibleFight) {
				if (effectiveDamage > 0 || !enemy.blockSound(Random.Float(0.96f, 1.05f))) {
					hitSound(Random.Float(0.87f, 1.15f), enemy);
				}
			} else {
				//out of sight but in earshot: the blow, as far off and through what stands between as it is
				SpatialSound.playUnseen(effectiveDamage > 0 ? Assets.Sounds.HIT : Assets.Sounds.HIT_PARRY,
						enemy.pos, 1f, unseenPitch(0.87f, 1.15f));
			}

			// If the enemy is already dead, interrupt the attack.
			// This matters as defence procs can sometimes inflict self-damage, such as armor glyphs.
			if (!enemy.isAlive()){
				if (visibleFight) xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantFx.blowEnded( this, enemy );
				return true;
			}

			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.expectMain( enemy, effectiveDamage );
			enemy.damage( effectiveDamage, this );

			if (buff(FireImbue.class) != null)  buff(FireImbue.class).proc(enemy);
			if (buff(WarmthBuff.class) != null) buff(WarmthBuff.class).proc(enemy);
			if (buff(StormCharge.class) != null) buff(StormCharge.class).proc(enemy);
			if (buff(FrostImbue.class) != null) buff(FrostImbue.class).proc(enemy);
			if (buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.EarthImbue.class) != null) buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.EarthImbue.class).proc(enemy);
			if (buff(SoulFire.class) != null)   buff(SoulFire.class).proc(enemy);

			if (enemy.isAlive() && enemy.alignment != alignment && prep != null && prep.canKO(enemy)){
				xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.execute( enemy, prep, enemy.HP );
				enemy.HP = 0;
				for (Buff b : enemy.buffs(Brute.BruteRage.class)){
					b.detach();
				}
				if (!enemy.isAlive()) {
					enemy.die(this);
				} else {
					//helps with triggering any on-damage effects that need to activate
					enemy.damage(-1, this);
					DeathMark.processFearTheReaper(enemy);
				}
				if (enemy.sprite != null) xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.chip( enemy, FloatingText.EXECUTE, 0 );
			}

			Talent.CombinedLethalityAbilityTracker combinedLethality = buff(Talent.CombinedLethalityAbilityTracker.class);
			if (combinedLethality != null && this instanceof Hero && ((Hero) this).belongings.attackingWeapon() instanceof MeleeWeapon && combinedLethality.weapon != ((Hero) this).belongings.attackingWeapon()){
				if ( enemy.isAlive() && enemy.alignment != alignment && !Char.hasProp(enemy, Property.BOSS)
						&& !Char.hasProp(enemy, Property.MINIBOSS) &&
						(enemy.HP/(float)enemy.HT) <= 0.4f*((Hero)this).pointsInTalent(Talent.COMBINED_LETHALITY)/3f) {
					xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.execute( enemy, Talent.COMBINED_LETHALITY, enemy.HP );
					enemy.HP = 0;
					for (Buff b : enemy.buffs(Brute.BruteRage.class)){
						b.detach();
					}
					if (!enemy.isAlive()) {
						enemy.die(this);
					} else {
						//helps with triggering any on-damage effects that need to activate
						enemy.damage(-1, this);
						DeathMark.processFearTheReaper(enemy);
					}
					if (enemy.sprite != null) xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.chip( enemy, FloatingText.EXECUTE, 0 );
				}
				combinedLethality.detach();
			}

			if (enemy.sprite != null && sprite != null) {
				enemy.sprite.bloodBurstA(sprite.center(), effectiveDamage);
				enemy.sprite.flash();
				//the blow as the eye takes it: its star, what the weapon leaves, a recoil (pictures
				//only, made on the render thread, drawing nothing of the game's Random)
				if (visibleFight && sprite != null) {
					xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantFx.swing( this, enemy, true );
					enemy.sprite.hitFx( sprite.x + sprite.width() / 2f, sprite.y + sprite.height() / 2f, effectiveDamage,
							xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.HitFx.styleOf( this ),
							this == Dungeon.hero || enemy == Dungeon.hero );
				}
			}

			if (!enemy.isAlive() && visibleFight) {
				if (enemy == Dungeon.hero) {
					
					if (this == Dungeon.hero) {
						return true;
					}

					if (this instanceof WandOfLivingEarth.EarthGuardian
							|| this instanceof MirrorImage || this instanceof PrismaticImage){
						Badges.validateDeathFromFriendlyMagic();
					}
					Dungeon.fail( this );
					GLog.n( Messages.capitalize(Messages.get(Char.class, "kill", name())) );
					
				} else if (this == Dungeon.hero) {
					GLog.i( Messages.capitalize(Messages.get(Char.class, "defeat", enemy.name())) );
				}
			}
			
			return true;
			
		} else if (!Char.hasProp(enemy, Property.OBJECT)) {

			//light armor: a dodge builds toward the next one
			if (enemy instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero){
				xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.heroDodged( (xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) enemy );
			}
			//the hero's own swing missed: the ramps that reward landing blows lose it
			if (this instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero){
				xyz.gabriwar.warpedpixeldungeon.items.rarity.GearPerk.heroMissed( (xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) this );
			}

			if (enemy.sprite != null){
				//the miss's card: the defence's icon (its verb called for what it does: a parry spent,
				//a guard taken, a dodge counted) and the reason it missed
				String verb = enemy.defenseVerb();
				xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.miss( enemy,
						xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.missCell( enemy, verb ), hitMissIcon );
				hitMissIcon = -1;
				//the swing whooshing past (pictures only, as a blow's)
				if (visibleFight && sprite != null) {
					enemy.sprite.dodgeFx( sprite.x + sprite.width() / 2f, sprite.y + sprite.height() / 2f );
					xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.EnchantFx.swing( this, enemy, false );
					if (enemy.glyphLevel( xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Afterimage.class ) >= 0) xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ShadowRows.afterimageDodge( enemy, this );
				}
			}
			if (visibleFight) {
				//TODO enemy.defenseSound? currently miss plays for monks/crab even when they parry
				SpatialSound.play(Assets.Sounds.MISS, enemy);
			} else {
				SpatialSound.playUnseen(Assets.Sounds.MISS, enemy.pos, 1f, 1f);
			}

			//skill tree: answers to a swing that missed the hero (deferred until this attack is over)
			if (enemy == Dungeon.hero && alignment != enemy.alignment){
				xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.heroMissedBy(this);
			}
			if (this == Dungeon.hero && Dungeon.hero.heroSkills != null){
				Dungeon.hero.heroSkills.onHeroAttackMiss(enemy, false);
			}
			
			return false;
			
		} else {
			return false;
		}

	}

	public static int INFINITE_ACCURACY = 1_000_000;
	public static int INFINITE_EVASION = 1_000_000;

	final public static boolean hit( Char attacker, Char defender, boolean magic ) {
		return hit(attacker, defender, magic ? 2f : 1f, magic);
	}

	public static boolean hit( Char attacker, Char defender, float accMulti, boolean magic ) {
		if (attacker.buff(SpaceTimePowers.class) != null){
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.sureRoll( attacker, defender );
			return true;
		}
		if (attacker == Dungeon.hero && Dungeon.debugOneHitKill) return true;

		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.beginRoll( attacker, defender );
		float acuStat = attacker.attackSkill( defender );
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.accRead( acuStat );
		float defStat = defender.defenseSkill( attacker );
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.defRead( defStat );

		//under the blood moon enemies aim truer at the hero
		if (defender instanceof Hero && attacker.alignment == Alignment.ENEMY
				&& defender.buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.BloodMoonBuff.class) != null){
			acuStat = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.BLOOD_MOON, acuStat, xyz.gabriwar.warpedpixeldungeon.actors.buffs.BloodMoonBuff.ENEMY_ACC_MULT );
		}

		//the cold stiffens whoever is caught in it: they dodge a third less
		if (defender.buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hypothermia.class) != null){
			defStat = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, defender.buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hypothermia.class), defStat, xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hypothermia.EVASION_FACTOR );
		}

		if (defender instanceof Hero && ((Hero) defender).damageInterrupt){
			((Hero) defender).interrupt();
		}

		//invisible chars always hit (for the hero this is surprise attacking)
		if (attacker.invisible > 0 && attacker.canSurpriseAttack()){
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollStep( true, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.SURPRISE, acuStat, INFINITE_ACCURACY );
			acuStat = INFINITE_ACCURACY;
		}

		if (defender.buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class) != null){
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollStep( false, defender.buff(MonkEnergy.MonkAbility.Focus.FocusBuff.class), defStat, INFINITE_EVASION );
			defStat = INFINITE_EVASION;
		}

		//if accuracy or evasion are large enough, treat them as infinite.
		//note that infinite evasion beats infinite accuracy
		if (defStat >= INFINITE_EVASION){
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuStat, defender, INFINITE_EVASION);
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.roll( attacker, defender, acuStat, defStat, 0f, 0f, false, hitMissIcon );
			return false;
		} else if (acuStat >= INFINITE_ACCURACY){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, INFINITE_ACCURACY, defender, defStat);
			xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.reason( attacker, defender, hitMissIcon );
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.roll( attacker, defender, acuStat, defStat, 0f, 0f, true, hitMissIcon );
			return true;
		}

		float acuRoll = Random.Float( acuStat );
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollBase( true, acuRoll );
		if (attacker.buff(Bless.class) != null)       acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, attacker.buff(Bless.class), acuRoll, 1.25f );
		if (attacker.buff(  Hex.class) != null)       acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, attacker.buff(Hex.class), acuRoll, 0.8f );
		if (attacker.buff( Daze.class) != null)       acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, attacker.buff(Daze.class), acuRoll, 0.5f );
		if (attacker.buff(MarkOfTheNut.class) != null) acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, attacker.buff(MarkOfTheNut.class), acuRoll, 2f );
		for (ChampionEnemy buff : attacker.buffs(ChampionEnemy.class)){
			acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, buff, acuRoll, buff.evasionAndAccuracyFactor() );
		}
		acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.POWER, acuRoll, AscensionChallenge.skillModifier(attacker) );
		if (Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.BLESS)
				&& attacker.alignment == Alignment.ALLY){
			// + 3%/5%
			acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, Talent.BLESS, acuRoll, 1.01f + 0.02f*Dungeon.hero.pointsInTalent(Talent.BLESS) );
		}
		acuRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( true, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.AIM, acuRoll, accMulti );

		float defRoll = Random.Float( defStat );
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollBase( false, defRoll );
		if (defender.buff(Bless.class) != null) defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, defender.buff(Bless.class), defRoll, 1.25f );
		if (defender.buff(  Hex.class) != null) defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, defender.buff(Hex.class), defRoll, 0.8f );
		if (defender.buff( Daze.class) != null) defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, defender.buff(Daze.class), defRoll, 0.5f );
		for (ChampionEnemy buff : defender.buffs(ChampionEnemy.class)){
			defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, buff, defRoll, buff.evasionAndAccuracyFactor() );
		}
		defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.POWER, defRoll, AscensionChallenge.skillModifier(defender) );
		if (Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.BLESS)
				&& defender.alignment == Alignment.ALLY){
			// + 3%/5%
			defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, Talent.BLESS, defRoll, 1.01f + 0.02f*Dungeon.hero.pointsInTalent(Talent.BLESS) );
		}
		defRoll = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMul( false, FerretTuft.class, defRoll, FerretTuft.evasionMultiplier() );

		if (acuRoll >= defRoll){
			hitMissIcon = FloatingText.getHitReasonIcon(attacker, acuRoll, defender, defRoll);
			xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.reason( attacker, defender, hitMissIcon );
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.roll( attacker, defender, acuStat, defStat, acuRoll, defRoll, true, hitMissIcon );
			return true;
		} else {
			hitMissIcon = FloatingText.getMissReasonIcon(attacker, acuRoll, defender, defRoll);
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.roll( attacker, defender, acuStat, defStat, acuRoll, defRoll, false, hitMissIcon );
			return false;
		}
	}

	private static int hitMissIcon = -1;

	public int attackSkill( Char target ) {
		return 0;
	}
	
	public int defenseSkill( Char enemy ) {
		return 0;
	}
	
	public String defenseVerb() {
		return Messages.get(this, "def_verb");
	}
	
	public int drRoll() {
		int dr = 0;

		dr += Random.NormalIntRange( 0 , Barkskin.currentLevel(this) );

		// Weekday defense bonus (hero only)
		if (this == Dungeon.hero) {
			dr = Math.round(dr * GameCalendar.weekdayDefenseMultiplier());
		}

		return dr;
	}
	
	public int damageRoll() {
		return 1;
	}
	
	//TODO it would be nice to have a pre-armor and post-armor proc.
	// atm attack is always post-armor and defence is already pre-armor
	
	public int attackProc( Char enemy, int damage ) {
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			buff.onAttackProc( enemy );
		}
		return damage;
	}
	
	public int defenseProc( Char enemy, int damage ) {

		Earthroot.Armor armor = buff( Earthroot.Armor.class );
		if (armor != null) {
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, armor, damage, armor.absorb( damage ) );
		}

		ShieldOfLight.ShieldOfLightTracker shield = buff( ShieldOfLight.ShieldOfLightTracker.class);
		if (shield != null && shield.object == enemy.id()){
			int min = ShieldOfLight.minBlock();
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, shield, damage, damage - Random.NormalIntRange(min, 2*min) );
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.SET, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.NO_NEGATIVE, damage, Math.max(damage, 0) );
		} else if (this == Dungeon.hero
				&& Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.SHIELD_OF_LIGHT)
				&& TargetHealthIndicator.instance.target() == enemy){
			//33/50%
			if (Random.Int(6) < 1+Dungeon.hero.pointsInTalent(Talent.SHIELD_OF_LIGHT)){
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, Talent.SHIELD_OF_LIGHT, damage, damage - (1 + Dungeon.hero.lvl/10) );
			}
		}

		// hero and pris images skip this as they already benefit from hero's armor glyph proc
		if (!(this instanceof Hero || this instanceof PrismaticImage)) {
			if (Dungeon.hero.alignment == alignment && Dungeon.hero.belongings.armor() != null
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.push( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.AUTO, Dungeon.hero.belongings.armor() );
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.pop( Dungeon.hero.belongings.armor().proc( enemy, this, damage ) );
			}
		}

		return damage;
	}

	//Returns the level a glyph is at for a char, or -1 if they are not benefitting from that glyph
	//This function is needed as (unlike enchantments) many glyphs trigger in a variety of cases
	public int glyphLevel(Class<? extends Armor.Glyph> cls){
		if (Dungeon.hero != null && Dungeon.level != null
				&& this != Dungeon.hero && Dungeon.hero.alignment == alignment
				&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
				&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
			return Dungeon.hero.glyphLevel(cls);
		} else {
			return -1;
		}
	}
	
	//the empowerment power() of a matching glyph, for scaling glyph effects
	//computed outside of proc(). mirrors glyphLevel's resolution chain
	public float glyphPower(Class<? extends Armor.Glyph> cls){
		if (Dungeon.hero != null && Dungeon.level != null
				&& this != Dungeon.hero && Dungeon.hero.alignment == alignment
				&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
				&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
			return Dungeon.hero.glyphPower(cls);
		} else {
			return 1f;
		}
	}

	public float speed() {
		float speed = baseSpeed;
		if ( buff( Cripple.class ) != null )     speed /= 2f;
		if ( buff( MarkOfTheNut.class ) != null) speed /= 2f;
		if ( buff( Stamina.class ) != null) speed *= 1.5f;
		if ( buff( Adrenaline.class ) != null) speed *= 2f;
		if ( buff( Haste.class ) != null) speed *= 3f;
		if ( buff( HuntersFocus.class ) != null) speed *= HuntersFocus.SPEED_MULT;
		if ( buff( SugarRush.class ) != null) speed *= 6f;
		if ( buff( ParasiticSymbiosis.class ) != null) speed *= 2f;
		if ( buff( Dehydrated.class ) != null) speed /= 2f;
		if ( buff( ParasiticInfection.class ) != null) speed /= 2f;
		if ( buff( Sprouting.class ) != null) speed /= 2f;
		if ( buff( Stunned.class ) != null) speed /= 8f;
		if ( buff( Honeyed.class ) != null) speed /= 6f;
		if ( buff( Dread.class ) != null) speed *= 2f;

		speed *= Swiftness.speedBoost(this, glyphLevel(Swiftness.class));
		speed *= Flow.speedBoost(this, glyphLevel(Flow.class));
		speed *= Bulk.speedBoost(this, glyphLevel(Bulk.class));

		return speed;
	}

	//currently only used by invisible chars, or by the hero
	public boolean canSurpriseAttack(){
		return true;
	}
	
	//used so that buffs(Shieldbuff.class) isn't called every time unnecessarily
	private int cachedShield = 0;
	public boolean needsShieldUpdate = true;
	
	public int shielding(){
		if (!needsShieldUpdate){
			return cachedShield;
		}
		
		cachedShield = 0;
		for (ShieldBuff s : buffs(ShieldBuff.class)){
			cachedShield += s.shielding();
		}
		needsShieldUpdate = false;
		return cachedShield;
	}

	//just as above, used to avoid excess calls to buffs()
	protected int cachedIncomingDOT = 0;
	public boolean needsIncomingDOTUpdate = true;

	public int incomingDOT(){
		if (!needsIncomingDOTUpdate){
			return cachedIncomingDOT;
		}

		cachedIncomingDOT = 0;
		for (Buff b : buffs()){
			if (b instanceof Buff.DOTbuff){
				cachedIncomingDOT += Math.round(resist(b.getClass()) * ((Buff.DOTbuff) b).totalIncomingDMG());
			}
		}
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			cachedIncomingDOT = (int) Math.ceil(cachedIncomingDOT * buff.damageTakenFactor());
		}

		needsIncomingDOTUpdate = false;
		return cachedIncomingDOT;
	}
	
	public void damage( int dmg, Object src ) {
		//the damage ledger keeps every rule this damage meets (Hero.damage opens it first for the hero)
		boolean opened = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.enterDamage( this, dmg, src );
		try {
			damageInLedger( dmg, src );
		} finally {
			if (opened) xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.exitDamage( this );
		}
	}

	private void damageInLedger( int dmg, Object src ) {
		
		if (!isAlive() || dmg < 0) {
			return;
		}

		if(isInvulnerable(src.getClass())){
			xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.mark( this, FloatingText.IMMUNE );
			return;
		}

		if (buff(RoseBarrier.class) != null || buff(Cocoshield.class) != null) {
			//immune, and the barrier that made it so beside it
			xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.mark( this, FloatingText.IMMUNE );
			xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.buffIcon( this,
					buff(RoseBarrier.class) != null ? buff(RoseBarrier.class) : buff(Cocoshield.class) );
			return;
		}

		if (!(src instanceof LifeLink || src instanceof Hunger) && buff(LifeLink.class) != null){
			HashSet<LifeLink> links = buffs(LifeLink.class);
			for (LifeLink link : links.toArray(new LifeLink[0])){
				if (Actor.findById(link.object) == null){
					links.remove(link);
					link.detach();
				}
			}
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, buff(LifeLink.class), dmg, 1f / (links.size()+1), (int)Math.ceil(dmg / (float)(links.size()+1)) );
			for (LifeLink link : links){
				Char ch = (Char)Actor.findById(link.object);
				if (ch != null) {
					ch.damage(dmg, link);
					if (!ch.isAlive()) {
						link.detach();
						if (ch == Dungeon.hero){
							Badges.validateDeathFromFriendlyMagic();
							Dungeon.fail(src);
							GLog.n( Messages.get(LifeLink.class, "ondeath") );
						}
					}
				}
			}
		}

		//soaked through: cold bites deeper and shocks run through you
		xyz.gabriwar.warpedpixeldungeon.actors.buffs.Drenched wet = buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Drenched.class);
		if (wet != null){
			if (Property.ICY.resistances().contains(src.getClass())){
				float cold = wet.coldVulnerability();
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, wet, dmg, cold, Math.round(dmg * cold) );
			} else if (Property.ELECTRIC.resistances().contains(src.getClass())){
				float shock = wet.electricVulnerability();
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, wet, dmg, shock, Math.round(dmg * shock) );
			}
		}

		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.push( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.AUTO, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.SKILL_MARKS );
		dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.pop( xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.beforeDamage(this, dmg, src) );

		//IronSkin (Overgrown): the hardened skin caps each incoming hit at 1
		//damage (distinct from RoseBarrier's full invulnerability above).
		if (dmg > 1 && buff(IronSkin.class) != null && !isImmune(IronSkin.class)) {
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.SET, buff(IronSkin.class), dmg, 1 );
		}

		//Shield (PotionOfArmor): soaks a fraction of each hit for a limited number
		//of hits. Its detach() decrements the hit counter and only removes the buff
		//once spent. Nothing used to call it, so the potion did nothing at all.
		Shield potionShield = buff(Shield.class);
		if (potionShield != null && dmg > 0) {
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, potionShield, dmg, 1f - Shield.LEVEL, Math.round(dmg * (1f - Shield.LEVEL)) );
			potionShield.detach();
		}

		//temporarily assign to a float to avoid rounding a bunch
		float damage = dmg;

		//if dmg is from a character we already reduced it in Char.attack
		if (!(src instanceof Char)) {
			if (Dungeon.hero.alignment == alignment
					&& Dungeon.hero.buff(AuraOfProtection.AuraBuff.class) != null
					&& (Dungeon.level.distance(pos, Dungeon.hero.pos) <= 2 || buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null)) {
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, Dungeon.hero.buff(AuraOfProtection.AuraBuff.class), damage, 0.9f - 0.1f*Dungeon.hero.pointsInTalent(Talent.AURA_OF_PROTECTION) );
			}
		}

		if (buff(PowerOfMany.PowerBuff.class) != null){
			if (buff(LifeLinkSpell.LifeLinkSpellBuff.class) != null){
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, buff(LifeLinkSpell.LifeLinkSpellBuff.class), damage, 0.70f - 0.05f*Dungeon.hero.pointsInTalent(Talent.LIFE_LINK) );
			} else {
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, buff(PowerOfMany.PowerBuff.class), damage, 0.75f );
			}
		}

		Terror t = buff(Terror.class);
		if (t != null){
			t.recover();
		}
		Dread d = buff(Dread.class);
		if (d != null){
			d.recover();
		}
		Charm c = buff(Charm.class);
		if (c != null){
			c.recover(src);
		}
		if (this.buff(Frost.class) != null){
			Buff.detach( this, Frost.class );
		}
		if (this.buff(MagicalSleep.class) != null){
			Buff.detach(this, MagicalSleep.class);
		}
		if (this.buff(Doom.class) != null && !isImmune(Doom.class)){
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, this.buff(Doom.class), damage, 1.67f );
		}
		//flat skill damage grows with the hero's own damage (weapon-based skills already do)
		if (this != Dungeon.hero && xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.levelScaledSource(src)){
			float power = xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.heroPower();
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ATTACKER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.HERO_POWER, damage, power, Math.round( damage * power ) );
		}
		//Vulnerable is applied in Char.attack for weapon blows; hero skills dealing damage directly get it here
		if (this.buff(Vulnerable.class) != null && xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.heroSkillSource(src)){
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, this.buff(Vulnerable.class), damage, 1.33f );
		}
		if (alignment != Alignment.ALLY && this.buff(DeathMark.DeathMarkTracker.class) != null){
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, this.buff(DeathMark.DeathMarkTracker.class), damage, 1.25f );
		}

		if (this.buff(BeetleInfected.class) != null) damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.add( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, this.buff(BeetleInfected.class), damage, 2 );

		//two separate things can convert dmg to bleed, we handle that here
		//we do this before modifiers are applied back to dmg as we don't want to stack them twice (from this and bleed)
		float bleedAmt = 0;
		Class bleedSrc = null;
		boolean vorpalEcho = false;
		if (src instanceof Char && ((Char) src).buff(Sickle.HarvestBleedTracker.class) != null){
			if (!isImmune(Bleeding.class)){
				bleedAmt = dmg;
				bleedSrc = Sickle.HarvestBleedTracker.class;
			}
			((Char) src).buff(Sickle.HarvestBleedTracker.class).detach();
		} else if (src instanceof Char && ((Char) src).buff(Vorpal.VorpalTracker.class) != null){
			if (!isImmune(Bleeding.class)){
				bleedAmt = ((Char) src).buff(Vorpal.VorpalTracker.class).powerMulti*(2+dmg/2f);
				bleedSrc = Vorpal.class;
				vorpalEcho = ((Char) src).buff(Vorpal.VorpalTracker.class).echo;
			}
			((Char) src).buff(Vorpal.VorpalTracker.class).detach();
		}

		Class<?> srcClass = src.getClass();
		if (isImmune( srcClass )) {
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.SET, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.IMMUNE, damage, 0f );
		} else {
			damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mul( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.RESIST, damage, resist( srcClass ) );
		}

		dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.round( this, damage );

		//we ceil these specifically to favor the player vs. champ dmg reduction
		// most important vs. giant champions in the earlygame
		for (ChampionEnemy buff : buffs(ChampionEnemy.class)){
			float taken = buff.damageTakenFactor();
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.mulRound( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, buff, dmg, taken, (int) Math.ceil(dmg * taken) );
		}
		
		//TODO improve this when I have proper damage source logic
		if (AntiMagic.RESISTS.contains(src.getClass())){
			int unwarded = dmg;
			dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.MAGIC_ARMOR, dmg, dmg - AntiMagic.drRoll(this, glyphLevel(AntiMagic.class)) - magicGuard() );
			if (unwarded > 0 && dmg < unwarded) ElementRows.antiMagic(this, src, unwarded, unwarded - dmg);
			if (buff(ArcaneArmor.class) != null) {
				dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, buff(ArcaneArmor.class), dmg, dmg - Random.NormalIntRange(0, buff(ArcaneArmor.class).level()) );
			}
			if (dmg < 0) dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.SET, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.NO_NEGATIVE, dmg, 0 );
		}
		
		if (buff( Paralysis.class ) != null) {
			buff( Paralysis.class ).processDamage(dmg);
		}

		BrokenSeal.WarriorShield shield = buff(BrokenSeal.WarriorShield.class);
		if (!(src instanceof Hunger)
				&& dmg > 0
				//either HP is already half or below (ignoring shield)
				// or the hit will reduce it to half or below
				&& (HP <= HT/2 || HP + shielding() - dmg <= HT/2)
				&& shield != null && !shield.coolingDown()){
			sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(buff(BrokenSeal.WarriorShield.class).maxShield()), FloatingText.SHIELDING);
			shield.activate();
		}

		//cancel bleed if the vorpal hit is going to kill
		if (bleedSrc == Vorpal.class && dmg > (shielding() + HP)){
			bleedAmt = 0;
		}

		if (bleedAmt > 0){
			Bleeding b = buff(Bleeding.class);
			if (b == null){
				b = new Bleeding();
			}
			b.announced = false;
			b.attachTo(this);
			b.set(bleedAmt, bleedSrc);
			//a char with no sprite (3 reports, a bleeding arrow at depth 11) still bleeds, unseen
			if (sprite != null){
				sprite.showStatusWithIcon(CharSprite.WARNING, Integer.toString(dmg), FloatingText.BLEEDING);
				Splash.at( sprite.center(), -PointF.PI / 2, PointF.PI / 6, sprite.blood(), 10 );
			}
			if (bleedSrc == Vorpal.class) xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ShadowRows.vorpalBleed( (Char) src, this, bleedAmt, vorpalEcho );
			xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.outcome( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.HitRecord.BLEED, bleedAmt );
			return;
		}

		int shielded = dmg;
		dmg = ShieldBuff.processDamage(this, dmg, src);
		shielded -= dmg;
		//Last Rites-style saves: the promised health survives every multiplier applied after the skill ran
		if (this instanceof Hero) dmg = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.to( this, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.DEFENDER, xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.SET, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.HEALTH_HOLD, dmg + shielded, ((Hero)this).applyHealthHold(dmg) + shielded ) - shielded;
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.landed( this, dmg, shielded );
        int linkedHealthLoss=Math.min(Math.max(0,HP),Math.max(0,dmg));
		HP -= dmg;
        boolean aliveBeforeLink = isAlive();
        xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.shareLinkedDamage(this,linkedHealthLoss,src);
        // A focused echo can finish this target inside its nested damage call.
        // That call already handled death and loot; never run them a second time.
        // This hit's own number still shows (the nested call showed only the echo's).
        if (aliveBeforeLink && !isAlive()) {
            showDamage(src, dmg + shielded);
            return;
        }

		if (HP > 0 && src instanceof Char && ((Char) src).buff(Grim.GrimTracker.class) != null){

			float finalChance = ((Char) src).buff(Grim.GrimTracker.class).maxChance;
			finalChance *= (float)Math.pow( ((HT - HP) / (float)HT), 2);

			if (Random.Float() < finalChance) {
				int extraDmg = Math.round(HP*resist(Grim.class));
				dmg += extraDmg;
				HP -= extraDmg;
				xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.grim( this, extraDmg );

				sprite.emitter().burst( ShadowParticle.UP, 5 );
				xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.rows.ShadowRows.grimExecute( (Char) src, this, ((Char) src).buff(Grim.GrimTracker.class).echo );
				if (!isAlive() && ((Char) src).buff(Grim.GrimTracker.class).qualifiesForBadge){
					Badges.validateGrimWeapon();
				}
			}
		}

		if (src instanceof Char && ((Char) src).buff(Kinetic.KineticTracker.class) != null){
			int dmgToAdd = 0;
			//hitting an ally can spend conserved dmg, but not build it
			if (HP < 0 && alignment != ((Char) src).alignment){
				dmgToAdd = -HP;
				dmgToAdd -= ((Char) src).buff(Kinetic.KineticTracker.class).conservedDamage;
				dmgToAdd = Math.round(dmgToAdd * Weapon.Enchantment.genericProcChanceMultiplier((Char) src));
			}
			if (dmgToAdd > 0){
				Buff.affect((Char) src, Kinetic.ConservedDamage.class).setBonus(dmgToAdd);
				ElementRows.kineticStore(this, (Char) src, dmgToAdd);
			} else if (((Char) src).buff(Kinetic.ConservedDamage.class) != null){
				((Char) src).buff(Kinetic.ConservedDamage.class).detach();
			}
			((Char) src).buff(Kinetic.KineticTracker.class).detach();
		}
		
		showDamage(src, dmg + shielded);

		if (HP < 0) HP = 0;

		if (!isAlive()) {
			die( src );
		} else if (HP == 0 && buff(DeathMark.DeathMarkTracker.class) != null){
			DeathMark.processFearTheReaper(this);
		}
	}

	//the number of a hit: its icon picked from the source (a blow's hit/miss reason on plain physical
	//damage), raised over the sprite
	private void showDamage( Object src, int shown ){
		if (sprite == null) return;

		//defaults to normal damage icon if no other ones apply
		int                                                         icon = FloatingText.PHYS_DMG;
		if (NO_ARMOR_PHYSICAL_SOURCES.contains(src.getClass()))     icon = FloatingText.PHYS_DMG_NO_BLOCK;
		if (AntiMagic.RESISTS.contains(src.getClass()))             icon = FloatingText.MAGIC_DMG;
		if (src instanceof Pickaxe)                                 icon = FloatingText.PICK_DMG;

		//special case for sniper when using ranged attacks
		if (src == Dungeon.hero
				&& Dungeon.hero.subClass == HeroSubClass.SNIPER
				&& !Dungeon.level.adjacent(Dungeon.hero.pos, pos)
				&& Dungeon.hero.belongings.attackingWeapon() instanceof MissileWeapon){
			icon = FloatingText.PHYS_DMG_NO_BLOCK;
		}

		//special case for monk using unarmed abilities
		if (src == Dungeon.hero
				&& Dungeon.hero.buff(MonkEnergy.MonkAbility.UnarmedAbilityTracker.class) != null){
			icon = FloatingText.PHYS_DMG_NO_BLOCK;
		}

		if (src instanceof Hunger)                                  icon = FloatingText.HUNGER;
		if (src instanceof Burning)                                 icon = FloatingText.BURNING;
		if (src instanceof Electricity)                             icon = FloatingText.SHOCKING;
		if (src instanceof Chill || src instanceof Frost)           icon = FloatingText.FROST;
		if (src instanceof GeyserTrap || src instanceof StormCloud) icon = FloatingText.WATER;
		if (src instanceof Bleeding)                                icon = FloatingText.BLEEDING;
		if (src instanceof ToxicGas)                                icon = FloatingText.TOXIC;
		if (src instanceof Corrosion)                               icon = FloatingText.CORROSION;
		if (src instanceof Poison)                                  icon = FloatingText.POISON;
		if (src instanceof Ooze)                                    icon = FloatingText.OOZE;
		if (src instanceof Viscosity.DeferedDamage)                 icon = FloatingText.DEFERRED;
		if (src instanceof Corruption)                              icon = FloatingText.CORRUPTION;
		if (src instanceof AscensionChallenge)                      icon = FloatingText.AMULET;

		if ((icon == FloatingText.PHYS_DMG || icon == FloatingText.PHYS_DMG_NO_BLOCK) && hitMissIcon != -1){
			if (icon == FloatingText.PHYS_DMG_NO_BLOCK) hitMissIcon += 18; //extra row
			icon = hitMissIcon;
		}
		hitMissIcon = -1;

		sprite.showStatusWithIcon(CharSprite.NEGATIVE, Integer.toString(shown), icon);
	}

	//these are misc. sources of physical damage which do not apply armor, they get a different icon
	private static HashSet<Class> NO_ARMOR_PHYSICAL_SOURCES = new HashSet<>();
	{
		NO_ARMOR_PHYSICAL_SOURCES.add(CrystalSpire.SpireSpike.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.Boulder.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollGeomancer.GnollRockFall.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(GnollRockfallTrap.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.KingDamager.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DwarfKing.Summoning.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(LifeLink.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Chasm.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(WandOfBlastWave.Knockback.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(Heap.class); //damage from wraiths attempting to spawn from heaps
		NO_ARMOR_PHYSICAL_SOURCES.add(Necromancer.SummoningBlockDamage.class);
		NO_ARMOR_PHYSICAL_SOURCES.add(DriedRose.GhostHero.NoRoseDamage.class);
	}
	
	public void destroy() {
		HP = 0;
		Actor.remove( this );

		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (ch.buff(Charm.class) != null && ch.buff(Charm.class).object == id()){
				ch.buff(Charm.class).detach();
			}
			if (ch.buff(Dread.class) != null && ch.buff(Dread.class).object == id()){
				ch.buff(Dread.class).detach();
			}
			if (ch.buff(Terror.class) != null && ch.buff(Terror.class).object == id()){
				ch.buff(Terror.class).detach();
			}
			if (ch.buff(SnipersMark.class) != null && ch.buff(SnipersMark.class).object == id()){
				ch.buff(SnipersMark.class).detach();
			}
			if (ch.buff(Talent.FollowupStrikeTracker.class) != null
					&& ch.buff(Talent.FollowupStrikeTracker.class).object == id()){
				ch.buff(Talent.FollowupStrikeTracker.class).detach();
			}
			if (ch.buff(Talent.DeadlyFollowupTracker.class) != null
					&& ch.buff(Talent.DeadlyFollowupTracker.class).object == id()){
				ch.buff(Talent.DeadlyFollowupTracker.class).detach();
			}
		}
	}
	
	public void die( Object src ) {
		//something else is forcing death, so remove death mark to prevent conflicts
		if (buff(DeathMark.DeathMarkTracker.class) != null){
			buff(DeathMark.DeathMarkTracker.class).detachOnDeath();
		}
		destroy();
		//a char can die without a sprite: an overworld creature not yet shown (off the screen,
		//just brought back from where it was parked) killed by another's blow
		if (src != Chasm.class && sprite != null) {
			sprite.die();
			//killed over a pit, fliers included: nothing dead stays in the air, the body drops
			if (Dungeon.level != null && sprite instanceof MobSprite && pos >= 0 && pos < Dungeon.level.length()
					&& Dungeon.level.pit[pos]){
				((MobSprite) sprite).fall();
			}
		}
	}

	//we cache this info to prevent having to call buff(...) in isAlive.
	//This is relevant because we call isAlive during drawing, which has both performance
	//and thread coordination implications
	public boolean deathMarked = false;
	
	public boolean isAlive() {
		return HP > 0 || deathMarked;
	}

	public boolean isActive() {
		return isAlive();
	}

	@Override
	protected void spendConstant(float time) {
		TimekeepersHourglass.timeFreeze freeze = buff(TimekeepersHourglass.timeFreeze.class);
		//the turn's time goes into the freeze or the bubble and the clock stays where it was, on
		//purpose: the freeze watchdog is told, or a long walk in stopped time reads as a spin
		if (freeze != null) {
			xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.clockHeld();
			freeze.processTime(time);
			return;
		}

		Swiftthistle.TimeBubble bubble = buff(Swiftthistle.TimeBubble.class);
		if (bubble != null){
			xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.clockHeld();
			bubble.processTime(time);
			return;
		}

		super.spendConstant(time);
	}

	@Override
	protected void spend( float time ) {

		float timeScale = 1f;
		if (buff( Slow.class ) != null) {
			timeScale *= 0.5f;
			//slowed and chilled do not stack
		} else if (buff( Chill.class ) != null) {
			timeScale *= buff( Chill.class ).speedFactor();
		} else if (buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.FrostBurn.class ) != null) {
			timeScale *= buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.FrostBurn.class ).speedFactor();
		}
		// Hypothermia slows movement
		if (buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hypothermia.class ) != null) {
			timeScale *= buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.Hypothermia.class ).speedFactor();
		}
		if (buff( Speed.class ) != null) {
			timeScale *= 2.0f;
		}
		
		super.spend( time / timeScale );
	}
	
	public synchronized LinkedHashSet<Buff> buffs() {
		return new LinkedHashSet<>(buffs);
	}
	
	@SuppressWarnings("unchecked")
	//returns all buffs assignable from the given buff class
	public synchronized <T extends Buff> HashSet<T> buffs( Class<T> c ) {
		HashSet<T> filtered = new HashSet<>();
		for (Buff b : buffs) {
			if (c.isInstance( b )) {
				filtered.add( (T)b );
			}
		}
		return filtered;
	}

	@SuppressWarnings("unchecked")
	//returns an instance of the specific buff class, if it exists. Not just assignable
	public synchronized  <T extends Buff> T buff( Class<T> c ) {
		for (Buff b : buffs) {
			if (b.getClass() == c) {
				return (T)b;
			}
		}
		return null;
	}

	public synchronized boolean isCharmedBy( Char ch ) {
		int chID = ch.id();
		for (Buff b : buffs) {
			if (b instanceof Charm && ((Charm)b).object == chID) {
				return true;
			}
		}
		return false;
	}

	public synchronized boolean add( Buff buff ) {

		if (buff(PotionOfCleansing.Cleanse.class) != null) { //cleansing buff
			if (buff.type == Buff.buffType.NEGATIVE
					&& !(buff instanceof AllyBuff)
					&& !(buff instanceof LostInventory)){
				return false;
			}
		}

		if (sprite != null && buff(Challenge.SpectatorFreeze.class) != null){
			return false; //can't add buffs while frozen and game is loaded
		}

		//skill tree: a debuff shrugged off as it lands (only while playing, never while a save loads)
		if (sprite != null && this == Dungeon.hero && buff.type == Buff.buffType.NEGATIVE
				&& ((Hero)this).heroSkills != null && ((Hero)this).heroSkills.anyShrugsOffDebuff(buff)){
			return false;
		}

		buffs.add( buff );
		if (Actor.chars().contains(this)) Actor.add( buff );

		//its icon on the card: the open blow's chip, else a late chip; a buff with no icon keeps its word
		if (sprite != null && sprite.alive && buff.announced
				&& !xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.announce( this, buff )
				&& !xyz.gabriwar.warpedpixeldungeon.effects.fx.combat.Blow.lateBuff( this, buff )) {
			switch (buff.type) {
				case POSITIVE:
					sprite.showStatus(CharSprite.POSITIVE, Messages.titleCase(buff.name()));
					break;
				case NEGATIVE:
					sprite.showStatus(CharSprite.WARNING, Messages.titleCase(buff.name()));
					break;
				case NEUTRAL:
				default:
					sprite.showStatus(CharSprite.NEUTRAL, Messages.titleCase(buff.name()));
					break;
			}
		}

		return true;

	}
	
	public synchronized boolean remove( Buff buff ) {
		
		buffs.remove( buff );
		Actor.remove( buff );

		return true;
	}
	
	public synchronized void remove( Class<? extends Buff> buffClass ) {
		for (Buff buff : buffs( buffClass )) {
			remove( buff );
		}
	}
	
	@Override
	protected synchronized void onRemove() {
		for (Buff buff : buffs.toArray(new Buff[buffs.size()])) {
			buff.detach();
		}
	}
	
	public synchronized void updateSpriteState() {
		for (Buff buff:buffs) {
			buff.fx( true );
		}
	}
	
	public float stealth() {
		float stealth = 0;

		stealth += Obfuscation.stealthBoost(this, glyphLevel(Obfuscation.class));

		if (buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.Crouching.class) != null) {
			stealth += xyz.gabriwar.warpedpixeldungeon.actors.buffs.Crouching.STEALTH_BONUS;
		}

		// Night provides stealth bonus to the hero
		if (this == Dungeon.hero) {
			stealth += DayNightCycle.stealthBonus();
			stealth += GameCalendar.weekdayEvasionBonus();
			//skill tree: Rogue's Stealth
			stealth += ((xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) this).heroSkills.allStealth();
		}

		// a HUSHED line on the armor: quieter, and wet boots make no sound (any hero's, a co-op guest's too)
		float hush = this instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero
				? xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.value( ((xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) this).belongings.armor(),
						xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine.HUSHED )
				: 0f;
		stealth += hush;

		// Soaked shoes make squelching sounds — harder to stay hidden
		if (hush <= 0f && buff(SoakedShoes.class) != null) {
			stealth += SoakedShoes.STEALTH_PENALTY;
		}

		return stealth;
	}

	public final void move( int step ) {
		move( step, true );
	}

	//used in various bits of gameplay logic to determine the direction of movement
	protected int previousPos = -1;
	private int movementVersion;
	public int movementVersion(){ return movementVersion; }

	/** Reserve an airborne destination; its terrain and movement reactions resolve on landing. */
	public void beginAnimatedMove(int destination){
		if (Door.closesBehind(Dungeon.level.map[pos])) Door.leave(pos);
		previousPos = -1;
		pos = destination;
		movementVersion++;
		if (sprite != null) sprite.visible = Dungeon.level.heroFOV[pos];
	}

	public void finishAnimatedMove(int from){
		Dungeon.level.occupyCell(this);
		if (isAlive() && Actor.chars().contains(this)){
			xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.onMove(this, from, false);
		}
	}


	//travelling may be false when a character is moving instantaneously, such as via teleportation
	public void move( int step, boolean travelling ) {

		if (travelling && Dungeon.level.adjacent( step, pos ) && (buff( Vertigo.class ) != null || buff( Drunk.class ) != null || buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.Secreting.class ) != null)) {
			int newPos = pos + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			if (!(Dungeon.level.passable[newPos] || Dungeon.level.avoid[newPos])
					|| (properties().contains(Property.LARGE) && !Dungeon.level.openSpace[newPos])
					|| Actor.findChar( newPos ) != null) {
				return; //don't move
			}
			step = newPos;
		}

		if (Door.closesBehind(Dungeon.level.map[pos])) {
			Door.leave( pos );
		}

		if (travelling){
			previousPos = pos;
		} else {
			previousPos = -1;
		}
		int prevPos = pos;
		pos = step;
		movementVersion++;

		if (this != Dungeon.hero) {
			sprite.visible = Dungeon.level.heroFOV[pos];
		}

		Dungeon.level.occupyCell(this );
		xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SkillInteractions.onMove(this, prevPos, travelling);

		if (travelling) {
			// TrailOfFire: leave fire on the previous tile
			if (buff(TrailOfFire.class) != null && !isImmune(TrailOfFire.class)) {
				GameScene.add(Blob.seed(prevPos, 1, Fire.class));
			}
			// Sprouting: leave high grass on the previous tile
			if (buff(Sprouting.class) != null && !isImmune(Sprouting.class)
					&& (Dungeon.level.map[prevPos] == Terrain.GRASS || Dungeon.level.map[prevPos] == Terrain.EMPTY)) {
				Level.set(prevPos, Terrain.HIGH_GRASS);
				GameScene.updateMap(prevPos);
			}
			// HeatAura: dry adjacent water tiles
			if (buff(HeatAura.class) != null) {
				for (int i : PathFinder.NEIGHBOURS9) {
					int cell = pos + i;
					if (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.map[cell] == Terrain.WATER) {
						Level.set(cell, Terrain.EMPTY);
						GameScene.updateMap(cell);
					}
				}
			}
			// IceAura: apply Frost to all chars in field of view
			if (buff(IceAura.class) != null && fieldOfView != null) {
				for (Char ch : chars()) {
					if (ch != this && fieldOfView.length > ch.pos && fieldOfView[ch.pos]) {
						Buff.prolong(ch, Frost.class, Frost.DURATION * Random.Float(1f, 1.5f));
					}
				}
			}
			// SuperBalling: spread Vertigo to all chars in field of view
			if (buff(SuperBalling.class) != null && fieldOfView != null) {
				for (Char ch : chars()) {
					if (ch != this && fieldOfView.length > ch.pos && fieldOfView[ch.pos]) {
						Buff.prolong(ch, Vertigo.class, 3f);
					}
				}
			}
			// PlagueAura: whatever the wearer sees is doomed
			if (buff(xyz.gabriwar.warpedpixeldungeon.actors.buffs.PlagueAura.class) != null && this instanceof Hero) {
				xyz.gabriwar.warpedpixeldungeon.actors.buffs.PlagueAura.spread( (Hero) this );
			}
			// Slippery: chance to fall into adjacent chasm when moving
			if (buff(Slippery.class) != null && this instanceof xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob && isAlive() && !flying
					&& !properties().contains(Property.BOSS) && !properties().contains(Property.MINIBOSS)) {
				for (int i : PathFinder.NEIGHBOURS8) {
					int cell = pos + i;
					if (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.map[cell] == Terrain.CHASM
							&& Actor.findChar(cell) == null && Random.Float() < 0.3f) {
						pos = cell;
						movementVersion++;
						Dungeon.level.occupyCell(this);
						break;
					}
				}
			}
			if (buff(Slippery.class) != null && this instanceof Hero && !flying) {
				for (int i : PathFinder.NEIGHBOURS8) {
					int cell = pos + i;
					if (cell >= 0 && cell < Dungeon.level.length() && Dungeon.level.map[cell] == Terrain.CHASM) {
						if (Random.Float() < 0.3f) {
							Chasm.heroFall(cell);
							break;
						}
					}
				}
			}
		}
	}
	
	public int distance( Char other ) {
		return Dungeon.level.distance( pos, other.pos );
	}

	public boolean[] modifyPassable( boolean[] passable){
		//some chars can pass over terrain that others can't. by default only the hero's allies,
		//through a homestead's barred doors and gates (they open them as they step in)
		xyz.gabriwar.warpedpixeldungeon.homestead.Homestead.allyPassable( this, passable );
		return passable;
	}
	
	public void onMotionComplete() {
		//Does nothing by default
		//The main actor thread already accounts for motion,
		// so calling next() here isn't necessary (see Actor.process)
	}
	
	public void onAttackComplete() {
		next();
	}
	
	public void onOperateComplete() {
		next();
	}
	
	protected final HashSet<Class> resistances = new HashSet<>();
	
	//returns percent effectiveness after resistances
	//TODO currently resistances reduce effectiveness by a static 50%, and do not stack.
	public float resist( Class effect ){
		HashSet<Class> resists = new HashSet<>(resistances);
		for (Property p : properties()){
			resists.addAll(p.resistances());
		}
		for (Buff b : buffs()){
			resists.addAll(b.resistances());
		}
		
		float result = 1f;
		for (Class c : resists){
			if (c.isAssignableFrom(effect)){
				result *= 0.5f;
			}
		}
		return result * RingOfElements.resist(this, effect);
	}
	
	protected final HashSet<Class> immunities = new HashSet<>();
	
	//what an obsidian shield, or a lance and shield held to defend, takes off a magical blow
	private int magicGuard(){
		if (!(this instanceof Hero)) return 0;
		Object held = ((Hero) this).belongings.weapon();
		if (held instanceof xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.ObsidianShield){
			return xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.ObsidianShield.drRoll( ((xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.ObsidianShield) held).buffedLvl() );
		}
		if (held instanceof xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.LanceNShield && !((xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.LanceNShield) held).stance){
			return xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.LanceNShield.drRoll( ((xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.alchemy.LanceNShield) held).buffedLvl() );
		}
		return 0;
	}

	public boolean isImmune(Class effect ){
		HashSet<Class> immunes = new HashSet<>(immunities);
		for (Property p : properties()){
			immunes.addAll(p.immunities());
		}
		for (Buff b : buffs()){
			immunes.addAll(b.immunities());
		}
		if (glyphLevel(Brimstone.class) >= 0){
			immunes.add(Burning.class);
		}
		
		for (Class c : immunes){
			if (c.isAssignableFrom(effect)){
				return true;
			}
		}
		return false;
	}

	//similar to isImmune, but only factors in damage.
	//Is used in AI decision-making
	public boolean isInvulnerable( Class effect ){
		return buff(Challenge.SpectatorFreeze.class) != null || buff(Invulnerability.class) != null;
	}

	protected HashSet<Property> properties = new HashSet<>();

	public HashSet<Property> properties() {
		HashSet<Property> props = new HashSet<>(properties);
		//TODO any more of these and we should make it a property of the buff, like with resistances/immunities
		if (buff(ChampionEnemy.Giant.class) != null) {
			props.add(Property.LARGE);
		}
		return props;
	}

	public enum Property{
		BOSS ( new HashSet<Class>( Arrays.asList(Grim.class, GrimTrap.class, ScrollOfRetribution.class, ScrollOfPsionicBlast.class)),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		MINIBOSS ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class) )),
		BOSS_MINION,
		UNDEAD,
		DEMONIC,
		INORGANIC ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Bleeding.class, ToxicGas.class, Poison.class) )),
		FIERY ( new HashSet<Class>( Arrays.asList(WandOfFireblast.class, Elemental.FireElemental.class)),
				new HashSet<Class>( Arrays.asList(Burning.class, Blazing.class))),
		ICY ( new HashSet<Class>( Arrays.asList(WandOfFrost.class, Elemental.FrostElemental.class)),
				new HashSet<Class>( Arrays.asList(Frost.class, Chill.class))),
		ACIDIC ( new HashSet<Class>( Arrays.asList(Corrosion.class)),
				new HashSet<Class>( Arrays.asList(Ooze.class))),
		ELECTRIC ( new HashSet<Class>( Arrays.asList(WandOfLightning.class, Shocking.class, Potential.class,
										Electricity.class, ShockingDart.class, Elemental.ShockElemental.class )),
				new HashSet<Class>()),
		LARGE,
		PLANT,
		IMMOVABLE ( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(Vertigo.class) )),
		//A character that is functionally an interactable object or piece of scenery
		// (or a mimic that is effectively pretending to be one with the help of a mimic tooth)
		OBJECT,
		//A character that acts in an unchanging manner. immune to AI state debuffs or stuns/slows
		STATIC( new HashSet<Class>(),
				new HashSet<Class>( Arrays.asList(AllyBuff.class, Dread.class, Terror.class, Amok.class, Charm.class, Sleep.class,
									Paralysis.class, Frost.class, Chill.class, Slow.class, Speed.class) ));

		private HashSet<Class> resistances;
		private HashSet<Class> immunities;
		
		Property(){
			this(new HashSet<Class>(), new HashSet<Class>());
		}
		
		Property( HashSet<Class> resistances, HashSet<Class> immunities){
			this.resistances = resistances;
			this.immunities = immunities;
		}
		
		public HashSet<Class> resistances(){
			return new HashSet<>(resistances);
		}
		
		public HashSet<Class> immunities(){
			return new HashSet<>(immunities);
		}

	}

	public static boolean hasProp( Char ch, Property p){
		return (ch != null && ch.properties().contains(p));
	}
	//Re-ARranged PD helper: heal with cap + floating text
	public void heal(int amount) {
		amount = Math.min( amount, this.HT - this.HP );
		if (amount > 0 && this.isAlive()) {
			this.HP += amount;
			this.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
			this.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING);
		}
	}

	public void heal(int amount, boolean shouldAlive) {
		if (shouldAlive) {
			heal(amount);
			return;
		}
		amount = Math.min( amount, this.HT - this.HP );
		if (amount > 0) {
			this.HP += amount;
			this.sprite.emitter().start( Speck.factory( Speck.HEALING ), 0.4f, 1 );
			this.sprite.showStatusWithIcon( CharSprite.POSITIVE, Integer.toString( amount ), FloatingText.HEALING);
		}
	}

}
