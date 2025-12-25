import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/widgets/balance_badge.dart';
import 'package:splitease/core/widgets/empty_state.dart';
import 'package:splitease/core/widgets/skeleton_loader.dart';
import 'package:splitease/features/groups/data/models/group_model.dart';
import 'package:splitease/features/groups/presentation/providers/group_provider.dart';
import 'package:splitease/features/groups/presentation/widgets/create_group_sheet.dart';

class GroupsPage extends ConsumerWidget {
  const GroupsPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final groupsAsync = ref.watch(groupsProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Groups'),
        actions: [
          IconButton(
            icon: const Icon(Icons.add),
            onPressed: () => _showCreateGroupSheet(context),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          ref.invalidate(groupsProvider);
        },
        child: groupsAsync.when(
          data: (groups) {
            if (groups.isEmpty) {
              return EmptyState(
                icon: Icons.group_outlined,
                title: 'No groups yet',
                subtitle: 'Create a group to start splitting expenses with friends',
                actionLabel: 'Create Group',
                onAction: () => _showCreateGroupSheet(context),
              );
            }
            return ListView.builder(
              padding: const EdgeInsets.all(AppSpacing.lg),
              itemCount: groups.length,
              itemBuilder: (context, index) => _GroupCard(group: groups[index]),
            );
          },
          loading: () => const SkeletonList(itemCount: 5),
          error: (error, _) => ErrorState(
            message: error.toString(),
            onRetry: () => ref.invalidate(groupsProvider),
          ),
        ),
      ),
    );
  }

  void _showCreateGroupSheet(BuildContext context) {
    HapticFeedback.selectionClick();
    showModalBottomSheet(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) => const CreateGroupSheet(),
    );
  }
}

class _GroupCard extends StatelessWidget {
  final GroupModel group;

  const _GroupCard({required this.group});

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: AppSpacing.md),
      child: InkWell(
        onTap: () => context.push('/groups/${group.id}'),
        borderRadius: BorderRadius.circular(AppSpacing.radiusMd),
        child: Padding(
          padding: const EdgeInsets.all(AppSpacing.lg),
          child: Row(
            children: [
              Hero(
                tag: 'group-${group.id}',
                child: Container(
                  width: 56,
                  height: 56,
                  decoration: BoxDecoration(
                    color: AppColors.primaryLight,
                    borderRadius: BorderRadius.circular(AppSpacing.radiusMd),
                  ),
                  child: Center(
                    child: Text(
                      group.name.substring(0, 1).toUpperCase(),
                      style: AppTypography.headline4.copyWith(
                        color: AppColors.primary,
                      ),
                    ),
                  ),
                ),
              ),
              const SizedBox(width: AppSpacing.md),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      group.name,
                      style: AppTypography.headline6,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                    ),
                    const SizedBox(height: AppSpacing.xs),
                    Text(
                      '${group.members.length} members',
                      style: AppTypography.caption,
                    ),
                  ],
                ),
              ),
              if (group.userBalance != null)
                BalanceBadge(
                  balanceMinor: group.userBalance!,
                  currency: group.currency,
                  compact: true,
                ),
              const SizedBox(width: AppSpacing.sm),
              const Icon(Icons.chevron_right, color: AppColors.textSecondary),
            ],
          ),
        ),
      ),
    );
  }
}
