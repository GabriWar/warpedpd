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

package xyz.gabriwar.warpedpixeldungeon.items;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Badges;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.Statistics;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Blindness;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Degrade;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.PowerfulDegrade;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Belongings;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Talent;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.effects.Speck;
import xyz.gabriwar.warpedpixeldungeon.items.bags.Bag;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.MissileWeapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.darts.Dart;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.darts.TippedDart;
import xyz.gabriwar.warpedpixeldungeon.journal.Catalog;
import xyz.gabriwar.warpedpixeldungeon.journal.GuideProgress;
import xyz.gabriwar.warpedpixeldungeon.journal.GuideGraph;
import xyz.gabriwar.warpedpixeldungeon.journal.Notes;
import xyz.gabriwar.warpedpixeldungeon.mechanics.Ballistica;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.CellSelector;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.MissileSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Item implements Bundlable {

	protected static final String TXT_TO_STRING_LVL		= "%s %+d";
	protected static final String TXT_TO_STRING_X		= "%s x%d";
	
	protected static final float TIME_TO_THROW		= 1.0f;
	protected static final float TIME_TO_PICK_UP	= 1.0f;
	protected static final float TIME_TO_DROP		= 1.0f;
	
	public static final String AC_DROP		= "DROP";
	public static final String AC_THROW		= "THROW";
	
	protected String defaultAction;
	public boolean usesTargeting;

	//TODO should these be private and accessed through methods?
	public int image = 0;
	public int icon = -1; //used as an identifier for items with randomized images

	//rarity / type / masterwork state; null for items outside that system
	public xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality quality = null;
	//packed in the starting kit: it stays plain, given a rarity only when a core, shifter or the
	//anvil works it (MasterworkCore.quality). A thrown starting
	//stone got one where it landed (Level.drop) and no longer stacked with the rest of its set
	//nor matched its quickslot. Split pieces carry it (Item.split copies through the bundle)
	public boolean starterKit = false;
	
	public boolean stackable = false;
	protected int quantity = 1;
	public boolean dropsDownHeap = false;
	
	private int level = 0;

	public boolean levelKnown = false;
	
	public boolean cursed;
	public boolean cursedKnown;

	// Sprouted: reinforced items can be upgraded past level 15
	public boolean reinforced;
	
	// Unique items persist through revival
	public boolean unique = false;

	// These items are preserved even if the hero's inventory is lost via unblessed ankh
	// this is largely set by the resurrection window, items can override this to always be kept
	public boolean keptThoughLostInvent = false;

	// whether an item can be included in heroes remains
	public boolean bones = false;

	public int customNoteID = -1;
	public String customName = null;
	
	public static final Comparator<Item> itemComparator = new Comparator<Item>() {
		@Override
		public int compare( Item lhs, Item rhs ) {
			return Generator.Category.order( lhs ) - Generator.Category.order( rhs );
		}
	};
	
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_DROP );
		actions.add( AC_THROW );
		return actions;
	}

	public String actionName(String action, Hero hero){
		return Messages.get(this, "ac_" + action);
	}

	public final boolean doPickUp( Hero hero ) {
		return doPickUp( hero, hero.pos );
	}

	public boolean doPickUp(Hero hero, int pos) {
		if (collect( hero.belongings.backpack )) {
			
			GameScene.pickUp( this, pos );
			SpatialSound.play( Assets.Sounds.ITEM, hero );
			hero.spendAndNext( pickupDelay() );
			return true;
			
		} else {
			return false;
		}
	}
	
	public void doDrop( Hero hero ) {
		hero.spendAndNext(TIME_TO_DROP);
		int pos = hero.pos;
		Dungeon.level.drop(detachAll(hero.belongings.backpack), pos).sprite.drop(pos);
	}

	//resets an item's properties, to ensure consistency between runs
	public void reset(){
		keptThoughLostInvent = false;
	}

	public boolean keptThroughLostInventory(){
		return keptThoughLostInvent;
	}

	public void doThrow( Hero hero ) {
		GameScene.selectCell(thrower);
	}
	
	public void execute( Hero hero, String action ) {

		GameScene.cancel();
		curUser = hero;
		curItem = this;

		if (action.equals( AC_DROP )) {

			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				if (asksHowMany( hero )) {
					GameScene.show( new xyz.gabriwar.warpedpixeldungeon.windows.WndHowMany( this, "drop" ) {
						@Override
						protected void onPick( int amount ) {
							dropSome( hero, amount );
						}
					} );
				} else {
					doDrop(hero);
				}
			}

		} else if (action.equals( AC_THROW )) {

			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				if (throwableAsStack() && asksHowMany( hero )) {
					GameScene.show( new xyz.gabriwar.warpedpixeldungeon.windows.WndHowMany( this, "throw" ) {
						@Override
						protected void onPick( int amount ) {
							curUser = hero;
							curItem = Item.this;
							throwing = amount;
							doThrow(hero);
						}
					} );
				} else {
					doThrow(hero);
				}
			}

		}
	}

	//a stack in the pack of the player at this screen asks how many: never a remote hero's
	//(the host would open the window on its own screen), never a lone item
	private boolean asksHowMany( Hero hero ) {
		return stackable && quantity > 1 && hero == Dungeon.hero && !hero.isRemote && !isEquipped( hero );
	}

	/** Drops `amount` of the stack: all of it the usual way (doDrop), or a part split off and
	 *  dropped as its own item, so what an item does on being dropped happens to that part. */
	public void dropSome( Hero hero, int amount ) {
		if (amount >= quantity) {
			doDrop( hero );
			return;
		}
		Item part = split( amount );
		if (part == null) return;
		updateQuickslot();
		part.doDrop( hero );
	}

	/** Can a stack of this be thrown at once? Only what simply lands where it is thrown: not a
	 *  weapon (a thrown weapon hits one by one), nor whatever does something on landing - a
	 *  potion shatters, a seed takes root, a bomb or a stone goes off. Item.onThrow is the plain
	 *  landing; ThrowAsStackTest fails for any item that overrides it and is not left out here. */
	public boolean throwableAsStack() {
		return !(this instanceof xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon
				|| this instanceof KindOfWeapon
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.potions.Potion
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.plants.Plant.Seed
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.bombs.Bomb
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.bombs.FusedTomato
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.stones.Runestone
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.food.Blandfruit
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.spells.BeaconOfReturning
				|| this instanceof Honeypot
				|| this instanceof SteelHoneypot
				|| this instanceof LiquidMetal
				|| this instanceof OrbOfZot
				|| this instanceof ActiveMrDestructo
				|| this instanceof ActiveMrDestructo2
				|| this instanceof SeekingBombItem
				|| this instanceof SeekingClusterBombItem
				|| this instanceof Honeypot.ShatteredPot
				|| this instanceof SteelHoneypot.SteelShatteredPot
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.actors.mobs.Tengu.BombAbility.BombItem
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.actors.mobs.Tengu.ShockerAbility.ShockerItem);
	}

	//how many the next cast throws at once (WndHowMany); one unless a stack was asked for
	private int throwing = 1;

	//can be overridden if default action is variable
	public String defaultAction(){
		return defaultAction;
	}
	
	public void execute( Hero hero ) {
		String action = defaultAction();
		if (action != null) {
			execute(hero, defaultAction());
		}
	}

	/**
	 * Net MP-aware item action dispatch. UI sites should call this instead of
	 * item.execute(...) so that in player mode mutations round-trip to the host.
	 *
	 * - DROP → PLAYER_ACTION {type:"drop", item:name}
	 * - THROW → spawn cellSelector → {type:"throw", item:name, cell:target}
	 * - any other action (DRINK/EAT/READ/EQUIP/UNEQUIP/CAST/...) →
	 *     {type:"use", item:name, action:actionName}
	 *
	 * Local-only UI actions (Bag.AC_OPEN — opens client-side window) are NOT
	 * routed; they execute locally so the player can still browse bags.
	 */
	public static void executeNetAware( final Item item, Hero hero, final String action ) {
		if (item == null) return;
		if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isPlayer()
				&& !xyz.gabriwar.warpedpixeldungeon.items.bags.Bag.AC_OPEN.equals(action)) {
			if (AC_DROP.equals(action)) {
				xyz.gabriwar.warpedpixeldungeon.net.NetManager.sendInventoryAction(
						"drop", item.name(), -1);
			} else if (AC_THROW.equals(action)) {
				GameScene.selectCell(new xyz.gabriwar.warpedpixeldungeon.scenes.CellSelector.Listener() {
					@Override public void onSelect(Integer target) {
						if (target != null) {
							xyz.gabriwar.warpedpixeldungeon.net.NetManager.sendInventoryAction(
									"throw", item.name(), target);
						}
					}
					@Override public String prompt() {
						return Messages.get(Item.class, "prompt");
					}
				});
			} else if (item.usesTargeting) {
				// Wands, aimed scrolls and the like ask for a cell. The host cannot ask
				// for it - its selectCell would prompt the host's own screen - so the
				// aiming happens here, on the screen of the player doing it, and the
				// chosen cell rides along with the action
				GameScene.selectCell(new xyz.gabriwar.warpedpixeldungeon.scenes.CellSelector.Listener() {
					@Override public void onSelect(Integer target) {
						if (target != null) {
							xyz.gabriwar.warpedpixeldungeon.net.NetManager.sendItemUse(
									item.name(), action, target);
						}
					}
					@Override public String prompt() {
						return Messages.get(Item.class, "prompt");
					}
				});
			} else {
				xyz.gabriwar.warpedpixeldungeon.net.NetManager.sendItemUse(
						item.name(), action, -1);
			}
			return;
		}
		item.execute(hero, action);
	}

	public static void executeNetAware( Item item, Hero hero ) {
		if (item == null) return;
		String action = item.defaultAction();
		if (action != null) executeNetAware(item, hero, action);
	}
	
	protected void onThrow( int cell ) {
		Heap heap = Dungeon.level.drop( this, cell );
		if (!heap.isEmpty()) {
			heap.sprite.drop( cell );
		}
	}
	
	//takes two items and merges them (if possible)
	public Item merge( Item other ){
		if (isSimilar( other )){
			quantity += other.quantity;
			other.quantity = 0;
		}
		return this;
	}
	
	public boolean collect( Bag container ) {

		if (quantity <= 0){
			return true;
		}

		//a first building material (a hide, a log...) or a builder's satchel in the pack writes the
		//homestead's first pages into the Descent Guide
		if ((this instanceof xyz.gabriwar.warpedpixeldungeon.items.materials.Material
				|| this instanceof xyz.gabriwar.warpedpixeldungeon.items.bags.BuildersSatchel)
				&& Dungeon.hero != null && container.owner == Dungeon.hero
				&& !GuideProgress.pageFound( "hs_gathering" )){
			GuideGraph.reveal( GuideGraph.TAG_GATHER );
		}

		//an item handed straight to the hero (a reward, a purchase) gets its rarity and
		//type here if nothing rolled them yet. Not the starting kit: that is packed
		//before any level exists
		if (Dungeon.level != null) xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.roll( this );

		ArrayList<Item> items = container.items;

		if (items.contains( this )) {
			return true;
		}

		for (Item item:items) {
			if (item instanceof Bag && ((Bag)item).canHold( this )) {
				if (collect( (Bag)item )){
					return true;
				}
			}
		}

		if (!container.canHold(this)){
			return false;
		}
		
		if (stackable) {
			for (Item item:items) {
				if (isSimilar( item )) {
					item.merge( this );
					item.updateQuickslot();
					xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.GainFx.collected( container.owner, item );
					if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
						Badges.validateItemLevelAquired( this );
						Talent.onItemCollected(Dungeon.hero, item);
						if (isIdentified()) {
							Catalog.setSeen(getClass());
							Statistics.itemTypesDiscovered.add(getClass());
						}
					}
					if (TippedDart.lostDarts > 0){
						Dart d = TippedDart.takeLostDarts();
						if (!d.collect()){
							//have to handle this in an actor as we can't manipulate the heap during pickup
							Actor.add(new Actor() {
								{ actPriority = VFX_PRIO; }
								@Override
								protected boolean act() {
									Dungeon.level.drop(d, Dungeon.hero.pos).sprite.drop();
									Actor.remove(this);
									return true;
								}
							});
						}
					}
					return true;
				}
			}
		}

		if (Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Badges.validateItemLevelAquired( this );
			Talent.onItemCollected( Dungeon.hero, this );
			if (isIdentified()){
				Catalog.setSeen(getClass());
				Statistics.itemTypesDiscovered.add(getClass());
			}
		}

		items.add( this );
		Dungeon.quickslot.replacePlaceholder(this);
		Collections.sort( items, itemComparator );
		updateQuickslot();
		xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.GainFx.collected( container.owner, this );
		return true;

	}
	
	public final boolean collect() {
		return collect( Dungeon.hero.belongings.backpack );
	}
	
	//returns a new item if the split was sucessful and there are now 2 items, otherwise null
	public Item split( int amount ){
		if (amount <= 0 || amount >= quantity()) {
			return null;
		} else {
			//pssh, who needs copy constructors?
			Item split = Reflection.newInstance(getClass());
			
			if (split == null){
				return null;
			}
			
			Bundle copy = new Bundle();
			this.storeInBundle(copy);
			split.restoreFromBundle(copy);
			split.quantity(amount);
			quantity -= amount;
			
			return split;
		}
	}

	public Item duplicate(){
		Item dupe = Reflection.newInstance(getClass());
		if (dupe == null){
			return null;
		}
		Bundle copy = new Bundle();
		this.storeInBundle(copy);
		dupe.restoreFromBundle(copy);
		return dupe;
	}
	
	public final Item detach( Bag container ) {
		
		if (quantity <= 0) {
			
			return null;
			
		} else
		if (quantity == 1) {

			if (stackable){
				Dungeon.quickslot.convertToPlaceholder(this);
			}

			return detachAll( container );
			
		} else {
			
			
			Item detached = split(1);
			updateQuickslot();
			if (detached != null) detached.onDetach( );
			return detached;
			
		}
	}
	
	//`amount` of the stack out of the container: one (detach), all of it, or a part split off
	private Item detachSome( Bag container, int amount ) {
		if (amount <= 1) return detach( container );
		if (amount >= quantity) return detachAll( container );
		Item part = split( amount );
		updateQuickslot();
		if (part != null) part.onDetach();
		return part;
	}

	public final Item detachAll( Bag container ) {
		Dungeon.quickslot.clearItem( this );

		for (Item item : container.items) {
			if (item == this) {
				container.items.remove(this);
				item.onDetach();
				container.grabItems(); //try to put more items into the bag as it now has free space
				updateQuickslot();
				return this;
			} else if (item instanceof Bag) {
				Bag bag = (Bag)item;
				if (bag.contains( this )) {
					return detachAll( bag );
				}
			}
		}

		updateQuickslot();
		return this;
	}
	
	public boolean isSimilar( Item item ) {
		return getClass() == item.getClass();
	}

	protected void onDetach(){}

	//returns the true level of the item, ignoring all modifiers aside from upgrades
	public final int trueLevel(){
		return level;
	}

	//returns the persistant level of the item, only affected by modifiers which are persistent (e.g. curse infusion)
	public int level(){
		return level;
	}
	
	//returns the level of the item, after it may have been modified by temporary boosts/reductions
	//note that not all item properties should care about buffs/debuffs! (e.g. str requirement)
	public int buffedLvl(){
		//only the hero can be affected by Degradation
		if (Dungeon.hero != null && Dungeon.hero.buff( PowerfulDegrade.class ) != null
			&& (isEquipped( Dungeon.hero ) || Dungeon.hero.belongings.contains( this ))) {
			return Math.min( 0, level() );
		} else if (Dungeon.hero != null && Dungeon.hero.buff( Degrade.class ) != null
			&& (isEquipped( Dungeon.hero ) || Dungeon.hero.belongings.contains( this ))) {
			return Degrade.reduceLevel(level());
		} else {
			return level();
		}
	}

	public Item level( int value ){
		level = value;

		updateQuickslot();

		return this;
	}
	
	public Item reinforce() {
		reinforced = true;
		return this;
	}

	public boolean isReinforced() {
		return reinforced;
	}

	public Item upgrade() {

		cursed = false;
		cursedKnown = true;

		this.level++;

		updateQuickslot();

		return this;
	}
	
	final public Item upgrade( int n ) {
		for (int i=0; i < n; i++) {
			upgrade();
		}
		
		return this;
	}
	
	public Item degrade() {
		
		this.level--;
		
		return this;
	}
	
	final public Item degrade( int n ) {
		for (int i=0; i < n; i++) {
			degrade();
		}
		
		return this;
	}
	
	public int visiblyUpgraded() {
		return levelKnown ? level() : 0;
	}

	public int buffedVisiblyUpgraded() {
		return levelKnown ? buffedLvl() : 0;
	}
	
	public boolean visiblyCursed() {
		return cursed && cursedKnown;
	}
	
	public boolean isUpgradable() {
		return true;
	}
	
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	public boolean isEquipped( Hero hero ) {
		return false;
	}

	public final Item identify(){
		return identify(true);
	}

	public Item identify( boolean byHero ) {

		//what was known before, so a curse or a vestige it reveals is shown (visual only)
		boolean knewCurse = cursedKnown, knewAll = isIdentified();

		if (byHero && Dungeon.hero != null && Dungeon.hero.isAlive()){
			Catalog.setSeen(getClass());
			Statistics.itemTypesDiscovered.add(getClass());
		}

		levelKnown = true;
		cursedKnown = true;
		Item.updateQuickslot();
		xyz.gabriwar.warpedpixeldungeon.effects.fx.enchant.GainFx.identified( this, knewCurse, knewAll );
		
		return this;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		//do nothing by default
	}
	
	public static void evoke( Hero hero ) {
		hero.sprite.emitter().burst( Speck.factory( Speck.EVOKE ), 5 );
	}

	public String title() {

		String name = name();

		if (visiblyUpgraded() != 0)
			name = Messages.format( TXT_TO_STRING_LVL, name, visiblyUpgraded()  );

		if (quantity > 1)
			name = Messages.format( TXT_TO_STRING_X, name, quantity );

		return name;

	}
	
	public String name() {
		if (customName != null && !customName.isEmpty()) return customName;
		return trueName();
	}
	
	public final String trueName() {
		return Messages.get(this, "name");
	}
	
	public int image() {
		return image;
	}
	
	public ItemSprite.Glowing glowing() {
		return null;
	}

	public Emitter emitter() { return null; }
	
	public String info() {

		if (Dungeon.hero != null) {
			Notes.CustomRecord note = Notes.findCustomRecord(customNoteID);
			if (note != null) {
				//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
				return Messages.get(this, "custom_note", note.title().replace('_', 'ˍ')) + "\n\n" + desc();
			} else {
				note = Notes.findCustomRecord(getClass());
				if (note != null) {
					//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
					return Messages.get(this, "custom_note_type", note.title().replace('_', 'ˍ')) + "\n\n" + desc();
				}
			}
		}

		return desc();
	}
	
	public String desc() {
		return Messages.get(this, "desc");
	}

	//catalog hint for craft-only items (Re-ARranged alchemy weapons override this)
	public String discoverHint() {
		return Messages.get(this, "discover_hint");
	}

	public int quantity() {
		return quantity;
	}
	
	public Item quantity( int value ) {
		quantity = value;
		return this;
	}

	//item's value in gold coins
	public int value() {
		return 0;
	}

	//item's value in energy crystals
	public int energyVal() {
		return 0;
	}
	
	public Item virtual(){
		Item item = Reflection.newInstance(getClass());
		if (item == null) return null;
		
		item.quantity = 0;
		item.level = level;
		return item;
	}
	
	public Item random() {
		return this;
	}
	
	public String status() {
		return quantity != 1 ? Integer.toString( quantity ) : null;
	}

	public static void updateQuickslot() {
		GameScene.updateItemDisplays = true;
	}
	
	private static final String QUANTITY		= "quantity";
	private static final String LEVEL			= "level";
	private static final String LEVEL_KNOWN		= "levelKnown";
	private static final String CURSED			= "cursed";
	private static final String CURSED_KNOWN	= "cursedKnown";
	private static final String QUICKSLOT		= "quickslotpos";
	private static final String KEPT_LOST       = "kept_lost";
	private static final String CUSTOM_NOTE_ID = "custom_note_id";
	private static final String REINFORCED     = "reinforced";
	private static final String CUSTOM_NAME    = "custom_name";
	private static final String QUALITY        = "quality";
	private static final String STARTER_KIT    = "starter_kit";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( QUANTITY, quantity );
		bundle.put( LEVEL, level );
		bundle.put( LEVEL_KNOWN, levelKnown );
		bundle.put( CURSED, cursed );
		bundle.put( CURSED_KNOWN, cursedKnown );
		if (Dungeon.quickslot.contains(this)) {
			bundle.put( QUICKSLOT, Dungeon.quickslot.getSlot(this) );
		}
		bundle.put( KEPT_LOST, keptThoughLostInvent );
		if (customNoteID != -1)     bundle.put(CUSTOM_NOTE_ID, customNoteID);
		bundle.put( REINFORCED, reinforced );
		if (customName != null)     bundle.put(CUSTOM_NAME, customName);
		if (quality != null)        bundle.put(QUALITY, quality);
		if (starterKit)             bundle.put(STARTER_KIT, true);
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		quantity	= bundle.getInt( QUANTITY );
		if (bundle.contains( QUALITY )) quality = (xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality) bundle.get( QUALITY );
		starterKit = bundle.getBoolean( STARTER_KIT );
		levelKnown	= bundle.getBoolean( LEVEL_KNOWN );
		cursedKnown	= bundle.getBoolean( CURSED_KNOWN );
		
		int level = bundle.getInt( LEVEL );
		if (level > 0) {
			upgrade( level );
		} else if (level < 0) {
			degrade( -level );
		}
		
		cursed	= bundle.getBoolean( CURSED );

		//only want to populate slots when restoring belongings
		if (Belongings.bundleRestoring) {
			if (bundle.contains(QUICKSLOT)) {
				Dungeon.quickslot.setSlot(bundle.getInt(QUICKSLOT), this);
			}
		}

		keptThoughLostInvent = bundle.getBoolean( KEPT_LOST );
		if (bundle.contains(CUSTOM_NOTE_ID))    customNoteID = bundle.getInt(CUSTOM_NOTE_ID);
		reinforced = bundle.getBoolean( REINFORCED );
		if (bundle.contains(CUSTOM_NAME))       customName = bundle.getString(CUSTOM_NAME);
	}

	public int targetingPos( Hero user, int dst ){
		return throwPos( user, dst );
	}

	public int throwPos( Hero user, int dst){
		return new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos;
	}

	//the sound of `thrower` letting it fly, heard from where they stand
	public void throwSound(Char thrower){
		SpatialSound.play(Assets.Sounds.MISS, thrower, 0.6f, 1.5f);
	}
	
	public void cast( final Hero user, final int dst ) {

		//a stack asked for goes all at once; the next throw is one again
		final int amount = throwing;
		throwing = 1;

		final int cell = throwPos( user, dst );
		user.sprite.zap( cell );
		user.busy();

		throwSound(user);

		Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);
		
		final float delay = castDelay(user, cell);

		if (enemy != null) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							enemy.sprite,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = Item.this.detachSome(user.belongings.backpack, amount);
							if (i != null) i.onThrow(cell);
							if (curUser.hasTalent(Talent.IMPROVISED_PROJECTILES)
									&& !(Item.this instanceof MissileWeapon)
									&& curUser.buff(Talent.ImprovisedProjectileCooldown.class) == null){
								if (enemy != null && enemy.alignment != curUser.alignment){
									SpatialSound.play(Assets.Sounds.HIT, enemy);
									Buff.affect(enemy, Blindness.class, 1f + curUser.pointsInTalent(Talent.IMPROVISED_PROJECTILES));
									Buff.affect(curUser, Talent.ImprovisedProjectileCooldown.class, curUser.pointsInTalent(Talent.IMPROVISED_PROJECTILES) >= 3 ? 30f : 50f);
								}
							}
							if (user.buff(Talent.LethalMomentumTracker.class) != null){
								user.buff(Talent.LethalMomentumTracker.class).detach();
								user.next();
							} else {
								user.spendAndNext(delay);
							}
						}
					});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							this,
							new Callback() {
						@Override
						public void call() {
							curUser = user;
							Item i = Item.this.detachSome(user.belongings.backpack, amount);
							if (i != null) i.onThrow(cell);
							//specific check for force cube, which can be thrown at empty tile but still kill
							if (user.buff(Talent.LethalMomentumTracker.class) != null){
								user.buff(Talent.LethalMomentumTracker.class).detach();
								user.next();
							} else {
								user.spendAndNext(delay);
							}
						}
					});
		}
	}
	
	public float castDelay( Char user, int cell ){
		return TIME_TO_THROW;
	}

	public float pickupDelay(){
		return TIME_TO_PICK_UP;
	}
	
	protected static Hero curUser = null;
	protected static Item curItem = null;
	public void setCurrent( Hero hero ){
		curUser = hero;
		curItem = this;
	}

	protected static CellSelector.Listener thrower = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null) {
				curItem.cast( curUser, target );
			} else if (curItem != null) {
				curItem.throwing = 1;   //the throw was called off: a stack asked for is forgotten
			}
		}
		@Override
		public String prompt() {
			return Messages.get(Item.class, "prompt");
		}
	};
}
