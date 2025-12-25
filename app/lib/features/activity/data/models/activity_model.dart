class ActivityModel {
  final String id;
  final String type;
  final String userId;
  final String userName;
  final String? groupId;
  final String? groupName;
  final String? expenseId;
  final String? settlementId;
  final String description;
  final int? amountMinor;
  final String? currency;
  final DateTime createdAt;

  const ActivityModel({
    required this.id,
    required this.type,
    required this.userId,
    required this.userName,
    this.groupId,
    this.groupName,
    this.expenseId,
    this.settlementId,
    required this.description,
    this.amountMinor,
    this.currency,
    required this.createdAt,
  });

  factory ActivityModel.fromJson(Map<String, dynamic> json) {
    return ActivityModel(
      id: json['id'] as String,
      type: json['type'] as String,
      userId: json['userId'] as String,
      userName: json['userName'] as String? ?? 'Unknown',
      groupId: json['groupId'] as String?,
      groupName: json['groupName'] as String?,
      expenseId: json['expenseId'] as String?,
      settlementId: json['settlementId'] as String?,
      description: json['description'] as String,
      amountMinor: json['amountMinor'] as int?,
      currency: json['currency'] as String?,
      createdAt: DateTime.parse(json['createdAt'] as String),
    );
  }
}
