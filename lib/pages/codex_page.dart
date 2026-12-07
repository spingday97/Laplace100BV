import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:laplace_100bv/models/card_models.dart';
import 'package:laplace_100bv/services/gacha_store.dart';
import 'package:laplace_100bv/services/laplace_api.dart';
import 'package:laplace_100bv/widgets/tilt_card.dart';

class CodexPage extends StatefulWidget {
  final GachaStore store;
  const CodexPage({super.key, required this.store});
  @override State<CodexPage> createState() => _CodexPageState();
}
class _CodexPageState extends State<CodexPage> {
  Rarity? _filter;
  String _q = '';
  void _openDetail(VtuberCard card) {
    showModalBottomSheet<void>(context: context, isScrollControlled: true, showDragHandle: true, builder: (ctx) => Padding(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
      child: Column(mainAxisSize: MainAxisSize.min, children: [
        TiltCard(card: card, ownedCount: widget.store.collection[card.id] ?? 0),
        const SizedBox(height: 10), Text(card.bio, textAlign: TextAlign.center), const SizedBox(height: 10),
        FutureBuilder<BiliLiveInfo?>(future: LaplaceApi.fetchLive(card.roomId, uid: card.uid), builder: (_, snap) {
          final info = snap.data;
          if (snap.connectionState == ConnectionState.waiting) return const Text('正在查询 B 站直播状态...');
          if (info == null) return Text('B 站房间号: ${card.roomId}');
          return Chip(avatar: Icon(info.isLive ? Icons.live_tv : Icons.tv_off, size: 16, color: info.isLive ? Colors.greenAccent : Colors.grey), label: Text(info.isLive ? '直播中：${info.title}' : '未开播 (${card.roomId})'));
        }),
        const SizedBox(height: 10),
        Wrap(spacing: 8, children: [
          OutlinedButton(onPressed: () { Clipboard.setData(ClipboardData(text: '${card.roomId}')); ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('已复制房间号 ${card.roomId}'))); }, child: const Text('复制房间号')),
          if ((widget.store.collection[card.id] ?? 0) > 1) FilledButton.tonal(onPressed: () { widget.store.decomposeDuplicate(card); Navigator.pop(ctx); }, child: Text('分解 (+${card.rarity.dustValue}碎片)')),
          FilledButton(onPressed: widget.store.dust >= card.rarity.craftCost ? () { widget.store.craftCard(card); Navigator.pop(ctx); } : null, child: Text('合成 (${card.rarity.craftCost}碎片)')),
        ]),
      ]),
    ));
  }
  @override
  Widget build(BuildContext context) {
    final list = widget.store.pool.where((c) => (_filter == null || c.rarity == _filter) && (_q.isEmpty || c.name.contains(_q) || c.group.contains(_q))).toList();
    return SafeArea(child: Column(children: [
      Padding(padding: const EdgeInsets.fromLTRB(16, 12, 16, 8), child: TextField(decoration: const InputDecoration(prefixIcon: Icon(Icons.search), hintText: '搜索主播或社团...', border: OutlineInputBorder(), isDense: true), onChanged: (v) => setState(() => _q = v.trim()))),
      SingleChildScrollView(scrollDirection: Axis.horizontal, padding: const EdgeInsets.symmetric(horizontal: 16), child: Row(children: [
        FilterChip(label: const Text('全部'), selected: _filter == null, onSelected: (_) => setState(() => _filter = null)), const SizedBox(width: 6),
        ...Rarity.values.map((r) => Padding(padding: const EdgeInsets.only(right: 6), child: FilterChip(label: Text(r.label), selected: _filter == r, onSelected: (_) => setState(() => _filter = r)))),
      ])),
      Expanded(child: GridView.builder(padding: const EdgeInsets.all(16), gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(crossAxisCount: 2, childAspectRatio: 0.72, crossAxisSpacing: 12, mainAxisSpacing: 12), itemCount: list.length, itemBuilder: (_, i) {
        final c = list[i]; final cnt = widget.store.collection[c.id] ?? 0;
        return Opacity(opacity: cnt > 0 ? 1.0 : 0.45, child: TiltCard(card: c, ownedCount: cnt, width: 160, height: 220, onTap: () => _openDetail(c)));
      })),
    ]));
  }
}
