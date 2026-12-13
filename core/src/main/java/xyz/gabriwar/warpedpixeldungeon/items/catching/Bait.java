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

/**
 * What a fish is offered on the hook (FishingRod): a worm dug from the soil (Earthworm), a crawling
 * grub (a beetle, a roach, a spider, a snail in a jar), a winged insect (a butterfly, a moth, a fly),
 * a live frog, newt or lizard, a glowing one (a firefly, an ember beetle) whose light draws the
 * fish of the dark, or a magma grub dug out of a volcano's scorched ground (MagmaGrub), which the
 * lava does not burn and which little else cares for. Every fish has its favourites (FishSpecies).
 * Saved by name.
 */
public enum Bait {
	WORM, GRUB, FLY, LIVE, GLOW, MAGMA
}
