import 'package:flutter/material.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/utils/currency_formatter.dart';

class BalanceBadge extends StatelessWidget {
  final int balanceMinor;
  final String currency;
  final bool showLabel;
  final bool compact;

  const BalanceBadge({
    super.key,
    required this.balanceMinor,
    required this.currency,
    this.showLabel = true,
    this.compact = false,
  });

  @override
  Widget build(BuildContext context) {
    final isPositive = balanceMinor > 0;
    final isNegative = balanceMinor < 0;
    final isSettled = balanceMinor == 0;

    final color = isPositive
        ? AppColors.positive
        : isNegative
            ? AppColors.negative
            : AppColors.neutral;

    final label = isPositive
        ? 'you are owed'
        : isNegative
            ? 'you owe'
            : 'settled up';

    final amount = compact
        ? CurrencyFormatter.formatCompact(balanceMinor.abs(), currency)
        : CurrencyFormatter.format(balanceMinor.abs(), currency);

    if (compact) {
      return Container(
        padding: const EdgeInsets.symmetric(
          horizontal: AppSpacing.sm,
          vertical: AppSpacing.xs,
        ),
        decoration: BoxDecoration(
          color: color.withOpacity(0.1),
          borderRadius: BorderRadius.circular(AppSpacing.radiusSm),
        ),
        child: Text(
          isSettled ? 'settled' : amount,
          style: AppTypography.caption.copyWith(
            color: color,
            fontWeight: FontWeight.w600,
          ),
        ),
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.end,
      mainAxisSize: MainAxisSize.min,
      children: [
        if (showLabel)
          Text(
            label,
            style: AppTypography.caption.copyWith(color: color),
          ),
        Text(
          isSettled ? 'Settled up' : amount,
          style: AppTypography.amountSmall.copyWith(color: color),
        ),
      ],
    );
  }
}

class BalanceCard extends StatelessWidget {
  final int totalOwed;
  final int totalOwing;
  final String currency;

  const BalanceCard({
    super.key,
    required this.totalOwed,
    required this.totalOwing,
    required this.currency,
  });

  @override
  Widget build(BuildContext context) {
    final netBalance = totalOwed - totalOwing;

    return Container(
      padding: const EdgeInsets.all(AppSpacing.lg),
      decoration: BoxDecoration(
        gradient: const LinearGradient(
          colors: [AppColors.primary, AppColors.primaryDark],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
        borderRadius: BorderRadius.circular(AppSpacing.radiusMd),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'Overall Balance',
            style: AppTypography.body2.copyWith(
              color: Colors.white.withOpacity(0.8),
            ),
          ),
          const SizedBox(height: AppSpacing.sm),
          Text(
            netBalance >= 0
                ? '+${CurrencyFormatter.format(netBalance, currency)}'
                : '-${CurrencyFormatter.format(netBalance.abs(), currency)}',
            style: AppTypography.amountLarge.copyWith(color: Colors.white),
          ),
          const SizedBox(height: AppSpacing.lg),
          Row(
            children: [
              Expanded(
                child: _BalanceItem(
                  label: 'You are owed',
                  amount: totalOwed,
                  currency: currency,
                  isPositive: true,
                ),
              ),
              Container(
                width: 1,
                height: 40,
                color: Colors.white.withOpacity(0.3),
              ),
              Expanded(
                child: _BalanceItem(
                  label: 'You owe',
                  amount: totalOwing,
                  currency: currency,
                  isPositive: false,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _BalanceItem extends StatelessWidget {
  final String label;
  final int amount;
  final String currency;
  final bool isPositive;

  const _BalanceItem({
    required this.label,
    required this.amount,
    required this.currency,
    required this.isPositive,
  });

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Text(
          label,
          style: AppTypography.caption.copyWith(
            color: Colors.white.withOpacity(0.7),
          ),
        ),
        const SizedBox(height: AppSpacing.xs),
        Text(
          CurrencyFormatter.format(amount, currency),
          style: AppTypography.headline6.copyWith(color: Colors.white),
        ),
      ],
    );
  }
}
