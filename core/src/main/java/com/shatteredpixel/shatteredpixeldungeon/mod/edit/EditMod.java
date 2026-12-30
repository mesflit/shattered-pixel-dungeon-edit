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

package com.shatteredpixel.shatteredpixeldungeon.mod.edit;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class EditMod {

	public static int lastTab = 0;
	public static int lastSpawnMode = 0;
	public static int lastBuffMode = 0;

	public static RedButton createMenuButton(final Window parentWindow) {
		RedButton btn = new RedButton(EditStrings.menuButton()) {
			@Override
			protected void onClick() {
				if (parentWindow != null) parentWindow.hide();
				open();
			}
		};
		btn.icon(Icons.get(Icons.TALENT));
		btn.textColor(Window.TITLE_COLOR);
		return btn;
	}

	public static void open() {
		if (Dungeon.hero == null) return;
		GameScene.show(new WndEdit());
	}

	public static void giveItem(Item item) {
		if (item == null || Dungeon.hero == null) return;
		Hero hero = Dungeon.hero;

		if (item instanceof Gold) {
			int amt = Math.max(1, item.quantity());
			Dungeon.gold += amt;
			Statistics.goldCollected += amt;
			Sample.INSTANCE.play(Assets.Sounds.GOLD);
			GLog.p(EditStrings.givenItem(Messages.titleCase(item.name()) + " x" + amt));
			Item.updateQuickslot();
			return;
		}

		if (item instanceof EnergyCrystal) {
			int amt = Math.max(1, item.quantity());
			Dungeon.energy += amt;
			Sample.INSTANCE.play(Assets.Sounds.ITEM);
			GLog.p(EditStrings.givenItem(Messages.titleCase(item.name()) + " x" + amt));
			Item.updateQuickslot();
			return;
		}

		if (item instanceof Key) {
			Key key = (Key) item;
			key.depth = Dungeon.depth;
			Notes.add(key);
			GameScene.updateKeyDisplay();
			Sample.INSTANCE.play(Assets.Sounds.ITEM);
			GLog.p(EditStrings.givenItem(Messages.titleCase(key.title())));
			return;
		}

		if (item instanceof Dewdrop) {
			item.doPickUp(hero, hero.pos);
			GLog.p(EditStrings.givenItem(Messages.titleCase(item.title())));
			return;
		}

		if (item.collect(hero.belongings.backpack)) {
			Sample.INSTANCE.play(Assets.Sounds.ITEM);
			GLog.p(EditStrings.givenItem(Messages.titleCase(item.title())));
		} else if (Dungeon.level != null) {
			Dungeon.level.drop(item, hero.pos).sprite.drop();
			Sample.INSTANCE.play(Assets.Sounds.ITEM);
			GLog.w(EditStrings.droppedItem(Messages.titleCase(item.title())));
		}
		Item.updateQuickslot();
	}

	public static void setHeroMaxHP(Hero hero, int targetHT) {
		if (hero == null) return;
		targetHT = Math.max(1, targetHT);
		int base = 20 + 5 * (hero.lvl - 1);
		hero.HTBoost = targetHT - base;
		hero.updateHT(false);
		hero.HT = targetHT;
		if (hero.HP > hero.HT) hero.HP = hero.HT;
	}

	public static void setHeroLevel(Hero hero, int targetLvl) {
		if (hero == null) return;
		targetLvl = Math.max(1, targetLvl);
		hero.lvl = targetLvl;
		if (hero.exp >= hero.maxExp()) {
			hero.exp = Math.max(0, hero.maxExp() - 1);
		}
		hero.updateHT(true);
	}

	public static void fullHealHero(Hero hero) {
		if (hero == null) return;
		if (!hero.isAlive()) {
			reviveHero(hero);
		}
		hero.HP = hero.HT;
		clearDebuffs(hero);
		Hunger hunger = hero.buff(Hunger.class);
		if (hunger != null) {
			EditReflection.setFloat(hunger, "level", 0f);
			EditReflection.setFloat(hunger, "partialDamage", 0f);
		}
		BuffIndicator.refreshHero();
		Sample.INSTANCE.play(Assets.Sounds.CHARMS);
	}

	public static void reviveHero(Hero hero) {
		if (hero == null) return;
		hero.HP = Math.max(1, hero.HT);
		hero.live();
		if (hero.sprite != null) {
			hero.sprite.idle();
		}
		GameScene.updateFog();
	}

	public static void clearDebuffs(Hero hero) {
		if (hero == null) return;
		ArrayList<Buff> toRemove = new ArrayList<>();
		for (Buff b : hero.buffs()) {
			if (b.type == Buff.buffType.NEGATIVE) {
				toRemove.add(b);
			}
		}
		for (Buff b : toRemove) {
			b.detach();
		}
		BuffIndicator.refreshHero();
	}

	public static void maxAllTalents(Hero hero) {
		if (hero == null || hero.talents == null) return;
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) {
			for (Talent t : new ArrayList<>(tier.keySet())) {
				tier.put(t, t.maxPoints());
			}
		}
	}

	public static void setShield(Hero hero, int amount) {
		if (hero == null) return;
		if (amount <= 0) {
			Buff.detach(hero, Barrier.class);
		} else {
			Buff.affect(hero, Barrier.class).setShield(amount);
		}
		BuffIndicator.refreshHero();
	}

	public static void revealFloor() {
		if (Dungeon.level == null) return;
		int length = Dungeon.level.length();
		int[] map = Dungeon.level.map;
		boolean[] mapped = Dungeon.level.mapped;
		boolean[] discoverable = Dungeon.level.discoverable;
		for (int i = 0; i < length; i++) {
			int terr = map[i];
			if (discoverable[i]) {
				mapped[i] = true;
				if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
					Dungeon.level.discover(i);
					GameScene.discoverTile(i, terr);
				}
			}
		}
		GameScene.updateFog();
		Sample.INSTANCE.play(Assets.Sounds.SECRET);
	}

	public static void identifyAll() {
		if (Dungeon.hero == null) return;
		for (Class<?> cls : Generator.Category.POTION.classes) {
			Object o = Reflection.newInstance(cls);
			if (o instanceof Potion) ((Potion) o).setKnown();
		}
		for (Class<?> cls : Generator.Category.SCROLL.classes) {
			Object o = Reflection.newInstance(cls);
			if (o instanceof Scroll) ((Scroll) o).setKnown();
		}
		for (Class<?> cls : Generator.Category.RING.classes) {
			Object o = Reflection.newInstance(cls);
			if (o instanceof Ring) ((Ring) o).setKnown();
		}
		for (Item item : Dungeon.hero.belongings) {
			if (item != null) {
				item.identify(true);
				item.cursedKnown = true;
				item.levelKnown = true;
			}
		}
		Item.updateQuickslot();
		Sample.INSTANCE.play(Assets.Sounds.READ);
	}

	public static void teleportToFloor(int depth) {
		if (Dungeon.hero == null) return;
		depth = Math.max(1, Math.min(26, depth));
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	public static int killAllHostileMobs() {
		if (Dungeon.level == null) return 0;
		ArrayList<Mob> targets = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m != null && m.isAlive() && m.alignment == Char.Alignment.ENEMY) {
				targets.add(m);
			}
		}
		for (Mob m : targets) {
			m.die(Dungeon.hero);
		}
		return targets.size();
	}

	public static boolean spawnMobNearHero(Class<?> mobCls) {
		if (mobCls == null || Dungeon.level == null || Dungeon.hero == null) return false;
		Object inst = Reflection.newInstance(mobCls);
		if (!(inst instanceof Mob)) return false;
		Mob mob = (Mob) inst;
		int pos = Dungeon.level.randomRespawnCell(mob);
		if (pos == -1) return false;
		mob.pos = pos;
		mob.state = mob.WANDERING;
		GameScene.add(mob);
		return true;
	}

	public static boolean isItemCatalog(Catalog cat) {
		if (cat == null) return false;
		for (Class<?> cls : cat.items()) {
			if (Item.class.isAssignableFrom(cls)) return true;
		}
		return false;
	}
}
