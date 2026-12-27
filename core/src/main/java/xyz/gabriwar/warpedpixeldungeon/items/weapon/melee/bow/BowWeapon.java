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

package xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.bow;

import xyz.gabriwar.warpedpixeldungeon.Assets;
import xyz.gabriwar.warpedpixeldungeon.Dungeon;
import xyz.gabriwar.warpedpixeldungeon.actors.Actor;
import xyz.gabriwar.warpedpixeldungeon.actors.Char;
import xyz.gabriwar.warpedpixeldungeon.actors.ClimateManager;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.Buff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.CounterBuff;
import xyz.gabriwar.warpedpixeldungeon.actors.buffs.GreaterHaste;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.Hero;
import xyz.gabriwar.warpedpixeldungeon.actors.hero.HeroClass;
import xyz.gabriwar.warpedpixeldungeon.actors.mobs.Mob;
import xyz.gabriwar.warpedpixeldungeon.audio.SpatialSound;
import xyz.gabriwar.warpedpixeldungeon.items.ArrowItem;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.Quality;
import xyz.gabriwar.warpedpixeldungeon.items.rarity.RarityLine;
import xyz.gabriwar.warpedpixeldungeon.items.rings.RingOfSharpshooting;
import xyz.gabriwar.warpedpixeldungeon.items.wands.WandOfBlastWave;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.Weapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.SpiritBow;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.melee.MeleeWeapon;
import xyz.gabriwar.warpedpixeldungeon.items.weapon.missiles.DisposableMissileWeapon;
import xyz.gabriwar.warpedpixeldungeon.mechanics.Ballistica;
import xyz.gabriwar.warpedpixeldungeon.messages.Messages;
import xyz.gabriwar.warpedpixeldungeon.scenes.CellSelector;
import xyz.gabriwar.warpedpixeldungeon.scenes.GameScene;
import xyz.gabriwar.warpedpixeldungeon.sprites.ItemSpriteSheet;
import xyz.gabriwar.warpedpixeldungeon.ui.BuffIndicator;
import xyz.gabriwar.warpedpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class BowWeapon extends MeleeWeapon {

    public static final String AC_SHOOT		= "SHOOT";

    {
        defaultAction = AC_SHOOT;
        usesTargeting = true;
    }

    private static final int MAX_SHOTS = 3;

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (isEquipped( hero )) {
            actions.add(AC_SHOOT);
        }
        return actions;
    }

    @Override
    public int max(int lvl) {
        return 2+tier()
                +lvl;
    }

    public int arrowMin() {
        return arrowMin(this.buffedLvl());
    }

    //the arrow's damage with the bow's rarity worked in, as the window prints it
    public int arrowMin(int lvl) {
        int damage;
        if (Dungeon.hero != null) {
            damage = tier()
                    + lvl
                    + RingOfSharpshooting.levelDamageBonus(Dungeon.hero);
        } else {
            damage = tier()
                    + lvl;
        }
        return Quality.scale(this, RarityLine.DAMAGE_MIN, damage);
    }

    public int arrowMax(int lvl) {
        int damage;
        if (Dungeon.hero != null) {
            damage = 4*(tier()+1)
                    + lvl*(tier()+1)
                    + RingOfSharpshooting.levelDamageBonus(Dungeon.hero);
        } else {
            damage = 4*(tier()+1) +
                    lvl*(tier()+1);
        }
        return Quality.scale(this, RarityLine.DAMAGE_MAX, damage);
    }

    public int arrowMax() {
        return arrowMax(this.buffedLvl());
    }

    public int arrowDamage() {
        int damage = Random.NormalIntRange(arrowMin(), arrowMax());

        damage = augment.damageFactor(damage);  //증강에 따라 변화하는 효과
        return damage;
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        //적과 근접한 상태에서 공격 시 40% 확률로, 혹은 기습 공격 시 적을 2타일 밀쳐냄
        if (Dungeon.level.adjacent(attacker.pos, defender.pos)
                && ((defender instanceof Mob && ((Mob) defender).surprisedBy(attacker)) || Random.Float() < 0.4f)) {
            pushEnemy(this, attacker, defender, 2);
        }
        return super.proc(attacker, defender, damage);
    }

    @Override
    public boolean doPickUp(Hero hero, int pos) {
        return super.doPickUp(hero, pos);
    }

    @Override
    public String info() {
        String info = super.info();
        //근접 무기의 설명을 모두 가져옴, 여기에서 할 것은 근접 무기의 설명에 추가로 생기는 문장을 더하는 것
        if (levelKnown) { //감정되어 있을 때
            info += "\n\n" + Messages.get(this, "bow_desc",
                    augment.damageFactor(arrowMin(buffedLvl())), augment.damageFactor(arrowMax(buffedLvl())));
        } else { //감정되어 있지 않을 때
            info += "\n\n" + Messages.get(this, "bow_typical_desc",
                    augment.damageFactor(arrowMin(0)), augment.damageFactor(arrowMax(0)));
        }

        return info;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_SHOOT)) {
            if (!isEquipped( hero )) {
                usesTargeting = false;
                GLog.w(Messages.get(this, "not_equipped"));
            } else {
                if (Dungeon.bullet <= 0) {
                    usesTargeting = false;
                    GLog.w(Messages.get(this, "no_arrow"));
                } else {
                    usesTargeting = true;
                    curUser = hero;
                    curItem = this;
                    GameScene.selectCell(shooter);
                }
            }
        }
    }

    protected void duelistAbility( Hero hero, Integer target ){
        if (hero.buff(PenetrationShotBuff.class) != null) {
            GLog.w(Messages.get(this, "already_used"));
            return;
        }

        beforeAbilityUsed(hero, null);

        hero.sprite.operate(hero.pos);
        hero.spendAndNext(0);
        Buff.affect(hero, PenetrationShotBuff.class);
        SpatialSound.play(Assets.Sounds.MISS, hero);

        afterAbilityUsed(hero);
    }

    @Override
    public String abilityInfo() {
        int lvl = levelKnown ? buffedLvl() : 0;
        int min = arrowMin(lvl) + lvl + Math.round(arrowMin(lvl)*(7-tier())*0.1f);
        int max = arrowMax(lvl) + lvl + Math.round(arrowMax(lvl)*(7-tier())*0.1f);
        if (levelKnown){
            return Messages.get(this, "ability_desc", augment.damageFactor(min), augment.damageFactor(max));
        } else {
            return Messages.get(this, "typical_ability_desc", augment.damageFactor(min), augment.damageFactor(max));
        }
    }

    public Arrow knockArrow(){
        Arrow arrow = new Arrow();
        arrow.reset(this);
        return arrow;
    }

    @Override
    public int targetingPos(Hero user, int dst) {
        return knockArrow().targetingPos(user, dst);
    }

    public static class Arrow extends DisposableMissileWeapon {
        {
            image = ItemSpriteSheet.NORMAL_ARROW;
            hitSound = Assets.Sounds.HIT_ARROW;
        }

        @Override
        public int min() {
            return bow().arrowMin();
        }

        @Override
        public int min(int lvl) {
            return bow().arrowMin(lvl);
        }

        @Override
        public int max() {
            return bow().arrowMax();
        }

        @Override
        public int max(int lvl) {
            return bow().arrowMax(lvl);
        }

        private BowWeapon arrowFrom;

        //an arrow made without a bow (put on a floor as loot, not knocked) reads a plain bow's
        //numbers; it read null and the loot button crashed (1 report, 11370: NPE in STRReq)
        private BowWeapon bow() {
            if (arrowFrom == null) arrowFrom = new Bow();
            return arrowFrom;
        }
        public boolean useBullet = true;

        //the arrow fires both of the bow's enchantments and counts its rarity
        @Override
        public Weapon magicSource() {
            return bow();
        }
        public boolean isBurst = false;

        private static final String ARROW_FROM = "arrowFrom";
        private static final String USE_BULLET = "useBullet";
        private static final String IS_BURST = "isBurst";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);

            bundle.put(ARROW_FROM, arrowFrom);
            bundle.put(USE_BULLET, useBullet);
            bundle.put(IS_BURST, isBurst);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);

            arrowFrom = (BowWeapon) bundle.get(ARROW_FROM);
            useBullet = bundle.getBoolean(USE_BULLET);
            isBurst = bundle.getBoolean(IS_BURST);
        }

        public void reset(BowWeapon bow) {
            arrowFrom = bow;
            this.enchantment = bow.enchantment;
            this.augment = bow.augment;
            this.masteryPotionBonus = bow.masteryPotionBonus;
            this.tier = bow.tier();
        }

        @Override
        public int proc(Char attacker, Char defender, int damage) {
            //the quiver infuses every missile now, handled once in MissileWeapon.proc
            return super.proc(attacker, defender, damage);
        }

        @Override
        public int buffedLvl(){
            return bow().buffedLvl();
        }

        @Override
        public int damageRoll(Char owner) {
            int damage = bow().arrowDamage();
            if (owner instanceof Hero) {
                Hero hero = (Hero)owner;
                Char enemy = hero.attackTarget();
                if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
                    //deals 50% toward max to max on surprise, instead of min to max.
                    int diff = bow().arrowMax() - bow().arrowMin();
                    damage = augment.damageFactor(Hero.heroDamageIntRange(
                            bow().arrowMin() + Math.round(diff*(3/(3f+tier))), //75%, 60%, 50%, 43%, 38% toward max
                            bow().arrowMax()));
                    int exStr = hero.STR() - STRReq();
                    if (exStr > 0) {
                        damage += Hero.heroDamageIntRange(0, exStr);
                    }
                }

                if (hero.buff(PenetrationShotBuff.class) != null) {
                    damage = hero.buff(PenetrationShotBuff.class).proc(damage, this.buffedLvl(), this.tier);
                    SpatialSound.play(Assets.Sounds.HIT_STRONG, hero);
                }

                if (hero.buff(BowFatigue.class) != null) {
                    damage = hero.buff(BowFatigue.class).damage(damage);
                }

                // Wind: very subtle tail/headwind damage modifier (±8 % max)
                if (enemy != null) {
                    damage = Math.round(damage * ClimateManager.windProjectileFactor(
                            owner.pos, enemy.pos, true));
                }
            }
            return damage;
        }

        @Override
        public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {

            return bow().hasEnchant(type, owner);
        }

        @Override
        public float delayFactor(Char owner) {
            return bow().delayFactor(owner);
        }

        @Override
        public float accuracyFactor(Char owner, Char target) {
            if (owner.buff(PenetrationShotBuff.class) != null) return Float.POSITIVE_INFINITY;

            float ACC = bow().accuracyFactor(owner, target);


            return ACC;
        }

        @Override
        public int STRReq() {
            return bow().STRReq();
        }

        private float arrowPinChance() {
            float chance = 0.25f;
            return chance;
        }

        @Override
        protected void onThrow(int cell) {
            Char enemy = Actor.findChar( cell );
            if (enemy != null && !(enemy instanceof Hero)) {
                if (curUser.shoot( enemy, this )) {
                    if (Random.Float() < arrowPinChance()) {
                        if (enemy.isAlive()) {
                            Buff.affect(enemy, ArrowAttached.class).hit();
                        } else {
                            dropArrow(cell);
                        }
                    }
                } else {
                    if (Random.Float() < arrowPinChance()) {
                        dropArrow(cell);
                    }
                }
            }

            if (enemy == null || enemy instanceof Hero) {
                if (Random.Float() < arrowPinChance()) {
                    dropArrow(cell);
                }
            }


            onShoot();
        }

        public void dropArrow(int cell) {
            Dungeon.level.drop(new ArrowItem(), cell).sprite.drop(cell);
        }

        public void onShoot() {
            //an AMMO line's spared arrow
            if (useBullet && !Quality.rollSpareAmmo(bow(), curUser)) Dungeon.bullet--;

            if (Dungeon.hero.buff(PenetrationShotBuff.class) != null) {
                Dungeon.hero.buff(PenetrationShotBuff.class).detach();
            }

            Buff.affect(Dungeon.hero, BowFatigue.class).countUp(1);

            updateQuickslot();
        }

        @Override
        public void throwSound(Char thrower) {
            SpatialSound.play( Assets.Sounds.ATK_SPIRITBOW, thrower, 1, Random.Float(0.87f, 1.15f) );
        }

        @Override
        public void cast(final Hero user, int dst) {
            super.cast(user, dst);
        }
    }

    private CellSelector.Listener shooter = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {
            if (target != null) {
                if (target == curUser.pos) {
                    if (Dungeon.hero.heroClass == HeroClass.DUELIST && Dungeon.hero.buff(Charger.class) != null) {
                        Charger charger = Dungeon.hero.buff(Charger.class);
                        if (charger.charges >= 1) {
                            duelistAbility(Dungeon.hero, target);
                        } else {
                            GLog.w(Messages.get(MeleeWeapon.class, "ability_no_charge"));
                        }
                    }
                } else {
                    knockArrow().cast(curUser, target);
                }
            }
        }
        @Override
        public String prompt() {
            return Messages.get(SpiritBow.class, "prompt");
        }
    };

    public static class ArrowAttached extends Buff {
        {
            type = buffType.NEUTRAL;
        }

        public static final float DURATION = 50f;

        int arrows = 0;
        float left;

        public void hit() {
            arrows++;
            left = DURATION;

        }

        @Override
        public boolean act() {
            left-=TICK;
            spend(TICK);
            if (left <= 0) {
                detach();
            }
            return true;
        }

        private final String ARROWS = "arrows";
        private final String LEFT = "left";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put(ARROWS, arrows);
            bundle.put(LEFT, left);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            arrows = bundle.getInt(ARROWS);
            left = bundle.getFloat(LEFT);
        }

        @Override
        public int icon() {
            return BuffIndicator.ARROW_ATTACHED;
        }

        @Override
        public float iconFadePercent() {
            return (DURATION-left)/DURATION;
        }

        @Override
        public void detach() {
            super.detach();
            Dungeon.level.drop(new ArrowItem().quantity(arrows), target.pos).sprite.drop(target.pos);
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", arrows, left);
        }
    }

    public static void pushEnemy(Weapon weapon, Char attacker, Char defender, int power) {
        //trace a ballistica to our target (which will also extend past them
        Ballistica trajectory = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET);
        //trim it to just be the part that goes past them
        trajectory = new Ballistica(trajectory.collisionPos, trajectory.path.get(trajectory.path.size()-1), Ballistica.PROJECTILE);
        //knock them back along that ballistica
        WandOfBlastWave.throwChar(defender,
                trajectory,
                power,
                false,
                false,
                BowWeapon.class);
    }

    public static class PenetrationShotBuff extends Buff {
        {
            type = buffType.NEUTRAL;
        }

        @Override
        public int icon() {
            return BuffIndicator.DUEL_BOW;
        }

        public int proc(int damage, int lvl, int tier) {
            return damage + lvl + Math.round(damage*(7-tier)*0.1f);
        }
    }

    public static class BowFatigue extends CounterBuff {
        {
            type = buffType.NEGATIVE;
        }

        float duration;
        final float MAX_DURATION = 3f;

        @Override
        public boolean act() {
            duration -= TICK;
            if (duration <= 0) {
                detach();
            }

            spend(TICK);

            return true;
        }

        @Override
        public int icon() {
            return BuffIndicator.WEAKNESS;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x999999);
        }

        @Override
        public String desc() {
            return Messages.get(this, "desc", MAX_SHOTS+1, (int)count(), Messages.decimalFormat("#.##", duration));
        }

        public static final String DURATION = "duration";

        @Override
        public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);

            bundle.put(DURATION, duration);
        }

        @Override
        public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);

            duration = bundle.getFloat(DURATION);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, ((MAX_DURATION-1) - duration) / (MAX_DURATION-1));
        }

        @Override
        public void countUp(float inc) {
            duration = MAX_DURATION;
            super.countUp(inc);
        }

        @Override
        public String iconTextDisplay() {
            return (int)count()+"";
        }

        public int damage(int damage) {
            if (this.count() > MAX_SHOTS) {
                int exceed = (int)this.count() - MAX_SHOTS;
                damage = Math.round(damage * (float)Math.pow(0.9f, exceed));
            }
            return damage;
        }
    }
}
