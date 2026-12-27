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

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.Statistics;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.effects.TargetedCell;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

import java.util.HashSet;

public abstract class Actor implements Bundlable {
	
	public static final float TICK	= 1f;

	private float time;

	private int id = 0;

	//default priority values for general actor categories
	//note that some specific actors pick more specific values
	//e.g. a buff acting before all normal buffs might have priority BUFF_PRIO + 1
	protected static final int VFX_PRIO    = 100;   //visual effects take priority
	protected static final int HERO_PRIO   = 0;     //positive is before hero, negative after
	protected static final int BLOB_PRIO   = -10;   //blobs act after hero, before mobs
	protected static final int MOB_PRIO    = -20;   //mobs act between buffs and blobs
	protected static final int BUFF_PRIO   = -30;   //buffs act last in a turn
	private static final int   DEFAULT     = -100;  //if no priority is given, act after all else

	//used to determine what order actors act in if their time is equal. Higher values act earlier.
	protected int actPriority = DEFAULT;

	public int actPriority(){
		return actPriority;
	}

	protected abstract boolean act();

	//Always spends exactly the specified amount of time, regardless of time-influencing factors
	protected void spendConstant( float time ){
		this.time += time;
		//if time is very close to a whole number, round to a whole number to fix errors
		float ex = Math.abs(this.time % 1f);
		if (ex < .001f){
			this.time = Math.round(this.time);
		}
	}

	//sends time, but the amount can be influenced
	protected void spend( float time ) {
		spendConstant( time );
	}

	public void spendToWhole(){
		time = (float)Math.ceil(time);
	}
	
	protected void postpone( float time ) {
		if (this.time < now + time) {
			this.time = now + time;
			//if time is very close to a whole number, round to a whole number to fix errors
			float ex = Math.abs(this.time % 1f);
			if (ex < .001f){
				this.time = Math.round(this.time);
			}
		}
	}
	
	public float cooldown() {
		return time - now;
	}

	public void clearTime() {
		spendConstant(-Actor.now());
		if (this instanceof Char){
			for (Buff b : ((Char) this).buffs()){
				b.spendConstant(-Actor.now());
			}
		}
	}

	public void timeToNow() {
		time = now;
	}

	//used when now is being cleared as a part of static fixTime()
	public void fixTime(float decrement){
		time -= decrement;
	}
	
	protected void diactivate() {
		time = Float.MAX_VALUE;
	}
	
	protected void onAdd() {}
	
	protected void onRemove() {}

	private static final String TIME    = "time";
	private static final String ID      = "id";

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( TIME, time );
		bundle.put( ID, id );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		time = bundle.getFloat( TIME );
		int incomingID = bundle.getInt( ID );
		if (Actor.findById(incomingID) == null){
			id = incomingID;
		} else {
			id = nextID++;
		}
	}

	public int id() {
		if (id > 0) {
			return id;
		} else {
			return (id = nextID++);
		}
	}

	// **********************
	// *** Static members ***
	// **********************
	
	private static HashSet<Actor> all = new HashSet<>();
	private static HashSet<Char> chars = new HashSet<>();
	private static volatile Actor current;

	private static SparseArray<Actor> ids = new SparseArray<>();
	private static int nextID = 1;

	private static float now = 0;
	
	public static float now(){
		return now;
	}

	/** The actor whose turn it is (it stays set while it waits for its animation), null between turns. */
	public static Actor current(){
		return current;
	}
	
	public static synchronized void clear() {
		
		now = 0;

		all.clear();
		chars.clear();

		ids.clear();
	}

	public static synchronized void fixTime() {
		
		if (all.isEmpty()) return;
		
		float min = Float.MAX_VALUE;
		for (Actor a : all) {
			if (a.time < min) {
				min = a.time;
			}
		}

		//Only pull everything back by whole numbers
		//So that turns always align with a whole number
		min = (int)min;
		for (Actor a : all) {
			a.fixTime(min);
		}
		TargetedCell.fixTime(min);

		if (Dungeon.hero != null && all.contains( Dungeon.hero )) {
			Statistics.duration += min;
		}
		now -= min;
	}
	
	public static void init() {
		
		add( Dungeon.hero );
		
		for (Mob mob : Dungeon.level.mobs) {
			add( mob );
		}

		//mobs need to remember their targets after every actor is added
		for (Mob mob : Dungeon.level.mobs) {
			mob.restoreEnemy();
		}
		
		for (Blob blob : Dungeon.level.blobs.values()) {
			add( blob );
		}

		//the world's clock, one to a floor, never saved (actors/WorldTick)
		WorldTick.install();

		current = null;
	}

	private static final String NEXTID = "nextid";

	public static void storeNextID( Bundle bundle){
		bundle.put( NEXTID, nextID );
	}

	public static void restoreNextID( Bundle bundle){
		nextID = bundle.getInt( NEXTID );
	}

	public static void resetNextID(){
		nextID = 1;
	}

	/*protected*/public void next() {
		if (current == this) {
			current = null;
			//a turn handed back with the clock where it was, while the freeze watchdog hunts a spin
			if (xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.tracing && time == now) {
				xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.freeTurn( this, new Throwable() );
			//or with its own clock gone on: a turn paid for (a mob's bite, after its animation)
			} else if (xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.tracing && time > now) {
				xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.paidTurn();
			}
		}
	}

	//used to cancel a prior next call to ensure that acting does not progress while something is happening
	//(which we'll then call next() again at the end of)
	//Currently this is only used to solve a weird interaction between fury and time freeze
	//because fury spends time at the start of the hit chain instead of at the end.
	public void cancelNext(){
		if (current == null){
			current = this;
		}
	}

	public static boolean processing(){
		return current != null;
	}

	public static int curActorPriority() {
		return current != null ? current.actPriority() : HERO_PRIO;
	}
	
	public static boolean keepActorThreadAlive = true;
	
	public static void process() {
		long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
		processImpl();
		xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "Actor.process (a full turn loop)", t );
	}

	private static void processImpl() {
		
		boolean doNext;
		boolean interrupted = false;

		do {
			
			current = null;
			//and only while a game scene is up: woken on the title, a new game's hero select or a
			//level loading (a co-op player's input or leaving, NetManager.wakeActorThread), this
			//loop played the game left behind, with no hero (Comfy.check) and every char's sprite
			//gone with its scene (Mob.act)
			if (!interrupted && !Game.switchingScene()
					&& xyz.gabriwar.warpedpixeldungeon.scenes.GameScene.running()) {
				float earliest = Float.MAX_VALUE;

				synchronized (Actor.class) {
					for (Actor actor : all) {

						//some actors will always go before others if time is equal.
						if (actor.time < earliest ||
								actor.time == earliest && (current == null || actor.actPriority() > current.actPriority())) {
							earliest = actor.time;
							current = actor;
						}

					}
				}
			}

			if  (current != null) {

				now = current.time;
				Actor acting = current;
				xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.turn( acting, now );
				xyz.gabriwar.warpedpixeldungeon.debug.CrashContext.begin( acting, now,
						acting instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero
								&& ((xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) acting).curAction != null
								? ((xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) acting).curAction.getClass() : null );

				if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isHost()) {
					String tag = acting.getClass().getSimpleName();
					int pos = acting instanceof Char ? ((Char) acting).pos : -1;
					xyz.gabriwar.warpedpixeldungeon.net.NetManager.log("[NET-HOST] Actor.pick id=" + acting.id() + " " + tag
							+ " pos=" + pos + " time=" + acting.time);
				}

				if (acting instanceof Char && ((Char) acting).sprite != null) {
					// If it's character's turn to act, but its sprite
					// is moving, wait till the movement is over
					try {
						synchronized (((Char)acting).sprite) {
							if (((Char)acting).sprite.isMoving) {
								xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.spriteWait( true );
								if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isHost()) {
									xyz.gabriwar.warpedpixeldungeon.net.NetManager.log("[NET-HOST] Actor waiting for sprite of id="
											+ acting.id());
								}
								((Char) acting).sprite.wait();
								if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isHost()) {
									xyz.gabriwar.warpedpixeldungeon.net.NetManager.log("[NET-HOST] Actor sprite-wait done id="
											+ acting.id());
								}
							}
						}
					} catch (InterruptedException e) {
						interrupted = true;
					}
					xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.spriteWait( false );
				}

				interrupted = interrupted || Thread.interrupted();

				if (interrupted){
					doNext = false;
					current = null;
				} else {
					long actStart = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.enabled ? System.nanoTime() : 0L;
					xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.act( true );
					try {
						doNext = acting.act();
					} finally {
						xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.act( false );
					}
					if (actStart != 0L) xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.actorActed( acting, System.nanoTime() - actStart );
					xyz.gabriwar.warpedpixeldungeon.debug.CrashContext.end( acting.time, doNext );
					//one that went on still scheduled with its clock where it was (one that took itself
					//off the loop, a buff ending, owes nothing)
					if (doNext && acting.time == now && xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.tracing) {
						boolean scheduled;
						synchronized (Actor.class) {
							scheduled = all.contains( acting );
						}
						if (scheduled) xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.freeAct( acting );
					//one that went on with its own clock past the game's paid for its turn
					} else if (doNext && acting.time > now && xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.tracing) {
						xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.paidTurn();
					}
					if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isHost()) {
						xyz.gabriwar.warpedpixeldungeon.net.NetManager.log("[NET-HOST] Actor.act id=" + acting.id()
								+ " doNext=" + doNext);
					}
					if (doNext && (Dungeon.hero == null || !Dungeon.hero.isAlive())) {
						doNext = false;
						current = null;
					}
				}
			} else {
				doNext = false;
			}

			if (!doNext){
				synchronized (Thread.currentThread()) {
					
					interrupted = interrupted || Thread.interrupted();
					
					if (interrupted){
						current = null;
						interrupted = false;
					}

					//broadcast state to spectators when the game pauses for hero input
					if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isHost()) {
						xyz.gabriwar.warpedpixeldungeon.net.NetManager.broadcastGameState();
					}

					//a hero who kept his turn ready() waits on his player: whatever the clock
					//does meanwhile, the game is not stuck (FreezeWatchdog)
					//read once: another thread can null current between the check and the read
					//(1 report, 11371: NPE on Hero.ready)
					Actor waiting = current;
					if (waiting instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero
							&& ((xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) waiting).ready) {
						xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.playerWait();
					}

					//signals to the gamescene that actor processing is finished for now
					Thread.currentThread().notify();
					
					try {
						Thread.currentThread().wait();
					} catch (InterruptedException e) {
						interrupted = true;
					}
				}
			}

		} while (keepActorThreadAlive);
	}
	
	public static void add( Actor actor ) {
		add( actor, now );
	}
	
	public static void addDelayed( Actor actor, float delay ) {
		add( actor, now + Math.max(delay, 0) );
	}
	
	private static synchronized void add( Actor actor, float time ) {
		
		if (all.contains( actor )) {
			return;
		}

		ids.put( actor.id(),  actor );

		all.add( actor );
		actor.time += time;
		actor.onAdd();
		
		if (actor instanceof Char) {
			Char ch = (Char)actor;
			chars.add( ch );
			for (Buff buff : ch.buffs()) {
				add(buff);
			}
		}
	}
	
	public static synchronized void remove( Actor actor ) {
		
		if (actor != null) {
			all.remove( actor );
			chars.remove( actor );
			actor.onRemove();

			if (actor.id > 0) {
				ids.remove( actor.id );
			}
		}
	}

	//'freezes' a character in time for a specified amount of time
	//USE CAREFULLY! Manipulating time like this is useful for some gameplay effects but is tricky
	public static void delayChar( Char ch, float time ){
		ch.spendConstant(time);
		for (Buff b : ch.buffs()){
			b.spendConstant(time);
		}
	}
	
	public static synchronized Char findChar( int pos ) {
		for (Char ch : chars){
			if (ch.pos == pos) {
				// Net MP: heroes parked at an exit are functionally off-map —
				// invisible, untargetable, no pathfinding collision. Pretend
				// they aren't there so other actors can step onto the stairs.
				if (ch instanceof xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero
						&& ((xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero) ch).atExit) {
					continue;
				}
				return ch;
			}
		}
		return null;
	}

	public static synchronized Actor findById( int id ) {
		return ids.get( id );
	}

	public static synchronized HashSet<Actor> all() {
		return new HashSet<>(all);
	}

	public static synchronized HashSet<Char> chars() { return new HashSet<>(chars); }
}
