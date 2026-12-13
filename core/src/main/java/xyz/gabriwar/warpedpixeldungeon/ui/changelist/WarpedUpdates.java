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

package xyz.gabriwar.warpedpixeldungeon.ui.changelist;

import xyz.gabriwar.warpedpixeldungeon.sprites.RedDragonSprite;
import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.PortalGate;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Aplomb;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Banner;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.ChargedShot;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.CreepingDread;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.DivineWrath;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.DoubleStab;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.DreadHowl;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.ImpalingThrust;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.ManaShield;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.MassHeal;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.MeteorCall;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.RighteousStrikes;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Sanctuary;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Spark;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.Stealth;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.SummonCrab;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.skills.WarCry;
import xyz.gabriwar.warpedpixeldungeon.effects.FloatingText;
import xyz.gabriwar.warpedpixeldungeon.items.armor.glyphs.Brimstone;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Blazing;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.enchantments.Shocking;
import xyz.gabriwar.warpedpixeldungeon.sprites.BisonSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.DeerSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.FestivalChampionSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.FortuneTellerFolkSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.HorseSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.TenguSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ChaosMageSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.DwarfKingTombSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import xyz.gabriwar.warpedpixeldungeon.sprites.MimicSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.NoticeBoardSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.PortalGateSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.SharkSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.SkillSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.SnakeSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.SunkenIdolSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.SwampWitchSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.TowerSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.VultureSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.Icons;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Every Warped update a player sees, newest first: the Changes screen's version tabs (one per
 * major version, a square per version, addMajors), and the rows the patched screen shows (WelcomeScene) for whatever is
 * newer than the version the player last ran. Every change that reaches players gets an entry here
 * (CLAUDE.md): its own icon, a short title, a one-line summary for the patched screen and the
 * fuller text for the Changes screen. Nothing about the debug menu ever goes in.
 *
 * `since` is the first version code the entry ships in (any later code also has it): a version
 * code is the commit count plus 158 (build.gradle appVersionCodeBump), so an entry written now takes the next one.
 */
public final class WarpedUpdates {

	private WarpedUpdates(){}

	public static final class Entry {
		public final int since;
		public final Supplier<Image> icon;
		public final String title, summary, body;

		Entry( int since, Supplier<Image> icon, String title, String summary, String body ){
			this.since = since;
			this.icon = icon;
			this.title = title;
			this.summary = summary;
			this.body = body;
		}
	}

	private static Supplier<Image> item( int sprite ){
		return () -> new ItemSprite( sprite );
	}

	private static Supplier<Image> icon( Icons icon ){
		return () -> Icons.get( icon );
	}

	//the branch stairways' own art, the temple's (custom_tiles/branch_stairs.png, tile 1)
	private static Image branchStairs(){
		Image i = new Image( Assets.Environment.BRANCH_STAIRS );
		i.frame( i.texture.uvRectBySize( 16, 0, 16, 16 ) );
		return i;
	}

	//the portal gate as the town's always stands: lit
	private static Image litGate(){
		PortalGateSprite s = new PortalGateSprite();
		s.onStateChange( PortalGate.State.DEAD, PortalGate.State.ACTIVE );
		return s;
	}

	/** Newest first. */
	public static final Entry[] ALL = {
		new Entry( 11382, icon( Icons.STAIRS ), "Ravines and sinkholes",
				"The surface now has ravines and sinkholes: you see the caves at the bottom from above.",
				"A ravine is a long winding crack in open land, a sinkhole a round hole where a cave's roof fell in. Both are cut one to three cave slices deep, in ledges, with broken rock round the rim, and from the surface you see the cave floor at the bottom. There is no stair: stepping in is a fall to the floor. A road crosses a ravine on a bridge of rock. A cave mouth now shows the cave's floor inside its ring of rock too. They appear in land you have walked before as well: look before you step in places you know." ),
		new Entry( 11382, icon( Icons.STAIRS ), "Great caverns",
				"In some regions the cave chambers now run together into halls many screens wide.",
				"Here and there under the world the rock is hollow on a grand scale: the chambers of such a region open wider and join into great caverns, on every cave slice." ),
		new Entry( 11382, icon( Icons.BACKPACK ), "Pine logs build",
				"Pine logs now pay for anything that costs logs, as their description says.",
				"A pine log's description said it builds just as an oak log does, but walls, windows and every other piece that costs logs took oak only. They now take either." ),
		new Entry( 11382, icon( Icons.BACKPACK ), "Unseen, you startle nothing",
				"While you are invisible, critters no longer flee as you come near.",
				"Butterflies, birds, frogs and the other small life of the world and the dungeon took fright when you came close, even when nothing could see you. While you are invisible they stay where they are, so you can walk right up with a net. A fight nearby still scares them." ),
		new Entry( 11382, item( ItemSpriteSheet.FISHING_ROD ), "Fishing gives experience",
				"Landing a fish now gives experience, more for a bigger fish and a finer grade.",
				"Every fish you land gives experience: 1, 2 or 3 for a small, medium or large fish, times 1, 2, 3, 5 or 8 for a common, uncommon, rare, legendary or exotic one. A common minnow gives 1, an exotic large fish 24." ),
		new Entry( 11381, icon( Icons.BACKPACK ), "Inventory crash fixed",
				"Fixed a crash when a window closed while an item with two empowered enchantments was shown.",
				"A slot showing an item with two empowered enchantments could be laid out again in the same frame its window closed, which crashed the game. A closed slot is now left alone." ),
		new Entry( 11380, icon( Icons.STAIRS ), "Cave mouths sit on the land",
				"A cave's mouth is now drawn on the ground of its place, not on a grey square.",
				"The mouth of a cave, and the way out inside it, used to sit on a square of grey stone that stood out on snow, sand and grass. The ring of rock is now drawn on the ground around it: snow in the tundra, sand in the desert, grass in a meadow." ),
		new Entry( 11380, () -> new xyz.gabriwar.warpedpixeldungeon.sprites.DragonVariantSprite( 0 ), "The dragon's true hoard",
				"A slain lair dragon now leaves a real hoard: an artifact, gems, rare metals and gold.",
				"The dragons of the world's lairs have 8,000 health, and killing one used to give nothing: the only prize was three small piles of gold that you could pick up without fighting. A slain lair dragon now leaves what it slept on: an artifact, 2 diamonds and 3 lesser gems, 3 lumps each of deepsilver and skyiron, and 4 piles of 400 to 800 gold." ),
		new Entry( 11380, item( ItemSpriteSheet.ORE_COPPER ), "Copper, silver and gold at the forge",
				"The forge now works copper, silver and gold ore into throwing weapons.",
				"Copper, silver and gold ore could only be sold or smelted into a core. A lit forge now makes 4 throwing spikes from 2 copper ore and a plank, 3 shurikens from 2 silver ore, and 2 throwing hammers from 3 gold ore and an iron fitting." ),
		new Entry( 11380, item( ItemSpriteSheet.OBSIDIAN ), "Volcanoes",
				"Rare volcanoes stand in the world: open lava, obsidian, and a thermal spring that heals.",
				"Volcanoes now stand on the surface. Most are in the foothills, many in the snowfields and the tundra, some in the deserts and hardly any on the plains or in forests; near the sea there are twice as many. The world map marks them in orange, and village fishers tell you which way the nearest lies. The crater is open lava: standing on a cell that touches it sets you on fire, and now and then it spits burning rock. The air round it is hot, so a volcano in the snow is a warm place. Obsidian appears on the scorched ground every 2 days. Beside each crater is a thermal spring: every turn you stand in its hot water heals a thirtieth of your health, ends chill and frost and leaves you warm against the cold. The Descent Guide has a page on them." ),
		new Entry( 11380, item( ItemSpriteSheet.EMBER_CHAIN ), "Lava fishing",
				"An ember chain on your rod lets you fish a volcano's lava, with bait that does not burn.",
				"At a workbench, 2 iron fittings and 3 obsidian make an ember chain. Rig it on a fishing rod and that rod can cast into lava. The bait must not burn: magma grubs, which a shovel digs from a volcano's scorched ground or ash, or an ember beetle, magma scarab, fire newt or blood spark in a jar. The lava holds the cinderfin, the glassback and the magma eel; cooked, they make your blows burn and keep flames off you. The legendary phoenix koi bites at dusk and at night, far more often under a blood moon, and heals you completely when cooked." ),
		new Entry( 11380, item( ItemSpriteSheet.FISH_TUNA ), "Fish grades and fights",
				"Every fish has a grade and a length, and big fish fight before they come in.",
				"A fish you land is common, uncommon, rare, legendary or exotic. A finer fish is longer, sells for up to ten times the price and feeds up to twice as much, and its length is given in centimetres. A medium or big fish fights: after a reel it runs for a turn or two, and you reel again when it tires. Reel twice against a running fish and the line snaps. Every fish landed raises your standing as an angler, from novice to legend of the waters: you wait less for a bite and land finer fish. A rarer critter on the hook also draws a finer fish. A strong wind shortens the cast by a pace." ),
		new Entry( 11380, item( ItemSpriteSheet.FISH_MOON_KOI ), "Sixteen new fish",
				"Salmon, eel, carp, cod, tuna and more, cooked-fish effects, and five legendary fish.",
				"The waters hold sixteen more fish: salmon, eel, carp, cod, tuna, burbot, bowfin, the desert pupfish of the oases, three fish of the lava and five legends. Oasis pools are now a water of their own. Many fish do something when cooked: trout and salmon make you quick, pike and bowfin give a rush of strength, char, cod and burbot keep the cold off, cave fish show you the floor's creatures, eel recharges wands, tuna heals a lot. The legends bite rarely and only under their own sky: the stormback sturgeon in rain and storms, the moon koi on the night of a full moon, the tide king on Tideday, the pale elder in the caves and the phoenix koi in lava." ),
		new Entry( 11380, item( ItemSpriteSheet.JAR_WINGS ), "Rarer critters",
				"The bug net now and then holds one of 24 rarer critters, by land, season and sky.",
				"A critter in your net may turn out to be a rarer kin of the one you swung at: a monarch over a summer meadow, a snow apollo in the cold lands, a luna moth or a lantern fly on a full moon, a blood spark under a blood moon, a gold scarab or a golden frog almost never. There are 24 of them, uncommon to exotic. Traders pay more for a rarer critter, and on a hook it draws a finer fish. The Descent Guide lists where and when each turns up." ),
		new Entry( 11380, item( ItemSpriteSheet.FISHING_ROD ), "Catch log and wanted fish",
				"The rod and the net have a LOG of all you caught, and fishers pay double for one fish a day.",
				"LOG on the fishing rod opens the angler's log: every fish, how many you landed, your longest and your best grade, with a hint of water and bait for those you have not caught. LOG on the bug net lists every critter the same way. Each day the village fishers pay double for one kind of fish, named in the fisher's window. The new fishing, critter and volcano texts are also in Chinese." ),
		new Entry( 11379, icon( Icons.WARNING ), "World freeze and crash fixes",
				"Fixed a long freeze while walking the world, and crashes with magic orbs and ghouls.",
				"Walking the world could freeze the game for 20 seconds or more while new land was worked out; that is now fast again, and leaving the game at that moment no longer crashes it. Two magic orbs in view crashed the game when one was hit. A gnoll geomancer hurt before its first turn, a ghoul rising where it had no sprite, a ghoul or mirror image whose partner was gone, a late line on a hit card and the sundial's temperature in a small room could crash it too." ),
		new Entry( 11378, item( ItemSpriteSheet.ANKH ), "Ritual rooms",
				"Four candlelit rooms that answer once, and only at night: a shrine, a pact, a pit and an obelisk.",
				"From the first few floors on, a ritual room appears every 4 or 5 floors, with a candle in each corner. Each answers once, and only after dark. The bone shrine blesses an ankh left on its skull pile. The shadow pact takes gold left on its black slab and sends a shade that fights beside you until dawn, two on Shadowday. The sacrificial pit swallows a weapon, armor, ring, artifact or wand, and your next 5 kills each drop one more item; a cursed gift gives 8. The blood obelisk calls down a blood moon when you have bled beside it. The Descent Guide has a page on them." ),
		new Entry( 11378, item( ItemSpriteSheet.CRIMSON_PHASE ), "The blood moon's hunt",
				"Blood moons now come about once a season, and send a hunter after you with a prize.",
				"A blood moon used to be so rare that almost nobody saw one. It now rises on about one night in ten, at most once a season, and lasts 400 turns. Fifty turns after the sky turns red, one of the floor's own monsters comes for you as the moon's hunter: it hits a third harder, takes a third less damage and knows where you are. Kill it before the moon clears and it drops the Crimson Phase, a new trinket that makes your health come back half again as fast at night; later hunters drop a ring." ),
		new Entry( 11377, item( ItemSpriteSheet.ARTIFACT_TOOLKIT ), "Toolkit freeze fixed",
				"The alchemist's toolkit no longer freezes the game after a big experience gain.",
				"Gaining a lot of experience at once with the alchemist's toolkit equipped could freeze the game for many seconds, or for good. The toolkit now takes in all the energy at once." ),
		new Entry( 11374, () -> new RedDragonSprite(), "The pet tab",
				"The hero window has a tab for your pet: its stats, and orders to call, stay and feed.",
				"While your pet is on your floor, the hero window shows a tab for it, as in Sprouted: its level, health, buffs, attack skill, kills, experience and how soon its special attack is ready. Call brings it back to your side, leaving its fight; Stay keeps it where it stands until you Release it; Feed gives it food from your pack while it stands beside you. Food it likes heals it fully and readies its special attack, and it refuses anything else. The Stats tab also counts the pets you have lost." ),
		new Entry( 11374, item( ItemSpriteSheet.AMULET ), "Teleporting after the Amulet",
				"Portals and teleports work again on the dungeon's floors once the Amulet is out.",
				"Keeping the Amulet of Yendor in your pack after carrying it out of the dungeon still blocked the shops' portal gates, Lloyd's Beacon, the Scroll of Passage and every other trip between floors, for the rest of the run. They are now only blocked during the climb itself. The Climate Crystal can no longer be worn inside the imp's vault, like other artifacts." ),
		new Entry( 11372, icon( Icons.WARNING ), "More crash fixes",
				"Fixed crashes with Tengu's traps, the vault elemental, geysers, ghouls and teleports.",
				"Tengu's trap field could crash the game when you or he stood outside his cell. The vault elemental crashed when it fought away from its vault. A geyser at the edge of the map, a ghoul with no sprite falling, a teleport fading in a character not yet drawn, a change to the map while it was being redrawn, and a rare moment between turns could all crash the game too." ),
		new Entry( 11371, icon( Icons.WARNING ), "Crash fixes",
				"Fixed a freeze in the infested arena and crashes with teleports, arrows and brutes.",
				"Stepping into the infested arena could freeze the game when you could see the whole of it. Teleporting with the unstable spellbook could crash, as could an arrow lying on the floor with no bow behind it, the hero's portrait in rare cases, and a brute or an attacker that had no sprite." ),
		new Entry( 11369, icon( Icons.DISPLAY ), "Brightness, doors and Arabic",
				"The brightness setting now lightens the whole game, doors have new art, and Arabic is in.",
				"From Shattered 4.0.3: the brightness slider now runs from -2 to +2 and brightens or darkens the whole game, not only the fog. Doors set in a wall get their own tops and shadows in every region. Arabic is a new language, still unfinished. On Android the settings' data tab can back up and restore your rankings, badges and journal to a folder you pick. Buttons and sliders click when pressed." ),
		new Entry( 11369, item( ItemSpriteSheet.RING_RUBY ), "Rings reworked",
				"Ring of Force, Might and Sharpshooting are stronger.",
				"From Shattered 4.0.3. Ring of Force: its strength cap rises to 20, its bonus now also hits with thrown weapons, grows from 1-1 to 1-3 per level with the weapon's tier, and follows the weapon's augment. Ring of Might: +5% health per level, up from 3.5%. Ring of Sharpshooting: +25% thrown weapon durability per level, up from 20%. Every ring's description now states its numbers the new way." ),
		new Entry( 11369, item( ItemSpriteSheet.ARTIFACT_TALISMAN ), "Artifacts tuned",
				"The talisman, the sandals and the thieves' armband are stronger.",
				"From Shattered 4.0.3. Talisman of Foresight: warns of traps and enemies sooner, recharges a third faster, scans a wider area at a lower cost and levels up a little faster, with less experience from scanning empty ground and traps. Sandals of Nature: 3, 5 and 7 seeds per level, down from 3, 6 and 9. Master Thieves' Armband: a surprised enemy you rob is also weakened." ),
		new Entry( 11369, item( ItemSpriteSheet.FORCE_CUBE ), "Weapons, enchantments and glyphs",
				"Crystal enchantment keeps your weapon; force cube, Flow, Viscosity and Affection changed.",
				"From Shattered 4.0.3. A Crystal enchantment that breaks loses only itself: the weapon stays, and its other enchantment too. Crystals now actually wear down as they are used. Force cube: 10-25 damage, down from 10-30, and half damage to you and your allies. Flow: a flat double speed in water that lasts a little after you leave it, longer with each level. Viscosity defers 25% of the damage at base, up from 17%. Affection charms more often. Holy Lance costs 3 charge, down from 4. Exotic crystals can add an extra potion or scroll to each floor." ),
		new Entry( 11369, item( ItemSpriteSheet.ESCAPE ), "The imp's vault",
				"The imp rewards a partial vault run more generously.",
				"From Shattered 4.0.3: the imp's shop past the Dwarf King opens from a score of 1,000, down from 2,000. What you may keep: from 250 a consumable, from 500 gear up to +0, from 1,000 up to +1, from 2,000 up to +2, and anything with the statuette. Artifacts can no longer be worn inside the vault." ),
		new Entry( 11369, icon( Icons.SKULL ), "Monsters and status effects",
				"Poison, paralysis and champion enemies were retuned.",
				"From Shattered 4.0.3. Poison deals 1 damage over its last 3 turns, up from 2; the other poison sources last a turn longer to match, and mystery meat's poison no longer scales with your health. Resisting paralysis now always lets a character act once before it can be paralysed again. Giant champions take a quarter of the damage dealt to them, up from a fifth, and growing champions grow more slowly. Large enemies no longer stand still when hit around a corner, spinner webs hold them without blocking them, enemies no longer wander into shops, and summoning traps and multiplicity no longer make champions." ),
		new Entry( 11263, icon( Icons.COMPASS ), "World map opens at once",
				"The world map no longer freezes the game as it opens on slower phones.",
				"Opening the world map worked out every village, barrow and event on it before showing anything, which froze slower phones for over 15 seconds. The map now shows at once and puts in the events and place names a moment later, when they are ready." ),
		new Entry( 11263, icon( Icons.WARNING ), "More crash fixes",
				"Fixed crashes with succubi, the chillisnapper and bleeding hits.",
				"A succubus that was chasing you could crash the game when you came back to its floor. A chillisnapper you landed on after a teleport or a floor change crashed the game, and so could a hit that made a monster bleed." ),
		new Entry( 11262, item( ItemSpriteSheet.POTION_AMBER ), "Saves under the potion of eye",
				"A game saved while a potion of eye was working loads again.",
				"A game saved while a potion of eye was still showing the floor's secrets crashed every time it was loaded, so the run could not be continued. It now loads, and the potion keeps working until it runs out." ),
		new Entry( 11260, icon( Icons.WARNING ), "Sokoban sheep",
				"Pushing a sheep onto a change trap no longer crashes the game.",
				"On the sokoban floors, a sheep pushed onto a change trap turned into the next sheep of the cycle, and the new sheep set off the same trap again, over and over, until the game crashed. One push now makes one change." ),
		new Entry( 11260, item( ItemSpriteSheet.MASTERWORK_CORE ), "Working your starting gear",
				"Rarity tools work on your starting gear again instead of crashing.",
				"Masterwork cores, the reroll wheel, the black market's wheel, type shifters and the tempering anvil crashed the game when used on a piece of your starting gear, which had no rarity yet. Starting gear now gets its rarity the first time you work it." ),
		new Entry( 11260, item( ItemSpriteSheet.IRON_KEY ), "Tengu's cell stays shut",
				"No key opens a locked door while a boss has the floor sealed.",
				"A spare iron key from another floor of the same depth could open Tengu's cell mid-fight and let you walk out, and the game could crash on his next jump. While a boss has the floor sealed, locks will not turn." ),
		new Entry( 11260, icon( Icons.CONTROLLER ), "Co-op loading",
				"Loading a co-op game no longer leaves a friend's hero on another floor's position.",
				"A floor saved as the party arrived could keep a co-op friend's hero on the cell of the floor they had left, and loading it crashed both the host and the guest. Friends now start next to the host after loading." ),
		new Entry( 11260, item( ItemSpriteSheet.EVOLUTION ), "Smaller crash fixes",
				"Several rarer crashes are gone.",
				"Fixed crashes from: a crystal wisp's attack freezing the game; Evolution on a weapon whose tier had no drops left; the tomahawk's journal page opened from the title screen; a cursed wand turning into blink zapped at a wall beside you; a monster knocked back twice at once into a chasm; closing the supporter Discord window while it waited for your role; and a monster moving while another left the floor." ),
		new Entry( 11243, item( ItemSpriteSheet.BOMB ), "Bombs and boss floors",
				"Bombs no longer break a boss floor's walls while its boss lives.",
				"A bomb could blow a way round a boss's arena to the stairs down without the fight. While a boss is alive on its floor, its walls and doors now stand any blast; once it is dead they break as anywhere else." ),
		new Entry( 11243, item( ItemSpriteSheet.CROWN ), "Armor kit and crown",
				"Choosing a new armor ability with the crown now refunds the old one's talents.",
				"With an ability already chosen through the armor kit's class armor, wearing the Dwarf King's crown kept both abilities' talents in the tree: the old ones could no longer be used, the points in them were lost, and they disappeared after a reload. The crown's ability now takes the old one's place, and every point spent on the old one comes back." ),
		new Entry( 11242, item( ItemSpriteSheet.CHAIN ), "Rings in the ankh chain",
				"Equipping a ring from the ankh chain no longer makes a copy of it.",
				"Swapping in a ring kept in the ankh chain while both ring slots were full left the ring in the chain as well as on your hand, and it became two rings after a save. It now leaves the chain." ),
		new Entry( 11242, item( ItemSpriteSheet.STONE_INTUITION ), "Stone of Intuition",
				"The Stone of Intuition now shows every kind you can guess.",
				"With more than twelve unknown kinds of potion or scroll, the Stone of Intuition's window ran past its panel and most of them could not be picked. It now grows a row at a time to fit them all." ),
		new Entry( 11242, item( ItemSpriteSheet.AMULET ), "The Amulet stays with you",
				"The Amulet can no longer be dropped, thrown or stored during the Ascension.",
				"Until you carry the Amulet up the stairs out of depth 1, it cannot be dropped, thrown or put in a storage chest, by any means." ),
		new Entry( 11242, item( ItemSpriteSheet.TOKEN ), "Dwarf tokens",
				"Vault guards drop their dwarf token whatever your level.",
				"The vault's guards stopped dropping dwarf tokens once your hero passed level 32, leaving too few to open the token door. Every guard drops one again." ),
		new Entry( 11242, item( ItemSpriteSheet.THROWING_STONE ), "Starting thrown weapons",
				"Your starting thrown weapons stack and stay on the quickslot after a throw.",
				"A thrown starting weapon picked up again came back with a rarity of its own, so it would not stack with the rest of its set (three stones of three sets) and was missing from its quickslot. The starting kit now stays plain." ),
		new Entry( 11242, item( ItemSpriteSheet.STONE_ENCHANT ), "Enchanting pedestals after travel",
				"A pedestal built at your homestead no longer stops working after a waystone trip.",
				"Travelling by waystone took the enchanting pedestals built at a homestead away, leaving a bare stone behind. Only the old town pedestal is cleared now." ),
		new Entry( 11242, item( ItemSpriteSheet.IRON_KEY ), "Keys and broken doors",
				"Blowing up a locked door uses up its key.",
				"A locked or crystal door broken by a bomb left its key in your notes for good. The key is now spent as opening the door would spend it." ),
		new Entry( 11242, item( ItemSpriteSheet.GOLD ), "Lucky and Midas",
				"Lucky works on every monster, and the Ring of Arcana now boosts Midas's gold.",
				"Lucky dropped nothing from monsters below your level, which is most of them later on. It now works on all of them. Midas's gold for a kill now grows with the Ring of Arcana, as its chance already did." ),
		new Entry( 11242, item( ItemSpriteSheet.NORN_BLUE ), "Norn Stones",
				"Gullin turn up more often and always drop a Norn Stone.",
				"Gullin now appear on about one mine floor in four, up from one in ten, and every one you kill drops a Norn Stone, still five per run at most." ),
		new Entry( 11242, item( ItemSpriteSheet.MASTERWORK_CORE ), "Salvage and enchanting costs",
				"A stack of thrown weapons breaks into one core, and disenchanting returns 10 energy.",
				"The Breaker's Bench broke a stack of thrown weapons one at a time, a masterwork core from every dart of a legendary stack. A stack now breaks whole, as one piece. Disenchanting at a pedestal now returns 10 energy instead of 20, so trying for another enchantment always costs something." ),
		new Entry( 11242, item( ItemSpriteSheet.ANKH ), "Smaller fixes",
				"Fixed Sokoban's sheep plates, repeated diary pages, and the chainsaw hand's text.",
				"The plates in Sokoban that change a sheep could turn it into one that never moves again, losing the puzzle; they now cycle between sheep you can push. The Librarian no longer sells a page for a floor you already hold one for, nor for a boss's floor. The chainsaw hand's description now says it comes off once its curse is lifted." ),
		new Entry( 11241, item( ItemSpriteSheet.TENGU_BOMB ), "Tengu's second arena",
				"Tengu no longer shuts you in the walls as his first phase ends.",
				"A hit that echoed back onto Tengu, such as a Shadow Link with no other foe near him, could end his first phase twice in one blow, and his second arena was built round you while you still stood in his old cell, shutting you in the walls. One blow ends the phase once now, and his arena waits for you at the top of the hallway again." ),
		new Entry( 11241, item( ItemSpriteSheet.RELIC_CROMAXE ), "Relics keep their upgrades",
				"Relic weapons keep their upgrades past +15 when the game loads.",
				"A relic weapon raised past +15 by Magical Infusion or a reforge was cut back to +15 every time the game loaded or you left the Imp's vault, and Scrolls of Upgrade stopped working on it at +15. Relics now keep every level and take Scrolls of Upgrade past +15, and they are reinforced from the start, as in Sprouted, so the upgrade goos raise them past +15 too. Levels already lost this way cannot be given back." ),
		new Entry( 11241, item( ItemSpriteSheet.UPGRADEGOO_VIOLET ), "Upgrade goo",
				"Upgrade goo is no longer used up on gear it cannot raise.",
				"The upgrade goos raise gear no further than +15 unless it is reinforced, but on gear already at +15 or more they were used up anyway and still said the item looked better. Such a goo now stays in your pack and tells you why, and the goos' descriptions mention the +15 limit and the town smith who reinforces gear." ),
		new Entry( 11241, item( ItemSpriteSheet.UPGRADE_DUST ), "Upgrade Dust's hits",
				"Upgrade Dust's weapon boost only counts the hits of the weapon it boosts.",
				"Upgrade Dust's weapon boost lasts 20 hits, but every blow you landed used one up, Spirit Bow arrows and thrown weapons too, though they were never boosted. Now only the boosted weapon's blows and the shots of an equipped bow or gun count, and the armor boost no longer counts down while you wear no armor." ),
		new Entry( 11241, item( ItemSpriteSheet.ARMOR_PLATE ), "Stalwart in Faith is my Armor",
				"Stalwart armor keeps its minimum block under the Faith is my Armor challenge.",
				"Under the Faith is my Armor challenge, Stalwart armor's minimum block fell to 0 and its text said so. It now keeps its share of the challenge's lowered maximum, and the armor's block range shows it." ),
		new Entry( 11241, item( ItemSpriteSheet.SEED_ROSE ), "Midas and rose barriers",
				"A foe behind a rose barrier no longer seems to die on every Midas hit.",
				"Hitting a foe that a rose barrier or a cocoshield was protecting with a Midas weapon paid a killing blow's gold and showed a kill on every swing, while the foe took nothing, so it looked like it kept dying and getting back up. A shielded foe pays nothing now; a real killing blow pays as before." ),
		new Entry( 11241, item( ItemSpriteSheet.TOWN_BEACON ), "One town beacon",
				"The town hands out one Town Return Beacon a run, and the beacon says where it works.",
				"The guard and the villager each gave a new Town Return Beacon every day, as the town's folk come back fresh each morning. One of them gives a single beacon a run now. The beacon works only past the town, from the kupua mines down, and its description now says so." ),
		new Entry( 11241, item( ItemSpriteSheet.SEED_FADELEAF ), "Walking through fallen leaves",
				"Fallen leaves no longer stop your walk at every step.",
				"In autumn, fallen leaves stopped your walk on every step while anyone in sight stood on them, townsfolk at their posts and your own pet too, so crossing the town could go one tile at a time. Only a monster walking into the leaves rustles them and stops you now." ),
		new Entry( 11241, item( ItemSpriteSheet.GOLD ), "Black market restocks",
				"The black market's dealer brings new wares every week again.",
				"If you shopped at the black market and left before dawn, its dealer stayed on the floor, and on the nights after he never set up again, so his counter stayed bare for good. The market now restocks in every new week it trades, whether its dealer has just arrived or is still there." ),
		new Entry( 11241, item( ItemSpriteSheet.PALANTIR ), "The Palantir and the SanChikarah",
				"The Forged SanChikarah no longer takes you off Zot's floor.",
				"Using the Forged SanChikarah on Zot's floor took you away from it and left the Palantir spent, so Zot could not be reached again. The SanChikarah now refuses a sealed floor, as the Palantir does." ),
		new Entry( 11241, WarpedUpdates::litGate, "Portal gates",
				"Portal gates stay shut during the Amulet's climb, and nothing gets stuck under one.",
				"The shops' portal gates still carried you between floors while you carried the Amulet of Yendor up the dungeon, where every other floor-to-floor teleport fails; they fail too now. And new shop stock or a thrown item could land under a gate, where nobody can reach it: it lands beside the gate now, and anything already stuck under one is moved out when you come back to that floor." ),
		new Entry( 11227, item( ItemSpriteSheet.SCROLL_HOLDER ), "Transmuting the strongest weapons",
				"Transmuting a tier 6 weapon no longer crashes the game.",
				"Using a Scroll of Transmutation or a well of transmutation on one of the tier 6 weapons, the alchemy ones and the relics, crashed the game. They now become a random tier 5 weapon and keep their upgrades." ),
		new Entry( 11227, icon( Icons.MAGNIFY ), "Zot's blink",
				"Zot no longer freezes the game when he blinks across his arena.",
				"After Zot blinked away from you, the game could stop for good, waiting on a move that had already ended. It goes on now." ),
		new Entry( 11227, icon( Icons.WARNING ), "Smaller crash fixes",
				"Fixed crashes with Sunray, the Pixie Parasol, the tab key and plants growing under a meteor shower.",
				"Fixed a crash when Sunray paralysed a blinded enemy, one when eating a Pixie Parasol near a monster that had no sprite, one when pressing the cycle-tabs key on a window with no tabs, and one when a plant came up under a meteor shower." ),
		new Entry( 11226, item( ItemSpriteSheet.GOLD ), "Black market floors load",
				"A floor with a black market guard on it loads again.",
				"A floor with a black market guard on it could fail to load after a save, leaving the run stuck on the stairs. It loads again, a guard you turned stays on your side after loading, and a guard's burns and heatstroke stay on him." ),
		new Entry( 11226, icon( Icons.CONTROLLER ), "Safer co-op drops",
				"A dropped co-op game no longer crashes or overwrites your own run.",
				"When a co-op connection dropped, the guest's phone could crash, or save the host's floor over the guest's own run, and a host back on the title screen could crash when a player's input arrived. A dropped game now stays a picture of the host's until you leave it, and nothing plays on behind the title." ),
		new Entry( 11226, icon( Icons.WARNING ), "The vault's elemental",
				"The vault's greater elemental no longer crashes the game as it changes form.",
				"A hit that echoed back onto the vault's greater elemental, such as a Double Stab focus marked on it, made it change form twice for one blow, and it could run out of forms and crash the game. One blow brings one change now, and an elemental healed back up finds its forms again." ),
		new Entry( 11226, icon( Icons.MAGNIFY ), "Zot's arena",
				"Zot's arena no longer freezes when all of it is in sight.",
				"Zot comes in on a cell you cannot see, and with the whole arena in sight there was none, so the game froze on your first step into it. He now comes in on a seen cell when there is no other." ),
		new Entry( 11226, item( ItemSpriteSheet.CHILLING_DART ), "Blows on falling foes",
				"A foe knocked down a chasm no longer crashes the rest of the blow.",
				"When a blow sent a flying foe down a chasm (a paralysis that grounded a bat over one), the blow's other effects, such as Chilling, Blazing or Predation's wound, crashed the game. They just skip their drawing now." ),
		new Entry( 11226, item( ItemSpriteSheet.FISHING_SPEAR ), "Piranhas and crowds",
				"Champion piranhas die on land, and big crowd fights no longer close the game.",
				"A champion albino piranha out of water survived its own death and froze the game; it dies on land like any other now. And a crowd of foes fighting in sight of your mind vision, each waiting on its attack's animation, was mistaken for a frozen game and closed; that is no longer reported as a freeze." ),
		new Entry( 11213, item( ItemSpriteSheet.SEED_ICECAP ), "Ice in the snow",
				"Ice patches and boulders on frozen tundra sit in the snow, not on green squares.",
				"On frozen tundra the bare ground is drawn as snow, but the ice patches in it still took a green grass rim and the boulders sat on squares of green ground. The snow now runs up to the ice and under the boulders, and the tall rocks there wear snow caps." ),
		new Entry( 11211, icon( Icons.WARNING ), "No free levels at dawn",
				"Beasts that leave the surface when the hour turns no longer count as your kills.",
				"Wolves, bats and the other wild beasts that leave the surface when the hour turns used to count as your kills, so a new hero could jump several levels at dawn without fighting. They just leave now; your own kills, your allies' and your partner's still count." ),
		new Entry( 11211, item( ItemSpriteSheet.CROWN ), "The Dwarf King's loot",
				"Loot no longer lands out of reach on the Dwarf King's throne.",
				"When the Dwarf King died seated on his throne, his loot (a page, Otiluke's Journal, ring drops) landed on the throne where nobody can stand. It now falls at the throne's foot, and loot already stuck there is moved down when you load the floor." ),
		new Entry( 11211, icon( Icons.WARNING ), "Back from hidden places",
				"Keys and items that take you to hidden places bring you back to the right floor, never into a wall.",
				"The ancient keys, the books, the conch, the palantir, the beacons and the other items that take you to hidden places now remember the exact floor you left, a branch, barrow or town building too, and if that spot is no longer free you land on the nearest floor you can walk from. No more coming back inside a wall." ),
		new Entry( 11211, icon( Icons.WARNING ), "Portals stay put",
				"A shop's portal gate (and the caged kobold) can no longer be lulled, enraged or scared into walking off.",
				"A lullaby and then a scroll of rage, terror or similar set a shop's portal gate (and the caged kobold) walking around. They ignore those now, and a gate that already wandered off goes back to its shop." ),
		new Entry( 11211, icon( Icons.WARNING ), "The kupua mines stay open",
				"Talking to Otiluke no longer closes the kupua mines.",
				"Otiluke slept at the inn even before you freed him, and talking to him there closed the kupua mines. He no longer sleeps at the inn, freeing him leaves the mines open, and mines an earlier talk closed open again." ),
		new Entry( 11205, icon( Icons.CONTROLLER ), "Co-op on a new device",
				"Joining a co-op game on a new device no longer leaves you unable to play.",
				"On a device that had never finished the tutorial, joining a co-op game hid your toolbar, status bar and inventory and greyed out the main menu, because the tutorial waited for a page that lies on the host's floor. You could only watch. Hosting or joining a game together now skips the tutorial." ),
		new Entry( 11204, icon( Icons.LANGS ), "Russian translation",
				"Warped PD's own text is now translated into Russian, thanks to NervniyEnot.",
				"The Russian translation now covers what Warped PD adds: items, monsters, skills, the homestead, the surface, the sea and the whole Descent Guide, translated by NervniyEnot. Their name is listed with the Russian translators in the language settings. Translations now come in as pull requests on GitHub, and the About screen and the language settings say so. Also fixed two lines of the English text: the guide said every chaos mage drops a Potion of Experience (it is one in 50), and the assassin's spear's ability lost its highlight." ),
		new Entry( 11203, item( ItemSpriteSheet.AMULET ), "The Amulet's ascent",
				"The ascent no longer takes the blacksmith or the shops, and its curse waits outside the dungeon.",
				"Starting the Ascension with the Amulet used to remove the troll blacksmith, the wandmaker, the imp, the ghost and every shopkeeper for the rest of the run, and the floors it reset lost your storage chests and crops. They all stay now. The curse only works on the dungeon's floors: out in the world or in town it waits instead of hurting you every turn, and carrying the Amulet up the stairs of depth 1 still lifts it for good. After that, the dungeon goes back to normal instead of staying in its ascent." ),
		new Entry( 11201, icon( Icons.WARNING ), "Bleeding while shrugging it off",
				"Fixed a crash when a fresh bleed was shrugged off while an old one still ran.",
				"Taking a new bleeding wound while already bleeding, with a skill that shrugs debuffs off or a cleanse running, could leave the old bleed ticking with nobody to bleed, and the game crashed. The old bleed now simply keeps going." ),
		new Entry( 11198, icon( Icons.WARNING ), "No more false freezes",
				"The game no longer closes itself with a freeze report while time stands still.",
				"Walking through stopped time (clock cypress, a potion of time, a swiftthistle bubble), or tapping again and again at a lock or while rooted, made the game think it had frozen and close itself. It now tells those apart from a real freeze. A hero with stacked rings of haste no longer stops the world's clock, a mirage left behind on a saved floor no longer hangs the game when you come back, and a thrown potion of time lasts as long as a drunk one." ),
		new Entry( 11198, icon( Icons.CONTROLLER ), "Co-op crash fixes",
				"Fixed several crashes for co-op guests.",
				"A guest opening the hero window right after joining, a guest on the surface while the host changed floors, the lobby when the saved-hero check answered late, and joining a game after playing your own run on the same device all crashed. Fixed." ),
		new Entry( 11198, item( ItemSpriteSheet.ARTIFACT_BEACON ), "Lloyd's beacon and other items",
				"Fixed crashes with Lloyd's beacon, dart tipping, elemental blast and more.",
				"Lloyd's beacon now remembers the branch it was set in, so it no longer crashes in a barrow, and one set on the surface brings you back to the right spot. Tipping darts offers only seeds that make a dart. The Battlemage's elemental blast works with every wand in the staff. Shocking weapons, shock elementals and a very high ring of searching no longer crash." ),
		new Entry( 11198, icon( Icons.WARNING ), "More crash fixes",
				"Fixed crashes in Indonesian, on the heights, with living plants and on death.",
				"Choosing Indonesian no longer crashes (texts not yet translated show in English). Monsters with darts stuck in them no longer crash the game when you travel across the heights, reviving with an ankh on a boss or Sokoban floor raises you at the entrance, living plants no longer crash when their foe has left the floor, and the trade-up contract, a hallucinated broken robot, the surface's walls and leaving the surface mid-walk no longer crash either." ),
		new Entry( 11198, icon( Icons.DISCORD ), "The Discord server",
				"Warped Pixel Dungeon has a Discord server: tap the icon on the title screen.",
				"The game now has its own Discord server, for runs, builds, the daily run, multiplayer, bugs and ideas. Tap the Discord icon in the title screen's top left corner to join. Supporters also get the developer's own Discord to message, and a \"Get my role\" button on the supporter page: log in with Discord and GabriBot gives you your tier's role, which opens the supporters' channels." ),
		new Entry( 11175, item( ItemSpriteSheet.CRYSTAL_CHEST ), "Mimics and the weather",
				"The weather no longer wakes mimics hiding as chests.",
				"Cold, heat, rain and a storm's lightning reaching a mimic still disguised as a chest counted as an attack: it woke up, and a crystal mimic ran off with its loot as soon as you arrived on the floor. A hidden mimic now sits through the weather like the chest it pretends to be." ),
		new Entry( 11094, item( ItemSpriteSheet.ARTIFACT_KEY ), "Keys past depth 25",
				"Fixed a crash picking up a key or opening a lock in Sokoban and deeper.",
				"Picking up a key or opening a locked door with the Skeleton Key crashed the game on any floor deeper than 25, such as Sokoban. Keys now work at every depth." ),
		new Entry( 11094, item( ItemSpriteSheet.POTION_CRIMSON ), "Scorpio drops",
				"Fixed a crash when a scorpio dropped its healing potion.",
				"A scorpio about to drop its healing potion crashed the game, and so did a bandit stealing one. Scorpios drop their potions again." ),
		new Entry( 11094, icon( Icons.WARNING ), "Monsters without a body",
				"Fixed a crash when a monster moved after losing its sprite.",
				"Now and then a monster lost its sprite and the game crashed as soon as it took a step. A monster found that way now gets its sprite back and goes on." ),
		new Entry( 11091, icon( Icons.WARNING ), "The Undercroft and the weather",
				"Storms no longer shut the Undercroft for good.",
				"A storm's lightning, cold or heat reaching the Undercroft's guards counted as you attacking them: the dealer left and every market stayed shut for the rest of the run. The weather now passes the guards by while the peace holds." ),
		new Entry( 11090, item( ItemSpriteSheet.CHEST ), "Storage chests",
				"Fixed a crash on saving after taking a chest's own storage out of it.",
				"A placed storage chest's take-out window let you pick its own storage and your worn gear: the storage went into your backpack and then into itself, crashing the game every time it saved, and worn gear came out as a second copy. Now only what the chest holds can be taken out." ),
		new Entry( 11090, item( ItemSpriteSheet.POTION_AMBER ), "Fire by the walls",
				"Fixed a crash every turn when fire burned next to a floor's outer wall.",
				"Fire burning right next to a floor's outer wall, like the bookshelves in the Dwarf King's entry hall, crashed the game every turn, and a run saved while it burned could not be continued. Fixed, and those runs load again." ),
		new Entry( 11086, icon( Icons.WARNING ), "Crash reports send themselves",
				"A crash report now reaches the developer by itself, with your run's save.",
				"When the game crashes or freezes, its report and your run's save are now sent to the developer straight away, without an email app. You can still email the report with a note on what you were doing." ),
		new Entry( 11083, icon( Icons.WARNING ), "Crash reports carry your run",
				"A crash report now sends your run's save with it, so the bug can be replayed and fixed.",
				"When the game crashes or freezes, the report you email now carries your run's save as an attachment, and says what your hero was doing. With it the crash can be replayed exactly as it happened to you and fixed for good." ),
		new Entry( 11081, icon( Icons.WARNING ), "Freezes with goo",
				"Fixed a freeze when a goo's drops landed while a monster walked through a door.",
				"The game could freeze for good when a goo's drops splashed on the floor at the same moment a monster pushed through a door. Fixed." ),
		new Entry( 11080, item( ItemSpriteSheet.MINI_GUN ), "Minigun and technology shotgun",
				"The minigun and the technology shotgun now need to be equipped and spend bullets to reload.",
				"The minigun and the technology shotgun now work like every other firearm: they shoot and reload only while equipped, and each round reloaded spends a bullet. With too few bullets they load what you have." ),
		new Entry( 11080, item( ItemSpriteSheet.SPIDER_CHARM ), "Spider charm",
				"The spider charm no longer kills you to pay its price.",
				"Using the spider charm when a quarter of your maximum health would kill you now does nothing: the charm tells you that you are too weak, and takes no health." ),
		new Entry( 11079, icon( Icons.WARNING ), "Summoning over a chasm",
				"Fixed a crash when a summoning trap set a monster down over a chasm.",
				"A summoning trap that set a monster down over a chasm crashed the game as the monster fell. It now falls through to the floor below, as monsters do." ),
		new Entry( 11078, icon( Icons.WARNING ), "Loading the surface",
				"Fixed a crash when loading the surface.",
				"Since the last update, loading the surface could crash the game once world events had come and gone. Fixed." ),
		new Entry( 11077, icon( Icons.WARNING ), "Older Android phones",
				"Fixed crashes on Android 5 and 6.",
				"On Android 5 and 6 the game could crash on the surface and in many other places, using features those versions lack. They come with the game now. Fixed." ),
		new Entry( 11076, item( ItemSpriteSheet.BEACON ), "Beacons across the world",
				"Fixed a crash when a beacon took you far across the open world.",
				"Using a beacon or the journal to travel far across the open world could crash the game, and keep crashing it, when a frozen creature was near where you last stood on the surface. Fixed." ),
		new Entry( 11075, item( ItemSpriteSheet.BACKPACK ), "Quickslots from the bag",
				"Fixed a crash when putting an item from a bag into a quickslot.",
				"Holding a bag slot to put its item in a quickslot could crash the game as the bag window closed. Fixed." ),
		new Entry( 11075, item( ItemSpriteSheet.AMULET ), "Shops on the way up",
				"Fixed a crash when entering a town shop while climbing with the Amulet.",
				"Climbing back up with the Amulet of Yendor and walking into a shop or house in town crashed the game: the climb took the shop for a floor of the dungeon. Town buildings are no step of the climb now, and you can shop on the way up." ),
		new Entry( 11072, item( ItemSpriteSheet.TENGU_BOMB ), "Tengu toys go off and are gone",
				"The rogue's smoke bomb, fire bomb and shocker no longer stay on the ground after they go off.",
				"A smoke bomb, fire bomb or shocker from Tengu's Arsenal now always disappears once it has gone off: also when you leave the floor before it does, when it lands beside the spot you aimed at, or when you walk on in the open world while it ticks. Any left lying from before are cleared when you come back to that floor." ),
		new Entry( 11070, item( ItemSpriteSheet.BACKPACK ), "Bags fill whole rows",
				"Every bag holds one more, so its slots end on a full row.",
				"Every bag holds one more stack: the backpack 49, each pouch, holster, bandolier, chain and ring 48, and the builder's satchel 30. A bag's slots now end on a full row, six across in portrait and nine across in landscape, with no empty gap at the end." ),
		new Entry( 11067, item( ItemSpriteSheet.SAILBOAT ), "Surface loads again",
				"Fixed a crash when loading the surface.",
				"Entering or loading the surface could crash the game while it laid out the sea. Fixed." ),
		new Entry( 11065, item( ItemSpriteSheet.BLANDFRUIT ), "Blandfruit in the pot",
				"Fixed a crash when a blandfruit and a blandfruit seed went into the alchemy pot together.",
				"Putting a blandfruit in the alchemy pot with a seed that brews no potion, such as a blandfruit seed, crashed the game the moment both were in. That pair is now simply no recipe. Every potion seed still cooks the fruit as before." ),
		new Entry( 11065, item( ItemSpriteSheet.BACKPACK ), "Roomier bags",
				"Every bag holds 6 more, and a bag too tall for the screen scrolls.",
				"Every bag holds six more stacks, so the grid fills whole rows: the backpack 49, each pouch, holster, bandolier, chain and ring 48, and the builder's satchel 30. With the interface at its largest, the last slots of a bag no longer fall off a small screen: every slot is laid out, and a bag taller than the screen scrolls when you drag it, from anywhere on it. A tap or a long press on a slot works as before." ),
		new Entry( 11065, item( ItemSpriteSheet.BUILDERS_SATCHEL ), "Ore rides in the satchel",
				"The builder's satchel now carries ores, gems, stone ore, dark gold, norn stones and masterwork cores.",
				"The builder's satchel now carries what the rock gives: every ore and gem you mine, stone ore, dark gold, norn stones and masterwork cores, so they stop filling your backpack. Smelting at the troll smith or a deep forge, and selling to the cave miner, open on the satchel." ),
		new Entry( 11065, item( ItemSpriteSheet.BOMB ), "The map's edge holds",
				"Fixed a crash when walking out to the edge of a town building's map.",
				"Breaking a wall in a town building and reading a Scroll of Regrowth, or blasting a wall on the very edge of a map, let you walk onto the map's edge, and the game crashed. The edge now always stays shut, and a blast no longer breaks the walls on it." ),
		new Entry( 11065, item( ItemSpriteSheet.TENGU_BOMB ), "Spent Tengu toys come away",
				"The rogue's smoke bomb, fire bomb and shocker can be cleared once their fuse is done.",
				"A smoke bomb, fire bomb or shocker from Tengu's Arsenal that outlived its fuse, for example one left behind when you took the stairs, stayed on the floor for good, and on a stair or a doorway it could block your way. Once its fuse is done, picking it up now clears it away. A toy still ticking stays put as before." ),
		new Entry( 11065, item( ItemSpriteSheet.ARMOR_LEATHER ), "Two glyphs, one name",
				"Armor with two glyphs now reads \"armor of brimstone and stone\".",
				"An armor inscribed with two glyphs used to be named with both in a row, as in \"armor of brimstone of stone\". It now reads \"armor of brimstone and stone\"." ),
		new Entry( 11065, item( ItemSpriteSheet.SICKLE ), "Reap from a quickslot",
				"Out in the world the sickle cuts tall grass straight from a quickslot.",
				"Out in the open world, a sickle in a quickslot now reaps: tap it, then pick the tall grass to cut for thatch. Underground it works as before, and a Duelist holding it still uses its harvest." ),
		new Entry( 11065, item( ItemSpriteSheet.AQUA_BLAST ), "Every spell its own icon",
				"Six spells that borrowed another spell's icon now have their own.",
				"Aqua blast, magical porter, feather fall, enchantment infusion, crimson epithet and force field each used the icon of another spell. Each now has an icon of its own, so you can tell them apart in your bag." ),
		new Entry( 11051, () -> new TenguSprite(), "The Tengu Den's boss falls",
				"Tengu in the Tengu Den now dies at 0 health instead of standing there forever.",
				"Tengu in the Tengu Den could be brought to 0 of his 400 health and then not die, which left the fight stuck. He now falls like any boss. If your run is stuck on him at 0 health, he falls on his next turn." ),
		new Entry( 11048, item( ItemSpriteSheet.SAILBOAT ), "The sea opens",
				"Sail rafts and sailboats over the deep: coasts, lakes and islands far out at sea.",
				"Deep water no longer ends the world. Lash a raft at your homestead's workbench from four logs and two rope, build a sailboat at a lit forge, or buy either from the fisher of a village by the sea. Launch it from the shore beside open water and you sail over the shallows and the deep alike. Step onto land to go ashore and the boat stays moored where it floats, on your world map too. Tap it to climb aboard again or haul it back into your pack. Set a waypoint on the world map while you sail and you steer for it, round headlands and spits of land, then go ashore nearest it and walk on. A raft goes at walking pace; a sailboat is half again as fast, and twice as fast with the wind behind it. Rain and wind send waves over the side that soak you and wear a raft's lashings, and a storm can tear it apart. You are warned at half and at a quarter of its hull, and planks mend it. If your boat goes down, you swim: slowly, and not for long." ),
		new Entry( 11048, item( ItemSpriteSheet.SEA_CHART ), "Islands, wrecks and lighthouses",
				"Palm isles, buried chests, shipwrecks to salvage and lighthouses with keepers.",
				"Islands lie far out in the open sea: palm isles in warm waters, wooded ones elsewhere. Some hide a buried chest under a cross scratched in the sand; dig it up with a shovel for gold and something rare. Shipwrecks lie broken on the beaches and on some islands, each with a name and its cargo still in the hold, once. Lighthouses stand on headlands and islands, and at night their beams sweep the water. Their keepers sell sea charts that mark every island around their light on your world map, and sea lanterns. Every island, wreck and lighthouse you find is named and pinned on your world map." ),
		new Entry( 11048, () -> new SharkSprite(), "Sharks",
				"Sharks hunt the open sea: swimmers, waders and boats alike.",
				"Sharks cruise the deepest water, a fin cutting the surface as they come. They go for anyone in the water or on it: a swimmer, someone wading at the edge of the deep, even a boat. Their bites splinter a raft's logs and can sink it under you; a sailboat's planks take the worst of it. A lit sea lantern, sold by lighthouse keepers, keeps them away while it burns." ),
		new Entry( 11048, () -> new HorseSprite(), "Wild horses",
				"Herds of wild horses graze the plains and meadows: win one over with food and it is yours.",
				"Herds of two to four wild horses now graze the plains and meadows by day. A wild horse bolts if you come close, so leave it some thatch, a cornwheat shaft, an aprico or a raw blandfruit and keep your distance while it eats: every meal lets you a little closer, and once it no longer shies from you, a fourth meal from your hand makes it yours. A tame horse waits wherever you leave it and never wanders off, takes a rope like any animal and can be tied to a post. Saddles are made at the tanning rack from two hides and a rope, and every village of five houses or more now has a stablehand by the well who sells saddles, hay and a saddled horse." ),
		new Entry( 11048, item( ItemSpriteSheet.SADDLE ), "Riding",
				"Ride a saddled horse across the surface and the mountains at twice the pace, for half the hunger.",
				"Tap your saddled horse beside you to get on and tap yourself to get down; hold the tap on a horse for its menu. On horseback you cross the surface and the mountains twice as fast, so every step costs half the time and half the hunger, and your hero is drawn sitting in the saddle. Your horse won't go over a drop, and at a door, a cave mouth, a barrow or the dungeon you get down and it waits there for you. No horse goes on a boat: launching or boarding one, you get down at the water's edge and your horse waits on the shore. You can't swing a weapon from the saddle: strike a foe and you jump down first, while bows, throws and wands still work. Your horse takes a third of every blow that hits you and can be killed, but it heals over time and when you feed it." ),
		new Entry( 11048, NoticeBoardSprite::icon, "Village notice boards",
				"Every human village has a notice board by its well: hunts, gatherings and deliveries that pay gold.",
				"Every human village now keeps a notice board by its well, under its own little roof. Step up to it to read its notices. A hunt asks you to kill a few of a beast that lives near the village. A gathering asks for goods its land gives, such as hides, logs, stone, thatch, ore or fish, and fish you catch on a rod count too. A delivery hands you a parcel to carry to an elder of another village nearby before its time runs out. A board shows three notices (two in a hamlet) and puts up new ones every three days. Notices pay gold, more the deeper you have been, and about one in three adds a potion, a scroll or a runestone. You can carry five at once. They are listed in your journal's notes, the log keeps you posted on them, and a gold coin hangs under a board when a reward waits for you there." ),
		new Entry( 11048, item( ItemSpriteSheet.PARCEL ), "Standing in the villages",
				"Bounties raise your standing in a village: better prices at its traders and friendlier guards.",
				"Every bounty you finish raises your standing in the village that posted it. Once it knows you, its traders take 5% off their prices. That rises to 10% once it trusts you and 15% once it honours you, on top of any thanks for beating off a raid. Its guards greet you as a friend, and once the village trusts you they tell you where the beasts of your hunt were last seen. Elders are now called village elders, so a parcel's elder is easy to find, and anyone in the village points the way to the elder's house." ),
		new Entry( 11048, () -> new FestivalChampionSprite(), "Village festivals",
				"Once a season every human village holds a festival: cheap food, a champion's bout and dancing by lantern light.",
				"Once a season every human village holds a festival from one morning to the next, and you hear of it from up to three sectors away. A maypole crowned with flowers goes up on the well, with bunting and paper lanterns strung to the nearest roofs and lit from dusk to dawn. Two cooks sell pies, bread, roasts and stews at half price by day. The village champion takes on all comers in a friendly bout: talk to him twice to start, and whoever first drops to a third of his health yields, so nobody gets hurt worse. He fights at your level, and beating him wins a good weapon, armor, wand or ring, once per festival. From dusk the villagers dance in two rings round the well while a band plays, unless rain sends everyone indoors." ),
		new Entry( 11048, () -> new DeerSprite(), "Deer herds on the move",
				"In spring and autumn great herds of deer cross the land, with wolves on their trail.",
				"In spring and autumn a herd of twenty to thirty-six deer crosses a region over four days, heading north in spring and south in autumn. You hear its hooves from up to three sectors away, and the world map follows the herd as it moves. The deer graze their way along and scatter if you come too close. Two or three wolves trail the herd and leave you alone unless you get close or hit one, and after dark they run down a straggler at its tail." ),
		new Entry( 11048, item( ItemSpriteSheet.TROPHY_PELT ), "Great beasts roam the wilds",
				"Named great wolves, elder yetis and giant scorpions now roam the land for days at a time.",
				"Now and then a great beast with a name of its own roams a region for eight days: a great wolf on most land, an elder yeti in the snow and a giant scorpion in the desert. Each has four times the health of its kind and hits harder. Villagers within three sectors of it will tell you where it was last seen, and its fresh tracks lead to it. Once you hear of it, see it or find its tracks, the world map marks where it roams. A beast that gets away keeps its wounds. While it roams near a village, that village's notice board posts a hunt for it, paid at the board once you kill it anywhere before its days are over. Killing it drops its trophy, which any merchant pays well for, along with about 250 gold and a good weapon, armor, wand or ring." ),
		new Entry( 11048, item( ItemSpriteSheet.EV_WILDFIRE ), "Wildfires",
				"Hot, dry summer spells can set the surface's woods and meadows ablaze; rain or water puts the fire out.",
				"In hot weather, once half a day has passed without rain, a wildfire can break out in the surface's woods and meadows: a campfire left burning starts one, and so can a tree that lightning struck a day or two before. It spreads for a day or two, burning trees down to stumps and grass to black ground, and its smoke can be seen from far off. Anyone in the flames catches fire, and wild animals run from it. Roads, water, bare ground, villages and the town stop it, and nothing you built, dug or tilled will burn. Rain puts the whole fire out, and a bottle of water poured or thrown on a burning spot puts it out there and keeps the fire off that spot and the four cells around it. A homestead near a fire gets a warning; as the fire passes, it scorches wooden pieces right beside the flames, though it never brings one down, and kills the crops there. Burnt land grows back, with saplings after six days and trees after eighteen, and a burning tree sometimes leaves charcoal. A fire shows on the world map while it burns." ),
		new Entry( 11048, item( ItemSpriteSheet.EV_FLOOD ), "River floods",
				"Long rains in spring and autumn make the rivers flood their low banks.",
				"After days of rain in spring or autumn the rivers flood. For two days shallow water covers their low banks, and roads under it turn to mud, where every step takes a third longer. Crops on the low banks drown; fields on higher ground are safe. When the water drains, mud covers the banks for four days, and crops on that ground grow half again as fast for twelve days. Mud can be dug and tilled like soil. A flood shows on the world map while the water stands." ),
		new Entry( 11048, item( ItemSpriteSheet.EV_ECLIPSE ), "Solar eclipses",
				"At some new moons the midday sun goes dark and night animals come out.",
				"At some new moons there is a solar eclipse. The elders of the nearest village announce it the day before, and they will talk about it if you ask. For about three hours around midday the light drops to dusk, a corona rings the sun, a few stars come out and night animals roam the surface. While the sun is dark, a wand of corruption is half again as strong. An eclipse shows on the world map once it is announced." ),
		new Entry( 11048, () -> new SwampWitchSprite(), "A witch in the swamp",
				"Swamps hide a witch's hut: remedies, bog lanterns, brews from your herbs, curses lifted.",
				"Out in the swamps stands a witch's hut: a little house in a moat of bog water, with a boardwalk to its door. The swamp witch sells what only the swamp makes. Her remedy draws out poison, ooze and parasites, her bog lantern's light burns through the mist, and her wading balm keeps the bog's water from slowing you. Bring her any three herbs, mushrooms or critter parts, from raw meat and hides to vulture feathers, alligator teeth or a critter in a jar, and, for a fee, she brews you a potion. Three of one herb always make that herb's potion, and mushrooms can make it exotic. For 250 gold she lifts a curse. She trades only by day." ),
		new Entry( 11048, () -> new SunkenIdolSprite(), "The sunken shrine",
				"An idol in the bog blesses an offering, and its drowned acolytes rise by night.",
				"Half sunk in the swamps stand the shrines of the bog's old god. Leave 120 gold or a fine item at the idol's feet and the bog's blessing comes over you. No poison, ooze or parasite takes hold of you, and the swamp's water no longer slows you, for longer the finer the gift. The idol takes one offering every three days. Come near after dark and two or three drowned acolytes rise out of the water to guard it, sinking back at sunrise." ),
		new Entry( 11048, item( ItemSpriteSheet.PEARL ), "Tide pools",
				"Rock pools on the beaches: shells and pearls at low tide, crabs and pearl oysters.",
				"On beaches by the sea lie rock pools, and the tide now comes in and goes out twice a day, a little later each day. At low water the sea leaves seashells in the pools, and now and then a pearl, both worth gold to any trader. Whatever is still lying there when the tide comes back, the sea takes back, and the pools refill a little every day. Crabs scuttle among the rocks by day, and now and then a pearl oyster settles in a pool. Prise it open for its pearl, and mind your fingers." ),
		new Entry( 11048, item( ItemSpriteSheet.BOG_LANTERN ), "Mist on the swamps",
				"A low mist lies on the swamps, thickest at dawn, and their water drags at your steps.",
				"The swamps have their own weather. A low mist drifts over them at every hour: a light haze by day that thickens after dusk and lies thickest toward dawn. It cuts your sight, and the sight of whatever stands in it, and counts as fog when it lies thick. A bog lantern's light burns through it. The swamp's water is heavy going: every step into it takes a third longer, unless you fly, have rubbed wading balm into your boots or carry the sunken shrine's blessing." ),
		new Entry( 11048, item( ItemSpriteSheet.DATES ), "Oases in the desert",
				"Deserts hide oases: fresh water, cool shade, date palms, a trader on his rug and deer at dusk.",
				"Some deserts now hide an oasis: a pool of fresh water ringed with grass and date palms, marked in blue on the world map. Its shade and water take 10 degrees off the air (never below 22), so it is the place to shake off the desert's heat, and your empty bottles fill at the pool. Every other day ripe dates drop under a few palms. An oasis trader keeps his rug by the water and sells sand goggles, a desert scarf, dates and empty bottles; he also tells you which way the nearest buried temple lies, if he knows of one. At dusk, while nobody is near the water, a few deer come down to drink." ),
		new Entry( 11048, item( ItemSpriteSheet.SUN_SCARAB ), "Buried temples",
				"Temple tops stick out of the dunes, with short trapped crypts below, mummies, and a statue guarding the Sun Scarab.",
				"The tops of buried temples now stick out of the desert's dunes: carved slabs round a stairwell, gilded obelisks and black jackal statues, each named on the world map with its level. Anyone may go down, no amulet needed. A temple runs 2 to 4 short floors, more trapped than the dungeon's, walked by snakes, skeletons, scorpions, monks and the new mummies, whose grip leaves you weak and whose wrappings burn all too well. On the deepest floor a guardian statue stands still until you strike it; it drops gold, gear and the temple's relic, the Sun Scarab, a new trinket that makes your blows against the undead stronger. A cleared temple flies your flag." ),
		new Entry( 11048, item( ItemSpriteSheet.SAND_GOGGLES ), "Sandstorms",
				"Strong winds over the desert lift sandstorms that cut your sight, slow you and can blind you; goggles or a scarf keep them off.",
				"When the wind blows 10 m/s or more over the desert it now lifts a sandstorm, named on the sundial while it blows on you. Out in the open it shortens how far you and the monsters see (to a quarter in the strongest winds), slows your steps, and now and then gets sand in your eyes and blinds you for a moment. Stand in the lee of anything solid on the side the wind comes from, or go inside a room you built, and it cannot reach you. Sand goggles or a desert scarf in your pack keep it off entirely: oasis traders sell both, and a workbench makes the goggles from a glass pane and leather and weaves the scarf from three bundles of thatch." ),
		new Entry( 11048, () -> new BisonSprite(), "Bison herds on the plains",
				"Bison herds now graze the plains and meadows by day, and charge together when one is struck.",
				"Herds of two to five bison graze the plains and meadows by day. They pay you no mind until you hit one: then every bison within 8 tiles charges you, half again as fast as you move, and a bison that runs at you hits half again as hard and throws you back a tile. The herd calms down once you have been out of its sight for a while. Each bison leaves a hide and 2 mystery meat, and you can rope one and lead it home as you would a deer." ),
		new Entry( 11048, () -> new VultureSprite(), "Camels and vultures in the desert",
				"Camels and vultures now roam the desert by day: camels spit when hit, vultures circle the wounded.",
				"Camels wander the desert by day, alone or two or three together, and amble off when you come close. Hit one and it spits at you, and a spit that lands dazes you for 3 turns; then it makes off. It leaves meat and sometimes a hide, and you can rope it like a deer. Vultures soar overhead. They circle any hero below 60% health, land to eat raw meat left on the ground, and dive on a hero below 30% health until he heals above 40%. Each vulture leaves 1 or 2 vulture feathers, and at a workbench 2 feathers and a plank fletch 5 darts." ),
		new Entry( 11048, item( ItemSpriteSheet.GATOR_TOOTH ), "Alligators and pike in the water",
				"Alligators now lie in wait in swamp pools and drag you into the water; pike hunt the rivers.",
				"Alligators lie in the swamp's pools with only their eyes above the water. Step next to one and it bursts out: its first bite never misses, hits half again as hard and drags you into the water. On land it is slow, and it soon goes back to its pool. It leaves meat, and sometimes a hide and an alligator tooth; at a workbench a tooth and a plank make 2 fishing spears. Pike lurk in the open water of rivers and bite anyone who wades in, swimming twice as fast as you; a fishing spear takes at least half a pike's health." ),
		new Entry( 11048, item( ItemSpriteSheet.BUG_NET ), "The bug net",
				"Catch butterflies, fireflies and the dungeon's small critters in jars with a bug net.",
				"A new bug net catches the small life around you. Swing it at a critter up to three paces away that you can see. On the surface that means butterflies over the meadows on calm, clear days of spring and summer, and fireflies on summer nights and over the swamps. In the dungeon it means the floors' moths, flies, beetles, cockroaches, centipedes, silverfish, spiders, snails, water striders, frogs, newts and lizards. A caught critter goes into a jar: bait for fishing, or let it go again. Critters grow wary. In any one stretch of land the first three you catch in a day come easily, each one after that is harder, and after six the rest keep clear of you until the next day. Make a bug net at a workbench from a plank and a coil of rope, or buy one from a village's seed trader, and sometimes from its food trader." ),
		new Entry( 11048, item( ItemSpriteSheet.FISHING_ROD ), "Fishing",
				"Cast a fishing rod into rivers, lakes, the sea, swamps, cave pools, mountain tarns or a hole in the ice.",
				"Cast a fishing rod into open water up to four paces away, from the bank or from a boat, or cut a hole in the ice right beside you. An earthworm or a critter from a jar goes on the hook. You rest and watch the bobber. It twitches before a bite, and when a fish bites you have three turns to reel it in. Seven fish live in the world's waters, each with its own water, favourite bait, hour, season and weather: brook trout, perch, pike, catfish, mackerel, arctic char and the blind fish of the caves. A raw fish fills you a little. Grill it on a hearth or in any fire, or poach it in a cooking pot, and it fills you much more and heals you a little. Now and then the line brings up an old boot or a sodden purse of coins instead. Make a rod at a workbench from a plank, a coil of rope and iron fittings." ),
		new Entry( 11048, item( ItemSpriteSheet.EARTHWORMS ), "Village fishers and bait",
				"Village fishers buy your fish and sell rods and earthworms, and the shovel turns up worms.",
				"Talk to a fisher at work in a village by the water: he buys every raw fish you carry for half again its worth, and sells fishing rods and earthworms by the handful. Your shovel also turns up earthworms as it tills grass or bare earth, more of them in the rain." ),
		new Entry( 11048, item( ItemSpriteSheet.MESSAGE_BOTTLE ), "Messages in bottles",
				"A message in a bottle fished out of the water marks a buried chest on your world map.",
				"Sometimes a fishing line brings up a bottle with a message inside, mostly out of the sea and the rivers. Read the note under the open sky of the surface: it tells of a cache buried some way off, and your world map marks the spot. Dig there, or right beside it, with a shovel to find a small chest of gold with a ring or a wand, and sometimes a potion." ),
		new Entry( 11048, icon( Icons.DEPTH_CHASM ), "Looking down the pits",
				"Cave pits now show the floor of the cavern below, far down in the dark.",
				"In the Deep Caves, a pit is no longer a black hole. The floor of the slice below shows through it, dimmed and shaded the deeper it lies, under the edge of the floor that drops away into it. A pit over a pool shows the water down there, and where pits line up the view goes further down." ),
		new Entry( 11048, icon( Icons.DEPTH_WATER ), "Shores seen from afar",
				"Water seen from a cliff, or up on top of one, now has shores as it does underfoot.",
				"Water in the land below a mountain's edge, and a tarn on a cliff top seen from below, used to be drawn as flat squares. It now has the same shores as the water you walk beside: rivers, lakes, marsh pools and coasts get their banks of grass, sand, dirt or snow, matching the ground around them, so water seen from a cliff, or up on one, reads as it really lies." ),

		new Entry( 11004, item( ItemSpriteSheet.WORLD_MAP ), "The map's march finds its way",
				"Marching to a waypoint now goes round lakes, bays and ridges instead of pacing in front of them.",
				"Set a waypoint on the world map and the hero now plans a route first: round lakes, bays, ridges and woods, over bridges, and along roads where they are quicker. He follows it window after window and plans again as new ground comes into view or a monster blocks a gap. Where no way on foot reaches the waypoint, such as an island, he walks to the nearest point and says so, and the map tag tries again." ),
		new Entry( 10999, item( ItemSpriteSheet.LOG ), "Wind in the trees",
				"Trees, bushes and tall grass now sway with the wind, the gusts sweeping through the woods.",
				"Out on the surface, trees, bushes and tall grass now move with the wind. A pine's top and an oak's crown sway sideways while their trunks stand still, and bushes and tufts of tall grass sway at the top. Nothing moves in still air, a breeze stirs them a pixel either way, and in a strong wind or a storm the trees lean downwind and bend. The gusts run across the land as a wave, so you can watch them sweep through a forest." ),
		new Entry( 10999, item( ItemSpriteSheet.WAND_LIGHTNING ), "Lightning finds the trees",
				"Storm bolts now strike trees too, and a struck tree burns down from its crown.",
				"In a storm under the open sky, tall trees draw the lightning: when an oak or a pine stands within reach, about half of the bolts strike one of them instead of the open ground. The bolt lands on the tree's crown, which catches fire and burns for several turns in tall flames, embers and a column of smoke before the tree falls to embers and leaves charcoal. A bolt never sets a tree alight in town or beside anyone. Any tree a fire burns now shows its crown alight the same way." ),
		new Entry( 10999, item( ItemSpriteSheet.SEED_SUNGRASS ), "Light and shadow on the land",
				"Cloud shadows drift over the land, sunlit motes hang over meadows and birds cast shadows.",
				"When scattered clouds cross the sky, their shadows now drift over the surface with the wind, across the ground, the trees and everyone on it; there are none under a clear sky, at night, in rain or in fog. On clear or fair days of spring and summer, motes of warm sunlight hang over the grass and drift on the breeze. Crows, gulls and finches cast a small shadow on the ground beneath them that fades as they climb. Falling leaves, dust, ash, fireflies and butterflies now drift the way the wind really blows instead of always to the east." ),
		new Entry( 10999, item( ItemSpriteSheet.TORCH ), "A homestead that breathes",
				"Your lit kiln, forge and hearth smoke, breath shows in the cold, and built pieces drop into place.",
				"A lit kiln, forge or hearth in your homestead, and the coals of a campfire, now send up a gentle column of smoke that leans with the wind. Under the open sky in air below freezing, your hero's breath shows in small puffs, even before the cold sets in, and in co-op you see the other heroes' breath too. Every piece you build now drops into its spot and settles as it lands." ),
		new Entry( 10985, () -> new SkillSprite( new Sanctuary().image() ), "Sanctuary's holy seal",
				"Sanctuary's ground is a calm seal of holy light; Transcendence and Charged Shot look as they used to.",
				"Sanctuary's consecrated ground is now a single seal of holy light on the floor around the cleric: a gold rim, a ring of runes with beads of light between them, an inner ring and a star of light at its heart. It no longer flips or flickers. It breathes gently, and a soft light passes around the ring, brightening each rune in turn. When the circle is consecrated it opens and its runes are written in one after another, walls cut it where they stand, and when it ends it fades away. Raising the ward no longer spins a glyph under your feet, and the runes it raises keep their shapes. Allies healed inside it still show the healing crosses. Transcendence is back to its gold streaks as in version 10924, and Charged Shot's release is again a thin streak of light instead of a thick beam." ),
		new Entry( 10981, () -> new SkillSprite( new RighteousStrikes().image() ), "The holy light leaps again",
				"Righteous Strikes, Retribution and Regeneration look as they did before version 10924.",
				"Righteous Strikes, Retribution and Regeneration are back to the look they had before version 10924. Righteous Strikes' gathered light bursts as a golden star and leaps from enemy to enemy as rays of holy light, coming home to the cleric at mastery. Retribution's great debt bursts on as a ray of light. Regeneration shows the healing crosses as it grows and a green star on a second wind. Gold motes now stream along each ray, light rises off the cleric as the light comes home, and green light rises beside the second wind's crosses." ),
		new Entry( 10981, () -> new SkillSprite( new Spark().image() ), "Colours that mean something",
				"Skill effects take their colours from what they do, and skill bolts fly as dense comets of light.",
				"Every skill effect now takes its colours from what it does: healing is green light with red crosses, blood and rage are crimson, fire is orange, frost is pale cyan, poison is a sickly green, shadow is violet-black, holy light is gold, the arcane is blue-violet, mana is sky blue, storms are white-blue and the huntress's skills are leaf green. The mage's spells no longer share the rogue's lilac. Skill bolts fly as dense comets of light with a bright head, stepping down pixel by pixel as they fade, and pulses start in their own colour instead of a white flash." ),
		new Entry( 10981, () -> new SkillSprite( new ManaShield().image() ), "Wards and spells speak in runes",
				"Spirit Volley throws its rune bolts again, and the mage's wards and spells now show runes.",
				"Spirit Volley throws its purple rune bolts again, and Spirit Armor's ring turns to runes when it is full. Raising a mage's ward locks a ring of mana runes round your feet, and they fade if you step off them. Mana Shield's runes lock in when it is raised and on the side a blow comes from, scatter when it breaks and lock in again when it reforms. Spell Blade writes a rune on the enemy it strikes, Arcane Echo's runes lock round the struck and lift away, Sorcerer's overload spins a ring of runes that bursts outward, and Hex's runes snap shut on the cursed. The cleric's Condemn stamps a holy seal, Sanctuary raises gold runes, Aegis's arc carries two and Litany's verse raises a ring of them; Weapon Bond locks steel runes at the blade. Every cast also shows its own kind: fire for Meteor Call, holy light for Transcendence, steel and earth for the stances, crimson embers for blood and rage, and the other classes' skills glow in their class's own colour." ),
		new Entry( 10981, () -> new SkillSprite( new DoubleStab().image() ), "Links pulled from both ends",
				"Shadow Link draws its bond out of both enemies; drains, rays and spirit arrows carry dense light.",
				"Shadow Link's bond is now drawn out of both enemies: a current of shadow runs from each body into a knot that snaps as it binds. A linked pair stays joined by a thread of shadow with a small cut flickering where it meets, instead of a pink rope, and a lone link shows a violet ring at its feet instead of a target. Blade Bind pulls steel from both blades into a knot the same way. Souls and fear are seen peeling out of the body they leave. Charged Shot looses inside a ray of leaf-green light, Avatar of Light sears and Transcendence's split lance cuts with rays of gold, spirit arrows and holy blades leave a trail of their light, Holy Charge leaves gold dust and True Edge throws sparks. Cinder Trail's orbs trail fire or frost. Madness and terror are crimson, Venom drips from the blade, and Dark Pact is sealed by a ring of blood runes and a ring of mana runes turning the two ways round your feet. Blink crackles with storm light as it casts." ),
		new Entry( 10981, () -> new SkillSprite( new MassHeal().image() ), "Heals look like heals",
				"Heals glow green with red crosses; blood and rage are red, fire orange, mana blue.",
				"Healing is now green light with red crosses. Mass Heal's and Litany's mends flow to each ally as a green ray and land as healing crosses, Healing Prayer's pulse is green, and Skill Sequence's dawn shows the crosses on everyone it mends. Purify sends a short ray of holy light to each ally. Health gained from Soul Drain (once its soul reaches you), Avatar of Light, a shards mark, Sanctuary's ground and Blackout's mended shadows shows the same crosses, only when health really rises. Faith, Meditation, Spirituality and Inner Peace draw blue motes of mana into you when they give mana, Grace's mote of light lands as a bloom of mana, and every mana number is the same blue. Crimson Waltz and Heartseeker are blood red from end to end instead of pink, Ember Arrows burns orange, Frost Arrows glints with frost instead of a mana sparkle, the huntress's stances and Double Shot's mark are leaf green, and Frost Nova throws shards of ice and leaves rime under those it catches." ),
		new Entry( 10981, () -> new SkillSprite( new Aplomb().image() ), "No more falling stars",
				"Skills no longer throw stars off the screen: dazed foes twinkle in place, blades throw sparks.",
				"Skills no longer throw yellow stars that fly off the screen. A foe that is really dazed, dizzy or held now twinkles in place over its head, in the same amber as the game's stun: Aplomb, Dragon Kick, Lunge, Sidestep, Sixth Sense, Piercing Focus, Pirouette, Head Shot, Iron Stance, Last Stand and Scorpion. A boss that Last Stand cannot hold only shudders. Blows that daze no one throw steel sparks, parries, reads and marks glint in steel, and the hero's own successes show his sparkle. The Trumpet's fanfare blesses in holy gold and the foes it holds twinkle like any stunned foe; the Wardrum's frightened foes shudder with fear instead of flashing red alarm marks. Fight Gloves' jabs throw sparks off their metal tips. Accuracy's bullseye flashes in steel, and Second Wind, which restores weapon charges rather than health, now shines in steel instead of a healing green." ),
		new Entry( 10924, () -> new SkillSprite( new ImpalingThrust().image() ), "Impaling Thrust's lance of light",
				"Impaling Thrust no longer slides a spear along the floor: a lance of light thrusts from your hand.",
				"Impaling Thrust used to show an upright spear sliding along the ground, which looked like an item lying there. Now a lance of light thrusts from your hand down the lane at chest height, pierces each enemy in its path with a flash and a few sparks, and pulls back. At +3, the ghostly lances that follow stab once in each tile, one after another, instead of running together into one beam." ),
		new Entry( 10924, () -> new SkillSprite( new WarCry().image() ), "War Cry roars, no alarm",
				"War Cry no longer shows an alarm trap's red marks: rings of force roll out and enemies flinch.",
				"War Cry used the same red brackets as an alarm trap going off, so it looked like a trap had been triggered. Now rings roll out from your feet with lines of force bursting outward, you light up for a moment, and every enemy it reaches shudders and flinches back, shown by a fading double image. At +3 the double images are darker, as the cry saps their strength." ),
		new Entry( 10924, () -> new SkillSprite( new CreepingDread().image() ), "Creeping Dread creeps in",
				"Creeping Dread no longer flashes an alarm and a curse: a violet ring closes in and ink pools at the enemy's feet.",
				"When Creeping Dread frightened an enemy it showed an alarm's red brackets and a curse's dark smoke rising. Now a violet ring closes in on the enemy's feet, ink crawls toward it and pools beneath it, and it shudders. At +3 the fear creeps from that enemy to each one standing beside it, one after another." ),
		new Entry( 10924, () -> new SkillSprite( new DreadHowl().image() ), "The rogue's own shadows",
				"Fear, shadow and soul skills have their own looks instead of curses, chains and wand bolts.",
				"Dread Howl and Demoralize show rings and shudders instead of alarm marks, and maddened enemies get a crimson ring. Hex flies as its own violet bolt instead of a wand's. Shadow Link draws a sagging line of ink instead of ethereal chains, Ambush drives a violet stake of shadow beside the target, and Silent Death and Vanish leave pools of ink. Enemies that lose your trail after Vanish show the usual lost-trail mark. The Stealth decoy is a violet shade of you, and co-op players now see it that way too. Ninja Bomb throws a pellet of ink instead of a bomb, Master Thief's coin flies with a glint, soul skills fly as soft wisps and Summon Skeleton draws its bones together. Aimed Shot pins a shaft of light in the floor, and Double Shot, Bombvoyage and the huntress's stances have their own sparkles." ),
		new Entry( 10924, () -> new SkillSprite( new Banner().image() ), "Warrior and duelist in steel and earth",
				"Warrior and duelist skills no longer borrow stun stars, alarm marks, chains, runestones or a spear on the floor.",
				"Banner plants a standard of light with a gold flag instead of a spear lying on the floor. Firm Hand's stagger is a ring rocking under the enemy's feet instead of the stars of a real stun, so a stagger and a stun no longer look alike. Blade Bind ties you and the enemy with two lines of steel light instead of the Ethereal Chains. Deadfall drops one counterweight on its rope and the rest of the blow comes up from the ground, instead of blast runestones. Undying Will roars in fury instead of flashing alarm marks, and Crimson Waltz is crimson light circling you instead of blood on the floor, since it costs mana, not blood. Rocks became chips of stone thrown up from the ground, forge and electric sparks became steel sparks, and True Edge cuts with a stroke of steel instead of a beam." ),
		new Entry( 10924, () -> new SkillSprite( new SummonCrab().image() ), "Your summons are marked",
				"Your summoned allies now carry two motes in your color, so they never look like hostile monsters.",
				"A summoned rat, crab or skeleton looks just like the monster it copies. Every ally you summon now has two small motes of light in your class color circling over its head, so in a fight you can tell it from the hostile ones. A summon turned against you shows none." ),
		new Entry( 10924, () -> new SkillSprite( new DivineWrath().image() ), "The cleric's holy light",
				"Cleric skills are holy light now: no fire on you, no shield items, no beams between creatures.",
				"Divine Wrath and Fervor no longer look like you or the floor catching fire: they glow with holy motes. Divine Wrath's hallowed ground has its own look, a halo lying on each tile with a crest of light rolling across them, so it no longer matches Sanctuary's circle. Aegis and Shield of the Faithful raise an arc of light on the side the blow comes from, instead of a round shield item and the shielded bubble. Sacred Weapon's swords are blades of holy light standing in the floor instead of the weapon item. Holy Charge, Last Rites, Litany and the other healing and smiting skills use strokes, motes and pillars of light instead of beams from one creature to another, and Grace and Scouring Flame fly holy bolts instead of a wand's. Crusader's Zeal has its own gold cross icon instead of a tinted flame." ),
		new Entry( 10924, () -> new SkillSprite( new ChargedShot().image() ), "The huntress's own arrows",
				"Huntress skills shoot arrows of light and drop the crosshairs, hearts and trap items they borrowed.",
				"Charged Shot marks its lane with a line of dots of light instead of crosshairs like a monster's warning, and releases along the arrow's own path. Arrow Storm looses arrows of light that rain down, Heartseeker beats in crimson instead of showing charm hearts, and Fletching throws feathered darts. Bear Trap throws a steel snare that springs shut, with no stun stars, since nothing is stunned. Wild Call's wolf now lunges and bites in grey light, and Ember and Frost Arrows glow with embers and frost glints instead of looking like you are burning or chilled." ),
		new Entry( 10924, () -> new SkillSprite( new MeteorCall().image() ), "Meteors, storms and arcane",
				"Meteor Call's mark gathers heat instead of red alert specks, and a stone of fire falls instead of a bomb.",
				"Meteor Call's target no longer flashes red alert specks: heat gathers on the tile, with a breathing glow, a ring closing in and embers rising, until the stone falls. It comes down as a burning stone instead of a bomb and strikes with cracks, a scorch, flying chips of stone and a wave of heat; flames appear only where something really burns. The lightning of Spark, Blink and Storm Call is now pale cyan, and Arcane Echo's and Sorcerer's is violet, so it no longer looks like a shock or a wand's bolt. Spark and Wizard's ricochet fly their own bolts, and Mana Shield breaks in a blue flash and ring." ),
		new Entry( 10924, icon( Icons.WARNING ), "A freeze in big fights",
				"Fixed a freeze that could stop the game when something struck in a very busy fight.",
				"When a fight was already full of effects, a strike that tried to throw sparks with no room left for them could get stuck making them forever and freeze the game. It now simply skips the sparks." ),
		new Entry( 10874, () -> { Image i = new Image( Assets.Effects.TEXT_ICONS ); i.frame( FloatingText.iconFilm.get( FloatingText.PHYS_DMG ) ); i.scale.set( 2f ); return i; }, "No black box behind icons",
				"A skill or buff icon on a hit card no longer sits on a black square.",
				"When a skill fired or a buff took hold, its icon on the hit card over the creature sat on a dark square that hid what was behind it. The icons now show on their own, with nothing drawn behind them, on the cards and in the Damage tab's list alike." ),
		new Entry( 10873, () -> { Image i = new Image( Assets.Effects.TEXT_ICONS ); i.frame( FloatingText.iconFilm.get( FloatingText.PHYS_DMG_NO_BLOCK ) ); i.scale.set( 2f ); return i; }, "Falls in the Damage tab",
				"A fall now shows as Fall in the Damage tab, with a line on what it does.",
				"Damage from falling into a chasm showed as \"Something\" in the Damage tab. It now reads Fall, and opening it explains the landing: at least half the health you had left, armor does not stop it, it leaves you crippled and bleeding, and armor with sure footing makes it hurt less. Haunted remains, a falling tree and a cave rift's flare are named and explained the same way. Falls you already took are renamed too." ),
		new Entry( 10872, () -> { Image i = new Image( Assets.Effects.TEXT_ICONS ); i.frame( FloatingText.iconFilm.get( FloatingText.PHYS_DMG ) ); i.scale.set( 2f ); return i; }, "Every hit shows its damage",
				"Hit cards no longer come up blank: every hit shows its damage again.",
				"After the first moments of a fight, most hit cards were drawn empty: a card reused from an earlier hit lost its number, its icon and its small icons, so many hits seemed to show no damage at all. Every card now draws in full. Quick hits that add up on one card flash the number white on each hit, so you see each one land. A number in a busy spot no longer vanishes before you can read it, damage shared through a link that finishes a creature shows its number, a hit on a creature that steps out of sight keeps its card, and damage turned back on an attacker shows once instead of twice." ),
		new Entry( 10872, () -> { Image i = new Image( Assets.Effects.TEXT_ICONS ); i.frame( FloatingText.iconFilm.get( FloatingText.MISS_DODGE ) ); i.scale.set( 2f ); return i; }, "Words became icons",
				"Misses, skill shouts and effects now show as icons on the hit's card instead of floating words.",
				"Fights no longer fill with floating words. A miss shows a card with an icon for a dodge, a block, a parry or a guard, and the reason it missed. A skill that fires puts its own icon on the card of whoever it struck, so a shout like Creeping Dread's becomes its icon, followed by the fear it causes. Effects that land just after a blow join its card, or show as a small card of icons when there is no blow. Immunity, a resisted effect, a monster's rage, a cursed weapon's fuse and a quick reload have their own icons, counts such as fury or stone plates show as an icon with a number, and heals and mana from skills show as a number with their icon. Five effects that had no icon now have one in the buff bar: Gap in the guard, Form read, Pickpocketed, Demoralized and Marked. A small card now shows every icon it carries, not only the first. Every effect is still named in the buff bar and in a monster's window, and the new Damage tab names every icon of your hits." ),
		new Entry( 10872, icon( Icons.DAMAGE ), "Damage tab",
				"The hero window has a Damage tab: your last 100 hits dealt and taken, step by step.",
				"Tap your portrait and open the new Damage tab. It keeps the last 100 hits you dealt and the last 100 you took, misses included, each shown as the card you saw. Open one to see how its number came to be: the roll and every bonus, multiplier, armor and resistance in the order they applied, with the running total ending on the damage done, the chance it had to hit, health and shield before and after, and the buffs both of you had at that moment. A summary on top shows your average, your best or worst hit, your crits, how often you hit or dodged and how much your armor and shields kept off. The history is saved with your game." ),
		new Entry( 10846, () -> { Image i = new Image( Assets.Effects.TEXT_ICONS ); i.frame( FloatingText.iconFilm.get( FloatingText.CRIT ) ); i.scale.set( 2f ); return i; }, "The crit X sits by the damage",
				"A critical hit's red X now lands beside the damage number instead of over the creature.",
				"A critical hit's red X used to strike across the middle of the creature and then sit again beside the damage. It now shows once, right beside the damage number on the hit's card, level with it and at its size, with a short white flash, so the creature stays clear to see. The X itself is simpler too: thin red strokes instead of a boxed X." ),
		new Entry( 10844, item( ItemSpriteSheet.EMPTY_BOTTLE ), "Empty bottles look empty",
				"The empty bottle is now clear glass, with no grey liquid inside.",
				"The empty bottle was drawn with a grey liquid in its bottom, so it looked half full. It is now clear, see-through glass." ),
		new Entry( 10844, icon( Icons.INFO ), "Three descriptions fixed",
				"The slippery, bow fatigue and flail spin descriptions show their numbers again.",
				"The descriptions of being slippery, of bow fatigue and of a spinning flail showed raw codes instead of their numbers. They now read properly." ),
		new Entry( 10844, item( ItemSpriteSheet.BANDOLIER ), "Bottles in the bandolier",
				"The potion bandolier now holds empty bottles too.",
				"Empty bottles now go in the potion bandolier with your potions and bottles of water, so they no longer take up room in your backpack." ),
		new Entry( 10840, item( ItemSpriteSheet.BOTTLE_OF_WATER ), "Pour water",
				"Pour a bottle of water beside you or on yourself: it puts out fire, soaks and leaves a puddle.",
				"A bottle of water can now be poured on a tile beside you, or on yourself, and you keep the bottle. It puts out fire there, soaks whoever stands there and leaves a puddle on bare ground. Thrown, it does the same on the one tile it lands on, instead of flooding everything around. Being soaked now also saves you from the next fire that would set you alight: it only dries you off." ),
		new Entry( 10840, item( ItemSpriteSheet.EMPTY_BOTTLE ), "Potions need bottles",
				"Brewing a potion from seeds takes a bottle, and drinking a potion gives the bottle back.",
				"Three seeds still brew a potion at the alchemy pot, but the pot now takes an empty bottle or a bottle of water from your pack for it. Every potion you drink leaves its empty bottle behind, so the bottles keep coming back to you." ),
		new Entry( 10839, item( ItemSpriteSheet.SWORD ), "Slashes land on their target",
				"A blow's slash, star and other effects now appear on the creature they hit.",
				"A blow's effects were drawn for their first moment half their size down and to the right of where they belong, so a slash often looked like it missed the creature it hit. The slash, the star and every other effect of a hit now appear on their target from the start." ),
		new Entry( 10826, icon( Icons.TARGET ), "One card per hit",
				"A hit now shows one card with its damage and small icons, and its effects one after another.",
				"Every blow now shows one card over whoever it struck: the damage, and above it small icons for what else happened, such as an enchantment that fired (hollow when it was a weapon's vestige), something the weapon's type did, a bonus from a line on your gear, or an effect it left. Quick hits on the same enemy add up on the same card with a count. Each blow plays its main effect first and every other one a moment later and a little higher, so a busy hit no longer piles its effects and words on one spot, and nothing it showed before is left out. Health a blow drains shows on you when it reaches you, and the rival statue's shouts are icons now too." ),
		new Entry( 10826, () -> { Image i = new Image( Assets.Effects.TEXT_ICONS ); i.frame( FloatingText.iconFilm.get( FloatingText.CRIT ) ); i.scale.set( 2f ); return i; }, "A critical hit is a red X",
				"Critical hits show a small red X instead of a word.",
				"A critical hit no longer writes a word over the target: a small red X strikes across it, and the same X sits beside the damage on its card. True Edge's critical hits show it too." ),
		new Entry( 10826, item( ItemSpriteSheet.HAND_AXE ), "Axes, hammers, instruments and whips",
				"Four new weapon types: Woodsman, Quarry, Bard and Lash.",
				"Axes are now Woodsman: each hit on the same enemy splinters its armor, they fell and chop in fewer strokes and sometimes give an extra log, and at alpha every third hit on one enemy knocks it back. Hammers, picks and shovels are Quarry: hits can daze, they break stone and dig in fewer strokes and sometimes bring up one more stone or ore, and at alpha a dazing blow cripples the enemies around. The war hammer, meister hammer and miner's tool now break boulders, and Crom Cruach's axe fells trees. Instruments are Bard: every fourth note plays a chord that blesses you and your allies, then one that frightens nearby enemies, and at alpha it also charms the weakest enemy near you. Whips are Lash: hits from two tiles away deal more and can drag the enemy toward you, and at alpha a hit can knock its grip loose so its next blow is weaker. Flails, ambush blades, fight gloves, the forest dart and the kunai, bolas and small chakram moved to the types that fit them." ),
		new Entry( 10826, item( ItemSpriteSheet.TYPE_SHIFTER ), "Weapon types tuned",
				"Momentum, Reach, Marksman, Gunner and Guard are stronger, and their texts are true.",
				"Momentum now counts from the first hit, peaks at the fourth, and at alpha carries its stacks to the next enemy after a kill. Reach is a flat bonus from two tiles away. Marksman and Gunner reach their full bonus at 5 tiles. Guard softens more of each blow. The Flurry, Wild, Keen, Siphon, Tips and Bulwark descriptions now say exactly what they do. Instruments' songs no longer hurt your allies or bystanders. The greatsword's and royal spork's descriptions are corrected." ),
		new Entry( 10826, item( ItemSpriteSheet.MASTERWORK_CORE ), "Traits",
				"Uncommon gear rolls a trait that fits it; rare and better a trait and a plain bonus.",
				"Lines on weapons and armor are now plain bonuses or traits. A common piece carries a plain bonus, an uncommon piece a trait, and a rare or better piece one of each. Every weapon can roll critical hits or life drain as its trait, and each kind of weapon adds two traits of its own; light and heavy armor each have their own. The catalog in your journal lists the traits each kind can roll. Gear you already own keeps its lines." ),
		new Entry( 10826, item( ItemSpriteSheet.WOODCUTTERS_AXE ), "New weapon traits",
				"Warm grip, slayer, executioner, moonlit, stormborn, defiant, hunter and steady aim.",
				"Warm grip keeps you up to 3 degrees warmer in the cold while you hold it. Slayer deals up to 30% more damage to one family of monsters, named on the weapon: the undead, demons, constructs, elementals, beasts or humanoids. Executioner deals up to 15% more to enemies under half health. Moonlit deals up to 15% more damage and aims truer at night, half that at dusk and dawn, and a little less around noon. Stormborn deals up to 25% more while rain, snow or hail falls on you. Defiant deals up to 30% more while you are under half health. Hunter gives up to a 25% chance that a beast you kill leaves meat. Steady aim takes up to half of the wind's toll off your shots and throws. Masterwork raises them further." ),
		new Entry( 10826, item( ItemSpriteSheet.ARMOR_LEATHER ), "New armor traits",
				"Fleet, hushed, rainproof, cooling, windbreak and sure footing; warmth now fights only the cold.",
				"Light armor can roll fleet (up to 8% quicker steps), hushed (harder to notice, and wet boots make no sound), rainproof (rain takes a few turns to soak you and puddles soak your boots less often) or cooling (up to 5 degrees cooler in the heat). Heavier armor can roll windbreak (up to half the wind's chill), sure footing (falls hurt up to 40% less) or resolve (a better chance to shake off harmful effects). Masterwork raises them further, though fleet stops at 10%. The warmth line on armor now only warms you in the cold, so it no longer adds to the heat in summer." ),
		new Entry( 10730, icon( Icons.INFO ), "Item windows scroll and fold",
				"Long item descriptions now scroll, and their parts fold shut.",
				"An item's window no longer runs off the screen: its text scrolls when it is too long. On gear with a rarity, the description, the rarity and the type each have a header with its icon and name in its colour: the rarity and type open folded, and a tap on a header opens or folds that part. The other rarities and types moved to the journal's catalog: open a weapon, armor, wand, ring or trinket there to see what each rarity and type would give it before you reroll or shift it." ),
		new Entry( 10730, () -> new ItemSprite( ItemSpriteSheet.SWORD, new Shocking().glowing() ), "Enchantments come alive",
				"Every enchantment and glyph now has its own look when it strikes.",
				"Every enchantment, glyph and curse now shows its own effect when it acts: fire licks up the target, frost locks it and cracks, lightning forks to the floor, venom eats into the ground, drains pull health home, wards lock into runes in front of the wearer. The hit's star takes the enchantment's colour, and a blow its enchantment kills ends with a flourish of its own. Stunned creatures show stars circling their heads and charmed ones floating hearts, a curse shows its bite as it turns on you, and co-op partners see all of it too." ),
		new Entry( 10730, () -> new ItemSprite( ItemSpriteSheet.ARMOR_LEATHER, new Brimstone().glowing() ), "Gear that looks enchanted",
				"Enchanted gear shows its magic in your bag, on the floor, in flight and in hand.",
				"An enchanted piece now glows with its enchantment's own colour and motes in your bag and in its item window, and a piece with two enchantments shows them in turn. Enchanted items on the floor glow at night and flare the first time you see them. Thrown weapons and shots trail their magic through the air, and a weapon in hand sheds its magic as you go and lights you up at night." ),
		new Entry( 10730, item( ItemSpriteSheet.STONE_ENCHANT ), "Gaining an enchantment",
				"Enchanting now plays out in the enchantment's own colours and motion.",
				"Scrolls and stones of enchantment, styluses and infusions now show the enchantment being bound into the piece in its own colours and motion, and so does every step at the enchanting pedestal: revealing, weaving, empowering, rerolling and unweaving. Identifying a cursed piece or a vestige shows what it holds, and picking up a piece of enchanted gear for the first time makes it glow." ),
		new Entry( 10730, () -> new ItemSprite( ItemSpriteSheet.SWORD, new Blazing().glowing() ), "Vestigial enchantments",
				"Legendary and exotic weapons and armor carry a faint vestige of another enchantment or glyph.",
				"Every legendary and exotic weapon now carries a vestige: a faint extra enchantment that triggers a fifth to three tenths as often as the real one would, and up to three fifths as often once the weapon is fully masterworked. Legendary and exotic armor carries one too, a vestigial glyph that answers blows at the same rates. A vestige takes no socket at the pedestal and stays silent while the piece carries the same enchantment or glyph for real. At the tempering forge it is the last line to burn out. Legendary and exotic weapons and armor you already own gain one the first time you load your game." ),
		new Entry( 10730, item( ItemSpriteSheet.MASTERWORK_CORE ), "New weapon lines",
				"Weapons can roll critical hits and life drain; guns and bows save ammo and reload.",
				"Five new bonus lines for weapons. Every weapon and thrown weapon can roll a chance to land a critical hit for half again the damage, or a chance to drain a third of a blow back as health. Guns and the bow can roll a chance that a shot spends no ammunition; guns (the flamethrower, laser gun, minigun and technology shotgun) a chance that a reload takes no time; and the Reinforced Flamethrower and Reinforced Laser Gun extra range." ),
		new Entry( 10730, item( ItemSpriteSheet.TYPE_SHIFTER ), "Weapon types reworked",
				"Guns, boomerangs and scythes get perks of their own; heavy throws can be heaved.",
				"Guns get the Gunner perk: shots at enemies three or more tiles away deal more damage and some reloads take no time, and at alpha one shot in five spends no round. Boomerangs get Arc: a throw flies on through more enemies and strikes those in its way back, and at alpha it returns after 2 turns. Sickles and war scythes leave Wild for Reaper: every hit sweeps the other enemies beside you, a carried scythe sometimes doubles the seed of a crop or tuft of tall grass you cut, and at alpha swept enemies bleed; the war scythe now harvests and reaps as the sickle does. Heavy thrown weapons can now be heaved: a two-turn throw for 50% to 150% more damage, with a shockwave at alpha. Heave replaces Impact's bonus against an untouched target. Keen throws of light thrown weapons now fly back to your hand, and alpha ones reach an enemy through walls up to 3 tiles away. Light blades (Ambush) let you sense enemies through walls within 1 to 3 tiles while you hold them." ),
		new Entry( 10730, item( ItemSpriteSheet.FT_T5 ), "Guns and bows use their magic",
				"Gun shots trigger the gun's enchantments; bows fire both of theirs.",
				"Shots from the flamethrower, laser gun, minigun, technology shotgun and arm cannon now trigger the launcher's enchantments, and the bow's arrows trigger both of its enchantments instead of only the first. Bow, flamethrower and laser gun shots now get their weapon's rarity damage and damage lines, and every shot its launcher's accuracy line and armor pierce." ),
		new Entry( 10649, icon( Icons.WARNING ), "Co-op crash fixed",
				"Fixed a crash for a co-op guest arriving out in the world.",
				"Fixed a crash that could close the game for a co-op guest as the world above opened. Crash reports now also say which version crashed, on what device and where in the game, so fixes come faster." ),
		new Entry( 10648, item( ItemSpriteSheet.SCROLL_HOLDER ), "Scholars' shelves",
				"Searched bookshelves give a scroll 8% of the time, and only five useful kinds.",
				"A bookshelf emptied by a search now holds a scroll 8% of the time instead of 10%, but always a scholar's kind: Identify, Remove Curse, Recharging, Transmutation or Magic Mapping." ),
		new Entry( 10646, icon( Icons.LANGS ), "Back to English",
				"This update starts the game in English once; switching language now asks first.",
				"This update starts the game in English once, since Warped is written in English and much of it is not translated yet. You can pick another language again in the settings, and it stays; changing the language now asks you to confirm first." ),
		new Entry( 10646, icon( Icons.MAGNIFY ), "Identifying three times a week",
				"The hermit identifies 3 items free a week; the fortune teller reads 3 a week.",
				"The hermit in his mountain hut now identifies three items for free each week instead of one each day, then charges his usual fee. The town's fortune teller now reads three items a week for her price instead of one a season. Both tell you how many are left this week." ),
		new Entry( 10646, icon( Icons.WARNING ), "A crash fixed",
				"Fixed a crash when a monster picked its target as another one appeared.",
				"Fixed a crash that could close the game while monsters were choosing whom to fight, when a creature appeared or left at the same moment." ),
		new Entry( 10645, item( ItemSpriteSheet.MASTERWORK_CORE ), "Masterwork in five steps",
				"Masterwork is 5 steps of a core each; the last doubles every bonus line.",
				"Masterwork now takes five steps, one core each. Each of the first four lifts every rarity bonus line by 15%, and the fifth, which still needs a legendary or exotic piece, doubles them. A fully masterworked piece stays fully masterworked, and the steps of one partly done keep their place." ),
		new Entry( 10644, item( ItemSpriteSheet.MASTERWORK_CORE ), "Masterwork in three steps",
				"Masterwork is 3 steps of a core each; the last doubles every bonus line.",
				"Masterwork now takes three steps, one core each. The first and the second lift every rarity bonus line by a quarter, and the third, which still needs a legendary or exotic piece, doubles them. Gear masterworked before keeps its place: steps one to five count as the first step, six to nine as the second, and the tenth as the third." ),
		new Entry( 10644, item( ItemSpriteSheet.STYLUS ), "Weaves are not kept",
				"Three weaves left unchosen at the pedestal are lost.",
				"The enchanting pedestal no longer keeps three weaves you paid to see: take one or they are gone, and seeing three more costs 20 again. Closing them unchosen still asks first." ),
		new Entry( 10643, item( ItemSpriteSheet.STYLUS ), "A new enchanting pedestal",
				"The pedestal is remade: socket cards, and 20 energy shows three new weaves.",
				"The enchanting pedestal is remade. Your piece rests in a ring of glyphs in its enchantments' colours, and each of its two sockets is a card: the enchantment or glyph named in its own colour, its level as pips, what it does, and Empower, Reroll and full details at hand. Weaving a new one or rerolling one now costs 20 energy to see three, shown side by side with what each does, and the one you take is free. Leave without taking one and they wait on the piece, free to come back to." ),
		new Entry( 10642, item( ItemSpriteSheet.SWORD ), "Strength lines that work",
				"A strength line takes off 1, or 2 on a good roll, on every weapon and armor.",
				"A bonus line that lowers the strength a piece needs now takes off what it says: 1, or 2 when it rolled at least half. It never reads -0 any more, and the guns, bows, Greataxe and other pieces that ignored the line now get it too." ),
		new Entry( 10642, icon( Icons.ALERT ), "No more stray squares",
				"Fixed the attack button and rarity frames flashing in the wrong place.",
				"Fixed the attack button flashing in the screen's top-left corner when a monster first comes in reach, a rare item's colored frame and sparks flashing at the wrong spot before its slot settled, and stray dots left over the map after watching a Descent Guide demo." ),
		new Entry( 10636, item( ItemSpriteSheet.MASTERY ), "A guide you fill as you play",
				"Descent Guide pages now write themselves as you learn, starting in the dungeon.",
				"The Descent Guide starts empty. Each First Steps page writes itself the first time its lesson comes up: your first level, wand, key, seed, Scroll of Upgrade, gear too heavy for you, or a fight in a doorway. Nothing writes itself until you first go down into the dungeon. Coming back up writes the world above's pages and its word on the road. A day in the dungeon writes Weather & Seasons, unlocking a hero writes Heroes & Classes, and a first building material or builder's satchel writes the homestead's pages. Pages you already read stay." ),
		new Entry( 10636, icon( Icons.JOURNAL ), "A calmer tutorial",
				"The journal button waits until you pick up the guide's first page.",
				"During the tutorial the journal button stays hidden until you pick up the guide's torn first page, and no other page makes it flash first, so pressing it can no longer break the tutorial." ),
		new Entry( 10635, item( ItemSpriteSheet.BOTTLE_OF_WATER ), "Bottles of water",
				"The potion of water is now a bottle of water, always known; fill empty bottles.",
				"The potion of water is now the bottle of water: always known, in a clear bottle of its own. Every shop sells empty bottles five to a stack; fill one at any water you stand in or beside, or in an alchemy pot, for a bottle of water." ),
		new Entry( 10635, item( ItemSpriteSheet.ARMOR_ROGUE ), "Class armor keeps its quality",
				"The crown and the armor kit keep your armor's rarity and type.",
				"Turning your armor into class armor, with the Dwarf King's crown or an armor kit, now keeps its rarity, its type, its bonus lines and its masterwork. Before, class armor came out plain." ),
		new Entry( 10635, item( ItemSpriteSheet.WOODCUTTERS_AXE ), "Walk over stumps",
				"A tap walks onto a stump; hold the tap to chop it out.",
				"Tree stumps no longer get in your way: a tap on one beside you walks onto it. Hold the tap with an axe in your pack to chop it out for one more log, as a tap did before." ),
		new Entry( 10635, item( ItemSpriteSheet.DWARF_HAMMER ), "Builder's tool in the satchel",
				"The builder's satchel now holds the builder's tool.",
				"The builder's tool goes in the builder's satchel now, with the materials and portable chests, instead of your backpack." ),
		new Entry( 10635, item( ItemSpriteSheet.SEED_ICECAP ), "Clearer ice clusters",
				"The Frozen Caves' ice clusters no longer look like open floor.",
				"The ice clusters that block the way in the Frozen Caves are redrawn as dark stone crusted with blue-white ice, outlined and shadowed, so they stand out from the floor around them." ),
		new Entry( 10635, () -> new ChaosMageSprite(), "Chaos mage drops",
				"Chaos mages drop a Potion of Experience 1 time in 50.",
				"A chaos mage used to drop a Potion of Experience every time it died. Now one does 1 time in 50." ),
		new Entry( 10634, icon( Icons.CHANGES ), "Changes by version",
				"The Changes screen lists Warped's updates by version, in tabs.",
				"Warped's updates are no longer one long list. As in Shattered's history, each version has its own square headed by its number, and each major version (v18, v17 and so on) its own tab. The screen opens on the newest; the WPD tab keeps the overview, and SPD leads to Shattered's history." ),
		new Entry( 10633, item( ItemSpriteSheet.SEED_FIREBLOOM ), "No stuck firelight",
				"A fire's glow no longer stays on you after the flames go out.",
				"Sometimes, after burning ended, the fire's light stayed on the hero for good: a still glow on the body and a pool of light at the feet, with no flames. It happened when a burning character moved a long way from one moment to the next, such as a teleport or the open world's view shifting. The glow now stays with its owner wherever it goes and goes out with the fire. The same holds for a torch's light and the other lights a character carries." ),
		new Entry( 10633, WarpedUpdates::litGate, "A portal gate in town",
				"Dolyahaven's square now has a portal gate that is always lit.",
				"A portal gate now stands in Dolyahaven's town square. It is always lit and costs nothing to use. From it you can travel to any lit shop gate you have tapped, and every lit shop gate now lists the town, landing you beside its gate. Each trip costs 150 hunger, as at any gate." ),
		new Entry( 10633, () -> new SkillSprite( new Stealth().image() ), "A double when you spot a foe",
				"The rogue's Stealth double now rises when you spot a new enemy.",
				"Stealth, the rogue's skill: its smoky double no longer pops up whenever some enemy notices you, even one you cannot see. It now rises beside you the moment you spot a new enemy, once per enemy, and never again while that enemy stays in view. An awake enemy hunts the double first; a sleeping one is left asleep." ),
		new Entry( 10633, () -> new TowerSprite(), "One tower for DM-300",
				"DM-300's arena has a single tower now, with half the health.",
				"Only one tower stands beside DM-300 now, instead of two, and it has 130 health instead of about 260. It still prints broken robots and calls the floor's monsters when hit." ),
		new Entry( 10633, item( ItemSpriteSheet.BUILDERS_SATCHEL ), "Tidier bags",
				"Mr Destructo fits the scroll holder; portable chests fit the builder's satchel.",
				"Mr Destructo, switched on or off, now goes in the scroll holder, and portable chests go in the builder's satchel instead of your backpack." ),
		new Entry( 10633, item( ItemSpriteSheet.CHAIN ), "Portals on the ankh chain",
				"The ankh chain now holds every item that takes you somewhere.",
				"Besides ankhs, rings and keys, the ankh chain now holds the books of the dead, the living and the heavens, the ancient coin, the inscribed bone, the conch shell, the forged SanChikarah, the return beacon, Lloyd's beacon and the vault's escape crystal." ),
		new Entry( 10622, () -> new DwarfKingTombSprite(), "Aim at the tomb",
				"The Dwarf King's tomb can now be targeted.",
				"The Dwarf King's tomb now counts as a foe: tapping it attacks it, and wands, thrown weapons and the attack button aim at it. It still never attacks and takes no damage while the king lives." ),
		new Entry( 10621, item( ItemSpriteSheet.TRUMPET ), "Instruments that play",
				"The trumpet, flute and harp play notes as you use them.",
				"The trumpet, the flute and the harp now play a note with every hit, picked at random from a pentatonic scale, so a fight with one plays a little tune. Their special abilities play a run of notes too." ),
		new Entry( 10620, item( ItemSpriteSheet.TENGU_SHOCKER ), "Bigger Tengu toys",
				"The rogue's shocker and fire bomb last longer and end with a blast.",
				"Tengu's Arsenal, the rogue's skill: the shocker now arcs lightning in all eight directions at once, 2 tiles out, for 6 turns instead of 3, then blows up like the smoke bomb. The fire bomb now sits where it lands and keeps setting the ground around it ablaze for 5 turns; at the skill's last level its flames reach 2 tiles out and it blows up at the end." ),
		new Entry( 10619, item( ItemSpriteSheet.CHAIN ), "Keys on the ankh chain",
				"The ankh chain now holds keys of every kind.",
				"Besides ankhs and rings, the ankh chain now holds every kind of key: the ancient keys that open portals to hidden areas and Tengu's hideout, the dungeon's door keys and the skeleton key." ),
		new Entry( 10610, () -> new FortuneTellerFolkSprite(), "One reading a season",
				"The fortune teller now reads one item each season.",
				"The town's fortune teller identifies one item each season, then asks you to come back when the next season begins; the same season a year later counts as a new one. Her price still follows the moon. She no longer reads your whole pack at once." ),
		new Entry( 10609, () -> new MimicSprite(), "No more monster boxes",
				"The monster box is gone; its chests are mimics now.",
				"The monster box, a plain-looking chest that turned into a monster when opened, is gone. The chests that hid one are now mimics, with the mimic's look and tricks. A monster box left unopened in a saved game is a plain chest now, and one already awake is a mimic." ),
		new Entry( 10608, item( ItemSpriteSheet.NORN_GREEN ), "Green stones for everyone",
				"Every hero can now find green Norn Stones.",
				"Gullin used to drop green Norn Stones only for the huntress. Now every hero finds all five colours, so anyone can forge Jupiter's Wraith, the thrown relic, at the temple altar." ),

		new Entry( 10602, () -> new SnakeSprite(), "A living guide",
				"Guide pages show what they name, alive, and act out how things work.",
				"Every Descent Guide page now shows the monsters, items, places, traps, plants, gases and statuses it names, each under the paragraph that names it: monsters idle and strike now and then, items float and glow, fire and gas pour. Tap one to read what the game says about it. Pages that explain how something works act it out in a small looping scene on the game's own tiles and sprites: Goo's charged slam, DM-300's rockfall, Tengu's traps, Yog's beams and fists, the Demon Lord's breath, a gnoll brute's last rage, a spinner's webs, and every lesson of First Steps. Tap a scene to pause it. The page cards on the guide's map show their subject moving too." ),
		new Entry( 10602, item( ItemSpriteSheet.MASTERY ), "The tome is in the guide",
				"The Tome of Dungeon Mastery is now the guide's first chapter.",
				"The Descent Guide opens with a new chapter, First Steps: the tome's 17 pages, rewritten to be true to Warped and open from the start. When the journal button flashes, press it to read the page that fits the moment, right over the game. The tome, its torn pages and its journal tab are gone, and the title screen's journal has one button fewer. Pages you had read stay read. Lore pages no longer wait until you have found every page of the tome: they turn up from the first floor." ),

		new Entry( 10581, item( ItemSpriteSheet.FOLLOWER_ARMOR ), "Redrawn gear",
				"Thirteen items redrawn to match the rest of the game's art.",
				"The ascetic wraps, follower overcoat, performer's jacket, soldier vest and ceramic armor, the arm cannon and its shot, Jupiter's wraith, the bee arrow, the woodcutter's axe, the mason's hammer, the trumpet, the war drum and the cup of coffee have new sprites: proper outlines, light from the top left and real shading, so they sit beside the other items as equals." ),

		new Entry( 10578, item( ItemSpriteSheet.ARTIFACT_BEACON ), "Lloyd's Beacon in the shop",
				"The first shop, on depth 6, now sells a Lloyd's Beacon.",
				"Lloyd's Beacon could not be found in a run, though Tengu, DM-300 and the Dwarf King each give a carried one a level. The shop on depth 6 now sells one: set it somewhere, and come back to that spot whenever you like." ),

		new Entry( 10577, icon( Icons.AUDIO ), "Stronger, adjustable sound",
				"Stereo and room acoustics are much stronger, each with its own slider.",
				"Sounds now pan much harder to the side they come from and fade sooner with distance, and rooms answer back louder: bigger reverb in halls and caverns, stronger echoes, and blows behind a door or the rock come through duller. Settings, Audio has a strength slider (1 to 5) under each switch: 2 is how they sounded before, 4 is the new default." ),

		new Entry( 10576, icon( Icons.DISPLAY_LAND ), "Play on PC",
				"Every release on GitHub now has a jar for Windows, macOS and Linux.",
				"Each release on the game's GitHub page (GabriWar/warpedpd) now carries a desktop build beside the APKs: one jar that runs on Windows, macOS and Linux. Install Java 17 or newer and open it, or run java -jar on it." ),

		new Entry( 10571, icon( Icons.DEPTH ), "Clearer place names",
				"The place name by the stairs icon is crisp and always fits.",
				"The name of the place you are in, under the stairs icon, is drawn in whole pixels so its letters no longer break up, and a long name (a village's, a homestead's) steps down a size or is shortened so it always fits." ),

		new Entry( 10570, () -> new TowerSprite(), "DM-300's towers",
				"The towers in DM-300's arena can be attacked, and are weaker.",
				"The two towers beside DM-300 can now be attacked like any monster. They have less health (about 260) and armor, and print at most two broken robots at a time, less often." ),
		new Entry( 10570, WarpedUpdates::branchStairs, "Branch stairways",
				"The spider nest, temple and frozen halls stairs have their own look.",
				"The stairs into the spider nest are webbed, the temple's are marble and gold, and the frozen halls' are glazed with ice, so none is taken for the floor's stairs down. Coming up out of a branch now puts you back on its own stairs: leaving the smith's mines no longer drops you on the temple's." ),
		new Entry( 10570, icon( Icons.COMPASS ), "A compass for every staircase",
				"Arrows round your portrait point to every staircase, in colour.",
				"The compass round your portrait now has an arrow for every staircase on the floor you have found: gold for stairs down, blue for stairs up, violet into a branch, green back out of one, white to the surface." ),

		new Entry( 10569, item( ItemSpriteSheet.ACORN ), "Planting the land back",
				"Axes clear bushes and stumps; acorns, pine cones and bush seeds grow.",
				"An axe clears a bush, and chops out a stump so it grows back no more. Felling an oak or a pine sometimes drops an acorn or a pine cone, and clearing a bush a bush seed. Plant them in grass or bare earth: a tree grows in 14 days of spring or summer, a bush in 6." ),
		new Entry( 10569, item( ItemSpriteSheet.TORCH ), "Torches in the ground",
				"Set a torch in the ground: it burns for good and keeps animals away.",
				"Out in the world a torch can be placed in the ground beside you. It burns for good, lights the ground round it and keeps wild animals from settling nearby; tap it to take it back. Burnt trees leave charcoal, and the workbench makes torches from charcoal and a plank." ),

		new Entry( 10564, item( ItemSpriteSheet.SEED_ICECAP ), "Frozen water",
				"Ice now frays into water in its own colours.",
				"Frozen pools in the sewers, prison, caves and mines are tinted from their own water, and the frayed edge where ice meets water uses the ice's own colours, with no pale seam." ),

		new Entry( 10563, item( ItemSpriteSheet.BUILDERS_SATCHEL ), "Homesteads",
				"Build anywhere in the open world: walls, roofs, doors and rooms.",
				"Out in the world you can build anywhere: log, plank, stone and brick walls, windows, plain and barred doors, fences, palisades, paths, bridges and five kinds of roof, from a new build menu. Walls and a roof make a room that keeps out wind and snow." ),
		new Entry( 10563, item( ItemSpriteSheet.WOODCUTTERS_AXE ), "Gathering and crafting",
				"Fell trees, quarry stone, dig clay and craft at stations.",
				"Fell trees for logs, break boulders for stone, dig clay and sand, cut thatch, and hunt for hides. Workbench, mason's bench, kiln, hearth, cooking pot, tanning rack, forge and quern turn them into what you build with." ),
		new Entry( 10563, icon( Icons.SLEEP ), "Rooms, hearths and safe sleep",
				"A lit hearth warms a room; a bed in a shut room is never ambushed.",
				"Rooms take a type from what is in them: bedroom, kitchen, workshop, storehouse, greenhouse, shrine. A lit hearth warms a room, and sleeping in a bed in a closed room is safe and leaves you well rested." ),
		new Entry( 10563, icon( Icons.SEED ), "Farms and animals",
				"Farm through the seasons, and rope animals into pens.",
				"Dig farm plots, water them, and grow food through the seasons; a glass roof keeps crops growing in winter. Rope a deer, goat or bunny and lead it into a fenced pen, where it stays." ),
		new Entry( 10563, icon( Icons.TALENT ), "Homes and waystones",
				"Hearthstones make homes; travel between waystones for hunger.",
				"A hearthstone makes a place your home. Homes draw wolves and bandits, so build defences. Touch a settlement's waystone to attune it, and travel between waystones and homes for hunger alone. The safe room is gone: old saves bring its belongings to the town." ),
	};

	/** The entries newer than a version the player last ran, newest first. */
	public static ArrayList<Entry> since( int previousVersion ){
		ArrayList<Entry> out = new ArrayList<>();
		for (Entry e : ALL) if (e.since > previousVersion) out.add( e );
		return out;
	}

	/** The version name a version code shows as: build.gradle's code - 8787, as a.b.c. */
	public static String versionName( int code ){
		int v = code - 8787;
		return v > 0 ? (v / 100) + "." + (v / 10 % 10) + "." + (v % 10) : "3.4.0";
	}

	/** The major version (the a of a.b.c) a version code belongs to. */
	public static int major( int code ){
		return Math.max( 0, code - 8787 ) / 100;
	}

	/** Every major version an update shipped in, newest first. */
	public static ArrayList<Integer> majors(){
		ArrayList<Integer> out = new ArrayList<>();
		for (Entry e : ALL){
			int m = major( e.since );
			if (!out.contains( m )) out.add( m );
		}
		return out;
	}

	/** The updates of the given major versions, newest first, each version in its own square
	 *  headed by its number, as Shattered's own history is laid out. */
	public static void addMajors( ArrayList<ChangeInfo> changeInfos, List<Integer> majors ){
		ChangeInfo version = null;
		int at = -1;
		for (Entry e : ALL){
			if (!majors.contains( major( e.since ) )) continue;
			if (e.since != at){
				at = e.since;
				version = new ChangeInfo( "v" + versionName( at ), true, "" );
				version.hardlight( Window.TITLE_COLOR );
				changeInfos.add( version );
			}
			version.addButton( new ChangeButton( e.icon.get(), e.title, e.body ) );
		}
	}
}
