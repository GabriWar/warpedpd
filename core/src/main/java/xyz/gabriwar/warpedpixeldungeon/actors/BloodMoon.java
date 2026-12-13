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
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.BloodHunter;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.LockedFloor;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.items.Generator;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.CrimsonPhase;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.RegularLevel;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

/**
 * The blood moon as an event. The red moon itself is the sky's lunar eclipse
 * (ClimateManager: the tint, BloodMoonBuff on the hero); this is what makes it come and
 * what comes with it.
 *
 * It rises by itself on one night in ten, at nightfall, and at most once a season; a
 * blood obelisk that has drunk its fill calls it down whatever the season (RitualSite).
 * However the moon went red - the sky's own rare eclipse counts too - a hunt follows:
 * HUNT_DELAY turns later one of the floor's own monsters comes for the hero wearing the
 * hunter's mark (BloodHunter). Killed before the moon clears, it leaves the Crimson Phase
 * the first time in a run and a ring after that. A floor with no monsters of its own, a
 * boss floor or a sealed one holds the hunt off until the hero stands somewhere it can
 * be run; a moon that clears first ends it.
 */
public class BloodMoon {

	public static final float NIGHTLY_CHANCE = 0.10f;
	public static final int DURATION = 400;
	public static final int HUNT_DELAY = 50;

	//year * 4 + season of the last moon that rose by itself
	private static int lastSeason = -1;
	//turns until the hunter comes; -1 when no hunt is waiting
	private static int huntIn = -1;
	private static boolean wasRed = false;
	//the Crimson Phase has been won this run
	private static boolean claimed = false;

	public static void initForRun(){
		lastSeason = -1;
		huntIn = -1;
		wasRed = false;
		claimed = false;
	}

	private static int seasonKey(){
		return GameCalendar.year() * 4 + GameCalendar.seasonIndex();
	}

	/** Called as night falls (DayNightCycle.onPhaseChange). */
	public static void onNightfall(){
		if (ClimateManager.isLunarEclipse() || seasonKey() == lastSeason) return;
		//the day's own dice, as the sky's other rare events have: the game's are left alone
		int day = Dungeon.calendarStartDay + Dungeon.cycleTurn / DayNightCycle.FULL_CYCLE;
		java.util.Random rng = new java.util.Random( Dungeon.seed ^ (day * 0x2545F4914F6CDD1DL) );
		if (rng.nextFloat() >= NIGHTLY_CHANCE) return;
		lastSeason = seasonKey();
		ClimateManager.startLunarEclipse( DURATION );
	}

	/** The obelisk's call: the moon goes red now, unless it already is. */
	public static void call(){
		if (!ClimateManager.isLunarEclipse()) ClimateManager.startLunarEclipse( DURATION );
	}

	/** Called every hero turn, after the sky has moved (DayNightCycle.onHeroTurn). */
	public static void onHeroTurn(){
		boolean red = ClimateManager.isLunarEclipse();
		if (red && !wasRed){
			huntIn = HUNT_DELAY;
			GLog.n( Messages.get( BloodMoon.class, "herald" ) );
		}
		wasRed = red;
		if (!red){
			huntIn = -1;
			return;
		}
		if (huntIn > 0) huntIn--;
		if (huntIn == 0 && sendHunter()) huntIn = -1;
	}

	private static boolean sendHunter(){
		Level level = Dungeon.level;
		if (!(level instanceof RegularLevel) || Dungeon.bossLevel() || Dungeon.hero == null
				|| Dungeon.hero.buff( LockedFloor.class ) != null) return false;
		Mob hunter = level.createMob();
		if (hunter == null) return false;
		int cell = level.randomRespawnCell( hunter );
		if (cell == -1) return false;
		hunter.pos = cell;
		Buff.affect( hunter, BloodHunter.class );
		hunter.state = hunter.HUNTING;
		GameScene.add( hunter );
		hunter.beckon( Dungeon.hero.pos );
		GLog.n( Messages.get( BloodMoon.class, "hunt" ) );
		return true;
	}

	/** The marked monster died under the red moon (BloodHunter.detach). */
	public static void hunterSlain( int cell ){
		Item prize;
		if (!claimed){
			claimed = true;
			prize = new CrimsonPhase();
		} else {
			prize = Generator.random( Generator.Category.RING );
		}
		Heap heap = Dungeon.level.drop( prize, cell );
		if (heap.sprite != null) heap.sprite.drop();
		GLog.p( Messages.get( BloodMoon.class, "slain" ) );
	}

	// ---------------------------------------------------------------- save

	private static final String SEASON  = "blood_moon_season";
	private static final String HUNT    = "blood_moon_hunt";
	private static final String RED     = "blood_moon_red";
	private static final String CLAIMED = "blood_moon_claimed";

	public static void storeInBundle( Bundle bundle ){
		bundle.put( SEASON, lastSeason );
		bundle.put( HUNT, huntIn );
		bundle.put( RED, wasRed );
		bundle.put( CLAIMED, claimed );
	}

	public static void restoreFromBundle( Bundle bundle ){
		initForRun();
		if (!bundle.contains( SEASON )) return;
		lastSeason = bundle.getInt( SEASON );
		huntIn = bundle.getInt( HUNT );
		wasRed = bundle.getBoolean( RED );
		claimed = bundle.getBoolean( CLAIMED );
	}
}
