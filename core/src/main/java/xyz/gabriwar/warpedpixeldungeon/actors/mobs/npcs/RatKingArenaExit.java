/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Rat King Adventure, Copyright (C) 2023-2026 Trashbox Bobylev, GPL-3.0-or-later.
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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.RatKingBossLevel;
import xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.PortalGateSprite;
import com.watabou.noosa.Game;

/**
 * The way out of the rat king's arena: standing on it and touching it takes the hero back to
 * the floor he was met on, through InterlevelScene's RETURN mode (which needs no transition on
 * the other side, only the depth/position remembered by RatKingBossLevel).
 */
public class RatKingArenaExit extends NPC {

	{
		spriteClass = PortalGateSprite.class;
		alignment = Alignment.NEUTRAL;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}

		Level.beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = RatKingBossLevel.returnDepth;
		InterlevelScene.returnBranch = RatKingBossLevel.returnBranch;
		InterlevelScene.returnPos = RatKingBossLevel.returnPos;
		Game.switchScene( InterlevelScene.class );

		return true;
	}
}
