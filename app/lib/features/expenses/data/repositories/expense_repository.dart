import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';
import 'package:splitease/features/expenses/data/models/expense_model.dart';
import 'package:uuid/uuid.dart';

final expenseRepositoryProvider = Provider<ExpenseRepository>((ref) {
  return ExpenseRepository(ref.watch(apiClientProvider));
});

class ExpenseRepository {
  final ApiClient _apiClient;
  final _uuid = const Uuid();

  ExpenseRepository(this._apiClient);

  Future<List<ExpenseModel>> getExpenses({String? groupId}) async {
    final queryParams = <String, dynamic>{};
    if (groupId != null) queryParams['groupId'] = groupId;

    final response = await _apiClient.get<Map<String, dynamic>>(
      '/expenses',
      queryParameters: queryParams,
      fromJson: (json) => json as Map<String, dynamic>,
    );

    final items = response.data!['items'] as List<dynamic>;
    return items.map((e) => ExpenseModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<ExpenseModel> getExpenseById(String expenseId) async {
    final response = await _apiClient.get<ExpenseModel>(
      '/expenses/$expenseId',
      fromJson: (json) => ExpenseModel.fromJson(json),
    );
    return response.data!;
  }

  Future<ExpenseModel> createExpense({
    required String description,
    required int totalAmountMinor,
    required String currency,
    required DateTime expenseDate,
    String? groupId,
    required SplitType splitType,
    String? category,
    String? notes,
    String? receiptFileId,
    required List<PayerInput> payers,
    required List<ParticipantInput> participants,
  }) async {
    final response = await _apiClient.post<ExpenseModel>(
      '/expenses',
      idempotencyKey: _uuid.v4(),
      data: {
        'description': description,
        'totalAmountMinor': totalAmountMinor,
        'currency': currency,
        'expenseDate': expenseDate.toIso8601String().split('T')[0],
        if (groupId != null) 'groupId': groupId,
        'splitType': splitType.toApiString(),
        if (category != null) 'category': category,
        if (notes != null) 'notes': notes,
        if (receiptFileId != null) 'receiptFileId': receiptFileId,
        'payers': payers.map((p) => p.toJson()).toList(),
        'participants': participants.map((p) => p.toJson()).toList(),
      },
      fromJson: (json) => ExpenseModel.fromJson(json),
    );
    return response.data!;
  }

  Future<ExpenseModel> updateExpense(String expenseId, {
    required String description,
    required int totalAmountMinor,
    required String currency,
    required DateTime expenseDate,
    String? groupId,
    required SplitType splitType,
    String? category,
    String? notes,
    String? receiptFileId,
    required List<PayerInput> payers,
    required List<ParticipantInput> participants,
  }) async {
    final response = await _apiClient.put<ExpenseModel>(
      '/expenses/$expenseId',
      idempotencyKey: _uuid.v4(),
      data: {
        'description': description,
        'totalAmountMinor': totalAmountMinor,
        'currency': currency,
        'expenseDate': expenseDate.toIso8601String().split('T')[0],
        if (groupId != null) 'groupId': groupId,
        'splitType': splitType.toApiString(),
        if (category != null) 'category': category,
        if (notes != null) 'notes': notes,
        if (receiptFileId != null) 'receiptFileId': receiptFileId,
        'payers': payers.map((p) => p.toJson()).toList(),
        'participants': participants.map((p) => p.toJson()).toList(),
      },
      fromJson: (json) => ExpenseModel.fromJson(json),
    );
    return response.data!;
  }

  Future<void> deleteExpense(String expenseId) async {
    await _apiClient.delete('/expenses/$expenseId');
  }
}

class PayerInput {
  final String userId;
  final int amountMinor;

  PayerInput({required this.userId, required this.amountMinor});

  Map<String, dynamic> toJson() => {
        'userId': userId,
        'amountMinor': amountMinor,
      };
}

class ParticipantInput {
  final String userId;
  final int? amountMinor;
  final int? percentage;
  final int? shareCount;

  ParticipantInput({
    required this.userId,
    this.amountMinor,
    this.percentage,
    this.shareCount,
  });

  Map<String, dynamic> toJson() => {
        'userId': userId,
        if (amountMinor != null) 'amountMinor': amountMinor,
        if (percentage != null) 'percentage': percentage,
        if (shareCount != null) 'shareCount': shareCount,
      };
}
