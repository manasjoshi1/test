import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/features/expenses/data/models/expense_model.dart';
import 'package:splitease/features/expenses/data/repositories/expense_repository.dart';

final groupExpensesProvider = FutureProvider.family<List<ExpenseModel>, String>((ref, groupId) async {
  final repository = ref.watch(expenseRepositoryProvider);
  return repository.getExpenses(groupId: groupId);
});

final expenseDetailProvider = FutureProvider.family<ExpenseModel, String>((ref, expenseId) async {
  final repository = ref.watch(expenseRepositoryProvider);
  return repository.getExpenseById(expenseId);
});

final userExpensesProvider = FutureProvider<List<ExpenseModel>>((ref) async {
  final repository = ref.watch(expenseRepositoryProvider);
  return repository.getExpenses();
});
