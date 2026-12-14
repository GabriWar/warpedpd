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

package xyz.gabriwar.warpedpixeldungeon.debug;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.WPDSettings;
import xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Skill;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel;
import xyz.gabriwar.warpedpixeldungeon.levels.overworld.WorldStructures;
import xyz.gabriwar.warpedpixeldungeon.net.NetHeroSprite;
import xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.HeroSelectScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.InterlevelScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.SkyScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.TitleScene;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTilemap;
import xyz.gabriwar.warpedpixeldungeon.ui.ActionIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.GameLog;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import xyz.gabriwar.warpedpixeldungeon.windows.WndBag;
import xyz.gabriwar.warpedpixeldungeon.windows.WndHero;
import xyz.gabriwar.warpedpixeldungeon.windows.WndWorldMap;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.NoosaScript;
import com.watabou.utils.PathFinder;
import com.watabou.utils.DeviceCompat;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Automated screenshot run: walks the title, the rogue's hero splash, a fresh game on
 * the overworld (the town by day and by night, fully revealed and zoomed in; then
 * as found, with the world map, with the inventory, with the skill tree), the sky by
 * night and by day, and a homestead out in the world, saving a PNG of each at a fixed
 * resolution, then quits. The scene is rendered into an
 * offscreen framebuffer of that resolution, so the window manager's idea of the
 * window size does not matter.
 *
 * Enabled by the desktop launcher via -Dwpd.screenshots=DIR -Dwpd.screenshots.size=WxH,
 * see tools/screenshots.sh.
 */
public class ScreenshotTour {

	public static ScreenshotTour instance;

	private static final float TIMEOUT = 60f;

	public final String outDir;
	public final int width, height;

	private final ArrayList<Step> steps = new ArrayList<>();
	private int index = 0;
	private float waited = 0;
	private FrameBuffer fbo;

	private interface Step { boolean run(); }

	//mid-day and deep night in every season (winter days are the shortest, 600 turns)
	private static final int DAY_TURN = 250 + 300;
	private static final int NIGHT_TURN = DayNightCycle.FULL_CYCLE - 300;

	public ScreenshotTour( String outDir, int width, int height ){
		this.outDir = outDir;
		this.width = width;
		this.height = height;
		DeviceCompat.offscreenRender = true;

		//-Dwpd.screenshots.tour=stack: the dungeon's floors and their chasms instead (stackTour)
		if ("stack".equals( System.getProperty( "wpd.screenshots.tour" ) ) || "gate".equals( System.getProperty( "wpd.screenshots.tour" ) )){
			stackTour();
			return;
		}

		act( () -> {
			WPDSettings.version( Game.versionCode );
			WPDSettings.updates( false );
			WPDSettings.news( false );
			//the first-run tutorial hides the status pane and toolbar until the hero moves
			WPDSettings.intro( false );
			//the real pointer would otherwise hover a button and pop its tooltip
			Gdx.input.setCursorPosition( 0, Gdx.graphics.getHeight() - 1 );
			Game.switchScene( TitleScene.class );
		} );
		until( () -> Game.scene() instanceof TitleScene );
		delay( 2f );
		shot( "01_title" );

		//one hero splash stands for the six
		act( () -> {
			GamesInProgress.selectedClass = HeroClass.ROGUE;
			GamesInProgress.curSlot = 1;
			WarpedPixelDungeon.switchNoFade( HeroSelectScene.class );
		} );
		until( () -> Game.scene() instanceof HeroSelectScene );
		delay( 1.5f );
		shot( "02_hero" );

		//same as HeroSelectScene's start button
		act( () -> {
			GamesInProgress.selectedClass = HeroClass.WARRIOR;
			Dungeon.hero = null;
			Dungeon.daily = Dungeon.dailyReplay = false;
			Dungeon.initSeed();
			ActionIndicator.clearAction();
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			Game.switchScene( InterlevelScene.class );
		} );
		until( () -> Game.scene() instanceof GameScene );
		delay( 3f );

		//the whole town, fully revealed, under a clear sky
		act( () -> {
			Dungeon.debugNoFog = true;
			ClimateManager.debugCloudOverride = 0f;
			ClimateManager.debugPrecipOverride = 0f;
		} );
		townShot( DAY_TURN, "03_town_day" );

		//two friends' heroes beside ours on the square, the way a shared run looks
		act( () -> {
			party.clear();
			party.add( netHero( "Ana", HeroClass.MAGE ) );
			party.add( netHero( "Leo", HeroClass.HUNTRESS ) );
			Camera.main.zoom( PixelScene.defaultZoom );
			Camera.main.panTo( Dungeon.hero.sprite.center(), 0 );
			Camera.main.snapTo( Dungeon.hero.sprite.center() );
		} );
		delay( 1f );
		act( ScreenshotTour::clearLog );
		shot( "03_multiplayer" );
		act( () -> {
			for (SpectatorReceiver.NetHeroMob m : party) {
				m.sprite.killAndErase();
				Dungeon.level.mobs.remove( m );
			}
			party.clear();
		} );

		townShot( NIGHT_TURN, "03_town_night" );

		//the overworld as the run found it
		act( () -> {
			Dungeon.debugNoFog = false;
			ClimateManager.debugCloudOverride = Float.NaN;
			ClimateManager.debugPrecipOverride = Float.NaN;
			Game.switchScene( GameScene.class );
		} );
		until( () -> Game.scene() instanceof GameScene );
		delay( 2f );
		act( ScreenshotTour::closeWindows );
		delay( 0.5f );
		act( ScreenshotTour::clearLog );
		shot( "04_overworld" );

		act( () -> GameScene.show( belowBanner( new WndWorldMap( (OverworldLevel) Dungeon.level ) ) ) );
		delay( 1f );
		shot( "05_overworld_map" );

		act( () -> {
			closeWindows();
			GameScene.show( belowBanner( new WndBag( Dungeon.hero.belongings.backpack ) ) );
		} );
		delay( 1f );
		shot( "06_inventory" );

		//the skill tree of a hero a dozen levels in
		act( () -> {
			closeWindows();
			Dungeon.hero.lvl = 12;
			Dungeon.hero.heroSkills.availableSkill = 3;
			int bought = 0;
			for (Skill sk : Dungeon.hero.heroSkills.passiveASkills) if (bought++ < 2) sk.setLevel( 1 );
			bought = 0;
			for (Skill sk : Dungeon.hero.heroSkills.activeSkills)   if (bought++ < 2) sk.setLevel( 1 );
			bought = 0;
			for (Skill sk : Dungeon.hero.heroSkills.passiveBSkills) if (bought++ < 1) sk.setLevel( 1 );
			WndHero.lastIdx = 1;
			GameScene.show( belowBanner( new WndHero() ) );
		} );
		delay( 1f );
		shot( "07_skill_tree" );

		//clear skies: stars at night, sun by day
		act( () -> {
			closeWindows();
			ClimateManager.debugCloudOverride = 0f;
			ClimateManager.debugPrecipOverride = 0f;
		} );
		skyShot( NIGHT_TURN, "08_sky_night" );
		skyShot( DAY_TURN + DayNightCycle.FULL_CYCLE, "08_sky_day" ); //time only moves forward

		//a homestead out in the world, south of the town: the stone house and the log hut of
		//the homestead-shell debug scene, on the first open ground there
		act( () -> {
			Dungeon.debugNoFog = true;
			OverworldLevel.arriveAt( WorldStructures.townWorldX( WorldStructures.TOWN_PLAZA ),
					WorldStructures.townWorldY( WorldStructures.TOWN_PLAZA ) + 40 );
			OverworldLevel.travelToSurface();
		} );
		until( () -> Game.scene() instanceof GameScene );
		delay( 2f );
		act( () -> {
			closeWindows();
			int centre = homestead();
			float zoom = (float) Math.floor( Math.min( width / (float) (HOMESTEAD_VIEW_W * DungeonTilemap.SIZE), height / (float) (HOMESTEAD_VIEW_H * DungeonTilemap.SIZE) ) );
			Camera.main.zoom( Math.max( PixelScene.minZoom, zoom ) );
			Camera.main.panTo( DungeonTilemap.tileCenterToWorld( centre ), 0 );
			Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( centre ) );
		} );
		delay( 1f );
		act( ScreenshotTour::clearLog );
		shot( "09_homestead" );

		//the general store inside the town, keeper behind the counter
		act( () -> {
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnDepth = 4;
			InterlevelScene.returnBranch = 6;
			InterlevelScene.returnPos = -1;
			Game.switchScene( InterlevelScene.class );
		} );
		until( () -> Game.scene() instanceof GameScene );
		delay( 2f );
		act( () -> {
			closeWindows();
			Level level = Dungeon.level;
			float zoom = (float) Math.floor( Math.min( width / (float) (level.width() * DungeonTilemap.SIZE), height / (float) (level.height() * DungeonTilemap.SIZE) ) );
			Camera.main.zoom( Math.max( PixelScene.minZoom, zoom ) );
			int centre = level.width()/2 + level.width() * (level.height()/2);
			Camera.main.panTo( DungeonTilemap.tileCenterToWorld( centre ), 0 );
			Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( centre ) );
		} );
		delay( 1f );
		act( ScreenshotTour::clearLog );
		shot( "10_shop" );

		//the northern lights: the overworld only allows them over its far north,
		//anywhere else the climate's own word stands, so they are called from indoors
		act( () -> {
			Dungeon.cycleTurn = NIGHT_TURN + 2 * DayNightCycle.FULL_CYCLE;
			ClimateManager.onHeroTurn();
			if (!ClimateManager.isAurora()) ClimateManager.debugToggleAurora();
			Game.switchScene( SkyScene.class );
		} );
		until( () -> Game.scene() instanceof SkyScene );
		delay( 2f );
		shot( "11_sky_aurora" );

		act( () -> Game.instance.finish() );
	}

	//the cells the homestead shot frames: the house and the hut with three cells of ground round them
	static final int HOMESTEAD_VIEW_W = HomesteadScenes.SPAN_W + 6, HOMESTEAD_VIEW_H = HomesteadScenes.SPAN_H + 6;

	//the homestead-shell debug scene's house and hut, raised near the hero on the surface; the
	//cell the camera centres on (the hero's own when there is no open ground near him)
	static int homestead(){
		OverworldLevel ow = (OverworldLevel) Dungeon.level;
		int origin = HomesteadScenes.findGround( ow, Dungeon.hero.pos );
		if (origin == -1) return Dungeon.hero.pos;
		HomesteadScenes.buildShell( ow, origin, Dungeon.hero );
		return homesteadCentre( ow, origin );
	}

	static int homesteadCentre( OverworldLevel ow, int origin ){
		return origin + HomesteadScenes.SPAN_W / 2 + ow.width() * (HomesteadScenes.SPAN_H / 2);
	}

	//tools/screenshot_banners.py paints a caption band over the top fifth of the
	//shot: windows slide down so their titles stay readable under it
	private Window belowBanner( Window w ){
		int band = (int) (Math.min( width, height ) * 0.22f / PixelScene.defaultZoom);
		w.offset( 0, band );
		w.boundOffsetWithMargin( 2 );
		return w;
	}

	private final ArrayList<SpectatorReceiver.NetHeroMob> party = new ArrayList<>();

	//a remote player's hero standing on a free cell next to ours
	static SpectatorReceiver.NetHeroMob netHero( String name, HeroClass cls ){
		SpectatorReceiver.NetHeroMob m = new SpectatorReceiver.NetHeroMob();
		m.heroClass = cls;
		m.ownerName = m.netName = name;
		m.HP = m.HT = 20;
		m.spriteClass = NetHeroSprite.class;
		m.pos = Dungeon.hero.pos;
		for (int d : PathFinder.NEIGHBOURS8) {
			int c = Dungeon.hero.pos + d;
			if (Dungeon.level.passable[c] && xyz.gabriwar.warpedpixeldungeon.actors.Actor.findChar( c ) == null) {
				m.pos = c;
				break;
			}
		}
		GameScene.add( m );
		return m;
	}

	//GameScene rebuilt at the given time of day, camera on the town square
	private void townShot( int cycleTurn, String name ){
		act( () -> {
			Dungeon.cycleTurn = cycleTurn;
			ClimateManager.onHeroTurn(); //light is only recomputed here
			Game.switchScene( GameScene.class );
		} );
		until( () -> Game.scene() instanceof GameScene );
		delay( 2f );
		act( () -> {
			closeWindows();
			Dungeon.observe();
			OverworldLevel level = (OverworldLevel) Dungeon.level;
			int square = level.townLocal( WorldStructures.TOWN_SIZE/2 * WorldStructures.TOWN_SIZE + WorldStructures.TOWN_SIZE/2 );
			//zoomed out until the whole town fits on the shorter side of the screen
			float zoom = (float) Math.floor( Math.min( width, height ) / (float) (WorldStructures.TOWN_SIZE * DungeonTilemap.SIZE) );
			Camera.main.zoom( Math.max( PixelScene.minZoom, zoom ) );
			Camera.main.panTo( DungeonTilemap.tileCenterToWorld( square ), 0 );
			Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( square ) );
		} );
		delay( 0.5f );
		act( ScreenshotTour::clearLog );
		shot( name );
	}

	private void skyShot( int cycleTurn, String name ){
		act( () -> {
			Dungeon.cycleTurn = cycleTurn;
			ClimateManager.onHeroTurn();
			Game.switchScene( SkyScene.class );
		} );
		until( () -> Game.scene() instanceof SkyScene );
		delay( 2f );
		shot( name );
	}

	// ------------------------------------------------------------------ the dungeon's stack

	//A run walked down the dungeon by its stairs; on every floor with a chasm that shows the floor
	//below (levels/DungeonStack) the chasm is framed and shot, the hero is dropped down it, and where
	//he lands is shot. A check of the real thing: the floors built ahead, the view, the fall.
	private int stackShots, stackPhase, stackFrom = -1;
	private float stackWait, stackTrace;

	private void stackTour(){
		act( () -> {
			WPDSettings.version( Game.versionCode );
			WPDSettings.updates( false );
			WPDSettings.news( false );
			WPDSettings.intro( false );
			Gdx.input.setCursorPosition( 0, Gdx.graphics.getHeight() - 1 );
			GamesInProgress.selectedClass = HeroClass.WARRIOR;
			GamesInProgress.curSlot = 1;
			Dungeon.hero = null;
			Dungeon.daily = Dungeon.dailyReplay = false;
			Dungeon.initSeed();
			Dungeon.seed = Long.getLong( "wpd.screenshots.seed", 20261212L );
			ActionIndicator.clearAction();
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			Game.switchScene( InterlevelScene.class );
		} );
		until( () -> Game.scene() instanceof GameScene );
		delay( 2f );
		steps.add( "gate".equals( System.getProperty( "wpd.screenshots.tour" ) ) ? this::gateStep : this::stackStep );
		act( () -> Gdx.app.exit() );
	}

	//-Dwpd.screenshots.tour=gate: down by the stairs to the first floor with a cracked wall
	//(levels/DungeonStack), a bomb at it, out to the cave through the gap and back in
	private int gatePhase, gateCrack = -1;
	private final java.util.ArrayList<Integer> waterShots = new java.util.ArrayList<>();
	private int waterAt = -1;
	private boolean gateStep(){
		waited = 0;
		if (!(Game.scene() instanceof GameScene) || Game.switchingScene() || Dungeon.level == null || Dungeon.hero == null){
			stackWait = 0;
			return false;
		}
		stackWait += Gdx.graphics.getDeltaTime();
		if (stackWait < 1.5f) return false;
		stackWait = 0;
		Level level = Dungeon.level;
		closeWindows();
		Dungeon.hero.HP = Dungeon.hero.HT;
		switch (gatePhase){
			case 0: {
				xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition down = null;
				if (level instanceof OverworldLevel){
					for (xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition t : level.transitions){
						if (t.destDepth == 1 && t.destBranch == 0) down = t;
					}
				} else {
					//-Dwpd.screenshots.water: no crack; a picture of each floor's water, the cave's and a room's
					if (System.getProperty( "wpd.screenshots.water" ) != null){
						Dungeon.debugNoFog = true;
						Dungeon.observe();
						GameScene.updateFog();
						Camera.main.zoom( Math.max( PixelScene.minZoom, (float) Math.floor( Math.min( width, height ) / (float) (16 * DungeonTilemap.SIZE) ) ) );
						int shots = 0;
						for (int pass = 0; pass < 2 && level.cave != null; pass++){
							int last = -1000;
							for (int c = level.width(); c < level.length() - level.width() && shots < 3 * (pass + 1); c++){
								if (level.map[c] != xyz.gabriwar.warpedpixeldungeon.levels.Terrain.WATER || level.cave[c] != (pass == 0)) continue;
								//the cave's water by the floor's own walls; a room's water anywhere
								boolean near = pass == 1;
								for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) if (!level.cave[c + n]) near = true;
								if (!near || level.distance( c, last ) < 12) continue;
								last = c;
								Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( c ) );
								System.out.println( "water tour: floor " + Dungeon.depth + (pass == 0 ? " cave" : " room") + " water at " + c );
								waterShots.add( c );
								shots++;
							}
						}
						gatePhase = 9;
						return false;
					}
					java.util.ArrayList<Integer> cracks = xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.cracks( level );
					System.out.println( "gate tour: floor " + Dungeon.depth + ", cracks " + cracks );
					if (!cracks.isEmpty()){
						gateCrack = cracks.get( 0 );
						Dungeon.debugNoFog = true;
						Dungeon.observe();
						GameScene.updateFog();
						Camera.main.zoom( Math.max( PixelScene.minZoom, (float) Math.floor( Math.min( width, height ) / (float) (12 * DungeonTilemap.SIZE) ) ) );
						Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( gateCrack ) );
						clearLog();
						gatePhase = 1;
						return false;
					}
					down = level.getTransition( xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.REGULAR_EXIT );
				}
				if (down == null || Dungeon.depth == 4) return true;
				descendBy( down );
				return false;
			}
			case 9: {
				//one picture a step: the camera has to have settled on the cell
				if (waterAt >= 0) capture( String.format( Locale.ROOT, "water_f%02d_%05d", Dungeon.depth, waterAt ) );
				if (!waterShots.isEmpty()){
					waterAt = waterShots.remove( 0 );
					Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( waterAt ) );
					return false;
				}
				waterAt = -1;
				gatePhase = 0;
				xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition next = level.getTransition( xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.REGULAR_EXIT );
				if (next == null || Dungeon.depth >= Integer.getInteger( "wpd.screenshots.water", 7 )) return true;
				descendBy( next );
				return false;
			}
			case 1: {
				capture( "gate_01_crack" );
				//the bomb lies on the floor's side of the wall
				int w = level.width(), at = gateCrack;
				for (int n : new int[]{ -w, 1, w, -1 }){
					if (!level.cave[gateCrack + n] && level.passable[gateCrack + n]) at = gateCrack + n;
				}
				new xyz.gabriwar.warpedpixeldungeon.items.bombs.Bomb().explode( at );
				gatePhase = 2;
				return false;
			}
			case 2: {
				capture( "gate_02_gap" );
				Dungeon.debugNoFog = false;
				System.out.println( "gate tour: the cracked wall is now terrain " + level.map[gateCrack] + ", cracks left "
						+ xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.cracks( level ).size() );
				//through the gap, onto the cave's ground beside it
				int out = -1;
				for (int n : PathFinder.NEIGHBOURS8){
					if (level.cave[gateCrack + n] && level.passable[gateCrack + n]) out = gateCrack + n;
				}
				System.out.println( "gate tour: cave ground beyond the gap: " + out );
				if (out == -1) return true;
				gatePut( out );
				gatePhase = 3;
				return false;
			}
			case 3: {
				Camera.main.zoom( Math.max( PixelScene.minZoom, (float) Math.floor( Math.min( width, height ) / (float) (16 * DungeonTilemap.SIZE) ) ) );
				Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( Dungeon.hero.pos ) );
				capture( "gate_03_outside" );
				//on to where the floor's level ends: the cave slice's own level takes over
				int edge = -1;
				for (int c = 0; c < level.length(); c++){
					if (!level.passable[c] || !xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.edge( level, c )) continue;
					if (edge == -1 || level.trueDistance( c, Dungeon.hero.pos ) < level.trueDistance( edge, Dungeon.hero.pos )) edge = c;
				}
				System.out.println( "gate tour: nearest ground at the floor's end: " + edge );
				if (edge == -1) return true;
				gateFloor = Dungeon.depth;
				gatePut( edge );
				System.out.println( "gate tour: handed to the slice: " + xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.handOver( Dungeon.hero ) );
				gatePhase = 4;
				return false;
			}
			case 4: {
				if (!(level instanceof OverworldLevel)){
					System.out.println( "gate tour: still on floor " + Dungeon.depth );
					return true;
				}
				OverworldLevel ow = (OverworldLevel) level;
				System.out.println( "gate tour: cave depth " + Dungeon.depth + ", hero at " + (ow.worldX() + Dungeon.hero.pos % ow.width()) + ","
						+ (ow.worldY() + Dungeon.hero.pos / ow.width()) + ", terrain " + ow.map[Dungeon.hero.pos] );
				Camera.main.zoom( Math.max( PixelScene.minZoom, (float) Math.floor( Math.min( width, height ) / (float) (16 * DungeonTilemap.SIZE) ) ) );
				Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( Dungeon.hero.pos ) );
				capture( "gate_04_slice" );
				//and back onto the floor's ground
				int in = -1;
				for (int c = 0; c < ow.length(); c++){
					if (!ow.passable[c] || xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.floorAt( -gateFloor,
							ow.worldX() + c % ow.width(), ow.worldY() + c / ow.width() ) == 0) continue;
					if (in == -1 || ow.trueDistance( c, Dungeon.hero.pos ) < ow.trueDistance( in, Dungeon.hero.pos )) in = c;
				}
				System.out.println( "gate tour: nearest ground of the floor on the slice: " + in );
				if (in == -1) return true;
				gatePut( in );
				System.out.println( "gate tour: handed to the floor: " + xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.handOver( Dungeon.hero ) );
				gatePhase = 5;
				return false;
			}
			default:
				System.out.println( "gate tour: floor " + Dungeon.depth + ", hero at " + Dungeon.hero.pos
						+ (level.cave != null && level.cave[Dungeon.hero.pos] ? " on the cave's ground" : " NOT on the cave's ground") );
				Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( Dungeon.hero.pos ) );
				capture( "gate_05_back" );
				return true;
		}
	}

	private int gateFloor;
	private void gatePut( int cell ){
		Dungeon.hero.pos = cell;
		Dungeon.hero.sprite.place( cell );
		Dungeon.observe();
		GameScene.updateFog();
	}

	private void descendBy( xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition t ){
		xyz.gabriwar.warpedpixeldungeon.levels.Level.beforeTransition();
		//a region's story, shown on the way into a floor deeper than any before, waits for a tap
		xyz.gabriwar.warpedpixeldungeon.Statistics.deepestFloor = Math.max( xyz.gabriwar.warpedpixeldungeon.Statistics.deepestFloor, t.destDepth );
		InterlevelScene.curTransition = t;
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene( InterlevelScene.class );
	}

	private boolean stackStep(){
		//the tour's own clock: this one step runs for the whole descent
		waited = 0;
		if (System.getProperty( "wpd.screenshots.trace" ) != null && (stackTrace += Gdx.graphics.getDeltaTime()) > 2f){
			stackTrace = 0;
			System.out.println( "stack tour: scene " + Game.scene().getClass().getSimpleName() + " switching " + Game.switchingScene()
					+ " depth " + Dungeon.depth + " phase " + stackPhase + " wait " + stackWait );
		}
		if (!(Game.scene() instanceof GameScene) || Game.switchingScene() || Dungeon.level == null || Dungeon.hero == null){
			stackWait = 0;
			return false;
		}
		stackWait += Gdx.graphics.getDeltaTime();
		if (stackWait < 1.5f) return false;
		Dungeon.hero.HP = Dungeon.hero.HT;
		Level level = Dungeon.level;
		switch (stackPhase){
			case 0: {
				//arrived: off the surface by the dungeon's gate, off a floor by its chasm or its stairs
				closeWindows();
				if (level instanceof OverworldLevel){
					for (xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition t : level.transitions){
						if (t.destDepth == 1 && t.destBranch == 0){
							descendBy( t );
							return false;
						}
					}
					System.err.println( "stack tour: no way down from the surface" );
					return true;
				}
				System.out.println( "stack tour: floor " + Dungeon.depth + ", built ahead: "
						+ xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.pregenerated );
				if (stackShots >= Integer.getInteger( "wpd.screenshots.max", 8 ) || Dungeon.depth >= 24) return true;
				//the chasm cell with the most of the floor below showing round it
				int best = -1, bestSeen = 0;
				for (int c = 0; c < level.length(); c++){
					if (!level.seesBelow( c )) continue;
					int seen = 0;
					for (int d : PathFinder.NEIGHBOURS9){
						if (c + d >= 0 && c + d < level.length() && level.seesBelow( c + d )) seen++;
					}
					if (seen > bestSeen){
						bestSeen = seen;
						best = c;
					}
				}
				if (best == -1 || Dungeon.bossLevel()){
					xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition t
							= level.getTransition( xyz.gabriwar.warpedpixeldungeon.levels.features.LevelTransition.Type.REGULAR_EXIT );
					if (t == null) return true;
					descendBy( t );
					return false;
				}
				stackFrom = best;
				Dungeon.debugNoFog = true;
				Dungeon.observe();
				GameScene.updateFog();
				Camera.main.zoom( Math.max( PixelScene.minZoom, (float) Math.floor( Math.min( width, height ) / (float) (14 * DungeonTilemap.SIZE) ) ) );
				Camera.main.panTo( DungeonTilemap.tileCenterToWorld( best ), 0 );
				Camera.main.snapTo( DungeonTilemap.tileCenterToWorld( best ) );
				clearLog();
				stackPhase = 1;
				stackWait = 0.8f;
				return false;
			}
			case 1: {
				capture( String.format( Locale.ROOT, "stack_%02d_floor%02d_chasm", stackShots, Dungeon.depth ) );
				Dungeon.debugNoFog = false;
				//down it, the way a step into it goes
				xyz.gabriwar.warpedpixeldungeon.levels.features.Chasm.heroFall( stackFrom );
				stackPhase = 2;
				stackWait = 0;
				return false;
			}
			default: {
				System.out.println( "stack tour: landed on floor " + Dungeon.depth + " at " + Dungeon.hero.pos
						+ ", HP " + Dungeon.hero.HP + "/" + Dungeon.hero.HT );
				capture( String.format( Locale.ROOT, "stack_%02d_floor%02d_landed", stackShots, Dungeon.depth ) );
				stackShots++;
				stackPhase = 0;
				stackWait = 0;
				return false;
			}
		}
	}

	//called once per frame from WarpedPixelDungeon.update(), after the scene updated
	public void update(){
		if (index >= steps.size()) return;

		waited += Gdx.graphics.getDeltaTime();
		if (waited > TIMEOUT) {
			System.err.println( "screenshot tour: timed out at step " + index );
			System.exit( 2 );
		}

		if (steps.get( index ).run()) {
			index++;
			waited = 0;
		}
	}

	private void act( Runnable r ){
		steps.add( () -> { r.run(); return true; } );
	}

	private void until( Step condition ){
		steps.add( () -> condition.run() && !Game.switchingScene() );
	}

	private void delay( float seconds ){
		steps.add( () -> waited >= seconds );
	}

	private void shot( String name ){
		steps.add( () -> { capture( name ); return true; } );
	}

	//the log only redraws when text arrives, so an empty line follows the wipe
	static void clearLog(){
		GameLog.wipe();
		GLog.newLine();
	}

	static void closeWindows(){
		for (Gizmo g : Game.scene().membersView()) {
			if (g instanceof Window) ((Window) g).hide();
		}
	}

	private void capture( String name ){
		if (fbo == null) {
			fbo = new FrameBuffer( Pixmap.Format.RGBA8888, width, height, false );
			//gdx bound its own texture while building the fbo, noosa's cache is stale
			Texture.clear();
		}

		fbo.begin();
		NoosaScript.get().resetCamera();
		Gdx.gl.glDisable( Gdx.gl.GL_SCISSOR_TEST );
		Gdx.gl.glClear( Gdx.gl.GL_COLOR_BUFFER_BIT );
		Game.scene().draw();
		Gdx.gl.glDisable( Gdx.gl.GL_SCISSOR_TEST );
		Pixmap pixmap = Pixmap.createFromFrameBuffer( 0, 0, width, height );
		fbo.end();

		//blending against the cleared fbo leaves partial alpha, the png must be opaque
		ByteBuffer pixels = pixmap.getPixels();
		for (int i = 3; i < pixels.limit(); i += 4) {
			pixels.put( i, (byte) 0xFF );
		}

		PixmapIO.writePNG( Gdx.files.absolute( outDir ).child( name + ".png" ), pixmap, -1, true );
		pixmap.dispose();
		System.out.println( "screenshot tour: " + name );
	}
}
