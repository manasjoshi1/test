import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/features/activity/data/models/activity_model.dart';
import 'package:splitease/features/activity/data/repositories/activity_repository.dart';

final activityProvider = FutureProvider<List<ActivityModel>>((ref) async {
  final repository = ref.watch(activityRepositoryProvider);
  return repository.getActivity();
});

final groupActivityProvider = FutureProvider.family<List<ActivityModel>, String>((ref, groupId) async {
  final repository = ref.watch(activityRepositoryProvider);
  return repository.getActivity(groupId: groupId);
});
