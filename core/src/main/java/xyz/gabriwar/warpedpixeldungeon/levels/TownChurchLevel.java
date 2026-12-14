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

package xyz.gabriwar.warpedpixeldungeon.levels;

import xyz.gabriwar.warpedpixeldungeon.actors.blobs.Alter;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.EnchantingStation;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs.town.Bishop;
import xyz.gabriwar.warpedpixeldungeon.tiles.CustomTilemap;
import xyz.gabriwar.warpedpixeldungeon.tiles.TownInteriors;

//Remixed PD's church interior, reached from the town square.
public class TownChurchLevel extends TownInteriorLevel {

	@Override protected int[] terrain()      { return TownInteriors.churchMap(); }
	@Override protected int mapWidth()       { return TownInteriors.CHURCH_W; }
	@Override protected int mapHeight()      { return TownInteriors.CHURCH_H; }
	@Override protected int entranceCell()   { return TownInteriors.CHURCH_ENTRANCE; }

	@Override
	protected CustomTilemap[] groundLayers() {
		return new CustomTilemap[]{
				new TownInteriors.ChurchBase(),
				new TownInteriors.ChurchDeco(),
				new TownInteriors.ChurchDeco2() };
	}

	@Override
	protected CustomTilemap roofLayer() {
		return new TownInteriors.ChurchRoof();
	}

	@Override
	public Object[][] folk() {
		return new Object[][]{ { Bishop.class, 71 } };
	}

	//the enchanting pedestal stands on the altar dais beside the bishop. Not folk:
	//it never commutes, and TownCommute would leave it stranded at the door
	private static final int PEDESTAL = 73;

	//the norn-stone altar, on the dais across the bishop from the pedestal: three stones
	//dropped on it forge a relic weapon (Alter). It used to stand out on the town's east side
	public static final int NORN_ALTAR = 69;

	@Override
	protected boolean build() {
		super.build();
		seedAltar();
		return true;
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		place( new EnchantingStation(), PEDESTAL );
	}

	@Override
	public void restoreFromBundle( com.watabou.utils.Bundle bundle ) {
		super.restoreFromBundle( bundle );
		//older saves: the altar stood in the town, out on the world
		if (blobs.get( Alter.class ) == null) seedAltar();
		//older saves: the pedestal used to stand in the town square
		for (Mob m : mobs) if (m instanceof EnchantingStation) return;
		place( new EnchantingStation(), PEDESTAL );
	}

	private void seedAltar() {
		Alter alter = new Alter();
		alter.seed( this, NORN_ALTAR, 1 );
		blobs.put( Alter.class, alter );
	}

	@Override
	public void pressCell( int cell ) {
		if (cell == NORN_ALTAR) Alter.transmute( cell );
		super.pressCell( cell );
	}
}
