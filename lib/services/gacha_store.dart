import 'dart:convert';
import 'dart:math';
import 'package:flutter/material.dart';
import 'package:laplace_100bv/models/card_models.dart';
import 'package:laplace_100bv/services/laplace_api.dart';
import 'package:shared_preferences/shared_preferences.dart';

class GachaStore extends ChangeNotifier {
  static const _saveKey = 'laplace_100bv_save_v1';
  final Random _rng = Random();
  List<VtuberCard> pool = LaplaceApi.builtinCards;
  List<DevLogEntry> logs = LaplaceApi.fallbackLogs;
  String syncStatus = '正在同步...';
  int level = 1, exp = 0, openedPacks = 0, pityCount = 0, dust = 120, randomGiftTimes = 0;
  PackType selectedPack = PackType.basic;
  Map<PackType, int> inventory = {PackType.basic: 10, PackType.limited: 2, PackType.star: 1};
  Map<String, int> collection = {};
  Set<String> unlockedTrophies = {};

  static const List<TrophyDef> allTrophies = [
    TrophyDef(id: 'first_open', title: '初拆封口', desc: '首次打开 1 个卡包', icon: Icons.auto_awesome),
    TrophyDef(id: 'ten_pull', title: '十连起飞', desc: '累计开启 10 个卡包', icon: Icons.bolt),
    TrophyDef(id: 'fifty_pull', title: '拆包狂魔', desc: '累计开启 50 个卡包', icon: Icons.local_fire_department),
    TrophyDef(id: 'get_ur', title: '欧皇降临', desc: '获得任意一张 UR 卡牌', icon: Icons.workspace_premium),
    TrophyDef(id: 'half_codex', title: '半壁江山', desc: '图鉴收集达到 8 位主播', icon: Icons.collections_bookmark),
    TrophyDef(id: 'full_codex', title: '全图鉴制霸', desc: '收集全部图鉴卡牌', icon: Icons.emoji_events),
    TrophyDef(id: 'random_supply', title: '空投补给官', desc: '使用随机添加卡包 5 次', icon: Icons.card_giftcard),
  ];

  Future<void> init() async { await _load(); await refreshSync(); }
  Future<void> refreshSync() async {
    final sync = await LaplaceApi.syncFromWeb();
    pool = sync.cards; logs = sync.logs; syncStatus = sync.statusText;
    notifyListeners();
  }
  void selectPack(PackType p) { selectedPack = p; notifyListeners(); }

  String addRandomPacks() {
    final count = 1 + _rng.nextInt(5);
    final added = <PackType, int>{};
    for (var i = 0; i < count; i++) {
      final roll = _rng.nextInt(100);
      final t = roll < 60 ? PackType.basic : (roll < 88 ? PackType.limited : PackType.star);
      inventory[t] = (inventory[t] ?? 0) + 1;
      added[t] = (added[t] ?? 0) + 1;
    }
    randomGiftTimes++; _checkTrophies(); _save(); notifyListeners();
    return added.entries.map((e) => '${e.key.label}×${e.value}').join('、');
  }

  List<VtuberCard> openPacks(PackType type, int count) {
    final have = inventory[type] ?? 0;
    if (have < count) return [];
    inventory[type] = have - count;
    final results = <VtuberCard>[];
    for (var i = 0; i < count; i++) {
      final card = _rollCard(type);
      results.add(card);
      collection[card.id] = (collection[card.id] ?? 0) + 1;
      openedPacks++; exp += 20;
      while (exp >= level * 100) { exp -= level * 100; level++; }
    }
    _checkTrophies(); _save(); notifyListeners();
    return results;
  }

  VtuberCard _rollCard(PackType type) {
    pityCount++;
    Rarity target;
    if (pityCount >= 15) {
      target = _rng.nextInt(10) < 3 ? Rarity.ur : Rarity.ssr; pityCount = 0;
    } else if (type == PackType.star) {
      final r = _rng.nextInt(100);
      target = r < 55 ? Rarity.sr : (r < 88 ? Rarity.ssr : Rarity.ur);
      if (target == Rarity.ssr || target == Rarity.ur) pityCount = 0;
    } else if (type == PackType.limited) {
      final r = _rng.nextInt(100);
      target = r < 20 ? Rarity.n : (r < 50 ? Rarity.r : (r < 80 ? Rarity.sr : (r < 95 ? Rarity.ssr : Rarity.ur)));
      if (target == Rarity.ssr || target == Rarity.ur) pityCount = 0;
    } else {
      final r = _rng.nextInt(100);
      target = r < 45 ? Rarity.n : (r < 75 ? Rarity.r : (r < 91 ? Rarity.sr : (r < 98 ? Rarity.ssr : Rarity.ur)));
      if (target == Rarity.ssr || target == Rarity.ur) pityCount = 0;
    }
    final list = pool.where((c) => c.rarity == target).toList();
    return list.isEmpty ? pool[_rng.nextInt(pool.length)] : list[_rng.nextInt(list.length)];
  }

  bool decomposeDuplicate(VtuberCard card) {
    final cnt = collection[card.id] ?? 0;
    if (cnt <= 1) return false;
    collection[card.id] = cnt - 1; dust += card.rarity.dustValue;
    _save(); notifyListeners(); return true;
  }
  bool craftCard(VtuberCard card) {
    if (dust < card.rarity.craftCost) return false;
    dust -= card.rarity.craftCost; collection[card.id] = (collection[card.id] ?? 0) + 1;
    _checkTrophies(); _save(); notifyListeners(); return true;
  }
  void _checkTrophies() {
    if (openedPacks >= 1) unlockedTrophies.add('first_open');
    if (openedPacks >= 10) unlockedTrophies.add('ten_pull');
    if (openedPacks >= 50) unlockedTrophies.add('fifty_pull');
    if (collection.entries.any((e) => e.value > 0 && pool.any((c) => c.id == e.key && c.rarity == Rarity.ur))) unlockedTrophies.add('get_ur');
    if (collection.length >= 8) unlockedTrophies.add('half_codex');
    if (collection.length >= pool.length) unlockedTrophies.add('full_codex');
    if (randomGiftTimes >= 5) unlockedTrophies.add('random_supply');
  }
  String exportSaveJson() => jsonEncode({'level': level, 'exp': exp, 'openedPacks': openedPacks, 'pityCount': pityCount, 'dust': dust, 'randomGiftTimes': randomGiftTimes, 'inventory': {for (final e in inventory.entries) e.key.name: e.value}, 'collection': collection, 'trophies': unlockedTrophies.toList()});
  bool importSaveJson(String raw) {
    try {
      final m = jsonDecode(raw) as Map<String, dynamic>;
      level = (m['level'] as num?)?.toInt() ?? 1; exp = (m['exp'] as num?)?.toInt() ?? 0;
      openedPacks = (m['openedPacks'] as num?)?.toInt() ?? 0; pityCount = (m['pityCount'] as num?)?.toInt() ?? 0;
      dust = (m['dust'] as num?)?.toInt() ?? 0; randomGiftTimes = (m['randomGiftTimes'] as num?)?.toInt() ?? 0;
      if (m['inventory'] is Map) { for (final t in PackType.values) { inventory[t] = ((m['inventory'] as Map)[t.name] as num?)?.toInt() ?? 0; } }
      if (m['collection'] is Map) { collection = (m['collection'] as Map).map((k, v) => MapEntry(k.toString(), (v as num).toInt())); }
      if (m['trophies'] is List) { unlockedTrophies = (m['trophies'] as List).map((e) => e.toString()).toSet(); }
      _save(); notifyListeners(); return true;
    } catch (_) { return false; }
  }
  Future<void> _load() async { final p = await SharedPreferences.getInstance(); final r = p.getString(_saveKey); if (r != null && r.isNotEmpty) importSaveJson(r); }
  Future<void> _save() async { final p = await SharedPreferences.getInstance(); await p.setString(_saveKey, exportSaveJson()); }
}
