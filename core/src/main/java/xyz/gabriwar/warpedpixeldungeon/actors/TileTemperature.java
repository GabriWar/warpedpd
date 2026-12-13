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

package xyz.gabriwar.warpedpixeldungeon.actors;

import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Fire;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Drenched;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Light;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.SoakedShoes;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.levels.Level;
import xyz.gabriwar.warpedpixeldungeon.levels.Terrain;
import xyz.gabriwar.warpedpixeldungeon.plants.Plant;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

import java.util.Arrays;

/**
 * Per-tile temperature system with persistent heat that decays and diffuses.
 * <p>
 * Blobs deposit heat/cold into Level.tileHeat[] each turn via depositHeat().
 * stepDiffusion() decays heat toward zero and spreads it to neighbors.
 * tileTemp() reads from tileHeat[] for the thermal contribution.
 */
public final class TileTemperature {

    private static final float DECAY_AIR   = 0.85f;  // half-life ~4.3 turns
    private static final float DECAY_WATER = 0.92f;  // half-life ~8.5 turns
    private static final float DIFFUSE_RATE = 0.08f;  // 8% to each non-solid neighbor

    // Water baseline temp (°C). Real groundwater/lakes sit around 12-15°C.
    private static final float WATER_BASELINE  = 13f;
    private static final float WATER_INERTIA   = 0.7f;
    private static final float EMBERS_BONUS    = 25f;
    private static final float ICE_PENALTY     = 8f;
    private static final float FREEZE_TEMP     = 0f;
    private static final float THAW_TEMP       = 5f;
    // At most one third of a phase change per world turn, regardless of heat intensity.
    private static final float MAX_PHASE_STEP = 1f / 3f;
    private static final float PHASE_DEGREES = 60f;
    // Gameplay tile temperatures, not the temperature inside a flame itself.
    private static final float FIRE_TARGET_TEMP = 120f;
    private static final float FROST_TARGET_TEMP = -40f;
    private static final float THERMAL_SHOCK_RATE = 0.85f;
    private static final float WOOL_RUG_BONUS  = 2f;
    // Sitting beside a campfire (embers or open fire within one cell) counts as warm:
    // a wild camp's fire pit keeps a sleeping hero out of hypothermia.
    public static final float CAMPFIRE_WARMTH  = 10f;
    // A torch burning in your hand is not a campfire, but it is a flame you
    // carry: it takes the edge off the cold wherever you walk.
    public static final float TORCH_WARMTH     = 6f;
    public static final float WALL_TORCH_MIN_TEMP = 5f;
    // A COOLING line takes the edge off the heat, never cooling the hero below this.
    public static final float COOLING_FLOOR = 25f;

    // Reusable diffusion buffer — avoids GC pressure from per-turn allocation.
    // Lazily sized to match level.length().
    private static float[] diffBuf = null;
    private static int diffBufLen = 0;

    // Dirty flag: set true by depositHeat, cleared by stepDiffusion.
    // When false and no residual heat exists, stepDiffusion is a no-op.
    private static boolean dirty = false;

    /**
     * Deposits heat (positive) or cold (negative) into a cell's tileHeat.
     */
    public static void depositHeat(int cell, float amount) {
        if (Dungeon.level == null || Dungeon.level.tileHeat == null) return;
        if (cell < 0 || cell >= Dungeon.level.tileHeat.length) return;
        Dungeon.level.tileHeat[cell] += amount;
        dirty = true;
    }

    public static void applyFireHeat(int cell) {
        approachTemperature(cell, FIRE_TARGET_TEMP, true);
    }

    public static void applyFrostCold(int cell) {
        approachTemperature(cell, FROST_TARGET_TEMP, false);
    }

    private static void approachTemperature(int cell, float target, boolean heating) {
        if (Dungeon.level == null || Dungeon.level.tileHeat == null
                || cell < 0 || cell >= Dungeon.level.length()) return;
        //Use the underlying temperature: a torch's minimum displayed warmth must
        //not make frost keep depositing cold against an unreachable display value.
        float gap = target - tileTemp(cell, false);
        if (heating ? gap > 0 : gap < 0) {
            depositHeat(cell, gap * THERMAL_SHOCK_RATE);
        }
    }

    /** Progress once per world turn. Positive progress melts ice; negative freezes water. */
    private static void stepWaterPhases(Level level) {
        if (level != Dungeon.level) return;
        boolean ambient = level.waterCanFreeze();
        boolean frost = level.frostFreezesWater();
        for (int cell = 0; cell < level.length(); cell++) {
            int terrain = level.map[cell];
            boolean freezing = terrain == Terrain.WATER
                    && (ambient || (frost && level.tileHeat[cell] < 0));
            boolean melting = terrain == Terrain.FROZEN_WATER
                    && (level.tileHeat[cell] > 0 || level.iceThawsInAir(cell));
            if (!freezing && !melting) {
                level.waterPhaseProgress[cell] = 0;
                continue;
            }
            float temperature = tileTemp(cell);
            float drive = freezing ? FREEZE_TEMP - temperature : temperature - THAW_TEMP;
            if (drive <= 0) {
                level.waterPhaseProgress[cell] = 0;
                continue;
            }
            float direction = freezing ? -1f : 1f;
            float progress = Math.max(0, direction * level.waterPhaseProgress[cell]);
            progress += Math.min(MAX_PHASE_STEP, drive / PHASE_DEGREES);
            if (progress >= 1f) {
                Level.set(cell, freezing ? Terrain.FROZEN_WATER : Terrain.WATER, level);
                level.waterPhaseProgress[cell] = 0;
                GameScene.updateMap(cell);
            } else {
                level.waterPhaseProgress[cell] = direction * progress;
            }
        }
    }

    /** Keep thermal state attached to world cells when the overworld window scrolls. */
    public static void shift(Level level, int dx, int dy) {
        level.tileHeat = shifted(level.tileHeat, level.width(), level.height(), dx, dy);
        level.waterPhaseProgress = shifted(level.waterPhaseProgress, level.width(), level.height(), dx, dy);
    }

    private static float[] shifted(float[] source, int width, int height, int dx, int dy) {
        float[] result = new float[width * height];
        for (int y = 1; y < height - 1; y++) {
            int oldY = y + dy;
            if (oldY <= 0 || oldY >= height - 1) continue;
            for (int x = 1; x < width - 1; x++) {
                int oldX = x + dx;
                if (oldX > 0 && oldX < width - 1) result[x + y * width] = source[oldX + oldY * width];
            }
        }
        return result;
    }

    /**
     * In-place decay + neighbor diffusion. Called once per hero turn.
     * Only processes cells with non-zero heat and their immediate neighbors.
     */
    public static void stepDiffusion(Level level) {
        if (level == null || level.tileHeat == null) return;
        //Run even without deposited heat: ambient cold and warmth act gradually too.
        stepWaterPhases(level);

        int len = level.length();
        int w = level.width();
        float[] heat = level.tileHeat;

        // Fast exit: if nothing was deposited since last step,
        // scan is still needed for residual heat decay, but only if dirty or
        // we know there's residual heat. We use the dirty flag plus a quick check.
        if (!dirty) {
            // No deposits this turn. Check if any residual heat needs processing.
            // This scan is O(len) but exits early on first non-zero cell.
            boolean anyHeat = false;
            for (int i = 0; i < len; i++) {
                if (heat[i] != 0) { anyHeat = true; break; }
            }
            if (!anyHeat) return;
        }
        dirty = false;

        // Ensure diffusion buffer is correctly sized
        if (diffBuf == null || diffBufLen != len) {
            diffBuf = new float[len];
            diffBufLen = len;
        } else {
            Arrays.fill(diffBuf, 0f);
        }

        // Single pass: decay each non-zero cell and diffuse to neighbors
        int h = level.height();
        for (int i = 0; i < len; i++) {
            if (heat[i] == 0) continue;

            // Decay
            float val = heat[i] * (level.water[i] ? DECAY_WATER : DECAY_AIR);

            // Clamp near-zero
            if (val > -0.1f && val < 0.1f) {
                // Decayed to nothing, don't diffuse
                continue;
            }

            // Diffuse: send 8% to each non-solid neighbor
            int x = i % w;
            int y = i / w;
            float sent = 0;
            for (int offset : PathFinder.NEIGHBOURS8) {
                int n = i + offset;
                int nx = n % w;
                // Bounds check: skip if wrapping around edges or out of map
                if (n < 0 || n >= len) continue;
                if (Math.abs(nx - x) > 1) continue; // prevent row wrapping
                if (!level.solid[n]) {
                    float share = val * DIFFUSE_RATE;
                    diffBuf[n] += share;
                    sent += share;
                }
            }

            // Keep remainder
            diffBuf[i] += val - sent;
        }

        // Swap results back into tileHeat
        System.arraycopy(diffBuf, 0, heat, 0, len);
    }

    /**
     * Returns the temperature in °C at the given cell, incorporating:
     * - ClimateManager ambient (depth-adjusted, seasonal, diurnal), or a built room's air
     *   drawn from it (homestead/Shelter.air)
     * - Water/embers/wool-rug terrain modifiers
     * - Persistent tileHeat (deposited by blobs, decayed by diffusion)
     * - Plant contributions
     */
    public static float tileTemp(int cell) {
        return tileTemp(cell, true);
    }

    private static float tileTemp(int cell, boolean torchWarmth) {
        //a cell of no map of this floor (a hero turn still running against the floor he left) feels the air
        if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return ClimateManager.localTemp();

        // the open air, or the air of a room the hero built round the cell (homestead/Shelter)
        float t = xyz.gabriwar.warpedpixeldungeon.homestead.Shelter.air(Dungeon.level, cell, ClimateManager.localTemp());

        int terrain = Dungeon.level.map[cell];

        if (Dungeon.level.water[cell]) {
            float waterTemp = WATER_BASELINE + (t - WATER_BASELINE) * WATER_INERTIA;
            t = waterTemp;
        }

        if (terrain == Terrain.EMBERS) t += EMBERS_BONUS;
        if (terrain == Terrain.FROZEN_WATER) t -= ICE_PENALTY;
        if (terrain == Terrain.WOOL_RUG) t += WOOL_RUG_BONUS;

        // Plant contributions
        Plant plant = Dungeon.level.plants.get(cell);
        if (plant != null) t += plant.temperatureBonus();
        for (int offset : PathFinder.NEIGHBOURS8) {
            int n = cell + offset;
            if (n >= 0 && n < Dungeon.level.map.length) {
                Plant adj = Dungeon.level.plants.get(n);
                if (adj != null) t += adj.temperatureBonus() * 0.8f;
            }
        }

        // Persistent tile heat from blobs
        if (Dungeon.level.tileHeat != null && cell < Dungeon.level.tileHeat.length) {
            t += Dungeon.level.tileHeat[cell];
        }

        // a hot spring of the peaks (levels/overworld/MountainSites): the ground's own heat, whatever the air
        if (Dungeon.level instanceof xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) {
            t = Math.max(t, ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).springWarmth(cell));
            // an oasis' shade and water: the desert's heat taken off (levels/overworld/Drylands)
            t = ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).oasisAir(cell, t);
            // a volcano's heat over its lava, its scorched ring and its ash (levels/overworld/Volcanoes)
            t = ((xyz.gabriwar.warpedpixeldungeon.levels.overworld.OverworldLevel) Dungeon.level).volcanoAir(cell, t);
        }

        if (torchWarmth && nearWallTorch(cell)) t = Math.max(t, WALL_TORCH_MIN_TEMP);
        return t;
    }

    /** Wall flames rendered by PrisonLevel.addPrisonVisuals, within one tile. */
    public static boolean nearWallTorch(int cell) {
        Level level = Dungeon.level;
        if (level == null || cell < 0 || cell >= level.length()
                || !Assets.Environment.TILES_PRISON.equals(level.tilesTex())) return false;
        int w = level.width();
        int x = cell % w;
        for (int offset : PathFinder.NEIGHBOURS9) {
            int n = cell + offset;
            if (n < 0 || n >= level.length() || Math.abs(n % w - x) > 1) continue;
            if (level.map[n] == Terrain.WALL_DECO) return true;
        }
        return false;
    }

    /**
     * True when the cell or one of its 8 neighbours is a bed of embers or holds
     * open fire. Used for campfire warmth and for drying soaked shoes.
     */
    public static boolean nearFire(int cell) {
        if (Dungeon.level == null) return false;
        int[] map = Dungeon.level.map;
        int w = Dungeon.level.width();
        Fire fire = (Fire) Dungeon.level.blobs.get(Fire.class);
        boolean hasFire = fire != null && fire.volume > 0 && fire.cur != null;
        int x = cell % w;
        for (int offset : PathFinder.NEIGHBOURS9) {
            int n = cell + offset;
            if (n < 0 || n >= map.length) continue;
            if (Math.abs(n % w - x) > 1) continue; // prevent row wrapping
            if (map[n] == Terrain.EMBERS) return true;
            if (hasFire && fire.cur[n] > 0) return true;
        }
        return false;
    }

    /**
     * Like tileTemp() but also applies wind chill (none in a built room: homestead/Shelter), campfire warmth, the given
     * character's Drenched state (wetness makes cold feel worse) and, for the hero
     * on their own cell, the warmth of the armor they wear.
     */
    public static float feelsLikeAt(int cell, Char ch) {
        float t = tileTemp(cell);
        //a cell of no map of this floor: the air, as tileTemp gave it (1 report, 11419: index 77 of 49)
        if (Dungeon.level == null || cell < 0 || cell >= Dungeon.level.length()) return t;
        float wind = ClimateManager.localWindSpeed();
        if (t < 10f && wind > 3f
                && xyz.gabriwar.warpedpixeldungeon.homestead.Shelter.windReaches(Dungeon.level, cell)) {
            // a WINDBREAK line on the hero's armor blocks its share of the chill where he stands
            float windbreak = ch instanceof Hero && cell == ch.pos
                    ? xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.value(((Hero) ch).belongings.armor(),
                            xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine.WINDBREAK)
                    : 0f;
            t -= wind * 0.5f * (1f - windbreak);
        }
        // the embers cell itself already carries EMBERS_BONUS via tileTemp()
        if (Dungeon.level != null && Dungeon.level.map[cell] != Terrain.EMBERS && nearFire(cell)) {
            t += CAMPFIRE_WARMTH;
        }
        if (ch != null && ch.buff(Drenched.class) != null) {
            t -= 5f;
        }
        if (ch != null && ch.buff(SoakedShoes.class) != null) {
            t += SoakedShoes.COLD_PENALTY;
        }
        // heat carried out of a thermal spring (levels/rooms/standard/ThermalSpringRoom):
        // it only ever fights the cold, so it can never tip a warm day into a hot one
        t = xyz.gabriwar.warpedpixeldungeon.actors.buffs.SpringSoak.warm(ch, t);
        if (ch instanceof Hero && cell == ch.pos && ((Hero) ch).belongings.armor != null) {
            t += ((Hero) ch).belongings.armor.thermalOffset();
        }
        // the armor's WARMTH line and the WARM_GRIP line on the weapon in hand only ever fight the
        // cold, as a spring's soak does (the armor's own make keeps its two-sided offset above)
        if (ch instanceof Hero && cell == ch.pos) {
            Hero hero = (Hero) ch;
            float w = xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.value(hero.belongings.armor(),
                    xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine.WARMTH)
                    + xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.value(hero.belongings.weapon(),
                    xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine.WARM_GRIP);
            if (w > 0f && t < xyz.gabriwar.warpedpixeldungeon.actors.buffs.SpringSoak.COMFORT) {
                t = Math.min(xyz.gabriwar.warpedpixeldungeon.actors.buffs.SpringSoak.COMFORT, t + w);
            }
        }
        // the flame you carry warms the cell you stand in - a magical glow does not
        if (ch != null && cell == ch.pos) {
            Light light = ch.buff(Light.class);
            if (light != null && light.flame) t += TORCH_WARMTH;
        }
        // a COOLING line on the armor only ever fights the heat, and never past 25°C
        if (ch instanceof Hero && cell == ch.pos) {
            float c = xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality.value(((Hero) ch).belongings.armor(),
                    xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine.COOLING);
            if (c > 0f && t > COOLING_FLOOR) t = Math.max(COOLING_FLOOR, t - c);
        }
        //The fixture provides a small refuge even with wind chill or wet clothes.
        if (nearWallTorch(cell)) t = Math.max(t, WALL_TORCH_MIN_TEMP);
        return t;
    }

    /** Convenience overload that checks the hero's Drenched state. */
    public static float feelsLikeAt(int cell) {
        return feelsLikeAt(cell, Dungeon.hero);
    }
}
