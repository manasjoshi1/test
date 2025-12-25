import 'package:intl/intl.dart';

class CurrencyFormatter {
  static String format(int amountMinor, String currencyCode) {
    final amount = amountMinor / 100;
    
    // Get locale-specific formatter
    final formatter = NumberFormat.currency(
      symbol: _getCurrencySymbol(currencyCode),
      decimalDigits: 2,
    );
    
    return formatter.format(amount);
  }

  static String formatCompact(int amountMinor, String currencyCode) {
    final amount = amountMinor / 100;
    final symbol = _getCurrencySymbol(currencyCode);
    
    if (amount.abs() >= 1000000) {
      return '$symbol${(amount / 1000000).toStringAsFixed(1)}M';
    } else if (amount.abs() >= 1000) {
      return '$symbol${(amount / 1000).toStringAsFixed(1)}K';
    } else {
      return '$symbol${amount.toStringAsFixed(2)}';
    }
  }

  static String formatSigned(int amountMinor, String currencyCode) {
    final formatted = format(amountMinor.abs(), currencyCode);
    if (amountMinor > 0) {
      return '+$formatted';
    } else if (amountMinor < 0) {
      return '-$formatted';
    }
    return formatted;
  }

  static String _getCurrencySymbol(String currencyCode) {
    switch (currencyCode.toUpperCase()) {
      case 'USD':
        return '\$';
      case 'EUR':
        return '€';
      case 'GBP':
        return '£';
      case 'INR':
        return '₹';
      case 'JPY':
        return '¥';
      default:
        return currencyCode;
    }
  }
}
