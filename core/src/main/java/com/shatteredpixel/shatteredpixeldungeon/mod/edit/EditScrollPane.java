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
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

public class EditScrollPane extends ScrollPane {

	public interface ScrollClickable {
		boolean handleScrollClick(float x, float y);
	}

	private static class ContentGroup extends Component {
		ArrayList<Gizmo> snapshot() {
			return members == null ? null : new ArrayList<>(members);
		}

		void destroyAll() {
			if (members != null) {
				ArrayList<Gizmo> copy = new ArrayList<>(members);
				for (Gizmo g : copy) {
					if (g != null) {
						g.destroy();
					}
				}
			}
			clear();
		}
	}

	private final ContentGroup contentGroup;

	public EditScrollPane() {
		this(new ContentGroup());
	}

	private EditScrollPane(ContentGroup group) {
		super(group);
		this.contentGroup = group;
	}

	public void clearContent() {
		contentGroup.destroyAll();
	}

	@Override
	public void onClick(float x, float y) {
		if (!isActive() || !isVisible()) return;
		ArrayList<Gizmo> snapshot = contentGroup.snapshot();
		if (snapshot == null) return;
		for (int i = snapshot.size() - 1; i >= 0; i--) {
			Gizmo g = snapshot.get(i);
			if (g instanceof ScrollClickable && g.active && g.visible) {
				if (((ScrollClickable) g).handleScrollClick(x, y)) {
					break;
				}
			}
		}
	}

	/**
	 * Native SPD-styled button for use inside EditScrollPane.
	 * Intentionally extends Component (not Button) so it creates NO global PointerArea or KeyEvent listener.
	 */
	public static class ScrollButton extends Component implements ScrollClickable {

		protected NinePatch bg;
		protected RenderedTextBlock text;
		protected Image icon;

		public ScrollButton(String label) {
			this(label, 9);
		}

		public ScrollButton(String label, int size) {
			super();
			bg = Chrome.get(Chrome.Type.RED_BUTTON);
			addToBack(bg);

			text = PixelScene.renderTextBlock(size);
			text.text(label);
			add(text);
		}

		public void text(String value) {
			text.text(value);
			layout();
		}

		public void textColor(int color) {
			text.hardlight(color);
		}

		public void icon(Image icon) {
			if (this.icon != null) {
				remove(this.icon);
			}
			this.icon = icon;
			if (this.icon != null) {
				add(this.icon);
				layout();
			}
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size(width, height);

			float componentWidth = 0;
			if (icon != null) componentWidth += icon.width() + 2;

			if (text != null && !text.text().isEmpty()) {
				int maxW = Math.max(12, (int) (width - componentWidth - bg.marginHor() - 2));
				text.maxWidth(maxW);
				componentWidth += text.width() + 2;
				text.setPos(
						x + (width + componentWidth) / 2f - text.width() - 1,
						y + (height - text.height()) / 2f
				);
				PixelScene.align(text);
			}

			if (icon != null) {
				icon.x = x + (width - componentWidth) / 2f + 1;
				icon.y = y + (height - icon.height()) / 2f;
				PixelScene.align(icon);
			}
		}

		protected void onClick() {
		}

		@Override
		public boolean handleScrollClick(float px, float py) {
			if (active && visible && inside(px, py)) {
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
				onClick();
				return true;
			}
			return false;
		}
	}

	/**
	 * Native SPD-styled checkbox for use inside EditScrollPane.
	 * Extends Component (not Button) so it creates NO global PointerArea or KeyEvent listener.
	 */
	public static class ScrollCheckBox extends Component implements ScrollClickable {

		private boolean checked = false;
		private NinePatch bg;
		private RenderedTextBlock text;
		private Image icon;

		public ScrollCheckBox(String label) {
			super();
			bg = Chrome.get(Chrome.Type.RED_BUTTON);
			addToBack(bg);

			text = PixelScene.renderTextBlock(8);
			text.text(label);
			add(text);

			icon = Icons.get(Icons.UNCHECKED);
			add(icon);
		}

		public boolean checked() {
			return checked;
		}

		public void checked(boolean value) {
			if (checked != value) {
				checked = value;
				icon.copy(Icons.get(checked ? Icons.CHECKED : Icons.UNCHECKED));
			}
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size(width, height);

			float iconMargin = (height - icon.height) / 2f;
			icon.x = x + width - iconMargin - icon.width;
			icon.y = y + iconMargin;
			PixelScene.align(icon);

			float textMargin = (height - text.height()) / 2f;
			int maxW = Math.max(16, (int) (icon.x - x - textMargin - 2));
			text.maxWidth(maxW);
			text.setPos(x + textMargin, y + (height - text.height()) / 2f);
			PixelScene.align(text);
		}

		protected void onClick() {
			checked(!checked);
		}

		@Override
		public boolean handleScrollClick(float px, float py) {
			if (active && visible && inside(px, py)) {
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
				onClick();
				return true;
			}
			return false;
		}
	}
}
