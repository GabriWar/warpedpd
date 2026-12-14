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

import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.OptionSlider;
import xyz.gabriwar.warpedpixeldungeon.ui.RedButton;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;

/**
 * How many of a stack to drop or throw (Item.execute): a slider from one to the whole stack,
 * the verb's button, all of it, or nothing.
 */
public abstract class WndHowMany extends Window {

	private static final int WIDTH      = 120;
	private static final int BTN_HEIGHT = 18;
	private static final float GAP      = 2;

	/** @param verb "drop" or "throw": the button's word and the slider's title */
	public WndHowMany( Item item, String verb ) {

		super();

		IconTitle titlebar = new IconTitle();
		titlebar.icon( new ItemSprite( item ) );
		titlebar.label( Messages.titleCase( item.name() ) );
		titlebar.setRect( 0, 0, WIDTH, 0 );
		add( titlebar );

		final int max = item.quantity();
		final String title = "title_" + verb;
		final OptionSlider slider = new OptionSlider( Messages.get( WndHowMany.class, title, max ),
				"1", Integer.toString( max ), 1, max ) {
			@Override
			protected void onChange() {
				setTitle( Messages.get( WndHowMany.class, title, getSelectedValue() ) );
			}
		};
		slider.setRect( 0, titlebar.bottom() + GAP, WIDTH, 24 );
		slider.setSelectedValue( max );
		add( slider );

		float bw = (WIDTH - 2 * GAP) / 3f;
		RedButton btnSome = new RedButton( Messages.get( WndHowMany.class, verb ) ) {
			@Override
			protected void onClick() {
				hide();
				onPick( slider.getSelectedValue() );
			}
		};
		btnSome.setRect( 0, slider.bottom() + GAP * 2, bw, BTN_HEIGHT );
		add( btnSome );

		RedButton btnAll = new RedButton( Messages.get( WndHowMany.class, "all" ) ) {
			@Override
			protected void onClick() {
				hide();
				onPick( max );
			}
		};
		btnAll.setRect( btnSome.right() + GAP, btnSome.top(), bw, BTN_HEIGHT );
		add( btnAll );

		RedButton btnCancel = new RedButton( Messages.get( WndHowMany.class, "cancel" ) ) {
			@Override
			protected void onClick() {
				hide();
			}
		};
		btnCancel.setRect( btnAll.right() + GAP, btnSome.top(), bw, BTN_HEIGHT );
		add( btnCancel );

		resize( WIDTH, (int) btnSome.bottom() );
	}

	/** the amount chosen, from one to the whole stack */
	protected abstract void onPick( int amount );
}
