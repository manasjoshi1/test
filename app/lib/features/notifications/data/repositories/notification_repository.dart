import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';

final notificationRepositoryProvider = Provider<NotificationRepository>((ref) {
  return NotificationRepository(ref.watch(apiClientProvider));
});

class NotificationModel {
  final String id;
  final String type;
  final String title;
  final String message;
  final bool read;
  final String? groupId;
  final String? expenseId;
  final String? settlementId;
  final DateTime createdAt;

  NotificationModel({
    required this.id,
    required this.type,
    required this.title,
    required this.message,
    required this.read,
    this.groupId,
    this.expenseId,
    this.settlementId,
    required this.createdAt,
  });

  factory NotificationModel.fromJson(Map<String, dynamic> json) {
    return NotificationModel(
      id: json['id'] as String,
      type: json['type'] as String,
      title: json['title'] as String,
      message: json['message'] as String,
      read: json['read'] as bool? ?? false,
      groupId: json['groupId'] as String?,
      expenseId: json['expenseId'] as String?,
      settlementId: json['settlementId'] as String?,
      createdAt: DateTime.parse(json['createdAt'] as String),
    );
  }
}

class NotificationRepository {
  final ApiClient _apiClient;

  NotificationRepository(this._apiClient);

  Future<List<NotificationModel>> getNotifications() async {
    final response = await _apiClient.get<Map<String, dynamic>>(
      '/notifications',
      fromJson: (json) => json as Map<String, dynamic>,
    );

    final items = response.data!['items'] as List<dynamic>;
    return items.map((e) => NotificationModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<int> getUnreadCount() async {
    final response = await _apiClient.get<Map<String, dynamic>>(
      '/notifications/unread-count',
      fromJson: (json) => json as Map<String, dynamic>,
    );
    return response.data!['count'] as int;
  }

  Future<void> markAsRead(List<String> ids) async {
    await _apiClient.post('/notifications/mark-read', data: ids);
  }

  Future<void> markAllAsRead() async {
    await _apiClient.post('/notifications/mark-all-read');
  }
}
