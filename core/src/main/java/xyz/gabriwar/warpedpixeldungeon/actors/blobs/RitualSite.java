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

package xyz.gabriwar.warpedpixeldungeon.actors.blobs;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.BloodMoon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.PitFavour;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.PactShade;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.effects.CellEmitter;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.BloodParticle;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.ShadowParticle;
import xyz.gabriwar.warpedpixeldungeon.items.Ankh;
import xyz.gabriwar.warpedpixeldungeon.items.EquipableItem;
import xyz.gabriwar.warpedpixeldungeon.items.Gold;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.wands.Wand;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.warped.WarpedRooms;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.tiles.WarpedRoomTiles;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

/**
 * The thing a ritual room is built around. It marks one cell and, every turn after dark,
 * asks whether what the ritual wants is physically there - it never looks at what the
 * hero did:
 *
 *   bone     an unblessed ankh lies on the skull pile: the dead bless it
 *   pact     a hundred gold a chapter (pactPrice) lies on the altar: it is taken, and a shade
 *            (two on Shadowday) fights for the hero until dawn
 *   pit      a weapon, armor, ring, artifact or wand lies on the pit's mouth: it is
 *            swallowed, and the next kills drop more (PitFavour; a cursed gift pays more)
 *   obelisk  the hero has bled beside it - a fifth of their health, lost while standing
 *            next to the stone: it calls the blood moon down (BloodMoon)
 *
 * Nothing answers by day. The first time an offering lies there under the wrong sky the
 * site says so, once, and no more than that. A ritual answers once; the lit face of its
 * tile is the record of it.
 *
 * A marked cell holds the ritual's kind (1-4); ten more once it has answered.
 */
public class RitualSite extends Blob {

	public static final int BONE = 1, PACT = 2, PIT = 3, OBELISK = 4;
	private static final int SPENT = 10;

	public static final int PIT_KILLS = 5, PIT_KILLS_CURSED = 8;

	{
		//after everyone has moved and dropped what they will this turn
		actPriority = MOB_PRIO - 1;
	}

	//the obelisk's cup: what it has drunk, and the health of whoever stands by it
	private int blood = 0;
	private int watched = -1, watchedHP = 0;
	//the "not yet" line has been said here
	private boolean hinted = false;

	/** gold the pact costs: a hundred on the first chapter's floors, a hundred more each chapter */
	public static int pactPrice(){
		return 100 * (WarpedRooms.threat() / 5 + 1);
	}

	@Override
	protected void evolve(){
		boolean night = DayNightCycle.isNight();
		int cell;
		for (int i = area.top - 1; i <= area.bottom; i++){
			for (int j = area.left - 1; j <= area.right; j++){
				cell = j + i * Dungeon.level.width();
				if (!Dungeon.level.insideMap( cell )) continue;
				int v = cur[cell];
				if (v > 0 && v < SPENT){
					if (v == OBELISK){
						if (drink( cell, night )) v += SPENT;
					} else if (offering( v, cell ) != null){
						if (night){
							answer( v, cell );
							v += SPENT;
						} else if (!hinted){
							hinted = true;
							if (Dungeon.level.heroFOV[cell]) GLog.i( Messages.get( this, "not_yet" ) );
						}
					}
				}
				off[cell] = v;
				volume += v;
			}
		}
	}

	/** has the ritual on this cell been done */
	public boolean spent( int cell ){
		return cur != null && cur[cell] >= SPENT;
	}

	//what on the cell this ritual would take, if anything
	private static Item offering( int kind, int cell ){
		Heap heap = Dungeon.level.heaps.get( cell );
		if (heap == null || heap.type != Heap.Type.HEAP) return null;
		for (Item item : heap.items){
			switch (kind){
				case BONE:
					if (item instanceof Ankh && !((Ankh) item).isBlessed()) return item;
					break;
				case PACT:
					if (item instanceof Gold && item.quantity() >= pactPrice()) return item;
					break;
				case PIT:
					if ((item instanceof EquipableItem || item instanceof Wand) && !item.unique) return item;
					break;
			}
		}
		return null;
	}

	private void answer( int kind, int cell ){
		Heap heap = Dungeon.level.heaps.get( cell );
		Item item = offering( kind, cell );
		Hero hero = nearestHero( cell );
		switch (kind){
			case BONE:
				heap.remove( item );
				((Ankh) item).bless();
				Heap blessed = Dungeon.level.drop( item, cell );
				if (blessed.sprite != null) blessed.sprite.drop();
				break;
			case PACT: {
				int price = pactPrice();
				if (item.quantity() > price){
					item.quantity( item.quantity() - price );
				} else {
					heap.remove( item );
				}
				int shades = GameCalendar.weekday() == GameCalendar.Weekday.SHADOWDAY ? 2 : 1;
				for (int n = 0; n < shades; n++) summonShade( cell );
				break;
			}
			case PIT:
				heap.remove( item );
				if (hero != null){
					Buff.affect( hero, PitFavour.class ).grant( item.cursed ? PIT_KILLS_CURSED : PIT_KILLS );
				}
				break;
		}
		done( kind, cell, kind == PIT ? BloodParticle.FACTORY : ShadowParticle.UP );
	}

	private static void summonShade( int altar ){
		for (int ofs : PathFinder.NEIGHBOURS8){
			int at = altar + ofs;
			if (!Dungeon.level.insideMap( at ) || Dungeon.level.solid[at] || Actor.findChar( at ) != null) continue;
			PactShade shade = new PactShade();
			shade.pos = at;
			GameScene.add( shade );
			if (Dungeon.level.heroFOV[at]) CellEmitter.get( at ).burst( ShadowParticle.CURSE, 8 );
			return;
		}
	}

	//the obelisk: counts what the hero beside it loses, and answers when it has had enough
	private boolean drink( int cell, boolean night ){
		Hero by = null;
		for (int ofs : PathFinder.NEIGHBOURS8){
			Char ch = Actor.findChar( cell + ofs );
			if (ch instanceof Hero && ch.isAlive()){
				by = (Hero) ch;
				break;
			}
		}
		if (by == null || !night){
			watched = -1;
			return false;
		}
		if (watched == by.id() && by.HP < watchedHP){
			blood += watchedHP - by.HP;
			if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( BloodParticle.FACTORY, 4 );
		}
		watched = by.id();
		watchedHP = by.HP;
		if (blood < Math.max( 8, by.HT / 5 )) return false;

		done( OBELISK, cell, BloodParticle.FACTORY );
		BloodMoon.call();
		return true;
	}

	private void done( int kind, int cell, com.watabou.noosa.particles.Emitter.Factory fx ){
		WarpedRoomTiles.flip( Dungeon.level, cell, true );
		if (Dungeon.level.heroFOV[cell]) CellEmitter.get( cell ).burst( fx, 14 );
		SpatialSound.play( Assets.Sounds.CURSED, cell, 0.8f, 0.7f );
		GLog.h( Messages.get( this, "done_" + kind ) );
	}

	private static Hero nearestHero( int cell ){
		Hero best = null;
		for (Char ch : Actor.chars()){
			if (!(ch instanceof Hero) || !ch.isAlive()) continue;
			if (best == null || Dungeon.level.distance( cell, ch.pos ) < Dungeon.level.distance( cell, best.pos )){
				best = (Hero) ch;
			}
		}
		if (best == null && Dungeon.hero != null && Dungeon.hero.isAlive()) best = Dungeon.hero;
		return best;
	}

	private static final String BLOOD  = "blood";
	private static final String HINTED = "hinted";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( BLOOD, blood );
		bundle.put( HINTED, hinted );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		blood = bundle.getInt( BLOOD );
		hinted = bundle.getBoolean( HINTED );
	}
}
