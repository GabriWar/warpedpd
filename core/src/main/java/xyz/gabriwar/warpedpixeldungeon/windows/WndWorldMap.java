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

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.homestead.travel.MapMarks;
import xyz.gabriwar.warpedpixeldungeon.levels.Delves;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.CaveSites;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.MountainSites;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WetlandSites;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.SeaWorld;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldEvents;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldLayers;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import xyz.gabriwar.warpedpixeldungeon.ui.BuildIcons;
import xyz.gabriwar.warpedpixeldungeon.ui.IconButton;
import xyz.gabriwar.warpedpixeldungeon.ui.Icons;
import xyz.gabriwar.warpedpixeldungeon.ui.RedButton;
import xyz.gabriwar.warpedpixeldungeon.ui.RenderedTextBlock;
import xyz.gabriwar.warpedpixeldungeon.ui.ScrollPane;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import xyz.gabriwar.warpedpixeldungeon.ui.WorldChart;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.input.ScrollEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.ScrollArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;
import com.watabou.utils.PointF;

import java.util.ArrayList;
import java.util.List;

/**
 * The world at a size you can read, with you on it.
 *
 * The map is a viewport: the scroll wheel zooms toward the cursor, dragging pans, and
 * while the window is up every scroll belongs to the map - the game camera behind it
 * stays put. Tapping sets a waypoint the hero marches toward; tapping the current
 * waypoint clears it. A tap on the world itself pauses that march (Hero.handle), and
 * the hud tag resumes it.
 *
 * The world's timed events the hero has heard of and that are still on (WorldEvents) are
 * pinned in their own colours, a size up from the hero's pin, and named: a fallen star pale
 * gold (0xFFFFE070), a travelling market fair magenta (0xFFFF5FC8). A tap near one sets the
 * waypoint on it.
 *
 * The homesteads' marks are pinned too (homestead/travel/MapMarks): the homes as houses with their
 * names, the waystones attuned bright and those only seen dim, and whatever the homesteads' other
 * parts mark (a home under threat). A tap by one of the map's own slice sets the waypoint on it.
 *
 * On the surface the sea's places found (levels/overworld/SeaWorld: by sight or from a keeper's
 * chart) are pinned and named too: an island a big sand-coloured pin, a wreck driftwood brown, a
 * lighthouse white; and the boats moored on the slice a dark wood brown. A tap by one sets the
 * waypoint on it (an island's middle, a wreck's hold, the paving before a lighthouse's door).
 */
public class WndWorldMap extends Window {

	private static final int MARKER          = 0xFFFF3333;
	private static final int WAYPOINT_MARKER = 0xFF3366FF;
	//the name of a barrow whose guardian is dead
	private static final int CLEARED_DELVE   = 0x8A8A8A;

	//the map opens at this many screen pixels per world cell (the chart pixel is two
	//cells, so a village's well is a dot and a peak's bands read) and zooms out to the
	//whole slab, in to CLOSEST pixels a cell - past that is just mud
	private static final float OPEN_SCALE = 2f, CLOSEST = 8f;
	private final float maxView;
	//below this many screen pixels per cell the names come off: zoomed out to the whole
	//slab there are a hundred villages on it, and their names would be all one could see
	private static final float NAMED_SCALE = 1.5f;

	private final float baseZoom;
	private float viewZoom;
	private final int side;

	private final OverworldLevel level;
	private final WorldChart chart;
	private final Component page;
	private final ScrollPane pane;
	private final ArrayList<Pin> pins = new ArrayList<>();

	private static class Pin {
		final Image dot;
		float x, y;
		//how much bigger than the hero's pin it is drawn
		float grow = 1f;
		//a picture's own on-screen width (the homesteads' marks), 0 for a dot sized by grow
		float fixed = 0f;
		Pin( Image dot, float x, float y ){
			this.dot = dot;
			this.x = x;
			this.y = y;
		}
	}

	//settlement names sit beside the chart's site dots. Neighbouring sectors take
	//opposite corners of their dot (side-by-side sectors alternate above/below, stacked
	//ones left/right, by sector parity) so close names do not pile up
	private static class Label {
		final RenderedTextBlock text;
		final float x, y;
		final boolean right, below;
		//how far off its anchor it hangs at the least, on screen: clear of a homestead mark's picture
		float clear = 0f;
		Label( RenderedTextBlock text, float x, float y, boolean right, boolean below ){
			this.text = text;
			this.x = x;
			this.y = y;
			this.right = right;
			this.below = below;
		}
	}
	private final ArrayList<Label> labels = new ArrayList<>();

	//the hero's pin tracks them live - the world keeps running under an open map
	private Pin heroPin;

	//the pins over cleared barrows, blinking (update)
	private final ArrayList<Pin> blinking = new ArrayList<>();
	private float blinkTime = 0;

	//the live events the hero has heard of, pinned in their own colours (WorldEvents.Type.pin)
	private final ArrayList<WorldEvents.Event> events = new ArrayList<>();

	//the homesteads' marks of the map's own slice (homes, waystones; homestead/travel/MapMarks), for a tap
	private final ArrayList<MapMarks.Mark> marks = new ArrayList<>();

	//the sea's places found and the boats moored, pinned (markSea): {wx, wy} each, their names, for a tap
	private final ArrayList<int[]> seaSpots = new ArrayList<>();
	private final ArrayList<String> seaNames = new ArrayList<>();
	/** The sea's pins: an island, a wreck, a lighthouse, a moored boat. */
	static final int ISLAND_PIN = 0xFFD8C48E, WRECK_PIN = 0xFFB89870, LIGHT_PIN = 0xFFF4F4EC, BOAT_PIN = 0xFF8A5A2A;
	//a homestead mark's picture, its on-screen width
	private static final float MARK_SIZE = 9f;

	//the view rides the hero until the player takes the wheel by panning or zooming
	private boolean following = true;

	public WndWorldMap( OverworldLevel level ){
		super();

		this.level = level;
		//the chart shows the wild places: the guide's page on them writes itself
		xyz.gabriwar.warpedpixeldungeon.journal.GuideGraph.reveal(
				xyz.gabriwar.warpedpixeldungeon.journal.GuideGraph.TAG_WORLD_MAP );

		//while the map is up, the wheel belongs to the map. Registered before the
		//pane's own controller, so the dispatch stack reads: pane first, then this,
		//and the game's cell selector - registered at scene creation - never
		ScrollArea scrollBlocker = new ScrollArea(
				0, 0, PixelScene.uiCamera.width, PixelScene.uiCamera.height ){};
		scrollBlocker.camera = PixelScene.uiCamera;
		//scrolls are eaten, but taps must fall through to the window's own blocker
		//or tapping outside the map would no longer close it
		scrollBlocker.blockLevel = com.watabou.noosa.PointerArea.NEVER_BLOCK;
		add( scrollBlocker );

		//as large as the screen allows. A chart that fits gets whole pixels (fractional
		//upscaling smears the coastline); one bigger than the screen is downsampled
		int room = (int)Math.min( PixelScene.uiCamera.width, PixelScene.uiCamera.height ) - 16;
		baseZoom = room >= WorldChart.SIZE
				? room / WorldChart.SIZE
				: room / (float)WorldChart.SIZE;
		side = (int)(WorldChart.SIZE * baseZoom);
		maxView = Math.max( 1f, CLOSEST / (baseZoom * WorldChart.STRIDE) );
		viewZoom = GameMath.gate( 1f, OPEN_SCALE / (baseZoom * WorldChart.STRIDE), maxView );

		int heroWx = level.worldX + Dungeon.hero.pos % level.width();
		int heroWy = level.worldY + Dungeon.hero.pos / level.width();

		page = new Component();
		chart = new WorldChart( level.worldSeed, heroWx, heroWy );
		page.add( chart );

		if (level.waypointActive){
			pin( WAYPOINT_MARKER, level.waypointX, level.waypointY );
		}
		//under the hero's pin, which is drawn last
		markSites();
		markHomesteads();
		markSea();
		heroPin = pin( MARKER, heroWx, heroWy );

		//the events and the villages' names go in once their sites are worked out (siteLater)
		siteLater();

		applyView();

		//size (and thereby centre) the window BEFORE the pane lays out its clip
		//camera - the scissor is computed from the window camera's screen position,
		//and a zero-sized window puts it somewhere the map is not
		resize( side, side );

		pane = new ScrollPane( page ){
			@Override
			public void onClick( float cx, float cy ){
				tap( cx, cy );
			}

			@Override
			protected void createChildren(){
				controller = new PointerController(){
					{
						//a map wants to pan on a nudge, not after a long haul
						dragThreshold = PixelScene.defaultZoom * 2;
					}

					@Override
					protected void onDrag( com.watabou.input.PointerEvent event ){
						//the player is steering now - stop dragging the view back
						//to the hero under their finger
						following = false;
						super.onDrag( event );
					}

					@Override
					protected void onScroll( ScrollEvent event ){
						//zoom toward the cursor rather than scrolling: on a map
						//the wheel means magnify, and the anchor point is where
						//the player is already looking
						PointF p = content.camera.screenToCamera(
								(int) event.pos.x, (int) event.pos.y );
						zoomAt( p.x, p.y, (float) Math.pow( 1.15f, -event.amount ) );
					}
				};
				add( controller );

				thumb = new ColorBlock( 1, 1, THUMB_COLOR );
				thumb.am = THUMB_ALPHA;
				add( thumb );
			}
		};
		add( pane );
		pane.setRect( 0, 0, side, side );

		centreOnHero();

		IconButton close = new IconButton( Icons.get( Icons.CLOSE ) ){
			@Override
			protected void onClick(){
				hide();
			}
		};
		close.setRect( side - 12, 0, 12, 12 );
		add( close );

		//the wheel is a desktop luxury - on a touchscreen the only other way in is a
		//pinch, so the map carries its own zoom
		RedButton zoomOut = new RedButton( "-", 9 ){
			@Override
			protected void onClick(){
				zoomBy( 1 / 1.5f );
			}
		};
		zoomOut.setRect( side - 30, side - 14, 14, 14 );
		add( zoomOut );

		RedButton zoomIn = new RedButton( "+", 9 ){
			@Override
			protected void onClick(){
				zoomBy( 1.5f );
			}
		};
		zoomIn.setRect( side - 15, side - 14, 14, 14 );
		add( zoomIn );

		resize( side, side );
	}

	@Override
	public void offset( int xOffset, int yOffset ){
		super.offset( xOffset, yOffset );
		if (pane != null) pane.setRect( 0, 0, side, side );
	}

	private Pin pin( int colour, int wx, int wy ){
		Image dot = new Image( TextureCache.createSolid( colour ) );
		page.add( dot );
		Pin p = new Pin( dot, chart.chartX( wx ), chart.chartY( wy ) );
		pins.add( p );
		place( p );
		return p;
	}

	//the events on the chart, each a bigger pin in its kind's colour with its name beside it
	//(labelCorner). a second event on the very same cell - a market and a raid in one village on
	//one day, both on its well - has its pin nudged a chart pixel toward its own name, so the
	//first's colour still shows on the side of the first's
	private void markEvents( ArrayList<WorldEvents.Event> found ){
		events.addAll( found );
		for (int i = 0; i < events.size(); i++){
			WorldEvents.Event e = events.get( i );
			Pin p = pin( e.type.pin, e.wx, e.wy );
			p.grow = 1.5f;
			boolean[] corner = labelCorner( events, i );
			if (stacked( events, i )) p.y += corner[1] ? 1f : -1f;
			place( p );
			label( Messages.get( WorldEvents.class, "map_" + e.type.key ), chart.chartX( e.wx ), chart.chartY( e.wy ),
					corner[0], corner[1] );
		}
	}

	//the places of the hero's slice he has found (OverworldLevel.foundSites), pinned in their kind's
	//colour and named. on a slice the chart is the surface's: a pin marks the ground over (or under)
	//the place, and the window's title already says which slice it is
	private void markSites(){
		if (level.altitude() == 0) return;
		for (OverworldLevel.FoundSite f : level.foundSites()){
			if (level.altitude() < 0){
				if (f.kind < 0 || f.kind >= CaveSites.Type.values().length) continue;
				CaveSites.Type t = CaveSites.Type.values()[f.kind];
				Pin p = pin( t.pin, f.x, f.y );
				p.grow = 1.25f;
				place( p );
				label( CaveSites.mapName( t ), chart.chartX( f.x ), chart.chartY( f.y ), true, false );
			} else {
				if (f.kind < 0 || f.kind >= MountainSites.Kind.values().length) continue;
				MountainSites.Kind k = MountainSites.Kind.values()[f.kind];
				Pin p = pin( k.pin, f.x, f.y );
				p.grow = 1.25f;
				place( p );
				label( MountainSites.mapName( level.worldSeed, k, f.x, f.y ), chart.chartX( f.x ), chart.chartY( f.y ), true, false );
			}
		}
	}

	//the homes, the waystones known and the other marks of the homesteads (MapMarks): a house, a
	//waystone or a dot, faded as the mark says, named in its colour where it carries a name; a tap
	//on one of the map's own slice sets the waypoint on it
	private void markHomesteads(){
		int depth = WorldLayers.depthOf( level.altitude() );
		for (MapMarks.Mark m : MapMarks.all( depth )){
			Image img;
			switch (m.icon){
				case HOME:
					img = BuildIcons.get( BuildIcons.ROOFS );
					img.tint( m.color, 0.35f );
					break;
				case WAYSTONE:
					img = BuildIcons.get( BuildIcons.TRAVEL );
					break;
				default:
					img = new Image( TextureCache.createSolid( 0xFF000000 | m.color ) );
					break;
			}
			page.add( img );
			Pin p = new Pin( img, chart.chartX( m.wx ), chart.chartY( m.wy ) );
			if (m.icon == MapMarks.Icon.DOT) p.grow = 1.5f;
			else p.fixed = MARK_SIZE;
			img.alpha( m.alpha );
			pins.add( p );
			place( p );
			if (m.blink) blinking.add( p );
			if (m.labelled){
				RenderedTextBlock t = label( m.name, p.x, p.y, true, true );
				t.hardlight( m.color );
				t.alpha( m.alpha );
				if (m.icon != MapMarks.Icon.DOT){
					Label l = labels.get( labels.size() - 1 );
					l.clear = MARK_SIZE / 2f;
					place( l );
				}
			}
			if (m.depth == depth) marks.add( m );
		}
	}

	//the sea's places the party has found, and the boats moored: pinned in their colours and named
	//(SeaWorld.found, SeaWorld.moorings); surface only
	private void markSea(){
		if (level.altitude() != 0) return;
		for (SeaWorld.Found f : level.sea().found()){
			int colour = f.kind == SeaWorld.ISLAND ? ISLAND_PIN : f.kind == SeaWorld.WRECK ? WRECK_PIN : LIGHT_PIN;
			//a lighthouse's tower stands on its key; the waypoint goes before its door
			int wy = f.kind == SeaWorld.LIGHTHOUSE ? f.y + 1 : f.y;
			Pin p = pin( colour, f.x, f.y );
			p.grow = f.kind == SeaWorld.ISLAND ? 2f : 1.25f;
			place( p );
			label( f.name, chart.chartX( f.x ), chart.chartY( f.y ), true, false ).hardlight( colour & 0xFFFFFF );
			seaSpots.add( new int[]{ f.x, wy } );
			seaNames.add( f.name );
		}
		for (int[] m : level.sea().moorings()){
			Pin p = pin( BOAT_PIN, m[0], m[1] );
			p.grow = 1.25f;
			place( p );
			String name = Messages.get( SeaWorld.class,
					m[2] == xyz.gabriwar.warpedpixeldungeon.items.sea.Boat.Kind.SAILBOAT.ordinal() ? "moored_sail" : "moored_raft" );
			label( name, chart.chartX( m[0] ), chart.chartY( m[1] ), false, true ).hardlight( 0xC89A6A );
			seaSpots.add( new int[]{ m[0], m[1] } );
			seaNames.add( name );
		}
	}

	//an event listed before the i-th stands on the very same cell
	static boolean stacked( List<WorldEvents.Event> events, int i ){
		WorldEvents.Event e = events.get( i );
		for (int j = 0; j < i; j++){
			if (events.get( j ).wx == e.wx && events.get( j ).wy == e.wy) return true;
		}
		return false;
	}

	//the corner of its dot the i-th event's name hangs off, {right, below}: a market's, a raid's or
	//an eclipse's (pinned on the well of the village whose elders told of it, EclipseEvent) or a
	//festival's the one its village's own name (labelSites) leaves free, any other's the upper right.
	//one stacked on another takes the other corner on the same side: clear of the first's name, and
	//(that side being the one the village's name leaves free) of the village's too; a third on one
	//well (a market, a raid and an eclipse at once) the one corner left, on the village's name's side
	static boolean[] labelCorner( List<WorldEvents.Event> events, int i ){
		WorldEvents.Event e = events.get( i );
		boolean atVillage = e.type == WorldEvents.Type.MARKET || e.type == WorldEvents.Type.RAID
				|| e.type == WorldEvents.Type.ECLIPSE || e.type == WorldEvents.Type.FESTIVAL;
		boolean right = !atVillage || (e.sy & 1) != 0, below = atVillage && (e.sx & 1) != 0;
		int under = 0;
		for (int j = 0; j < i; j++){
			if (events.get( j ).wx == e.wx && events.get( j ).wy == e.wy) under++;
		}
		if (under >= 2 && atVillage) return new boolean[]{ !right, below };
		return new boolean[]{ right, under > 0 ? !below : below };
	}

	//one name per village on the chart's slab (the same sectors the chart dotted),
	//and the town on the world origin
	private void labelSites(){
		int s0x = Math.floorDiv( chart.originX, WorldStructures.SECTOR ) - 1;
		int s0y = Math.floorDiv( chart.originY, WorldStructures.SECTOR ) - 1;
		int span = WorldChart.SPAN / WorldStructures.SECTOR + 2;
		for (int sy = s0y; sy <= s0y + span; sy++){
			for (int sx = s0x; sx <= s0x + span; sx++){
				//the land's places (landType): the barrows, the villages, the wetlands' and the desert's
				//are never the sea's, and the sea is not worked out for some six hundred sectors as the
				//map opens
				WorldStructures.Site site = WorldStructures.landType( level.worldSeed, sx, sy );
				if (site == WorldStructures.Site.DUNGEON){
					//a barrow: its name and level, greyed once its guardian is dead
					RenderedTextBlock t = label( Messages.get( WndWorldMap.class, "delve",
									Delves.name( level.worldSeed, sx, sy ), Delves.level( level.worldSeed, sx, sy ) ),
							chart.chartX( WorldStructures.siteX( level.worldSeed, sx, sy ) ),
							chart.chartY( WorldStructures.siteY( level.worldSeed, sx, sy ) ),
							(sy & 1) == 0, (sx & 1) == 0 );
					t.hardlight( Delves.cleared( sx, sy ) ? CLEARED_DELVE : WorldChart.DUNGEON_DOT );
					//a cleared one's dot blinks: a pin over it in the same teal, fading in and out
					if (Delves.cleared( sx, sy )){
						Pin p = pin( 0xFF000000 | WorldChart.DUNGEON_DOT,
								WorldStructures.siteX( level.worldSeed, sx, sy ), WorldStructures.siteY( level.worldSeed, sx, sy ) );
						p.grow = 1.25f;
						place( p );
						blinking.add( p );
					}
					continue;
				}
				if (WetlandSites.isWetland( site )){
					//a place of the wetlands: its name in its dot's colour
					RenderedTextBlock t = label( WetlandSites.mapName( site ),
							chart.chartX( WorldStructures.placeX( level.worldSeed, sx, sy ) ),
							chart.chartY( WorldStructures.placeY( level.worldSeed, sx, sy ) ),
							(sy & 1) == 0, (sx & 1) == 0 );
					t.hardlight( WetlandSites.dot( site ) );
					continue;
				}
				if (site == WorldStructures.Site.BURIED_TEMPLE){
					//a buried temple: its name and level, as a barrow's, greyed once its guardian is down
					RenderedTextBlock t = label( Messages.get( WndWorldMap.class, "delve",
									Delves.templeName( level.worldSeed, sx, sy ), Delves.templeLevel( level.worldSeed, sx, sy ) ),
							chart.chartX( WorldStructures.siteX( level.worldSeed, sx, sy ) ),
							chart.chartY( WorldStructures.siteY( level.worldSeed, sx, sy ) ),
							(sy & 1) == 0, (sx & 1) == 0 );
					t.hardlight( Delves.cleared( sx, sy ) ? CLEARED_DELVE : WorldChart.TEMPLE_DOT );
					continue;
				}
				if (site == WorldStructures.Site.OASIS){
					label( Messages.get( WndWorldMap.class, "oasis" ),
							chart.chartX( WorldStructures.siteX( level.worldSeed, sx, sy ) ),
							chart.chartY( WorldStructures.siteY( level.worldSeed, sx, sy ) ),
							(sy & 1) == 0, (sx & 1) == 0 ).hardlight( WorldChart.OASIS_DOT );
					continue;
				}
				if (site == WorldStructures.Site.VOLCANO){
					label( Messages.get( WndWorldMap.class, "volcano" ),
							chart.chartX( WorldStructures.siteX( level.worldSeed, sx, sy ) ),
							chart.chartY( WorldStructures.siteY( level.worldSeed, sx, sy ) ),
							(sy & 1) == 0, (sx & 1) == 0 ).hardlight( WorldChart.VOLCANO_DOT );
					continue;
				}
				if (site != WorldStructures.Site.VILLAGE) continue;
				label( WorldStructures.villageName( level.worldSeed, sx, sy ),
						chart.chartX( WorldStructures.siteX( level.worldSeed, sx, sy ) ),
						chart.chartY( WorldStructures.siteY( level.worldSeed, sx, sy ) ),
						(sy & 1) == 0, (sx & 1) == 0 );
			}
		}
		label( Messages.get( WndWorldMap.class, "town" ), chart.chartX( 0 ), chart.chartY( 0 ), true, false );
	}

	private RenderedTextBlock label( String name, float x, float y, boolean right, boolean below ){
		RenderedTextBlock text = PixelScene.renderTextBlock( name, 6 );
		page.add( text );
		Label l = new Label( text, x, y, right, below );
		labels.add( l );
		place( l );
		return text;
	}

	//labels, like pins, keep their on-screen size; they hang off a corner of their dot
	private void place( Label l ){
		float s = baseZoom * viewZoom;
		l.text.visible = l.x >= 0 && l.y >= 0
				&& l.x < WorldChart.SIZE && l.y < WorldChart.SIZE
				&& s * WorldChart.STRIDE >= NAMED_SCALE;
		//the chart's site dots are 3 chart pixels wide
		float half = Math.max( 1.5f * s + 1, l.clear );
		float tx = l.right ? l.x * s + half : l.x * s - half - l.text.width();
		float ty = l.below ? l.y * s + half : l.y * s - half - l.text.height();
		l.text.setPos( tx, ty );
	}

	//pins keep a constant on-screen size; only their anchors scale
	private void place( Pin p ){
		float s = baseZoom * viewZoom;
		float size = p.fixed > 0 ? p.fixed : Math.max( 3, baseZoom * 3 ) * p.grow;
		//a pin whose world position has left the painted slab has nothing to mark
		p.dot.visible = p.x >= 0 && p.y >= 0
				&& p.x < WorldChart.SIZE && p.y < WorldChart.SIZE;
		//a dot is one texel, a picture (MapMarks) its own width: either is drawn `size` wide
		p.dot.scale.set( size / p.dot.width );
		p.dot.x = p.x * s - p.dot.width() / 2f;
		p.dot.y = p.y * s - p.dot.height() / 2f;
	}

	//the events and the villages' names read the site of every sector on the slab, some hundreds
	//of them worked out cold the first time the map opens, as the chart's own threads work out the
	//land: on slow phones that held the screen for over 15 seconds (freeze reports, the map opening
	//on the surface). They are worked out on a thread of their own (the site caches are concurrent)
	//and pinned on the render thread once found, the pins already up kept above them
	private volatile ArrayList<WorldEvents.Event> found;
	private boolean sitesPinned = false;

	private void siteLater(){
		final int ox = chart.originX, oy = chart.originY;
		Thread t = new Thread( () -> {
			ArrayList<WorldEvents.Event> evs = level.mapEvents( ox, oy, WorldChart.SPAN );
			//labelSites' sectors, their land worked out here so it only reads the cache
			int s0x = Math.floorDiv( ox, WorldStructures.SECTOR ) - 1;
			int s0y = Math.floorDiv( oy, WorldStructures.SECTOR ) - 1;
			int span = WorldChart.SPAN / WorldStructures.SECTOR + 2;
			for (int sy = s0y; sy <= s0y + span; sy++){
				for (int sx = s0x; sx <= s0x + span; sx++){
					WorldStructures.landType( level.worldSeed, sx, sy );
				}
			}
			found = evs;
		}, "world-map-sites" );
		t.setDaemon( true );
		t.start();
	}

	private void pinSites(){
		ArrayList<Pin> above = new ArrayList<>( pins );
		markEvents( found );
		//the sites', homesteads' and sea's pins stay over the events', as when they went in first
		for (Pin p : above) page.bringToFront( p.dot );
		labelSites();
		//the blinking pins of cleared barrows went in after the hero's: the hero's stays on top
		page.bringToFront( heroPin.dot );
	}

	//the slab on show changed under the chart (its own arrived): lay the page out again
	private boolean laidOut = false;

	@Override
	public synchronized void update(){
		super.update();
		if (!blinking.isEmpty()){
			blinkTime += com.watabou.noosa.Game.elapsed;
			float a = 0.15f + 0.85f * (0.5f + 0.5f * (float)Math.cos( blinkTime * 5f ));
			for (Pin p : blinking) p.dot.alpha( a );
		}
		if (!sitesPinned && found != null){
			sitesPinned = true;
			pinSites();
		}
		if (!laidOut && chart.ready()){
			laidOut = true;
			applyView();
		}
		//the map is a window over a running world: the hero keeps walking while
		//it is open, so their pin has to walk too
		if (heroPin != null && Dungeon.level == level && Dungeon.hero != null){
			float hx = chart.chartX( level.worldX + Dungeon.hero.pos % level.width() );
			float hy = chart.chartY( level.worldY + Dungeon.hero.pos / level.width() );
			if (hx != heroPin.x || hy != heroPin.y){
				heroPin.x = hx;
				heroPin.y = hy;
				place( heroPin );
				if (following) centreOnHero();
			}
		}
	}

	/** Puts the hero's pin in the middle of the viewport. */
	private void centreOnHero(){
		if (heroPin == null || pane == null) return;
		float s = baseZoom * viewZoom;
		pane.scrollTo( heroPin.x * s - side / 2f, heroPin.y * s - side / 2f );
	}

	/** Lays the page out for the current zoom: the chart scales, pins follow. */
	private void applyView(){
		float s = baseZoom * viewZoom;

		chart.scale.set( s );
		//a chart pixel shrunk under a screen pixel is averaged, not picked from: picked, the
		//scarp lines and rivers would flicker in and out as the map pans
		if (chart.texture != null){
			chart.texture.filter( s < 1 ? Texture.LINEAR : Texture.NEAREST, s < 1 ? Texture.LINEAR : Texture.NEAREST );
		}
		chart.x = chart.shownX( s );
		chart.y = chart.shownY( s );

		for (Pin p : pins){
			place( p );
		}
		for (Label l : labels){
			place( l );
		}

		page.setSize( WorldChart.SIZE * s, WorldChart.SIZE * s );
	}

	/** Rescales around whatever is in the middle of the viewport. */
	private void zoomBy( float factor ){
		Camera c = page.camera;
		zoomAt( c.scroll.x + side / 2f, c.scroll.y + side / 2f, factor );
	}

	/** Rescales around a content-space anchor, keeping it fixed under the cursor. */
	private void zoomAt( float cx, float cy, float factor ){
		float old = viewZoom;
		viewZoom = GameMath.gate( 1f, viewZoom * factor, maxView );
		if (viewZoom == old) return;

		float f = viewZoom / old;
		Camera c = page.camera;
		float keepX = cx - c.scroll.x;
		float keepY = cy - c.scroll.y;

		applyView();
		//while the view still rides the hero, magnifying means magnifying THEM -
		//anchoring on the cursor would slide them off the middle of the map
		if (following){
			centreOnHero();
		} else {
			pane.scrollTo( cx * f - keepX, cy * f - keepY );
		}
	}

	/** A tap in content space: set (or clear) the march waypoint. */
	private void tap( float cx, float cy ){
		if (Dungeon.level != level || Dungeon.hero == null) return;

		float s = baseZoom * viewZoom;
		float px = cx / s, py = cy / s;
		if (px < 0 || py < 0 || px >= WorldChart.SIZE || py >= WorldChart.SIZE){
			return;
		}
		int wx = chart.worldX( px );
		int wy = chart.worldY( py );

		//"the same spot" at map scale: within a marker's blob of the waypoint
		int near = (int)Math.ceil( 4 / s ) * WorldChart.STRIDE;
		if (level.waypointActive
				&& Math.abs( wx - level.waypointX ) <= near
				&& Math.abs( wy - level.waypointY ) <= near){
			level.clearWaypoint();
			GLog.i( Messages.get( WndWorldMap.class, "waypoint_cleared" ) );
		} else {
			//a tap on (or by) an event's pin, half as big again as the others, goes for the event itself
			WorldEvents.Event hit = null;
			int best = near * 3 / 2 + 1;
			for (WorldEvents.Event e : events){
				int d = Math.max( Math.abs( wx - e.wx ), Math.abs( wy - e.wy ) );
				if (d < best){
					best = d;
					hit = e;
				}
			}
			//...and one on (or by) a home or a waystone of this slice, for that
			MapMarks.Mark mark = null;
			if (hit == null){
				for (MapMarks.Mark m : marks){
					int d = Math.max( Math.abs( wx - m.wx ), Math.abs( wy - m.wy ) );
					if (d < best){
						best = d;
						mark = m;
					}
				}
			}
			//...and one on (or by) a place of the sea found, or a moored boat
			int sea = -1;
			if (hit == null && mark == null){
				for (int i = 0; i < seaSpots.size(); i++){
					int[] sp = seaSpots.get( i );
					int d = Math.max( Math.abs( wx - sp[0] ), Math.abs( wy - sp[1] ) );
					if (d < best){
						best = d;
						sea = i;
					}
				}
			}
			if (hit != null){
				level.setWaypoint( hit.wx, hit.wy );
				GLog.p( Messages.get( WndWorldMap.class, "waypoint_event", Messages.get( WorldEvents.class, "map_" + hit.type.key ) ) );
			} else if (mark != null){
				level.setWaypoint( mark.wx, mark.wy );
				GLog.p( Messages.get( WndWorldMap.class, "waypoint_event", mark.name ) );
			} else if (sea != -1){
				level.setWaypoint( seaSpots.get( sea )[0], seaSpots.get( sea )[1] );
				GLog.p( Messages.get( WndWorldMap.class, "waypoint_event", seaNames.get( sea ) ) );
			} else {
				level.setWaypoint( wx, wy );
				GLog.p( Messages.get( WndWorldMap.class, "waypoint_set" ) );
			}
		}
		hide();
	}
}
