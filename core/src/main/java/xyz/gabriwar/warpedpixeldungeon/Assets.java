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

package xyz.gabriwar.warpedpixeldungeon;

public class Assets {

	public static class Effects {
		public static final String EFFECTS      = "effects/effects.png";
		public static final String GUIDE_ARROW  = "effects/guide_arrow.png";
		public static final String FIREBALL     = "effects/fireball.png";
		public static final String SPECKS       = "effects/specks.png";
		public static final String SPELL_ICONS  = "effects/spell_icons.png";
		public static final String TEXT_ICONS   = "effects/text_icons.png";
		public static final String CRITTERS     = "effects/critters.png";
		public static final String LAYER_CRITTERS = "effects/layer_critters.png";
		public static final String SETTLEMENT_LIGHTS = "effects/settlement_lights.png";
		public static final String MARKET_BUNTING = "effects/market_bunting.png";
		//the dungeon's small life (levels/ambience/DungeonLife), drawn by tools/dungeon_critters_gen.py
		public static final String DUNGEON_CRITTERS = "effects/dungeon_critters.png";
		//the halo every lightning's stroke is laid on (effects/Lightning.Arc), painted by tools/lightning_halo_gen.py
		public static final String LIGHTNING_HALO = "effects/lightning_halo.png";
		//the effects kit's sprite sheet and its light sheet (effects/fx/FxFrames), painted by
		//tools/fx_sheet_gen.py and tools/fx_light_gen.py
		public static final String FX_SHEET = "effects/fx_sheet.png"; // fx:kit
		public static final String FX_LIGHT = "effects/fx_light.png"; // fx:kit
		public static final String WATER_SHEEN_A = "effects/water_sheen_a.png"; // fx:water-life
		public static final String WATER_SHEEN_B = "effects/water_sheen_b.png"; // fx:water-life
		public static final String WATER_POCKS = "effects/water_pocks.png"; // fx:water-life
		public static final String LAVA_GLOW = "effects/lava_glow.png"; // fx:water-life
		//a fishing line's rod in hand, bobber and hole in the ice (effects/FishingFx), tools/assets/catch_art_gen.py
		public static final String FISHING = "effects/fishing.png";
		//the swamp's low mist (effects/SwampMist), a seamless tile painted by tools/assets/wetland_art.py
		public static final String SWAMP_MIST = "effects/swamp_mist.png";
	}

	public static class Environment {
		public static final String TERRAIN_FEATURES = "environment/terrain_features.png";
		public static final String RAISED_TERRAIN = "environment/raised_terrain.png";
		public static final String RAISED_FROZEN = "environment/raised_frozen.png";
		public static final String RAISED_SPIDERNEST = "environment/raised_spidernest.png";

		public static final String VISUAL_GRID          = "environment/visual_grid.png";
		public static final String WALL_BLOCKING        = "environment/wall_blocking.png";
		public static final String OCCLUSION_SHADOWS    = "environment/occlusion_shadows.png";

		public static final String TILES_SEWERS = "environment/tiles_sewers.png";
	//a 1x1 white sheet used as a full-screen wash (the rat king boss paints the arena with it)
	public static final String TINT = "effects/tint.png";
		public static final String TILES_PRISON = "environment/tiles_prison.png";
		public static final String TILES_CAVES  = "environment/tiles_caves.png";

						//Spider Nest branch (Remixed PD reimplementation)
		public static final String TILES_SPIDERNEST = "environment/tiles_spidernest.png";

//Temple sub-region (Re-ARranged port)
		public static final String TILES_TEMPLE  = "environment/tiles_temple.png";
		//the buried temples' floors (levels/SandTempleLevel): the temple's sheet in sandstone (tools/assets/drylands_art.py)
		public static final String TILES_SAND_TEMPLE = "environment/tiles_sand_temple.png";
		//the oasis' and the temple tops' props (tiles/DrylandsArt)
		public static final String DRYLANDS_PROPS = "environment/custom_tiles/drylands.png";
		//the volcanoes' lava and fumaroles (tiles/VolcanoArt)
		public static final String VOLCANO_PROPS = "environment/custom_tiles/volcano.png";
		public static final String WATER_TEMPLE  = "environment/water_temple.png";

//Frozen region (Unleashed PD port; tileset recoloured from caves)
		public static final String TILES_FROZEN  = "environment/tiles_frozen.png";
		public static final String WATER_FROZEN  = "environment/water_frozen.png";
		public static final String TILES_CITY   = "environment/tiles_city.png";
		public static final String TILES_HALLS  = "environment/tiles_halls.png";

		public static final String TILES_CAVES_CRYSTAL  = "environment/tiles_caves_crystal.png";
		public static final String TILES_CAVES_GNOLL    = "environment/tiles_caves_gnoll.png";

		// Sprouted custom tilesets — TODO: need pixel art in modern Shattered layout (256x256)
		// Cursed PD tilesets are incompatible (different tile index layout)
		// For now, levels use closest matching standard tileset as fallback
		public static final String TILES_FOREST     = TILES_SEWERS;  // TODO: green/natural theme
		//the overworld: the ported forest sheet with the log walls turned to rock
		public static final String TILES_OVERWORLD  = "environment/tiles_overworld.png";
		public static final String TILES_BEACH      = TILES_SEWERS;  // TODO: sand/beach theme
		public static final String TILES_TOWN       = TILES_CITY;    // TODO: village theme
		public static final String TILES_TOWN_REMIXED = "environment/tiles_town_remixed.png";
		public static final String TILES_TOWN_SUMMER  = "environment/tiles_town_summer.png";
		public static final String OVERWORLD_DRESS    = "environment/overworld_dress.png";
		//ice fraying over open water, on every level but the overworld (tools/dress_sheet.py)
		public static final String ICE_FRINGE         = "environment/ice_fringe.png";
		//the cracks thin ice shows once stepped on (tools/ice_cracks_gen.py, levels/overworld/IceCracks)
		public static final String ICE_CRACKS         = "environment/ice_cracks.png";
		public static final String OVERWORLD_VILLAGES = "environment/overworld_villages.png";
		//the homesteads' roofs, by kind and neighbour mask (tools/homestead_art_gen.py, tiles/RoofTiles)
		public static final String ROOFS              = "environment/roofs.png";
		public static final String TILES_TOWN_INSIDE  = "environment/tiles_town_inside.png";
		public static final String TILES_TOWN_BLANK   = "environment/tiles_town_blank.png";
		public static final String TILES_VAULT      = TILES_CITY;    // TODO: golden/vault theme
		public static final String TILES_SKELETON   = TILES_HALLS;   // TODO: bone/dark theme
		public static final String TILES_MAGIC_CAVE = TILES_HALLS;   // TODO: purple/magic theme

		public static final String WATER_SEWERS = "environment/water0.png";
		public static final String WATER_PRISON = "environment/water1.png";
		public static final String WATER_CAVES  = "environment/water2.png";
		public static final String WATER_CITY   = "environment/water3.png";
		public static final String WATER_HALLS  = "environment/water4.png";

		// Frozen water overlays (only for real water regions, not lava)
		// Halls (water4) are lava — they never freeze
		public static final String FROZEN_SEWERS = "environment/frozen0.png";
		public static final String FROZEN_PRISON = "environment/frozen1.png";
		public static final String FROZEN_CAVES  = "environment/frozen2.png";
		public static final String FROZEN_CITY   = "environment/frozen3.png";

		public static final String CARPET           = "environment/custom_tiles/carpet.png";
		public static final String RAT_KING_ROOM    = "environment/custom_tiles/rat_king_room.png";
		public static final String WEAK_FLOOR       = "environment/custom_tiles/weak_floor.png";
		public static final String SEWER_BOSS       = "environment/custom_tiles/sewer_boss.png";
		public static final String PRISON_QUEST     = "environment/custom_tiles/prison_quest.png";
		public static final String PRISON_EXIT      = "environment/custom_tiles/prison_exit.png";
		public static final String CAVES_QUEST      = "environment/custom_tiles/caves_quest.png";
		//the branch stairways' own pictures: spider nest, temple, frozen halls (BranchStairs)
		public static final String BRANCH_STAIRS    = "environment/custom_tiles/branch_stairs.png";
		public static final String CAVES_BOSS       = "environment/custom_tiles/caves_boss.png";
		public static final String CITY_QUEST       = "environment/custom_tiles/city_quest.png";
		public static final String CITY_BOSS        = "environment/custom_tiles/city_boss.png";
		public static final String HALLS_SP         = "environment/custom_tiles/halls_special.png";

		public static final String PORTAL_GATE      = "environment/portal_gate.png";
		public static final String WATER_SEWERS_CYCLE = "environment/water0_cycle.png"; // fx:water-life
		public static final String WATER_PRISON_CYCLE = "environment/water1_cycle.png"; // fx:water-life
		public static final String WATER_CAVES_CYCLE = "environment/water2_cycle.png"; // fx:water-life
		public static final String WATER_CITY_CYCLE = "environment/water3_cycle.png"; // fx:water-life
		public static final String WATER_HALLS_CYCLE = "environment/water4_cycle.png"; // fx:water-life
		public static final String WATER_TEMPLE_CYCLE = "environment/water_temple_cycle.png"; // fx:water-life
	}
	
	//TODO include other font assets here? Some are platform specific though...
	public static class Fonts {
		public static final String PIXELFONT= "fonts/pixel_font.png";
	}

	public static class Interfaces {
		public static final String ARCS_BG  = "interfaces/arcs1.png";
		public static final String ARCS_FG  = "interfaces/arcs2.png";

		public static final String BANNERS  = "interfaces/banners.png";
		public static final String BADGES   = "interfaces/badges.png";
		public static final String LOCKED   = "interfaces/locked_badge.png";

		public static final String CHROME   = "interfaces/chrome.png";
		public static final String ICONS    = "interfaces/icons.png";
		public static final String ENCHANTING = "interfaces/enchanting.png";
		//the mod authors' avatars, 32x32 each, in the order the credits list them
		public static final String MOD_AUTHORS = "interfaces/mod_authors.png";
		public static final String STATUS   = "interfaces/status_pane.png";
		public static final String MENU     = "interfaces/menu_pane.png";
		public static final String MENU_BTN = "interfaces/menu_button.png";
		public static final String TOOLBAR  = "interfaces/toolbar.png";
		public static final String SHADOW   = "interfaces/shadow.png";
		public static final String BOSSHP   = "interfaces/boss_hp.png";
		public static final String PORTAL_ICON = "interfaces/portal_icon.png";
		public static final String APP_ICON = "interfaces/app_icon.png";

		public static final String SURFACE  = "interfaces/surface.png";

		public static final String BUFFS_SMALL      = "interfaces/buffs.png";
		public static final String BUFFS_LARGE      = "interfaces/large_buffs.png";

		//sun, 24 interpolated moon phases, solar + lunar eclipse; 9x9 frames
		public static final String SUNDIAL_TOGGLE   = "interfaces/sundial_toggle.png";

		public static final String TALENT_ICONS     = "interfaces/talent_icons.png";
		public static final String TALENT_BUTTON    = "interfaces/talent_button.png";

		public static final String HERO_ICONS       = "interfaces/hero_icons.png";

		public static final String RADIAL_MENU      = "interfaces/radial_menu.png";

		public static final String CHANGE_ICONS    = "interfaces/change_icons.png";

		//the build menu's categories, placing modes and cost badges (ui/BuildIcons, tools/build_icons_gen.py)
		public static final String BUILD_ICONS     = "interfaces/build_icons.png";
	}

	//these points to resource bundles, not raw asset files
	public static class Messages {
		public static final String ACTORS   = "messages/actors/actors";
		public static final String GUIDE    = "messages/guide/guide";
		public static final String ITEMS    = "messages/items/items";
		public static final String JOURNAL  = "messages/journal/journal";
		public static final String LEVELS   = "messages/levels/levels";
		public static final String MISC     = "messages/misc/misc";
		public static final String PLANTS   = "messages/plants/plants";
		public static final String SCENES   = "messages/scenes/scenes";
		public static final String SKILLS   = "messages/skills/skills";
		public static final String UI       = "messages/ui/ui";
		public static final String WINDOWS  = "messages/windows/windows";
		public static final String RARITY   = "messages/rarity/rarity";
		public static final String WARPED_ROOMS = "messages/warpedrooms/warpedrooms";
		public static final String HOMESTEAD = "messages/homestead/homestead";
		//the homesteads' fields and animals (homestead/farming, homestead/animals)
		public static final String HOMESTEAD_FARMING = "messages/homestead/farming";
		//the bug net and the fishing rod (items/catching)
		public static final String CATCHING = "messages/catching/catching";
		//the sea: boats, islands, wrecks, lighthouses, sharks (sea/, items/sea, levels/overworld/SeaWorld)
		public static final String SEA = "messages/sea/sea";
		//the horses and riding (homestead/mounts)
		public static final String HOMESTEAD_MOUNTS = "messages/homestead/mounts";
		//the Descent Guide's acted-out scenes, a bundle for each group of chapters (journal/guidedemos)
		public static final String DEMOS_SURFACE = "messages/guide/demos_surface";
		public static final String DEMOS_EARLY   = "messages/guide/demos_early";
		public static final String DEMOS_LATE    = "messages/guide/demos_late";
		public static final String DEMOS_EXTRA   = "messages/guide/demos_extra";
		public static final String DEMOS_BASICS  = "messages/guide/demos_basics";
		//the desert's places, its sandstorm and their wares (levels/overworld/Drylands)
		public static final String DRYLANDS = "messages/drylands/drylands";
		//the villages' notice boards and their bounties (bounty/)
		public static final String BOUNTY = "messages/bounty/bounty";
	}

	public static class Music {
		public static final String THEME_1              = "music/theme_1.ogg";
		public static final String THEME_2              = "music/theme_2.ogg";
		public static final String THEME_FINALE         = "music/theme_finale.ogg";

		public static final String SEWERS_1             = "music/sewers_1.ogg";
		public static final String SEWERS_2             = "music/sewers_2.ogg";
		public static final String SEWERS_3             = "music/sewers_3.ogg";
		public static final String SEWERS_TENSE         = "music/sewers_tense.ogg";
		public static final String SEWERS_BOSS          = "music/sewers_boss.ogg";

		public static final String PRISON_1             = "music/prison_1.ogg";
		public static final String PRISON_2             = "music/prison_2.ogg";
		public static final String PRISON_3             = "music/prison_3.ogg";
		public static final String PRISON_TENSE         = "music/prison_tense.ogg";
		public static final String PRISON_BOSS          = "music/prison_boss.ogg";

		public static final String CAVES_1              = "music/caves_1.ogg";
		public static final String CAVES_2              = "music/caves_2.ogg";
		public static final String CAVES_3              = "music/caves_3.ogg";
		public static final String CAVES_TENSE          = "music/caves_tense.ogg";
		public static final String CAVES_BOSS           = "music/caves_boss.ogg";
		public static final String CAVES_BOSS_FINALE    = "music/caves_boss_finale.ogg";

		public static final String CITY_1               = "music/city_1.ogg";
		public static final String CITY_2               = "music/city_2.ogg";
		public static final String CITY_3               = "music/city_3.ogg";
		public static final String CITY_TENSE           = "music/city_tense.ogg";
		public static final String CITY_BOSS            = "music/city_boss.ogg";
		public static final String CITY_BOSS_FINALE     = "music/city_boss_finale.ogg";

		public static final String HALLS_1              = "music/halls_1.ogg";
		public static final String HALLS_2              = "music/halls_2.ogg";
		public static final String HALLS_3              = "music/halls_3.ogg";
		public static final String HALLS_TENSE          = "music/halls_tense.ogg";
		public static final String HALLS_BOSS           = "music/halls_boss.ogg";
		public static final String HALLS_BOSS_FINALE    = "music/halls_boss_finale.ogg";
	}

	public static class Sounds {
		public static final String CLICK    = "sounds/click.mp3";
		public static final String BADGE    = "sounds/badge.mp3";
		public static final String GOLD     = "sounds/gold.mp3";

		public static final String OPEN     = "sounds/door_open.mp3";
		public static final String UNLOCK   = "sounds/unlock.mp3";
		public static final String ITEM     = "sounds/item.mp3";
		public static final String DEWDROP  = "sounds/dewdrop.mp3";
		public static final String STEP     = "sounds/step.mp3";
		public static final String WATER    = "sounds/water.mp3";
		public static final String GRASS    = "sounds/grass.mp3";
		public static final String TRAMPLE  = "sounds/trample.mp3";
		public static final String STURDY   = "sounds/sturdy.mp3";

		public static final String HIT              = "sounds/hit.mp3";
		public static final String MISS             = "sounds/miss.mp3";
		public static final String HIT_SLASH        = "sounds/hit_slash.mp3";
		public static final String HIT_STAB         = "sounds/hit_stab.mp3";
		public static final String HIT_CRUSH        = "sounds/hit_crush.mp3";
		public static final String HIT_MAGIC        = "sounds/hit_magic.mp3";
		public static final String HIT_STRONG       = "sounds/hit_strong.mp3";
		public static final String HIT_PARRY        = "sounds/hit_parry.mp3";
		public static final String HIT_ARROW        = "sounds/hit_arrow.mp3";
		public static final String ATK_SPIRITBOW    = "sounds/atk_spiritbow.mp3";
		public static final String ATK_CROSSBOW     = "sounds/atk_crossbow.mp3";
		public static final String HEALTH_WARN      = "sounds/health_warn.mp3";
		public static final String HEALTH_CRITICAL  = "sounds/health_critical.mp3";

		public static final String DESCEND  = "sounds/descend.mp3";
		public static final String EAT      = "sounds/eat.mp3";
		public static final String READ     = "sounds/read.mp3";
		public static final String LULLABY  = "sounds/lullaby.mp3";
		public static final String DRINK    = "sounds/drink.mp3";
		public static final String SHATTER  = "sounds/shatter.mp3";
		public static final String ZAP      = "sounds/zap.mp3";
		public static final String LIGHTNING= "sounds/lightning.mp3";
		public static final String LEVELUP  = "sounds/levelup.mp3";
		public static final String DEATH    = "sounds/death.mp3";
		public static final String CHALLENGE= "sounds/challenge.mp3";
		public static final String CURSED   = "sounds/cursed.mp3";
		public static final String TRAP     = "sounds/trap.mp3";
		public static final String EVOKE    = "sounds/evoke.mp3";
		public static final String TOMB     = "sounds/tomb.mp3";
		public static final String ALERT    = "sounds/alert.mp3";
		public static final String MELD     = "sounds/meld.mp3";
		public static final String BOSS     = "sounds/boss.mp3";
		public static final String BLAST    = "sounds/blast.mp3";
		public static final String PLANT    = "sounds/plant.mp3";
		public static final String RAY      = "sounds/ray.mp3";
		public static final String BEACON   = "sounds/beacon.mp3";
		public static final String TELEPORT = "sounds/teleport.mp3";
		public static final String CHARMS   = "sounds/charms.mp3";
		public static final String MASTERY  = "sounds/mastery.mp3";
		public static final String PUFF     = "sounds/puff.mp3";
		public static final String ROCKS    = "sounds/rocks.mp3";
		public static final String ROCKS_LIGHT = "sounds/rocks_light.mp3";
		public static final String BURNING  = "sounds/burning.mp3";
		public static final String FALLING  = "sounds/falling.mp3";
		public static final String GHOST    = "sounds/ghost.mp3";
		public static final String SECRET   = "sounds/secret.mp3";
		public static final String BONES    = "sounds/bones.mp3";
		public static final String BEE      = "sounds/bee.mp3";
		public static final String DEGRADE  = "sounds/degrade.mp3";
		public static final String MIMIC    = "sounds/mimic.mp3";
		public static final String DEBUFF   = "sounds/debuff.mp3";
		public static final String CHARGEUP = "sounds/chargeup.mp3";
		public static final String GAS      = "sounds/gas.mp3";
		public static final String CHAINS   = "sounds/chains.mp3";
		public static final String SCAN     = "sounds/scan.mp3";
		public static final String SHEEP    = "sounds/sheep.mp3";
		public static final String MINE    = "sounds/mine.mp3";
		//a wolf pack's howl (the surface's night hunts, HuntEvent)
		public static final String HOWL     = "sounds/howl.mp3";
		//a wall breaking, three takes (tools/effect_sound_gen.py): audio/WallBreak plays them
		public static final String WALL_BREAK_1 = "sounds/wall_break_1.mp3";
		public static final String WALL_BREAK_2 = "sounds/wall_break_2.mp3";
		public static final String WALL_BREAK_3 = "sounds/wall_break_3.mp3";
		//what a bomb in the open throws up, coming back down after its blast (Bomb.explode)
		public static final String DEBRIS   = "sounds/debris.mp3";
		//the homesteads' work (tools/effect_sound_gen.py, docs/homesteads-art-items.md): an axe into
		//a trunk, a tree coming down, a saw through a plank, a nail driven, a stone laid, a spadeful
		//dug, grass reaped, a door barred, the alarm bell, a wooden piece broken, a kiln drawing
		//(eases in and out: played again every second or so it runs on unbroken), a rope drawn tight
		public static final String CHOP       = "sounds/chop.mp3";
		public static final String TREE_FALL  = "sounds/tree_fall.mp3";
		public static final String SAW        = "sounds/saw.mp3";
		public static final String HAMMER     = "sounds/hammer.mp3";
		public static final String STONE_SET  = "sounds/stone_set.mp3";
		public static final String DIG        = "sounds/dig.mp3";
		public static final String REAP       = "sounds/reap.mp3";
		public static final String DOOR_BAR   = "sounds/door_bar.mp3";
		public static final String BELL       = "sounds/bell.mp3";
		public static final String WOOD_BREAK = "sounds/wood_break.mp3";
		public static final String KILN       = "sounds/kiln.mp3";
		public static final String ROPE       = "sounds/rope.mp3";
		public static final String TRUMPET_NOTE = "sounds/trumpet_note.mp3";
		public static final String FLUTE_NOTE   = "sounds/flute_note.mp3";
		public static final String HARP_NOTE    = "sounds/harp_note.mp3";

		public static final String[] all = new String[]{
				CLICK, BADGE, GOLD,

				OPEN, UNLOCK, ITEM, DEWDROP, STEP, WATER, GRASS, TRAMPLE, STURDY,

				HIT, MISS, HIT_SLASH, HIT_STAB, HIT_CRUSH, HIT_MAGIC, HIT_STRONG, HIT_PARRY,
				HIT_ARROW, ATK_SPIRITBOW, ATK_CROSSBOW, HEALTH_WARN, HEALTH_CRITICAL,

				DESCEND, EAT, READ, LULLABY, DRINK, SHATTER, ZAP, LIGHTNING, LEVELUP, DEATH,
				CHALLENGE, CURSED, TRAP, EVOKE, TOMB, ALERT, MELD, BOSS, BLAST, PLANT, RAY, BEACON,
				TELEPORT, CHARMS, MASTERY, PUFF, ROCKS, ROCKS_LIGHT, BURNING, FALLING, GHOST, SECRET, BONES,
				BEE, DEGRADE, MIMIC, DEBUFF, CHARGEUP, GAS, CHAINS, SCAN, SHEEP, MINE, HOWL,
				WALL_BREAK_1, WALL_BREAK_2, WALL_BREAK_3, DEBRIS,
				CHOP, TREE_FALL, SAW, HAMMER, STONE_SET, DIG, REAP, DOOR_BAR, BELL, WOOD_BREAK, KILN, ROPE,
				TRUMPET_NOTE, FLUTE_NOTE, HARP_NOTE
		};
	}

	public static class Splashes {
		public static final String WARRIOR  = "splashes/warrior.jpg";
		public static final String MAGE     = "splashes/mage.jpg";
		public static final String ROGUE    = "splashes/rogue.jpg";
		public static final String HUNTRESS = "splashes/huntress.jpg";
		public static final String DUELIST  = "splashes/duelist.jpg";
		public static final String CLERIC   = "splashes/cleric.jpg";

		public static final String SEWERS   = "splashes/sewers.jpg";
		public static final String PRISON   = "splashes/prison.jpg";
		public static final String CAVES    = "splashes/caves.jpg";
		public static final String CITY     = "splashes/city.jpg";
		public static final String HALLS    = "splashes/halls.jpg";
		public static final String OVERWORLD = "splashes/overworld.jpg";
		public static final String FROZEN = "splashes/frozen.jpg";
		public static final String TEMPLE = "splashes/temple.jpg";
		public static final String SPIDER_NEST = "splashes/spider_nest.jpg";
		public static final String MINES = "splashes/mines.jpg";
		public static final String VAULT = "splashes/vault.jpg";
		public static final String FIELD = "splashes/field.jpg";
		public static final String BATTLE = "splashes/battle.jpg";
		public static final String FISHING = "splashes/fishing.jpg";
		public static final String CATACOMBS = "splashes/catacombs.jpg";
		public static final String FORTRESS = "splashes/fortress.jpg";
		public static final String CHASM = "splashes/chasm.jpg";
		public static final String INFESTATION = "splashes/infestation.jpg";
		public static final String TENGU_DEN = "splashes/tengu_den.jpg";
		public static final String SOKOBAN = "splashes/sokoban.jpg";
		public static final String DRAGON_CAVE = "splashes/dragon_cave.jpg";
		public static final String ZOT = "splashes/zot.jpg";
		public static final String CHURCH = "splashes/church.jpg";
		public static final String CINEMA = "splashes/cinema.jpg";
		public static final String LIBRARY = "splashes/library.jpg";
		public static final String SHOP = "splashes/shop.jpg";
		public static final String FORTUNE = "splashes/fortune.jpg";
		public static final String INN = "splashes/inn.jpg";
		public static final String HOUSE = "splashes/house.jpg";

		public static class Title {
			public static final String ARCHS         = "splashes/title/archs.png";
			public static final String BACK_CLUSTERS = "splashes/title/back_clusters.png";
			public static final String MID_MIXED     = "splashes/title/mid_mixed.png";
			public static final String FRONT_SMALL   = "splashes/title/front_small.png";
		}
	}

	public static class Sprites {
		public static final String ITEMS        = "sprites/items.png";
		public static final String ITEM_ICONS   = "sprites/item_icons.png";
		public static final String RARITY_ICONS = "sprites/rarity_icons.png";

		public static final String WARRIOR  = "sprites/warrior.png";
		public static final String MAGE     = "sprites/mage.png";
		public static final String ROGUE    = "sprites/rogue.png";
		public static final String HUNTRESS = "sprites/huntress.png";
		public static final String DUELIST  = "sprites/duelist.png";
		public static final String CLERIC   = "sprites/cleric.png";
		public static final String AVATARS  = "sprites/avatars.png";
		public static final String HERO_SKILLS = "sprites/hero_skills.png";
		public static final String PET      = "sprites/pet.png";
		public static final String AMULET   = "sprites/amulet.png";

		public static final String RAT      = "sprites/rat.png";

				public static final String NEW_SENTRY     = "sprites/new_sentry.png";

		//Remixed PD Ice Caves mobs
		public static final String RM_COLD_SPIRIT       = "sprites/rm_cold_spirit.png";
		public static final String RM_CAGED_KOBOLD      = "sprites/rm_caged_kobold.png";
		public static final String RM_ICE_GUARDIAN      = "sprites/rm_ice_guardian.png";
		public static final String RM_SPIDER_SERVANT     = "sprites/rm_spider_servant.png";
		public static final String RM_SPIDER_MIND        = "sprites/rm_spider_mind.png";
		public static final String RM_SPIDER_QUEEN       = "sprites/rm_spider_queen.png";
		public static final String RM_SPIDER_EXPLODING   = "sprites/rm_spider_exploding.png";
		public static final String RM_SPIDER_EGG         = "sprites/rm_spider_egg.png";
		//Remixed PD town folk
		public static final String RM_BARD             = "sprites/rm_town_townsfolk_bard.png";
		public static final String RM_BISHOP           = "sprites/rm_town_bishop3.png";
		public static final String RM_DRUNKARD         = "sprites/rm_town_townsfolk_drunkard.png";
		public static final String RM_FORTUNE_TELLER   = "sprites/rm_fortuneteller_npc.png";
		public static final String RM_INN_KEEPER       = "sprites/rm_town_townsfolk_innkeeper.png";
		public static final String RM_LIBRARIAN        = "sprites/rm_town_librarian.png";
		public static final String RM_MERCENARY        = "sprites/rm_town_townsfolk_mercenary.png";
		public static final String RM_INN_SERVANT      = "sprites/rm_town_townsfolk_servant.png";
		public static final String RM_EMPLOYEE         = "sprites/rm_town_service_man.png";
		//the bar's roulette table (tools/roulette_table.py)
		public static final String ROULETTE_TABLE      = "sprites/roulette_table.png";
		//the Warped rooms' people and furniture (tools/warped_rooms_art.py)
		public static final String MARKET_DEALER       = "sprites/warped_rooms/market_dealer.png";
		public static final String MARKET_GUARD        = "sprites/warped_rooms/market_guard.png";
		public static final String COLLECTOR           = "sprites/warped_rooms/collector.png";
		public static final String RIVAL_STATUE        = "sprites/warped_rooms/rival_statue.png";
		public static final String TEMPERING_ANVIL     = "sprites/warped_rooms/anvil.png";
		public static final String BREAKERS_BENCH      = "sprites/warped_rooms/breakers_bench.png";
		public static final String ICE_BLOCK           = "sprites/warped_rooms/ice_block.png";
		public static final String ICE_BLOCK_SEWERS    = "sprites/warped_rooms/ice_block_sewers.png";
		public static final String ICE_BLOCK_PRISON    = "sprites/warped_rooms/ice_block_prison.png";
		public static final String ICE_BLOCK_CAVES     = "sprites/warped_rooms/ice_block_caves.png";
		public static final String ICE_BLOCK_CITY      = "sprites/warped_rooms/ice_block_city.png";
		public static final String BELLOWS_VALVE       = "sprites/warped_rooms/bellows_valve.png";
		public static final String BEDROLL             = "sprites/warped_rooms/bedroll.png";
		public static final String HOARD_SQUIRREL      = "sprites/warped_rooms/squirrel.png";
		//the homesteads' stations and furniture (tools/homestead_art_gen.py, sprites/HomesteadSprites)
		public static final String HOMESTEAD           = "sprites/homestead.png";
		//the places of the caves (tools/cave_sites_gen.py): the camp's dwarf miner, the lake shrine's idol
		public static final String CAVE_MINER          = "sprites/cave_miner.png";
		public static final String CAVE_SHRINE         = "sprites/cave_shrine.png";
		public static final String RM_TOWN_GUARD_RM    = "sprites/rm_guards.png";
		public static final String RM_TOWNSFOLK_MOVIE  = "sprites/rm_town_townsfolk_man_brown.png";
		public static final String RM_TOWNSFOLK        = "sprites/rm_town_townsfolk_man.png";
		public static final String RM_TOWNSFOLK_SILENT = "sprites/rm_town_townsfolk_man_bald.png";
		public static final String RM_KOBOLD_ICEMANCER  = "sprites/rm_kobold_icemancer.png";

//Unleashed PD ported mob sprites
		public static final String UL_KING         = "sprites/ul_king.png";
		public static final String UL_CHAOS        = "sprites/chaos_mage.png";
		public static final String UL_LOSTSOUL     = "sprites/lost_souls.png";
		public static final String UL_MINOTAUR     = "sprites/minotaur.png";
		public static final String ICE_DEMON_LORD  = "sprites/ice_demon_lord.png";
		public static final String ICE_DEMON       = "sprites/ice_demon.png";
		public static final String CLIMATE_CRYSTAL = "sprites/climate_crystal.png";
		public static final String UL_SPIDERBOT    = "sprites/spiderbot.png";
		public static final String WOLF_BROWN      = "sprites/wolf_brown.png";
		public static final String WOLF_GRAY       = "sprites/wolf_gray.png";
		public static final String DEER            = "sprites/deer.png";
		public static final String GOAT            = "sprites/goat.png";
		//the surface's beasts of the open lands, the swamp and the rivers (tools/ow_fauna_gen.py)
		public static final String BISON           = "sprites/bison.png";
		public static final String CAMEL           = "sprites/camel.png";
		public static final String VULTURE         = "sprites/vulture.png";
		public static final String ALLIGATOR       = "sprites/alligator.png";
		public static final String PIKE            = "sprites/pike.png";
		//the surface's horses, every coat bare and saddled (tools/assets/horse_gen.py)
		public static final String HORSE           = "sprites/horse.png";
		public static final String UL_SQUID        = "sprites/squid.png";
		public static final String UL_ZOMBIE       = "sprites/zombie.png";
		public static final String UL_ELEMENTALS2  = "sprites/elementals2.png";
		public static final String YETI            = "sprites/yeti.png";
		public static final String CLAY_GOLEM      = "sprites/clay_golem.png";
		public static final String UL_SWARM        = "sprites/ul_swarm.png";
		public static final String UL_LARVA        = "sprites/ul_larva.png";
		public static final String UL_SLIME        = "sprites/ul_slime.png";
		public static final String BEETLE   = "sprites/beetle.png";
		public static final String BRUTE    = "sprites/brute.png";
		public static final String SPINNER  = "sprites/spinner.png";
		public static final String DM300    = "sprites/dm300.png";
		public static final String WRAITH   = "sprites/wraith.png";
		public static final String UNDEAD   = "sprites/undead.png";
		public static final String KING     = "sprites/king.png";
		public static final String PIRANHA  = "sprites/piranha.png";
		public static final String EYE      = "sprites/eye.png";
		public static final String GNOLL    = "sprites/gnoll.png";
		public static final String CRAB     = "sprites/crab.png";
		public static final String GOO      = "sprites/goo.png";
		public static final String SWARM    = "sprites/swarm.png";
		public static final String SKELETON = "sprites/skeleton.png";
		public static final String SHAMAN   = "sprites/shaman.png";
		public static final String THIEF    = "sprites/thief.png";
		public static final String TENGU    = "sprites/tengu.png";
		public static final String SHEEP    = "sprites/sheep.png";
		public static final String KEEPER   = "sprites/shopkeeper.png";
		public static final String TRAVELLING_MERCHANT = "sprites/travelling_merchant.png";
		public static final String BAT      = "sprites/bat.png";
		public static final String ELEMENTAL= "sprites/elemental.png";
		public static final String MONK     = "sprites/monk.png";
		public static final String WARLOCK  = "sprites/warlock.png";
		public static final String GOLEM    = "sprites/golem.png";
		public static final String STATUE   = "sprites/statue.png";
		public static final String SUCCUBUS = "sprites/succubus.png";
		public static final String SCORPIO  = "sprites/scorpio.png";
		public static final String FISTS    = "sprites/yog_fists.png";
		public static final String YOG      = "sprites/yog.png";
		public static final String LARVA    = "sprites/larva.png";
		public static final String GHOST    = "sprites/ghost.png";
		public static final String MAKER    = "sprites/wandmaker.png";
		public static final String TROLL    = "sprites/blacksmith.png";
		public static final String IMP      = "sprites/imp.png";
		public static final String RATKING  = "sprites/ratking.png";
		public static final String BEE      = "sprites/bee.png";
		public static final String BANANASPIDER = "sprites/bananaspider.png";
		public static final String COCOCLAM     = "sprites/cococlam.png";
		public static final String MIMIC    = "sprites/mimic.png";
		public static final String ROT_LASH = "sprites/rot_lasher.png";
		public static final String ROT_HEART= "sprites/rot_heart.png";
		public static final String GUARD    = "sprites/guard.png";
		public static final String WARDS    = "sprites/wards.png";
		public static final String GUARDIAN = "sprites/guardian.png";
		public static final String SLIME    = "sprites/slime.png";
		public static final String SNAKE    = "sprites/snake.png";
		public static final String NECRO    = "sprites/necromancer.png";
		public static final String GHOUL    = "sprites/ghoul.png";
		public static final String RIPPER   = "sprites/ripper.png";
		public static final String SPAWNER  = "sprites/spawner.png";
		public static final String DM100    = "sprites/dm100.png";
		public static final String PYLON    = "sprites/pylon.png";
		public static final String DM200    = "sprites/dm200.png";
		public static final String LOTUS    = "sprites/lotus.png";
		public static final String NINJA_LOG        = "sprites/ninja_log.png";
		public static final String SPIRIT_HAWK      = "sprites/spirit_hawk.png";
		public static final String SENTRY           = "sprites/sentry.png";
		public static final String CRYSTAL_WISP     = "sprites/crystal_wisp.png";
		public static final String CRYSTAL_GUARDIAN = "sprites/crystal_guardian.png";
		public static final String CRYSTAL_SPIRE    = "sprites/crystal_spire.png";
		public static final String GNOLL_ARCHER     = "sprites/gnoll_archer.png";
		public static final String GNOLL_GUARD      = "sprites/gnoll_guard.png";
		public static final String GNOLL_SAPPER     = "sprites/gnoll_sapper.png";
		public static final String GNOLL_GEOMANCER  = "sprites/gnoll_geomancer.png";
		public static final String FUNGAL_SPINNER   = "sprites/fungal_spinner.png";
		public static final String FUNGAL_SENTRY    = "sprites/fungal_sentry.png";
		public static final String FUNGAL_CORE      = "sprites/fungal_core.png";

		public static final String MR_DESTRUCTO    = "sprites/mrdestructo.png";
		public static final String MR_DESTRUCTO2   = "sprites/mrdestructo2.png";
		public static final String SEEKING_BOMB    = "sprites/seekingbomb.png";
		public static final String ALBINO_PIRANHA  = "sprites/albinopiranha.png";
		public static final String ORB_OF_ZOT      = "sprites/orbofzot.png";
		public static final String GREY_ONI        = "sprites/greyoni.png";
		public static final String ONI             = "sprites/oni.png";
		public static final String FOSSIL_SKELETON = "sprites/fossilskeleton.png";
		public static final String MOSSY_SKELETON  = "sprites/mossyskeleton.png";
		public static final String BLUE_WRAITH     = "sprites/bluewraith.png";
		public static final String RED_WRAITH      = "sprites/redwraith.png";
		public static final String GOLD_THIEF      = "sprites/goldthief.png";
		public static final String SPECTRAL_RAT    = "sprites/spectralrat.png";
		public static final String POISON_GOO      = "sprites/poisongoo.png";
		public static final String DEMON_GOO       = "sprites/demongoo.png";
		public static final String GREY_RAT        = "sprites/greyrat.png";
		public static final String BROWN_BAT       = "sprites/brownbat.png";
		public static final String STEEL_BEE       = "sprites/steelbee.png";
		public static final String RAT_BOSS        = "sprites/ratboss.png";
		//Rat King Adventure art: the five-form boss sheet (16x17 frames, five rows)
		public static final String RATKINGBOSS     = "sprites/ratkingboss.png";
		//Rat King Adventure art: the rat king's cavalry
		public static final String THREADRIPPER    = "sprites/threadripper.png";
		public static final String BANDIT_KING     = "sprites/banditking.png";
		public static final String THIEF_KING      = "sprites/thiefking.png";
		public static final String KUPUA           = "sprites/kupua.png";
		public static final String GULLIN          = "sprites/gullin.png";
		public static final String TOWER           = "sprites/tower.png";
		public static final String LIT_TOWER       = "sprites/littower.png";
		public static final String SENTINEL        = "sprites/sentinel.png";
		public static final String MAGIC_EYE       = "sprites/magiceye.png";
		public static final String BROKEN_ROBOT    = "sprites/brokenrobot.png";
		public static final String DEW_PROTECTOR   = "sprites/dewprotector.png";
		public static final String FLYING_PROTECTOR = "sprites/flyingprotector.png";
		public static final String ASSASSIN        = "sprites/assassin.png";
		public static final String ADULT_DRAGON_VIOLET = "sprites/adultdragonviolet.png";
		public static final String CRAB_KING       = "sprites/crabking.png";
		public static final String SHELL_CRAB      = "sprites/shellcrab.png";
		public static final String SKELETON_KING   = "sprites/skeletonking.png";
		public static final String SKELETON_HAND   = "sprites/skeletonhand.png";
		public static final String DWARF_LICH      = "sprites/dwarflich.png";
		public static final String DWARF_KING_TOMB = "sprites/dwarfkingtomb.png";
		public static final String SHELL           = "sprites/shell.png";
		public static final String OTILUKE_STONE   = "sprites/otilukestone.png";
		public static final String OTILUKE_NPC     = "sprites/otiluke.png";
		public static final String TINKERER        = "sprites/tinkerer.png";
		public static final String SOKOBAN_SHEEP   = "sprites/sokobansheep.png";
		public static final String ZOT             = "sprites/zot.png";
		public static final String ZOT_PHASE       = "sprites/zotphase.png";
		public static final String SHADOW_YOG      = "sprites/shadowyog.png";

		public static final String PET_DRAGON     = "sprites/pet_dragon.png";
		public static final String FAIRY          = "sprites/fairy.png";
		public static final String BUNNY          = "sprites/bunny.png";
		public static final String TRAVELLER_PILGRIM   = "sprites/traveller_pilgrim.png";
		public static final String TRAVELLER_PEDLAR    = "sprites/traveller_pedlar.png";
		public static final String TRAVELLER_MESSENGER = "sprites/traveller_messenger.png";
		public static final String TRAVELLER_FARMER    = "sprites/traveller_farmer.png";
		//the places on the mountains (levels/overworld/MountainSites, tools/mountain_sites_art.py)
		public static final String HERMIT              = "sprites/hermit.png";
		//the desert (tools/assets/drylands_art.py): the oasis trader, on the traveller layout, and the mummy
		public static final String OASIS_TRADER        = "sprites/oasis_trader.png";
		public static final String MUMMY               = "sprites/mummy.png";
		public static final String EAGLE               = "sprites/eagle.png";
		public static final String CAIRN               = "sprites/cairn.png";
		//the wetlands' places (levels/overworld/WetlandSites, tools/assets/wetland_art.py)
		public static final String SWAMP_WITCH         = "sprites/swamp_witch.png";
		public static final String WITCH_CAULDRON      = "sprites/witch_cauldron.png";
		public static final String SUNKEN_IDOL         = "sprites/sunken_idol.png";
		public static final String DROWNED_ACOLYTE     = "sprites/drowned_acolyte.png";
		public static final String PEARL_OYSTER        = "sprites/pearl_oyster.png";
		public static final String CARAVAN_TRAIN       = "sprites/caravan_train.png";
		public static final String VELOCIROOSTER  = "sprites/velocirooster.png";

		public static final String LIVING_PLANTS  = "mobs/livingplants.png";
		public static final String PITCHER_PLANT  = "mobs/pitcherplant.png";
		public static final String MAGIC_ORB      = "mobs/magicorb.png";
		public static final String VAULT_TOKENS_DOOR= "sprites/vault_tokens_door.png";
		public static final String VAULT_MIRROR     = "sprites/vault_mirror.png";
		public static final String VAULT_BOSS_ELEMENTAL= "sprites/vault_boss_elemental.png";
	}

	public static class Custom {
		public static final String ITEMS_CUSTOM = "custom/items_custom.png";
		public static final String ITEM_ICONS_CUSTOM = "custom/item_icons_custom.png";
		public static final String ICONS_CUSTOM = "custom/icons_custom.png";
		public static final String BADGES_CUSTOM = "custom/badges_custom.png";
		public static final String CHANGE_ICONS_CUSTOM = "custom/change_icons_custom.png";
		public static final String TALENT_ICONS_CUSTOM = "custom/talent_icons_custom.png";
		public static final String HERO_ICONS_CUSTOM = "custom/hero_icons_custom.png";
		public static final String BUFFS_SMALL_CUSTOM  = "custom/buffs_custom.png";
		public static final String BUFFS_LARGE_CUSTOM = "custom/large_buffs_custom.png";

		public static final String CUSTOM_MESSAGES   = "messages/custom/custom";
	}
}
