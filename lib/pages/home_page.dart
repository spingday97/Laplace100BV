import 'package:flutter/material.dart';
import 'package:laplace_100bv/models/card_models.dart';
import 'package:laplace_100bv/services/gacha_store.dart';
import 'package:laplace_100bv/widgets/pack_opener.dart';
import 'package:laplace_100bv/widgets/tilt_card.dart';

class HomePage extends StatelessWidget {
  final GachaStore store;
  const HomePage({super.key, required this.store});
  void _showResults(BuildContext context, List<VtuberCard> cards) {
    if (cards.isEmpty) return;
    showModalBottomSheet<void>(context: context, isScrollControlled: true, showDragHandle: true, builder: (ctx) => Padding(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 24),
      child: Column(mainAxisSize: MainAxisSize.min, children: [
        Text('拆包收获 (${cards.length} 张)', style: const TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
        const SizedBox(height: 14),
        SizedBox(height: 310, child: ListView.separated(scrollDirection: Axis.horizontal, itemCount: cards.length, separatorBuilder: (_, __) => const SizedBox(width: 12), itemBuilder: (_, i) => TiltCard(card: cards[i], ownedCount: store.collection[cards[i].id] ?? 1))),
        const SizedBox(height: 16),
        FilledButton(onPressed: () => Navigator.pop(ctx), child: const Text('收下卡牌')),
      ]),
    ));
  }
  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    final inv = store.inventory[store.selectedPack] ?? 0;
    return SafeArea(child: SingleChildScrollView(padding: const EdgeInsets.all(16), child: Column(children: [
      Card(child: Padding(padding: const EdgeInsets.all(14), child: Row(children: [
        CircleAvatar(backgroundColor: cs.primary, child: Text('Lv.${store.level}', style: const TextStyle(fontSize: 12, fontWeight: FontWeight.bold, color: Colors.white))),
        const SizedBox(width: 12),
        Expanded(child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text('已拆 ${store.openedPacks} 包 · 碎片 ${store.dust} · 保底 ${store.pityCount}/15', style: const TextStyle(fontWeight: FontWeight.w600)),
          const SizedBox(height: 6), LinearProgressIndicator(value: (store.exp / (store.level * 100)).clamp(0.0, 1.0)),
        ])),
      ]))),
      const SizedBox(height: 12),
      Wrap(spacing: 8, children: PackType.values.map((p) => ChoiceChip(label: Text('${p.label} (${store.inventory[p] ?? 0})'), selected: store.selectedPack == p, onSelected: (_) => store.selectPack(p))).toList()),
      const SizedBox(height: 16),
      PackOpener(pack: store.selectedPack, count: inv, onOpen: () => _showResults(context, store.openPacks(store.selectedPack, 1))),
      const SizedBox(height: 16),
      Row(mainAxisAlignment: MainAxisAlignment.center, children: [
        FilledButton.tonalIcon(onPressed: () { final msg = store.addRandomPacks(); ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('随机获得卡包：$msg'))); }, icon: const Icon(Icons.casino_rounded), label: const Text('随机添加卡包')),
        const SizedBox(width: 10),
        FilledButton(onPressed: inv >= 10 ? () => _showResults(context, store.openPacks(store.selectedPack, 10)) : null, child: const Text('十连拆包')),
      ]),
      const SizedBox(height: 8),
      Text(store.syncStatus, style: TextStyle(fontSize: 12, color: cs.outline)),
    ])));
  }
}
