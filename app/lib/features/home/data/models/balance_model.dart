class BalanceModel {
  final String userId;
  final String userName;
  final int totalOwedMinor;
  final int totalOwingMinor;
  final int netBalanceMinor;
  final String currency;
  final List<PairBalanceModel> balances;

  const BalanceModel({
    required this.userId,
    required this.userName,
    required this.totalOwedMinor,
    required this.totalOwingMinor,
    required this.netBalanceMinor,
    required this.currency,
    required this.balances,
  });

  factory BalanceModel.fromJson(Map<String, dynamic> json) {
    return BalanceModel(
      userId: json['userId'] as String,
      userName: json['userName'] as String,
      totalOwedMinor: json['totalOwedMinor'] as int? ?? 0,
      totalOwingMinor: json['totalOwingMinor'] as int? ?? 0,
      netBalanceMinor: json['netBalanceMinor'] as int? ?? 0,
      currency: json['currency'] as String? ?? 'USD',
      balances: (json['balances'] as List<dynamic>?)
              ?.map((e) => PairBalanceModel.fromJson(e as Map<String, dynamic>))
              .toList() ??
          [],
    );
  }
}

class PairBalanceModel {
  final String otherUserId;
  final String otherUserName;
  final int amountMinor;
  final String currency;
  final String? groupId;
  final String? groupName;

  const PairBalanceModel({
    required this.otherUserId,
    required this.otherUserName,
    required this.amountMinor,
    required this.currency,
    this.groupId,
    this.groupName,
  });

  factory PairBalanceModel.fromJson(Map<String, dynamic> json) {
    return PairBalanceModel(
      otherUserId: json['otherUserId'] as String,
      otherUserName: json['otherUserName'] as String? ?? 'Unknown',
      amountMinor: json['amountMinor'] as int? ?? 0,
      currency: json['currency'] as String? ?? 'USD',
      groupId: json['groupId'] as String?,
      groupName: json['groupName'] as String?,
    );
  }
}
