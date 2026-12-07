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
  static const String rosterUrl = 'https://' 'stats.nailv.live/laplace/vtuber-roster';
  static const String biliLiveBase = 'https://' 'api.live.bilibili.com/room/v1/Room/get_info?room_id=';
  static const String biliMasterBase = 'https://' 'api.live.bilibili.com/live_user/v1/Master/info?uid=';
  static final Map<int, String> _faceCache = {};
  static String buildFaceUrl(int uid, String facePath) {
    if (facePath.isEmpty || facePath.contains('noface')) return '';
    if (facePath.startsWith('http')) return facePath;
    return 'https://' 'i${uid % 3}.hdslb.com$facePath@256w_256h.webp';
  }
  static const List<VtuberCard> builtinCards = [
    VtuberCard(id: 'B504062903', uid: 504062903, name: '尤菲黎娅_Eupheria', group: 'MoeLive', rarity: Rarity.ssr, quote: 'MoeLive 闪耀登场！', bio: 'MoeLive 所属真实虚拟主播。', roomId: 22603245, accent: Color(0xFFF59E0B)),
    VtuberCard(id: 'B434334701', uid: 434334701, name: '七海Nana7mi', group: 'VirtuaReal', rarity: Rarity.ur, quote: '鲨鱼出没注意！', bio: '高能整活与游戏直播担当。', roomId: 21452505, accent: Color(0xFF60A5FA)),
    VtuberCard(id: 'B672328094', uid: 672328094, name: '嘉然Diana', group: 'A-SOUL', rarity: Rarity.ur, quote: '嘉心糖们晚上好呀！', bio: '枝江甜心舞担与歌回主播。', roomId: 22637261, accent: Color(0xFFFB7185)),
    VtuberCard(id: 'B1437582453', uid: 1437582453, name: '星街彗星', group: 'hololive', rarity: Rarity.sec, quote: '今日もかわいい！', bio: '永远 18 岁的彗星偶像虚拟歌姬。', roomId: 190577, accent: Color(0xFF38BDF8)),
    VtuberCard(id: 'B477317922', uid: 477317922, name: '明前奶绿', group: 'VirtuaReal', rarity: Rarity.ssp, quote: '今天也要元气满满哦~', bio: '热爱游戏与杂谈的高人气虚拟主播。', roomId: 21452505, accent: Color(0xFF34D399)),
    VtuberCard(id: 'B406805563', uid: 406805563, name: '东雪莲', group: '个人势', rarity: Rarity.sp, quote: '雪莲花开~', bio: '温柔声线日语杂谈与歌回主播。', roomId: 23764021, accent: Color(0xFFC084FC)),
    VtuberCard(id: 'B1265680561', uid: 1265680561, name: '永雏塔菲', group: '个人势', rarity: Rarity.ssr, quote: '关注永雏塔菲喵！', bio: '鬼才整活与二次元互动主播。', roomId: 22603245, accent: Color(0xFFF472B6)),
    VtuberCard(id: 'B672342685', uid: 672342685, name: '乃琳Eileen', group: 'A-SOUL', rarity: Rarity.sr, quote: '今晚听点什么歌呢？', bio: '成熟御姐音质与夜谈电台主播。', roomId: 22625027, accent: Color(0xFFA78BFA)),
    VtuberCard(id: 'B672353429', uid: 672353429, name: '贝拉Kira', group: 'A-SOUL', rarity: Rarity.sr, quote: '一起练舞吧！', bio: '舞台表现力满分的队长担当。', roomId: 22632424, accent: Color(0xFFFBBF24)),
    VtuberCard(id: 'B480680646', uid: 480680646, name: '阿萨Aza', group: 'VirtuaReal', rarity: Rarity.sr, quote: '来杯咖啡放松一下。', bio: '磁性声线与剧情向游戏主播。', roomId: 21672023, accent: Color(0xFF818CF8)),
    VtuberCard(id: 'B2018113152', uid: 2018113152, name: '露早Gogo', group: 'EOE', rarity: Rarity.r, quote: '早安午安晚安~', bio: '活力四射的歌势虚拟偶像。', roomId: 25667461, accent: Color(0xFF4ADE80)),
    VtuberCard(id: 'B1438704352', uid: 1438704352, name: '古守血遊', group: '个人势', rarity: Rarity.r, quote: '欢迎来到古守的领域。', bio: '硬核动作游戏与杂谈主播。', roomId: 23311859, accent: Color(0xFFEF4444)),
    VtuberCard(id: 'B3493136052', uid: 3493136052, name: '泽音Melody', group: '个人势', rarity: Rarity.uc, quote: '晚安音悦生~', bio: '治愈系歌势与日常分享主播。', roomId: 24729238, accent: Color(0xFFF9A8D4)),
    VtuberCard(id: 'B5563350', uid: 5563350, name: '小希小桃', group: '虚研社', rarity: Rarity.uc, quote: '双倍快乐上线！', bio: '经典双子相声与游戏实况。', roomId: 5050, accent: Color(0xFF38BDF8)),
    VtuberCard(id: 'B472845981', uid: 472845981, name: '扇宝', group: 'VirtuaReal', rarity: Rarity.n, quote: '摇起小扇子~', bio: '国风氛围与轻松聊播担当。', roomId: 22994740, accent: Color(0xFF94A3B8)),
    VtuberCard(id: 'B1669777785', uid: 1669777785, name: '恬豆發芽了', group: 'EOE', rarity: Rarity.n, quote: '今天也要努力发芽！', bio: '甜美唱跳型虚拟艺人。', roomId: 25667464, accent: Color(0xFFFCD34D)),
  ];
  static const List<DevLogEntry> fallbackLogs = [
    DevLogEntry(id: '#212', date: '2026/11/16', tag: 'Random Shit', title: '儿子追星与日常杂谈', content: '花了我十几万全日本追星，原来追的是星街彗星。'),
    DevLogEntry(id: '#211', date: '2026/11/03', tag: 'Random Shit', title: '活动现场小作文', content: '实力才是硬道理，作品才是底气。'),
    DevLogEntry(id: '#210', date: '2026/10/23', tag: 'DevLog', title: '100B VTubers 卡包系统', content: '新增轻点卡包、沿封口滑动拆包与图鉴奖杯。'),
  ];
  static Rarity _rar(int i) => i < 2 ? Rarity.sec : (i < 5 ? Rarity.ssp : (i < 10 ? Rarity.sp : (i < 20 ? Rarity.ur : (i < 45 ? Rarity.ssr : (i < 90 ? Rarity.sr : (i < 150 ? Rarity.r : (i < 220 ? Rarity.uc : Rarity.n)))))));
  static Future<LaplaceSyncResult> syncFromWeb() async {
    List<VtuberCard> cards = builtinCards;
    final logs = <DevLogEntry>[];
    var gotRoster = false;
    try {
      final rResp = await http.get(Uri.parse(rosterUrl), headers: {'User-Agent': 'Mozilla/5.0 (Linux; Android 12)'}).timeout(const Duration(seconds: 10));
      if (rResp.statusCode == 200) {
        final decoded = jsonDecode(rResp.body);
        if (decoded is Map && decoded['rows'] is List) {
          final rows = (decoded['rows'] as List).take(300).toList();
          final parsed = <VtuberCard>[];
          for (var i = 0; i < rows.length; i++) {
            final row = rows[i];
            if (row is List && row.length >= 7) {
              final uid = (row[0] as num?)?.toInt() ?? 0;
              final name = row[1]?.toString() ?? '';
              final face = row[6]?.toString() ?? '';
              final rar = _rar(i);
              if (uid > 0 && name.isNotEmpty) parsed.add(VtuberCard(id: 'B$uid', uid: uid, name: name, group: '真实主播', rarity: rar, quote: '编号 B$uid · LAPLACE 真实主播', bio: '来自 laplace.live 真实主播名录（UID: $uid）', roomId: 0, faceUrl: buildFaceUrl(uid, face), accent: rar.color));
            }
          }
          if (parsed.isNotEmpty) { cards = parsed; gotRoster = true; }
        }
      }
    } catch (_) {}
    try {
      final resp = await http.get(Uri.parse(targetUrl)).timeout(const Duration(seconds: 8));
      if (resp.statusCode == 200) {
        for (final m in RegExp(r'(#\d{2,4})[^\n<]{0,60}(\d{4}/\d{2}/\d{2})').allMatches(resp.body)) {
          final id = m.group(1) ?? '', date = m.group(2) ?? '';
          if (logs.every((e) => e.id != id)) logs.add(DevLogEntry(id: id, date: date, tag: 'LAPLACE 同步', title: '开发日志 $id', content: '已从原站同步日志 $id（$date）。'));
        }
      }
    } catch (_) {}
    return LaplaceSyncResult(cards: cards, logs: logs.isNotEmpty ? [...logs, ...fallbackLogs] : fallbackLogs, statusText: gotRoster ? '已同步真实卡池 ${cards.length} 张' : 'B站真实头像直连池（${cards.length} 张）');
  }
  static Future<String> fetchFaceUrl(int uid) async {
    if (_faceCache.containsKey(uid)) return _faceCache[uid]!;
    try {
      final resp = await http.get(Uri.parse('$biliMasterBase$uid')).timeout(const Duration(seconds: 5));
      if (resp.statusCode == 200) {
        final raw = (jsonDecode(resp.body) as Map<String, dynamic>)['data']?['info']?['face']?.toString() ?? '';
        final face = raw.startsWith('http:') ? 'https:${raw.substring(5)}' : raw;
        if (face.isNotEmpty) { _faceCache[uid] = face; return face; }
      }
    } catch (_) {}
    return '';
  }
  static Future<BiliLiveInfo?> fetchLive(int roomId, {int uid = 0}) async {
    try {
      var targetRoom = roomId;
      if (targetRoom <= 0 && uid > 0) {
        final mr = await http.get(Uri.parse('$biliMasterBase$uid')).timeout(const Duration(seconds: 5));
        if (mr.statusCode == 200) targetRoom = ((jsonDecode(mr.body) as Map<String, dynamic>)['data']?['room_id'] as num?)?.toInt() ?? 0;
      }
      if (targetRoom <= 0) return null;
      final resp = await http.get(Uri.parse('$biliLiveBase$targetRoom')).timeout(const Duration(seconds: 6));
      if (resp.statusCode == 200) {
        final m = jsonDecode(resp.body) as Map<String, dynamic>;
        if (m['code'] == 0 && m['data'] is Map) return BiliLiveInfo(isLive: m['data']['live_status'] == 1, title: m['data']['title']?.toString() ?? '');
      }
    } catch (_) {}
    return null;
  }
}
