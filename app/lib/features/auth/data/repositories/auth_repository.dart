import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:splitease/core/http/api_client.dart';
import 'package:splitease/core/utils/storage_service.dart';
import 'package:splitease/features/auth/data/models/auth_response.dart';
import 'package:splitease/features/auth/data/models/user_model.dart';

final authRepositoryProvider = Provider<AuthRepository>((ref) {
  return AuthRepository(
    ref.watch(apiClientProvider),
    ref.watch(storageServiceProvider),
  );
});

class AuthRepository {
  final ApiClient _apiClient;
  final StorageService _storageService;

  AuthRepository(this._apiClient, this._storageService);

  Future<AuthResponse> register({
    required String email,
    required String password,
    required String name,
    String? defaultCurrency,
  }) async {
    final response = await _apiClient.post<AuthResponse>(
      '/auth/register',
      data: {
        'email': email,
        'password': password,
        'name': name,
        if (defaultCurrency != null) 'defaultCurrency': defaultCurrency,
      },
      fromJson: (json) => AuthResponse.fromJson(json),
    );

    if (response.data != null) {
      await _saveAuthData(response.data!);
    }

    return response.data!;
  }

  Future<AuthResponse> login({
    required String email,
    required String password,
  }) async {
    final response = await _apiClient.post<AuthResponse>(
      '/auth/login',
      data: {
        'email': email,
        'password': password,
      },
      fromJson: (json) => AuthResponse.fromJson(json),
    );

    if (response.data != null) {
      await _saveAuthData(response.data!);
    }

    return response.data!;
  }

  Future<UserModel> getCurrentUser() async {
    final response = await _apiClient.get<UserModel>(
      '/auth/me',
      fromJson: (json) => UserModel.fromJson(json),
    );
    return response.data!;
  }

  Future<void> logout() async {
    await _storageService.clearAll();
  }

  Future<bool> isAuthenticated() async {
    final token = await _storageService.getToken();
    return token != null;
  }

  Future<void> _saveAuthData(AuthResponse authResponse) async {
    await _storageService.saveToken(authResponse.accessToken);
    await _storageService.saveUserId(authResponse.user.id);
    await _storageService.saveUserEmail(authResponse.user.email);
  }
}
