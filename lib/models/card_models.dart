import 'package:flutter/material.dart';

enum Rarity {
  n('N', Color(0xFF94A3B8), 38, 5, 25),
  uc('UC', Color(0xFF4ADE80), 25, 8, 40),
  r('R', Color(0xFF38BDF8), 16, 15, 70),
  sr('SR', Color(0xFFA855F7), 10, 30, 140),
  ssr('SSR', Color(0xFFF59E0B), 6, 80, 320),
  ur('UR', Color(0xFFFB7185), 3, 180, 680),
  sp('SP', Color(0xFFEC4899), 1, 300, 1100),
  ssp('SSP', Color(0xFF22D3EE), 1, 500, 1800),
  sec('SEC', Color(0xFFFDE047), 1, 800, 2800);
  final String label;
  final Color color;
  final int weight, dustValue, craftCost;
  const Rarity(this.label, this.color, this.weight, this.dustValue, this.craftCost);
}

enum PackType {
  basic('基础包', '每包 1 张卡 · 全卡池', 1, Color(0xFF3B82F6)),
  newbie('新人包', '每包 5 张卡 · 含高概率 R+', 5, Color(0xFFEC4899)),
  goldReal('黄金真实主播包', '每包 3 张 · 必出 SSR+', 3, Color(0xFFF59E0B));
  final String label, desc;
  final int cardsPerPack;
  final Color color;
  const PackType(this.label, this.desc, this.cardsPerPack, this.color);
}

class VtuberCard {
  final String id, name, group, quote, bio, faceUrl;
  final int uid, roomId;
  final Rarity rarity;
  final Color accent;
  const VtuberCard({required this.id, required this.uid, required this.name, required this.group, required this.rarity, required this.quote, required this.bio, required this.roomId, this.faceUrl = '', required this.accent});
}

class DevLogEntry {
  final String id, date, tag, title, content;
  const DevLogEntry({required this.id, required this.date, required this.tag, required this.title, required this.content});
}

class TrophyDef {
  final String id, title, desc;
  final IconData icon;
  const TrophyDef({required this.id, required this.title, required this.desc, required this.icon});
}
