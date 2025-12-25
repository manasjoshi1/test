import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';
import 'package:splitease/features/activity/data/models/activity_model.dart';

final activityRepositoryProvider = Provider<ActivityRepository>((ref) {
  return ActivityRepository(ref.watch(apiClientProvider));
});

class ActivityRepository {
  final ApiClient _apiClient;

  ActivityRepository(this._apiClient);

  Future<List<ActivityModel>> getActivity({String? groupId}) async {
    final queryParams = <String, dynamic>{};
    if (groupId != null) queryParams['groupId'] = groupId;

    final response = await _apiClient.get<Map<String, dynamic>>(
      '/activity',
      queryParameters: queryParams,
      fromJson: (json) => json as Map<String, dynamic>,
    );

    final items = response.data!['items'] as List<dynamic>;
    return items.map((e) => ActivityModel.fromJson(e as Map<String, dynamic>)).toList();
  }
}
