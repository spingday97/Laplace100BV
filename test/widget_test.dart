import 'package:flutter_test/flutter_test.dart';
import 'package:laplace_100bv/main.dart';

void main() {
  testWidgets('App smoke test', (WidgetTester tester) async {
    await tester.pumpWidget(const Laplace100BvApp());
    expect(find.text('开包'), findsOneWidget);
  });
}
