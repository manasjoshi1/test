import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/features/groups/data/models/group_model.dart';
import 'package:splitease/features/groups/data/repositories/group_repository.dart';

final groupsProvider = FutureProvider<List<GroupModel>>((ref) async {
  final repository = ref.watch(groupRepositoryProvider);
  return repository.getGroups();
});

final groupDetailProvider = FutureProvider.family<GroupModel, String>((ref, groupId) async {
  final repository = ref.watch(groupRepositoryProvider);
  return repository.getGroupById(groupId);
});

class CreateGroupNotifier extends StateNotifier<AsyncValue<GroupModel?>> {
  final GroupRepository _repository;
  final Ref _ref;

  CreateGroupNotifier(this._repository, this._ref) : super(const AsyncValue.data(null));

  Future<GroupModel> createGroup({
    required String name,
    String? description,
    String? currency,
  }) async {
    state = const AsyncValue.loading();
    try {
      final group = await _repository.createGroup(
        name: name,
        description: description,
        currency: currency,
      );
      state = AsyncValue.data(group);
      _ref.invalidate(groupsProvider);
      return group;
    } catch (e, st) {
      state = AsyncValue.error(e, st);
      rethrow;
    }
  }
}

final createGroupProvider = StateNotifierProvider<CreateGroupNotifier, AsyncValue<GroupModel?>>((ref) {
  return CreateGroupNotifier(ref.watch(groupRepositoryProvider), ref);
});
