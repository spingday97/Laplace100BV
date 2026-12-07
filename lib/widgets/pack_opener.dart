import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:laplace_100bv/models/card_models.dart';

class PackOpener extends StatefulWidget {
  final PackType pack;
  final int count;
  final VoidCallback onOpen;
  const PackOpener({super.key, required this.pack, required this.count, required this.onOpen});
  @override
  State<PackOpener> createState() => _PackOpenerState();
}

class _PackOpenerState extends State<PackOpener> {
  double _tear = 0;
  void _trigger() {
    if (widget.count <= 0) return;
    HapticFeedback.heavyImpact();
    setState(() => _tear = 0);
    widget.onOpen();
  }
  @override
  Widget build(BuildContext context) {
    final p = widget.pack;
    return GestureDetector(
      onHorizontalDragUpdate: (d) { if (widget.count <= 0) return; setState(() => _tear = (_tear + d.delta.dx.abs() / 170).clamp(0.0, 1.0)); if (_tear >= 0.85) _trigger(); },
      onHorizontalDragEnd: (_) => setState(() => _tear = 0),
      onTap: _trigger,
      child: Container(
        width: 210, height: 280,
        decoration: BoxDecoration(borderRadius: BorderRadius.circular(24), gradient: LinearGradient(begin: Alignment.topLeft, end: Alignment.bottomRight, colors: [p.color, const Color(0xFF171928)]), border: Border.all(color: Colors.white.withValues(alpha: 0.35), width: 1.6), boxShadow: [BoxShadow(color: p.color.withValues(alpha: 0.35), blurRadius: 24)]),
        child: Column(children: [
          Container(height: 42, decoration: BoxDecoration(color: Colors.black.withValues(alpha: 0.25), borderRadius: const BorderRadius.vertical(top: Radius.circular(22))), child: Stack(alignment: Alignment.center, children: [Align(alignment: Alignment.centerLeft, child: FractionallySizedBox(widthFactor: _tear, child: Container(color: Colors.white.withValues(alpha: 0.35)))), const Text('✂ 沿封口滑动或轻点拆包', style: TextStyle(color: Colors.white, fontSize: 12, fontWeight: FontWeight.w600))])),
          const Divider(height: 1, color: Colors.white30), const Spacer(),
          Icon(Icons.style_rounded, size: 64, color: Colors.white.withValues(alpha: 0.92)), const SizedBox(height: 10),
          Text(p.label, style: const TextStyle(color: Colors.white, fontSize: 20, fontWeight: FontWeight.bold)),
          Text(p.desc, style: TextStyle(color: Colors.white.withValues(alpha: 0.78), fontSize: 12)), const Spacer(),
          Container(margin: const EdgeInsets.only(bottom: 14), padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 6), decoration: BoxDecoration(color: Colors.black38, borderRadius: BorderRadius.circular(14)), child: Text('库存: ${widget.count} 包', style: const TextStyle(color: Colors.white, fontSize: 13, fontWeight: FontWeight.w600))),
        ]),
      ),
    );
  }
}
