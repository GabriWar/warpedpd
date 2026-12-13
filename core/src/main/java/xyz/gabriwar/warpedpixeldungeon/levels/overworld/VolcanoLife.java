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

package xyz.gabriwar.warpedpixeldungeon.levels.overworld;

import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Fire;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Burning;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.materials.Obsidian;
import xyz.gabriwar.warpedpixeldungeon.journal.GuideGraph;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.net.NetManager;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;

import java.util.ArrayList;

/**
 * What happens at the volcanoes (Volcanoes), on the host's steps over the surface (tick) and on
 * every hero's own turn (onHeroTurn):
 *
 *   - a volcano is FOUND the first time its crater has been seen: a line to the heroes near it and
 *     the guide's page;
 *   - OBSIDIAN: every OBSIDIAN_DAYS world days the crater has thrown out one to three shards, lying on
 *     its scorched ring (none while shards still lie there);
 *   - it SPITS: while a hero is on its ground, one host step in SPIT_ODDS a gout of fire lands on a
 *     cell of the scorched ring or the ash within SPIT_REACH of him and burns there a few turns;
 *   - SCORCHED: a hero who ends a turn beside open lava catches fire, unless fire cannot burn him.
 */
public final class VolcanoLife {

	private VolcanoLife(){}

	private static final long FOUND = 0x70F0D5EL, SHARDS = 0x0B51D1A4L;

	public static final int OBSIDIAN_DAYS = 2, SPIT_ODDS = 45, SPIT_REACH = 4;
	private static final int FOUND_HEARD = 30;

	/** OverworldLevel.tickWorld, a host step on the surface. */
	static void tick( OverworldLevel level ){
		if (level.isMirror()) return;
		for (Volcanoes.Place p : Volcanoes.places( level.worldSeed(), level.worldX(), level.worldY(),
				level.worldX() + level.width() - 1, level.worldY() + level.height() - 1 )){
			found( level, p );
			if (!whole( level, p )) continue;
			obsidian( level, p );
			spit( level, p );
		}
	}

	//the volcano and a cell round it inside the window's peopled band
	private static boolean whole( OverworldLevel level, Volcanoes.Place p ){
		int r = Volcanoes.REACH + 1;
		int x0 = p.cx - r - level.worldX(), y0 = p.cy - r - level.worldY();
		int x1 = p.cx + r - level.worldX(), y1 = p.cy + r - level.worldY();
		return x0 >= 2 && y0 >= 2 && x1 <= level.width() - 3 && y1 <= level.height() - 3;
	}

	private static void found( OverworldLevel level, Volcanoes.Place p ){
		int c = level.localCell( p.cx, p.cy );
		if (c == -1 || level.visited == null || !level.visited[c]) return;
		if (!level.claimHoard( p.key() ^ FOUND )) return;
		String line = Messages.get( Volcanoes.class, "found" );
		for (Hero h : OverworldLevel.heroesOn( level )){
			if (level.distance( h.pos, c ) <= FOUND_HEARD) NetManager.heroLog( h, GLog.HIGHLIGHT + line );
		}
		GuideGraph.reveal( GuideGraph.TAG_VOLCANO );
	}

	//the volcano's cells of a terrain that are free to take something, as window cells
	private static ArrayList<Integer> free( OverworldLevel level, Volcanoes.Place p, boolean ashToo ){
		ArrayList<Integer> out = new ArrayList<>();
		long seed = level.worldSeed();
		for (int wy = p.cy - Volcanoes.REACH; wy <= p.cy + Volcanoes.REACH; wy++){
			for (int wx = p.cx - Volcanoes.REACH; wx <= p.cx + Volcanoes.REACH; wx++){
				int t = Volcanoes.terrain( seed, p.sx, p.sy, wx, wy );
				if (t != Terrain.EMBERS && !(ashToo && t == Terrain.EMPTY)) continue;
				int c = level.localCell( wx, wy );
				if (c == -1 || level.map[c] != t || !level.passable[c]) continue;
				out.add( c );
			}
		}
		return out;
	}

	private static void obsidian( OverworldLevel level, Volcanoes.Place p ){
		if (!level.dueOnce( p.key() ^ SHARDS, OBSIDIAN_DAYS )) return;
		ArrayList<Integer> ring = free( level, p, false );
		for (int c : ring){
			Heap h = level.heaps.get( c );
			if (h != null && h.peek() instanceof Obsidian) return;
		}
		Random.shuffle( ring );
		int n = Random.IntRange( 1, 3 );
		for (int i = 0; i < ring.size() && n > 0; i++){
			int c = ring.get( i );
			if (level.heaps.get( c ) != null || Actor.findChar( c ) != null) continue;
			Heap h = level.drop( new Obsidian(), c );
			if (h != null && h.sprite != null) h.sprite.drop();
			n--;
		}
	}

	private static void spit( OverworldLevel level, Volcanoes.Place p ){
		int heart = level.localCell( p.cx, p.cy );
		if (heart == -1) return;
		ArrayList<Hero> on = new ArrayList<>();
		for (Hero h : OverworldLevel.heroesOn( level )){
			if (level.distance( h.pos, heart ) <= Volcanoes.REACH) on.add( h );
		}
		if (on.isEmpty() || Random.Int( SPIT_ODDS ) != 0) return;
		Hero near = Random.element( on );
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c : free( level, p, true )){
			int d = level.distance( c, near.pos );
			if (d >= 1 && d <= SPIT_REACH && Actor.findChar( c ) == null) cells.add( c );
		}
		if (cells.isEmpty()) return;
		int c = Random.element( cells );
		GameScene.add( Blob.seed( c, 4, Fire.class ) );
		SpatialSound.play( Assets.Sounds.BURNING, c, 1f, 0.8f );
		String line = Messages.get( Volcanoes.class, "spit" );
		for (Hero h : on) NetManager.heroLog( h, GLog.WARNING + line );
	}

	/** Hero.act, every hero's own turn: beside open lava he catches fire. */
	/** The share of his health a turn in a thermal spring gives back, and the turns of warmth it
	 *  leaves in him (topped up while he soaks). */
	public static final float SOAK_HEAL = 1f / 30f;
	public static final float SOAK_WARMTH = 30f;

	//a hero standing in a volcano's thermal spring: the hot water heals him turn by turn, thaws him
	//and keeps the cold off for a while after he climbs out. True when he is in one.
	static boolean soak( Hero hero, OverworldLevel ow ){
		if (ow.map[hero.pos] != Terrain.WATER
				|| !Volcanoes.spring( ow.worldSeed(), ow.worldX() + hero.pos % ow.width(), ow.worldY() + hero.pos / ow.width() )){
			return false;
		}
		boolean fresh = hero.buff( xyz.gabriwar.warpedpixeldungeon.actors.buffs.WarmthBuff.class ) == null;
		Buff.detach( hero, xyz.gabriwar.warpedpixeldungeon.actors.buffs.Chill.class );
		Buff.detach( hero, xyz.gabriwar.warpedpixeldungeon.actors.buffs.Frost.class );
		Buff.prolong( hero, xyz.gabriwar.warpedpixeldungeon.actors.buffs.WarmthBuff.class, SOAK_WARMTH );
		if (fresh) NetManager.heroLog( hero, GLog.POSITIVE + Messages.get( Volcanoes.class, "soak" ) );
		int heal = Math.min( Math.max( 1, Math.round( hero.HT * SOAK_HEAL ) ), hero.HT - hero.HP );
		if (heal > 0){
			hero.HP += heal;
			if (hero.sprite != null) hero.sprite.showStatusWithIcon( xyz.gabriwar.warpedpixeldungeon.sprites.CharSprite.POSITIVE,
					Integer.toString( heal ), xyz.gabriwar.warpedpixeldungeon.effects.FloatingText.HEALING );
		}
		return true;
	}

	public static void onHeroTurn( Hero hero ){
		if (!(xyz.gabriwar.warpedpixeldungeon.Dungeon.level instanceof OverworldLevel) || !hero.isAlive()) return;
		OverworldLevel ow = (OverworldLevel) xyz.gabriwar.warpedpixeldungeon.Dungeon.level;
		if (ow.altitude() != 0 || hero.pos < 0 || hero.pos >= ow.length()) return;
		if (soak( hero, ow )) return;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = hero.pos + n;
			if (c < 0 || c >= ow.length() || !ow.lavaAt( c )) continue;
			if (hero.isImmune( Burning.class )) return;
			boolean fresh = hero.buff( Burning.class ) == null;
			Buff.affect( hero, Burning.class ).reignite( hero );
			if (fresh) NetManager.heroLog( hero, GLog.NEGATIVE + Messages.get( Volcanoes.class, "scorched" ) );
			return;
		}
	}
}
