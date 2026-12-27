/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package xyz.gabriwar.warpedpixeldungeon.scenes;

import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.actors.DayNightCycle;
import xyz.gabriwar.warpedpixeldungeon.actors.GameCalendar;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.BloodMoonBuff;
import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Badges;
import xyz.gabriwar.warpedpixeldungeon.Challenges;
import xyz.gabriwar.warpedpixeldungeon.Chrome;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.GamesInProgress;
import xyz.gabriwar.warpedpixeldungeon.Rankings;
import xyz.gabriwar.warpedpixeldungeon.WPDAction;
import xyz.gabriwar.warpedpixeldungeon.WPDSettings;
import xyz.gabriwar.warpedpixeldungeon.WarpedPixelDungeon;
import xyz.gabriwar.warpedpixeldungeon.Statistics;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Blob;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.AscensionChallenge;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.ChampionEnemy;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Talent;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.DemonSpawner;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Ghoul;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Snake;
import xyz.gabriwar.warpedpixeldungeon.effects.BannerSprites;
import xyz.gabriwar.warpedpixeldungeon.effects.AuroraOverlay;
import xyz.gabriwar.warpedpixeldungeon.effects.RainbowOverlay;
import xyz.gabriwar.warpedpixeldungeon.effects.WeatherOverlay;
import xyz.gabriwar.warpedpixeldungeon.effects.BlobEmitter;
import xyz.gabriwar.warpedpixeldungeon.effects.EmoIcon;
import xyz.gabriwar.warpedpixeldungeon.effects.Flare;
import xyz.gabriwar.warpedpixeldungeon.effects.FloatingText;
import xyz.gabriwar.warpedpixeldungeon.effects.Ripple;
import xyz.gabriwar.warpedpixeldungeon.effects.SpellSprite;
import xyz.gabriwar.warpedpixeldungeon.effects.GuideTrail;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.Afterimage;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FlashGate;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.Fx;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FxBudget;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FxDecal;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FxEmitter;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FxLight;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FxModules;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.FxRing;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.Lit;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.Steps;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.TerrainWatch;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.gas.CellOverlay;
import xyz.gabriwar.warpedpixeldungeon.effects.fx.WaterFX;
import xyz.gabriwar.warpedpixeldungeon.items.Ankh;
import xyz.gabriwar.warpedpixeldungeon.items.Heap;
import xyz.gabriwar.warpedpixeldungeon.items.Honeypot;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.items.artifacts.DriedRose;
import xyz.gabriwar.warpedpixeldungeon.items.potions.Potion;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.InventoryScroll;
import xyz.gabriwar.warpedpixeldungeon.items.scrolls.ScrollOfTeleportation;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.DimensionalSundial;
import xyz.gabriwar.warpedpixeldungeon.items.trinkets.TrinketCatalyst;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.MeleeWeapon;
import xyz.gabriwar.warpedpixeldungeon.journal.Bestiary;
import xyz.gabriwar.warpedpixeldungeon.journal.Document;
import xyz.gabriwar.warpedpixeldungeon.journal.GuideGraph;
import xyz.gabriwar.warpedpixeldungeon.journal.GuideProgress;
import xyz.gabriwar.warpedpixeldungeon.journal.Journal;
import xyz.gabriwar.warpedpixeldungeon.journal.Notes;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.RegularLevel;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.Room;
import xyz.gabriwar.warpedpixeldungeon.levels.rooms.secret.SecretRoom;
import xyz.gabriwar.warpedpixeldungeon.levels.traps.Trap;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.plants.Plant;
import xyz.gabriwar.warpedpixeldungeon.sprites.CharSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.DiscardedItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.HeroSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.tiles.CustomTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTerrainTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTileSheet;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.DungeonWallsTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.FogOfWar;
import xyz.gabriwar.warpedpixeldungeon.tiles.GridTileMap;
import xyz.gabriwar.warpedpixeldungeon.tiles.RaisedTerrainTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.TerrainFeaturesTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.WallBlockingTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.WindSway;
import xyz.gabriwar.warpedpixeldungeon.ui.ActionIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.AttackIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.CrouchIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.SundialIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.Banner;
import xyz.gabriwar.warpedpixeldungeon.ui.BossHealthBar;
import xyz.gabriwar.warpedpixeldungeon.ui.CharHealthIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.GameLog;
import xyz.gabriwar.warpedpixeldungeon.ui.Icons;
import xyz.gabriwar.warpedpixeldungeon.ui.InventoryPane;
import xyz.gabriwar.warpedpixeldungeon.ui.LootIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.MenuPane;
import xyz.gabriwar.warpedpixeldungeon.ui.QuickSlotButton;
import xyz.gabriwar.warpedpixeldungeon.ui.ResumeIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.RightClickMenu;
import xyz.gabriwar.warpedpixeldungeon.ui.StatusPane;
import xyz.gabriwar.warpedpixeldungeon.ui.StyledButton;
import xyz.gabriwar.warpedpixeldungeon.ui.Tag;
import xyz.gabriwar.warpedpixeldungeon.ui.TargetHealthIndicator;
import xyz.gabriwar.warpedpixeldungeon.ui.Toast;
import xyz.gabriwar.warpedpixeldungeon.ui.HudSwap;
import xyz.gabriwar.warpedpixeldungeon.ui.Toolbar;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.windows.WndSupporterThanks;
import xyz.gabriwar.warpedpixeldungeon.windows.WndBag;
import xyz.gabriwar.warpedpixeldungeon.windows.WndGame;
import xyz.gabriwar.warpedpixeldungeon.windows.WndHero;
import xyz.gabriwar.warpedpixeldungeon.windows.WndInfoCell;
import xyz.gabriwar.warpedpixeldungeon.windows.WndInfoItem;
import xyz.gabriwar.warpedpixeldungeon.windows.WndInfoMob;
import xyz.gabriwar.warpedpixeldungeon.windows.WndInfoPlant;
import xyz.gabriwar.warpedpixeldungeon.windows.WndInfoTrap;
import xyz.gabriwar.warpedpixeldungeon.windows.WndKeyBindings;
import xyz.gabriwar.warpedpixeldungeon.windows.WndMessage;
import xyz.gabriwar.warpedpixeldungeon.windows.WndOptions;
import xyz.gabriwar.warpedpixeldungeon.windows.WndResurrect;
import xyz.gabriwar.warpedpixeldungeon.windows.WndUpgrade;
import xyz.gabriwar.warpedpixeldungeon.effects.CheckedCell;
import xyz.gabriwar.warpedpixeldungeon.effects.TargetedCell;
import xyz.gabriwar.warpedpixeldungeon.tiles.WallOcclusionTilemap;
import com.watabou.gltextures.TextureCache;
import com.watabou.input.ControllerHandler;
import com.watabou.input.KeyBindings;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;
import com.watabou.noosa.ui.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class GameScene extends PixelScene {

	static GameScene scene;

	//a wash of colour over the whole arena, for a boss that paints the battlefield with its state
	//(Rat King Adventure's GameScene.Tint), in the UI camera
	public static class Tint extends SkinnedBlock {
		public Tint(){
			super(PixelScene.uiCamera.width, PixelScene.uiCamera.height, Assets.Environment.TINT);
		}

		int hexColor = 0x000000;

		@Override
		public void update() {
			super.update();
			resetColor();
			hardlight(hexColor);
		}

		public void changeColor(int color){
			hexColor = color;
			visible = color != 0x000000;
		}
	}

	private static Tint tint;

	/** Washes the whole scene with `color` (0 clears it). */
	public static void tint(int color){
		if (scene == null || tint == null) return;
		tint.changeColor(color);
	}

	//a game scene built and on screen: the only time its turn loop may take a turn (Actor.process).
	//That thread outlives the scene, waiting, and a co-op player's input wakes it from the network
	//(NetManager.wakeActorThread) whatever the host is looking at
	private static volatile boolean running = false;

	public static boolean running(){
		return running;
	}

	private SkinnedBlock water;
	private DungeonTerrainTilemap tiles;
	private xyz.gabriwar.warpedpixeldungeon.tiles.IceFringeTilemap iceFringe;
	private GridTileMap visualGrid;
	private WallOcclusionTilemap occlusion;
	private TerrainFeaturesTilemap terrainFeatures;
	private RaisedTerrainTilemap raisedTerrain;
	private DungeonWallsTilemap walls;
	private WallBlockingTilemap wallBlocking;
	private ArrayList<Tilemap> customTilemaps = new ArrayList<>();
	private FogOfWar fog;
	private ColorBlock dayNightOverlay;
	// Smooth tint transition state
	private static float curTintR = 0, curTintG = 0, curTintB = 0, curTintA = 0;
	private static float tgtTintR = 0, tgtTintG = 0, tgtTintB = 0, tgtTintA = 0;
	private static final float TINT_LERP_SPEED = 1.5f; // full transition in ~0.7s
	private HeroSprite hero;

	private MenuPane menu;
	private xyz.gabriwar.warpedpixeldungeon.ui.IconButton mapButton;
	private StatusPane status;

	private BossHealthBar boss;

	private GameLog log;

	private static CellSelector cellSelector;
	
	private Group terrain;
	private Group customTiles;
	private Group levelVisuals;
	private Group customTerrain;
	private Group levelWallVisuals;
	private Group customWalls;
	private Group ripples;
	//the effects kit's layers (docs/fx/README.md): under the ripples, what lies under the water's
	//surface and the sheens on it; over the night's tint, the light every emissive effect draws in
	private Group waterLayer;
	private Group subsurface;
	private Group sheen;
	private Group lights;
	private Group plants;
	private Group traps;
	private Group heaps;
	private Group mobs;
	private Group floorEmitters;
	private Group emitters;
	private Group effects;
	private Group gases;
	private Group spells;
	private Group statuses;
	private Group emoicons;
	private Group overFogEffects;
	private Group checkedCells;
	private Group targetedCells;
	private Group healthIndicators;
	private WeatherOverlay weatherOverlay;
	private AuroraOverlay auroraOverlay;
	private RainbowOverlay rainbowOverlay;

	private InventoryPane inventory;
	private float invBottom; // stored insets.bottom for inventory repositioning
	private static int invState = 0; // 0=visible(normal), 1=hidden, 2=expanded

	private Toolbar toolbar;
	private Toast prompt;

	private SundialIndicator sundialIndicator;
	private AttackIndicator attack;
	private LootIndicator loot;
	private ActionIndicator action;
	private ResumeIndicator resume;
	private xyz.gabriwar.warpedpixeldungeon.ui.WaypointIndicator waypointTag;
	private xyz.gabriwar.warpedpixeldungeon.ui.SkillPointsIndicator skillTag;
	private CrouchIndicator crouch;

	{
		inGameScene = true;
	}

	@Override
	public void create() {
		
		if (Dungeon.hero == null || Dungeon.level == null){
			WarpedPixelDungeon.switchNoFade(TitleScene.class);
			return;
		}

		Dungeon.level.playLevelMusic();

		xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.inGame( true );

		WPDSettings.lastClass(Dungeon.hero.heroClass.ordinal());
		
		super.create();
		Camera.main.zoom( GameMath.gate(minZoom, defaultZoom + WPDSettings.zoom(), maxZoom));
		Camera.main.edgeScroll.set(1);

		switch (WPDSettings.cameraFollow()) {
			case 4: default:    Camera.main.setFollowDeadzone(0);      break;
			case 3:             Camera.main.setFollowDeadzone(0.2f);   break;
			case 2:             Camera.main.setFollowDeadzone(0.5f);   break;
			case 1:             Camera.main.setFollowDeadzone(0.9f);   break;
		}

		RectF insets = getCommonInsets();
		//we want to check if large is the same as blocking here
		float largeInsetTop = Game.platform.getSafeInsets(PlatformSupport.INSET_LRG).scale(1f/defaultZoom).top;

		scene = this;
		//the effects kit: this is the render thread, nothing of the last scene's is alive, and the
		//water scrolls at the plain rate until a liquid says otherwise
		Fx.sceneCreated();
		Steps.reset();
		FxBudget.reset();
		FxLight.reset();
		FxDecal.reset();
		FxRing.reset();
		Afterimage.reset();
		WaterFX.sceneCreated();
		waterScroll = 5f;
		lastFrameNanos = 0;

		terrain = new Group();
		add( terrain );

		water = new SkinnedBlock(
			Dungeon.level.width() * DungeonTilemap.SIZE,
			Dungeon.level.height() * DungeonTilemap.SIZE,
			Dungeon.level.waterTex() );
		water.autoAdjust = true;
		terrain.add( water );

		//under the surface (what swims), then the sheens on it, both masked by the shore's tiles
		waterLayer = new Group();
		terrain.add( waterLayer );
		subsurface = new Group();
		waterLayer.add( subsurface );
		sheen = new Group();
		waterLayer.add( sheen );

		ripples = new Group();
		terrain.add( ripples );

		belowGround = new BelowGround();
		terrain.add( belowGround );

		DungeonTileSheet.setupVariance(Dungeon.level.map.length, Dungeon.seedCurDepth());
		//the world's slices pick their alt art from world coordinates: anchor the table before the
		//tilemaps below read it, or the ground first drawn with the random table changes look (not
		//place) wherever a cell is redrawn later - a mined wall, burnt grass (OverworldLevel.addVisuals
		//anchors it again, harmlessly, for the layers built after it)
		if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
			((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).worldAnchorVariance();
		}
		
		tiles = new DungeonTerrainTilemap();
		terrain.add( tiles );
		//a floor that stands in its cave (levels/DungeonStack): the cave's cells in the caves' own tiles
		boolean inCave = Dungeon.level.cave != null && !Assets.Environment.TILES_CAVES.equals( Dungeon.level.tilesTex() );
		if (inCave){
			Tilemap caveGround = new DungeonTerrainTilemap.CaveGround();
			terrain.add( caveGround );
			customTilemaps.add( caveGround );
		}

		iceFringe = new xyz.gabriwar.warpedpixeldungeon.tiles.IceFringeTilemap();
		terrain.add( iceFringe );

		customTiles = new Group();
		terrain.add(customTiles);

		visualGrid = new GridTileMap();
		terrain.add( visualGrid );

		occlusion = new WallOcclusionTilemap();
		terrain.add( occlusion );

		terrainFeatures = new TerrainFeaturesTilemap(Dungeon.level.plants, Dungeon.level.traps);
		terrain.add(terrainFeatures);

		customTerrain = new Group();
		terrain.add(customTerrain);

		levelVisuals = Dungeon.level.addVisuals();
		add(levelVisuals);

		//the place's small life and its sounds (levels/ambience). The life goes ahead of the layers
		//its pictures live in: one taking wing moves to the effects before the floor's layer updates
		//it again, and its pictures are gone before those layers are destroyed
		xyz.gabriwar.warpedpixeldungeon.levels.ambience.DungeonLife life
				= xyz.gabriwar.warpedpixeldungeon.levels.ambience.DungeonLife.forLevel( Dungeon.level );
		if (life != null) add( life );
		xyz.gabriwar.warpedpixeldungeon.levels.ambience.AmbientSounds sounds
				= xyz.gabriwar.warpedpixeldungeon.levels.ambience.AmbientSounds.forLevel( Dungeon.level );
		if (sounds != null) add( sounds );
		//the weather's sounds, on every level: what reaches the hero there they decide themselves
		add( xyz.gabriwar.warpedpixeldungeon.levels.ambience.WeatherSounds.forLevel( Dungeon.level ) );

		floorEmitters = new Group();
		add(floorEmitters);

		heaps = new Group();
		add( heaps );
		
		for ( Heap heap : Dungeon.level.heaps.valueList() ) {
			addHeapSprite( heap );
		}

		//the way to the adventurer's guide, drawn on the floor under everyone's feet
		add( new GuideTrail() );

		emitters = new Group();
		effects = new Group();
		healthIndicators = new Group();
		emoicons = new Group();
		overFogEffects = new Group();
		
		mobs = new Group();
		add( mobs );

		hero = new HeroSprite();
		hero.place( Dungeon.hero.pos );
		hero.updateArmor();
		mobs.add( hero );
		
		for (Mob mob : Dungeon.level.mobs) {
			addMobSprite( mob );
		}

		// Net MP host: re-sprite any remote players. They live in NetManager.netHeroes,
		// not Dungeon.level.mobs, so the loop above misses them on scene rebuild
		// (level transition, return-to-menu, etc.) Without this their sprite is null
		// after rebuild and Hero.act() NPEs in getCloser → sprite.move().
		if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isHost()) {
			for (xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero nh
					: xyz.gabriwar.warpedpixeldungeon.net.NetManager.getNetHeroes()) {
				addNetHero(nh);
			}
		}

		raisedTerrain = new RaisedTerrainTilemap();
		add( raisedTerrain );

		//the overworld's rock seen as the land on top of it (OverworldLevel.rockTopAt): under the
		//walls, which draw only its rims there
		rockTops = new Group();
		add( rockTops );
		if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
			((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).presentSliceViews();
		} else {
			//a floor of the dungeon's stack: the floors below, through its chasms (levels/DungeonStack)
			Dungeon.level.presentStackView();
		}

		walls = new DungeonWallsTilemap();
		add(walls);
		if (inCave){
			Tilemap caveRock = new DungeonWallsTilemap.CaveRock();
			add( caveRock );
			customTilemaps.add( caveRock );
		}

		customWalls = new Group();
		add(customWalls);
		//the sea's art lays its over layer among the custom walls: only once they are on the scene
		if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
			((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).presentSeaArt();
		}

		levelWallVisuals = Dungeon.level.addWallVisuals();
		add( levelWallVisuals );

		wallBlocking = new WallBlockingTilemap();
		add (wallBlocking);

		add( emitters );
		add( effects );

		gases = new Group();
		add( gases );

		for (Blob blob : Dungeon.level.blobs.values()) {
			blob.emitter = null;
			addBlobSprite( blob );
		}


		dayNightOverlay = new ColorBlock(
				Dungeon.level.width() * DungeonTilemap.SIZE,
				Dungeon.level.height() * DungeonTilemap.SIZE,
				0xFFFFFFFF );
		add( dayNightOverlay );
		updateDayNightTint();
		// Snap tint immediately on scene creation (no lerp from black)
		curTintR = tgtTintR;
		curTintG = tgtTintG;
		curTintB = tgtTintB;
		curTintA = tgtTintA;
		dayNightOverlay.hardlight(curTintR, curTintG, curTintB);
		dayNightOverlay.alpha(curTintA);

		//light: over the night's tint, under the weather
		lights = new Group();
		add( lights );

		weatherOverlay = new WeatherOverlay();
		weatherOverlay.setup();
		add( weatherOverlay );

		auroraOverlay = new AuroraOverlay();
		add( auroraOverlay );

		rainbowOverlay = new RainbowOverlay();
		add( rainbowOverlay );

		if (!xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient()) {
			//the overworld IS the surface: depth 0 to the climate, whatever
			//its slot number - at its real depth the weather would stay at
			//the bottom of the dungeon (no rain, ash in the air)
			ClimateManager.onLevelChange( Dungeon.level.climateDepth() );
			updateWeather();
		} else {
			// Apply weather state received from host
			xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver.applyPendingWeather();
		}

		fog = new FogOfWar( Dungeon.level.width(), Dungeon.level.height() );
		add( fog );

		// PLAYER mode bootstraps its own FoV (host's FoV was discarded because the
		// client occupies a different cell). Normal flow runs observe() inside
		// Dungeon.switchLevel(), but net clients skip switchLevel entirely — without
		// this call the player sees a black map until they take their first step.
		if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isPlayer()
				&& Dungeon.hero != null && Dungeon.level != null) {
			Dungeon.observe();
		}

		spells = new Group();
		add( spells );

		add(overFogEffects);

		checkedCells = new Group();
		add(checkedCells);

		targetedCells = new Group();
		add(targetedCells);
		for (TargetedCell cell : TargetedCell.cells.valueList()){
			cell.reset(cell.pos, cell.time);
			targetedCells.add(cell);
		}

		//set these up later so that they can influence previous tilemaps if needed
		for( CustomTilemap visual : Dungeon.level.customTiles){
			addCustomTile(visual);
		}

		for( CustomTilemap visual : Dungeon.level.customTerrain){
			addCustomTerrain(visual);
		}

		for( CustomTilemap visual : Dungeon.level.customWalls){
			addCustomWall(visual);
		}
		
		statuses = new Group();
		add( statuses );
		
		add( healthIndicators );
		//always appears ontop of other health indicators
		add( new TargetHealthIndicator() );
		
		add( emoicons );
		add( new xyz.gabriwar.warpedpixeldungeon.debug.HeatOverlay() );

		//over the world, under the windows and the toolbar (RKA adds it here too)
		tint = new Tint();
		tint.camera = uiCamera;
		tint.autoAdjust = true;
		add( tint );
		tint.visible = false;

		//every layer stands: the effects' areas set themselves up on it, the terrain taken in as seen
		TerrainWatch.resync();
		FxModules.sceneCreated( this );
		
		add( cellSelector = new CellSelector( tiles ) );
		cellSelector.enabled = !xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient();

		int uiSize = WPDSettings.interfaceSize();

		//display cutouts can obstruct various UI elements, so we need to adjust for that sometimes
		float heroPaneExtraWidth = insets.left;
		float menuBarMaxLeft = uiCamera.width-insets.right-MenuPane.WIDTH;
		int hpBarMaxWidth = 50; //default max width
		float[] buffBarRowLimits = new float[9];
		float[] buffBarRowAdjusts = new float[9];

		if (largeInsetTop == 0 && insets.top > 0){
				//smaller non-notch cutouts are of varying size and may obstruct various UI elements
				// some are small hole punches, some are huge dynamic islands
				RectF cutout = Game.platform.getDisplayCutout().scale(1f / defaultZoom);
				//if the cutout is positioned to obstruct the hero portrait in the status pane
				if (cutout.top < 30
						&& cutout.left < 20
						&& cutout.right > 12) {
					heroPaneExtraWidth = Math.max(heroPaneExtraWidth, cutout.right-12);
					//make sure we have space to actually move it though
					heroPaneExtraWidth = Math.min(heroPaneExtraWidth, uiCamera.width - PixelScene.MIN_WIDTH_P);
				}
				//if the cutout is positioned to obstruct the menu bar
				else if (cutout.top < 20
						&& cutout.left < menuBarMaxLeft + MenuPane.WIDTH
						&& cutout.right > menuBarMaxLeft) {
					menuBarMaxLeft = Math.min(menuBarMaxLeft, cutout.left - MenuPane.WIDTH);
					//make sure we have space to actually move it though
					menuBarMaxLeft = Math.max(menuBarMaxLeft, PixelScene.MIN_WIDTH_P-MenuPane.WIDTH);
				}
				//if the cutout is positioned to obstruct the HP bar
				else if (cutout.left < 78
						&& cutout.top < 4
						&& cutout.right > 32) {
					//subtract starting position, but add a bit back due to end of bar
					hpBarMaxWidth = Math.round(cutout.left - 32 + 4);
					hpBarMaxWidth = Math.max(hpBarMaxWidth, 21); //cannot go below 21 (30 effective)
				}
				//if the cutout is positioned to obstruct the buff bar
				if (cutout.left < 84
						&& cutout.top < 10
						&& cutout.right > 32
						&& cutout.bottom > 11) {
					int i = 1;
					int rowTop = 11;
					//in most cases this just obstructs one row, but dynamic island can block more =S
					while (cutout.bottom > rowTop){
						if (i == 1 || cutout.bottom > rowTop+2 ) { //always shorten first row
							//subtract starting position, add a bit back to allow slight overlap
							buffBarRowLimits[i] = cutout.left - 32 + 3;
						} else {
							//if row is only slightly cut off, lower it instead of limiting width
							buffBarRowAdjusts[i] = cutout.bottom - rowTop + 1;
							rowTop += buffBarRowAdjusts[i];
						}
						i++;
						rowTop += 8;
					}
				}
		}

		float screentop = largeInsetTop;
		if (screentop == 0 && uiSize == 0){
			screentop--; //on mobile UI, if we render in fullscreen, clip the top 1px;
		}

		menu = new MenuPane();
		menu.camera = uiCamera;
		menu.setPos( menuBarMaxLeft, screentop);
		add(menu);
		//a fresh guide page, or a page of the basics advised, keeps the journal button flashing
		//across floors (and when it was written while the level loaded) until it is read
		if (guideFlash != null){
			if (GuideProgress.isRead( guideFlash )){
				guideFlash = null;
			} else {
				menu.flashForGuide( guideFlash, guideFlashOpen );
			}
		}

		//the map button sits under the menu pane in the top-right corner, where a map
		//belongs and where nothing else is competing for the corner. Only on the
		//overworld: a dungeon floor has its own map and does not need this one.
		if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) {
			//the chart's slab is a million samples: painted now, on its own thread, so the
			//map is already drawn when the button is first pressed
			xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel ow =
					(xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level;
			xyz.gabriwar.warpedpixeldungeon.ui.WorldChart.prepare( ow.worldSeed,
					ow.worldX + Dungeon.hero.pos % ow.width(), ow.worldY + Dungeon.hero.pos / ow.width() );
			mapButton = new xyz.gabriwar.warpedpixeldungeon.ui.IconButton( Icons.get( Icons.MAGNIFY ) ) {
				@Override
				protected void onClick() {
					if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) {
						GameScene.show( new xyz.gabriwar.warpedpixeldungeon.windows.WndWorldMap(
								(xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level ) );
					}
				}

				@Override
				protected String hoverText() {
					return Messages.titleCase( Messages.get(
							xyz.gabriwar.warpedpixeldungeon.windows.WndWorldMap.class, "title" ) );
				}
			};
			mapButton.camera = uiCamera;
			//the sundial panel owns the strip directly under the menu pane while it
			//is shown: the button sits just left of it, and slides into the corner
			//whenever the panel is hidden
			final float mapRight = uiCamera.width - insets.right;
			final float mapY = menu.bottom() + 2;
			mapButton.setRect( mapRight - SundialIndicator.WIDTH - 20, mapY, 18, 18 );
			final xyz.gabriwar.warpedpixeldungeon.ui.IconButton mb = mapButton;
			mapButton.active = true;
			add( new com.watabou.noosa.Gizmo(){
				private boolean lastShown = WPDSettings.sundial();
				@Override
				public void update(){
					boolean shown = WPDSettings.sundial();
					if (shown != lastShown){
						lastShown = shown;
						mb.setRect( shown ? mapRight - SundialIndicator.WIDTH - 20 : mapRight - 20,
								mapY, 18, 18 );
					}
				}
			} );
			if (!WPDSettings.sundial()){
				mapButton.setRect( mapRight - 20, mapY, 18, 18 );
			}
			add( mapButton );
		}

		float extraRight = uiCamera.width - (menuBarMaxLeft + MenuPane.WIDTH);
		if (extraRight > 0){
			SkinnedBlock bar = new SkinnedBlock(extraRight, 20, TextureCache.createSolid(0x88000000));
			bar.x = uiCamera.width - extraRight;
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(uiCamera.width - extraRight, 0, extraRight, 20);
			blocker.camera = uiCamera;
			add(blocker);
		}

		status = new StatusPane( WPDSettings.interfaceSize() > 0 );
		status.camera = uiCamera;
		StatusPane.heroPaneExtraWidth = heroPaneExtraWidth;
		StatusPane.hpBarMaxWidth = hpBarMaxWidth;
		StatusPane.buffBarRowMaxWidths = buffBarRowLimits;
		StatusPane.buffBarRowAdjusts = buffBarRowAdjusts;
		status.setRect(insets.left, uiSize > 0 ? uiCamera.height-39-insets.bottom : screentop, uiCamera.width - insets.left - insets.right, 0 );
		add(status);

		//multiplayer party pane — pinned to the top-center of the safe area. It
		//self-centers on every rebuild (its width isn't known until then).
		if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isActive()) {
			xyz.gabriwar.warpedpixeldungeon.net.ui.NetTurnIndicator turnInd =
					new xyz.gabriwar.warpedpixeldungeon.net.ui.NetTurnIndicator();
			turnInd.camera = uiCamera;
			float netCenterX = insets.left + (uiCamera.width - insets.left - insets.right) / 2f;
			float netTop = Math.max(insets.top, screentop) + 2;
			turnInd.anchorTopCenter(netCenterX, netTop);
			add(turnInd);
		}

		if (uiSize < 2 && largeInsetTop != 0) {
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, largeInsetTop, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(0, 0, uiCamera.width, largeInsetTop);
			blocker.camera = uiCamera;
			add(blocker);
		}

		boss = new BossHealthBar();
		boss.camera = uiCamera;
		boss.setPos( (uiCamera.width - boss.width())/2, screentop + (landscape() ? 7 : 26));
		if (buffBarRowLimits[2] != 0){
			//if we potentially have a 3rd buff bar row, lower by 7px
			boss.setPos(boss.left(), boss.top() + 7);
		} else if (buffBarRowAdjusts[2] != 0){
			//
			boss.setPos(boss.left(), boss.top() + buffBarRowAdjusts[2]);
		}
		add(boss);

		resume = new ResumeIndicator();
		resume.camera = uiCamera;
		add( resume );

		waypointTag = new xyz.gabriwar.warpedpixeldungeon.ui.WaypointIndicator();
		waypointTag.camera = uiCamera;
		add( waypointTag );

		skillTag = new xyz.gabriwar.warpedpixeldungeon.ui.SkillPointsIndicator();
		skillTag.camera = uiCamera;
		add( skillTag );

		action = new ActionIndicator();
		action.camera = uiCamera;
		add( action );

		loot = new LootIndicator();
		loot.camera = uiCamera;
		add( loot );

		sundialIndicator = new SundialIndicator();
		sundialIndicator.camera = uiCamera;
		//top-right, unfolding under the menu pane (whose sundial cell toggles it), clear
		//of the toolbar/tag/log traffic at the bottom. It slides below the boss health
		//bar when one is up and would overlap.
		SundialIndicator.anchor(
				uiCamera.width - insets.right,
				menu,
				boss.left() + boss.width(),
				boss.bottom() + 2 );
		add( sundialIndicator );

		attack = new AttackIndicator();
		attack.camera = uiCamera;
		add( attack );

		crouch = new CrouchIndicator();
		crouch.camera = uiCamera;
		add( crouch );

		log = new GameLog();
		log.camera = uiCamera;
		log.newLine();
		add( log );

		if (uiSize > 0){
			bringToFront(status);
		}

		//the toolbar and the inventory pane live on their own, smaller camera
		//(PixelScene.toolbarCamera): the safe insets in its units are k times the UI's
		toolbar = new Toolbar();
		toolbar.camera = toolbarCamera;
		add( toolbar );
		float k = uiCamera.zoom / toolbarCamera.zoom;

		if (uiSize == 2) {
			invBottom = insets.bottom * k;
			inventory = new InventoryPane();
			inventory.camera = toolbarCamera;
			inventory.setPos(toolbarCamera.width - inventory.width() - insets.right * k, toolbarCamera.height - inventory.height() - invBottom);
			add(inventory);

			toolbar.setRect( insets.left * k, toolbarCamera.height - toolbar.height() - inventory.height() - invBottom, toolbarCamera.width - insets.right * k, toolbar.height() );
		} else {
			toolbar.setRect( insets.left * k, toolbarCamera.height - toolbar.height() - insets.bottom * k, toolbarCamera.width - insets.right * k, toolbar.height() );
		}

		if (insets.bottom > 0){
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, insets.bottom, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			bar.y = uiCamera.height - insets.bottom;
			add(bar);

			PointerArea blocker = new PointerArea(0, uiCamera.height - insets.bottom, uiCamera.width, insets.bottom);
			blocker.camera = uiCamera;
			add(blocker);
		}

		layoutTags();

		if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient()) {
			// Remote clients skip all game-logic init (talents, badges, quests, etc.)
			Camera.main.snapTo(hero.center().x, hero.center().y);
			fog.updateFog();
			if (wallBlocking != null) wallBlocking.updateMap();
			afterObserve();
			xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver.applyPendingBoss(
					xyz.gabriwar.warpedpixeldungeon.net.NetVisuals.getSpectatorMobs());
			//a remote player's turn is granted once, by the host's YOUR_TURN, and it is
			//the scene that acts on it. Any scene built after that grant - a rotation, or
			//the second full state a held join produces - comes up with a fresh cell
			//selector: input off, no listener, hero not ready, and every tap refused. A
			//client has no actor thread to put any of it back, so the new scene re-applies
			//the grant itself. This has to happen before the return below, which is where
			//client scene setup ends
			if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isMyTurn()){
				enablePlayerInput();
				if (Dungeon.hero != null) Dungeon.hero.ready = true;
			}
			fadeIn();
			return;
		}

		switch (InterlevelScene.mode) {
			case RESURRECT:
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				ScrollOfTeleportation.appearVFX( Dungeon.hero );
				SpellSprite.show(Dungeon.hero, SpellSprite.ANKH);
				new Flare( 5, 16 ).color( 0xFFFF00, true ).show( hero, 4f ) ;
				break;
			case RETURN:
				if (Dungeon.level.pit[Dungeon.hero.pos] && !Dungeon.hero.flying){
					//delay this so falling into the chasm processes properly
					WarpedPixelDungeon.runOnRenderThread(new Callback() {
						@Override
						public void call() {
							ScrollOfTeleportation.appearVFX(Dungeon.hero);
						}
					});
				} else {
					ScrollOfTeleportation.appearVFX(Dungeon.hero);
				}
				break;
			case DESCEND:
			case FALL:
				if (Dungeon.hero.isAlive()) {
					Badges.validateNoKilling();
				}
				break;
		}

		ArrayList<Item> dropped = Dungeon.droppedItems.get( Dungeon.chasmKey( Dungeon.depth ) );
		if (dropped != null) {
			for (Item item : dropped) {
				//under where it fell, on a floor of the dungeon's stack (levels/DungeonStack)
				int pos = xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.itemLanding( Dungeon.level, item );
				if (pos == -1) pos = Dungeon.level.randomRespawnCell( null );
				if (pos == -1) pos = Dungeon.level.entrance();
				if (item instanceof Potion) {
					((Potion) item).shatter(pos);
				} else if (item instanceof Plant.Seed && !Dungeon.isChallenged(Challenges.NO_HERBALISM)) {
					Dungeon.level.plant((Plant.Seed) item, pos);
				} else if (item instanceof Honeypot) {
					Dungeon.level.drop(((Honeypot) item).shatter(null, pos), pos);
				} else {
					Dungeon.level.drop(item, pos);
				}
			}
			Dungeon.droppedItems.remove( Dungeon.chasmKey( Dungeon.depth ) );
		}

		Dungeon.hero.next();

		switch (InterlevelScene.mode){
			case FALL: case DESCEND: case CONTINUE:
				Camera.main.snapTo(hero.center().x, hero.center().y - DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			case ASCEND:
				Camera.main.snapTo(hero.center().x, hero.center().y + DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			default:
				Camera.main.snapTo(hero.center().x, hero.center().y);
		}
		Camera.main.panTo(hero.center(), 2.5f);

		//a step between a dungeon floor and the cave it stands in (levels/DungeonStack) is told as nothing
		final boolean crossed = xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.crossed;
		xyz.gabriwar.warpedpixeldungeon.levels.DungeonStack.crossed = false;
		if (InterlevelScene.mode != InterlevelScene.Mode.NONE) {
			if (crossed) {
				//no arrival
			} else if (Dungeon.depth == Statistics.deepestFloor
					&& (InterlevelScene.mode == InterlevelScene.Mode.DESCEND || InterlevelScene.mode == InterlevelScene.Mode.FALL)) {
				GLog.h(Messages.get(this, "descend"), arrivalPlace());
				Sample.INSTANCE.play(Assets.Sounds.DESCEND);

				if (Dungeon.depth == 1) {
					GLog.i(GameCalendar.dateString());
					String phaseMsg = Messages.get(DayNightCycle.class, DayNightCycle.phase().name().toLowerCase());
					if (phaseMsg != null && !phaseMsg.startsWith("!!!")) {
						GLog.i(phaseMsg);
					}
				}
				
				for (Char ch : Actor.chars()){
					if (ch instanceof DriedRose.GhostHero){
						((DriedRose.GhostHero) ch).sayAppeared();
					}
				}

				int spawnersAbove = Statistics.spawnersAlive;
				if (spawnersAbove > 0 && Dungeon.depth <= 25) {
					for (Mob m : Dungeon.level.mobs) {
						if (m instanceof DemonSpawner && ((DemonSpawner) m).spawnRecorded) {
							spawnersAbove--;
						}
					}

					if (spawnersAbove > 0) {
						GLog.newLine();
						if (Dungeon.bossLevel()) {
							GLog.n(Messages.get(this, "spawner_warn_final"));
						} else {
							GLog.n(Messages.get(this, "spawner_warn"));
						}
					}
				}
				
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESET) {
				GLog.h(Messages.get(this, "warp"));
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESURRECT) {
				GLog.h(Messages.get(this, "resurrect"), arrivalPlace());
			} else if (Dungeon.firstArrival) {
				GLog.h(Messages.get(this, "arrive"), arrivalPlace());
			} else {
				GLog.h(Messages.get(this, "return"), arrivalPlace());
			}
			//the old safe room's removal, told while the save loaded (homestead.legacy)
			xyz.gabriwar.warpedpixeldungeon.homestead.legacy.SafeRoomMigration.tell();

			//lunar flavour on arriving at a dungeon floor: the moon reaches down here
			if (!crossed && Dungeon.branch == 0 && Dungeon.depth >= 1 && Dungeon.depth <= 26) {
				if (ClimateManager.isLunarEclipse() || Dungeon.hero.buff(BloodMoonBuff.class) != null) {
					GLog.w(Messages.get(this, "blood_moon"));
				} else if (GameCalendar.isFullMoon()) {
					GLog.w(Messages.get(this, "full_moon"));
				} else if (GameCalendar.isNewMoon()) {
					GLog.w(Messages.get(this, "new_moon"));
				}
			}

			if (Dungeon.hero.hasTalent(Talent.ROGUES_FORESIGHT)
					&& Dungeon.level instanceof RegularLevel && Dungeon.branch == 0){
				int reqSecrets = Dungeon.level.feeling == Level.Feeling.SECRETS ? 2 : 1;
				for (Room r : ((RegularLevel) Dungeon.level).rooms()){
					if (r instanceof SecretRoom) reqSecrets--;
				}

				//75%/100% chance, use level's seed so that we get the same result for the same level
				//offset seed slightly to avoid output patterns
				Random.pushGenerator(Dungeon.seedCurDepth()+1);
					if (reqSecrets <= 0 && Random.Int(4) < 2+Dungeon.hero.pointsInTalent(Talent.ROGUES_FORESIGHT)){
						GLog.p(Messages.get(this, "secret_hint"));
						//at +3 he knows where: the secret rooms are drawn on the map
						if (Dungeon.hero.pointsInTalent(Talent.ROGUES_FORESIGHT) >= 3){
							for (Room r : ((RegularLevel) Dungeon.level).rooms()){
								if (r instanceof SecretRoom){
									for (int x = r.left; x <= r.right; x++){
										for (int y = r.top; y <= r.bottom; y++){
											Dungeon.level.mapped[x + y * Dungeon.level.width()] = true;
										}
									}
								}
							}
							GameScene.updateFog();
						}
					}
				Random.popGenerator();
			}

			boolean unspentTalents = false;
			for (int i = 1; i <= Dungeon.hero.talents.size(); i++){
				if (Dungeon.hero.talentPointsAvailable(i) > 0){
					unspentTalents = true;
					break;
				}
			}
			if (unspentTalents){
				GLog.newLine();
				GLog.w( Messages.get(Dungeon.hero, "unspent") );
				StatusPane.talentBlink = 10f;
				WndHero.lastIdx = 1;
			}

			switch (Dungeon.level.feeling) {
				case CHASM:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.CHASM_FLOOR);
					break;
				case WATER:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.WATER_FLOOR);
					break;
				case GRASS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.GRASS_FLOOR);
					break;
				case DARK:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.DARK_FLOOR);
					break;
				case LARGE:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.LARGE_FLOOR);
					break;
				case TRAPS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.TRAPS_FLOOR);
					break;
				case SECRETS:
					GLog.w(Dungeon.level.feeling.desc());
					Notes.add(Notes.Landmark.SECRETS_FLOOR);
					break;
			}

			for (Mob mob : Dungeon.level.mobs) {
				if (!mob.buffs(ChampionEnemy.class).isEmpty()) {
					GLog.w(Messages.get(ChampionEnemy.class, "warn"));
				}
			}

			if (Dungeon.hero.buff(AscensionChallenge.class) != null){
				Dungeon.hero.buff(AscensionChallenge.class).saySwitch();
			}

			DimensionalSundial.sundialWarned = true;
			if (DimensionalSundial.spawnMultiplierAtCurrentTime() > 1){
				GLog.w(Messages.get(DimensionalSundial.class, "warning"));
			} else {
				DimensionalSundial.sundialWarned = false;
			}

			InterlevelScene.mode = InterlevelScene.Mode.NONE;

			
		}

		//Tutorial: its page read in the guide itself (the journal's guide tab) ends it
		if (WPDSettings.intro() && GuideProgress.isRead( GuideGraph.BASICS_INTRO )){
			endIntro();
		}
		if (WPDSettings.intro()){

			if (GuideProgress.pageFound( GuideGraph.BASICS_INTRO )){
				GameScene.adviseGuide( GuideGraph.BASICS_INTRO, true );
			} else if (ControllerHandler.isControllerConnected()) {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_controller"));
			} else if (WPDSettings.interfaceSize() == 0) {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_mobile"));
			} else {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_desktop"));
			}
			toolbar.visible = toolbar.active = false;
			status.visible = status.active = false;
			if (inventory != null) inventory.visible = inventory.active = false;
		}

		if (!WPDSettings.intro() && Rankings.INSTANCE.totalNumber > 0){
			GameScene.adviseGuide( GuideGraph.BASICS_DEFEAT );
		}
		//a hero unlocked in an earlier run (by its badge: a debug build opens every hero): the page
		//on heroes and classes
		if (!WPDSettings.intro()){
			for (Badges.Badge b : Badges.Badge.values()){
				if (b.name().startsWith( "UNLOCK_" ) && Badges.isUnlocked( b )){
					GameScene.adviseGuide( GuideGraph.TOPIC_HEROES );
					break;
				}
			}
		}

		TrinketCatalyst cata = Dungeon.hero.belongings.getItem(TrinketCatalyst.class);
		if (cata != null && cata.hasRolledTrinkets()){
			addToFront(new TrinketCatalyst.WndTrinket(cata));
		}

		updateItemDisplays = true; // ensure HUD reflects loaded inventory (bags bypass collect())
		restoreInvState();
		WndSupporterThanks.showIfPending(this);
		//every supporter hears once of their Discord line, past subscribers too
		xyz.gabriwar.warpedpixeldungeon.windows.WndSupporterDiscord.tellOnce(this);
		fadeIn();

		//a debug scene asked for on the command line is set up now that the scene stands
		xyz.gabriwar.warpedpixeldungeon.debug.DebugScenes.applyRequested();
		//re-show WndResurrect if needed
		if (!Dungeon.hero.isAlive()){
			//check if hero has an unblessed ankh
			Ankh ankh = null;
			for (Ankh i : Dungeon.hero.belongings.getAllItems(Ankh.class)){
				if (!i.isBlessed()){
					ankh = i;
				}
			}
			if (ankh != null && GamesInProgress.gameExists(GamesInProgress.curSlot)) {
				add(new WndResurrect(ankh));
			} else {
				gameOver();
			}
		}

		running = true;
	}
	
	public void destroy() {

		xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.inGame( false );
		
		//no more turns for this scene's game, however its loop is woken
		running = false;

		//tell the actor thread to finish, then wait for it to complete any actions it may be doing.
		if (!waitForActorThread( 4500, true )){
			Throwable t = new Throwable();
			t.setStackTrace(actorThread.getStackTrace());
			throw new RuntimeException("timeout waiting for actor thread! ", t);
		}

		Emitter.freezeEmitters = false;

		//the build bar and its ghosts go with this screen: placing is forgotten, not taken down
		xyz.gabriwar.warpedpixeldungeon.homestead.building.BuildPlacer.forget();
		
		scene = null;
		Badges.saveGlobal();
		Journal.saveGlobal();
		
		super.destroy();
	}
	
	//where the hero just arrived, as the log should name it: the surface and the town's
	//rooms have names, the dungeon proper has floors. "floor 97" was the overworld's
	//slot number leaking into the log
	private static String arrivalPlace(){
		return Dungeon.numberedFloor()
				? Messages.get(GameScene.class, "place_floor", Dungeon.placeName(), Dungeon.depth)
				: Dungeon.placeName();
	}

	public static void endActorThread(){
		if (actorThread != null && actorThread.isAlive()){
			Actor.keepActorThreadAlive = false;
			actorThread.interrupt();
		}
	}

	/** Ends the actor thread and waits (a second at most) for it to finish the act it is in:
	 *  the game it runs is about to be replaced under it (SpectatorReceiver's full state). */
	public static void stopActorThread(){
		Thread t = actorThread;
		endActorThread();
		if (t != null && t != Thread.currentThread()){
			try {
				t.join( 1000 );
			} catch (InterruptedException e){
				Thread.currentThread().interrupt();
			}
		}
	}

	public boolean waitForActorThread(int msToWait, boolean interrupt){
		if (actorThread == null || !actorThread.isAlive()) {
			return true;
		}
		synchronized (actorThread) {
			if (interrupt) actorThread.interrupt();
			try {
				actorThread.wait(msToWait);
			} catch (InterruptedException e) {
				WarpedPixelDungeon.reportException(e);
			}
			return !Actor.processing();
		}
	}
	
	@Override
	public synchronized void onPause() {
		xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.paused();
		if (xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient()) return;
		try {
			if (!Dungeon.hero.ready) waitForActorThread(500, false);
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			WarpedPixelDungeon.reportException(e);
		}
	}

	private static Thread actorThread;
	
	//sometimes UI changes can be prompted by the actor thread.
	// We queue any removed element destruction, rather than destroying them in the actor thread.
	private ArrayList<Gizmo> toDestroy = new ArrayList<>();

	//the actor thread processes at a maximum of 60 times a second
	//this caps the speed of resting for higher refresh rate displays
	private float notifyDelay = 1/60f;

	public static boolean updateItemDisplays = false;

	public static boolean tagDisappeared = false;
	public static boolean updateTags = false;

	private static float waterOfs = 0;

	/** How fast the water's surface scrolls, px/s: the plain rate, set per liquid by the water's
	 *  life (lava crawls at 2, the city's oil at 3.5); back to 5 with every scene. */
	public static float waterScroll = 5f;

	//the real time of the last frame, for the effects' budget
	private static long lastFrameNanos = 0;

	@Override
	public synchronized void update() {
		xyz.gabriwar.warpedpixeldungeon.debug.FreezeWatchdog.frame();
		frameId++;
		lastOffset = null;

		if (updateItemDisplays){
			updateItemDisplays = false;
			QuickSlotButton.refresh();
			InventoryPane.refresh();
			repositionInv();
			if (ActionIndicator.action instanceof MeleeWeapon.Charger) {
				//Champion weapon swap uses items, needs refreshing whenever item displays are updated
				ActionIndicator.refresh();
			}
		}

		if (Dungeon.hero == null || scene == null) {
			return;
		}

		super.update();

		if (!xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient()) {
			updateDayNightTint();
			updateWeather();
		}
		lerpDayNightTint(Game.elapsed);

		if (notifyDelay > 0) notifyDelay -= Game.elapsed;

		long nanos = System.nanoTime();
		FxBudget.frame( lastFrameNanos == 0 ? 0f : (nanos - lastFrameNanos) / 1e9f );
		lastFrameNanos = nanos;
		Fx.frame();
		WindSway.frame();
		WaterFX.frame();
		TerrainWatch.drain();

		if (!Emitter.freezeEmitters) {
			waterOfs -= waterScroll * Game.elapsed;
			water.offsetTo( 0, waterOfs );
			waterOfs = water.offsetY(); //re-assign to account for auto adjust
		}

		if (!xyz.gabriwar.warpedpixeldungeon.net.NetManager.isNetClient()
				&& !Actor.processing() && Dungeon.hero.isAlive()) {
			if (actorThread == null || !actorThread.isAlive()) {
				
				actorThread = new Thread() {
					@Override
					public void run() {
						Actor.process();
					}
				};

				//if cpu cores are limited, game should prefer drawing the current frame
				if (Runtime.getRuntime().availableProcessors() == 1) {
					actorThread.setPriority(Thread.NORM_PRIORITY - 1);
				}
				actorThread.setName("WPD Actor Thread");
				Thread.currentThread().setName("WPD Render Thread");
				Actor.keepActorThreadAlive = true;
				actorThread.start();
			} else if (notifyDelay <= 0f) {
				notifyDelay += 1/60f;
				synchronized (actorThread) {
					actorThread.notify();
				}
			}
		}

		if (Dungeon.hero.ready && Dungeon.hero.paralysed == 0) {
			log.newLine();
		}

		if (updateTags){
			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;
			tagWaypoint = waypointTag.visible;
			tagSkills = skillTag.visible;
			tagCrouch = crouch.visible;

			layoutTags();

		} else if (tagAttack != attack.active ||
				tagLoot != loot.visible ||
				tagAction != action.visible ||
				tagResume != resume.visible ||
				tagWaypoint != waypointTag.visible ||
				tagSkills != skillTag.visible ||
				tagCrouch != crouch.visible) {

			boolean tagAppearing = (attack.active && !tagAttack) ||
									(loot.visible && !tagLoot) ||
									(action.visible && !tagAction) ||
									(resume.visible && !tagResume) ||
									(waypointTag.visible && !tagWaypoint) ||
									(skillTag.visible && !tagSkills) ||
									(crouch.visible && !tagCrouch);

			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;
			tagWaypoint = waypointTag.visible;
			tagSkills = skillTag.visible;
			tagCrouch = crouch.visible;

			//if a new tag appears, re-layout tags immediately
			//otherwise, wait until the hero acts, so as to not suddenly change their position
			if (tagAppearing)   layoutTags();
			else                tagDisappeared = true;

		}

		// Net players: gate the cursor on THIS client's turn, not Dungeon.hero.ready
		// (the host's hero mirror). Runs every frame, so it would otherwise re-disable
		// input after any window closes.
		cellSelector.enable(xyz.gabriwar.warpedpixeldungeon.net.NetManager.isPlayer()
				? xyz.gabriwar.warpedpixeldungeon.net.NetManager.isMyTurn()
				: Dungeon.hero.ready);

		if (!toDestroy.isEmpty()) {
			for (Gizmo g : toDestroy) {
				g.destroy();
			}
			toDestroy.clear();
		}
	}

	private static Point lastOffset = null;

	@Override
	public synchronized Gizmo erase (Gizmo g) {
		Gizmo result = super.erase(g);
		if (result instanceof Window){
			lastOffset = ((Window) result).getOffset();
		}
		return result;
	}

	private boolean tagAttack    = false;
	private boolean tagLoot      = false;
	private boolean tagAction    = false;
	private boolean tagResume    = false;
	private boolean tagWaypoint  = false;
	private boolean tagSkills    = false;
	private boolean tagCrouch    = false;

	public static void layoutTags() {

		updateTags = false;

		if (scene == null) return;

		//move the camera center up a bit if we're on full UI and it is taking up lots of space
		if (scene.inventory != null && scene.inventory.visible
				&& (uiCamera.width < 460 && uiCamera.height < 300)){
			Camera.main.setCenterOffset(0, Math.min(300-uiCamera.height, 460-uiCamera.width) / Camera.main.zoom);
		} else {
			Camera.main.setCenterOffset(0, 0);
		}
		//Camera.main.panTo(Dungeon.hero.sprite.center(), 5f);

		//adjust spacing for elements based on display cutouts
		// We use ALL here as some elements can be a fair but up the side of the screen
		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_ALL );
		insets = insets.scale(1f / uiCamera.zoom);

		boolean tagsOnLeft = WPDSettings.flipTags();
		float tagWidth = Tag.SIZE + (tagsOnLeft ? insets.left : insets.right);
		float tagLeft = tagsOnLeft ? 0 : uiCamera.width - tagWidth;

		float y = WPDSettings.interfaceSize() == 0 ? toolbarTopInUi()-2 : scene.status.top()-2;
		if (scene.tagCrouch) {
			y -= Tag.SIZE;
		}
		if (WPDSettings.interfaceSize() == 0){
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, uiCamera.width - tagWidth - insets.right, 0);
			} else {
				scene.log.setRect(insets.left, y, uiCamera.width - tagWidth - insets.left, 0);
			}
		} else {
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, 160 - tagWidth, 0);
			} else {
				scene.log.setRect(insets.left, y, 160 - insets.left, 0);
			}
		}

		float pos = toolbarTopInUi();
		if (tagsOnLeft && WPDSettings.interfaceSize() > 0){
			pos = scene.status.top();
		}

		//Crouch is always anchored to the left edge, independent of the other tags. Laid out
		//first so that a flipped tag stack starts above it instead of on top of it - and in
		//full UI it anchors to the status pane, which spans the whole width down there.
		if (scene.tagCrouch) {
			float crouchTagWidth = Tag.SIZE + insets.left;
			float crouchTop = WPDSettings.interfaceSize() == 0 ? toolbarTopInUi() : scene.status.top();
			scene.crouch.setRect( 0, crouchTop - Tag.SIZE, crouchTagWidth, Tag.SIZE );
			//left-edge tag: flip so the rounded corner faces inward and the flat side
			//bleeds off the screen edge (unflipped looks cut off, only rounded on the left)
			scene.crouch.flip( true );
			if (tagsOnLeft) {
				pos = scene.crouch.top();
			}
		}

		pos = stackTag( scene.attack, scene.tagAttack, tagLeft, tagWidth, pos, tagsOnLeft );
		pos = stackTag( scene.loot, scene.tagLoot, tagLeft, tagWidth, pos, tagsOnLeft );
		pos = stackTag( scene.action, scene.tagAction, tagLeft, tagWidth, pos, tagsOnLeft );
		pos = stackTag( scene.resume, scene.tagResume, tagLeft, tagWidth, pos, tagsOnLeft );
		pos = stackTag( scene.waypointTag, scene.tagWaypoint, tagLeft, tagWidth, pos, tagsOnLeft );
		pos = stackTag( scene.skillTag, scene.tagSkills, tagLeft, tagWidth, pos, tagsOnLeft );

	}
	
	//a tag stacks up from pos; a hidden one is placed where it would come up as well, taking no
	//room: the actor thread can show it (a monster in reach) in a frame drawn before the next
	//layout, and a tag never placed is drawn in the screen's top-left corner
	private static float stackTag( Tag tag, boolean shown, float left, float width, float pos, boolean flip ){
		tag.setRect( left, pos - Tag.SIZE, width, Tag.SIZE );
		tag.flip( flip );
		return shown ? tag.top() : pos;
	}

	@Override
	protected void onBackPressed() {
		if (!cancel()) {
			add( new WndGame() );
		}
	}

	public void addCustomTile( CustomTilemap visual){
		Tilemap t = visual.create();
		customTiles.add( t );
		customTilemaps.add( t );
	}

	public void addCustomTerrain(CustomTilemap visual){
		Tilemap t = visual.create();
		customTerrain.add( t );
		customTilemaps.add( t );
	}

	public void addCustomWall( CustomTilemap visual){
		Tilemap t = visual.create();
		customWalls.add( t );
		customTilemaps.add( t );
	}

	private void addHeapSprite( Heap heap ) {
		ItemSprite sprite = heap.sprite = (ItemSprite)heaps.recycle( ItemSprite.class );
		sprite.revive();
		sprite.link( heap );
		heaps.add( sprite );
	}
	
	private void addDiscardedSprite( Heap heap ) {
		heap.sprite = (DiscardedItemSprite)heaps.recycle( DiscardedItemSprite.class );
		heap.sprite.revive();
		heap.sprite.link( heap );
		heaps.add( heap.sprite );
	}
	
	private void addBlobSprite( final Blob gas ) {
		if (gas.emitter == null) {
			blobEmitter( gas, lights, gases );
		}
	}

	//a blob's emitter among the gases, or for one that is light in the light layer with its
	//matter's companion among the gases
	private static void blobEmitter( Blob gas, Group lights, Group gases ){
		BlobEmitter e = new BlobEmitter( gas );
		if (gas.emissive() && lights != null) {
			lights.add( e );
			gases.add( e.matter() );
		} else {
			gases.add( e );
		}
	}
	
	private synchronized void addMobSprite( Mob mob ) {
		CharSprite sprite = mob.sprite();
		sprite.visible = sprite.visibleOutOfFFOV || Dungeon.level.heroFOV[mob.pos];
		mobs.add( sprite );
		sprite.link( mob );
		sortMobSprites();
		if (mob instanceof xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver.SpectatorMob) {
			xyz.gabriwar.warpedpixeldungeon.net.NetManager.log("[NET-CLI] addMobSprite for " + mob.getClass().getSimpleName()
					+ " pos=" + mob.pos
					+ " spriteClass=" + (sprite == null ? "null" : sprite.getClass().getSimpleName())
					+ " visible=" + (sprite == null ? "n/a" : sprite.visible)
					+ " fovAtPos=" + Dungeon.level.heroFOV[mob.pos]);
		}
	}

	//ensures that mob sprites are drawn from top to bottom, in case of overlap
	public static void sortMobSprites(){
		if (scene != null){
			synchronized (scene) {
				scene.mobs.sort(new Comparator() {
					@Override
					public int compare(Object a, Object b) {
						//elements that aren't visual go to the end of the list
						if (a instanceof Visual && b instanceof Visual) {
							return (int) Math.signum((((Visual) a).y + ((Visual) a).height())
									- (((Visual) b).y + ((Visual) b).height()));
						} else if (a instanceof Visual){
							return -1;
						} else if (b instanceof Visual){
							return 1;
						} else {
							return 0;
						}
					}
				});
			}
		}
	}
	
	private synchronized void prompt( String text ) {
		
		if (prompt != null) {
			prompt.killAndErase();
			toDestroy.add(prompt);
			prompt = null;
		}
		
		if (text != null) {
			prompt = new Toast( text ) {
				@Override
				protected void onClose() {
					cancel();
				}
			};
			prompt.camera = uiCamera;
			prompt.setPos( (uiCamera.width - prompt.width()) / 2, uiCamera.height - 60 );

			//the inventory pane is on the toolbar's camera: its left edge in UI units
			float invLeft = inventory == null ? 0 : inventory.left() * toolbarCamera.zoom / uiCamera.zoom;
			if (inventory != null && inventory.visible && prompt.right() > invLeft - 10){
				prompt.setPos(invLeft - prompt.width() - 10, prompt.top());
			}

			add( prompt );
		}
	}
	
	private void showBanner( Banner banner ) {
		banner.camera = uiCamera;

		float offset = Camera.main.centerOffset.y;
		banner.x = align( uiCamera, (uiCamera.width - banner.width) / 2 );
		banner.y = align( uiCamera, (uiCamera.height - banner.height) / 2 - 32 - offset );

		addToFront( banner );
	}
	
	// -------------------------------------------------------
	
	public static void add( Blob gas ) {
		Actor.add( gas );
		if (scene != null) {
			scene.addBlobSprite( gas );
		}
	}
	
	public static void add( Heap heap ) {
		if (scene != null) {
			//heaps that aren't added as part of levelgen don't count for exploration bonus
			heap.autoExplored = true;
			scene.addHeapSprite( heap );
		}
	}
	
	public static void discard( Heap heap ) {
		if (scene != null) {
			scene.addDiscardedSprite( heap );
		}
	}
	
	public static void add( Mob mob ) {
		add( mob, 0);
	}

	public static void addSprite( Mob mob ) {
		scene.addMobSprite( mob );
	}
	
	public static void add( Mob mob, float delay ) {
		Dungeon.level.mobs.add( mob );
		//mobs added on partial turns wait until next full turn to act
		delay = (float)Math.ceil(Actor.now() + delay) - Actor.now();
		if (scene != null) {
			scene.addMobSprite(mob);
			Actor.addDelayed(mob, delay);
			mob.spendToWhole();
		}
	}
	
	public static void add( EmoIcon icon ) {
		scene.emoicons.add( icon );
	}
	
	public static void add( CharHealthIndicator indicator ){
		if (scene != null) scene.healthIndicators.add(indicator);
	}
	
	/** The tops of the overworld's rock (tiles/SliceGroundLayer.TOPS, its four parts): under the
	 *  walls' rims. */
	public static void addRockTops( xyz.gabriwar.warpedpixeldungeon.tiles.SliceGroundLayer layer ){
		if (scene == null || scene.rockTops == null) return;
		Tilemap t = layer.create();
		Tilemap[] parts = scene.rockTopParts;
		int i = Math.max( 0, Math.min( parts.length - 1, layer.part ) );
		if (parts[i] != t || t.parent != scene.rockTops){
			parts[i] = t;
			//the tiles, then a tarn's shores, then the blends, then the corners over them
			scene.rockTops.clear();
			for (Tilemap l : parts) if (l != null) scene.rockTops.add( l );
		}
	}

	private Group rockTops;
	private final Tilemap[] rockTopParts = new Tilemap[xyz.gabriwar.warpedpixeldungeon.tiles.SliceGroundLayer.PARTS];

	/** The view down through a mountain's drops or a cave's pits (tiles/SliceGroundLayer): under the
	 *  ground tiles, over the water. */
	public static void addBelow( xyz.gabriwar.warpedpixeldungeon.tiles.SliceGroundLayer layer ){
		if (scene != null && scene.belowGround != null) scene.belowGround.put( layer );
	}

	//the ground of the bands or slices below, its parts per depth, each hazed by its depth, and over
	//them the shade the rims cast into the drop or the pit
	private BelowGround belowGround;

	private static final class BelowGround extends Group {

		//per depth (0: one band down): the haze over it, a dusky blue-grey that deepens with the
		//depth - looked down on, the far ground lies in shadow, and a lighter haze read as raised
		private static final int HAZE = 0x3E4C66;
		private static final float[] HAZE_STRENGTH = { 0.30f, 0.46f, 0.60f };
		//...and down a cave's pit, where no sky lights the floor below: a cold slate blue, a little
		//stronger, so the floor down there reads as deep and not as a stain on this one
		private static final int CAVE_HAZE = 0x1C2436;
		private static final float[] CAVE_HAZE_STRENGTH = { 0.35f, 0.50f, 0.62f };
		//...and down a ravine or a sinkhole of the surface, where the day falls in: the caves'
		//floor a slice down is nearly as light as it is underfoot, the third all but dark
		private static final int OPEN_HAZE = 0x242838;
		private static final float[] OPEN_HAZE_STRENGTH = { 0.08f, 0.30f, 0.50f };

		//per depth its four parts (tiles, shores, blends, corners), then the shade (WindowGenerator.belowLayers)
		private static final int PARTS = xyz.gabriwar.warpedpixeldungeon.tiles.SliceGroundLayer.PARTS;
		private final Tilemap[] layers = new Tilemap[xyz.gabriwar.warpedpixeldungeon.levels.overworld.WindowGenerator.BELOW_LAYERS * PARTS + 1];

		void put( xyz.gabriwar.warpedpixeldungeon.tiles.SliceGroundLayer layer ){
			int d = Math.max( 0, Math.min( HAZE_STRENGTH.length, layer.depth ) );
			int i = d == HAZE_STRENGTH.length ? layers.length - 1
					: d * PARTS + Math.max( 0, Math.min( PARTS - 1, layer.part ) );
			//no tilemap for a part that has never had anything to draw: a cave's pits are few, and
			//most parts of its view stay empty for good (its depths below the first, its blends)
			if (layers[i] == null && layer.empty()) return;
			Tilemap t = layer.create();
			if (layers[i] != t || t.parent != this){
				layers[i] = t;
				//a depth's parts in order (no two depths share a cell), the shade over every depth
				clear();
				for (Tilemap l : layers) if (l != null) add( l );
			}
			haze( t, d );
		}

		//the haze over a depth's tilemap, its strength moved by the player's Lower Floors setting
		private void haze( Tilemap t, int d ){
			t.resetColor();
			if (d < HAZE_STRENGTH.length){
				//a dungeon floor's chasm looks down in the dark, as a cave's pit does
				boolean world = Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel;
				boolean caves = !world
						|| ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).viewsCaves();
				boolean open = world && caves && ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).openSky();
				t.tint( open ? OPEN_HAZE : caves ? CAVE_HAZE : HAZE,
						WPDSettings.belowFade( (open ? OPEN_HAZE_STRENGTH : caves ? CAVE_HAZE_STRENGTH : HAZE_STRENGTH)[d],
								WPDSettings.belowView() ) );
			}
		}

		//the setting changed: every part gets its haze again (the last tilemap is the rims' shade, which has none)
		void rehaze(){
			for (int i = 0; i < layers.length - 1; i++){
				if (layers[i] != null) haze( layers[i], i / PARTS );
			}
		}
	}

	/** The Lower Floors setting changed: the view down is hazed anew, on the floor being played. */
	public static void updateBelowView(){
		if (scene != null && scene.belowGround != null) scene.belowGround.rehaze();
	}

	public static void add( CustomTilemap t, boolean wall ){
		if (scene == null) return;
		if (wall){
			scene.addCustomWall(t);
		} else {
			scene.addCustomTile(t);
		}
	}
	
	public static void effect( Visual effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	public static void effectOverFog( Visual effect ) {
		if (scene != null) scene.overFogEffects.add( effect );
	}

	/** A group of visuals over the fog, world-anchored (the build bar's ghosts, effects/BuildGhost). */
	public static void effectOverFog( Group effects ) {
		if (scene != null) scene.overFogEffects.add( effects );
	}

	//a picture lying on the ground, under everyone and under the walls, world-anchored
	//(shiftWorldVisuals moves floorEmitters; floorEmitter() is the same layer for emitters):
	//the sea of clouds below a peak, the caves' glowing fungus caps
	public static void floorEffect( Visual effect ) {
		if (scene != null) scene.floorEmitters.add( effect );
	}
	
	public static CheckedCell checkedCell( int pos, int source ){
		if (scene != null) {
			CheckedCell check = (CheckedCell) scene.checkedCells.recycle(CheckedCell.class);
			check.reset(pos, source);
			return check;
		} else {
			return null;
		}
	}

	public static TargetedCell targetedCell(int pos, float delay){
		if (scene != null) {
			TargetedCell cell;
			synchronized (TargetedCell.cells) {
				if (TargetedCell.cells.containsKey(pos)) {
					cell = TargetedCell.cells.get(pos);
					cell.reset(pos, Actor.now()+delay);
				} else {
					cell = (TargetedCell) scene.targetedCells.recycle(TargetedCell.class);
					cell.reset(pos, Actor.now()+delay);
				}
			}
			return cell;
		} else {
			return null;
		}
	}

	/** A middling ring on the water at a cell's middle (WaterFX.M, the player's: never dropped);
	 *  its y is still the caller's to nudge. Null off the scene. */
	public static Ripple ripple( int pos ) {
		if (layer( Layer.SURFACE ) == null || Dungeon.level == null) return null;
		int w = Dungeon.level.width();
		return WaterFX.ring( (pos % w + 0.5f) * DungeonTilemap.SIZE, (pos / w + 0.5f) * DungeonTilemap.SIZE, WaterFX.M );
	}

	/** A ring on the water of a size (WaterFX.S, M, L) at a point. Null off the scene. */
	public static Ripple ripple( float x, float y, int size ) {
		if (layer( Layer.SURFACE ) == null) return null;
		return WaterFX.ring( x, y, size );
	}
	
	//the pools below lock the group they draw from, never GameScene.class: the render thread calls
	//them from inside a group's update (a goo drop landing lays its decal, FxDecal.at), holding that
	//group, while the actor thread asks for an emitter from the same group. Holding the class lock
	//there too, each waited on the other for good. Picking a dead one and reviving it stays one step
	//under the group's lock, so two threads never take the same one

	public static SpellSprite spellSprite() {
		return pick( scene.spells, SpellSprite.class );
	}
	
	public static Emitter emitter() {
		GameScene s = scene;
		if (s != null) {
			Emitter emitter = pick( s.emitters, Emitter.class );
			//a recycled one may still carry the co-op tag of the cell it last burst on
			emitter.netCell = -1;
			emitter.netEmType = null;
			return emitter;
		} else {
			return null;
		}
	}

	public static Emitter floorEmitter() {
		GameScene s = scene;
		if (s != null) {
			Emitter emitter = pick( s.floorEmitters, Emitter.class );
			emitter.netCell = -1;
			emitter.netEmType = null;
			return emitter;
		} else {
			return null;
		}
	}

	//a dead one of that exact class from the group brought back to life, or a new one added
	@SuppressWarnings("unchecked")
	private static <T extends Gizmo> T pick( Group g, Class<T> kind ){
		synchronized (g) {
			T t = (T) g.recycle( kind );
			t.revive();
			return t;
		}
	}

	//an emitter drawn above the fog and the night's tint, world-anchored like every other effect
	//(shiftWorldVisuals moves overFogEffects): the settlements' smoke columns
	public static <T extends Emitter> T overFogEmitter( Class<T> kind ){
		GameScene s = scene;
		if (s == null) return null;
		return pick( s.overFogEffects, kind );
	}

	//the night overlay's current alpha (0 by day): what over-fog smoke darkens itself by
	public static float nightTintAlpha(){ return curTintA; }

	// ------------------------------------------------------------------ the effects kit's layers

	/** Into the light layer: over the night's tint, under the weather; drawn as the gizmo draws
	 *  itself (an FxLight or a light-mode emitter adds). World-anchored, slid with a rebase. */
	public static void light( Gizmo g ){
		add( Layer.LIGHTS, g );
	}

	private static void add( Layer layer, Gizmo g ){
		Group group = layer( layer );
		if (group != null) group.add( g );
	}

	/** The layers the effects kit pools its pictures in. */
	public enum Layer {
		/** On the floor, under everyone: decals, ground rings (floorEmitters). */
		FLOOR,
		/** On the water's surface: rings, wakes, foam, washes (the ripples). */
		SURFACE,
		/** Under the water's surface. */
		SUBSURFACE,
		/** The water's sheens. */
		SHEEN,
		/** Matter in the air, over everyone (the emitters). */
		EFFECTS,
		/** Light, over the night's tint. */
		LIGHTS,
		/** The floating texts and the hit cards (effects/HitCard), over everything in the world. */
		STATUSES
	}

	//stand-ins for the layers off any scene: a test's
	private static Group[] testLayers;

	/** Test only: groups standing in for the kit's layers (one per Layer, in its order) while there
	 *  is no game scene; null for none. */
	public static void useLayersForTests( Group[] layers ){
		testLayers = layers;
	}

	/** The group of a layer, null off the scene. */
	public static Group layer( Layer layer ){
		if (scene == null) return testLayers == null ? null : testLayers[layer.ordinal()];
		switch (layer){
			case FLOOR:      return scene.floorEmitters;
			case SURFACE:    return scene.ripples;
			case SUBSURFACE: return scene.subsurface;
			case SHEEN:      return scene.sheen;
			case EFFECTS:    return scene.emitters;
			case STATUSES:   return scene.statuses;
			default:         return scene.lights;
		}
	}

	/** A pooled picture of a kind from a layer: a dead one of that exact class brought back to
	 *  life, or a new one added; null off the scene. The caller sets it up (and revives it, as a
	 *  reset does). */
	public static <T extends Gizmo> T recycle( Layer layer, Class<T> kind ){
		Group g = layer( layer );
		return g == null ? null : pick( g, kind );
	}

	/** A pooled kit emitter in the light layer. */
	public static FxEmitter lightEmitter(){
		return pooled( layer( Layer.LIGHTS ) );
	}

	/** A pooled kit emitter among the effects (matter in the air). */
	public static FxEmitter fxEmitter(){
		return pooled( layer( Layer.EFFECTS ) );
	}

	/** A pooled kit emitter on the floor, under everyone. */
	public static FxEmitter floorFxEmitter(){
		return pooled( layer( Layer.FLOOR ) );
	}

	private static FxEmitter pooled( Group layer ){
		if (layer == null) return null;
		return pick( layer, FxEmitter.class );
	}

	/** Onto the water's surface (the ripples' slot): rings, wakes, foam, washes; masked by the
	 *  shore's tiles, under the tint and the fog. */
	public static void surface( Gizmo g ){
		add( Layer.SURFACE, g );
	}

	/** Under the water's surface: what swims there, under its sheens. */
	public static void subsurface( Gizmo g ){
		add( Layer.SUBSURFACE, g );
	}

	/** Onto the water as its sheen, over what swims, under the rings. */
	public static void sheen( Gizmo g ){
		add( Layer.SHEEN, g );
	}

	/** The water's plane, the level's water texture scrolling (null off the scene). */
	public static SkinnedBlock waterPlane(){
		return scene != null ? scene.water : null;
	}

	/**
	 * A stand-in in the light layer drawing `lit` there while it is visible, so a thing of an
	 * ordinary layer shows as light over the night's tint; the thing skips its own draw while the
	 * stand-in exists (Lit). It goes once the thing has left its group. Render thread; null off the
	 * game's scene.
	 */
	public static Gizmo carryLight( Lit lit ){
		Group lights = layer( Layer.LIGHTS );
		return lights == null ? null : lights.add( new Carried( lit ) );
	}

	private static final class Carried extends Gizmo {
		private final Lit lit;

		Carried( Lit lit ){
			this.lit = lit;
		}

		private boolean gone(){
			if (lit instanceof Gizmo){
				Gizmo g = (Gizmo) lit;
				return !g.exists || g.parent == null;
			}
			return false;
		}

		@Override
		public void update(){
			if (gone()) killAndErase();
		}

		@Override
		public void draw(){
			if (!gone() && lit.isVisible()) lit.drawLit();
		}
	}
	
	public static FloatingText status() {
		return scene != null ? (FloatingText)scene.statuses.recycle( FloatingText.class ) : null;
	}
	
	public static void pickUp( Item item, int pos ) {
		if (scene != null) scene.toolbar.pickup( item, pos );
	}

	public static void pickUpJournal( Item item, int pos ) {
		if (scene != null) scene.menu.pickup( item, pos );
	}

	public static void flashForDocument( Document doc, String page ){
		if (scene != null) {
			scene.menu.flashForPage( doc, page );
		}
	}

	//the guide page the journal button flashes for, until the guide is opened or it is read; open:
	//pressing the button shows the page over the game (a basics page advised), else it opens the
	//guide on it (a page just found)
	private static String guideFlash = null;
	private static boolean guideFlashOpen = false;

	/** Flashes the journal button for a fresh Descent Guide page: pressing it opens the
	 *  guide on that page. */
	public static void flashForGuide( String key ){
		//the tutorial's own page is the only one the button flashes for: a page found before it
		//(word of the world reaching the town square) waits, unread, in the guide
		if (WPDSettings.intro()) return;
		guideFlash = key;
		guideFlashOpen = false;
		if (scene != null && scene.menu != null) {
			scene.menu.flashForGuide( key, false );
		}
	}

	/** A basics page fits what just happened: the journal button flashes until it is pressed (it shows the page
	 *  over the game) or the page is read. Quiet once read, unless evenIfRead. No repeat while it already flashes for it,
	 *  and, unless evenIfRead, no other page while an advised one waits unread: one lesson at a time. */
	public static void adviseGuide( String key ){
		adviseGuide( key, false );
	}

	public static void adviseGuide( String key, boolean evenIfRead ){
		if (key == null) return;
		//the lesson came up: its page of the basics writes itself (not yet, before the dungeon)
		GuideProgress.findPage( key );
		if (!GuideProgress.pageFound( key ) && !GuideProgress.isRead( key )) return;
		if (!evenIfRead && GuideProgress.isRead( key )) return;
		if (WPDSettings.intro() && !key.equals( GuideGraph.BASICS_INTRO )) return;
		if (key.equals( guideFlash ) && guideFlashOpen) return;
		//a lesson advised every turn (a snake in sight) would otherwise take the button back and forth
		if (!evenIfRead && guideFlash != null && guideFlashOpen && !GuideProgress.isRead( guideFlash )) return;
		guideFlash = key;
		guideFlashOpen = true;
		if (scene == null || scene.menu == null) return;
		scene.menu.flashForGuide( key, true );
		//the intro's page is the tutorial's: it says its own words
		if (!key.equals( GuideGraph.BASICS_INTRO )){
			if (WPDSettings.interfaceSize() == 0) {
				GLog.p(Messages.get(GameScene.class, "guide_hint_mobile"));
			} else {
				GLog.p(Messages.get(GameScene.class, "guide_hint_desktop", KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(WPDAction.JOURNAL, ControllerHandler.isControllerConnected()))));
			}
		}
		if (Dungeon.hero != null && Dungeon.hero.sprite != null){
			Dungeon.hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(GameScene.class, "guide_hint_status"));
		}
	}

	/** The guide was opened: whatever page the journal button flashed for has been shown. */
	public static void guideFlashSeen(){
		guideFlash = null;
	}

	public static void endIntro(){
		if (scene != null){
			WPDSettings.intro(false);
			scene.add(new Tweener(scene, 2f){
				@Override
				protected void updateValues(float progress) {
					if (progress <= 0.5f) {
						scene.status.alpha(2*progress);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.visible = scene.toolbar.active = false;
						if (scene.inventory != null) scene.inventory.visible = scene.inventory.active = false;
					} else {
						scene.status.alpha(1f);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.alpha((progress - 0.5f)*2);
						scene.toolbar.visible = scene.toolbar.active = true;
						if (scene.inventory != null){
							scene.inventory.visible = scene.inventory.active = true;
							scene.inventory.alpha((progress - 0.5f)*2);
						}
					}
				}
			});
			GameLog.wipe();
			if (WPDSettings.interfaceSize() == 0){
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_mobile"));
			} else {
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_desktop",
						KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(WPDAction.HERO_INFO, ControllerHandler.isControllerConnected())),
						KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(WPDAction.INVENTORY, ControllerHandler.isControllerConnected()))));
			}

			//clear hidden doors, it's floor 1 so there are only the entrance ones
			for (int i = 0; i < Dungeon.level.length(); i++){
				if (Dungeon.level.map[i] == Terrain.SECRET_DOOR){
					Dungeon.level.discover(i);
					discoverTile(i, Terrain.SECRET_DOOR);
				}
			}
		}
	}
	
	public static void updateKeyDisplay(){
		if (scene != null && scene.menu != null) scene.menu.updateKeys();
	}

	public static void showlevelUpStars(){
		if (scene != null && scene.status != null) scene.status.showStarParticles();
	}

	public static void updateAvatar(){
		if (scene != null && scene.status != null) scene.status.updateAvatar();
	}

	public static void resetMap() {
		if (scene != null) {
			scene.tiles.map(Dungeon.level.map, Dungeon.level.width() );
			scene.occlusion.map(Dungeon.level.map, Dungeon.level.width() );
			scene.visualGrid.map(Dungeon.level.map, Dungeon.level.width() );
			scene.terrainFeatures.map(Dungeon.level.map, Dungeon.level.width() );
			scene.raisedTerrain.map(Dungeon.level.map, Dungeon.level.width() );
			scene.walls.map(Dungeon.level.map, Dungeon.level.width() );
		}
		updateFog();
	}

	//updates the whole map
	/**
	 * Slides every TRANSIENT world-space visual by a pixel delta: live
	 * particles, emitters and their spawn rects, floating damage numbers,
	 * in-flight spell effects, ripples. Data-anchored visuals (tilemaps,
	 * char/heap sprites) are repositioned from data by the caller. Together
	 * with an equal camera-scroll shift this makes a sliding-window rebase
	 * render pixel-identically - the stream becomes invisible.
	 */
	//frame counter for diagnosing cross-thread tearing
	public static long frameId = 0;

	public static void shiftWorldVisuals( float sx, float sy ){
		if (scene == null) return;
		com.watabou.noosa.Group[] groups = {
				scene.ripples, scene.waterLayer, scene.floorEmitters, scene.emitters, scene.effects,
				scene.gases, scene.lights, scene.spells, scene.statuses, scene.emoicons,
				scene.overFogEffects };
		for (com.watabou.noosa.Group g : groups){
			if (g != null) shiftRec( g, sx, sy );
		}
		//note: the water plane is NOT compensated - its texture is a uniform
		//repeating pattern and an offset here proved worse than the (sub-tile)
		//jump it tried to hide
	}

	private static void shiftRec( com.watabou.noosa.Gizmo g, float sx, float sy ){
		if (g == null) return;
		if (g instanceof com.watabou.noosa.ui.Component){
			//components move their own children on setPos - no recursion
			com.watabou.noosa.ui.Component c = (com.watabou.noosa.ui.Component) g;
			c.setPos( c.left() + sx, c.top() + sy );
			return;
		}
		if (g instanceof com.watabou.noosa.particles.Emitter){
			com.watabou.noosa.particles.Emitter e = (com.watabou.noosa.particles.Emitter) g;
			e.x += sx;
			e.y += sy;
		} else if (g instanceof com.watabou.noosa.Visual){
			((com.watabou.noosa.Visual) g).x += sx;
			((com.watabou.noosa.Visual) g).y += sy;
		}
		if (g instanceof com.watabou.noosa.Group){
			for (com.watabou.noosa.Gizmo child
					: ((com.watabou.noosa.Group) g).membersView()){
				shiftRec( child, sx, sy );
			}
		}
	}

	/**
	 * Everything a sliding-window rebase changes in the map layers, computed ahead of the
	 * render thread's atomic block (see OverworldLevel.rebase): one shift plan per tilemap.
	 */
	public static final class MapShift {
		final int dcx, dcy;
		DungeonTilemap.ShiftPlan tiles, occlusion, grid, features, raised, walls, blocking;
		MapShift( int dcx, int dcy ){ this.dcx = dcx; this.dcy = dcy; }
	}

	/**
	 * Builds the shift plans for every map layer: the overlap's visuals move by arraycopy and
	 * only the exposed strips run the tile-visual pipeline. Runs on the actor thread once the
	 * level holds the new window; touches nothing the render thread reads.
	 */
	public static MapShift prepareMapShift( int dcx, int dcy ){
		if (scene == null) return null;
		long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
		//skip sets hold window indices: slide them before any visual is recomputed
		xyz.gabriwar.warpedpixeldungeon.tiles.DungeonWallsTilemap.shiftSkipCells(
				dcx, dcy, Dungeon.level.width(), Dungeon.level.height() );
		xyz.gabriwar.warpedpixeldungeon.tiles.RaisedTerrainTilemap.shiftSkipCells(
				dcx, dcy, Dungeon.level.width(), Dungeon.level.height() );
		MapShift s = new MapShift( dcx, dcy );
		s.tiles     = scene.tiles.prepareShift( dcx, dcy );
		s.occlusion = scene.occlusion.prepareShift( dcx, dcy );
		s.grid      = scene.visualGrid.prepareShift( dcx, dcy );
		s.features  = scene.terrainFeatures.prepareShift( dcx, dcy );
		s.raised    = scene.raisedTerrain.prepareShift( dcx, dcy );
		s.walls     = scene.walls.prepareShift( dcx, dcy );
		s.blocking  = scene.wallBlocking.prepareShift( dcx, dcy );
		xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "OW prepareMapShift (strips)", t );
		return s;
	}

	/** swaps the prepared plans in and blits the fog; render thread, inside the atomic block */
	public static void applyMapShift( MapShift s ){
		if (scene == null || s == null) return;
		long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
		scene.tiles.applyShift( s.tiles );
		scene.occlusion.applyShift( s.occlusion );
		scene.visualGrid.applyShift( s.grid );
		scene.terrainFeatures.applyShift( s.features );
		scene.raisedTerrain.applyShift( s.raised );
		scene.walls.applyShift( s.walls );
		scene.wallBlocking.applyShift( s.blocking );
		scene.fog.shiftContent( s.dcx, s.dcy );
		//the cell pictures (webs, rime, a gas's tint) keyed by cell follow theirs
		CellOverlay.shiftAll( s.dcx, s.dcy, Dungeon.level.width(), Dungeon.level.height() );
		//the window slid: its terrain taken in afresh, nothing announced
		TerrainWatch.resync();
		updateDayNightTint();
		xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "OW applyMapShift (render)", t );
	}

	/** prepare and apply on the calling thread: for a mirror that adopts a window where it draws */
	public static void shiftMapContent( int dcx, int dcy ){
		applyMapShift( prepareMapShift( dcx, dcy ) );
	}

	public static void updateMap() {
		if (scene != null) {
			long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
			try { updateMapImpl(); } finally { xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "GameScene.updateMap (whole map)", t ); }
		}
	}

	private static void updateMapImpl() {
		if (scene != null) {
			//a whole map redrawn: taken in as it is, nothing announced
			TerrainWatch.resync();
			//the view down the floor's chasms first: the chasms' own tiles are chosen by it
			if (!(Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel)){
				Dungeon.level.stackViewChanged( -1 );
			}
			scene.tiles.updateMap();
			scene.iceFringe.updateMap();
			scene.occlusion.updateMap();
			scene.visualGrid.updateMap();
			scene.terrainFeatures.updateMap();
			scene.raisedTerrain.updateMap();
			scene.walls.updateMap();
			for (Tilemap cust : scene.customTilemaps.toArray( new Tilemap[0] )){
				cust.updateMap();
			}
			updateFog();
		}
	}
	
	public static void updateMap( int cell ) {
		if (scene != null) {
			TerrainWatch.changed( cell );
			//a chasm opened or closed on a floor of the dungeon's stack: the view down it, then every
			//chasm tile (a face is drawn by whether the ground below shows)
			if (!(Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel)
					&& Dungeon.level.stackViewChanged( cell )){
				scene.tiles.updateMap();
			}
			scene.tiles.updateMapCell( cell );
			scene.iceFringe.updateMapCell( cell );
			scene.occlusion.updateMapCell( cell );
			scene.visualGrid.updateMapCell( cell );
			scene.terrainFeatures.updateMapCell( cell );
			scene.raisedTerrain.updateMapCell( cell );
			scene.walls.updateMapCell( cell );
			//a copy: the render thread adds and drops custom tilemaps meanwhile (6 reports, 11419: CME)
			for (Tilemap cust : scene.customTilemaps.toArray( new Tilemap[0] )){
				cust.updateMapCell( cell );
			}
			//the world's rock wears its ore on the face it shows: a mined vein loses its glint, the rock
			//behind it shows its own (levels/overworld/Ores)
			if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel){
				((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).redressRock( cell );
				((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).retop( cell );
				//a tree felled, a wall built or torn down: the dressing around it worked out again
				((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).redressAround( cell );
			}
			//update adjacent cells too
			updateFog( cell, 1 );
		}
	}

	public static void plantSeed( int cell ) {
		if (scene != null) {
			scene.terrainFeatures.growPlant( cell );
		}
	}

	public static void discoverTile( int pos, int oldValue ) {
		if (scene != null) {
			scene.tiles.discover( pos, oldValue );
		}
	}
	
	public static void show( Window wnd ) {
		if (scene != null) {
			cancel();

			//If a window is already present (or was just present)
			// then inherit the offset it had
			if (scene.inventory != null && scene.inventory.visible){
				Point offsetToInherit = null;
				for (Gizmo g : scene.members){
					if (g instanceof Window) offsetToInherit = ((Window) g).getOffset();
				}
				if (lastOffset != null) {
					offsetToInherit = lastOffset;
				}
				if (offsetToInherit != null && !offsetToInherit.isZero()) {
					wnd.offset(offsetToInherit);
					wnd.boundOffsetWithMargin(3);
				}
			}

			scene.addToFront(wnd);
		}
	}

	public static boolean showingWindow(){
		if (scene == null) return false;

		for (Gizmo g : scene.members){
			if (g instanceof Window) return true;
		}

		return false;
	}

	public static boolean interfaceBlockingHero(){
		if (scene == null) return false;

		if (showingWindow()) return true;

		if (scene.inventory != null && scene.inventory.isSelecting()){
			return true;
		}

		return false;
	}

	public static void toggleInvPane(){
		if (scene != null && scene.inventory != null){
			invState = (invState + 1) % 3;
			applyInvState();
			layoutTags();
		}
	}

	//the toolbar's top edge in uiCamera units (it draws on its own, smaller camera); the build
	//bar's while it stands in for the toolbar, so the log and the tags sit above it
	private static float toolbarTopInUi(){
		if (scene.buildBar != null) return scene.buildBar.top();
		return scene.toolbar.top() * toolbarCamera.zoom / uiCamera.zoom;
	}

	//the homesteads' build bar (homestead/building/BuildPlacer, ui/BuildBar), in place of the toolbar
	//and the inventory pane while the hero builds; what they were before it came up
	private Component buildBar;
	private HudSwap buildSwap;

	/** Puts the build bar along the bottom of the screen in place of the toolbar and the
	 *  inventory pane, which are hidden as they were (HudSwap). False when there is no game
	 *  screen or a bar is already up. The bar keeps its own height. */
	public static boolean showBuildBar( Component bar ){
		if (scene == null || scene.buildBar != null) return false;
		scene.buildSwap = new HudSwap( scene.toolbar, scene.inventory );
		scene.buildSwap.hide();
		bar.camera = uiCamera;
		scene.add( bar );
		scene.buildBar = bar;
		layoutBuildBar( bar, bar.height() );
		return true;
	}

	/** Stands the build bar on the screen's foot (again, at a new height: it grows with its
	 *  words): the whole width, or right of the status pane where that sits at the bottom (the
	 *  full desktop interface, whose pane is 160 wide, StatusPane). */
	public static void layoutBuildBar( Component bar, float height ){
		if (scene == null || scene.buildBar != bar) return;
		RectF insets = scene.getCommonInsets();
		float left = insets.left + (WPDSettings.interfaceSize() > 0 ? 160 : 0);
		bar.setRect( left, uiCamera.height - height - insets.bottom,
				uiCamera.width - left - insets.right, height );
		layoutTags();
	}

	/** Takes the build bar down and puts the toolbar and the inventory pane back exactly as they
	 *  were. Nothing when that bar is not the one up. */
	public static void hideBuildBar( Component bar ){
		if (scene == null || scene.buildBar != bar) return;
		scene.buildBar = null;
		//erased, not removed: the bar may be taking itself down from its own update
		scene.erase( bar );
		bar.destroy();
		scene.buildSwap.restore();
		scene.buildSwap = null;
		layoutTags();
	}

	private static void applyInvState(){
		if (scene == null || scene.inventory == null) return;
		switch (invState) {
			case 1: // hidden
				scene.inventory.setExpanded(false);
				scene.inventory.visible = scene.inventory.active = false;
				scene.toolbar.setPos(scene.toolbar.left(), toolbarCamera.height - scene.toolbar.height() - scene.invBottom);
				break;
			case 2: // expanded (fuller backpack)
				scene.inventory.setExpanded(true);
				scene.inventory.visible = scene.inventory.active = true;
				scene.inventory.setPos(scene.inventory.left(), toolbarCamera.height - scene.inventory.height() - scene.invBottom);
				scene.toolbar.setPos(scene.toolbar.left(), scene.inventory.top() - scene.toolbar.height());
				break;
			default: // 0: normal visible
				scene.inventory.setExpanded(false);
				scene.inventory.visible = scene.inventory.active = true;
				scene.inventory.setPos(scene.inventory.left(), toolbarCamera.height - scene.inventory.height() - scene.invBottom);
				scene.toolbar.setPos(scene.toolbar.left(), scene.inventory.top() - scene.toolbar.height());
				break;
		}
		//the build bar stands in for the pane: laid out (and shown or not) as above when the bar
		//comes down, hidden while it is up (the hero's items change with every piece built)
		if (scene.buildSwap != null) scene.buildSwap.renote(scene.inventory);
	}

	private static void restoreInvState(){
		applyInvState();
	}

	private static boolean repositioning = false;
	public static void repositionInv(){
		if (repositioning) return;
		repositioning = true;
		applyInvState();
		repositioning = false;
	}

	public static void centerNextWndOnInvPane(){
		if (scene != null && scene.inventory != null && scene.inventory.visible){
			//the pane is on the toolbar's camera: its centre in UI units
			float toUi = toolbarCamera.zoom / uiCamera.zoom;
			lastOffset = new Point((int)(scene.inventory.centerX() * toUi) - uiCamera.width/2,
					(int)(scene.inventory.centerY() * toUi) - uiCamera.height/2);
		}
	}

	public static void nextWndOffset(Point ofs){
		if (scene != null){
			lastOffset = ofs;
		}
	}

	public static void updateFog(){
		if (scene != null) {
			long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
			scene.fog.updateFog();
			scene.wallBlocking.updateMap();
			updateDayNightTint();
			xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "GameScene.updateFog (whole map)", t );
		}
	}

	public static void updateDayNightTint(){
		if (scene != null && scene.dayNightOverlay != null) {
			float[] tint = DayNightCycle.phaseTintSmooth();
			float brightness = DayNightCycle.brightnessMult();

			float tintA = tint[0];
			float tintR = tint[1];
			float tintG = tint[2];
			float tintB = tint[3];

			// When brightness < 1, add darkness. Blend dark overlay with color tint.
			if (brightness < 1f) {
				float darkA = 1f - brightness;
				float totalA = Math.min(1f, darkA + tintA);
				if (totalA > 0) {
					float w = tintA / totalA;
					tintR *= w;
					tintG *= w;
					tintB *= w;
				}
				tintA = totalA;
			}

			// Apply directly — values are already smoothly interpolated
			tgtTintR = tintR;
			tgtTintG = tintG;
			tgtTintB = tintB;
			tgtTintA = tintA;
		}
	}

	private void lerpDayNightTint(float elapsed) {
		if (dayNightOverlay == null) return;

		float speed = TINT_LERP_SPEED * elapsed;
		curTintR += (tgtTintR - curTintR) * speed;
		curTintG += (tgtTintG - curTintG) * speed;
		curTintB += (tgtTintB - curTintB) * speed;
		curTintA += (tgtTintA - curTintA) * speed;

		// Snap when very close to avoid endless drifting
		if (Math.abs(curTintA - tgtTintA) < 0.005f) {
			curTintR = tgtTintR;
			curTintG = tgtTintG;
			curTintB = tgtTintB;
			curTintA = tgtTintA;
		}

		dayNightOverlay.hardlight(curTintR, curTintG, curTintB);
		dayNightOverlay.alpha(curTintA);
	}

	/**
	 * Reads current climate state and drives the WeatherOverlay.
	 * Called every frame — the overlay's own guards prevent redundant emitter work.
	 */
	private static void updateWeather() {
		if (scene == null || scene.weatherOverlay == null) return;

		// The place's own fog (the overworld's swamps at dawn) feeds the climate first, and its own
		// sand: the desert's sandstorm where the hero stands (actors/Sandstorm). Both held while the
		// overworld's window moves: its map and the hero's cell are not in one frame then, and a wrong
		// answer would flip the fog, or the sundial's caption, for a refresh (WeatherOverlay holds too)
		if (!(Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel)){
			ClimateManager.setLocalFog( false );
			ClimateManager.setLocalSandstorm( false );
		} else if (!Dungeon.level.fogHeld()){
			xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel ow =
					(xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level;
			ClimateManager.setLocalFog( ow.localFog() );
			ClimateManager.setLocalSandstorm( ow.localSandstorm() );
		}

		// Precipitation
		scene.weatherOverlay.setPrecipitation(
				ClimateManager.localPrecipType(),
				ClimateManager.localPrecipRate()
		);

		// Ambient particles
		ClimateManager.WeatherOverlayAmbient cm = ClimateManager.ambientType();
		WeatherOverlay.AmbientType ambient;
		switch (cm) {
			case FIREFLIES:     ambient = WeatherOverlay.AmbientType.FIREFLIES;     break;
			case AUTUMN_LEAVES: ambient = WeatherOverlay.AmbientType.AUTUMN_LEAVES; break;
			case SPRING_PETALS: ambient = WeatherOverlay.AmbientType.SPRING_PETALS; break;
			case MIST:          ambient = WeatherOverlay.AmbientType.MIST;          break;
			case DUST:          ambient = WeatherOverlay.AmbientType.DUST;          break;
			case ASH:           ambient = WeatherOverlay.AmbientType.ASH;           break;
			case STEAM:         ambient = WeatherOverlay.AmbientType.STEAM;         break;
			case CORONA:        ambient = WeatherOverlay.AmbientType.CORONA;        break;
			case DRIP:          ambient = WeatherOverlay.AmbientType.DRIP;          break;
			case HEAT_RAYS:     ambient = WeatherOverlay.AmbientType.HEAT_RAYS;     break;
			case MOTES:         ambient = WeatherOverlay.AmbientType.MOTES;         break;
			case AURORA:        // handled by AuroraOverlay below
			case RAINBOW:       // handled by RainbowOverlay below
			default:            ambient = WeatherOverlay.AmbientType.NONE;           break;
		}
		scene.weatherOverlay.setAmbient(ambient);

		// Aurora overlay — show/hide based on climate state
		if (scene.auroraOverlay != null) {
			if (cm == ClimateManager.WeatherOverlayAmbient.AURORA) {
				scene.auroraOverlay.show();
			} else {
				scene.auroraOverlay.hide();
			}
		}

		// Rainbow overlay — show/hide based on climate state
		if (scene.rainbowOverlay != null) {
			if (cm == ClimateManager.WeatherOverlayAmbient.RAINBOW) {
				scene.rainbowOverlay.show();
			} else {
				scene.rainbowOverlay.hide();
			}
		}
	}

	// --- Network spectator helpers ---

	public static void refreshNetHeaps() {
		if (scene == null) return;
		scene.heaps.clear();
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			scene.addHeapSprite(heap);
		}
	}

	/** Add a network player hero sprite to the scene (host side) */
	public static void addNetHero( xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero hero ) {
		if (scene == null) return;
		// Create a HeroSprite — but we need to temporarily set Dungeon.hero
		// so HeroSprite constructor can read the class. Instead, use a MobSprite approach.
		xyz.gabriwar.warpedpixeldungeon.sprites.CharSprite sprite =
				new xyz.gabriwar.warpedpixeldungeon.sprites.HeroSprite(hero);
		sprite.visible = true;
		scene.mobs.add(sprite);
		sprite.place(hero.pos);
	}

	/** Enable cell selector for remote player input */
	public static void enablePlayerInput() {
		if (scene == null || cellSelector == null) return;
		cellSelector.enabled = true;
		cellSelector.listener = playerCellListener;
		//and say so: the banner is put up on the grant and taken down when the turn is
		//spent, rather than standing there for the whole game
		scene.prompt( playerCellListener.prompt() );
	}

	/** Cell listener for remote players — sends action to host instead of local processing */
	private static final CellSelector.Listener playerCellListener = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer cell) {
			xyz.gabriwar.warpedpixeldungeon.net.NetManager.log("[NET-CLI] playerCellListener.onSelect cell=" + cell);
			if (cell != null && cell >= 0) {
				// Client tapped the shopkeeper portal gate → open its UI locally (state is
				// mirrored from the host); pay/travel get routed back as actions. Host
				// validates adjacency, so tapping from afar just shows a no-op window.
				xyz.gabriwar.warpedpixeldungeon.Portals.Record pr =
						xyz.gabriwar.warpedpixeldungeon.net.NetManager.isPlayer()
								? xyz.gabriwar.warpedpixeldungeon.Portals.get(xyz.gabriwar.warpedpixeldungeon.Portals.keyHere()) : null;
				if (pr != null && pr.cell == cell) {
					xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.PortalGate gate =
							new xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.PortalGate();
					gate.state = pr.state;
					xyz.gabriwar.warpedpixeldungeon.net.NetManager.sendPlayerActionTyped("portal_open");
					GameScene.show(new xyz.gabriwar.warpedpixeldungeon.windows.WndPortal(gate));
					cellSelector.enabled = false;
					return;
				}
				xyz.gabriwar.warpedpixeldungeon.net.NetManager.sendPlayerAction(cell);
			}
			//the turn is spent: the host grants the next one with its own YOUR_TURN, so
			//holding the flag here left the banner up and the hero looking ready between
			//every pair of turns
			xyz.gabriwar.warpedpixeldungeon.net.NetManager.setMyTurn(false);
			if (Dungeon.hero != null) Dungeon.hero.ready = false;
			cellSelector.enabled = false;
			if (scene != null) scene.prompt( null );
		}
		@Override
		public void onRightClick(Integer cell) {
			// Allow examine but don't send action
			if (cell != null) {
				examineCell(cell);
			}
		}
		@Override
		public String prompt() {
			return xyz.gabriwar.warpedpixeldungeon.net.NetManager.isMyTurn()
					? "Your turn — tap where to act" : null;
		}
	};

	public static void addNetBlobSprite( Blob gas ) {
		// scene.gases is initialized in create(); during a scene transition (e.g.,
		// initial full-state arrival just before switchScene) the static `scene`
		// can still point at the previous instance whose Group fields were torn
		// down. Guard against the NPE — applyPendingBlobs() will resync once the
		// new GameScene is up.
		if (scene != null && scene.gases != null && gas.emitter == null) {
			blobEmitter( gas, scene.lights, scene.gases );
		}
	}

	public static WeatherOverlay getWeatherOverlay() {
		return scene != null ? scene.weatherOverlay : null;
	}

	public static void showAurora() {
		if (scene != null && scene.auroraOverlay != null) scene.auroraOverlay.show();
	}

	public static void hideAurora() {
		if (scene != null && scene.auroraOverlay != null) scene.auroraOverlay.hide();
	}

	public static void showRainbow() {
		if (scene != null && scene.rainbowOverlay != null) scene.rainbowOverlay.show();
	}

	public static void hideRainbow() {
		if (scene != null && scene.rainbowOverlay != null) scene.rainbowOverlay.hide();
	}

	public static void setDayNightTint(float[] tint, float brightness) {
		if (scene != null && scene.dayNightOverlay != null) {
			float tintA = tint[0];
			float tintR = tint[1];
			float tintG = tint[2];
			float tintB = tint[3];

			if (brightness < 1f) {
				float darkA = 1f - brightness;
				float totalA = Math.min(1f, darkA + tintA);
				if (totalA > 0) {
					float w2 = tintA / totalA;
					tintR *= w2;
					tintG *= w2;
					tintB *= w2;
				}
				tintA = totalA;
			}

			tgtTintR = tintR;
			tgtTintG = tintG;
			tgtTintB = tintB;
			tgtTintA = tintA;
		}
	}

	public static void updateFog(int x, int y, int w, int h){
		if (scene != null) {
			long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
			scene.fog.updateFogArea(x, y, w, h);
			scene.wallBlocking.updateArea(x, y, w, h);
			xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "GameScene.updateFog (area)", t );
		}
	}
	
	public static void updateFog( int cell, int radius ){
		if (scene != null) {
			long t = xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.begin();
			scene.fog.updateFog( cell, radius );
			scene.wallBlocking.updateArea( cell, radius );
			xyz.gabriwar.warpedpixeldungeon.debug.LagMonitor.end( "GameScene.updateFog (radius)", t );
		}
	}
	
	public static void afterObserve() {
		if (scene != null) {
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (mob.sprite != null) {
					mob.sprite.visible = mob.sprite.visibleOutOfFFOV || Dungeon.level.heroFOV[mob.pos];
				}
				if (mob instanceof Ghoul){
					for (Ghoul.GhoulLifeLink link : mob.buffs(Ghoul.GhoulLifeLink.class)){
						link.updateVisibility();
					}
				}
			}
		}
	}

	public static void flash( int color ) {
		flash( color, true);
	}

	/**
	 * A flash of the whole screen. A light one (added) is one of the game's own: it goes only when
	 * FlashGate lets it (2 s apart, three in ten seconds with the storm's) and never brighter than
	 * FlashGate.PEAK_GAME; a dark fade (lightmode false) is not a flash and always goes.
	 */
	public static void flash( int color, boolean lightmode ) {
		if (scene == null) return;
		//greater than 0 to account for negative values (which have the first bit set to 1)
		int c = color > 0 && color < 0x01000000 ? 0xFF000000 | color : color;
		if (lightmode) {
			if (!FlashGate.game()) return;
			int cap = Math.round( FlashGate.PEAK_GAME * 255 );
			c = (Math.min( c >>> 24, cap ) << 24) | (c & 0xFFFFFF);
		}
		fade( c, lightmode );
	}

	/** The hero's red flash for a heavy blow: as it always looked, at most once in
	 *  FlashGate.DAMAGE_GAP. */
	public static void damageFlash( int color ) {
		if (scene == null || !FlashGate.damage()) return;
		fade( color > 0 && color < 0x01000000 ? 0xFF000000 | color : color, true );
	}

	private static void fade( final int color, final boolean lightmode ){
		//don't want to do this on the actor thread
		WarpedPixelDungeon.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (scene != null) {
					scene.fadeIn(color, lightmode);
				}
			}
		});
	}

	public static void gameOver() {
		if (scene == null) return;

		Banner gameOver = new Banner( BannerSprites.get( BannerSprites.Type.GAME_OVER ) );
		gameOver.show( 0x000000, 2f );
		scene.showBanner( gameOver );

		StyledButton restart = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(StartScene.class, "new"), 9){
			@Override
			protected void onClick() {
				GamesInProgress.selectedClass = Dungeon.hero.heroClass;
				GamesInProgress.curSlot = GamesInProgress.firstEmpty();
				WarpedPixelDungeon.switchScene(HeroSelectScene.class);
			}

			@Override
			public void update() {
				alpha((float)Math.pow(gameOver.am, 2));
				super.update();
			}
		};
		restart.icon(Icons.get(Icons.ENTER));
		restart.alpha(0);
		restart.camera = uiCamera;
		float offset = Camera.main.centerOffset.y;
		restart.setSize(Math.max(80, restart.reqWidth()), 20);
		restart.setPos(
				align(uiCamera, (restart.camera.width - restart.width()) / 2),
				align(uiCamera, (restart.camera.height - restart.height()) / 2 + 8 - offset)
		);
		scene.add(restart);

		StyledButton menu = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(WndKeyBindings.class, "menu"), 9){
			@Override
			protected void onClick() {
				GameScene.show(new WndGame());
			}

			@Override
			public void update() {
				alpha((float)Math.pow(gameOver.am, 2));
				super.update();
			}
		};
		menu.icon(Icons.get(Icons.PREFS));
		menu.alpha(0);
		menu.camera = uiCamera;
		menu.setSize(Math.max(80, menu.reqWidth()), 20);
		menu.setPos(
				align(uiCamera, (menu.camera.width - menu.width()) / 2),
				restart.bottom() + 2
		);
		scene.add(menu);
	}
	
	public static void bossSlain() {
		if (Dungeon.hero.isAlive()) {
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.BOSS_SLAIN ) );
			bossSlain.show( 0xFFFFFF, 0.3f, 5f );
			scene.showBanner( bossSlain );
			
			Sample.INSTANCE.play( Assets.Sounds.BOSS );
		}
	}
	
	public static void handleCell( int cell ) {
		cellSelector.select( cell, PointerEvent.LEFT );
	}
	
	//a remote player aims on their own screen and sends the square with the action, so
	//the item's own selectCell must answer with it instead of prompting the host. One
	//shot: set right before the item is executed, consumed by its first ask
	private static Integer netSuppliedTarget = null;

	public static void supplyNetTarget( Integer cell ) {
		netSuppliedTarget = cell;
	}

	public static void selectCell( CellSelector.Listener listener ) {
		if (netSuppliedTarget != null){
			Integer cell = netSuppliedTarget;
			netSuppliedTarget = null;
			listener.onSelect( cell );
			return;
		}
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener){
			cellSelector.listener.onSelect(null);
		}
		// Net players drive the idle cursor through playerCellListener (sends taps to the
		// host) and gate on their OWN turn — here Dungeon.hero is the host's hero mirror,
		// so using its .ready would wrongly disable the client after every window closes.
		if (listener == defaultCellListener && xyz.gabriwar.warpedpixeldungeon.net.NetManager.isPlayer()) {
			listener = playerCellListener;
			cellSelector.listener = listener;
			cellSelector.enabled = xyz.gabriwar.warpedpixeldungeon.net.NetManager.isMyTurn();
		} else {
			cellSelector.listener = listener;
			cellSelector.enabled = Dungeon.hero.ready;
		}
		if (scene != null) {
			scene.prompt(listener.prompt());
		}
	}
	
	public static boolean cancelCellSelector() {
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener) {
			cellSelector.resetKeyHold();
			cellSelector.cancel();
			return true;
		} else {
			return false;
		}
	}
	
	public static WndBag selectItem( WndBag.ItemSelector listener ) {
		cancel();

		if (scene != null) {
			//TODO can the inventory pane work in these cases? bad to fallback to mobile window
			if (scene.inventory != null && scene.inventory.visible && !showingWindow()){
				scene.inventory.setSelector(listener);
				return null;
			} else {
				WndBag wnd = WndBag.getBag( listener );
				show(wnd);
				return wnd;
			}
		}

		return null;
	}

	//logic for preserving inventory selection windows on scene reset (e.g. via auto-rotate)
	private static WndBag.ItemSelector savedSelector;

	@Override
	public synchronized void saveWindows() {
		if (members == null) return;

		super.saveWindows();
		if (scene != null && scene.inventory != null && scene.inventory.getSelector() != null){
			savedSelector = scene.inventory.getSelector();
		} else {
			for (Gizmo g : members.toArray(new Gizmo[0])){
				if (g instanceof WndBag){
					savedSelector = ((WndBag) g).getSelector();
				//also keeps selector active over inventory scroll cancel and upgrade window
				} else if (g instanceof InventoryScroll.WndConfirmCancel){
					savedSelector = ((InventoryScroll.WndConfirmCancel) g).getItemSelector();
				} else if (g instanceof WndUpgrade){
					savedSelector = ((WndUpgrade) g).getItemSelector();
				}
			}
		}
	}

	@Override
	public synchronized void restoreWindows() {
		super.restoreWindows();
		if (savedSelector != null){
			if (scene != null && scene.inventory != null){
				scene.inventory.setSelector(savedSelector);
			} else {
				addToFront(new WndBag(Dungeon.hero.belongings.backpack, savedSelector));
			}
			savedSelector = null;
		}
	}

	public static boolean cancel() {
		cellSelector.resetKeyHold();
		if (Dungeon.hero != null && (Dungeon.hero.curAction != null || Dungeon.hero.resting)) {
			
			Dungeon.hero.curAction = null;
			Dungeon.hero.resting = false;
			return true;
			
		} else {
			
			return cancelCellSelector();
			
		}
	}
	
	public static void ready() {
		selectCell( defaultCellListener );
		QuickSlotButton.cancel();
		InventoryPane.cancelTargeting();
		if (scene != null && scene.toolbar != null) scene.toolbar.examining = false;
		if (tagDisappeared) {
			tagDisappeared = false;
			updateTags = true;
		}
	}
	
	public static void checkKeyHold(){
		cellSelector.processKeyHold();
	}
	
	public static void resetKeyHold(){
		cellSelector.resetKeyHold();
	}

	public static void examineCell( Integer cell ) {
		if (cell == null
				|| cell < 0
				|| cell > Dungeon.level.length()
				|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
			return;
		}

		ArrayList<Object> objects = getObjectsAtCell(cell);

		if (objects.isEmpty()) {
			GameScene.show(new WndInfoCell(cell));
		} else if (objects.size() == 1){
			examineObject(objects.get(0));
		} else {
			String[] names = getObjectNames(objects).toArray(new String[0]);

			GameScene.show(new WndOptions(Icons.get(Icons.INFO),
					Messages.get(GameScene.class, "choose_examine"),
					Messages.get(GameScene.class, "multiple_examine"),
					names){
				@Override
				protected void onSelect(int index) {
					examineObject(objects.get(index));
				}
			});

		}
	}

	private static ArrayList<Object> getObjectsAtCell( int cell ){
		ArrayList<Object> objects = new ArrayList<>();

		// Net MP: cell may hold another player's Hero (host side) or a NetHeroMob (client side).
		// findChar returns Char; unchecked Mob cast crashes on Hero — guard the cast.
		//objects (statues etc.) are listed even when out of view; our own hero is added below
		Char ch = Actor.findChar(cell);
		if (ch != null && ch != Dungeon.hero){
			if (Dungeon.level.heroFOV[cell] || Char.hasProp(ch, Char.Property.OBJECT)){
				if (ch instanceof Mob)        objects.add((Mob) ch);
				else if (ch instanceof Hero)  objects.add(ch);
			}
		}

		Heap heap = Dungeon.level.heaps.get(cell);
		if (heap != null && heap.seen) objects.add(heap);

		Plant plant = Dungeon.level.plants.get( cell );
		if (plant != null) objects.add(plant);

		if (cell == Dungeon.hero.pos) {
			objects.add(Dungeon.hero);
		}

		Trap trap = Dungeon.level.traps.get( cell );
		if (trap != null && trap.visible) objects.add(trap);

		return objects;
	}

	private static ArrayList<String> getObjectNames( ArrayList<Object> objects ){
		ArrayList<String> names = new ArrayList<>();
		for (Object obj : objects){
			if (obj instanceof Hero)        names.add(((Hero) obj).className().toUpperCase(Locale.ENGLISH));
			else if (obj instanceof Mob)    names.add(Messages.titleCase( ((Mob)obj).name() ));
			else if (obj instanceof Heap)   names.add(Messages.titleCase( ((Heap)obj).title() ));
			else if (obj instanceof Plant)  names.add(Messages.titleCase( ((Plant) obj).name() ));
			else if (obj instanceof Trap)   names.add(Messages.titleCase( ((Trap) obj).name() ));
		}
		return names;
	}

	public static void examineObject(Object o){
		if (o == Dungeon.hero){
			GameScene.show( new WndHero() );
		} else if ( o instanceof Hero ){
			// Net MP host side: another player's actual Hero.
			// No WndHero (assumes Dungeon.hero) — show a basic info popup instead.
			Hero h = (Hero) o;
			String title = Messages.titleCase(h.className());
			String body = "HP " + h.HP + "/" + h.HT
					+ "\nLvl " + h.lvl
					+ "\nSTR " + h.STR;
			GameScene.show(new xyz.gabriwar.warpedpixeldungeon.windows.WndTitledMessage(
					Icons.get(Icons.INFO), title, body));
		} else if ( o instanceof xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver.NetHeroMob ){
			// Net MP client side: a remote hero proxy (other player or the host).
			xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver.NetHeroMob nhm =
					(xyz.gabriwar.warpedpixeldungeon.net.SpectatorReceiver.NetHeroMob) o;
			String title = nhm.netName.isEmpty()
					? Messages.titleCase(nhm.heroClass.title())
					: nhm.netName;
			String body = "Class: " + Messages.titleCase(nhm.heroClass.title())
					+ "\nHP " + nhm.HP + "/" + nhm.HT;
			GameScene.show(new xyz.gabriwar.warpedpixeldungeon.windows.WndTitledMessage(
					Icons.get(Icons.INFO), title, body));
		} else if ( o instanceof Mob && ((Mob) o).isActive() ){
			GameScene.show(new WndInfoMob((Mob) o));
			if (o instanceof Snake){
				GameScene.adviseGuide( GuideGraph.BASICS_SURPRISE );
			}
		} else if ( o instanceof Heap && !((Heap) o).isEmpty() ){
			GameScene.show(new WndInfoItem((Heap)o));
		} else if ( o instanceof Plant ){
			GameScene.show( new WndInfoPlant((Plant) o) );
			//plants can be harmful to trample, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else if ( o instanceof Trap ){
			GameScene.show( new WndInfoTrap((Trap) o));
			//traps are often harmful to trigger, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else {
			GameScene.show( new WndMessage( Messages.get(GameScene.class, "dont_know") ) ) ;
		}
	}

	
	private static final CellSelector.Listener defaultCellListener = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (Dungeon.hero.handle( cell )) {
				Dungeon.hero.next();
			}
		}

		@Override
		public void onRightClick(Integer cell) {
			if (cell == null
					|| cell < 0
					|| cell > Dungeon.level.length()
					|| (!Dungeon.level.visited[cell] && !Dungeon.level.mapped[cell])) {
				return;
			}

			ArrayList<Object> objects = getObjectsAtCell(cell);
			ArrayList<String> textLines = getObjectNames(objects);

			//determine title and image
			String title = null;
			Image image = null;
			if (objects.isEmpty()) {
				title = WndInfoCell.cellName(cell);
				image = WndInfoCell.cellImage(cell);
			} else if (objects.size() > 1){
				title = Messages.get(GameScene.class, "multiple");
				image = Icons.get(Icons.INFO);
			} else if (objects.get(0) instanceof Hero) {
				title = textLines.remove(0);
				image = HeroSprite.avatar((Hero) objects.get(0));
			} else if (objects.get(0) instanceof Mob) {
				title = textLines.remove(0);
				image = ((Mob) objects.get(0)).sprite();
			} else if (objects.get(0) instanceof Heap) {
				title = textLines.remove(0);
				image = new ItemSprite((Heap) objects.get(0));
			} else if (objects.get(0) instanceof Plant) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, Dungeon.level.map[cell]);
			} else if (objects.get(0) instanceof Trap) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, Dungeon.level.map[cell]);
			}

			//determine first text line
			if (objects.isEmpty()) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Hero) {
				textLines.add(0, Messages.get(GameScene.class, "cancel"));
			} else if (objects.get(0) instanceof Mob) {
				if (((Mob) objects.get(0)).alignment != Char.Alignment.ENEMY) {
					textLines.add(0, Messages.get(GameScene.class, "interact"));
				} else {
					textLines.add(0, Messages.get(GameScene.class, "attack"));
				}
			} else if (objects.get(0) instanceof Heap) {
				switch (((Heap) objects.get(0)).type) {
					case HEAP:
						textLines.add(0, Messages.get(GameScene.class, "pick_up"));
						break;
					case FOR_SALE:
						textLines.add(0, Messages.get(GameScene.class, "purchase"));
						break;
					default:
						textLines.add(0, Messages.get(GameScene.class, "interact"));
						break;
				}
			} else if (objects.get(0) instanceof Plant) {
				textLines.add(0, Messages.get(GameScene.class, "trample"));
			} else if (objects.get(0) instanceof Trap) {
				textLines.add(0, Messages.get(GameScene.class, "interact"));
			}

			//final text formatting
			if (objects.size() > 1){
				textLines.add(0, "_" + textLines.remove(0) + ":_ " + textLines.get(0));
				for (int i = 1; i < textLines.size(); i++){
					textLines.add(i, "_" + Messages.get(GameScene.class, "examine") + ":_ " + textLines.remove(i));
				}
			} else {
				textLines.add(0, "_" + textLines.remove(0) + "_");
				textLines.add(1, "_" + Messages.get(GameScene.class, "examine") + "_");
			}

			RightClickMenu menu = new RightClickMenu(image,
					title,
					textLines.toArray(new String[0])){
				@Override
				public void onSelect(int index) {
					if (index == 0){
						handleCell(cell);
					} else {
						if (objects.size() == 0){
							GameScene.show(new WndInfoCell(cell));
						} else {
							examineObject(objects.get(index-1));
						}
					}
				}
			};
			scene.addToFront(menu);
			menu.camera = PixelScene.uiCamera;
			PointF mousePos = PointerEvent.currentHoverPos();
			mousePos = menu.camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
			menu.setPos(mousePos.x-3, mousePos.y-3);

		}

		@Override
		public String prompt() {
			return null;
		}
	};
}
