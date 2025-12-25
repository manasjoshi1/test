import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/widgets/balance_badge.dart';
import 'package:splitease/core/widgets/empty_state.dart';
import 'package:splitease/core/widgets/skeleton_loader.dart';
import 'package:splitease/core/utils/currency_formatter.dart';
import 'package:splitease/features/auth/presentation/providers/auth_provider.dart';
import 'package:splitease/features/home/presentation/providers/balance_provider.dart';

class HomePage extends ConsumerWidget {
  const HomePage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final user = ref.watch(currentUserProvider);
    final balanceAsync = ref.watch(overallBalanceProvider);

    return Scaffold(
      appBar: AppBar(
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Hello, ${user?.name.split(' ').first ?? 'there'}!',
              style: AppTypography.headline6,
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.notifications_outlined),
            onPressed: () => context.push('/notifications'),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          ref.invalidate(overallBalanceProvider);
        },
        child: SingleChildScrollView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.all(AppSpacing.lg),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Balance Card
              balanceAsync.when(
                data: (balance) => BalanceCard(
                  totalOwed: balance.totalOwedMinor,
                  totalOwing: balance.totalOwingMinor,
                  currency: balance.currency,
                ),
                loading: () => const SkeletonCard(height: 160),
                error: (error, _) => ErrorState(
                  message: error.toString(),
                  onRetry: () => ref.invalidate(overallBalanceProvider),
                ),
              ),
              const SizedBox(height: AppSpacing.xl),
              // Who owes you section
              Text('Who owes you', style: AppTypography.headline5),
              const SizedBox(height: AppSpacing.md),
              balanceAsync.when(
                data: (balance) {
                  final owedToYou = balance.balances
                      .where((b) => b.amountMinor > 0)
                      .toList();
                  if (owedToYou.isEmpty) {
                    return const _EmptyBalanceCard(
                      message: 'No one owes you right now',
                      icon: Icons.check_circle_outline,
                    );
                  }
                  return Column(
                    children: owedToYou
                        .map((b) => _BalanceListItem(balance: b))
                        .toList(),
                  );
                },
                loading: () => const SkeletonList(itemCount: 2),
                error: (_, __) => const SizedBox(),
              ),
              const SizedBox(height: AppSpacing.xl),
              // Who you owe section
              Text('Who you owe', style: AppTypography.headline5),
              const SizedBox(height: AppSpacing.md),
              balanceAsync.when(
                data: (balance) {
                  final youOwe = balance.balances
                      .where((b) => b.amountMinor < 0)
                      .toList();
                  if (youOwe.isEmpty) {
                    return const _EmptyBalanceCard(
                      message: "You don't owe anyone!",
                      icon: Icons.celebration_outlined,
                    );
                  }
                  return Column(
                    children: youOwe
                        .map((b) => _BalanceListItem(balance: b))
                        .toList(),
                  );
                },
                loading: () => const SkeletonList(itemCount: 2),
                error: (_, __) => const SizedBox(),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _BalanceListItem extends StatelessWidget {
  final dynamic balance;

  const _BalanceListItem({required this.balance});

  @override
  Widget build(BuildContext context) {
    final isOwedToYou = balance.amountMinor > 0;
    
    return Card(
      margin: const EdgeInsets.only(bottom: AppSpacing.sm),
      child: InkWell(
        onTap: () {
          if (balance.amountMinor < 0) {
            context.push('/settle?toUserId=${balance.otherUserId}');
          }
        },
        borderRadius: BorderRadius.circular(AppSpacing.radiusMd),
        child: Padding(
          padding: const EdgeInsets.all(AppSpacing.md),
          child: Row(
            children: [
              CircleAvatar(
                backgroundColor: isOwedToYou 
                    ? AppColors.positive.withOpacity(0.1)
                    : AppColors.negative.withOpacity(0.1),
                child: Text(
                  balance.otherUserName.substring(0, 1).toUpperCase(),
                  style: TextStyle(
                    color: isOwedToYou ? AppColors.positive : AppColors.negative,
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
              const SizedBox(width: AppSpacing.md),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      balance.otherUserName,
                      style: AppTypography.body1.copyWith(
                        fontWeight: FontWeight.w500,
                      ),
                    ),
                    if (balance.groupName != null)
                      Text(
                        balance.groupName,
                        style: AppTypography.caption,
                      ),
                  ],
                ),
              ),
              Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  Text(
                    isOwedToYou ? 'owes you' : 'you owe',
                    style: AppTypography.caption,
                  ),
                  Text(
                    CurrencyFormatter.format(
                      balance.amountMinor.abs(),
                      balance.currency,
                    ),
                    style: AppTypography.amountSmall.copyWith(
                      color: isOwedToYou ? AppColors.positive : AppColors.negative,
                    ),
                  ),
                ],
              ),
              if (!isOwedToYou) ...[
                const SizedBox(width: AppSpacing.sm),
                const Icon(Icons.chevron_right, color: AppColors.textSecondary),
              ],
            ],
          ),
        ),
      ),
    );
  }
}

class _EmptyBalanceCard extends StatelessWidget {
  final String message;
  final IconData icon;

  const _EmptyBalanceCard({required this.message, required this.icon});

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(AppSpacing.xl),
      decoration: BoxDecoration(
        color: AppColors.primaryLight,
        borderRadius: BorderRadius.circular(AppSpacing.radiusMd),
      ),
      child: Column(
        children: [
          Icon(icon, size: 32, color: AppColors.primary),
          const SizedBox(height: AppSpacing.sm),
          Text(
            message,
            style: AppTypography.body2.copyWith(color: AppColors.primary),
            textAlign: TextAlign.center,
          ),
        ],
      ),
    );
  }
}
