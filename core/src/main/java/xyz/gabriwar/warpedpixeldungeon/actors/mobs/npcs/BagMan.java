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

package xyz.gabriwar.warpedpixeldungeon.actors.mobs.npcs;

import xyz.gabriwar.warpedpixeldungeon.Chrome;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Belongings;
import xyz.gabriwar.warpedpixeldungeon.items.bags.Bag;
import xyz.gabriwar.warpedpixeldungeon.items.bags.AnkhChain;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.items.bags.FoodPouch;
import xyz.gabriwar.warpedpixeldungeon.items.bags.MagicalHolster;
import xyz.gabriwar.warpedpixeldungeon.items.bags.PotionBandolier;
import xyz.gabriwar.warpedpixeldungeon.items.bags.ScrollHolder;
import xyz.gabriwar.warpedpixeldungeon.items.bags.VelvetPouch;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.scenes.PixelScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSprite;
import xyz.gabriwar.warpedpixeldungeon.sprites.NecromancerSprite;
import xyz.gabriwar.warpedpixeldungeon.ui.RedButton;
import xyz.gabriwar.warpedpixeldungeon.ui.RenderedTextBlock;
import xyz.gabriwar.warpedpixeldungeon.ui.StyledButton;
import xyz.gabriwar.warpedpixeldungeon.ui.Window;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import xyz.gabriwar.warpedpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class BagMan extends NPC {

	{
		spriteClass = NecromancerSprite.class;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	protected boolean act() {

		sprite.turnTo( pos, Dungeon.hero.pos );
		spend( TICK );
		return super.act();
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public void damage(int dmg, Object src) {

	}

	@Override
	public boolean interact(Char c) {
		//the stock is the host's, like the black market's: a remote player is told so instead
		//of getting a dead click
		if (xyz.gabriwar.warpedpixeldungeon.net.NetDialogs.handleNetHero( c, Messages.get(this, "net_trade") )) return true;
		if (c != Dungeon.hero) {
			return true;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndBagShop());
			}
		});
		return true;
	}


	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
	}

	public class WndBagShop extends Window {

		private static final int WIDTH = 120;
		private static final int GAP = 2;

		private static final int ICON_SIZE = 20;
		private static final int ICON_GAP_X = 6;
		private static final int ICON_GAP_Y = 2;

		private float iconTop;

		public WndBagShop() {
			IconTitle title = new IconTitle(sprite(), Messages.titleCase(name()));
			title.setRect(0, 0, WIDTH, 0);
			add(title);

			RenderedTextBlock text = PixelScene.renderTextBlock(
					Messages.get(this, "prompt"), 6);
			text.maxWidth(WIDTH);
			text.setPos(0, title.bottom() + GAP * 2);
			add(text);

			float top = text.bottom() + GAP * 2;
			iconTop = top;

			addBagIcon(Dungeon.hero.belongings.backpack, Belongings.Backpack.class, 0);
			addBagIcon(null, VelvetPouch.class, 1);
			addBagIcon(null, ScrollHolder.class, 2);
			addBagIcon(null, PotionBandolier.class, 3);
			addBagIcon(null, MagicalHolster.class, 4);
			addBagIcon(null, FoodPouch.class, 5);
			addBagIcon(null, AnkhChain.class, 6);

			//two rows: three bags over four
			int iconRows = 2;
			float bottom = top + iconRows * ICON_SIZE + (iconRows - 1) * ICON_GAP_Y;

			resize(WIDTH, (int)Math.ceil(bottom));
		}

		private void addBagIcon(Bag owned,
				Class<? extends Bag> bagClass, int index) {
			Bag actual = owned != null ? owned : findBag(bagClass);
			Bag preview = actual != null
					? actual
					: com.watabou.utils.Reflection.newInstance(bagClass);

			StyledButton button = new StyledButton(
					Chrome.Type.GREY_BUTTON_TR, "") {
				@Override
				protected void onClick() {
					if (actual != null) {
						GameScene.show(new WndBagUpgrade(actual));
					} else {
						GameScene.show(new WndBagUpgrade(bagClass));
					}
				}
			};
			button.icon(new ItemSprite(preview));
			//first row holds three bags, second row four, each row centred on its own
			int row = index < 3 ? 0 : 1;
			int col = row == 0 ? index : index - 3;
			int cols = row == 0 ? 3 : 4;
			float rowWidth = cols * ICON_SIZE + (cols - 1) * ICON_GAP_X;
			button.setRect(
					(WIDTH - rowWidth) / 2f + col * (ICON_SIZE + ICON_GAP_X),
					iconTop + row * (ICON_SIZE + ICON_GAP_Y),
					ICON_SIZE, ICON_SIZE);
			add(button);
		}

		private Bag findBag(Class<? extends Bag> bagClass) {
			for (Bag bag : Dungeon.hero.belongings.getBags()) {
				if (bagClass.isInstance(bag)) {
					return bag;
				}
			}
			return null;
		}
	}

	public class WndBagUpgrade extends Window {

		private static final int WIDTH = 100;
		private static final int BTN_HEIGHT = 15;
		private static final int GAP = 2;

		private final Bag bag;
		private boolean owned;

			public WndBagUpgrade(Bag bag) {
			this.bag = bag;
			this.owned = bag != null;
			build();
		}

		public WndBagUpgrade(Class<? extends Bag> bagClass) {
			this.bag = com.watabou.utils.Reflection.newInstance(bagClass);
			this.owned = false;
			build();
		}

		private void build() {
			IconTitle title = new IconTitle(bag);
			title.setRect(0, 0, WIDTH, 0);
			add(title);

			final int expandPrice = 100 + bag.level*50;
			final int buyPrice = Shopkeeper.sellPrice(bag, Dungeon.hero);
			String text;
			if (owned) {
				text = Messages.get(this, "capacity", bag.capacity());
				if (bag.level >= Bag.MAX_LEVEL) {
					text += "\n" + Messages.get(this, "maxed");
				} else {
					text += "\n" + Messages.get(this, "expand_cost", expandPrice);
				}
			} else {
				text = Messages.get(this, "not_owned")
						+ "\n" + Messages.get(this, "buy_cost", buyPrice);
			}


			RenderedTextBlock info = PixelScene.renderTextBlock(text, 6);
			info.maxWidth(WIDTH);
			info.setPos(0, title.bottom() + GAP * 2);
			add(info);

			float y = info.bottom() + GAP * 2;

			RedButton buy = new RedButton(Messages.get(this, "buy"), 8) {
				@Override
				protected void onClick() {
					if (owned) {
						return;
					}

					if (Dungeon.gold < buyPrice) {
						GLog.w(Messages.get(WndBagUpgrade.class, "no_gold"));
						return;
					}

					if (!bag.collect()) {
						GLog.w(Messages.get(WndBagUpgrade.class, "full"));
						return;
					}

					Dungeon.gold -= buyPrice;
					owned = true;

					refreshWindow();
				}
			};
			buy.setRect(0, y, WIDTH, BTN_HEIGHT);
			buy.enable(!owned);
			add(buy);

			y = buy.bottom() + GAP;

			RedButton expand = new RedButton(Messages.get(this, "expand"), 8) {
				@Override
				protected void onClick() {
					if (!owned) {
						return;
					}
					if (bag.level >= Bag.MAX_LEVEL) {
						GLog.i(Messages.get(WndBagUpgrade.class, "at_max"));
						return;
					}
					if (Dungeon.gold < expandPrice) {
						GLog.w(Messages.get(WndBagUpgrade.class, "no_gold"));
						return;
					}

					Dungeon.gold -= expandPrice;
					bag.upgradeLevel();
					GLog.i(Messages.get(WndBagUpgrade.class, "expanded"));
					refreshWindow();
				}
			};
			expand.setRect(0, y, WIDTH, BTN_HEIGHT);
			expand.enable(owned
					&& bag.level < Bag.MAX_LEVEL
					&& Dungeon.gold >= expandPrice);
			add(expand);

			resize(WIDTH, (int)Math.ceil(expand.bottom()));
		}

		private void refreshWindow() {
			hide();
			GameScene.show(new WndBagUpgrade(bag));
		}

	}
}
