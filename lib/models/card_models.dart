import 'package:flutter/material.dart';

enum Rarity {
  n('N', Color(0xFF94A3B8), 45, 5, 25),
  r('R', Color(0xFF38BDF8), 30, 12, 60),
  sr('SR', Color(0xFFA855F7), 16, 30, 140),
  ssr('SSR', Color(0xFFF59E0B), 7, 80, 320),
  ur('UR', Color(0xFFFB7185), 2, 200, 750);

  final String label;
  final Color color;
  final int weight;
  final int dustValue;
  final int craftCost;
  const Rarity(this.label, this.color, this.weight, this.dustValue, this.craftCost);
}

enum PackType {
  basic('基础包', '常规全卡池随机抽取', Color(0xFF3B82F6)),
  limited('联动限定包', 'SR 以上概率大幅提升', Color(0xFFEC4899)),
  star('星辰精选包', '必出 SR 及以上高稀有卡', Color(0xFFF59E0B));

  final String label;
  final String desc;
  final Color color;
  const PackType(this.label, this.desc, this.color);
}

class VtuberCard {
  final String id;
  final String name;
  final String group;
  final Rarity rarity;
  final String quote;
  final String bio;
  final int roomId;
  final Color accent;

  const VtuberCard({
    required this.id,
    required this.name,
    required this.group,
    required this.rarity,
    required this.quote,
    required this.bio,
    required this.roomId,
    required this.accent,
  });
}

class DevLogEntry {
  final String id;
  final String date;
  final String tag;
  final String title;
  final String content;

  const DevLogEntry({
    required this.id,
    required this.date,
    required this.tag,
    required this.title,
    required this.content,
  });
}

class TrophyDef {
  final String id;
  final String title;
  final String desc;
  final IconData icon;

  const TrophyDef({
    required this.id,
    required this.title,
    required this.desc,
    required this.icon,
  });
}
