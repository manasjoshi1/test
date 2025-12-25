import 'package:dio/dio.dart';
import 'package:uuid/uuid.dart';

class ApiInterceptor extends Interceptor {
  final _uuid = const Uuid();

  @override
  void onRequest(
    RequestOptions options,
    RequestInterceptorHandler handler,
  ) {
    // Add request ID for tracing
    final requestId = _uuid.v4().substring(0, 8);
    options.headers['X-Request-ID'] = requestId;
    
    handler.next(options);
  }

  @override
  void onError(DioException err, ErrorInterceptorHandler handler) async {
    // Retry once on network errors
    if (_shouldRetry(err) && !_hasRetried(err.requestOptions)) {
      try {
        err.requestOptions.extra['retried'] = true;
        final dio = Dio();
        dio.options = BaseOptions(
          headers: err.requestOptions.headers,
        );
        final response = await dio.fetch(err.requestOptions);
        return handler.resolve(response);
      } catch (_) {
        // Retry failed, continue with original error
      }
    }
    
    handler.next(err);
  }

  bool _shouldRetry(DioException err) {
    return err.type == DioExceptionType.connectionError ||
           err.type == DioExceptionType.connectionTimeout ||
           err.type == DioExceptionType.sendTimeout;
  }

  bool _hasRetried(RequestOptions options) {
    return options.extra['retried'] == true;
  }
}
