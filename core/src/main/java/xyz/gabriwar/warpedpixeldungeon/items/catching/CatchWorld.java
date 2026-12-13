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

import xyz.gabriwar.warpedpixeldungeon.homestead.HomesteadWorld;
import xyz.gabriwar.warpedpixeldungeon.homestead.WorldSection;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * The catching's run-wide record (HomesteadWorld's catching section), saved with the game:
 *
 * - how many critters the net took in each stretch of land today (CritterCatch.areaKey), for the
 *   thinning (CritterCatch.thinned); a day gone by is forgotten;
 * - the caches the notes in the bottles mark (BottleCaches), world cells of the surface, until each
 *   is dug up; and how many notes were read, which places each new one apart from the last.
 *
 * Every key is optional: a save from before the catching loads with none of it.
 */
public class CatchWorld extends WorldSection {

	//by stretch of land: { the day, how many netted that day }
	private final HashMap<Long, int[]> netted = new HashMap<>();
	//the bottles' caches still in the ground: { wx, wy }
	private final ArrayList<int[]> caches = new ArrayList<>();
	private int notesRead;
	//the angler's log: by species' name { landed, longest cm, best grade's ordinal }
	private final HashMap<String, int[]> fish = new HashMap<>();
	//the naturalist's: by critter's name, how many netted
	private final HashMap<String, Integer> critters = new HashMap<>();

	public CatchWorld(){
	}

	/** This run's record, or null when the homesteads' world is not built (a test's). */
	public static CatchWorld get(){
		return HomesteadWorld.section( CatchWorld.class );
	}

	/** How many the net took today in this stretch of land. */
	public synchronized int nettedOn( long area, int day ){
		int[] e = netted.get( area );
		return e == null || e[0] != day ? 0 : e[1];
	}

	/** One more taken today in this stretch of land; the days gone by are forgotten. */
	public synchronized void netted( long area, int day ){
		for (Iterator<Map.Entry<Long, int[]>> it = netted.entrySet().iterator(); it.hasNext(); ){
			if (it.next().getValue()[0] != day) it.remove();
		}
		int[] e = netted.get( area );
		if (e == null){
			netted.put( area, new int[]{ day, 1 } );
		} else {
			e[1]++;
		}
	}

	/** The caches still in the ground, { wx, wy } on the surface, oldest first. */
	public synchronized List<int[]> caches(){
		ArrayList<int[]> out = new ArrayList<>();
		for (int[] c : caches) out.add( c.clone() );
		return out;
	}

	public synchronized void addCache( int wx, int wy ){
		for (int[] c : caches) if (c[0] == wx && c[1] == wy) return;
		caches.add( new int[]{ wx, wy } );
	}

	/** The cache within a step of the world cell (wx, wy), or null. */
	public synchronized int[] cacheNear( int wx, int wy ){
		for (int[] c : caches){
			if (Math.abs( c[0] - wx ) <= 1 && Math.abs( c[1] - wy ) <= 1) return c.clone();
		}
		return null;
	}

	/** Dug up: true when there was one there. */
	public synchronized boolean removeCache( int wx, int wy ){
		for (int i = 0; i < caches.size(); i++){
			if (caches.get( i )[0] == wx && caches.get( i )[1] == wy){
				caches.remove( i );
				return true;
			}
		}
		return false;
	}

	/** A note read: its number, from 0 (each places its cache apart from the others'). */
	public synchronized int readNote(){
		return notesRead++;
	}

	// ------------------------------------------------------------------ the logs

	/** A fish landed: counted, its length and grade kept if they are the best yet. True when the
	 *  length is a new record for its species (the first never is news). */
	public synchronized boolean landed( FishSpecies f, int length, int grade ){
		int[] e = fish.get( f.name() );
		if (e == null){
			fish.put( f.name(), new int[]{ 1, length, grade } );
			return false;
		}
		e[0]++;
		e[2] = Math.max( e[2], grade );
		if (length <= e[1]) return false;
		e[1] = length;
		return true;
	}

	/** { landed, longest cm, best grade's ordinal } of a species, zeros when none was landed. */
	public synchronized int[] record( FishSpecies f ){
		int[] e = fish.get( f.name() );
		return e == null ? new int[]{ 0, 0, 0 } : e.clone();
	}

	/** Every fish landed, all told (the angler's rank: FishingRules.rank). */
	public synchronized int fishLanded(){
		int n = 0;
		for (int[] e : fish.values()) n += e[0];
		return n;
	}

	public synchronized void nettedKind( Critter c ){
		Integer n = critters.get( c.name() );
		critters.put( c.name(), n == null ? 1 : n + 1 );
	}

	public synchronized int nettedOf( Critter c ){
		Integer n = critters.get( c.name() );
		return n == null ? 0 : n;
	}

	private static final String FISH_NAMES = "log_fish", FISH_COUNT = "log_fish_n", FISH_LEN = "log_fish_cm",
			FISH_GRADE = "log_fish_grade", CRIT_NAMES = "log_critters", CRIT_COUNT = "log_critters_n";

	private static final String NET_AREAS = "net_areas", NET_DAYS = "net_days", NET_COUNTS = "net_counts",
			CACHE_X = "cache_x", CACHE_Y = "cache_y", NOTES = "notes_read";

	@Override
	public synchronized void storeInBundle( Bundle bundle ){
		long[] areas = new long[netted.size()];
		int[] days = new int[netted.size()], counts = new int[netted.size()];
		int i = 0;
		for (Map.Entry<Long, int[]> e : netted.entrySet()){
			areas[i] = e.getKey();
			days[i] = e.getValue()[0];
			counts[i] = e.getValue()[1];
			i++;
		}
		bundle.put( NET_AREAS, areas );
		bundle.put( NET_DAYS, days );
		bundle.put( NET_COUNTS, counts );
		int[] xs = new int[caches.size()], ys = new int[caches.size()];
		for (int k = 0; k < xs.length; k++){
			xs[k] = caches.get( k )[0];
			ys[k] = caches.get( k )[1];
		}
		bundle.put( CACHE_X, xs );
		bundle.put( CACHE_Y, ys );
		bundle.put( NOTES, notesRead );
		String[] names = fish.keySet().toArray( new String[0] );
		int[] n = new int[names.length], cm = new int[names.length], grade = new int[names.length];
		for (int k = 0; k < names.length; k++){
			int[] e = fish.get( names[k] );
			n[k] = e[0];
			cm[k] = e[1];
			grade[k] = e[2];
		}
		bundle.put( FISH_NAMES, names );
		bundle.put( FISH_COUNT, n );
		bundle.put( FISH_LEN, cm );
		bundle.put( FISH_GRADE, grade );
		String[] kinds = critters.keySet().toArray( new String[0] );
		int[] kn = new int[kinds.length];
		for (int k = 0; k < kinds.length; k++) kn[k] = critters.get( kinds[k] );
		bundle.put( CRIT_NAMES, kinds );
		bundle.put( CRIT_COUNT, kn );
	}

	@Override
	public synchronized void restoreFromBundle( Bundle bundle ){
		netted.clear();
		caches.clear();
		if (bundle.contains( NET_AREAS ) && bundle.contains( NET_DAYS ) && bundle.contains( NET_COUNTS )){
			long[] areas = bundle.getLongArray( NET_AREAS );
			int[] days = bundle.getIntArray( NET_DAYS ), counts = bundle.getIntArray( NET_COUNTS );
			for (int i = 0; i < Math.min( areas.length, Math.min( days.length, counts.length ) ); i++){
				netted.put( areas[i], new int[]{ days[i], counts[i] } );
			}
		}
		if (bundle.contains( CACHE_X ) && bundle.contains( CACHE_Y )){
			int[] xs = bundle.getIntArray( CACHE_X ), ys = bundle.getIntArray( CACHE_Y );
			for (int i = 0; i < Math.min( xs.length, ys.length ); i++) caches.add( new int[]{ xs[i], ys[i] } );
		}
		notesRead = bundle.contains( NOTES ) ? bundle.getInt( NOTES ) : 0;
		fish.clear();
		critters.clear();
		if (bundle.contains( FISH_NAMES ) && bundle.contains( FISH_COUNT ) && bundle.contains( FISH_LEN ) && bundle.contains( FISH_GRADE )){
			String[] names = bundle.getStringArray( FISH_NAMES );
			int[] n = bundle.getIntArray( FISH_COUNT ), cm = bundle.getIntArray( FISH_LEN ), grade = bundle.getIntArray( FISH_GRADE );
			for (int k = 0; k < names.length && k < n.length && k < cm.length && k < grade.length; k++){
				fish.put( names[k], new int[]{ n[k], cm[k], grade[k] } );
			}
		}
		if (bundle.contains( CRIT_NAMES ) && bundle.contains( CRIT_COUNT )){
			String[] kinds = bundle.getStringArray( CRIT_NAMES );
			int[] kn = bundle.getIntArray( CRIT_COUNT );
			for (int k = 0; k < kinds.length && k < kn.length; k++) critters.put( kinds[k], kn[k] );
		}
	}
}
