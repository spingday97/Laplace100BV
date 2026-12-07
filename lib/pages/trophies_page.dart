import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:laplace_100bv/services/gacha_store.dart';

class TrophiesPage extends StatelessWidget {
  final GachaStore store;
  const TrophiesPage({super.key, required this.store});
  @override
  Widget build(BuildContext context) {
    return SafeArea(child: ListView(padding: const EdgeInsets.all(16), children: [
      Card(child: Padding(padding: const EdgeInsets.all(14), child: Wrap(spacing: 8, runSpacing: 8, children: [
        FilledButton.tonalIcon(onPressed: () { Clipboard.setData(ClipboardData(text: store.exportSaveJson())); ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('已复制 JSON 存档'))); }, icon: const Icon(Icons.upload_file), label: const Text('导出存档')),
        OutlinedButton.icon(onPressed: () async { final clip = await Clipboard.getData('text/plain'); final ok = clip?.text != null && store.importSaveJson(clip!.text!); if (context.mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(ok ? '存档恢复成功' : '无效存档 JSON'))); }, icon: const Icon(Icons.download), label: const Text('恢复存档')),
        OutlinedButton.icon(onPressed: store.refreshSync, icon: const Icon(Icons.sync), label: const Text('同步原站')),
      ]))),
      const SizedBox(height: 12),
      ...GachaStore.allTrophies.map((t) { final ok = store.unlockedTrophies.contains(t.id); return Card(child: ListTile(leading: Icon(t.icon, color: ok ? Colors.amber : Colors.grey), title: Text(t.title), subtitle: Text(t.desc), trailing: Icon(ok ? Icons.check_circle : Icons.lock_outline, color: ok ? Colors.greenAccent : Colors.grey))); }),
    ]));
  }
}
