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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class WndSpawnItem extends Window {

	private static final int WIDTH_P = 124;
	private static final int WIDTH_L = 152;
	private static final int BTN_H = 16;
	private static final int GAP = 2;

	private final Class<? extends Item> itemClass;
	private final Item preview;

	private int level = 0;
	private int quantity = 1;
	private boolean identified = true;
	private boolean cursed = false;
	private Weapon.Enchantment selectedEnchant = null;
	private Armor.Glyph selectedGlyph = null;
	private Weapon.Augment wepAugment = Weapon.Augment.NONE;
	private Armor.Augment armAugment = Armor.Augment.NONE;

	private RedButton btnLevelVal;
	private RedButton btnQtyVal;
	private CheckBox cbIdentified;
	private CheckBox cbCursed;
	private RedButton btnEnchant;
	private RedButton btnAugment;

	public WndSpawnItem(Class<? extends Item> itemClass) {
		super();
		this.itemClass = itemClass;
		this.preview = Reflection.newInstance(itemClass);
		if (preview == null) {
			hide();
			return;
		}

		int w = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle title = new IconTitle(new ItemSprite(preview), Messages.titleCase(preview.trueName()));
		title.setRect(0, 0, w, 0);
		add(title);

		float pos = title.bottom() + GAP;

		boolean canUpgrade = preview.isUpgradable() || preview instanceof Artifact || preview instanceof Trinket;
		if (canUpgrade) {
			pos = addStepperRow(w, pos, EditStrings.level(), true);
		}

		if (preview.stackable) {
			pos = addStepperRow(w, pos, EditStrings.quantity(), false);
		}

		cbIdentified = new CheckBox(EditStrings.identified()) {
			@Override
			protected void onClick() {
				super.onClick();
				identified = checked();
			}
		};
		cbIdentified.checked(identified);
		cbIdentified.setRect(0, pos, w, BTN_H);
		add(cbIdentified);
		pos = cbIdentified.bottom() + GAP;

		if (canUpgrade || preview instanceof Weapon || preview instanceof Armor || preview instanceof Wand) {
			cbCursed = new CheckBox(EditStrings.cursed()) {
				@Override
				protected void onClick() {
					super.onClick();
					cursed = checked();
				}
			};
			cbCursed.checked(cursed);
			cbCursed.setRect(0, pos, w, BTN_H);
			add(cbCursed);
			pos = cbCursed.bottom() + GAP;
		}

		if (preview instanceof Weapon) {
			btnEnchant = new RedButton(enchantLabel(), 7) {
				@Override
				protected void onClick() {
					pickWeaponEnchant();
				}
			};
			btnEnchant.setRect(0, pos, w, BTN_H);
			add(btnEnchant);
			pos = btnEnchant.bottom() + GAP;

			btnAugment = new RedButton(augmentLabel(), 7) {
				@Override
				protected void onClick() {
					Weapon.Augment[] vals = Weapon.Augment.values();
					wepAugment = vals[(wepAugment.ordinal() + 1) % vals.length];
					text(augmentLabel());
				}
			};
			btnAugment.setRect(0, pos, w, BTN_H);
			add(btnAugment);
			pos = btnAugment.bottom() + GAP;
		} else if (preview instanceof Armor) {
			btnEnchant = new RedButton(glyphLabel(), 7) {
				@Override
				protected void onClick() {
					pickArmorGlyph();
				}
			};
			btnEnchant.setRect(0, pos, w, BTN_H);
			add(btnEnchant);
			pos = btnEnchant.bottom() + GAP;

			btnAugment = new RedButton(augmentLabel(), 7) {
				@Override
				protected void onClick() {
					Armor.Augment[] vals = Armor.Augment.values();
					armAugment = vals[(armAugment.ordinal() + 1) % vals.length];
					text(augmentLabel());
				}
			};
			btnAugment.setRect(0, pos, w, BTN_H);
			add(btnAugment);
			pos = btnAugment.bottom() + GAP;
		}

		float halfW = (w - GAP) / 2f;
		RedButton btnGive = new RedButton(EditStrings.give(), 8) {
			@Override
			protected void onClick() {
				Item created = buildItem();
				EditMod.giveItem(created);
				hide();
			}
		};
		btnGive.textColor(Window.TITLE_COLOR);
		btnGive.setRect(0, pos + 2, halfW, 18);
		add(btnGive);

		RedButton btnGiveEdit = new RedButton(EditStrings.giveAndEdit(), 7) {
			@Override
			protected void onClick() {
				Item created = buildItem();
				EditMod.giveItem(created);
				hide();
				GameScene.show(new WndItemEditor(created, null));
			}
		};
		btnGiveEdit.setRect(btnGive.right() + GAP, pos + 2, w - btnGive.right() - GAP, 18);
		add(btnGiveEdit);

		resize(w, (int) btnGive.bottom());
	}

	private float addStepperRow(int w, float pos, final String label, final boolean isLevel) {
		int smallW = 20;
		float midW = w - smallW * 2 - GAP * 2;

		RedButton btnMinus = new RedButton("-", 8) {
			@Override
			protected void onClick() {
				if (isLevel) {
					level--;
					updateStepperLabels();
				} else {
					quantity = Math.max(1, quantity - 1);
					updateStepperLabels();
				}
			}
		};
		btnMinus.setRect(0, pos, smallW, BTN_H);
		add(btnMinus);

		RedButton btnMid = new RedButton(isLevel ? (label + ": +" + level) : (label + ": " + quantity), 7) {
			@Override
			protected void onClick() {
				String cur = String.valueOf(isLevel ? level : quantity);
				GameScene.show(new WndTextInput(
						label,
						EditStrings.enterValue(label),
						cur,
						10,
						false,
						EditStrings.apply(),
						EditStrings.cancel()
				) {
					@Override
					public void onSelect(boolean positive, String text) {
						if (!positive || text == null) return;
						try {
							int v = Integer.parseInt(text.trim());
							if (isLevel) {
								level = v;
							} else {
								quantity = Math.max(1, v);
							}
							updateStepperLabels();
						} catch (NumberFormatException e) {
							GLog.w(EditStrings.invalidValue());
						}
					}
				});
			}
		};
		btnMid.setRect(btnMinus.right() + GAP, pos, midW, BTN_H);
		add(btnMid);
		if (isLevel) btnLevelVal = btnMid;
		else btnQtyVal = btnMid;

		RedButton btnPlus = new RedButton("+", 8) {
			@Override
			protected void onClick() {
				if (isLevel) {
					level++;
					updateStepperLabels();
				} else {
					quantity++;
					updateStepperLabels();
				}
			}
		};
		btnPlus.setRect(btnMid.right() + GAP, pos, smallW, BTN_H);
		add(btnPlus);

		return btnMid.bottom() + GAP;
	}

	private void updateStepperLabels() {
		if (btnLevelVal != null) {
			btnLevelVal.text(EditStrings.level() + ": " + (level >= 0 ? "+" + level : level));
		}
		if (btnQtyVal != null) {
			btnQtyVal.text(EditStrings.quantity() + ": " + quantity);
		}
	}

	private String enchantLabel() {
		String val = selectedEnchant == null ? EditStrings.none() : Messages.titleCase(selectedEnchant.name());
		return EditStrings.enchantment() + ": " + val;
	}

	private String glyphLabel() {
		String val = selectedGlyph == null ? EditStrings.none() : Messages.titleCase(selectedGlyph.name());
		return EditStrings.glyph() + ": " + val;
	}

	private String augmentLabel() {
		if (preview instanceof Weapon) {
			return EditStrings.augment() + ": " + wepAugment.name();
		} else {
			return EditStrings.augment() + ": " + armAugment.name();
		}
	}

	private void pickWeaponEnchant() {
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
					selectedEnchant = null;
				} else if (index > 0 && index < list.size()) {
					selectedEnchant = (Weapon.Enchantment) Reflection.newInstance(list.get(index));
				}
				if (btnEnchant != null) btnEnchant.text(enchantLabel());
			}
		});
	}

	private void pickArmorGlyph() {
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
					selectedGlyph = null;
				} else if (index > 0 && index < list.size()) {
					selectedGlyph = (Armor.Glyph) Reflection.newInstance(list.get(index));
				}
				if (btnEnchant != null) btnEnchant.text(glyphLabel());
			}
		});
	}

	private static void addAll(ArrayList<Class<?>> dst, Class<?>[] src) {
		if (src == null) return;
		for (Class<?> c : src) {
			if (c != null) dst.add(c);
		}
	}

	private Item buildItem() {
		Item item = Reflection.newInstance(itemClass);
		if (item == null) return null;

		if (item.isUpgradable() || item instanceof Artifact || item instanceof Trinket) {
			item.level(level);
			if (item instanceof Wand) {
				Wand w = (Wand) item;
				w.updateLevel();
				w.curCharges = w.maxCharges;
			}
		}
		if (item.stackable) {
			item.quantity(Math.max(1, quantity));
		}

		item.cursed = cursed;
		item.cursedKnown = identified;
		item.levelKnown = identified;
		if (identified) {
			item.identify(true);
		}

		if (item instanceof Weapon) {
			Weapon w = (Weapon) item;
			w.enchant(selectedEnchant);
			w.augment = wepAugment;
		} else if (item instanceof Armor) {
			Armor a = (Armor) item;
			a.inscribe(selectedGlyph);
			a.augment = armAugment;
		}

		return item;
	}
}
