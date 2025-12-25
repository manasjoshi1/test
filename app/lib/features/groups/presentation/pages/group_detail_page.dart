import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/widgets/balance_badge.dart';
import 'package:splitease/core/widgets/empty_state.dart';
import 'package:splitease/core/widgets/skeleton_loader.dart';
import 'package:splitease/features/expenses/presentation/providers/expense_provider.dart';
import 'package:splitease/features/groups/presentation/providers/group_provider.dart';
import 'package:splitease/features/home/presentation/providers/balance_provider.dart';
import 'package:splitease/features/expenses/presentation/widgets/expense_list_item.dart';

class GroupDetailPage extends ConsumerStatefulWidget {
  final String groupId;

  const GroupDetailPage({super.key, required this.groupId});

  @override
  ConsumerState<GroupDetailPage> createState() => _GroupDetailPageState();
}

class _GroupDetailPageState extends ConsumerState<GroupDetailPage>
    with SingleTickerProviderStateMixin {
  late TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 3, vsync: this);
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final groupAsync = ref.watch(groupDetailProvider(widget.groupId));
    final balanceAsync = ref.watch(groupBalanceProvider(widget.groupId));

    return Scaffold(
      body: groupAsync.when(
        data: (group) => NestedScrollView(
          headerSliverBuilder: (context, innerBoxIsScrolled) => [
            SliverAppBar(
              expandedHeight: 200,
              pinned: true,
              flexibleSpace: FlexibleSpaceBar(
                title: Text(group.name),
                background: Container(
                  decoration: const BoxDecoration(
                    gradient: LinearGradient(
                      colors: [AppColors.primary, AppColors.primaryDark],
                      begin: Alignment.topLeft,
                      end: Alignment.bottomRight,
                    ),
                  ),
                  child: SafeArea(
                    child: Padding(
                      padding: const EdgeInsets.all(AppSpacing.lg),
                      child: Column(
                        mainAxisAlignment: MainAxisAlignment.center,
                        children: [
                          const SizedBox(height: 40),
                          balanceAsync.when(
                            data: (balance) => Column(
                              children: [
                                Text(
                                  balance.netBalanceMinor >= 0
                                      ? 'You are owed'
                                      : 'You owe',
                                  style: AppTypography.body2.copyWith(
                                    color: Colors.white.withOpacity(0.8),
                                  ),
                                ),
                                const SizedBox(height: AppSpacing.xs),
                                Text(
                                  '\$${(balance.netBalanceMinor.abs() / 100).toStringAsFixed(2)}',
                                  style: AppTypography.amountLarge.copyWith(
                                    color: Colors.white,
                                  ),
                                ),
                              ],
                            ),
                            loading: () => const CircularProgressIndicator(
                              color: Colors.white,
                            ),
                            error: (_, __) => const SizedBox(),
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
              actions: [
                IconButton(
                  icon: const Icon(Icons.settings_outlined),
                  onPressed: () {
                    // TODO: Group settings
                  },
                ),
              ],
            ),
            SliverPersistentHeader(
              pinned: true,
              delegate: _TabBarDelegate(
                TabBar(
                  controller: _tabController,
                  labelColor: AppColors.primary,
                  unselectedLabelColor: AppColors.textSecondary,
                  indicatorColor: AppColors.primary,
                  tabs: const [
                    Tab(text: 'Expenses'),
                    Tab(text: 'Balances'),
                    Tab(text: 'Members'),
                  ],
                ),
              ),
            ),
          ],
          body: TabBarView(
            controller: _tabController,
            children: [
              _ExpensesTab(groupId: widget.groupId),
              _BalancesTab(groupId: widget.groupId),
              _MembersTab(groupId: widget.groupId),
            ],
          ),
        ),
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (error, _) => ErrorState(
          message: error.toString(),
          onRetry: () => ref.invalidate(groupDetailProvider(widget.groupId)),
        ),
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => context.push('/expense/add?groupId=${widget.groupId}'),
        icon: const Icon(Icons.add),
        label: const Text('Add Expense'),
      ),
    );
  }
}

class _TabBarDelegate extends SliverPersistentHeaderDelegate {
  final TabBar tabBar;

  _TabBarDelegate(this.tabBar);

  @override
  Widget build(context, shrinkOffset, overlapsContent) => Container(
        color: Colors.white,
        child: tabBar,
      );

  @override
  double get maxExtent => tabBar.preferredSize.height;

  @override
  double get minExtent => tabBar.preferredSize.height;

  @override
  bool shouldRebuild(covariant _TabBarDelegate oldDelegate) => false;
}

class _ExpensesTab extends ConsumerWidget {
  final String groupId;

  const _ExpensesTab({required this.groupId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final expensesAsync = ref.watch(groupExpensesProvider(groupId));

    return expensesAsync.when(
      data: (expenses) {
        if (expenses.isEmpty) {
          return const EmptyState(
            icon: Icons.receipt_long_outlined,
            title: 'No expenses yet',
            subtitle: 'Add your first expense to start tracking',
          );
        }
        return ListView.builder(
          padding: const EdgeInsets.all(AppSpacing.lg),
          itemCount: expenses.length,
          itemBuilder: (context, index) => ExpenseListItem(expense: expenses[index]),
        );
      },
      loading: () => const SkeletonList(itemCount: 5),
      error: (error, _) => ErrorState(
        message: error.toString(),
        onRetry: () => ref.invalidate(groupExpensesProvider(groupId)),
      ),
    );
  }
}

class _BalancesTab extends ConsumerWidget {
  final String groupId;

  const _BalancesTab({required this.groupId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final balanceAsync = ref.watch(groupBalanceProvider(groupId));

    return balanceAsync.when(
      data: (balance) {
        if (balance.balances.isEmpty) {
          return const EmptyState(
            icon: Icons.account_balance_wallet_outlined,
            title: 'All settled up!',
            subtitle: 'No outstanding balances in this group',
          );
        }
        return ListView.builder(
          padding: const EdgeInsets.all(AppSpacing.lg),
          itemCount: balance.balances.length,
          itemBuilder: (context, index) {
            final b = balance.balances[index];
            return Card(
              margin: const EdgeInsets.only(bottom: AppSpacing.sm),
              child: ListTile(
                leading: CircleAvatar(
                  backgroundColor: b.amountMinor > 0
                      ? AppColors.positive.withOpacity(0.1)
                      : AppColors.negative.withOpacity(0.1),
                  child: Text(
                    b.otherUserName.substring(0, 1).toUpperCase(),
                    style: TextStyle(
                      color: b.amountMinor > 0 ? AppColors.positive : AppColors.negative,
                    ),
                  ),
                ),
                title: Text(b.otherUserName),
                trailing: BalanceBadge(
                  balanceMinor: b.amountMinor,
                  currency: b.currency,
                ),
                onTap: b.amountMinor < 0
                    ? () => context.push('/settle?groupId=$groupId&toUserId=${b.otherUserId}')
                    : null,
              ),
            );
          },
        );
      },
      loading: () => const SkeletonList(itemCount: 3),
      error: (error, _) => ErrorState(
        message: error.toString(),
        onRetry: () => ref.invalidate(groupBalanceProvider(groupId)),
      ),
    );
  }
}

class _MembersTab extends ConsumerWidget {
  final String groupId;

  const _MembersTab({required this.groupId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final groupAsync = ref.watch(groupDetailProvider(groupId));

    return groupAsync.when(
      data: (group) => ListView.builder(
        padding: const EdgeInsets.all(AppSpacing.lg),
        itemCount: group.members.length,
        itemBuilder: (context, index) {
          final member = group.members[index];
          return Card(
            margin: const EdgeInsets.only(bottom: AppSpacing.sm),
            child: ListTile(
              leading: CircleAvatar(
                backgroundColor: AppColors.primaryLight,
                child: Text(
                  member.name.substring(0, 1).toUpperCase(),
                  style: const TextStyle(color: AppColors.primary),
                ),
              ),
              title: Text(member.name),
              subtitle: member.email != null ? Text(member.email!) : null,
              trailing: member.userId == group.createdBy
                  ? Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: AppSpacing.sm,
                        vertical: AppSpacing.xs,
                      ),
                      decoration: BoxDecoration(
                        color: AppColors.primaryLight,
                        borderRadius: BorderRadius.circular(AppSpacing.radiusSm),
                      ),
                      child: Text(
                        'Admin',
                        style: AppTypography.caption.copyWith(
                          color: AppColors.primary,
                        ),
                      ),
                    )
                  : null,
            ),
          );
        },
      ),
      loading: () => const SkeletonList(itemCount: 3),
      error: (error, _) => ErrorState(
        message: error.toString(),
        onRetry: () => ref.invalidate(groupDetailProvider(groupId)),
      ),
    );
  }
}
