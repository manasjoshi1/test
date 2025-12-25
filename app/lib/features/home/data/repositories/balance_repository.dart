import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';
import 'package:splitease/features/home/data/models/balance_model.dart';

final balanceRepositoryProvider = Provider<BalanceRepository>((ref) {
  return BalanceRepository(ref.watch(apiClientProvider));
});

class BalanceRepository {
  final ApiClient _apiClient;

  BalanceRepository(this._apiClient);

  Future<BalanceModel> getOverallBalance() async {
    final response = await _apiClient.get<BalanceModel>(
      '/balances/overall',
      fromJson: (json) => BalanceModel.fromJson(json),
    );
    return response.data!;
  }

  Future<BalanceModel> getGroupBalance(String groupId) async {
    final response = await _apiClient.get<BalanceModel>(
      '/balances/group/$groupId',
      fromJson: (json) => BalanceModel.fromJson(json),
    );
    return response.data!;
  }
}
