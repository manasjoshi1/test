import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/features/home/data/models/balance_model.dart';
import 'package:splitease/features/home/data/repositories/balance_repository.dart';

final overallBalanceProvider = FutureProvider<BalanceModel>((ref) async {
  final repository = ref.watch(balanceRepositoryProvider);
  return repository.getOverallBalance();
});

final groupBalanceProvider = FutureProvider.family<BalanceModel, String>((ref, groupId) async {
  final repository = ref.watch(balanceRepositoryProvider);
  return repository.getGroupBalance(groupId);
});
