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

package xyz.gabriwar.warpedpixeldungeon.actors;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.net.NetManager;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;

/**
 * The world's heartbeat: one tick of the day/night cycle, the weather, the plants and the
 * towns (DayNightCycle.onHeroTurn) for every whole turn of game time, however many steps
 * a hero fits into it. It used to run once per Hero.act(), so a hero in haste (a ring, a
 * swiftness armor, a horse, a road) wore the days away faster than he walked, and in a
 * party the world went at the pace of whichever hero was the host's.
 *
 * It is not a Char and not a Buff, so nothing acts on it: no damage, no slow, no
 * paralysis, no time freeze (which only holds a Char's own clock: while every hero is
 * frozen the world's clock stands still with it). It is never saved: Actor.init() puts a
 * fresh one on every floor, and Dungeon.cycleTurn, which it moves, is what the save keeps.
 *
 * It acts just ahead of the heroes on a turn it shares with them (HERO_PRIO + 1), where
 * the per-act tick used to stand, and ahead of the blobs, mobs and buffs.
 */
public class WorldTick extends Actor {

	{
		actPriority = HERO_PRIO + 1;
	}

	@Override
	protected boolean act() {
		//always paid for, or the actor loop would spin on it: a turn's tick is never skipped
		//for a failure inside it, either, that is only reported
		spend( TICK );

		if (!NetManager.isNetClient() && Dungeon.hero != null && Dungeon.level != null) {
			try {
				DayNightCycle.onHeroTurn();

				// Thermal diffusion: decay and spread persistent tile heat
				long tHeat = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
				TileTemperature.stepDiffusion( Dungeon.level );
				xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "TileTemperature.stepDiffusion", tHeat );
			} catch (RuntimeException e) {
				GLog.n( "World tick failed: " + e );
				e.printStackTrace();
			}
		}
		return true;
	}

	/** Put one on the floor being entered: Actor.init() calls it after the level's actors. */
	public static void install() {
		if (NetManager.isNetClient()) return;
		//one only: an init that was not preceded by a clear would otherwise run the world twice
		//as fast. A clock left from before the clear is not in the set any more and is replaced.
		if (clock != null && all().contains( clock )) return;
		clock = new WorldTick();
		add( clock );
	}

	private static WorldTick clock;
}
