import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:splitease/features/auth/presentation/pages/login_page.dart';
import 'package:splitease/features/auth/presentation/pages/register_page.dart';
import 'package:splitease/features/auth/presentation/providers/auth_provider.dart';
import 'package:splitease/features/home/presentation/pages/home_page.dart';
import 'package:splitease/features/groups/presentation/pages/groups_page.dart';
import 'package:splitease/features/groups/presentation/pages/group_detail_page.dart';
import 'package:splitease/features/expenses/presentation/pages/add_expense_page.dart';
import 'package:splitease/features/expenses/presentation/pages/expense_detail_page.dart';
import 'package:splitease/features/settle/presentation/pages/settle_page.dart';
import 'package:splitease/features/activity/presentation/pages/activity_page.dart';
import 'package:splitease/features/profile/presentation/pages/profile_page.dart';
import 'package:splitease/features/notifications/presentation/pages/notifications_page.dart';
import 'package:splitease/core/widgets/main_scaffold.dart';

final routerProvider = Provider<GoRouter>((ref) {
  final authState = ref.watch(authStateProvider);
  
  return GoRouter(
    initialLocation: '/login',
    debugLogDiagnostics: true,
    redirect: (context, state) {
      final isLoggedIn = authState.valueOrNull?.isAuthenticated ?? false;
      final isAuthRoute = state.matchedLocation == '/login' || 
                          state.matchedLocation == '/register';
      
      if (!isLoggedIn && !isAuthRoute) {
        return '/login';
      }
      
      if (isLoggedIn && isAuthRoute) {
        return '/home';
      }
      
      return null;
    },
    routes: [
      // Auth routes
      GoRoute(
        path: '/login',
        name: 'login',
        builder: (context, state) => const LoginPage(),
      ),
      GoRoute(
        path: '/register',
        name: 'register',
        builder: (context, state) => const RegisterPage(),
      ),
      
      // Main app routes with bottom navigation
      ShellRoute(
        builder: (context, state, child) => MainScaffold(child: child),
        routes: [
          GoRoute(
            path: '/home',
            name: 'home',
            builder: (context, state) => const HomePage(),
          ),
          GoRoute(
            path: '/groups',
            name: 'groups',
            builder: (context, state) => const GroupsPage(),
            routes: [
              GoRoute(
                path: ':id',
                name: 'group-detail',
                builder: (context, state) {
                  final groupId = state.pathParameters['id']!;
                  return GroupDetailPage(groupId: groupId);
                },
              ),
            ],
          ),
          GoRoute(
            path: '/activity',
            name: 'activity',
            builder: (context, state) => const ActivityPage(),
          ),
          GoRoute(
            path: '/profile',
            name: 'profile',
            builder: (context, state) => const ProfilePage(),
          ),
        ],
      ),
      
      // Full screen routes (no bottom nav)
      GoRoute(
        path: '/expense/add',
        name: 'add-expense',
        builder: (context, state) {
          final groupId = state.uri.queryParameters['groupId'];
          return AddExpensePage(groupId: groupId);
        },
      ),
      GoRoute(
        path: '/expense/:id',
        name: 'expense-detail',
        builder: (context, state) {
          final expenseId = state.pathParameters['id']!;
          return ExpenseDetailPage(expenseId: expenseId);
        },
      ),
      GoRoute(
        path: '/settle',
        name: 'settle',
        builder: (context, state) {
          final groupId = state.uri.queryParameters['groupId'];
          final toUserId = state.uri.queryParameters['toUserId'];
          return SettlePage(groupId: groupId, toUserId: toUserId);
        },
      ),
      GoRoute(
        path: '/notifications',
        name: 'notifications',
        builder: (context, state) => const NotificationsPage(),
      ),
    ],
    errorBuilder: (context, state) => Scaffold(
      body: Center(
        child: Text('Page not found: ${state.uri.path}'),
      ),
    ),
  );
});

class AppRoutes {
  static const String login = '/login';
  static const String register = '/register';
  static const String home = '/home';
  static const String groups = '/groups';
  static const String activity = '/activity';
  static const String profile = '/profile';
  static const String notifications = '/notifications';
  
  static String groupDetail(String id) => '/groups/$id';
  static String addExpense({String? groupId}) => 
      groupId != null ? '/expense/add?groupId=$groupId' : '/expense/add';
  static String expenseDetail(String id) => '/expense/$id';
  static String settle({String? groupId, String? toUserId}) {
    final params = <String>[];
    if (groupId != null) params.add('groupId=$groupId');
    if (toUserId != null) params.add('toUserId=$toUserId');
    return params.isEmpty ? '/settle' : '/settle?${params.join('&')}';
  }
}
