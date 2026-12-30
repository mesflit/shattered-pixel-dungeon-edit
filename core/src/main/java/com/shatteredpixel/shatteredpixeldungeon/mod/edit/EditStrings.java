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

import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

public class EditStrings {

	public static boolean isTurkish() {
		return Messages.lang() == Languages.TURKISH;
	}

	public static String t(String en, String tr) {
		return isTurkish() ? tr : en;
	}

	public static String menuButton()       { return t("Edit Menu", "Düzenle"); }
	public static String editTitle()        { return t("Edit Mode", "Düzenleme Modu"); }

	// Tabs
	public static String tabHero()          { return t("Hero", "Kahraman"); }
	public static String tabSpawn()         { return t("Give Item", "Eşya Ver"); }
	public static String tabInventory()     { return t("Inventory", "Envanter"); }
	public static String tabBuffs()         { return t("Buffs & Mobs", "Etki & Yaratık"); }
	public static String tabWorld()         { return t("World & Values", "Dünya & Değerler"); }

	// Common buttons
	public static String apply()            { return t("Apply", "Uygula"); }
	public static String cancel()           { return t("Cancel", "İptal"); }
	public static String edit()             { return t("Edit", "Düzenle"); }
	public static String search()           { return t("Search", "Ara"); }
	public static String clear()            { return t("Clear", "Temizle"); }
	public static String none()             { return t("None", "Yok"); }
	public static String give()             { return t("Give", "Ver"); }
	public static String giveAndEdit()      { return t("Give & Edit", "Ver & Düzenle"); }
	public static String delete()           { return t("Delete", "Sil"); }
	public static String duplicate()        { return t("Duplicate", "Kopyala"); }
	public static String allFields()        { return t("All Fields (Inspector)", "Tüm Değerler (İncele)"); }
	public static String invalidValue()     { return t("Invalid value.", "Geçersiz değer."); }
	public static String updated()          { return t("Updated.", "Güncellendi."); }

	// Hero stats
	public static String fullHeal()         { return t("Full Heal", "Tam İyileş"); }
	public static String godShield()        { return t("+9999 Shield", "+9999 Kalkan"); }
	public static String reviveHero()       { return t("Revive", "Dirilt"); }
	public static String levelUp()          { return t("+1 Level", "+1 Seviye"); }
	public static String hp()               { return t("HP", "Can"); }
	public static String maxHp()            { return t("Max HP", "Maks Can"); }
	public static String strength()         { return t("Strength", "Güç (STR)"); }
	public static String level()            { return t("Level", "Seviye"); }
	public static String exp()              { return t("EXP", "Tecrübe"); }
	public static String gold()             { return t("Gold", "Altın"); }
	public static String energy()           { return t("Alchemy Energy", "Simya Enerjisi"); }
	public static String shield()           { return t("Shield", "Kalkan"); }
	public static String hunger()           { return t("Hunger (0=Full)", "Açlık (0=Tok)"); }
	public static String atkSkill()         { return t("Accuracy", "İsabet"); }
	public static String defSkill()         { return t("Evasion", "Kaçınma"); }
	public static String heroClass()        { return t("Hero Class", "Kahraman Sınıfı"); }
	public static String subClass()         { return t("Subclass", "Alt Sınıf"); }
	public static String armorAbility()     { return t("Armor Ability", "Zırh Yeteneği"); }
	public static String maxTalents()       { return t("Max Talents", "Yetenekleri Ful"); }

	// Items
	public static String equipment()        { return t("Equipment", "Ekipman"); }
	public static String consumables()      { return t("Consumables", "Tüketilebilir"); }
	public static String quantity()         { return t("Quantity", "Adet"); }
	public static String identified()       { return t("Identified", "Tanımlanmış"); }
	public static String cursed()           { return t("Cursed", "Lanetli"); }
	public static String enchantment()      { return t("Enchantment", "Büyü"); }
	public static String glyph()            { return t("Glyph", "Rün"); }
	public static String augment()          { return t("Augment", "Geliştirme"); }
	public static String hardened()         { return t("Hardened", "Sertleştirilmiş"); }
	public static String mastery()          { return t("Mastery (-2 STR)", "Ustalık (-2 STR)"); }
	public static String curCharges()       { return t("Cur Charges", "Mevcut Şarj"); }
	public static String maxCharges()       { return t("Max Charges", "Maks Şarj"); }
	public static String charge()           { return t("Charge", "Şarj"); }
	public static String chargeCap()        { return t("Charge Cap", "Şarj Limiti"); }
	public static String pickFromBag()      { return t("Pick From Bag", "Çantadan Seç"); }
	public static String equipped()         { return t("Equipped", "Kuşanılmış"); }
	public static String backpack()         { return t("Backpack", "Çanta"); }
	public static String givenItem(String name) {
		return t("Given: " + name, "Verildi: " + name);
	}
	public static String droppedItem(String name) {
		return t("Bag full, dropped: " + name, "Çanta dolu, yere bırakıldı: " + name);
	}

	// Buffs & Mobs
	public static String buffs()            { return t("Buffs", "Etkiler"); }
	public static String mobs()             { return t("Mobs", "Yaratıklar"); }
	public static String addBuff()          { return t("Add Buff", "Etki Ekle"); }
	public static String clearDebuffs()     { return t("Clear Debuffs", "Olumsuzları Sil"); }
	public static String activeBuffs()      { return t("Active Buffs", "Aktif Etkiler"); }
	public static String buffDuration()     { return t("Duration (turns)", "Süre (tur)"); }
	public static String removeBuff()       { return t("Remove Buff", "Etkiyi Kaldır"); }
	public static String spawnMob()         { return t("Spawn Mob", "Yaratık Çağır"); }
	public static String killAllMobs()      { return t("Kill All Enemies", "Tüm Düşmanları Öldür"); }
	public static String floorMobs()        { return t("Mobs on Floor", "Kattaki Yaratıklar"); }
	public static String killMob()          { return t("Kill", "Öldür"); }
	public static String alignment()        { return t("Alignment", "Taraf"); }

	// World & Inspector
	public static String teleportFloor()    { return t("Teleport to Floor", "Kata Işınlan"); }
	public static String revealFloor()      { return t("Reveal Floor", "Katı Aç"); }
	public static String identifyAll()      { return t("Identify Everything", "Her Şeyi Tanımla"); }
	public static String editChallenges()   { return t("Edit Challenges", "Zorlukları Düzenle"); }
	public static String universalValues()  { return t("Universal Value Editor", "Tüm Oyun Değerleri"); }
	public static String inspectHero()      { return t("Inspect Hero", "Kahraman Değerleri"); }
	public static String inspectDungeon()   { return t("Inspect Dungeon", "Zindan Değerleri"); }
	public static String inspectLevel()     { return t("Inspect Level", "Kat Değerleri"); }
	public static String inspectStats()     { return t("Inspect Statistics", "İstatistik Değerleri"); }
	public static String inspectBelongings(){ return t("Inspect Belongings", "Envanter Nesnesi"); }
	public static String enterValue(String name) {
		return t("Set value for " + name, name + " için yeni değer girin");
	}
	public static String filterHint()       { return t("Filter by name...", "İsme göre filtrele..."); }
	public static String noMatches()        { return t("No matching entries.", "Eşleşen kayıt yok."); }
}
