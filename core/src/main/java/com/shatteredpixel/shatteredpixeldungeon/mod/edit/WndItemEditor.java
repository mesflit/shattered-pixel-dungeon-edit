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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class WndItemEditor extends Window {

	private static final int BTN_H = 16;
	private static final int GAP = 2;

	private final Item item;
	private final Runnable onChange;
	private final int winWidth;
	private final int winHeight;

	private EditScrollPane scrollPane;

	public WndItemEditor(Item item, Runnable onChange) {
		super();
		this.item = item;
		this.onChange = onChange;

		int w = PixelScene.landscape() ? 168 : 124;
		int h = PixelScene.landscape() ? 142 : 166;
		int maxW = Math.max(108, PixelScene.uiCamera.width - 16);
		int maxH = Math.max(110, PixelScene.uiCamera.height - 24);
		this.winWidth = Math.min(w, maxW);
		this.winHeight = Math.min(h, maxH);

		scrollPane = new EditScrollPane();
		add(scrollPane);

		resize(winWidth, winHeight);
		scrollPane.setRect(0, 0, winWidth, winHeight);
		rebuild();
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (scrollPane != null) {
			scrollPane.setRect(0, 0, winWidth, winHeight);
		}
	}

	private void notifyChanged() {
		Item.updateQuickslot();
		if (onChange != null) onChange.run();
		rebuild();
	}

	private void rebuild() {
		Component content = scrollPane.content();
		float scrollY = content.camera != null ? content.camera.scroll.y : 0;
		scrollPane.clearContent();

		int w = winWidth - 4;
		float pos = 0;

		IconTitle title = new IconTitle(new ItemSprite(item), Messages.titleCase(item.title()));
		title.setRect(0, pos, w, 0);
		content.add(title);
		pos = title.bottom() + GAP;

		// Level stepper
		pos = addIntStepper(content, w, pos, EditStrings.level(), item.level(), new IntConsumer() {
			@Override
			public void accept(int v) {
				item.level(v);
				if (item instanceof Wand) {
					Wand wand = (Wand) item;
					wand.updateLevel();
					wand.curCharges = Math.max(wand.curCharges, wand.maxCharges);
				}
				notifyChanged();
			}
		});

		// Quantity stepper
		if (item.stackable) {
			pos = addIntStepper(content, w, pos, EditStrings.quantity(), item.quantity(), new IntConsumer() {
				@Override
				public void accept(int v) {
					item.quantity(Math.max(1, v));
					notifyChanged();
				}
			});
		}

		// Identified toggle
		EditScrollPane.ScrollCheckBox cbId = new EditScrollPane.ScrollCheckBox(EditStrings.identified()) {
			@Override
			protected void onClick() {
				super.onClick();
				if (checked()) {
					item.identify(true);
				} else {
					item.levelKnown = false;
					item.cursedKnown = false;
				}
				notifyChanged();
			}
		};
		cbId.checked(item.isIdentified());
		cbId.setRect(0, pos, w, BTN_H);
		content.add(cbId);
		pos = cbId.bottom() + GAP;

		// Cursed toggle
		EditScrollPane.ScrollCheckBox cbCurse = new EditScrollPane.ScrollCheckBox(EditStrings.cursed()) {
			@Override
			protected void onClick() {
				super.onClick();
				item.cursed = checked();
				item.cursedKnown = true;
				notifyChanged();
			}
		};
		cbCurse.checked(item.cursed);
		cbCurse.setRect(0, pos, w, BTN_H);
		content.add(cbCurse);
		pos = cbCurse.bottom() + GAP;

		// Weapon-specific
		if (item instanceof Weapon) {
			final Weapon wep = (Weapon) item;
			String enchName = wep.enchantment == null ? EditStrings.none() : Messages.titleCase(wep.enchantment.name());
			EditScrollPane.ScrollButton btnEnch = new EditScrollPane.ScrollButton(EditStrings.enchantment() + ": " + enchName, 7) {
				@Override
				protected void onClick() {
					pickWeaponEnchant(wep);
				}
			};
			btnEnch.setRect(0, pos, w, BTN_H);
			content.add(btnEnch);
			pos = btnEnch.bottom() + GAP;

			EditScrollPane.ScrollButton btnAug = new EditScrollPane.ScrollButton(EditStrings.augment() + ": " + wep.augment.name(), 7) {
				@Override
				protected void onClick() {
					Weapon.Augment[] vals = Weapon.Augment.values();
					wep.augment = vals[(wep.augment.ordinal() + 1) % vals.length];
					notifyChanged();
				}
			};
			btnAug.setRect(0, pos, w, BTN_H);
			content.add(btnAug);
			pos = btnAug.bottom() + GAP;

			EditScrollPane.ScrollCheckBox cbHard = new EditScrollPane.ScrollCheckBox(EditStrings.hardened()) {
				@Override
				protected void onClick() {
					super.onClick();
					wep.enchantHardened = checked();
					notifyChanged();
				}
			};
			cbHard.checked(wep.enchantHardened);
			cbHard.setRect(0, pos, w, BTN_H);
			content.add(cbHard);
			pos = cbHard.bottom() + GAP;

			EditScrollPane.ScrollCheckBox cbMast = new EditScrollPane.ScrollCheckBox(EditStrings.mastery()) {
				@Override
				protected void onClick() {
					super.onClick();
					wep.masteryPotionBonus = checked();
					notifyChanged();
				}
			};
			cbMast.checked(wep.masteryPotionBonus);
			cbMast.setRect(0, pos, w, BTN_H);
			content.add(cbMast);
			pos = cbMast.bottom() + GAP;
		}

		// Armor-specific
		if (item instanceof Armor) {
			final Armor arm = (Armor) item;
			String glyphName = arm.glyph == null ? EditStrings.none() : Messages.titleCase(arm.glyph.name());
			EditScrollPane.ScrollButton btnGlyph = new EditScrollPane.ScrollButton(EditStrings.glyph() + ": " + glyphName, 7) {
				@Override
				protected void onClick() {
					pickArmorGlyph(arm);
				}
			};
			btnGlyph.setRect(0, pos, w, BTN_H);
			content.add(btnGlyph);
			pos = btnGlyph.bottom() + GAP;

			EditScrollPane.ScrollButton btnAug = new EditScrollPane.ScrollButton(EditStrings.augment() + ": " + arm.augment.name(), 7) {
				@Override
				protected void onClick() {
					Armor.Augment[] vals = Armor.Augment.values();
					arm.augment = vals[(arm.augment.ordinal() + 1) % vals.length];
					notifyChanged();
				}
			};
			btnAug.setRect(0, pos, w, BTN_H);
			content.add(btnAug);
			pos = btnAug.bottom() + GAP;

			EditScrollPane.ScrollCheckBox cbHard = new EditScrollPane.ScrollCheckBox(EditStrings.hardened()) {
				@Override
				protected void onClick() {
					super.onClick();
					arm.glyphHardened = checked();
					notifyChanged();
				}
			};
			cbHard.checked(arm.glyphHardened);
			cbHard.setRect(0, pos, w, BTN_H);
			content.add(cbHard);
			pos = cbHard.bottom() + GAP;

			EditScrollPane.ScrollCheckBox cbMast = new EditScrollPane.ScrollCheckBox(EditStrings.mastery()) {
				@Override
				protected void onClick() {
					super.onClick();
					arm.masteryPotionBonus = checked();
					notifyChanged();
				}
			};
			cbMast.checked(arm.masteryPotionBonus);
			cbMast.setRect(0, pos, w, BTN_H);
			content.add(cbMast);
			pos = cbMast.bottom() + GAP;
		}

		// Wand-specific
		if (item instanceof Wand) {
			final Wand wand = (Wand) item;
			pos = addIntStepper(content, w, pos, EditStrings.curCharges(), wand.curCharges, new IntConsumer() {
				@Override
				public void accept(int v) {
					wand.curCharges = Math.max(0, v);
					wand.curChargeKnown = true;
					notifyChanged();
				}
			});
			pos = addIntStepper(content, w, pos, EditStrings.maxCharges(), wand.maxCharges, new IntConsumer() {
				@Override
				public void accept(int v) {
					wand.maxCharges = Math.max(1, v);
					notifyChanged();
				}
			});
		}

		// Artifact-specific
		if (item instanceof Artifact) {
			final Artifact art = (Artifact) item;
			int curC = EditReflection.getInt(art, "charge", 0);
			int capC = EditReflection.getInt(art, "chargeCap", 0);
			pos = addIntStepper(content, w, pos, EditStrings.charge(), curC, new IntConsumer() {
				@Override
				public void accept(int v) {
					EditReflection.setInt(art, "charge", Math.max(0, v));
					notifyChanged();
				}
			});
			pos = addIntStepper(content, w, pos, EditStrings.chargeCap(), capC, new IntConsumer() {
				@Override
				public void accept(int v) {
					EditReflection.setInt(art, "chargeCap", Math.max(0, v));
					notifyChanged();
				}
			});
		}

		// Duplicate / Delete row
		float halfW = (w - GAP) / 2f;
		EditScrollPane.ScrollButton btnDup = new EditScrollPane.ScrollButton(EditStrings.duplicate(), 7) {
			@Override
			protected void onClick() {
				Item clone = duplicateItem(item);
				if (clone != null) {
					EditMod.giveItem(clone);
					if (onChange != null) onChange.run();
				}
			}
		};
		btnDup.icon(Icons.get(Icons.COPY));
		btnDup.setRect(0, pos + 2, halfW, BTN_H);
		content.add(btnDup);

		EditScrollPane.ScrollButton btnDel = new EditScrollPane.ScrollButton(EditStrings.delete(), 7) {
			@Override
			protected void onClick() {
				removeItemFromHero(item);
				Item.updateQuickslot();
				if (onChange != null) onChange.run();
				hide();
			}
		};
		btnDel.icon(Icons.get(Icons.CLOSE));
		btnDel.textColor(0xFF8888);
		btnDel.setRect(btnDup.right() + GAP, pos + 2, w - btnDup.right() - GAP, BTN_H);
		content.add(btnDel);
		pos = btnDup.bottom() + GAP;

		// Full reflection inspector
		EditScrollPane.ScrollButton btnInspect = new EditScrollPane.ScrollButton(EditStrings.allFields(), 7) {
			@Override
			protected void onClick() {
				GameScene.show(new WndFieldInspector(Messages.titleCase(item.title()), item, item.getClass(), false));
			}
		};
		btnInspect.icon(Icons.get(Icons.PREFS));
		btnInspect.setRect(0, pos, w, BTN_H);
		content.add(btnInspect);
		pos = btnInspect.bottom() + 4;

		content.setSize(winWidth, pos);
		scrollPane.setSize(scrollPane.width(), scrollPane.height());
		scrollPane.scrollTo(0, scrollY);
	}

	private float addIntStepper(Component parent, int w, float pos, final String label, final int current, final IntConsumer setter) {
		int smallW = 18;
		float midW = w - smallW * 2 - GAP * 2;

		EditScrollPane.ScrollButton btnMinus = new EditScrollPane.ScrollButton("-", 8) {
			@Override
			protected void onClick() {
				setter.accept(current - 1);
			}
		};
		btnMinus.setRect(0, pos, smallW, BTN_H);
		parent.add(btnMinus);

		EditScrollPane.ScrollButton btnVal = new EditScrollPane.ScrollButton(label + ": " + current, 7) {
			@Override
			protected void onClick() {
				GameScene.show(new WndTextInput(
						label,
						EditStrings.enterValue(label),
						String.valueOf(current),
						10,
						false,
						EditStrings.apply(),
						EditStrings.cancel()
				) {
					@Override
					public void onSelect(boolean positive, String text) {
						if (!positive || text == null) return;
						try {
							setter.accept(Integer.parseInt(text.trim()));
						} catch (NumberFormatException e) {
							GLog.w(EditStrings.invalidValue());
						}
					}
				});
			}
		};
		btnVal.setRect(btnMinus.right() + GAP, pos, midW, BTN_H);
		parent.add(btnVal);

		EditScrollPane.ScrollButton btnPlus = new EditScrollPane.ScrollButton("+", 8) {
			@Override
			protected void onClick() {
				setter.accept(current + 1);
			}
		};
		btnPlus.setRect(btnVal.right() + GAP, pos, smallW, BTN_H);
		parent.add(btnPlus);

		return btnVal.bottom() + GAP;
	}

	private void pickWeaponEnchant(final Weapon wep) {
		final ArrayList<Class<?>> list = new ArrayList<>();
		list.add(null);
		addAll(list, Weapon.Enchantment.common);
		addAll(list, Weapon.Enchantment.uncommon);
		addAll(list, Weapon.Enchantment.rare);
		addAll(list, Weapon.Enchantment.curses);

		String[] opts = new String[list.size()];
		opts[0] = EditStrings.none();
		for (int i = 1; i < list.size(); i++) {
			Weapon.Enchantment e = (Weapon.Enchantment) Reflection.newInstance(list.get(i));
			opts[i] = e != null ? Messages.titleCase(e.name()) : list.get(i).getSimpleName();
		}
		GameScene.show(new WndOptions(EditStrings.enchantment(), "", opts) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					wep.enchant(null);
				} else if (index > 0 && index < list.size()) {
					wep.enchant((Weapon.Enchantment) Reflection.newInstance(list.get(index)));
				}
				notifyChanged();
			}
		});
	}

	private void pickArmorGlyph(final Armor arm) {
		final ArrayList<Class<?>> list = new ArrayList<>();
		list.add(null);
		addAll(list, Armor.Glyph.common);
		addAll(list, Armor.Glyph.uncommon);
		addAll(list, Armor.Glyph.rare);
		addAll(list, Armor.Glyph.curses);

		String[] opts = new String[list.size()];
		opts[0] = EditStrings.none();
		for (int i = 1; i < list.size(); i++) {
			Armor.Glyph g = (Armor.Glyph) Reflection.newInstance(list.get(i));
			opts[i] = g != null ? Messages.titleCase(g.name()) : list.get(i).getSimpleName();
		}
		GameScene.show(new WndOptions(EditStrings.glyph(), "", opts) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					arm.inscribe(null);
				} else if (index > 0 && index < list.size()) {
					arm.inscribe((Armor.Glyph) Reflection.newInstance(list.get(index)));
				}
				notifyChanged();
			}
		});
	}

	private static void addAll(ArrayList<Class<?>> dst, Class<?>[] src) {
		if (src == null) return;
		for (Class<?> c : src) {
			if (c != null) dst.add(c);
		}
	}

	private static Item duplicateItem(Item src) {
		try {
			Bundle b = new Bundle();
			b.put("copy", src);
			return (Item) b.get("copy");
		} catch (Throwable t) {
			Item fresh = Reflection.newInstance(src.getClass());
			if (fresh != null) {
				fresh.level(src.level());
				fresh.quantity(src.quantity());
				fresh.identify(true);
			}
			return fresh;
		}
	}

	private static void removeItemFromHero(Item item) {
		if (Dungeon.hero == null || item == null) return;
		if (Dungeon.hero.belongings.weapon == item) {
			Dungeon.hero.belongings.weapon = null;
			return;
		}
		if (Dungeon.hero.belongings.armor == item) {
			Dungeon.hero.belongings.armor = null;
			return;
		}
		if (Dungeon.hero.belongings.artifact == item) {
			Dungeon.hero.belongings.artifact = null;
			return;
		}
		if (Dungeon.hero.belongings.misc == item) {
			Dungeon.hero.belongings.misc = null;
			return;
		}
		if (Dungeon.hero.belongings.ring == item) {
			Dungeon.hero.belongings.ring = null;
			return;
		}
		if (Dungeon.hero.belongings.secondWep == item) {
			Dungeon.hero.belongings.secondWep = null;
			return;
		}
		for (Bag bag : Dungeon.hero.belongings.getBags()) {
			if (bag != null && bag.items.contains(item)) {
				item.detachAll(bag);
				return;
			}
		}
	}

	private interface IntConsumer {
		void accept(int value);
	}
}
