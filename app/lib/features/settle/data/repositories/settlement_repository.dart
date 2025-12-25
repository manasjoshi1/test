import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';
import 'package:uuid/uuid.dart';

final settlementRepositoryProvider = Provider<SettlementRepository>((ref) {
  return SettlementRepository(ref.watch(apiClientProvider));
});

class SettlementRepository {
  final ApiClient _apiClient;
  final _uuid = const Uuid();

  SettlementRepository(this._apiClient);

  Future<void> createSettlement({
    required String toUserId,
    required int amountMinor,
    required String currency,
    String? groupId,
    String? notes,
    String? paymentMethod,
  }) async {
    await _apiClient.post(
      '/settlements',
      idempotencyKey: _uuid.v4(),
      data: {
        'toUserId': toUserId,
        'amountMinor': amountMinor,
        'currency': currency,
        if (groupId != null) 'groupId': groupId,
        if (notes != null) 'notes': notes,
        if (paymentMethod != null) 'paymentMethod': paymentMethod,
      },
    );
  }
}
