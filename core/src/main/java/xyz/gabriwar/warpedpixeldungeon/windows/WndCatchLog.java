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

package xyz.gabriwar.warpedpixeldungeon.windows;

import com.watabou.noosa.ui.Component;
import xyz.gabriwar.warpedpixeldungeon.items.catching.CatchWorld;
import xyz.gabriwar.warpedpixeldungeon.items.catching.CaughtFish;
import xyz.gabriwar.warpedpixeldungeon.items.catching.Critter;
import xyz.gabriwar.warpedpixeldungeon.items.catching.CritterJar;
import xyz.gabriwar.warpedpixeldungeon.items.catching.FishSpecies;
import xyz.gabriwar.warpedpixeldungeon.items.catching.FishingLine;
import xyz.gabriwar.warpedpixeldungeon.items.catching.FishingRod;
import xyz.gabriwar.warpedpixeldungeon.items.catching.FishingRules;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Rarity;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import xyz.gabriwar.warpedpixeldungeon.ui.RenderedTextBlock;
import xyz.gabriwar.warpedpixeldungeon.ui.ScrollPane;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;

import java.util.Locale;

/**
 * The catch log: the rod's opens on the fish, the net's on the critters. Every species the run's
 * waters hold has a line: once landed, its name, how many, the longest and the best grade; before
 * that a dark shape and a hint of where and on what it bites (a legend's hint is its sky). The
 * critters' page lists each kind netted and how many, the rarer kinds unnamed until the first.
 * Read from CatchWorld, saved with the run.
 */
public class WndCatchLog extends Window {

	private static final int WIDTH_P = 126, WIDTH_L = 170;
	private static final int GAP = 2, ICON = 18;

	public WndCatchLog( boolean fish ){
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		CatchWorld world = CatchWorld.get();

		IconTitle title = new IconTitle( new ItemSprite( fish ? ItemSpriteSheet.FISHING_ROD : ItemSpriteSheet.BUG_NET ),
				Messages.titleCase( Messages.get( this, fish ? "fish_title" : "critters_title" ) ) );
		title.setRect( 0, 0, width, 0 );
		add( title );
		float top = title.bottom() + GAP;

		ScrollPane pane = new ScrollPane( new Component() );
		Component content = pane.content();
		float pos = 0;

		if (fish){
			int landed = world == null ? 0 : world.fishLanded();
			int rank = FishingRules.rank( landed );
			String next = rank + 1 < FishingRules.RANKS.length
					? Messages.get( this, "rank_next", FishingRules.RANKS[rank + 1] - landed ) : Messages.get( this, "rank_top" );
			pos = text( content, Messages.get( this, "rank", Messages.get( FishingLine.class, "rank_" + rank ), landed ) + " " + next,
					width, pos, TITLE_COLOR ) + GAP * 2;
			int known = 0;
			for (FishSpecies f : FishSpecies.values()){
				int[] rec = world == null ? new int[3] : world.record( f );
				if (rec[0] > 0) known++;
			}
			pos = text( content, Messages.get( this, "known", known, FishSpecies.values().length ), width, pos, Window.WHITE ) + GAP * 2;
			for (FishSpecies f : FishSpecies.values()){
				int[] rec = world == null ? new int[3] : world.record( f );
				boolean got = rec[0] > 0;
				Rarity best = Rarity.values()[Math.max( 0, Math.min( Rarity.values().length - 1, rec[2] ) )];
				String name = got ? Messages.titleCase( CaughtFish.speciesName( f ) ) : Messages.get( this, "unknown" );
				String line = got
						? Messages.get( this, "fish_line", rec[0], rec[1], best.title().toLowerCase( Locale.ENGLISH ) )
						: hint( f );
				pos = row( content, width, pos, f.image, !got, name, got ? best.color : 0x888888, line ) + GAP;
			}
		} else {
			int kinds = 0;
			for (Critter c : Critter.values()) if (world != null && world.nettedOf( c ) > 0) kinds++;
			pos = text( content, Messages.get( this, "known", kinds, Critter.values().length ), width, pos, TITLE_COLOR ) + GAP * 2;
			for (Critter c : Critter.values()){
				int n = world == null ? 0 : world.nettedOf( c );
				//a common kind is always named: the rarer ones are found out
				boolean named = n > 0 || c.rarity == Rarity.COMMON;
				String name = named ? Messages.titleCase( new CritterJar( c ).name() ) : Messages.get( this, "unknown" );
				String line = n > 0 ? Messages.get( this, "critter_line", n )
						: c.rarity == Rarity.COMMON ? Messages.get( this, "critter_none" )
						: Messages.get( this, "critter_hint", c.rarity.title().toLowerCase( Locale.ENGLISH ),
								Messages.titleCase( new CritterJar( c.base ).name() ) );
				pos = row( content, width, pos, c.image(), n == 0, name, n > 0 ? c.rarity.color : 0x888888, line ) + GAP;
			}
		}
		content.setSize( width, pos );

		int maxH = (int)(PixelScene.uiCamera.height - chrome.marginVer() - 20);
		float paneH = Math.min( content.height(), maxH - top );
		//resize before the pane goes in, for its camera (see WndDebugScenes)
		resize( width, (int)Math.ceil( top + paneH ) );
		add( pane );
		pane.setRect( 0, top, width, paneH );
	}

	//where and on what a fish not landed yet bites; a legend's line is its sky
	private static String hint( FishSpecies f ){
		String water = Messages.get( FishingRod.class, "water_" + f.home().name().toLowerCase( Locale.ENGLISH ) );
		if (f.legend()){
			return Messages.get( WndCatchLog.class, "legend_" + f.legend.name().toLowerCase( Locale.ENGLISH ), water );
		}
		return Messages.get( WndCatchLog.class, "hint", water,
				Messages.get( WndCatchLog.class, "bait_" + f.favourite().name().toLowerCase( Locale.ENGLISH ) ) );
	}

	private static float text( Component into, String s, int width, float y, int color ){
		RenderedTextBlock t = PixelScene.renderTextBlock( s, 6 );
		t.maxWidth( width );
		t.hardlight( color );
		t.setPos( 0, y );
		into.add( t );
		return t.bottom();
	}

	//a picture (dark while unknown), a name and a line under it: its bottom
	private static float row( Component into, int width, float y, int image, boolean dark, String name, int color, String line ){
		ItemSprite icon = new ItemSprite( image );
		if (dark) icon.brightness( 0.15f );
		icon.x = (ICON - icon.width()) / 2f;
		icon.y = y + (ICON - icon.height()) / 2f;
		PixelScene.align( icon );
		into.add( icon );
		RenderedTextBlock n = PixelScene.renderTextBlock( name, 6 );
		n.maxWidth( width - ICON - GAP );
		n.hardlight( color );
		n.setPos( ICON + GAP, y );
		into.add( n );
		RenderedTextBlock l = PixelScene.renderTextBlock( line, 5 );
		l.maxWidth( width - ICON - GAP );
		l.hardlight( 0xBBBBBB );
		l.setPos( ICON + GAP, n.bottom() + 1 );
		into.add( l );
		return Math.max( y + ICON, l.bottom() );
	}
}
