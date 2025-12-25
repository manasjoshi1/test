import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/theme/app_colors.dart';
import 'package:splitease/core/theme/app_spacing.dart';
import 'package:splitease/core/theme/app_typography.dart';
import 'package:splitease/core/utils/currency_formatter.dart';
import 'package:splitease/core/widgets/empty_state.dart';
import 'package:splitease/core/widgets/skeleton_loader.dart';
import 'package:splitease/features/activity/data/models/activity_model.dart';
import 'package:splitease/features/activity/presentation/providers/activity_provider.dart';
import 'package:intl/intl.dart';

class ActivityPage extends ConsumerWidget {
  const ActivityPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final activityAsync = ref.watch(activityProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Activity'),
      ),
      body: RefreshIndicator(
        onRefresh: () async {
          ref.invalidate(activityProvider);
        },
        child: activityAsync.when(
          data: (activities) {
            if (activities.isEmpty) {
              return const EmptyState(
                icon: Icons.history_outlined,
                title: 'No activity yet',
                subtitle: 'Your expense history will appear here',
              );
            }
            return ListView.builder(
              padding: const EdgeInsets.all(AppSpacing.lg),
              itemCount: activities.length,
              itemBuilder: (context, index) => _ActivityItem(
                activity: activities[index],
              ),
            );
          },
          loading: () => const SkeletonList(itemCount: 10),
          error: (error, _) => ErrorState(
            message: error.toString(),
            onRetry: () => ref.invalidate(activityProvider),
          ),
        ),
      ),
    );
  }
}

class _ActivityItem extends StatelessWidget {
  final ActivityModel activity;

  const _ActivityItem({required this.activity});

  @override
  Widget build(BuildContext context) {
    final dateFormat = DateFormat('MMM d, h:mm a');

    return Card(
      margin: const EdgeInsets.only(bottom: AppSpacing.sm),
      child: Padding(
        padding: const EdgeInsets.all(AppSpacing.md),
        child: Row(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Container(
              width: 40,
              height: 40,
              decoration: BoxDecoration(
                color: _getTypeColor(activity.type).withOpacity(0.1),
                shape: BoxShape.circle,
              ),
              child: Icon(
                _getTypeIcon(activity.type),
                color: _getTypeColor(activity.type),
                size: 20,
              ),
            ),
            const SizedBox(width: AppSpacing.md),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    activity.description,
                    style: AppTypography.body1,
                  ),
                  const SizedBox(height: AppSpacing.xs),
                  Row(
                    children: [
                      Text(
                        activity.userName,
                        style: AppTypography.caption.copyWith(
                          fontWeight: FontWeight.w500,
                        ),
                      ),
                      if (activity.groupName != null) ...[
                        Text(' • ', style: AppTypography.caption),
                        Text(
                          activity.groupName!,
                          style: AppTypography.caption,
                        ),
                      ],
                    ],
                  ),
                  const SizedBox(height: AppSpacing.xs),
                  Text(
                    dateFormat.format(activity.createdAt),
                    style: AppTypography.caption.copyWith(
                      color: AppColors.textHint,
                    ),
                  ),
                ],
              ),
            ),
            if (activity.amountMinor != null && activity.currency != null)
              Text(
                CurrencyFormatter.format(
                  activity.amountMinor!,
                  activity.currency!,
                ),
                style: AppTypography.amountSmall,
              ),
          ],
        ),
      ),
    );
  }

  IconData _getTypeIcon(String type) {
    switch (type) {
      case 'EXPENSE_CREATED':
        return Icons.add_circle_outline;
      case 'EXPENSE_UPDATED':
        return Icons.edit_outlined;
      case 'EXPENSE_DELETED':
        return Icons.delete_outline;
      case 'SETTLEMENT_CREATED':
        return Icons.check_circle_outline;
      case 'GROUP_CREATED':
        return Icons.group_add_outlined;
      case 'MEMBER_ADDED':
        return Icons.person_add_outlined;
      case 'MEMBER_REMOVED':
        return Icons.person_remove_outlined;
      default:
        return Icons.info_outline;
    }
  }

  Color _getTypeColor(String type) {
    switch (type) {
      case 'EXPENSE_CREATED':
        return AppColors.primary;
      case 'EXPENSE_UPDATED':
        return AppColors.info;
      case 'EXPENSE_DELETED':
        return AppColors.error;
      case 'SETTLEMENT_CREATED':
        return AppColors.success;
      case 'GROUP_CREATED':
      case 'MEMBER_ADDED':
        return AppColors.success;
      case 'MEMBER_REMOVED':
        return AppColors.warning;
      default:
        return AppColors.textSecondary;
    }
  }
}
