import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'package:laplace_100bv/models/card_models.dart';

class LaplaceSyncResult {
  final List<VtuberCard> cards;
  final List<DevLogEntry> logs;
  final String statusText;
  const LaplaceSyncResult({required this.cards, required this.logs, required this.statusText});
}

class BiliLiveInfo {
  final bool isLive;
  final String title;
  const BiliLiveInfo({required this.isLive, required this.title});
}

class LaplaceApi {
  static const String targetUrl = 'https://' 'laplace.live/100bv';
  static const String biliLiveBase = 'https://' 'api.live.bilibili.com/room/v1/Room/get_info?room_id=';
  static const List<VtuberCard> builtinCards = [
    VtuberCard(id: 'v01', name: '明前奶绿', group: 'VirtuaReal', rarity: Rarity.ur, quote: '今天也要元气满满哦~', bio: '热爱游戏与杂谈的高人气虚拟主播。', roomId: 21452505, accent: Color(0xFF34D399)),
    VtuberCard(id: 'v02', name: '星街彗星', group: 'hololive', rarity: Rarity.ur, quote: '今日もかわいい！', bio: '永远 18 岁的彗星偶像虚拟歌姬。', roomId: 190577, accent: Color(0xFF38BDF8)),
    VtuberCard(id: 'v03', name: '嘉然Diana', group: 'A-SOUL', rarity: Rarity.ssr, quote: '嘉心糖们晚上好呀！', bio: '枝江甜心舞担与歌回主播。', roomId: 22637261, accent: Color(0xFFFB7185)),
    VtuberCard(id: 'v04', name: '七海Nana7mi', group: 'VirtuaReal', rarity: Rarity.ssr, quote: '鲨鱼出没注意！', bio: '高能整活与游戏直播担当。', roomId: 21452505, accent: Color(0xFF60A5FA)),
    VtuberCard(id: 'v05', name: '东雪莲', group: '个人势', rarity: Rarity.ssr, quote: '雪莲花开~', bio: '温柔声线日语杂谈与歌回主播。', roomId: 23764021, accent: Color(0xFFC084FC)),
    VtuberCard(id: 'v06', name: '永雏塔菲', group: '个人势', rarity: Rarity.ssr, quote: '关注永雏塔菲喵！', bio: '鬼才整活与二次元互动主播。', roomId: 22603245, accent: Color(0xFFF472B6)),
    VtuberCard(id: 'v07', name: '乃琳Eileen', group: 'A-SOUL', rarity: Rarity.sr, quote: '今晚听点什么歌呢？', bio: '成熟御姐音质与夜谈电台主播。', roomId: 22625027, accent: Color(0xFFA78BFA)),
    VtuberCard(id: 'v08', name: '贝拉Kira', group: 'A-SOUL', rarity: Rarity.sr, quote: '一起练舞吧！', bio: '舞台表现力满分的队长担当。', roomId: 22632424, accent: Color(0xFFFBBF24)),
    VtuberCard(id: 'v09', name: '阿萨Aza', group: 'VirtuaReal', rarity: Rarity.sr, quote: '来杯咖啡放松一下。', bio: '磁性声线与剧情向游戏主播。', roomId: 21672023, accent: Color(0xFF818CF8)),
    VtuberCard(id: 'v10', name: '露早Gogo', group: 'EOE', rarity: Rarity.sr, quote: '早安午安晚安~', bio: '活力四射的歌势虚拟偶像。', roomId: 25667461, accent: Color(0xFF4ADE80)),
    VtuberCard(id: 'v11', name: '恬豆發芽了', group: 'EOE', rarity: Rarity.r, quote: '今天也要努力发芽！', bio: '甜美唱跳型虚拟艺人。', roomId: 25667464, accent: Color(0xFFFCD34D)),
    VtuberCard(id: 'v12', name: '柚恩不加糖', group: 'EOE', rarity: Rarity.r, quote: '微糖少冰刚刚好。', bio: '清爽歌回与日常互动主播。', roomId: 25667462, accent: Color(0xFF2DD4BF)),
    VtuberCard(id: 'v13', name: '古守血遊', group: '个人势', rarity: Rarity.r, quote: '欢迎来到古守的领域。', bio: '硬核动作游戏与杂谈主播。', roomId: 23311859, accent: Color(0xFFEF4444)),
    VtuberCard(id: 'v14', name: '泽音Melody', group: '个人势', rarity: Rarity.r, quote: '晚安音悦生~', bio: '治愈系歌势与日常分享主播。', roomId: 24729238, accent: Color(0xFFF9A8D4)),
    VtuberCard(id: 'v15', name: '小希小桃', group: '虚研社', rarity: Rarity.n, quote: '双倍快乐上线！', bio: '经典双子相声与游戏实况。', roomId: 5050, accent: Color(0xFF38BDF8)),
    VtuberCard(id: 'v16', name: '扇宝', group: 'VirtuaReal', rarity: Rarity.n, quote: '摇起小扇子~', bio: '国风氛围与轻松聊播担当。', roomId: 22994740, accent: Color(0xFF94A3B8)),
  ];
  static const List<DevLogEntry> fallbackLogs = [
    DevLogEntry(id: '#212', date: '2026/11/16', tag: 'Random Shit', title: '儿子追星与日常杂谈', content: '花了我十几万全日本追星，原来追的是星街彗星。'),
    DevLogEntry(id: '#211', date: '2026/11/03', tag: 'Random Shit', title: '活动现场小作文', content: '实力才是硬道理，作品才是底气。'),
    DevLogEntry(id: '#210', date: '2026/10/23', tag: 'DevLog', title: '100B VTubers 卡包系统', content: '新增轻点卡包、沿封口滑动拆包与图鉴奖杯。'),
  ];
  static Future<LaplaceSyncResult> syncFromWeb() async {
    try {
      final resp = await http.get(Uri.parse(targetUrl)).timeout(const Duration(seconds: 10));
      if (resp.statusCode == 200 && resp.body.isNotEmpty) {
        final logs = <DevLogEntry>[];
        for (final m in RegExp(r'(#\d{2,4})[^\n<]{0,60}(\d{4}/\d{2}/\d{2})').allMatches(resp.body)) {
          final id = m.group(1) ?? '';
          final date = m.group(2) ?? '';
          if (logs.every((e) => e.id != id)) {
            logs.add(DevLogEntry(id: id, date: date, tag: 'LAPLACE 同步', title: '开发日志 $id', content: '已从 laplace.live/100bv 同步日志条目 $id（$date）。'));
          }
        }
        return LaplaceSyncResult(cards: builtinCards, logs: logs.isNotEmpty ? [...logs, ...fallbackLogs] : fallbackLogs, statusText: '已同步 laplace.live/100bv（${builtinCards.length} 张）');
      }
    } catch (_) {}
    return const LaplaceSyncResult(cards: builtinCards, logs: fallbackLogs, statusText: '离线兜底卡池（16 张）');
  }
  static Future<BiliLiveInfo?> fetchLive(int roomId) async {
    try {
      final resp = await http.get(Uri.parse('$biliLiveBase$roomId')).timeout(const Duration(seconds: 6));
      if (resp.statusCode == 200) {
        final m = jsonDecode(resp.body) as Map<String, dynamic>;
        if (m['code'] == 0 && m['data'] is Map) {
          final d = m['data'] as Map<String, dynamic>;
          return BiliLiveInfo(isLive: d['live_status'] == 1, title: d['title']?.toString() ?? '');
        }
      }
    } catch (_) {}
    return null;
  }
}
