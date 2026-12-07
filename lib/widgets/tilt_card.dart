import 'package:flutter/material.dart';
import 'package:laplace_100bv/models/card_models.dart';
import 'package:laplace_100bv/services/laplace_api.dart';

class TiltCard extends StatefulWidget {
  final VtuberCard card;
  final int ownedCount;
  final double width, height;
  final VoidCallback? onTap;
  const TiltCard({super.key, required this.card, this.ownedCount = 1, this.width = 210, this.height = 300, this.onTap});
  @override
  State<TiltCard> createState() => _TiltCardState();
}

class _TiltCardState extends State<TiltCard> {
  double _rx = 0, _ry = 0;
  late Future<String> _faceFuture;
  @override
  void initState() {
    super.initState();
    _faceFuture = widget.card.faceUrl.isNotEmpty ? Future.value(widget.card.faceUrl) : LaplaceApi.fetchFaceUrl(widget.card.uid);
  }
  @override
  void didUpdateWidget(covariant TiltCard old) {
    super.didUpdateWidget(old);
    if (old.card.id != widget.card.id) {
      _faceFuture = widget.card.faceUrl.isNotEmpty ? Future.value(widget.card.faceUrl) : LaplaceApi.fetchFaceUrl(widget.card.uid);
    }
  }
  @override
  Widget build(BuildContext context) {
    final c = widget.card;
    final rc = c.rarity.color;
    final r = widget.width * 0.24;
    return GestureDetector(
      onTap: widget.onTap,
      onPanUpdate: (d) => setState(() { _ry = (_ry + d.delta.dx * 0.008).clamp(-0.35, 0.35); _rx = (_rx - d.delta.dy * 0.008).clamp(-0.35, 0.35); }),
      onPanEnd: (_) => setState(() { _rx = 0; _ry = 0; }),
      onPanCancel: () => setState(() { _rx = 0; _ry = 0; }),
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        transformAlignment: Alignment.center,
        transform: Matrix4.identity()..setEntry(3, 2, 0.0015)..rotateX(_rx)..rotateY(_ry),
        width: widget.width, height: widget.height,
        decoration: BoxDecoration(borderRadius: BorderRadius.circular(20), gradient: LinearGradient(begin: Alignment.topLeft, end: Alignment.bottomRight, colors: [rc.withValues(alpha: 0.32), const Color(0xFF1A1D2E), c.accent.withValues(alpha: 0.25)]), border: Border.all(color: rc, width: 2), boxShadow: [BoxShadow(color: rc.withValues(alpha: 0.35), blurRadius: 18)]),
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: [
            Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
              Container(padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3), decoration: BoxDecoration(color: rc, borderRadius: BorderRadius.circular(10)), child: Text(c.rarity.label, style: const TextStyle(color: Colors.black, fontWeight: FontWeight.bold, fontSize: 12))),
              if (widget.ownedCount > 0) Text('×${widget.ownedCount}', style: TextStyle(color: Colors.white.withValues(alpha: 0.75), fontSize: 12)),
            ]),
            const Spacer(),
            Center(child: Container(
              width: r * 2, height: r * 2,
              decoration: BoxDecoration(shape: BoxShape.circle, border: Border.all(color: rc.withValues(alpha: 0.8), width: 2), color: c.accent.withValues(alpha: 0.2)),
              child: ClipOval(child: FutureBuilder<String>(future: _faceFuture, builder: (_, snap) {
                final url = snap.data ?? '';
                if (url.isEmpty) return Center(child: Text(c.name.characters.first, style: TextStyle(fontSize: r * 0.75, fontWeight: FontWeight.bold, color: Colors.white)));
                return Image.network(url, fit: BoxFit.cover, errorBuilder: (_, __, ___) => Center(child: Text(c.name.characters.first, style: TextStyle(fontSize: r * 0.75, fontWeight: FontWeight.bold, color: Colors.white))));
              })),
            )),
            const Spacer(),
            Text(c.name, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 16, fontWeight: FontWeight.bold, color: Colors.white)),
            Text('${c.group} · ${c.id}', maxLines: 1, overflow: TextOverflow.ellipsis, style: TextStyle(fontSize: 11.5, color: c.accent)),
            const SizedBox(height: 4),
            Text('“${c.quote}”', maxLines: 2, overflow: TextOverflow.ellipsis, style: TextStyle(fontSize: 11, color: Colors.white.withValues(alpha: 0.78), fontStyle: FontStyle.italic)),
          ]),
        ),
      ),
    );
  }
}
