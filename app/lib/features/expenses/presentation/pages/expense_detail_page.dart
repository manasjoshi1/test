import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/utils/currency_formatter.dart';
import 'package:splitease/core/widgets/empty_state.dart';
import 'package:splitease/features/expenses/presentation/providers/expense_provider.dart';
import 'package:intl/intl.dart';

class ExpenseDetailPage extends ConsumerWidget {
  final String expenseId;

  const ExpenseDetailPage({super.key, required this.expenseId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final expenseAsync = ref.watch(expenseDetailProvider(expenseId));

    return Scaffold(
      appBar: AppBar(
        title: const Text('Expense Details'),
        actions: [
          IconButton(
            icon: const Icon(Icons.edit_outlined),
            onPressed: () {
              // TODO: Navigate to edit expense
            },
          ),
          IconButton(
            icon: const Icon(Icons.delete_outline),
            onPressed: () => _showDeleteConfirmation(context, ref),
          ),
        ],
      ),
      body: expenseAsync.when(
        data: (expense) {
          final dateFormat = DateFormat('MMMM d, y');
          
          return SingleChildScrollView(
            padding: const EdgeInsets.all(AppSpacing.lg),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Amount header
                Center(
                  child: Column(
                    children: [
                      Text(
                        CurrencyFormatter.format(
                          expense.totalAmountMinor,
                          expense.currency,
                        ),
                        style: AppTypography.amountLarge.copyWith(
                          color: AppColors.primary,
                        ),
                      ),
                      const SizedBox(height: AppSpacing.sm),
                      Text(
                        expense.description,
                        style: AppTypography.headline5,
                        textAlign: TextAlign.center,
                      ),
                    ],
                  ),
                ),
                const SizedBox(height: AppSpacing.xl),
                const Divider(),
                const SizedBox(height: AppSpacing.lg),
                // Details
                _DetailRow(
                  icon: Icons.calendar_today_outlined,
                  label: 'Date',
                  value: dateFormat.format(expense.expenseDate),
                ),
                if (expense.category != null)
                  _DetailRow(
                    icon: Icons.category_outlined,
                    label: 'Category',
                    value: expense.category!,
                  ),
                _DetailRow(
                  icon: Icons.person_outlined,
                  label: 'Added by',
                  value: expense.createdByName,
                ),
                _DetailRow(
                  icon: Icons.pie_chart_outlined,
                  label: 'Split type',
                  value: expense.splitType.name.toUpperCase(),
                ),
                const SizedBox(height: AppSpacing.xl),
                // Paid by section
                Text('Paid by', style: AppTypography.headline6),
                const SizedBox(height: AppSpacing.md),
                ...expense.shares
                    .where((s) => s.paidAmountMinor > 0)
                    .map((share) => _ShareRow(
                          name: share.userName,
                          amount: share.paidAmountMinor,
                          currency: expense.currency,
                          label: 'paid',
                        )),
                const SizedBox(height: AppSpacing.xl),
                // Split between section
                Text('Split between', style: AppTypography.headline6),
                const SizedBox(height: AppSpacing.md),
                ...expense.shares
                    .where((s) => s.owedAmountMinor > 0)
                    .map((share) => _ShareRow(
                          name: share.userName,
                          amount: share.owedAmountMinor,
                          currency: expense.currency,
                          label: 'owes',
                        )),
                if (expense.notes != null) ...[
                  const SizedBox(height: AppSpacing.xl),
                  Text('Notes', style: AppTypography.headline6),
                  const SizedBox(height: AppSpacing.sm),
                  Text(expense.notes!, style: AppTypography.body2),
                ],
              ],
            ),
          );
        },
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, _) => ErrorState(
          message: error.toString(),
          onRetry: () => ref.invalidate(expenseDetailProvider(expenseId)),
        ),
      ),
    );
  }

  void _showDeleteConfirmation(BuildContext context, WidgetRef ref) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Delete Expense'),
        content: const Text(
          'Are you sure you want to delete this expense? This action cannot be undone.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Cancel'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              // TODO: Implement delete
              context.pop();
            },
            style: TextButton.styleFrom(foregroundColor: AppColors.error),
            child: const Text('Delete'),
          ),
        ],
      ),
    );
  }
}

class _DetailRow extends StatelessWidget {
  final IconData icon;
  final String label;
  final String value;

  const _DetailRow({
    required this.icon,
    required this.label,
    required this.value,
  });

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: AppSpacing.sm),
      child: Row(
        children: [
          Icon(icon, size: 20, color: AppColors.textSecondary),
          const SizedBox(width: AppSpacing.md),
          Text(
            label,
            style: AppTypography.body2.copyWith(color: AppColors.textSecondary),
          ),
          const Spacer(),
          Text(value, style: AppTypography.body1),
        ],
      ),
    );
  }
}

class _ShareRow extends StatelessWidget {
  final String name;
  final int amount;
  final String currency;
  final String label;

  const _ShareRow({
    required this.name,
    required this.amount,
    required this.currency,
    required this.label,
  });

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: AppSpacing.sm),
      child: Padding(
        padding: const EdgeInsets.all(AppSpacing.md),
        child: Row(
          children: [
            CircleAvatar(
              backgroundColor: AppColors.primaryLight,
              radius: 20,
              child: Text(
                name.substring(0, 1).toUpperCase(),
                style: const TextStyle(color: AppColors.primary),
              ),
            ),
            const SizedBox(width: AppSpacing.md),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(name, style: AppTypography.body1),
                  Text(
                    label,
                    style: AppTypography.caption,
                  ),
                ],
              ),
            ),
            Text(
              CurrencyFormatter.format(amount, currency),
              style: AppTypography.amountSmall,
            ),
          ],
        ),
      ),
    );
  }
}
