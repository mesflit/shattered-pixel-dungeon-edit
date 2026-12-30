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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

public class EditReflection {

	public static class FieldEntry {
		public final Field field;
		public final Object owner;
		public final boolean isStatic;
		public final String name;
		public final String declaringName;

		public FieldEntry(Field field, Object owner, boolean isStatic) {
			this.field = field;
			this.owner = owner;
			this.isStatic = isStatic;
			this.name = field.getName();
			this.declaringName = field.getDeclaringClass().getSimpleName();
		}

		public Object get() {
			try {
				field.setAccessible(true);
				return field.get(isStatic ? null : owner);
			} catch (Throwable t) {
				return "<err>";
			}
		}

		public boolean set(Object val) {
			try {
				field.setAccessible(true);
				field.set(isStatic ? null : owner, val);
				return true;
			} catch (Throwable t) {
				return false;
			}
		}

		public Class<?> type() {
			return field.getType();
		}

		public boolean isDirectlyEditable() {
			Class<?> t = type();
			return t == int.class || t == Integer.class
					|| t == float.class || t == Float.class
					|| t == double.class || t == Double.class
					|| t == long.class || t == Long.class
					|| t == short.class || t == Short.class
					|| t == byte.class || t == Byte.class
					|| t == boolean.class || t == Boolean.class
					|| t == String.class
					|| t.isEnum();
		}

		public boolean isInspectableObject() {
			if (isDirectlyEditable()) return false;
			Object v = get();
			if (v == null || v instanceof String) return false;
			Class<?> c = v.getClass();
			return !c.isArray() && !c.isPrimitive();
		}

		public String formatValue() {
			Object v = get();
			if (v == null) return "null";
			if (v instanceof Float) {
				float f = (Float) v;
				if (f == (long) f) return String.format(Locale.ROOT, "%d", (long) f);
				return String.format(Locale.ROOT, "%.2f", f);
			}
			if (v instanceof Double) {
				double d = (Double) v;
				if (d == (long) d) return String.format(Locale.ROOT, "%d", (long) d);
				return String.format(Locale.ROOT, "%.2f", d);
			}
			if (v.getClass().isArray()) {
				return v.getClass().getComponentType().getSimpleName() + "[" + java.lang.reflect.Array.getLength(v) + "]";
			}
			String s = String.valueOf(v);
			if (s.length() > 28) {
				return s.substring(0, 25) + "...";
			}
			return s;
		}
	}

	public static List<FieldEntry> getFields(Object target, Class<?> cls, boolean staticOnly) {
		ArrayList<FieldEntry> list = new ArrayList<>();
		HashSet<String> seen = new HashSet<>();
		if (cls == null && target != null) {
			cls = target.getClass();
		}
		if (cls == null) return list;

		Class<?> cur = cls;
		while (cur != null && cur != Object.class) {
			Field[] declared;
			try {
				declared = cur.getDeclaredFields();
			} catch (Throwable t) {
				break;
			}
			for (Field f : declared) {
				int mods = f.getModifiers();
				if (f.isSynthetic() || f.getName().contains("$")) continue;
				boolean isStat = Modifier.isStatic(mods);
				if (staticOnly != isStat) continue;
				if (Modifier.isFinal(mods)) continue;
				if (!seen.add(f.getName())) continue;
				list.add(new FieldEntry(f, target, isStat));
			}
			if (staticOnly) break;
			cur = cur.getSuperclass();
		}

		Collections.sort(list, new Comparator<FieldEntry>() {
			@Override
			public int compare(FieldEntry a, FieldEntry b) {
				int ea = a.isDirectlyEditable() ? 0 : 1;
				int eb = b.isDirectlyEditable() ? 0 : 1;
				if (ea != eb) return ea - eb;
				return a.name.compareToIgnoreCase(b.name);
			}
		});
		return list;
	}

	public static boolean parseAndSet(FieldEntry entry, String text) {
		if (entry == null || text == null) return false;
		Class<?> t = entry.type();
		String trimmed = text.trim();
		try {
			if (t == int.class || t == Integer.class) {
				return entry.set(Integer.parseInt(trimmed));
			} else if (t == float.class || t == Float.class) {
				return entry.set(Float.parseFloat(trimmed));
			} else if (t == double.class || t == Double.class) {
				return entry.set(Double.parseDouble(trimmed));
			} else if (t == long.class || t == Long.class) {
				return entry.set(Long.parseLong(trimmed));
			} else if (t == short.class || t == Short.class) {
				return entry.set(Short.parseShort(trimmed));
			} else if (t == byte.class || t == Byte.class) {
				return entry.set(Byte.parseByte(trimmed));
			} else if (t == boolean.class || t == Boolean.class) {
				return entry.set(Boolean.parseBoolean(trimmed));
			} else if (t == String.class) {
				return entry.set(text);
			}
		} catch (Throwable ignored) {
			return false;
		}
		return false;
	}

	public static Field findField(Class<?> cls, String name) {
		Class<?> cur = cls;
		while (cur != null && cur != Object.class) {
			try {
				Field f = cur.getDeclaredField(name);
				f.setAccessible(true);
				return f;
			} catch (NoSuchFieldException e) {
				cur = cur.getSuperclass();
			} catch (Throwable t) {
				return null;
			}
		}
		return null;
	}

	public static int getInt(Object obj, String fieldName, int fallback) {
		if (obj == null) return fallback;
		Field f = findField(obj.getClass(), fieldName);
		if (f == null) return fallback;
		try {
			return f.getInt(obj);
		} catch (Throwable t) {
			return fallback;
		}
	}

	public static boolean setInt(Object obj, String fieldName, int value) {
		if (obj == null) return false;
		Field f = findField(obj.getClass(), fieldName);
		if (f == null) return false;
		try {
			f.setInt(obj, value);
			return true;
		} catch (Throwable t) {
			return false;
		}
	}

	public static float getFloat(Object obj, String fieldName, float fallback) {
		if (obj == null) return fallback;
		Field f = findField(obj.getClass(), fieldName);
		if (f == null) return fallback;
		try {
			return f.getFloat(obj);
		} catch (Throwable t) {
			return fallback;
		}
	}

	public static boolean setFloat(Object obj, String fieldName, float value) {
		if (obj == null) return false;
		Field f = findField(obj.getClass(), fieldName);
		if (f == null) return false;
		try {
			f.setFloat(obj, value);
			return true;
		} catch (Throwable t) {
			return false;
		}
	}
}
