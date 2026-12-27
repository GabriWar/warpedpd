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
 * Rat King Adventure
 * Copyright (C) 2021-2026 Trashbox Bobylev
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

package xyz.gabriwar.warpedpixeldungeon.levels;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.RatKingBoss;
import xyz.gabriwar.warpedpixeldungeon.effects.CellEmitter;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.FlameParticle;
import xyz.gabriwar.warpedpixeldungeon.effects.particles.ShadowParticle;
import xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition;
import xyz.gabriwar.warpedpixeldungeon.levels.painters.Painter;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * The rat king's court, laid out as Rat King Adventure builds it (levels/RatBossLevel): five
 * stepped chambers climbing out of the dark toward a raised platform, statue debris and standing
 * water everywhere, and his throne pocket at the north of the platform. He spawns there the
 * moment the hero is a couple of steps into the hall, and the way in is snuffed out behind him.
 *
 * The depth is 39, off the normal 1..26 chain, so the floor he was met on is left untouched.
 * Entry and exit both travel through InterlevelScene's RETURN mode, which needs no matching
 * transition on the other side: RatKing.startBossFight() remembers where the king was met in
 * the statics below, and every stairway here (the way in, and the throne once he falls) sends
 * the hero back there (activateTransition).
 */
public class RatKingBossLevel extends Level {

	public static final int DEPTH = 39;

	//where the hero came from. Set by RatKing.startBossFight() before the switch, and put in
	//the bundle so that a save taken in the hall still knows the way home
	public static int returnDepth = 5;
	public static int returnBranch = 0;
	public static int returnPos = -1;

	private static final int WIDTH = 40;
	private static final int HEIGHT = 40;

	private static final int ROOM_LEFT		= WIDTH / 2 - 4;
	private static final int ROOM_RIGHT		= WIDTH / 2 + 4;
	private static final int ROOM_TOP		= 8;
	private static final int ROOM_BOTTOM	= ROOM_TOP + 8;

	private int exitCell;
	private boolean bossSpawned = false;

	{
		color1 = 0x801500;
		color2 = 0xa68521;

		viewDistance = 8;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
	}

	private static final String EXIT_CELL		= "exitCell";
	private static final String BOSS_SPAWNED	= "bossSpawned";
	private static final String RETURN_DEPTH	= "returnDepth";
	private static final String RETURN_BRANCH	= "returnBranch";
	private static final String RETURN_POS		= "returnPos";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(EXIT_CELL, exitCell);
		bundle.put(BOSS_SPAWNED, bossSpawned);
		bundle.put(RETURN_DEPTH, returnDepth);
		bundle.put(RETURN_BRANCH, returnBranch);
		bundle.put(RETURN_POS, returnPos);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		exitCell = bundle.getInt(EXIT_CELL);
		bossSpawned = bundle.getBoolean(BOSS_SPAWNED);
		returnDepth = bundle.getInt(RETURN_DEPTH);
		returnBranch = bundle.getInt(RETURN_BRANCH);
		returnPos = bundle.getInt(RETURN_POS);
	}

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		//five stepped chambers: the outer ones short, the middle ones towering
		for (int i = 0; i < 5; i++) {

			int top;
			int bottom;

			if (i == 0 || i == 4){
				top = Random.IntRange(ROOM_TOP-1, ROOM_TOP+3);
				bottom = Random.IntRange(ROOM_BOTTOM+2, ROOM_BOTTOM+6);
			} else if (i == 1 || i == 3){
				top = Random.IntRange(ROOM_TOP-5, ROOM_TOP-1);
				bottom = Random.IntRange(ROOM_BOTTOM+6, ROOM_BOTTOM+10);
			} else {
				top = Random.IntRange(ROOM_TOP-6, ROOM_TOP-3);
				bottom = Random.IntRange(ROOM_BOTTOM+8, ROOM_BOTTOM+12);
			}

			Painter.fill(this, 4 + i * 5, top, 5, bottom - top + 1, Terrain.EMPTY);

			if (i == 2) {
				int entrance = (6 + i * 5) + (bottom - 1) * width();
				transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
			}
		}

		//statue debris standing in the chambers
		boolean[] patch = Patch.generate(width, height, 0.10f, 0, true);
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && patch[i]) {
				map[i] = Terrain.STATUE;
			}
		}

		map[entrance()] = Terrain.ENTRANCE;

		//the platform itself, cleared of debris
		Painter.fill(this, ROOM_LEFT-1, ROOM_TOP-1, 11, 11, Terrain.EMPTY );

		//standing water pooling over the flagstones
		patch = Patch.generate(width, height, 0.20f, 3, true);
		for (int i = 0; i < length(); i++) {
			if ((map[i] == Terrain.EMPTY || map[i] == Terrain.STATUE) && patch[i]) {
				map[i] = Terrain.WATER;
			}
		}

		//cracked flagstones here and there
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(4) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		//the raised dais, dressed in the halls' own stone
		Painter.fill(this, ROOM_LEFT, ROOM_TOP, 9, 9, Terrain.EMPTY_SP );

		Painter.fill(this, ROOM_LEFT, ROOM_TOP, 9, 2, Terrain.WALL_DECO );
		Painter.fill(this, ROOM_LEFT, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );
		Painter.fill(this, ROOM_RIGHT-1, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );

		//his throne pocket, carved into the north of the dais
		Painter.fill(this, ROOM_LEFT+3, ROOM_TOP+2, 3, 4, Terrain.EMPTY );

		exitCell = width/2 + ((ROOM_TOP+1) * width);

		//basic version of building flag maps for the pathfinder test
		for (int i = 0; i < length; i++){
			passable[i]	= ( Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}

		//ensures a path to the throne exists
		return (PathFinder.getStep(entrance(), exitCell, passable) != -1);
	}

	@Override
	protected void createMobs() {
		//the king spawns once the hero is a couple of steps in, see occupyCell
	}

	@Override
	protected void createItems() {
		//nothing to find in here: the court holds the king and nothing else
	}

	@Override
	public void occupyCell(Char ch) {
		super.occupyCell(ch);

		//a couple of steps in, the way behind is snuffed out and he rises at the throne
		if (!locked && !bossSpawned && ch == Dungeon.hero
				&& Dungeon.level.distance(ch.pos, entrance()) >= 2){
			seal();
		}
	}

	//RKA seals the court when the hero is inside: the floor locks, the door burns shut and the
	//king steps out of his throne, with the boss track locking in behind him
	@Override
	public void seal() {
		if (locked) return;
		super.seal();

		set(entrance(), Terrain.EMPTY_SP);
		bossSpawned = true;

		RatKingBoss boss = new RatKingBoss();
		boss.pos = exitCell + width*3;
		GameScene.add(boss);

		GameScene.updateMap(entrance());
		CellEmitter.get(entrance()).start(FlameParticle.FACTORY, 0.1f, 10);
		Dungeon.observe();

		Music.INSTANCE.play(Assets.Music.SEWERS_BOSS, true);
	}

	@Override
	public void unseal() {
		if (!locked) return;
		super.unseal();

		set(entrance(), Terrain.ENTRANCE);
		GameScene.updateMap(entrance());

		//the throne opens: the collar cell becomes a second way home (RKA widens it the same way)
		set(exitCell, Terrain.EXIT);
		GameScene.updateMap(exitCell);
		if (getTransition(exitCell) == null){
			LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_ENTRANCE);
			exit.top--;
			exit.left--;
			exit.right++;
			transitions.add(exit);
		}

		CellEmitter.get(exitCell - 1).burst(ShadowParticle.UP, 25);
		CellEmitter.get(exitCell).burst(ShadowParticle.UP, 100);
		CellEmitter.get(exitCell + 1).burst(ShadowParticle.UP, 25);

		Dungeon.observe();

		Music.INSTANCE.end();
	}

	//every stairway here leads back to the floor the king was met on, the way he brought the hero
	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (locked){
			return false;
		}

		beforeTransition();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = returnDepth;
		InterlevelScene.returnBranch = returnBranch;
		InterlevelScene.returnPos = returnPos;
		Game.switchScene(InterlevelScene.class);
		return true;
	}

	//RKA reads the hall's tiles off the sewers' own wording, and lets the base class name the rest
	@Override
	public String tileName(int tile) {
		switch (tile){
			case Terrain.WATER:
				return Messages.get(SewerLevel.class, "water_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile){
			case Terrain.WATER:
				return Messages.get(this, "water_desc");
			case Terrain.STATUE:
				return Messages.get(this, "statue_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(SewerLevel.class, "bookshelf_desc");
			default:
				return super.tileDesc(tile);
		}
	}
}
