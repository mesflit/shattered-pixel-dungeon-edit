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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTabbed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Locale;

public class WndEdit extends WndTabbed {

	private static final int BTN_H = 16;
	private static final int GAP = 2;

	private final int winWidth;
	private final int winHeight;

	private final HeroTab heroTab;
	private final SpawnTab spawnTab;
	private final InventoryTab invTab;
	private final BuffsMobsTab buffsTab;
	private final WorldTab worldTab;

	private static WndEdit INSTANCE = null;

	public WndEdit() {
		super();

		if (INSTANCE != null) {
			INSTANCE.hide();
		}
		INSTANCE = this;

		int targetW = PixelScene.landscape() ? 196 : 126;
		int targetH = PixelScene.landscape() ? 146 : 168;
		int maxW = Math.max(112, PixelScene.uiCamera.width - 14);
		int maxH = Math.max(110, PixelScene.uiCamera.height - tabHeight() - 16);
		winWidth = Math.min(targetW, maxW);
		winHeight = Math.min(targetH, maxH);

		resize(winWidth, winHeight);

		heroTab = new HeroTab();
		add(heroTab);
		heroTab.setRect(0, 0, winWidth, winHeight);

		spawnTab = new SpawnTab();
		add(spawnTab);
		spawnTab.setRect(0, 0, winWidth, winHeight);

		invTab = new InventoryTab();
		add(invTab);
		invTab.setRect(0, 0, winWidth, winHeight);

		buffsTab = new BuffsMobsTab();
		add(buffsTab);
		buffsTab.setRect(0, 0, winWidth, winHeight);

		worldTab = new WorldTab();
		add(worldTab);
		worldTab.setRect(0, 0, winWidth, winHeight);

		Image heroIcon = Dungeon.hero != null ? HeroSprite.avatar(Dungeon.hero) : Icons.get(Icons.RANKINGS);
		add(new IconTab(heroIcon) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				heroTab.active = heroTab.visible = value;
				if (value) {
					EditMod.lastTab = 0;
					heroTab.refresh();
				}
			}

			@Override
			protected String hoverText() {
				return EditStrings.tabHero();
			}
		});

		add(new IconTab(Icons.get(Icons.BACKPACK_LRG)) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				spawnTab.active = spawnTab.visible = value;
				if (value) {
					EditMod.lastTab = 1;
					spawnTab.refreshIfNeeded();
				}
			}

			@Override
			protected String hoverText() {
				return EditStrings.tabSpawn();
			}
		});

		add(new IconTab(Icons.get(Icons.ALCHEMY)) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				invTab.active = invTab.visible = value;
				if (value) {
					EditMod.lastTab = 2;
					invTab.refresh();
				}
			}

			@Override
			protected String hoverText() {
				return EditStrings.tabInventory();
			}
		});

		add(new IconTab(Icons.get(Icons.BUFFS)) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				buffsTab.active = buffsTab.visible = value;
				if (value) {
					EditMod.lastTab = 3;
					buffsTab.refresh();
				}
			}

			@Override
			protected String hoverText() {
				return EditStrings.tabBuffs();
			}
		});

		add(new IconTab(Icons.get(Icons.STAIRS)) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				worldTab.active = worldTab.visible = value;
				if (value) {
					EditMod.lastTab = 4;
					worldTab.refresh();
				}
			}

			@Override
			protected String hoverText() {
				return EditStrings.tabWorld();
			}
		});

		layoutTabs();
		int idx = Math.max(0, Math.min(tabs.size() - 1, EditMod.lastTab));
		select(idx);
	}

	@Override
	public void destroy() {
		super.destroy();
		if (INSTANCE == this) {
			INSTANCE = null;
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		heroTab.layout();
		spawnTab.layout();
		invTab.layout();
		buffsTab.layout();
		worldTab.layout();
	}

	private interface IntAction {
		void run(int value);
	}

	private static float addStatRow(Component parent, int w, float pos, final String label, final int current, final int step, final IntAction setter) {
		int smallW = 18;
		float midW = w - smallW * 2 - GAP * 2;

		EditScrollPane.ScrollButton minus = new EditScrollPane.ScrollButton("-", 8) {
			@Override
			protected void onClick() {
				setter.run(current - step);
			}
		};
		minus.setRect(0, pos, smallW, BTN_H);
		parent.add(minus);

		EditScrollPane.ScrollButton mid = new EditScrollPane.ScrollButton(label + ": " + current, 7) {
			@Override
			protected void onClick() {
				GameScene.show(new WndTextInput(
						label,
						EditStrings.enterValue(label),
						String.valueOf(current),
						12,
						false,
						EditStrings.apply(),
						EditStrings.cancel()
				) {
					@Override
					public void onSelect(boolean positive, String text) {
						if (!positive || text == null) return;
						try {
							setter.run(Integer.parseInt(text.trim()));
						} catch (NumberFormatException e) {
							GLog.w(EditStrings.invalidValue());
						}
					}
				});
			}
		};
		mid.setRect(minus.right() + GAP, pos, midW, BTN_H);
		parent.add(mid);

		EditScrollPane.ScrollButton plus = new EditScrollPane.ScrollButton("+", 8) {
			@Override
			protected void onClick() {
				setter.run(current + step);
			}
		};
		plus.setRect(mid.right() + GAP, pos, smallW, BTN_H);
		parent.add(plus);

		return mid.bottom() + GAP;
	}

	// =========================================================================
	// TAB 0: HERO EDITOR
	// =========================================================================
	private class HeroTab extends Component {
		private EditScrollPane pane;

		@Override
		protected void createChildren() {
			pane = new EditScrollPane();
			add(pane);
		}

		@Override
		protected void layout() {
			super.layout();
			pane.setRect(x, y, width, height);
		}

		public void refresh() {
			final Hero hero = Dungeon.hero;
			if (hero == null) return;

			Component content = pane.content();
			float scrollY = content.camera != null ? content.camera.scroll.y : 0;
			pane.clearContent();

			int w = (int) width - 4;
			float pos = 0;

			IconTitle header = new IconTitle(HeroSprite.avatar(hero), EditStrings.tabHero() + " - " + Messages.titleCase(hero.className()));
			header.setRect(0, pos, w, 0);
			content.add(header);
			pos = header.bottom() + GAP;

			// Quick action row 1
			float halfW = (w - GAP) / 2f;
			EditScrollPane.ScrollButton btnHeal = new EditScrollPane.ScrollButton(hero.isAlive() ? EditStrings.fullHeal() : EditStrings.reviveHero(), 7) {
				@Override
				protected void onClick() {
					EditMod.fullHealHero(hero);
					refresh();
				}
			};
			btnHeal.textColor(0x66FF66);
			btnHeal.setRect(0, pos, halfW, BTN_H);
			content.add(btnHeal);

			EditScrollPane.ScrollButton btnShield = new EditScrollPane.ScrollButton(EditStrings.godShield(), 7) {
				@Override
				protected void onClick() {
					EditMod.setShield(hero, 9999);
					refresh();
				}
			};
			btnShield.textColor(0x66CCFF);
			btnShield.setRect(btnHeal.right() + GAP, pos, w - btnHeal.right() - GAP, BTN_H);
			content.add(btnShield);
			pos = btnHeal.bottom() + GAP;

			// Quick action row 2
			EditScrollPane.ScrollButton btnLvlUp = new EditScrollPane.ScrollButton(EditStrings.levelUp(), 7) {
				@Override
				protected void onClick() {
					EditMod.setHeroLevel(hero, hero.lvl + 1);
					refresh();
				}
			};
			btnLvlUp.setRect(0, pos, halfW, BTN_H);
			content.add(btnLvlUp);

			EditScrollPane.ScrollButton btnMaxTalents = new EditScrollPane.ScrollButton(EditStrings.maxTalents(), 7) {
				@Override
				protected void onClick() {
					EditMod.maxAllTalents(hero);
					GLog.p(EditStrings.updated());
					refresh();
				}
			};
			btnMaxTalents.setRect(btnLvlUp.right() + GAP, pos, w - btnLvlUp.right() - GAP, BTN_H);
			content.add(btnMaxTalents);
			pos = btnLvlUp.bottom() + GAP + 1;

			// Editable stat rows
			pos = addStatRow(content, w, pos, EditStrings.hp(), hero.HP, 10, new IntAction() {
				@Override
				public void run(int v) {
					hero.HP = Math.max(0, v);
					if (hero.HP > hero.HT) EditMod.setHeroMaxHP(hero, hero.HP);
					if (hero.HP > 0 && !hero.isAlive()) EditMod.reviveHero(hero);
					refresh();
				}
			});

			pos = addStatRow(content, w, pos, EditStrings.maxHp(), hero.HT, 10, new IntAction() {
				@Override
				public void run(int v) {
					EditMod.setHeroMaxHP(hero, v);
					refresh();
				}
			});

			pos = addStatRow(content, w, pos, EditStrings.strength(), hero.STR, 1, new IntAction() {
				@Override
				public void run(int v) {
					hero.STR = Math.max(1, v);
					refresh();
				}
			});

			pos = addStatRow(content, w, pos, EditStrings.level(), hero.lvl, 1, new IntAction() {
				@Override
				public void run(int v) {
					EditMod.setHeroLevel(hero, v);
					refresh();
				}
			});

			pos = addStatRow(content, w, pos, EditStrings.exp(), hero.exp, 10, new IntAction() {
				@Override
				public void run(int v) {
					hero.exp = Math.max(0, v);
					refresh();
				}
			});

			pos = addStatRow(content, w, pos, EditStrings.gold(), Dungeon.gold, 500, new IntAction() {
				@Override
				public void run(int v) {
					Dungeon.gold = Math.max(0, v);
					refresh();
				}
			});

			pos = addStatRow(content, w, pos, EditStrings.energy(), Dungeon.energy, 50, new IntAction() {
				@Override
				public void run(int v) {
					Dungeon.energy = Math.max(0, v);
					refresh();
				}
			});

			Barrier barrier = hero.buff(Barrier.class);
			int curShield = barrier != null ? barrier.shielding() : 0;
			pos = addStatRow(content, w, pos, EditStrings.shield(), curShield, 50, new IntAction() {
				@Override
				public void run(int v) {
					EditMod.setShield(hero, v);
					refresh();
				}
			});

			final Hunger hunger = hero.buff(Hunger.class);
			int curHunger = hunger != null ? hunger.hunger() : 0;
			pos = addStatRow(content, w, pos, EditStrings.hunger(), curHunger, 50, new IntAction() {
				@Override
				public void run(int v) {
					if (hunger != null) {
						EditReflection.setFloat(hunger, "level", Math.max(0f, (float) v));
						BuffIndicator.refreshHero();
					}
					refresh();
				}
			});

			int atk = EditReflection.getInt(hero, "attackSkill", 10);
			pos = addStatRow(content, w, pos, EditStrings.atkSkill(), atk, 5, new IntAction() {
				@Override
				public void run(int v) {
					EditReflection.setInt(hero, "attackSkill", Math.max(0, v));
					refresh();
				}
			});

			int def = EditReflection.getInt(hero, "defenseSkill", 5);
			pos = addStatRow(content, w, pos, EditStrings.defSkill(), def, 5, new IntAction() {
				@Override
				public void run(int v) {
					EditReflection.setInt(hero, "defenseSkill", Math.max(0, v));
					refresh();
				}
			});

			// Subclass & Armor ability selectors
			EditScrollPane.ScrollButton btnClass = new EditScrollPane.ScrollButton(EditStrings.heroClass() + ": " + Messages.titleCase(hero.heroClass.title()), 7) {
				@Override
				protected void onClick() {
					final HeroClass[] classes = HeroClass.values();
					String[] opts = new String[classes.length];
					for (int i = 0; i < classes.length; i++) {
						opts[i] = Messages.titleCase(classes[i].title());
					}
					GameScene.show(new WndOptions(EditStrings.heroClass(), "", opts) {
						@Override
						protected void onSelect(int index) {
							hero.heroClass = classes[index];
							hero.subClass = HeroSubClass.NONE;
							hero.armorAbility = null;
							Talent.initClassTalents(hero);
							refresh();
						}
					});
				}
			};
			btnClass.setRect(0, pos, w, BTN_H);
			content.add(btnClass);
			pos = btnClass.bottom() + GAP;

			String subName = hero.subClass == null || hero.subClass == HeroSubClass.NONE
					? EditStrings.none() : Messages.titleCase(hero.subClass.title());
			EditScrollPane.ScrollButton btnSub = new EditScrollPane.ScrollButton(EditStrings.subClass() + ": " + subName, 7) {
				@Override
				protected void onClick() {
					final HeroSubClass[] subs = hero.heroClass.subClasses();
					String[] opts = new String[subs.length + 1];
					opts[0] = EditStrings.none();
					for (int i = 0; i < subs.length; i++) {
						opts[i + 1] = Messages.titleCase(subs[i].title());
					}
					GameScene.show(new WndOptions(EditStrings.subClass(), "", opts) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								hero.subClass = HeroSubClass.NONE;
							} else {
								hero.subClass = subs[index - 1];
								Talent.initSubclassTalents(hero);
							}
							refresh();
						}
					});
				}
			};
			btnSub.setRect(0, pos, w, BTN_H);
			content.add(btnSub);
			pos = btnSub.bottom() + GAP;

			String abilName = hero.armorAbility == null ? EditStrings.none() : Messages.titleCase(hero.armorAbility.name());
			EditScrollPane.ScrollButton btnAbil = new EditScrollPane.ScrollButton(EditStrings.armorAbility() + ": " + abilName, 7) {
				@Override
				protected void onClick() {
					final ArmorAbility[] abils = hero.heroClass.armorAbilities();
					String[] opts = new String[abils.length + 1];
					opts[0] = EditStrings.none();
					for (int i = 0; i < abils.length; i++) {
						opts[i + 1] = Messages.titleCase(abils[i].name());
					}
					GameScene.show(new WndOptions(EditStrings.armorAbility(), "", opts) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								hero.armorAbility = null;
							} else {
								hero.armorAbility = abils[index - 1];
								Talent.initArmorTalents(hero);
							}
							refresh();
						}
					});
				}
			};
			btnAbil.setRect(0, pos, w, BTN_H);
			content.add(btnAbil);
			pos = btnAbil.bottom() + GAP;

			EditScrollPane.ScrollButton btnInspect = new EditScrollPane.ScrollButton(EditStrings.allFields(), 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndFieldInspector(EditStrings.inspectHero(), hero, Hero.class, false));
				}
			};
			btnInspect.icon(Icons.get(Icons.PREFS));
			btnInspect.setRect(0, pos, w, BTN_H);
			content.add(btnInspect);
			pos = btnInspect.bottom() + 4;

			content.setSize(width, pos);
			pane.setSize(width, height);
			pane.scrollTo(0, scrollY);
		}
	}

	// =========================================================================
	// TAB 1: ITEM SPAWNER (Uses native SPD Catalog + ScrollingGridPane)
	// =========================================================================
	private class SpawnTab extends Component {
		private RedButton btnEquip;
		private RedButton btnConsum;
		private RedButton btnSearch;
		private ScrollingGridPane grid;
		private String searchQuery = "";
		private boolean populated = false;

		@Override
		protected void createChildren() {
			btnEquip = new RedButton("", 7) {
				@Override
				protected void onClick() {
					EditMod.lastSpawnMode = 0;
					searchQuery = "";
					rebuildGrid();
				}
			};
			btnEquip.icon(new ItemSprite(ItemSpriteSheet.WEAPON_HOLDER));
			add(btnEquip);

			btnConsum = new RedButton("", 7) {
				@Override
				protected void onClick() {
					EditMod.lastSpawnMode = 1;
					searchQuery = "";
					rebuildGrid();
				}
			};
			btnConsum.icon(new ItemSprite(ItemSpriteSheet.POTION_HOLDER));
			add(btnConsum);

			btnSearch = new RedButton("", 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndTextInput(
							EditStrings.search(),
							EditStrings.filterHint(),
							searchQuery,
							40,
							false,
							EditStrings.apply(),
							EditStrings.clear()
					) {
						@Override
						public void onSelect(boolean positive, String text) {
							searchQuery = positive && text != null ? text.trim() : "";
							rebuildGrid();
						}
					});
				}
			};
			btnSearch.icon(Icons.get(Icons.MAGNIFY));
			add(btnSearch);

			grid = new ScrollingGridPane();
			add(grid);
		}

		@Override
		protected void layout() {
			super.layout();
			int btnH = 18;
			float bw = width / 3f;
			btnEquip.setRect(x, y, bw, btnH);
			btnConsum.setRect(x + bw, y, bw, btnH);
			btnSearch.setRect(x + bw * 2, y, width - bw * 2, btnH);
			PixelScene.align(btnEquip);
			PixelScene.align(btnConsum);
			PixelScene.align(btnSearch);

			grid.setRect(x, y + btnH + 1, width, height - btnH - 1);
		}

		public void refreshIfNeeded() {
			if (!populated) {
				rebuildGrid();
			}
		}

		public void rebuildGrid() {
			populated = true;
			grid.clear();
			grid.scrollTo(0, 0);

			btnEquip.icon().resetColor();
			btnConsum.icon().resetColor();
			btnSearch.icon().resetColor();
			if (!searchQuery.isEmpty()) {
				btnSearch.icon().color(Window.TITLE_COLOR);
			} else if (EditMod.lastSpawnMode == 0) {
				btnEquip.icon().color(Window.TITLE_COLOR);
			} else {
				btnConsum.icon().color(Window.TITLE_COLOR);
			}

			String q = searchQuery.toLowerCase(Locale.ROOT);
			if (!q.isEmpty()) {
				grid.addHeader("_" + EditStrings.search() + ": " + searchQuery + "_", 8, true);
				int matched = 0;
				for (Catalog cat : Catalog.values()) {
					if (!EditMod.isItemCatalog(cat)) continue;
					ArrayList<Class<?>> hits = new ArrayList<>();
					for (Class<?> cls : cat.items()) {
						if (!Item.class.isAssignableFrom(cls)) continue;
						Item tmp = (Item) Reflection.newInstance(cls);
						if (tmp == null) continue;
						String name = tmp.trueName();
						String simple = cls.getSimpleName();
						if ((name != null && name.toLowerCase(Locale.ROOT).contains(q))
								|| simple.toLowerCase(Locale.ROOT).contains(q)) {
							hits.add(cls);
						}
					}
					if (!hits.isEmpty()) {
						grid.addHeader("_" + Messages.titleCase(cat.title()) + "_");
						addSpawnItems(hits);
						matched += hits.size();
					}
				}
				if (matched == 0) {
					grid.addHeader(EditStrings.noMatches(), 7, true);
				}
			} else {
				ArrayList<Catalog> cats = EditMod.lastSpawnMode == 0
						? Catalog.equipmentCatalogs
						: Catalog.consumableCatalogs;
				grid.addHeader("_" + (EditMod.lastSpawnMode == 0 ? EditStrings.equipment() : EditStrings.consumables()) + "_", 8, true);
				for (Catalog cat : cats) {
					if (!EditMod.isItemCatalog(cat)) continue;
					grid.addHeader("_" + Messages.titleCase(cat.title()) + "_");
					addSpawnItems(cat.items());
				}
			}

			layout();
		}

		@SuppressWarnings("unchecked")
		private void addSpawnItems(Collection<Class<?>> classes) {
			for (final Class<?> cls : classes) {
				if (!Item.class.isAssignableFrom(cls)) continue;
				Item item = (Item) Reflection.newInstance(cls);
				if (item == null) continue;

				if (item instanceof Ring) {
					((Ring) item).anonymize();
				} else if (item instanceof Potion) {
					((Potion) item).anonymize();
				} else if (item instanceof Scroll) {
					((Scroll) item).anonymize();
				}

				ItemSprite sprite = new ItemSprite(item.image, item.glowing());
				if (item instanceof MagesStaff) {
					RectF frame = sprite.frame();
					frame.top += frame.height() / 8f;
					sprite.frame(frame);
				}

				final Class<? extends Item> itemCls = (Class<? extends Item>) cls;
				ScrollingGridPane.GridItem gridItem = new ScrollingGridPane.GridItem(sprite) {
					@Override
					public boolean onClick(float x, float y) {
						if (inside(x, y)) {
							Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
							GameScene.show(new WndSpawnItem(itemCls));
							return true;
						}
						return false;
					}
				};
				if (item.icon != -1) {
					Image second = new Image(ItemSpriteSheet.Icons.getTex(item.icon));
					second.frame(ItemSpriteSheet.Icons.getFrame(item.icon));
					gridItem.addSecondIcon(second);
				}
				grid.addItem(gridItem);
			}
		}
	}

	// =========================================================================
	// TAB 2: INVENTORY EDITOR
	// =========================================================================
	private class InventoryTab extends Component {
		private RedButton btnPickBag;
		private ScrollingGridPane grid;

		@Override
		protected void createChildren() {
			btnPickBag = new RedButton(EditStrings.pickFromBag(), 8) {
				@Override
				protected void onClick() {
					WndEdit.this.hide();
					GameScene.selectItem(new WndBag.ItemSelector() {
						@Override
						public String textPrompt() {
							return EditStrings.tabInventory();
						}

						@Override
						public boolean itemSelectable(Item item) {
							return item != null;
						}

						@Override
						public void onSelect(Item item) {
							if (item != null) {
								GameScene.show(new WndItemEditor(item, null));
							}
						}
					});
				}
			};
			btnPickBag.icon(Icons.get(Icons.BACKPACK_LRG));
			add(btnPickBag);

			grid = new ScrollingGridPane();
			add(grid);
		}

		@Override
		protected void layout() {
			super.layout();
			btnPickBag.setRect(x, y, width, 18);
			grid.setRect(x, y + 19, width, height - 19);
		}

		public void refresh() {
			grid.clear();
			Hero hero = Dungeon.hero;
			if (hero == null) return;

			ArrayList<Item> equipped = new ArrayList<>();
			if (hero.belongings.weapon != null) equipped.add(hero.belongings.weapon);
			if (hero.belongings.armor != null) equipped.add(hero.belongings.armor);
			if (hero.belongings.artifact != null) equipped.add(hero.belongings.artifact);
			if (hero.belongings.misc != null) equipped.add(hero.belongings.misc);
			if (hero.belongings.ring != null) equipped.add(hero.belongings.ring);
			if (hero.belongings.secondWep != null) equipped.add(hero.belongings.secondWep);

			if (!equipped.isEmpty()) {
				grid.addHeader("_" + EditStrings.equipped() + "_");
				for (Item it : equipped) {
					addInventoryGridItem(it);
				}
			}

			for (Bag bag : hero.belongings.getBags()) {
				if (bag == null || bag.items.isEmpty()) continue;
				grid.addHeader("_" + Messages.titleCase(bag.name()) + "_");
				for (Item it : bag.items) {
					if (it == null || it instanceof Bag) continue;
					addInventoryGridItem(it);
				}
			}

			layout();
		}

		private void addInventoryGridItem(final Item it) {
			ItemSprite sprite = new ItemSprite(it);
			if (it instanceof MagesStaff) {
				RectF frame = sprite.frame();
				frame.top += frame.height() / 8f;
				sprite.frame(frame);
			}
			ScrollingGridPane.GridItem gi = new ScrollingGridPane.GridItem(sprite) {
				@Override
				public boolean onClick(float x, float y) {
					if (inside(x, y)) {
						Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
						GameScene.show(new WndItemEditor(it, new Runnable() {
							@Override
							public void run() {
								refresh();
							}
						}));
						return true;
					}
					return false;
				}
			};
			if (it.icon != -1) {
				Image second = new Image(ItemSpriteSheet.Icons.getTex(it.icon));
				second.frame(ItemSpriteSheet.Icons.getFrame(it.icon));
				gi.addSecondIcon(second);
			}
			if (it.cursed && it.cursedKnown) {
				gi.hardLightBG(1.6f, 0.6f, 0.6f);
			} else if (it.level() > 0) {
				gi.hardLightBG(0.7f, 1.4f, 0.7f);
			}
			grid.addItem(gi);
		}
	}

	// =========================================================================
	// TAB 3: BUFFS & MOBS
	// =========================================================================
	private class BuffsMobsTab extends Component {
		private RedButton btnBuffsMode;
		private RedButton btnMobsMode;
		private EditScrollPane pane;

		private final String[] COMMON_BUFF_CLASSES = new String[]{
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Foresight",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneArmor",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FrostImbue",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ToxicImbue",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WellFed",
				"com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing"
		};

		@Override
		protected void createChildren() {
			btnBuffsMode = new RedButton(EditStrings.buffs(), 7) {
				@Override
				protected void onClick() {
					EditMod.lastBuffMode = 0;
					refresh();
				}
			};
			btnBuffsMode.icon(Icons.get(Icons.BUFFS));
			add(btnBuffsMode);

			btnMobsMode = new RedButton(EditStrings.mobs(), 7) {
				@Override
				protected void onClick() {
					EditMod.lastBuffMode = 1;
					refresh();
				}
			};
			btnMobsMode.icon(Icons.get(Icons.SKULL));
			add(btnMobsMode);

			pane = new EditScrollPane();
			add(pane);
		}

		@Override
		protected void layout() {
			super.layout();
			float half = width / 2f;
			btnBuffsMode.setRect(x, y, half, 18);
			btnMobsMode.setRect(x + half, y, width - half, 18);
			pane.setRect(x, y + 19, width, height - 19);
		}

		public void refresh() {
			btnBuffsMode.textColor(EditMod.lastBuffMode == 0 ? Window.TITLE_COLOR : 0xFFFFFF);
			btnMobsMode.textColor(EditMod.lastBuffMode == 1 ? Window.TITLE_COLOR : 0xFFFFFF);

			Component content = pane.content();
			pane.clearContent();

			int w = (int) width - 4;
			float pos = 0;

			if (EditMod.lastBuffMode == 0) {
				float half = (w - GAP) / 2f;
				EditScrollPane.ScrollButton btnAdd = new EditScrollPane.ScrollButton(EditStrings.addBuff(), 7) {
					@Override
					protected void onClick() {
						openAddBuffPicker();
					}
				};
				btnAdd.setRect(0, pos, half, BTN_H);
				content.add(btnAdd);

				EditScrollPane.ScrollButton btnClear = new EditScrollPane.ScrollButton(EditStrings.clearDebuffs(), 7) {
					@Override
					protected void onClick() {
						EditMod.clearDebuffs(Dungeon.hero);
						refresh();
					}
				};
				btnClear.setRect(btnAdd.right() + GAP, pos, w - btnAdd.right() - GAP, BTN_H);
				content.add(btnClear);
				pos = btnAdd.bottom() + GAP + 2;

				RenderedTextBlock hdr = PixelScene.renderTextBlock(EditStrings.activeBuffs(), 7);
				hdr.hardlight(Window.TITLE_COLOR);
				hdr.setPos(1, pos);
				content.add(hdr);
				pos = hdr.bottom() + 2;

				if (Dungeon.hero != null) {
					for (final Buff b : Dungeon.hero.buffs()) {
						if (b == null) continue;
						String bName = b.name();
						if (bName == null || bName.isEmpty() || bName.equals(Messages.NO_TEXT_FOUND)) {
							bName = b.getClass().getSimpleName();
						} else {
							bName = Messages.titleCase(bName);
						}
						Image icon = b.icon() != BuffIndicator.NONE ? new BuffIcon(b, true) : Icons.get(Icons.BUFFS);
						RowItem row = new RowItem(icon, bName, b.type == Buff.buffType.NEGATIVE ? 0xFF8888 : 0xFFFFFF) {
							@Override
							protected void clicked() {
								openBuffOptions(b);
							}
						};
						row.setRect(0, pos, w, 18);
						content.add(row);
						pos += 19;
					}
				}
			} else {
				float half = (w - GAP) / 2f;
				EditScrollPane.ScrollButton btnSpawn = new EditScrollPane.ScrollButton(EditStrings.spawnMob(), 7) {
					@Override
					protected void onClick() {
						openMobCategoryPicker();
					}
				};
				btnSpawn.setRect(0, pos, half, BTN_H);
				content.add(btnSpawn);

				EditScrollPane.ScrollButton btnKillAll = new EditScrollPane.ScrollButton(EditStrings.killAllMobs(), 7) {
					@Override
					protected void onClick() {
						int killed = EditMod.killAllHostileMobs();
						GLog.p(EditStrings.t("Killed: " + killed, "Öldürülen: " + killed));
						refresh();
					}
				};
				btnKillAll.textColor(0xFF8888);
				btnKillAll.setRect(btnSpawn.right() + GAP, pos, w - btnSpawn.right() - GAP, BTN_H);
				content.add(btnKillAll);
				pos = btnSpawn.bottom() + GAP + 2;

				RenderedTextBlock hdr = PixelScene.renderTextBlock(EditStrings.floorMobs(), 7);
				hdr.hardlight(Window.TITLE_COLOR);
				hdr.setPos(1, pos);
				content.add(hdr);
				pos = hdr.bottom() + 2;

				if (Dungeon.level != null) {
					for (final Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
						if (m == null || !m.isAlive()) continue;
						Image icon = makeMobIcon(m);
						String label = Messages.titleCase(m.name()) + " (" + m.HP + "/" + m.HT + ")";
						int color = m.alignment == Char.Alignment.ALLY ? 0x66FF66
								: (m.alignment == Char.Alignment.ENEMY ? 0xFFBBBB : 0xCCCCCC);
						RowItem row = new RowItem(icon, label, color) {
							@Override
							protected void clicked() {
								openMobOptions(m);
							}
						};
						row.setRect(0, pos, w, 18);
						content.add(row);
						pos += 19;
					}
				}
			}

			content.setSize(width, pos + 4);
			pane.setSize(pane.width(), pane.height());
			pane.scrollTo(0, 0);
		}

		@SuppressWarnings("unchecked")
		private void openAddBuffPicker() {
			final ArrayList<Class<? extends Buff>> available = new ArrayList<>();
			ArrayList<String> names = new ArrayList<>();
			for (String fqcn : COMMON_BUFF_CLASSES) {
				Class<?> c = null;
				try {
					c = Reflection.forNameUnhandled(fqcn);
				} catch (Exception ignored) {
				}
				if (c != null && Buff.class.isAssignableFrom(c)) {
					Buff tmp = (Buff) Reflection.newInstance(c);
					String nm = tmp != null ? tmp.name() : null;
					if (nm == null || nm.isEmpty() || nm.equals(Messages.NO_TEXT_FOUND)) {
						nm = c.getSimpleName();
					} else {
						nm = Messages.titleCase(nm);
					}
					available.add((Class<? extends Buff>) c);
					names.add(nm);
				}
			}
			if (available.isEmpty()) return;

			GameScene.show(new WndOptions(EditStrings.addBuff(), "", names.toArray(new String[0])) {
				@Override
				protected void onSelect(int index) {
					final Class<? extends Buff> cls = available.get(index);
					if (FlavourBuff.class.isAssignableFrom(cls)) {
						GameScene.show(new WndTextInput(
								cls.getSimpleName(),
								EditStrings.buffDuration(),
								"100",
								8,
								false,
								EditStrings.apply(),
								EditStrings.cancel()
						) {
							@Override
							public void onSelect(boolean positive, String text) {
								if (!positive || text == null || Dungeon.hero == null) return;
								try {
									float dur = Math.max(1f, Float.parseFloat(text.trim()));
									Buff.prolong(Dungeon.hero, (Class<? extends FlavourBuff>) cls, dur);
									BuffIndicator.refreshHero();
									refresh();
								} catch (NumberFormatException e) {
									GLog.w(EditStrings.invalidValue());
								}
							}
						});
					} else if (Dungeon.hero != null) {
						Buff added = Buff.affect(Dungeon.hero, cls);
						if (added != null) {
							EditReflection.setFloat(added, "left", 200f);
							EditReflection.setInt(added, "level", 50);
						}
						BuffIndicator.refreshHero();
						refresh();
					}
				}
			});
		}

		private void openBuffOptions(final Buff b) {
			String name = b.name();
			if (name == null || name.isEmpty() || name.equals(Messages.NO_TEXT_FOUND)) {
				name = b.getClass().getSimpleName();
			} else {
				name = Messages.titleCase(name);
			}
			final String title = name;
			GameScene.show(new WndOptions(title, b.getClass().getSimpleName(),
					EditStrings.allFields(),
					EditStrings.removeBuff()) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) {
						GameScene.show(new WndFieldInspector(title, b, b.getClass(), false));
					} else if (index == 1) {
						b.detach();
						BuffIndicator.refreshHero();
						refresh();
					}
				}
			});
		}

		private void openMobCategoryPicker() {
			final ArrayList<Bestiary> cats = new ArrayList<>();
			ArrayList<String> names = new ArrayList<>();
			for (Bestiary b : Bestiary.values()) {
				boolean hasMob = false;
				for (Class<?> c : b.entities()) {
					if (Mob.class.isAssignableFrom(c)) {
						hasMob = true;
						break;
					}
				}
				if (hasMob) {
					cats.add(b);
					names.add(Messages.titleCase(b.title()));
				}
			}
			GameScene.show(new WndOptions(EditStrings.spawnMob(), "", names.toArray(new String[0])) {
				@Override
				protected void onSelect(int index) {
					Bestiary chosen = cats.get(index);
					final ArrayList<Class<?>> mobClasses = new ArrayList<>();
					final ArrayList<String> mobNames = new ArrayList<>();
					for (Class<?> c : chosen.entities()) {
						if (Mob.class.isAssignableFrom(c)) {
							Mob tmp = (Mob) Reflection.newInstance(c);
							if (tmp != null) {
								mobClasses.add(c);
								mobNames.add(Messages.titleCase(tmp.name()));
							}
						}
					}
					if (mobClasses.isEmpty()) return;
					GameScene.show(new WndOptions(Messages.titleCase(chosen.title()), "", mobNames.toArray(new String[0])) {
						@Override
						protected void onSelect(int mIdx) {
							if (EditMod.spawnMobNearHero(mobClasses.get(mIdx))) {
								GLog.p(EditStrings.t("Spawned: " + mobNames.get(mIdx), "Çağrıldı: " + mobNames.get(mIdx)));
								refresh();
							}
						}
					});
				}
			});
		}

		private void openMobOptions(final Mob m) {
			final String title = Messages.titleCase(m.name()) + " (" + m.HP + "/" + m.HT + ")";
			GameScene.show(new WndOptions(title, EditStrings.alignment() + ": " + m.alignment.name(),
					EditStrings.hp() + " / " + EditStrings.maxHp(),
					EditStrings.alignment(),
					EditStrings.allFields(),
					EditStrings.killMob()) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) {
						GameScene.show(new WndTextInput(
								EditStrings.hp(),
								EditStrings.enterValue(EditStrings.hp()),
								String.valueOf(m.HP),
								10,
								false,
								EditStrings.apply(),
								EditStrings.cancel()
						) {
							@Override
							public void onSelect(boolean positive, String text) {
								if (!positive || text == null) return;
								try {
									int hp = Math.max(1, Integer.parseInt(text.trim()));
									m.HP = hp;
									if (m.HT < hp) m.HT = hp;
									refresh();
								} catch (NumberFormatException e) {
									GLog.w(EditStrings.invalidValue());
								}
							}
						});
					} else if (index == 1) {
						Char.Alignment[] aligns = Char.Alignment.values();
						m.alignment = aligns[(m.alignment.ordinal() + 1) % aligns.length];
						refresh();
					} else if (index == 2) {
						GameScene.show(new WndFieldInspector(title, m, m.getClass(), false));
					} else if (index == 3) {
						m.die(Dungeon.hero);
						refresh();
					}
				}
			});
		}

		private Image makeMobIcon(Mob m) {
			try {
				CharSprite sp = m.sprite();
				if (sp != null) {
					sp.idle();
					Image img = new Image(sp);
					if (img.width() > 16 || img.height() > 16) {
						float scale = Math.min(16f / img.width(), 16f / img.height());
						img.scale.set(scale);
					}
					return img;
				}
			} catch (Throwable ignored) {
			}
			return Icons.get(Icons.SKULL);
		}
	}

	// =========================================================================
	// TAB 4: WORLD & UNIVERSAL VALUE INSPECTOR
	// =========================================================================
	private class WorldTab extends Component {
		private EditScrollPane pane;

		@Override
		protected void createChildren() {
			pane = new EditScrollPane();
			add(pane);
		}

		@Override
		protected void layout() {
			super.layout();
			pane.setRect(x, y, width, height);
		}

		public void refresh() {
			Component content = pane.content();
			pane.clearContent();

			int w = (int) width - 4;
			float pos = 0;

			IconTitle header = new IconTitle(Icons.get(Icons.STAIRS), EditStrings.tabWorld());
			header.setRect(0, pos, w, 0);
			content.add(header);
			pos = header.bottom() + GAP;

			// Teleport floor
			EditScrollPane.ScrollButton btnTeleport = new EditScrollPane.ScrollButton(EditStrings.teleportFloor() + " (" + Dungeon.depth + ")", 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndTextInput(
							EditStrings.teleportFloor(),
							"1 - 26",
							String.valueOf(Dungeon.depth),
							4,
							false,
							EditStrings.apply(),
							EditStrings.cancel()
					) {
						@Override
						public void onSelect(boolean positive, String text) {
							if (!positive || text == null) return;
							try {
								int d = Integer.parseInt(text.trim());
								WndEdit.this.hide();
								EditMod.teleportToFloor(d);
							} catch (NumberFormatException e) {
								GLog.w(EditStrings.invalidValue());
							}
						}
					});
				}
			};
			btnTeleport.icon(Icons.get(Icons.STAIRS));
			btnTeleport.setRect(0, pos, w, BTN_H);
			content.add(btnTeleport);
			pos = btnTeleport.bottom() + GAP;

			EditScrollPane.ScrollButton btnReveal = new EditScrollPane.ScrollButton(EditStrings.revealFloor(), 7) {
				@Override
				protected void onClick() {
					EditMod.revealFloor();
					GLog.p(EditStrings.updated());
				}
			};
			btnReveal.icon(Icons.get(Icons.MAGNIFY));
			btnReveal.setRect(0, pos, w, BTN_H);
			content.add(btnReveal);
			pos = btnReveal.bottom() + GAP;

			EditScrollPane.ScrollButton btnIdAll = new EditScrollPane.ScrollButton(EditStrings.identifyAll(), 7) {
				@Override
				protected void onClick() {
					EditMod.identifyAll();
					GLog.p(EditStrings.updated());
				}
			};
			btnIdAll.icon(Icons.get(Icons.CATALOG));
			btnIdAll.setRect(0, pos, w, BTN_H);
			content.add(btnIdAll);
			pos = btnIdAll.bottom() + GAP;

			EditScrollPane.ScrollButton btnChal = new EditScrollPane.ScrollButton(EditStrings.editChallenges(), 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndEditChallenges());
				}
			};
			btnChal.icon(Icons.get(Icons.CHALLENGE_COLOR));
			btnChal.setRect(0, pos, w, BTN_H);
			content.add(btnChal);
			pos = btnChal.bottom() + GAP + 3;

			// Universal Reflection Inspectors
			RenderedTextBlock hdr = PixelScene.renderTextBlock(EditStrings.universalValues(), 7);
			hdr.hardlight(Window.TITLE_COLOR);
			hdr.setPos(1, pos);
			content.add(hdr);
			pos = hdr.bottom() + 2;

			pos = addInspectorBtn(content, w, pos, EditStrings.inspectHero(), new Runnable() {
				@Override
				public void run() {
					if (Dungeon.hero != null) {
						GameScene.show(new WndFieldInspector(EditStrings.inspectHero(), Dungeon.hero, Hero.class, false));
					}
				}
			});

			pos = addInspectorBtn(content, w, pos, EditStrings.inspectDungeon(), new Runnable() {
				@Override
				public void run() {
					GameScene.show(new WndFieldInspector(EditStrings.inspectDungeon(), null, Dungeon.class, true));
				}
			});

			pos = addInspectorBtn(content, w, pos, EditStrings.inspectLevel(), new Runnable() {
				@Override
				public void run() {
					if (Dungeon.level != null) {
						GameScene.show(new WndFieldInspector(EditStrings.inspectLevel(), Dungeon.level, Dungeon.level.getClass(), false));
					}
				}
			});

			pos = addInspectorBtn(content, w, pos, EditStrings.inspectStats(), new Runnable() {
				@Override
				public void run() {
					GameScene.show(new WndFieldInspector(EditStrings.inspectStats(), null, Statistics.class, true));
				}
			});

			pos = addInspectorBtn(content, w, pos, EditStrings.inspectBelongings(), new Runnable() {
				@Override
				public void run() {
					if (Dungeon.hero != null && Dungeon.hero.belongings != null) {
						GameScene.show(new WndFieldInspector(EditStrings.inspectBelongings(), Dungeon.hero.belongings, Dungeon.hero.belongings.getClass(), false));
					}
				}
			});

			content.setSize(width, pos + 4);
			pane.setSize(pane.width(), pane.height());
			pane.scrollTo(0, 0);
		}

		private float addInspectorBtn(Component parent, int w, float pos, String label, final Runnable action) {
			EditScrollPane.ScrollButton btn = new EditScrollPane.ScrollButton(label, 7) {
				@Override
				protected void onClick() {
					action.run();
				}
			};
			btn.icon(Icons.get(Icons.PREFS));
			btn.setRect(0, pos, w, BTN_H);
			parent.add(btn);
			return btn.bottom() + GAP;
		}
	}

	private static abstract class RowItem extends Component implements EditScrollPane.ScrollClickable {
		private ColorBlock bg;
		private ColorBlock sep;
		private Image icon;
		private RenderedTextBlock txt;

		public RowItem(Image icon, String label, int color) {
			super();
			bg = new ColorBlock(1, 1, 0x33333333);
			add(bg);

			sep = new ColorBlock(1, 1, 0xFF222222);
			add(sep);

			this.icon = icon;
			if (this.icon != null) add(this.icon);

			txt = PixelScene.renderTextBlock(label, 7);
			txt.hardlight(color);
			add(txt);
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			bg.size(width, height - 1);

			sep.x = x;
			sep.y = y + height - 1;
			sep.size(width, 1);

			float textX = x + 2;
			if (icon != null) {
				icon.x = x + 2;
				icon.y = y + (height - icon.height()) / 2f;
				PixelScene.align(icon);
				textX = x + 20;
			}
			txt.maxWidth(Math.max(30, (int) (x + width - textX - 2)));
			txt.setPos(textX, y + (height - txt.height()) / 2f);
			PixelScene.align(txt);
		}

		@Override
		public boolean handleScrollClick(float px, float py) {
			if (inside(px, py)) {
				Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
				clicked();
				return true;
			}
			return false;
		}

		protected abstract void clicked();
	}
}
