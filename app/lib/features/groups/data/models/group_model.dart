class GroupModel {
  final String id;
  final String name;
  final String? description;
  final String currency;
  final String? imageUrl;
  final String createdBy;
  final List<GroupMemberModel> members;
  final DateTime createdAt;
  final int? userBalance;

  const GroupModel({
    required this.id,
    required this.name,
    this.description,
    required this.currency,
    this.imageUrl,
    required this.createdBy,
    required this.members,
    required this.createdAt,
    this.userBalance,
  });

  factory GroupModel.fromJson(Map<String, dynamic> json) {
    return GroupModel(
      id: json['id'] as String,
      name: json['name'] as String,
      description: json['description'] as String?,
      currency: json['currency'] as String? ?? 'USD',
      imageUrl: json['imageUrl'] as String?,
      createdBy: json['createdBy'] as String,
      members: (json['members'] as List<dynamic>?)
              ?.map((e) => GroupMemberModel.fromJson(e as Map<String, dynamic>))
              .toList() ??
          [],
      createdAt: DateTime.parse(json['createdAt'] as String),
      userBalance: json['userBalance'] as int?,
    );
  }
}

class GroupMemberModel {
  final String userId;
  final String name;
  final String? email;
  final String? avatarUrl;
  final DateTime joinedAt;

  const GroupMemberModel({
    required this.userId,
    required this.name,
    this.email,
    this.avatarUrl,
    required this.joinedAt,
  });

  factory GroupMemberModel.fromJson(Map<String, dynamic> json) {
    return GroupMemberModel(
      userId: json['userId'] as String,
      name: json['name'] as String? ?? 'Unknown',
      email: json['email'] as String?,
      avatarUrl: json['avatarUrl'] as String?,
      joinedAt: DateTime.parse(json['joinedAt'] as String),
    );
  }
}
