#!/usr/bin/env python3
"""Idempotently ensures the minimal EditMod hook exists in WndGame.java."""

import pathlib
import sys

WND_GAME = pathlib.Path(
    "core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/WndGame.java"
)

IMPORT_LINE = "import com.shatteredpixel.shatteredpixeldungeon.mod.edit.EditMod;"
HOOK_CALL = "EditMod.createMenuButton(this)"
HOOK_BLOCK = """\t\t// Edit Mod
\t\tif (Dungeon.hero != null) {
\t\t\taddButton( EditMod.createMenuButton(this) );
\t\t}
"""


def main() -> int:
    verify_only = "--verify" in sys.argv
    if not WND_GAME.exists():
        print(f"ERROR: {WND_GAME} not found", file=sys.stderr)
        return 1

    text = WND_GAME.read_text(encoding="utf-8")
    has_import = IMPORT_LINE in text
    has_hook = HOOK_CALL in text

    if has_import and has_hook:
        print("WndGame.java hook OK.")
        return 0

    if verify_only:
        print("ERROR: WndGame.java hook missing.", file=sys.stderr)
        return 1

    if not has_import:
        anchor = "import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;"
        if anchor in text:
            text = text.replace(anchor, anchor + "\n" + IMPORT_LINE, 1)
        else:
            pkg = "package com.shatteredpixel.shatteredpixeldungeon.windows;"
            text = text.replace(pkg, pkg + "\n\n" + IMPORT_LINE, 1)

    if not has_hook:
        anchors = [
            "\t\tcurBtn.icon(Icons.get(Icons.PREFS));\n",
            "\t\t// Challenges window\n",
            "\t\tresize( WIDTH, pos );",
        ]
        inserted = False
        for anchor in anchors:
            if anchor in text:
                if anchor.strip().startswith("curBtn.icon"):
                    text = text.replace(anchor, anchor + "\n" + HOOK_BLOCK, 1)
                else:
                    text = text.replace(anchor, HOOK_BLOCK + "\n" + anchor, 1)
                inserted = True
                break
        if not inserted:
            print("ERROR: Could not find insertion anchor in WndGame.java", file=sys.stderr)
            return 1

    WND_GAME.write_text(text, encoding="utf-8")
    print("Applied EditMod hook to WndGame.java.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
