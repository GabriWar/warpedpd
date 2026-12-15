/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Rat King Adventure, Copyright (C) 2023-2026 Trashbox Bobylev, GPL-3.0-or-later.
 * Ported from Rat King Adventure (com.zrp200.rkpd2.sprites.RatKingBossSprite).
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

package xyz.gabriwar.warpedpixeldungeon.sprites;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.RatKingBoss;
import xyz.gabriwar.warpedpixeldungeon.items.Item;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;

/**
 * Five forms, one sheet: each phase is a block of 16 frames (idle 4, attack 4, die 4, zap/operate
 * reuse them). The sheet is Assets.Sprites.RATKINGBOSS, Rat King Adventure's own five-form boss art.
 */
public class RatKingBossSprite extends CharSprite {

    private int cellToAttack;

    public RatKingBossSprite() {
        super();

        texture( Assets.Sprites.RATKINGBOSS );

        changeSprite(0);
    }

    public void changeSprite(int phase) {
        TextureFilm film = new TextureFilm( texture, 16, 17 );
        //the sheet is 256x85: five 16x17-frame forms, one per phase (0 emperor .. 4 sniper)
        int offset = Math.min(4, Math.max(0, phase)) * 16;

        idle = new Animation( 2, true );
        idle.frames( film, offset+0, offset+0, offset+0, offset+1 );

        run = new Animation( 10, true );
        run.frames( film, offset+6, offset+7, offset+8, offset+9, offset+10 );

        attack = new Animation( 15, false );
        attack.frames( film, offset+2, offset+3, offset+4, offset+5, offset+0 );

        die = new Animation( 10, false );
        die.frames( film, offset+11,offset+12,offset+13,offset+14 );

        zap = attack.clone();

        operate = new Animation( 8, false );
        operate.frames( film, offset+2,offset+6,offset+2,offset+6);

        play( idle );
    }

    @Override
    public void link(Char ch) {
        super.link(ch);
        changeSprite(((RatKingBoss)ch).phase);
    }

    @Override
    public void update() {
        super.update();
        if (ch != null) {
            if (ch.HP < ch.HT * 0.5f){
                if (parent != null && aura == null) aura(0xFFFF00, 8);
            }
            if (((RatKingBoss) ch).phase3()){
                hardlight(0xFFFF00);
            }
            //the arena takes the colour of his current shape (RKA's battlefield filter)
            GameScene.tint(phaseColor(((RatKingBoss) ch).phase));
        }
    }

    @Override
    public void kill() {
        //he was the only thing washing the arena, so take it with him
        GameScene.tint(0);
        super.kill();
    }

    public void zap( int cell ) {
        turnTo( ch.pos, cell );
        play( zap );
        cellToAttack = cell;
    }

    @Override
    public void onComplete( Animation anim ) {
        if (anim == zap && ch != null && ((RatKingBoss)ch).phase == RatKingBoss.SNIPER) {
            idle();

            ((MissileSprite) parent.recycle( MissileSprite.class )).
                    reset( this, cellToAttack, new ScorpioShot(), new Callback() {
                        @Override
                        public void call() {
                            ((RatKingBoss)ch).onZapComplete();
                        }
                    } );
        } else {
            super.onComplete( anim );
        }
    }

    public class ScorpioShot extends Item {
        {
            image = ItemSpriteSheet.SHURIKEN;
        }
    }

    public static int phaseColor(int phase){
        switch (phase){
            case RatKingBoss.GLADIATOR:
                return 0xff667f;
            case RatKingBoss.BATTLEMAGE:
                return 0x5ce6cf;
            case RatKingBoss.ASSASSIN:
                return 0x060803;
            case RatKingBoss.SNIPER:
                return 0xb8e65c;
            default:
                return 0x000000;
        }
    }
}
