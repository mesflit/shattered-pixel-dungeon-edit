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
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WndFieldInspector extends Window {

	private final String titleText;
	private final Object targetObj;
	private final Class<?> targetClass;
	private final boolean staticOnly;
	private String filterText = "";

	private int winWidth;
	private int winHeight;
	private float listTop;
	private float listHeight;

	private EditScrollPane listPane;
	private RedButton btnFilter;
	private final ArrayList<FieldRow> rows = new ArrayList<>();

	public WndFieldInspector(String title, Object targetObj, Class<?> targetClass, boolean staticOnly) {
		super();
		this.titleText = title;
		this.targetObj = targetObj;
		this.targetClass = targetClass != null ? targetClass : (targetObj != null ? targetObj.getClass() : null);
		this.staticOnly = staticOnly;

		winWidth = PixelScene.landscape() ? 186 : 124;
		winHeight = PixelScene.landscape() ? 146 : 168;
		int maxW = Math.max(108, PixelScene.uiCamera.width - 16);
		int maxH = Math.max(110, PixelScene.uiCamera.height - 24);
		winWidth = Math.min(winWidth, maxW);
		winHeight = Math.min(winHeight, maxH);

		IconTitle header = new IconTitle(Icons.get(Icons.PREFS), titleText);
		header.setRect(0, 0, winWidth, 0);
		add(header);

		float top = header.bottom() + 2;

		btnFilter = new RedButton(EditStrings.search(), 7) {
			@Override
			protected void onClick() {
				GameScene.show(new WndTextInput(
						EditStrings.search(),
						EditStrings.filterHint(),
						filterText,
						40,
						false,
						EditStrings.apply(),
						EditStrings.clear()
				) {
					@Override
					public void onSelect(boolean positive, String text) {
						filterText = positive && text != null ? text.trim() : "";
						rebuildList();
					}
				});
			}
		};
		btnFilter.icon(Icons.get(Icons.MAGNIFY));
		btnFilter.setRect(0, top, winWidth, 16);
		add(btnFilter);

		listTop = btnFilter.bottom() + 2;
		listHeight = winHeight - listTop;

		listPane = new EditScrollPane();
		add(listPane);

		resize(winWidth, winHeight);
		listPane.setRect(0, listTop, winWidth, listHeight);
		rebuildList();
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (listPane != null) {
			listPane.setRect(0, listTop, winWidth, listHeight);
		}
	}

	private void rebuildList() {
		if (filterText.isEmpty()) {
			btnFilter.text(EditStrings.search());
		} else {
			btnFilter.text(EditStrings.search() + ": " + filterText);
		}

		Component content = listPane.content();
		listPane.clearContent();
		rows.clear();

		List<EditReflection.FieldEntry> all = EditReflection.getFields(targetObj, targetClass, staticOnly);
		String lower = filterText.toLowerCase(Locale.ROOT);

		float pos = 0;
		for (EditReflection.FieldEntry entry : all) {
			if (!lower.isEmpty() && !entry.name.toLowerCase(Locale.ROOT).contains(lower)) {
				continue;
			}
			FieldRow row = new FieldRow(entry);
			row.setRect(0, pos, winWidth - 3, 18);
			content.add(row);
			rows.add(row);
			pos += 19;
		}

		if (rows.isEmpty()) {
			RenderedTextBlock empty = PixelScene.renderTextBlock(EditStrings.noMatches(), 7);
			empty.maxWidth(winWidth - 6);
			empty.setPos(3, 6);
			content.add(empty);
			pos = empty.bottom() + 6;
		}

		content.setSize(winWidth, pos);
		listPane.setSize(listPane.width(), listPane.height());
		listPane.scrollTo(0, 0);
	}

	private void editEntry(final EditReflection.FieldEntry entry) {
		Class<?> type = entry.type();

		if (type == boolean.class || type == Boolean.class) {
			Object cur = entry.get();
			boolean next = !(cur instanceof Boolean && (Boolean) cur);
			entry.set(next);
			onValueChanged();
			return;
		}

		if (type.isEnum()) {
			final Object[] constants = type.getEnumConstants();
			if (constants == null || constants.length == 0) return;
			String[] names = new String[constants.length];
			for (int i = 0; i < constants.length; i++) {
				names[i] = constants[i].toString();
			}
			GameScene.show(new WndOptions(entry.name, type.getSimpleName(), names) {
				@Override
				protected void onSelect(int index) {
					if (index >= 0 && index < constants.length) {
						entry.set(constants[index]);
						onValueChanged();
					}
				}
			});
			return;
		}

		if (entry.isDirectlyEditable()) {
			Object cur = entry.get();
			String init = cur == null ? "" : String.valueOf(cur);
			GameScene.show(new WndTextInput(
					entry.name,
					EditStrings.enterValue(entry.name) + " (" + type.getSimpleName() + ")",
					init,
					64,
					false,
					EditStrings.apply(),
					EditStrings.cancel()
			) {
				@Override
				public void onSelect(boolean positive, String text) {
					if (!positive) return;
					if (EditReflection.parseAndSet(entry, text)) {
						onValueChanged();
					} else {
						GLog.w(EditStrings.invalidValue());
					}
				}
			});
			return;
		}

		if (entry.isInspectableObject()) {
			Object nested = entry.get();
			if (nested != null) {
				GameScene.show(new WndFieldInspector(
						entry.name + " (" + nested.getClass().getSimpleName() + ")",
						nested,
						nested.getClass(),
						false
				));
			}
		}
	}

	private void onValueChanged() {
		Item.updateQuickslot();
		BuffIndicator.refreshHero();
		GameScene.updateFog();
		rebuildList();
	}

	private class FieldRow extends Component implements EditScrollPane.ScrollClickable {
		private final EditReflection.FieldEntry entry;
		private ColorBlock bg;
		private ColorBlock sep;
		private RenderedTextBlock txtName;
		private RenderedTextBlock txtVal;

		public FieldRow(EditReflection.FieldEntry entry) {
			super();
			this.entry = entry;

			bg = new ColorBlock(1, 1, 0x33333333);
			add(bg);

			sep = new ColorBlock(1, 1, 0xFF222222);
			add(sep);

			txtName = PixelScene.renderTextBlock(entry.name, 6);
			if (entry.isDirectlyEditable()) {
				txtName.hardlight(0xFFFFFF);
			} else if (entry.isInspectableObject()) {
				txtName.hardlight(0x88CCFF);
			} else {
				txtName.hardlight(0x999999);
			}
			add(txtName);

			String valStr = entry.formatValue();
			if (entry.isInspectableObject()) {
				valStr = "[" + entry.get().getClass().getSimpleName() + " >]";
			}
			txtVal = PixelScene.renderTextBlock(valStr, 6);
			if (entry.type() == boolean.class || entry.type() == Boolean.class) {
				Object v = entry.get();
				txtVal.hardlight((v instanceof Boolean && (Boolean) v) ? 0x44FF44 : 0xFF6666);
			} else if (entry.isDirectlyEditable()) {
				txtVal.hardlight(Window.TITLE_COLOR);
			} else {
				txtVal.hardlight(0x88CCFF);
			}
			add(txtVal);
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			bg.size(width, height - 1);

			sep.x = x;
			sep.y = y + height - 1;
			sep.size(width, 1);

			int valMax = Math.max(36, (int) (width * 0.45f));
			txtVal.maxWidth(valMax);
			txtVal.setPos(x + width - txtVal.width() - 2, y + (height - txtVal.height()) / 2f);
			PixelScene.align(txtVal);

			int nameMax = Math.max(40, (int) (txtVal.left() - x - 4));
			txtName.maxWidth(nameMax);
			txtName.setPos(x + 2, y + (height - txtName.height()) / 2f);
			PixelScene.align(txtName);
		}

		@Override
		public boolean handleScrollClick(float px, float py) {
			if (inside(px, py)) {
				if (entry.isDirectlyEditable() || entry.isInspectableObject()) {
					Sample.INSTANCE.play(Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f);
					editEntry(entry);
				}
				return true;
			}
			return false;
		}
	}
}
