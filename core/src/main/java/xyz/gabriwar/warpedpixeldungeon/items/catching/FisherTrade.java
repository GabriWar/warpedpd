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

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.Settler;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.Shopkeeper;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.town.TownLedger;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.windows.WndFisher;
import com.watabou.noosa.Game;

/**
 * The villages' fishers (a settler of the trade VillageRoutine.Role.FISHER, with water to fish):
 * spoken to, one tells the hero what is on his mind and trades (WndFisher) - he buys every raw fish
 * the hero carries at BUYS_AT its worth, and sells a fishing rod and earthworms by the handful, at
 * prices the town's scale steps up with the deepest floor reached (TownLedger.scaled). The host's own
 * hero's: a co-op guest's settlers only chat, as they always have.
 */
public final class FisherTrade {

	private FisherTrade(){}

	/** A rod's price and a handful of worms', before the town's scale; how many worms a handful is. */
	public static final int ROD = 80, WORMS = 15, HANDFUL = 5;
	/** What a fisher pays for a raw fish over its worth. */
	public static final float BUYS_AT = 1.5f;

	public static int rodPrice(){
		return TownLedger.scaled( ROD );
	}

	public static int wormsPrice(){
		return TownLedger.scaled( WORMS );
	}

	/** What the fishers pay over that again for the fish they want today (wanted). */
	public static final float WANTED = 2f;

	/** The fish every fisher wants today, by the run's seed and the day: an ordinary fish of the
	 *  open waters, never a legend nor one of the lava's. */
	public static FishSpecies wanted( long seed, int day ){
		java.util.ArrayList<FishSpecies> plain = new java.util.ArrayList<>();
		for (FishSpecies f : FishSpecies.values()){
			if (!f.legend() && !f.livesIn( FishingWaters.Kind.LAVA ) && !f.livesIn( FishingWaters.Kind.CAVE )) plain.add( f );
		}
		long h = (seed ^ 0xF15E4A17EDL) * 0x9E3779B97F4A7C15L + day * 0xC2B2AE3D27D4EB4FL;
		h ^= h >>> 31;
		return plain.get( (int) Math.floorMod( h, (long) plain.size() ) );
	}

	/** Today's. */
	public static FishSpecies wanted(){
		return wanted( Dungeon.seed, xyz.gabriwar.warpedpixeldungeon.actors.WorldClock.day() );
	}

	/** What a fisher pays for one stack of raw fish. */
	public static int offerFor( Item fish ){
		float pays = BUYS_AT;
		if (fish instanceof CaughtFish && ((CaughtFish) fish).species == wanted()) pays *= WANTED;
		return Math.round( fish.value() * pays );
	}

	/** Which way the nearest volcano lies from the hero and how far, as a fisher tells it; null when
	 *  he knows of none within RUMOUR sectors (or off the surface). */
	public static final int RUMOUR = 10;

	public static String volcanoRumour( Hero hero ){
		if (!(Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel)) return null;
		xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel ow = (xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level;
		int wx = ow.worldX() + hero.pos % ow.width(), wy = ow.worldY() + hero.pos / ow.width();
		java.util.ArrayList<xyz.gabriwar.warpedpixeldungeon.levels.overworld.Volcanoes.Place> near =
				xyz.gabriwar.warpedpixeldungeon.levels.overworld.Volcanoes.near( ow.worldSeed(), wx, wy, RUMOUR );
		if (near.isEmpty()) return null;
		int dx = near.get( 0 ).cx - wx, dy = near.get( 0 ).cy - wy;
		int paces = (int) Math.round( Math.sqrt( (double) dx * dx + (double) dy * dy ) / 10.0 ) * 10;
		return xyz.gabriwar.warpedpixeldungeon.messages.Messages.get( FisherTrade.class, "volcano", paces,
				xyz.gabriwar.warpedpixeldungeon.messages.Messages.get( xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.Traveller.class,
						"dir_" + xyz.gabriwar.warpedpixeldungeon.levels.overworld.RoadTraffic.compass( dx, dy ) ) );
	}

	/** How many raw fish the hero carries, all told. */
	public static int fishCount( Hero hero ){
		int n = 0;
		if (hero != null) for (CaughtFish f : hero.belongings.getAllItems( CaughtFish.class )) n += f.quantity();
		return n;
	}

	/** What a fisher pays for every raw fish the hero carries. */
	public static int fishOffer( Hero hero ){
		int gold = 0;
		if (hero != null) for (CaughtFish f : hero.belongings.getAllItems( CaughtFish.class )) gold += offerFor( f );
		return gold;
	}

	/** Settler.interact: a fisher at his trade talks (his line) and opens his trade. Any thread. */
	public static void offer( final Settler fisher, final String line ){
		Game.runOnRenderThread( () -> GameScene.show( new WndFisher( fisher, line ) ) );
	}

	/** Every raw fish the hero carries sold to the fisher: the gold paid. Render thread (his window). */
	public static int sellFish( Hero hero ){
		int gold = 0;
		for (CaughtFish f : hero.belongings.getAllItems( CaughtFish.class )){
			gold += offerFor( f );
			f.detachAll( hero.belongings.backpack );
		}
		if (gold > 0) Shopkeeper.paySale( hero, gold );
		return gold;
	}

	/** One of the fisher's goods bought: false when the hero cannot pay. Into the pack, or at his feet. */
	public static boolean buy( Hero hero, Item item, int price ){
		if (Dungeon.gold < price) return false;
		Dungeon.gold -= price;
		SpatialSound.play( Assets.Sounds.GOLD, hero, 0.8f, 1f );
		if (!item.collect( hero.belongings.backpack )){
			Heap h = Dungeon.level.drop( item, hero.pos );
			if (h.sprite != null) h.sprite.drop();
		}
		return true;
	}
}
