import 'package:flutter/material.dart';
import 'package:laplace_100bv/services/gacha_store.dart';

class LogsPage extends StatelessWidget {
  final GachaStore store;
  const LogsPage({super.key, required this.store});
  @override
  Widget build(BuildContext context) {
    return SafeArea(child: RefreshIndicator(onRefresh: store.refreshSync, child: ListView.builder(padding: const EdgeInsets.all(16), itemCount: store.logs.length, itemBuilder: (_, i) {
      final l = store.logs[i];
      return Card(margin: const EdgeInsets.only(bottom: 10), child: Padding(padding: const EdgeInsets.all(14), child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
        Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [Text('${l.id} · ${l.tag}', style: const TextStyle(fontWeight: FontWeight.bold, color: Color(0xFFFB7299))), Text(l.date, style: const TextStyle(fontSize: 12, color: Colors.grey))]),
        const SizedBox(height: 6), Text(l.title, style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w600)), const SizedBox(height: 4), Text(l.content, style: const TextStyle(fontSize: 13)),
      ])));
    })));
  }
}
