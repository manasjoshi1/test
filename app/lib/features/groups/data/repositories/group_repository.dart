import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';
import 'package:splitease/features/groups/data/models/group_model.dart';
import 'package:uuid/uuid.dart';

final groupRepositoryProvider = Provider<GroupRepository>((ref) {
  return GroupRepository(ref.watch(apiClientProvider));
});

class GroupRepository {
  final ApiClient _apiClient;
  final _uuid = const Uuid();

  GroupRepository(this._apiClient);

  Future<List<GroupModel>> getGroups() async {
    final response = await _apiClient.get<List<GroupModel>>(
      '/groups',
      fromJson: (json) => (json as List)
          .map((e) => GroupModel.fromJson(e as Map<String, dynamic>))
          .toList(),
    );
    return response.data!;
  }

  Future<GroupModel> getGroupById(String groupId) async {
    final response = await _apiClient.get<GroupModel>(
      '/groups/$groupId',
      fromJson: (json) => GroupModel.fromJson(json),
    );
    return response.data!;
  }

  Future<GroupModel> createGroup({
    required String name,
    String? description,
    String? currency,
    List<String>? memberIds,
  }) async {
    final response = await _apiClient.post<GroupModel>(
      '/groups',
      idempotencyKey: _uuid.v4(),
      data: {
        'name': name,
        if (description != null) 'description': description,
        if (currency != null) 'currency': currency,
        if (memberIds != null) 'memberIds': memberIds,
      },
      fromJson: (json) => GroupModel.fromJson(json),
    );
    return response.data!;
  }

  Future<GroupModel> addMember(String groupId, {String? email, String? userId}) async {
    final response = await _apiClient.post<GroupModel>(
      '/groups/$groupId/members',
      idempotencyKey: _uuid.v4(),
      data: {
        if (email != null) 'email': email,
        if (userId != null) 'userId': userId,
      },
      fromJson: (json) => GroupModel.fromJson(json),
    );
    return response.data!;
  }

  Future<void> removeMember(String groupId, String memberId) async {
    await _apiClient.delete('/groups/$groupId/members/$memberId');
  }
}
