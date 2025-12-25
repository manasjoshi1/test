import 'package:confetti/confetti.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/widgets/app_button.dart';
import 'package:splitease/features/auth/presentation/providers/auth_provider.dart';
import 'package:splitease/features/home/presentation/providers/balance_provider.dart';
import 'package:splitease/features/settle/data/repositories/settlement_repository.dart';

class SettlePage extends ConsumerStatefulWidget {
  final String? groupId;
  final String? toUserId;

  const SettlePage({super.key, this.groupId, this.toUserId});

  @override
  ConsumerState<SettlePage> createState() => _SettlePageState();
}

class _SettlePageState extends ConsumerState<SettlePage> {
  final _amountController = TextEditingController();
  late ConfettiController _confettiController;
  String? _selectedPaymentMethod;
  bool _isLoading = false;
  bool _isSuccess = false;

  final List<String> _paymentMethods = [
    'CASH',
    'BANK_TRANSFER',
    'UPI',
    'VENMO',
    'PAYPAL',
    'OTHER',
  ];

  @override
  void initState() {
    super.initState();
    _confettiController = ConfettiController(duration: const Duration(seconds: 2));
  }

  @override
  void dispose() {
    _amountController.dispose();
    _confettiController.dispose();
    super.dispose();
  }

  Future<void> _handleSettle() async {
    if (_amountController.text.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Please enter an amount'),
          backgroundColor: AppColors.error,
        ),
      );
      return;
    }

    if (widget.toUserId == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('No recipient selected'),
          backgroundColor: AppColors.error,
        ),
      );
      return;
    }

    setState(() => _isLoading = true);
    HapticFeedback.mediumImpact();

    try {
      final user = ref.read(currentUserProvider);
      final amountCents = (double.parse(_amountController.text) * 100).round();

      await ref.read(settlementRepositoryProvider).createSettlement(
            toUserId: widget.toUserId!,
            amountMinor: amountCents,
            currency: user?.defaultCurrency ?? 'USD',
            groupId: widget.groupId,
            paymentMethod: _selectedPaymentMethod,
          );

      // Invalidate balances
      ref.invalidate(overallBalanceProvider);
      if (widget.groupId != null) {
        ref.invalidate(groupBalanceProvider(widget.groupId!));
      }

      setState(() {
        _isSuccess = true;
        _isLoading = false;
      });
      
      HapticFeedback.heavyImpact();
      _confettiController.play();

      await Future.delayed(const Duration(seconds: 2));
      if (mounted) {
        context.pop();
      }
    } catch (e) {
      if (mounted) {
        setState(() => _isLoading = false);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(
            content: Text(e.toString()),
            backgroundColor: AppColors.error,
          ),
        );
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_isSuccess) {
      return Scaffold(
        body: Stack(
          children: [
            Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Container(
                    padding: const EdgeInsets.all(AppSpacing.xl),
                    decoration: BoxDecoration(
                      color: AppColors.success.withOpacity(0.1),
                      shape: BoxShape.circle,
                    ),
                    child: const Icon(
                      Icons.check_circle,
                      size: 80,
                      color: AppColors.success,
                    ),
                  ),
                  const SizedBox(height: AppSpacing.xl),
                  Text(
                    'Payment Recorded!',
                    style: AppTypography.headline3,
                  ),
                  const SizedBox(height: AppSpacing.sm),
                  Text(
                    'Your balances have been updated',
                    style: AppTypography.body1.copyWith(
                      color: AppColors.textSecondary,
                    ),
                  ),
                ],
              ),
            ),
            Align(
              alignment: Alignment.topCenter,
              child: ConfettiWidget(
                confettiController: _confettiController,
                blastDirectionality: BlastDirectionality.explosive,
                particleDrag: 0.05,
                emissionFrequency: 0.05,
                numberOfParticles: 30,
                gravity: 0.1,
                colors: const [
                  AppColors.primary,
                  AppColors.success,
                  Colors.orange,
                  Colors.pink,
                ],
              ),
            ),
          ],
        ),
      );
    }

    return Scaffold(
      appBar: AppBar(
        title: const Text('Settle Up'),
        leading: IconButton(
          icon: const Icon(Icons.close),
          onPressed: () => context.pop(),
        ),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(AppSpacing.lg),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            const SizedBox(height: AppSpacing.xl),
            // Amount input
            Text(
              'How much are you paying?',
              style: AppTypography.headline5,
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: AppSpacing.xl),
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
            ),
            const SizedBox(height: AppSpacing.xxl),
            // Payment method
            Text('Payment Method', style: AppTypography.headline6),
            const SizedBox(height: AppSpacing.md),
            Wrap(
              spacing: AppSpacing.sm,
              runSpacing: AppSpacing.sm,
              children: _paymentMethods.map((method) {
                final isSelected = _selectedPaymentMethod == method;
                return ChoiceChip(
                  label: Text(method.replaceAll('_', ' ')),
                  selected: isSelected,
                  onSelected: (selected) {
                    setState(() {
                      _selectedPaymentMethod = selected ? method : null;
                    });
                  },
                  selectedColor: AppColors.primary,
                  labelStyle: TextStyle(
                    color: isSelected ? Colors.white : AppColors.textPrimary,
                    fontSize: 12,
                  ),
                );
              }).toList(),
            ),
            const SizedBox(height: AppSpacing.xxl),
            // Submit button
            AppButton(
              label: 'Record Payment',
              onPressed: _handleSettle,
              isLoading: _isLoading,
              icon: Icons.check,
            ),
          ],
        ),
      ),
    );
  }
}
