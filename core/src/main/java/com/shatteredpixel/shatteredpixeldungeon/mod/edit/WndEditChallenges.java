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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

import java.util.ArrayList;

public class WndEditChallenges extends Window {

	private static final int WIDTH = 124;
	private static final int BTN_HEIGHT = 16;
	private static final int GAP = 1;

	private final ArrayList<CheckBox> boxes = new ArrayList<>();

	public WndEditChallenges() {
		super();

		IconTitle title = new IconTitle(Icons.get(Icons.CHALLENGE_COLOR), EditStrings.editChallenges());
		title.setRect(0, 0, WIDTH, 0);
		add(title);

		float pos = title.bottom() + 2;

		for (int i = 0; i < Challenges.NAME_IDS.length; i++) {
			final String challenge = Challenges.NAME_IDS[i];
			CheckBox cb = new CheckBox(Messages.titleCase(Messages.get(Challenges.class, challenge)));
			cb.checked((Dungeon.challenges & Challenges.MASKS[i]) != 0);
			cb.setRect(0, pos, WIDTH, BTN_HEIGHT);
			add(cb);
			boxes.add(cb);
			pos = cb.bottom() + GAP;
		}

		RedButton btnApply = new RedButton(EditStrings.apply()) {
			@Override
			protected void onClick() {
				applyChallenges();
				hide();
			}
		};
		btnApply.setRect(0, pos + 2, WIDTH, 18);
		add(btnApply);

		resize(WIDTH, (int) btnApply.bottom());
	}

	private void applyChallenges() {
		int value = 0;
		for (int i = 0; i < boxes.size(); i++) {
			if (boxes.get(i).checked()) {
				value |= Challenges.MASKS[i];
			}
		}
		Dungeon.challenges = value;
	}

	@Override
	public void onBackPressed() {
		applyChallenges();
		super.onBackPressed();
	}
}
