import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/widgets/app_button.dart';
import 'package:splitease/features/auth/presentation/providers/auth_provider.dart';
import 'package:splitease/features/expenses/data/models/expense_model.dart';
import 'package:splitease/features/expenses/data/repositories/expense_repository.dart';
import 'package:splitease/features/groups/presentation/providers/group_provider.dart';
import 'package:splitease/features/expenses/presentation/providers/expense_provider.dart';
import 'package:intl/intl.dart';

class AddExpensePage extends ConsumerStatefulWidget {
  final String? groupId;

  const AddExpensePage({super.key, this.groupId});

  @override
  ConsumerState<AddExpensePage> createState() => _AddExpensePageState();
}

class _AddExpensePageState extends ConsumerState<AddExpensePage> {
  final _formKey = GlobalKey<FormState>();
  final _descriptionController = TextEditingController();
  final _amountController = TextEditingController();
  
  DateTime _selectedDate = DateTime.now();
  SplitType _splitType = SplitType.equal;
  String? _selectedCategory;
  bool _isLoading = false;

  final List<String> _categories = [
    'Food',
    'Transport',
    'Accommodation',
    'Entertainment',
    'Shopping',
    'Utilities',
    'Rent',
    'Other',
  ];

  @override
  void dispose() {
    _descriptionController.dispose();
    _amountController.dispose();
    super.dispose();
  }

  Future<void> _handleSubmit() async {
    if (!_formKey.currentState!.validate()) return;

    final user = ref.read(currentUserProvider);
    if (user == null) return;

    setState(() => _isLoading = true);
    HapticFeedback.mediumImpact();

    try {
      final amountCents = (double.parse(_amountController.text) * 100).round();
      
      // Get group members if group expense
      List<String> participantIds = [user.id];
      if (widget.groupId != null) {
        final group = await ref.read(groupDetailProvider(widget.groupId!).future);
        participantIds = group.members.map((m) => m.userId).toList();
      }

      final repository = ref.read(expenseRepositoryProvider);
      await repository.createExpense(
        description: _descriptionController.text.trim(),
        totalAmountMinor: amountCents,
        currency: user.defaultCurrency,
        expenseDate: _selectedDate,
        groupId: widget.groupId,
        splitType: _splitType,
        category: _selectedCategory,
        payers: [PayerInput(userId: user.id, amountMinor: amountCents)],
        participants: participantIds.map((id) => ParticipantInput(userId: id)).toList(),
      );

      // Invalidate relevant providers
      if (widget.groupId != null) {
        ref.invalidate(groupExpensesProvider(widget.groupId!));
      }
      ref.invalidate(userExpensesProvider);

      if (mounted) {
        HapticFeedback.heavyImpact();
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(
            content: Text('Expense added successfully!'),
            backgroundColor: AppColors.success,
          ),
        );
        context.pop();
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(e.toString()),
            backgroundColor: AppColors.error,
          ),
        );
      }
    } finally {
      if (mounted) {
        setState(() => _isLoading = false);
      }
    }
  }

  Future<void> _selectDate() async {
    final picked = await showDatePicker(
      context: context,
      initialDate: _selectedDate,
      firstDate: DateTime(2020),
      lastDate: DateTime.now(),
    );
    if (picked != null) {
      setState(() => _selectedDate = picked);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Add Expense'),
        leading: IconButton(
          icon: const Icon(Icons.close),
          onPressed: () => context.pop(),
        ),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(AppSpacing.lg),
        child: Form(
          key: _formKey,
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              // Amount field
              TextFormField(
                controller: _amountController,
                keyboardType: const TextInputType.numberWithOptions(decimal: true),
                style: AppTypography.amountLarge.copyWith(color: AppColors.primary),
                textAlign: TextAlign.center,
                decoration: InputDecoration(
                  hintText: '0.00',
                  hintStyle: AppTypography.amountLarge.copyWith(
                    color: AppColors.textHint,
                  ),
                  prefixText: '\$ ',
                  prefixStyle: AppTypography.amountLarge.copyWith(
                    color: AppColors.primary,
                  ),
                  border: InputBorder.none,
                ),
                validator: (value) {
                  if (value == null || value.isEmpty) {
                    return 'Please enter an amount';
                  }
                  if (double.tryParse(value) == null) {
                    return 'Please enter a valid number';
                  }
                  if (double.parse(value) <= 0) {
                    return 'Amount must be greater than 0';
                  }
                  return null;
                },
              ),
              const SizedBox(height: AppSpacing.xl),
              // Description field
              TextFormField(
                controller: _descriptionController,
                textCapitalization: TextCapitalization.sentences,
                decoration: const InputDecoration(
                  labelText: 'Description',
                  hintText: 'What was this expense for?',
                  prefixIcon: Icon(Icons.description_outlined),
                ),
                validator: (value) {
                  if (value == null || value.trim().isEmpty) {
                    return 'Please enter a description';
                  }
                  return null;
                },
              ),
              const SizedBox(height: AppSpacing.lg),
              // Date picker
              InkWell(
                onTap: _selectDate,
                borderRadius: BorderRadius.circular(AppSpacing.radiusMd),
                child: InputDecorator(
                  decoration: const InputDecoration(
                    labelText: 'Date',
                    prefixIcon: Icon(Icons.calendar_today_outlined),
                  ),
                  child: Text(
                    DateFormat('MMMM d, y').format(_selectedDate),
                    style: AppTypography.body1,
                  ),
                ),
              ),
              const SizedBox(height: AppSpacing.lg),
              // Category dropdown
              DropdownButtonFormField<String>(
                value: _selectedCategory,
                decoration: const InputDecoration(
                  labelText: 'Category',
                  prefixIcon: Icon(Icons.category_outlined),
                ),
                items: _categories
                    .map((c) => DropdownMenuItem(value: c, child: Text(c)))
                    .toList(),
                onChanged: (value) => setState(() => _selectedCategory = value),
              ),
              const SizedBox(height: AppSpacing.lg),
              // Split type
              Text('Split Type', style: AppTypography.headline6),
              const SizedBox(height: AppSpacing.sm),
              Wrap(
                spacing: AppSpacing.sm,
                children: SplitType.values.map((type) {
                  final isSelected = _splitType == type;
                  return ChoiceChip(
                    label: Text(type.name.toUpperCase()),
                    selected: isSelected,
                    onSelected: (selected) {
                      if (selected) {
                        setState(() => _splitType = type);
                      }
                    },
                    selectedColor: AppColors.primary,
                    labelStyle: TextStyle(
                      color: isSelected ? Colors.white : AppColors.textPrimary,
                    ),
                  );
                }).toList(),
              ),
              const SizedBox(height: AppSpacing.xxl),
              // Submit button
              AppButton(
                label: 'Add Expense',
                onPressed: _handleSubmit,
                isLoading: _isLoading,
                icon: Icons.check,
              ),
            ],
          ),
        ),
      ),
    );
  }
}
