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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.effects.CellEmitter;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.ShadowParticle;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.warped.WarpedRooms;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.sprites.PactShadeSprite;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * What the pact altar sends for its gold (RitualSite.PACT): a shade that fights at the
 * hero's side and follows them down the stairs. It is the night's, and goes with it: the
 * first turn it takes that is not night is its last. Its strength is the floor's it was
 * bought on, and stays that.
 */
public class PactShade extends Mob {

	private int threat = WarpedRooms.threat();

	{
		spriteClass = PactShadeSprite.class;

		alignment = Alignment.ALLY;
		intelligentAlly = true;
		state = WANDERING;

		flying = true;
		EXP = 0;
		maxLvl = -2;

		properties.add( Property.UNDEAD );
		properties.add( Property.INORGANIC );

		setStats();
		HP = HT;
	}

	private void setStats(){
		HT = 12 + threat * 4;
		defenseSkill = 4 + threat;
	}

	@Override
	protected boolean act(){
		if (!DayNightCycle.isNight()){
			if (Dungeon.level.heroFOV[pos]){
				CellEmitter.get( pos ).burst( ShadowParticle.UP, 8 );
				GLog.w( Messages.get( this, "dawn" ) );
			}
			die( null );
			return true;
		}
		return super.act();
	}

	@Override
	public int damageRoll(){
		return Random.NormalIntRange( 1 + threat / 2, 4 + threat );
	}

	@Override
	public int attackSkill( Char target ){
		return 10 + threat;
	}

	@Override
	public int drRoll(){
		return super.drRoll() + Random.NormalIntRange( 0, threat / 3 );
	}

	private static final String THREAT = "threat";

	@Override
	public void storeInBundle( Bundle bundle ){
		super.storeInBundle( bundle );
		bundle.put( THREAT, threat );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ){
		super.restoreFromBundle( bundle );
		threat = bundle.getInt( THREAT );
		setStats();
	}
}
