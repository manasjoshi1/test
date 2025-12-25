class ExpenseModel {
  final String id;
  final String description;
  final int totalAmountMinor;
  final String currency;
  final DateTime expenseDate;
  final String? groupId;
  final String? groupName;
  final String createdBy;
  final String createdByName;
  final SplitType splitType;
  final String? category;
  final String? notes;
  final String? receiptFileId;
  final String? receiptUrl;
  final List<ExpenseShareModel> shares;
  final DateTime createdAt;
  final DateTime updatedAt;

  const ExpenseModel({
    required this.id,
    required this.description,
    required this.totalAmountMinor,
    required this.currency,
    required this.expenseDate,
    this.groupId,
    this.groupName,
    required this.createdBy,
    required this.createdByName,
    required this.splitType,
    this.category,
    this.notes,
    this.receiptFileId,
    this.receiptUrl,
    required this.shares,
    required this.createdAt,
    required this.updatedAt,
  });

  factory ExpenseModel.fromJson(Map<String, dynamic> json) {
    return ExpenseModel(
      id: json['id'] as String,
      description: json['description'] as String,
      totalAmountMinor: json['totalAmountMinor'] as int,
      currency: json['currency'] as String,
      expenseDate: DateTime.parse(json['expenseDate'] as String),
      groupId: json['groupId'] as String?,
      groupName: json['groupName'] as String?,
      createdBy: json['createdBy'] as String,
      createdByName: json['createdByName'] as String? ?? 'Unknown',
      splitType: SplitType.fromString(json['splitType'] as String),
      category: json['category'] as String?,
      notes: json['notes'] as String?,
      receiptFileId: json['receiptFileId'] as String?,
      receiptUrl: json['receiptUrl'] as String?,
      shares: (json['shares'] as List<dynamic>?)
              ?.map((e) => ExpenseShareModel.fromJson(e as Map<String, dynamic>))
              .toList() ??
          [],
      createdAt: DateTime.parse(json['createdAt'] as String),
      updatedAt: DateTime.parse(json['updatedAt'] as String),
    );
  }
}

class ExpenseShareModel {
  final String userId;
  final String userName;
  final int paidAmountMinor;
  final int owedAmountMinor;
  final int? percentage;
  final int? shareCount;

  const ExpenseShareModel({
    required this.userId,
    required this.userName,
    required this.paidAmountMinor,
    required this.owedAmountMinor,
    this.percentage,
    this.shareCount,
  });

  factory ExpenseShareModel.fromJson(Map<String, dynamic> json) {
    return ExpenseShareModel(
      userId: json['userId'] as String,
      userName: json['userName'] as String? ?? 'Unknown',
      paidAmountMinor: json['paidAmountMinor'] as int? ?? 0,
      owedAmountMinor: json['owedAmountMinor'] as int? ?? 0,
      percentage: json['percentage'] as int?,
      shareCount: json['shareCount'] as int?,
    );
  }
}

enum SplitType {
  equal,
  unequal,
  percent,
  shares;

  static SplitType fromString(String value) {
    switch (value.toUpperCase()) {
      case 'EQUAL':
        return SplitType.equal;
      case 'UNEQUAL':
        return SplitType.unequal;
      case 'PERCENT':
        return SplitType.percent;
      case 'SHARES':
        return SplitType.shares;
      default:
        return SplitType.equal;
    }
  }

  String toApiString() {
    return name.toUpperCase();
  }
}
