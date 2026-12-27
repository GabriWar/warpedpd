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

package xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.MagicImmune;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Momentum;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.PinCushion;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.RevealedArea;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Talent;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.bags.Bag;
import xyz.gabriwar.warpedpixeldungeon.items.bags.MagicalHolster;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.WeaponPerk;
import xyz.gabriwar.warpedpixeldungeon.items.rings.RingOfSharpshooting;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.ParchmentScrap;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.ShardOfOblivion;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.SpiritBow;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.curses.Explosive;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Projecting;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.darts.Dart;
import xyz.gabriwar.warpedpixeldungeon.mechanics.Ballistica;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.CellSelector;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import xyz.gabriwar.warpedpixeldungeon.sprites.MissileSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.InventoryPane;
import xyz.gabriwar.warpedpixeldungeon.ui.QuickSlotButton;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.windows.WndOptions;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.quest.vault.VaultBossElemental;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Crystal;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;

abstract public class MissileWeapon extends Weapon {

	{
		stackable = true;
		quantity = defaultQuantity();
		
		bones = true;

		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	//TODO maybe make this like actor IDs, instead of random? collisions unlikely, but it's messy
	public long setID = new SecureRandom().nextLong();

	//whether or not this instance of the item exists purely to trigger its effect. i.e. no dropping
	public boolean spawnedForEffect = false;
	
	protected boolean sticky = true;
	
	public static final float MAX_DURABILITY = 100;
	protected float durability = MAX_DURABILITY;
	protected float baseUses = 8;
	
	public boolean holster;
	
	//used to reduce durability from the source weapon stack, rather than the one being thrown.
	public MissileWeapon parent;
	
	public int tier;

	//Heave (an IMPACT type perk): the throw takes a turn longer and lands harder
	public static final String AC_HEAVE = "HEAVE";

	protected int usesToID(){
		return 10; //half of a melee weapon
	}
	
	@Override
	public int min() {
		if (Dungeon.hero != null){
			return Math.max(0, minAt(buffedLvl() + RingOfSharpshooting.levelDamageBonus(Dungeon.hero)));
		} else {
			return Math.max(0 , minAt( buffedLvl() ));
		}
	}
	
	@Override
	public int min(int lvl) {
		//rarity is taken in KindOfWeapon.minAt/maxAt: the subclasses override this one
		return  2 * tier +                      //base
				lvl;                            //level scaling
	}
	
	@Override
	public int max() {
		if (Dungeon.hero != null){
			return Math.max(0, maxAt( buffedLvl() + RingOfSharpshooting.levelDamageBonus(Dungeon.hero) ));
		} else {
			return Math.max(0 , maxAt( buffedLvl() ));
		}
	}
	
	@Override
	public int max(int lvl) {
		return  5 * tier +                      //base
				tier*lvl;                       //level scaling
	}
	
	public int STRReq(int lvl){
		int req = STRReq(tier, lvl) - 1; //1 less str than normal for their tier
		if (masteryPotionBonus){
			req -= 2;
		}
		req -= xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.strReqBonus( this );
		return req;
	}

	//use the parent item if this has been thrown from a parent
	public int buffedLvl(){
		if (parent != null) {
			return parent.buffedLvl();
		} else {
			return super.buffedLvl();
		}
	}

	public Item upgrade( boolean enchant ) {
		if (!bundleRestoring) {
			durability = MAX_DURABILITY;
			extraThrownLeft = false;
			quantity = defaultQuantity();
			Buff.affect(Dungeon.hero, UpgradedSetTracker.class).levelThresholds.put(setID, trueLevel()+1);
		}
		//thrown weapons don't get curse weakened
		boolean wasCursed = cursed;
		super.upgrade( enchant );
		if (wasCursed && hasCurseEnchant()){
			cursed = wasCursed;
		}
		return this;
	}
	
	@Override
	public Item upgrade() {
		if (!bundleRestoring) {
			durability = MAX_DURABILITY;
			extraThrownLeft = false;
			quantity = defaultQuantity();
			Buff.affect(Dungeon.hero, UpgradedSetTracker.class).levelThresholds.put(setID, trueLevel()+1);
		}
		return super.upgrade();
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_EQUIP );
		if (WeaponPerk.heaveable( this )) actions.add( AC_HEAVE );
		return actions;
	}

	@Override
	public void execute( Hero hero, String action ) {
		super.execute( hero, action );
		if (action.equals( AC_HEAVE ) && WeaponPerk.heaveable( this )
				&& (hero.belongings.backpack.contains( this ) || isEquipped( hero ))){
			Buff.affect( hero, WeaponPerk.Heave.class, WeaponPerk.Heave.DURATION );
			xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.PieceFx.heaveCharge( hero, this );
			throwWith( hero, heaver );
		}
	}

	//picks the cell of a heave, then throws as Item.thrower does; no cell and the heave is off
	private static final CellSelector.Listener heaver = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target == null){
				Buff.detach( curUser, WeaponPerk.Heave.class );
				return;
			}
			xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.PieceFx.heaveRelease( curUser, curItem, target );
			curItem.cast( curUser, target );
		}
		@Override
		public String prompt() {
			return Messages.get( Item.class, "prompt" );
		}
	};
	
	@Override
	public boolean collect(Bag container) {
		if (container instanceof MagicalHolster) holster = true;
		return super.collect(container);
	}

	public boolean isSimilar( Item item ) {
		return trueLevel() == item.trueLevel() && getClass() == item.getClass() && setID == (((MissileWeapon) item).setID)
				&& xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.sameQuality( this, item );
	}
	
	@Override
	public int throwPos(Hero user, int dst) {

		int projecting = 0;
		if (hasEnchant(Projecting.class, user)){
			projecting += 4;
			//scales with enchantment level: +1 throw range per 2 empowerment levels
			Enchantment proj = getEnchant(Projecting.class);
			if (proj != null) projecting += proj.level()/2;
		}
		if ((!(this instanceof SpiritBow.SpiritArrow) && Random.Int(3) < user.pointsInTalent(Talent.SHARED_ENCHANTMENT))){
			SpiritBow bow = Dungeon.hero.belongings.getItem(SpiritBow.class);
			if (bow != null && bow.hasEnchant(Projecting.class, user)) {
				projecting += 4;
				Enchantment proj = bow.getEnchant(Projecting.class);
				if (proj != null) projecting += proj.level()/2;
			}
		}

		//alpha Keen: a throw at a character close by reaches it through walls. Three tiles and
		//never stretched by Arcana, so Projecting stays the better wall-thrower
		if (WeaponPerk.wallThrow( this ) && Dungeon.level.distance( user.pos, dst ) <= 3
				&& Actor.findChar( dst ) != null && Actor.findChar( dst ) != user){
			return dst;
		}

		if (projecting > 0
				&& (Dungeon.level.passable[dst] || Dungeon.level.avoid[dst] || Actor.findChar(dst) != null)
				&& Dungeon.level.distance(user.pos, dst) <= Math.round(projecting * Enchantment.genericProcChanceMultiplier(user))){
			return dst;
		} else if (WeaponPerk.arcRank( this ) > 0){
			return arcLanding( user, dst, new ArrayList<>() );
		} else {
			return super.throwPos(user, dst);
		}
	}

	//where the last throw was aimed: an Arc throw flies through the enemies on the line to its
	//aim, which is not the line to where it comes down (Ballistica bends each line its own way)
	private static int arcAim = -1;

	@Override
	public void cast( Hero user, int dst ) {
		arcAim = dst;
		super.cast( user, dst );
	}

	/** Arc: where a boomerang thrown from the user at `dst` comes down, the enemies it flies
	 *  through on the way added to `passed` in order. It flies on through as many enemies as
	 *  its type rank and comes down on the next. Aimed at the ground it stops there; aimed at
	 *  an enemy it carries on past it, and with no more enemies behind it comes down on the
	 *  last one it reached rather than flying on to the wall */
	protected int arcLanding( Hero user, int dst, ArrayList<Char> passed ){
		int arc = WeaponPerk.arcRank( this );
		Char aimed = Actor.findChar( dst );
		boolean atFoe = aimed != null && aimed != user && aimed.alignment == Char.Alignment.ENEMY;
		Ballistica line = new Ballistica( user.pos, dst,
				atFoe ? Ballistica.STOP_SOLID : Ballistica.STOP_TARGET | Ballistica.STOP_SOLID );
		for (int c : line.subPath( 1, line.dist )){
			Char ch = Actor.findChar( c );
			if (ch == null || ch == user || ch.alignment != Char.Alignment.ENEMY) continue;
			if (passed.size() == arc || c == line.collisionPos) return c;
			passed.add( ch );
		}
		if (atFoe && passed.contains( aimed )){
			return passed.remove( passed.size() - 1 ).pos;
		}
		return line.collisionPos;
	}

	//Arc: a throw that flies through the enemy it is aimed at is on target wherever it comes
	//down, so the quickslot's auto-aim still takes the front of a line
	@Override
	public int targetingPos( Hero user, int dst ){
		int pos = super.targetingPos( user, dst );
		if (pos != dst && WeaponPerk.arcRank( this ) > 0){
			Char aimed = Actor.findChar( dst );
			ArrayList<Char> passed = new ArrayList<>();
			arcLanding( user, dst, passed );
			if (aimed != null && passed.contains( aimed )) return dst;
		}
		return pos;
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		float accFactor = super.accuracyFactor(owner, target);

		accFactor *= adjacentAccFactor(owner, target);

		return accFactor;
	}

	protected float adjacentAccFactor(Char owner, Char target){
		if (Dungeon.level.adjacent( owner.pos, target.pos )) {
			if (owner instanceof Hero){
				return (0.5f + 0.25f*((Hero) owner).pointsInTalent(Talent.POINT_BLANK));
			} else {
				return 0.5f;
			}
		} else {
			return 1.5f;
		}
	}

	@Override
	public void doThrow(Hero hero) {
		throwWith( hero, null );
	}

	//a throw, or with `heave` a heave: the warning before the last of an upgraded set goes,
	//then the cell. Backing out of the warning takes the heave off again. Only the host's own
	//hero is asked: a co-op guest's heave comes with its cell, and a window would open on the
	//host's screen
	private void throwWith( Hero hero, CellSelector.Listener heave ) {
		parent = null; //reset parent before throwing, just in case
		if (((levelKnown && level() > 0) || hasGoodEnchant() || masteryPotionBonus || enchantHardened)
				&& !extraThrownLeft && quantity() == 1 && durabilityLeft() <= durabilityPerUse()
				&& (heave == null || hero == Dungeon.hero)){
			GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(title()),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_desc"),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_yes"),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_no")){
				@Override
				protected void onSelect(int index) {
					if (index == 0){
						if (heave == null) MissileWeapon.super.doThrow(hero);
						else GameScene.selectCell(heave);
					} else {
						Buff.detach(hero, WeaponPerk.Heave.class);
						QuickSlotButton.cancel();
						InventoryPane.cancelTargeting();
					}
				}

				@Override
				public void onBackPressed() {
					super.onBackPressed();
					Buff.detach(hero, WeaponPerk.Heave.class);
					QuickSlotButton.cancel();
					InventoryPane.cancelTargeting();
				}
			});

		} else if (heave == null) {
			super.doThrow(hero);
		} else {
			GameScene.selectCell(heave);
		}
	}

	/** a heave lands on whoever stands where the throw comes down, and on no one else */
	protected static void aimHeave( int cell ){
		WeaponPerk.Heave heave = curUser.buff( WeaponPerk.Heave.class );
		if (heave != null) heave.cell = cell;
	}

	@Override
	protected void onThrow( int cell ) {
		aimHeave( cell );
		//Arc: the throw bites every enemy it flies through before it comes down; the ranged
		//skills are left to the landing, as for any other throw
		Char enemy = Actor.findChar( cell );
		boolean bit = false;
		if (WeaponPerk.arcRank( this ) > 0 && arcAim >= 0){
			ArrayList<Char> passed = new ArrayList<>();
			arcLanding( curUser, arcAim, passed );
			//never the one it comes down on, which takes the throw's own shot below
			passed.remove( enemy );
			curUser.extraShotAttack = true;
			for (int i = 0; i < passed.size(); i++){
				if (curUser.shoot( passed.get( i ), this )){
					bit = true;
					xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.PieceFx.bite( curUser, passed.get( i ), i, this );
				}
			}
			curUser.extraShotAttack = false;
		}
		arcAim = -1;

		if (bit && (enemy == null || enemy == curUser)) {
			//nothing where it came down, but it struck on the way: a hit all the same
			rangedHit( null, cell );
		} else if (enemy == null || enemy == curUser) {
			parent = null;

			//metamorphed seer shot logic
			if (curUser.hasTalent(Talent.SEER_SHOT)
					&& curUser.heroClass != HeroClass.HUNTRESS
					&& curUser.buff(Talent.SeerShotCooldown.class) == null){
				if (Actor.findChar(cell) == null) {
					RevealedArea a = Buff.affect(curUser, RevealedArea.class, 5 * curUser.pointsInTalent(Talent.SEER_SHOT));
					a.depth = Dungeon.depth;
					a.pos = cell;
					Buff.affect(curUser, Talent.SeerShotCooldown.class, 20f);
				}
			}

			if (!spawnedForEffect) super.onThrow( cell );
		} else {
			if (!curUser.shoot( enemy, this )) {
				//a boomerang that struck on the way still counts its throw as a hit
				if (bit) rangedHit( enemy, cell );
				else rangedMiss( cell );
			} else {
				
				rangedHit( enemy, cell );

			}
		}

		//a heave is spent on the throw it armed, landed or not
		Buff.detach( curUser, WeaponPerk.Heave.class );
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		//the archer's quiver infuses whatever is thrown, not just arrows
		if (attacker instanceof Hero){
			xyz.gabriwar.warpedpixeldungeon.items.ArrowBag quiver =
					((Hero)attacker).belongings.getItem( xyz.gabriwar.warpedpixeldungeon.items.ArrowBag.class );
			if (quiver != null) damage = quiver.proc( (Hero)attacker, defender, damage );
		}

		if (attacker == Dungeon.hero && Random.Int(3) < Dungeon.hero.pointsInTalent(Talent.SHARED_ENCHANTMENT)){
			SpiritBow bow = Dungeon.hero.belongings.getItem(SpiritBow.class);
			if (bow != null && Dungeon.hero.buff(MagicImmune.class) == null) {
				if (bow.enchantment != null) {
					if (bow.enchantment instanceof Crystal){
						//crystal specifically needs to proc on the bow, but it's just based on dmg so it doesn't really matter
						damage = bow.enchantment.proc(bow, attacker, defender, damage);
					} else {
						damage = bow.enchantment.proc(this, attacker, defender, damage);
					}
				}
				if (bow.enchantment2 != null && defender.isAlive()) {
					if (bow.enchantment2 instanceof Crystal){
						damage = bow.enchantment2.proc(bow, attacker, defender, damage);
					} else {
						damage = bow.enchantment2.proc(this, attacker, defender, damage);
					}
				}
			}
		}

		if ((cursed || hasCurseEnchant()) && !cursedKnown){
			GLog.n(Messages.get(this, "curse_discover"));
		}
		cursedKnown = true;
		if (parent != null) parent.cursedKnown = true;

		//instant ID with the right talent
		if (attacker == Dungeon.hero && Dungeon.hero.pointsInTalent(Talent.SURVIVALISTS_INTUITION) >= 2){
			usesLeftToID = Math.min(usesLeftToID, 0);
			availableUsesToID =  Math.max(usesLeftToID, 0);
		}

		int result = super.proc(attacker, defender, damage);

		//handle ID progress over parent/child
		if (parent != null && parent.usesLeftToID > usesLeftToID){
			float diff = parent.usesLeftToID - usesLeftToID;
			parent.usesLeftToID -= diff;
			parent.availableUsesToID -= diff;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					parent.setIDReady();
				} else {
					parent.identify();
				}
			}
		} else if (parent != null && isIdentified() && !parent.isIdentified()){
			parent.identify();
		}

		if (attacker == Dungeon.hero && !isIdentified() && ShardOfOblivion.passiveIDDisabled()){
			Buff.prolong(Dungeon.hero, ShardOfOblivion.ThrownUseTracker.class, 50f);
		}

		return result;
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();

		((MissileWeapon)item).setID = setID;

		return item;
	}

	public int defaultQuantity(){
		return 3;
	}

	protected int maxStackQuantity(){
		return defaultQuantity();
	}

	//mainly used to track warnings relating to throwing the last upgraded one, not super accurate
	public boolean extraThrownLeft = false;

	@Override
	public Item random() {
		//+0: 75% (3/4)
		//+1: 20% (4/20)
		//+2: 5%  (1/20)
		int n = 0;
		if (Random.Int(4) == 0) {
			n++;
			if (Random.Int(5) == 0) {
				n++;
			}
		}
		level(n);

		//we use a separate RNG here so that variance due to things like parchment scrap
		//does not affect levelgen
		Random.pushGenerator(Random.Long());

			//30% chance to be cursed
			//10% chance to be enchanted
			float effectRoll = Random.Float();
			if (effectRoll < 0.3f * ParchmentScrap.curseChanceMultiplier()) {
				enchant(Enchantment.randomCurse());
				cursed = true;
			} else if (effectRoll >= 1f - (0.1f * ParchmentScrap.enchantChanceMultiplier())){
				enchant();
			}

		Random.popGenerator();

		return this;
	}

	public String status() {
		//show quantity even when it is 1
		return Integer.toString( quantity );
	}
	
	@Override
	public float castDelay(Char user, int cell) {
		if (Actor.findChar(cell) != null && Actor.findChar(cell) != user){
			return delayFactor( user ) + heaveDelay( user );
		} else {
			return super.castDelay(user, cell) + heaveDelay( user );
		}
	}

	/** the turn a heave adds to the throw it is spent on */
	protected static float heaveDelay( Char user ){
		return user.buff( WeaponPerk.Heave.class ) != null ? 1f : 0f;
	}
	
	protected void rangedHit( Char enemy, int cell ){
		decrementDurability();
		if (durability > 0 && !spawnedForEffect){
			//a keen throw flies back to the hand that threw it rather than sticking or falling
			Quality q = Quality.of( this );
			if (q != null && q.returnNext){
				q.returnNext = false;
				flyBack( cell );
				return;
			}
			//ALL projectiles stick to the vault boss elemental, as it has custom logic for it
			boolean doesStick = sticky || enemy instanceof VaultBossElemental;
			//attempt to stick the missile weapon to the enemy, just drop it if we can't.
			if (doesStick && enemy != null && enemy.isActive() && enemy.alignment != Char.Alignment.ALLY){
				PinCushion p = Buff.affect(enemy, PinCushion.class);
				if (p.target == enemy){
					p.stick(this);
					return;
				}
			}
			Dungeon.level.drop( this, cell ).sprite.drop();
		}
	}
	
	protected void rangedMiss( int cell ) {
		parent = null;
		if (!spawnedForEffect) super.onThrow(cell);
	}

	//Keen: the throw comes back from where it struck. It is back in the pack at once, with no
	//time spent and no turn handed on, so nothing can come between the throw and its return;
	//the flight home is its picture, and the catch happens when the flight reaches the hand
	//(at once with no flight to see). A full pack drops it at the thrower's feet
	private void flyBack( int cell ){
		final Hero thrower = curUser;
		final Heap fell = collect( thrower.belongings.backpack ) ? null : Dungeon.level.drop( this, thrower.pos );
		if (thrower.sprite != null && thrower.sprite.visible && thrower.sprite.parent != null){
			xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.PieceFx.keenBack( thrower, cell, this );
			((MissileSprite) thrower.sprite.parent.recycle( MissileSprite.class ))
					.reset( cell, thrower.sprite, this, new Callback() {
						@Override
						public void call() {
							caught( fell );
							if (fell == null) xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.PieceFx.caught( thrower );
						}
					} );
		} else {
			caught( fell );
		}
	}

	//the catch of a keen throw come home: the one place it reaches the hand, or, the pack full,
	//falls at the thrower's feet
	private static void caught( Heap fell ){
		if (fell != null && fell.sprite != null) fell.sprite.drop();
	}

	public float durabilityLeft(){
		return durability;
	}

	public void repair( float amount ){
		durability += amount;
		durability = Math.min(durability, MAX_DURABILITY);
	}

	public void damage( float amount ){
		durability -= amount;
		durability = Math.max(durability, 1); //cannot break from doing this
	}

	public final float durabilityPerUse(){
		return durabilityPerUse(level());
	}

	//classes that add steps onto durabilityPerUse can turn rounding off, to do their own rounding after more logic
	protected boolean useRoundingInDurabilityCalc = true;

	public float durabilityPerUse( int level ){
		float usages = baseUses * (float)(Math.pow(1.5f, level));

		//+50%/75% durability
		if (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.DURABLE_PROJECTILES)){
			usages *= 1.25f + (0.25f*Dungeon.hero.pointsInTalent(Talent.DURABLE_PROJECTILES));
		}
		if (holster) {
			usages *= MagicalHolster.HOLSTER_DURABILITY_FACTOR;
		}

		//+50% durability on speed aug, -33% durability on damage aug
		usages /= augment.delayFactor(1f);

		if (Dungeon.hero != null) {
			usages *= RingOfSharpshooting.durabilityMultiplier( Dungeon.hero );
		}
		usages *= 1f + xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.value( this, xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine.DURABILITY );

		if (enchantment instanceof Crystal){
			usages = Math.min(usages/2f, 30); //cannot exceed 30 uses with crystal enchant
		}

		//at 100 uses, items just last forever.
		if (usages >= 100f) return 0;

		//cannot have less than 1 usage.
		if (usages < 1f) return 100;

		if (useRoundingInDurabilityCalc){
			usages = Math.round(usages);
			//add a tiny amount to account for rounding error for calculations like 1/3
			return (MAX_DURABILITY/usages) + 0.001f;
		} else {
			//rounding can be disabled for classes that override durability per use
			return MAX_DURABILITY/usages;
		}
	}

	@Override
	public Weapon enchant(Enchantment ench) {
		if (ench instanceof Crystal){
			((Crystal) ench).setThrownWep();
			//start repairing if thrown wep was already damaged
			if (durability < MAX_DURABILITY) {
				Buff.affect(Dungeon.hero, Crystal.CrystalRepair.class);
			}
		}
		if (ench == null){
			Buff.affect(Dungeon.hero, UpgradedSetTracker.class).appliedEnchants.remove(setID);
		} else {
			Buff.affect(Dungeon.hero, UpgradedSetTracker.class).appliedEnchants.put(setID, ench.getClass());
		}
		return super.enchant(ench);
	}

	protected void decrementDurability(){
		//Tips: a typed tipped dart may keep its tip; the thrown one rejoins as it was
		if (xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.keepTip( this )){
			parent = null;
			return;
		}
		//if this weapon was thrown from a source stack, degrade that stack.
		//unless a weapon is about to break, then break the one being thrown
		if (parent != null){
			if (parent.durability <= perUse(parent)){
				durability = 0;
				parent.durability = MAX_DURABILITY;
				parent.extraThrownLeft = false;
				if (perUse(parent) < 100f) {
					GLog.n(Messages.get(this, "has_broken"));
				}
			} else {
				parent.durability -= perUse(parent);
				if (parent.durability > 0 && parent.durability <= perUse(parent)){
					GLog.w(Messages.get(this, "about_to_break"));
				}
			}
			parent = null;
		} else {
			durability -= perUse(this);
			if (durability > 0 && durability <= perUse(this)){
				GLog.w(Messages.get(this, "about_to_break"));
			} else if (perUse(this) < 100f && durability <= 0){
				GLog.n(Messages.get(this, "has_broken"));
			}
		}
	}

	//Fletching: the huntress refletches as she goes, so each throw wears 15% less per level
	private static float perUse( MissileWeapon w ){
		float per = w.durabilityPerUse();
		if (Dungeon.hero != null && Dungeon.hero.heroSkills != null){
			per *= Math.max( 0.25f, 1f - 0.15f * Dungeon.hero.heroSkills.allFletching() );
		}
		return per;
	}
	
	@Override
	public int damageRoll(Char owner) {
		int rolled = super.damageRoll( owner );
		int damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMulRound( xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.AUGMENT, rolled, augment.damageMultiplier(), augment.damageFactor(rolled) );
		
		if (owner instanceof Hero) {
			int exStr = ((Hero)owner).STR() - STRReq();
			if (exStr > 0) {
				int before = damage;
				damage += Hero.heroDamageIntRange( 0, exStr );
				xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollPart( xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.ADD, xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.EXCESS_STR, before, damage );
			}
			if (owner.buff(Momentum.class) != null && owner.buff(Momentum.class).freerunning()) {
				float run = 1f + 0.15f * ((Hero) owner).pointsInTalent(Talent.PROJECTILE_MOMENTUM);
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMulRound( Talent.PROJECTILE_MOMENTUM, damage, run, Math.round(damage * run) );
			}
			// Wind: very subtle tail/headwind damage modifier (±8 % max)
			Char target = ((Hero) owner).attackTarget();
			if (target != null) {
				float wind = ClimateManager.windProjectileFactor( owner.pos, target.pos, true );
				damage = xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollMulRound( xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.WIND, damage, wind, Math.round(damage * wind) );
			}
		}
		int thrown = damage;
		damage = xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.throwRoll( this, owner, damage, augment.damageFactor( max() ) );
		xyz.gabriwar.warpedpixeldungeon.actors.ledger.DamageLedger.rollPart( xyz.gabriwar.warpedpixeldungeon.actors.ledger.Step.SET, xyz.gabriwar.warpedpixeldungeon.items.rarity.WeaponPerk.of( this ), thrown, damage );
		
		return damage;
	}
	
	@Override
	public void reset() {
		super.reset();
		durability = MAX_DURABILITY;
	}
	
	@Override
	public Item merge(Item other) {
		super.merge(other);
		if (isSimilar(other)) {
			extraThrownLeft = false;

			durability += ((MissileWeapon)other).durability;
			durability -= MAX_DURABILITY;
			while (durability <= 0){
				quantity -= 1;
				durability += MAX_DURABILITY;
			}

			//hashcode check is for pre-3.2 saves, 0 check is for darts
			if (quantity > maxStackQuantity() && setID != 0 && setID != getClass().getSimpleName().hashCode()){
				quantity = maxStackQuantity();
				durability = MAX_DURABILITY;
			}

			levelKnown = levelKnown || other.levelKnown;
			cursedKnown = cursedKnown || other.cursedKnown;
			if (((Weapon)other).readyToIdentify()){
				setIDReady();
			}

			masteryPotionBonus = masteryPotionBonus || ((MissileWeapon) other).masteryPotionBonus;
			enchantHardened = enchantHardened || ((MissileWeapon) other).enchantHardened;

			//if other has a curse/enchant status that's a higher priority, copy it. in the following order:
			//curse infused
			if (!curseInfusionBonus && ((MissileWeapon) other).curseInfusionBonus && ((MissileWeapon) other).hasCurseEnchant()){
				enchantment = ((MissileWeapon) other).enchantment;
				curseInfusionBonus = true;
				cursed = cursed || other.cursed;
			//enchanted
			} else if (!curseInfusionBonus && !hasGoodEnchant() && ((MissileWeapon) other).hasGoodEnchant()){
				enchantment = ((MissileWeapon) other).enchantment;
				cursed = other.cursed;
			//nothing
			} else if (!curseInfusionBonus && hasCurseEnchant() && !((MissileWeapon) other).hasCurseEnchant()){
				enchantment = ((MissileWeapon) other).enchantment;
				cursed = other.cursed;
			}
			//cursed (no copy as other cannot have a higher priority status)

			//special case for explosive, as it tracks a variable
			if (((MissileWeapon) other).enchantment instanceof Explosive
				&& enchantment instanceof Explosive){
				((Explosive) enchantment).merge((Explosive) ((MissileWeapon) other).enchantment);
			}

			//secondary enchantment: adopt the other stack's if this stack lacks one
			if (enchantment2 == null && ((MissileWeapon) other).enchantment2 != null){
				enchantment2 = ((MissileWeapon) other).enchantment2;
			}
			//matching enchantments keep the higher empowerment level
			if (enchantment != null && ((MissileWeapon) other).enchantment != null
					&& enchantment.getClass() == ((MissileWeapon) other).enchantment.getClass()){
				enchantment.level(Math.max(enchantment.level(), ((MissileWeapon) other).enchantment.level()));
			}
			if (enchantment2 != null && ((MissileWeapon) other).enchantment2 != null
					&& enchantment2.getClass() == ((MissileWeapon) other).enchantment2.getClass()){
				enchantment2.level(Math.max(enchantment2.level(), ((MissileWeapon) other).enchantment2.level()));
			}
		}
		return this;
	}
	
	@Override
	public Item split(int amount) {
		bundleRestoring = true;
		Item split = super.split(amount);
		bundleRestoring = false;

		//unless the thrown weapon will break, split off a max durability item and
		//have it reduce the durability of the main stack. Cleaner to the player this way
		if (split != null){
			MissileWeapon m = (MissileWeapon)split;
			m.durability = MAX_DURABILITY;
			m.parent = this;
			extraThrownLeft = m.extraThrownLeft = true;

			//explosive durability is tracked only in the parent
			if (m.enchantment instanceof Explosive){
				((Explosive) m.enchantment).clear();
			}
		}
		
		return split;
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		parent = null;
		if (!UpgradedSetTracker.pickupValid(hero, this)){
			SpatialSound.play( Assets.Sounds.ITEM, hero );
			hero.spendAndNext( pickupDelay() );
			GLog.w(Messages.get(this, "dust"));
			quantity(0);
			return true;
		} else {
			extraThrownLeft = false;
			UpgradedSetTracker.filterEnchantOnPickup(hero, this);
			return super.doPickUp(hero, pos);
		}
	}
	
	@Override
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	@Override
	public String info() {

		String info = super.info();

		if (levelKnown) {
			info += "\n\n" + Messages.get(MissileWeapon.class, "stats_known", tier, augment.damageFactor(min()), augment.damageFactor(max()), STRReq());
			if (Dungeon.hero != null) {
				if (STRReq() > Dungeon.hero.STR()) {
					info += " " + Messages.get(Weapon.class, "too_heavy");
				} else if (Dungeon.hero.STR() > STRReq()) {
					info += " " + Messages.get(Weapon.class, "excess_str", Dungeon.hero.STR() - STRReq());
				}
			}
		} else {
			info += "\n\n" + Messages.get(MissileWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
			if (Dungeon.hero != null && STRReq(0) > Dungeon.hero.STR()) {
				info += " " + Messages.get(MissileWeapon.class, "probably_too_heavy");
			}
		}

		if (enchantment != null && (cursedKnown || !enchantment.curse())){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", enchantment.coloredName()));
			if (enchantHardened) info += " " + Messages.get(Weapon.class, "enchant_hardened");
			info += " " + enchantment.desc();
		} else if (enchantHardened){
			info += "\n\n" + Messages.get(Weapon.class, "hardened_no_enchant");
		}

		if (enchantment2 != null && (cursedKnown || !enchantment2.curse())){
			info += "\n\n" + Messages.capitalize(Messages.get(Weapon.class, "enchanted", enchantment2.coloredName()));
			info += " " + enchantment2.desc();
		}

		if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
		}

		info += "\n\n";
		String statsInfo = statsInfo();
		if (!statsInfo.equals("")) info += statsInfo + " ";
		info += Messages.get(MissileWeapon.class, "distance");

		switch (augment) {
			case SPEED:
				info += " " + Messages.get(Weapon.class, "faster");
				break;
			case DAMAGE:
				info += " " + Messages.get(Weapon.class, "stronger");
				break;
			case NONE:
		}

		if (levelKnown) {
			if (durabilityPerUse() > 0) {
				float perUse = durabilityPerUse();
				float test = durability / durabilityPerUse();
				info += "\n\n" + Messages.get(this, "uses_left",
						(int) Math.ceil(durability / durabilityPerUse()),
						(int) Math.ceil(MAX_DURABILITY / durabilityPerUse()));
			} else {
				info += "\n\n" + Messages.get(this, "unlimited_uses");
			}
		}  else {
			if (durabilityPerUse(0) > 0) {
				info += "\n\n" + Messages.get(this, "unknown_uses", (int) Math.ceil(MAX_DURABILITY / durabilityPerUse(0)));
			} else {
				info += "\n\n" + Messages.get(this, "unlimited_uses");
			}
		}
		
		return info;
	}

	public String statsInfo(){
		return Messages.get(this, "stats_desc");
	}
	
	@Override
	public int value() {
		int price = 5 * tier * quantity;
		if (hasGoodEnchant()) {
			price *= 1.5;
		}
		if (cursedKnown && (cursed || hasCurseEnchant())) {
			price /= 2;
		}
		if (levelKnown && level() > 0) {
			price *= (level() + 1);
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}

	private static final String SET_ID = "set_id";

	private static final String SPAWNED = "spawned";
	private static final String DURABILITY = "durability";
	private static final String EXTRA_LEFT = "extra_left";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SET_ID, setID);
		bundle.put(SPAWNED, spawnedForEffect);
		bundle.put(DURABILITY, durability);
		bundle.put(EXTRA_LEFT, extraThrownLeft);
	}
	
	private static boolean bundleRestoring = false;
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		bundleRestoring = true;
		super.restoreFromBundle(bundle);
		bundleRestoring = false;

		if (bundle.contains(SET_ID)){
			setID = bundle.getLong(SET_ID);
		//pre v3.2.0 logic
		} else {
			//if we have a higher than 0 level, assume that this was a solitary thrown wep upgrade
			//turn it into a set of full quantity
			if (level() > 0){
				//set ID will be a random long
				quantity = defaultQuantity();

			//otherwise treat all currently spawned thrown weapons of the same class as if they are part of the same set
			//darts already do this though and need no conversion
			} else if (!(this instanceof Dart)){
				levelKnown = cursedKnown = true;
				setID = getClass().getSimpleName().hashCode();
			}
		}

		spawnedForEffect = bundle.getBoolean(SPAWNED);
		durability = bundle.getFloat(DURABILITY);
		extraThrownLeft = bundle.getBoolean(EXTRA_LEFT);
	}

	public static class PlaceHolder extends MissileWeapon {

		{
			image = ItemSpriteSheet.MISSILE_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			//yes, even though it uses a dart outline
			return item instanceof MissileWeapon && !(item instanceof Dart);
		}

		@Override
		public String status() {
			return null;
		}

		@Override
		public String info() {
			return "";
		}
	}

	//also used by liquid metal crafting to track when a set is consumed
	public static class UpgradedSetTracker extends Buff {

		{
			revivePersists = true;
		}

		public HashMap<Long, Integer> levelThresholds = new HashMap<>();
		public HashMap<Long, Class<? extends Enchantment>> appliedEnchants = new HashMap<>();

		public static boolean pickupValid(Hero h, MissileWeapon w){
			if (h.buff(UpgradedSetTracker.class) != null){
				HashMap<Long, Integer> levelThresholds = h.buff(UpgradedSetTracker.class).levelThresholds;
				if (levelThresholds.containsKey(w.setID)){
					return w.trueLevel() >= levelThresholds.get(w.setID);
				}
				return true;
			}
			return true;
		}

		//if a picked up thrown weapon has an enchant that doesn't match with the most recent application
		// we cleanse it, to prevent exploits. Currently this assumes enchants are only ever cleared via upgrading
		public static void filterEnchantOnPickup(Hero h, MissileWeapon w){
			if (h.buff(UpgradedSetTracker.class) != null){
				Class<? extends Enchantment> enchantCLS = h.buff(UpgradedSetTracker.class).appliedEnchants.get(w.setID);
				if (enchantCLS != null && w.enchantment != null && w.enchantment.getClass() != enchantCLS){
					w.enchantment = null;
					w.curseInfusionBonus = false; //must be false as no enchantment
				}
			}
		}

		public static final String SET_IDS = "set_ids";
		public static final String SET_LEVELS = "set_levels";

		public static final String SET_IDS_ENCHANTS = "set_ids_enchants";
		public static final String SET_ENCHANTS = "set_enchants";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			long[] IDs = new long[levelThresholds.size()];
			int[] levels = new int[levelThresholds.size()];
			int i = 0;
			for (Long ID : levelThresholds.keySet()){
				IDs[i] = ID;
				levels[i] = levelThresholds.get(ID);
				i++;
			}
			bundle.put(SET_IDS, IDs);
			bundle.put(SET_LEVELS, levels);

			IDs = new long[appliedEnchants.size()];
			Class[] enchants = new Class[appliedEnchants.size()];
			i = 0;
			for (Long ID : appliedEnchants.keySet()){
				IDs[i] = ID;
				enchants[i] = appliedEnchants.get(ID);
				i++;
			}
			bundle.put(SET_IDS_ENCHANTS, IDs);
			bundle.put(SET_ENCHANTS, enchants);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			long[] IDs = bundle.getLongArray(SET_IDS);
			int[] levels = bundle.getIntArray(SET_LEVELS);
			levelThresholds.clear();
			for (int i = 0; i < IDs.length; i++){
				levelThresholds.put(IDs[i], levels[i]);
			}

			// pre-v4.0.0 saves
			if (!bundle.contains(SET_IDS_ENCHANTS)){
				appliedEnchants = new HashMap<>();
			} else {
				IDs = bundle.getLongArray(SET_IDS_ENCHANTS);
				Class[] enchants = bundle.getClassArray(SET_ENCHANTS);
				appliedEnchants.clear();
				for (int i = 0; i < IDs.length; i++){
					appliedEnchants.put(IDs[i], enchants[i]);
				}
			}

		}
	}
}
