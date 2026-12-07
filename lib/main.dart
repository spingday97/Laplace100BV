import 'package:flutter/material.dart';
import 'package:laplace_100bv/pages/codex_page.dart';
import 'package:laplace_100bv/pages/home_page.dart';
import 'package:laplace_100bv/pages/logs_page.dart';
import 'package:laplace_100bv/pages/trophies_page.dart';
import 'package:laplace_100bv/services/gacha_store.dart';

void main() { WidgetsFlutterBinding.ensureInitialized(); runApp(const Laplace100BvApp()); }
class Laplace100BvApp extends StatefulWidget {
  const Laplace100BvApp({super.key});
  @override State<Laplace100BvApp> createState() => _Laplace100BvAppState();
}
class _Laplace100BvAppState extends State<Laplace100BvApp> {
  final GachaStore _store = GachaStore();
  int _tab = 0;
  @override void initState() { super.initState(); _store.init(); }
  @override
  Widget build(BuildContext context) {
    return MaterialApp(title: '100B VTubers', debugShowCheckedModeBanner: false, themeMode: ThemeMode.dark, darkTheme: ThemeData(useMaterial3: true, brightness: Brightness.dark, colorSchemeSeed: const Color(0xFFFB7299), scaffoldBackgroundColor: const Color(0xFF0F111A)),
      home: ListenableBuilder(listenable: _store, builder: (_, __) => Scaffold(
        body: IndexedStack(index: _tab, children: [HomePage(store: _store), CodexPage(store: _store), TrophiesPage(store: _store), LogsPage(store: _store)]),
        bottomNavigationBar: NavigationBar(selectedIndex: _tab, onDestinationSelected: (i) => setState(() => _tab = i), destinations: const [
          NavigationDestination(icon: Icon(Icons.style_outlined), selectedIcon: Icon(Icons.style), label: '开包'),
          NavigationDestination(icon: Icon(Icons.collections_bookmark_outlined), selectedIcon: Icon(Icons.collections_bookmark), label: '图鉴'),
          NavigationDestination(icon: Icon(Icons.emoji_events_outlined), selectedIcon: Icon(Icons.emoji_events), label: '奖杯'),
          NavigationDestination(icon: Icon(Icons.article_outlined), selectedIcon: Icon(Icons.article), label: '日志'),
        ]),
      )),
    );
  }
}
