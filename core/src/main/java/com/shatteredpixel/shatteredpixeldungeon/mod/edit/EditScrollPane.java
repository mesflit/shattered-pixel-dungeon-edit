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
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.PointerArea;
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
	}

	private final ContentGroup contentGroup;

	public EditScrollPane() {
		this(new ContentGroup());
	}

	private EditScrollPane(ContentGroup group) {
		super(group);
		this.contentGroup = group;
	}

	@Override
	public void onClick(float x, float y) {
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

	public static class ScrollButton extends RedButton implements ScrollClickable {

		public ScrollButton(String label) {
			super(label);
			disableHotArea();
		}

		public ScrollButton(String label, int size) {
			super(label, size);
			disableHotArea();
		}

		private void disableHotArea() {
			if (hotArea != null) {
				hotArea.active = false;
				hotArea.blockLevel = PointerArea.NEVER_BLOCK;
			}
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

	public static class ScrollCheckBox extends CheckBox implements ScrollClickable {

		public ScrollCheckBox(String label) {
			super(label);
			if (hotArea != null) {
				hotArea.active = false;
				hotArea.blockLevel = PointerArea.NEVER_BLOCK;
			}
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
