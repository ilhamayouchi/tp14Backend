<?php

namespace App\Http\Middleware;

use App\Services\PrometheusMetricsService;
use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;

class RecordMetrics
{
    public function __construct(private PrometheusMetricsService $metrics) {}

    public function handle(Request $request, Closure $next)
    {
        if ($request->is('metrics')) {
            return $next($request);
        }

        $sqlSeconds = 0;
        $sqlCount = 0;
        DB::listen(function ($query) use (&$sqlSeconds, &$sqlCount) {
            $sqlSeconds += $query->time / 1000;
            $sqlCount++;
        });

        $start = microtime(true);
        $response = $next($request);
        $duration = microtime(true) - $start;

        $status = $response->getStatusCode();
        $route = $request->route()?->uri() ?? 'unknown';
        $this->metrics->add([
            sprintf('laravel_http_requests_total{method="%s",route="%s",status="%d"}', $request->method(), $route, $status) => 1,
            'laravel_http_request_duration_seconds_sum' => $duration,
            'laravel_http_request_duration_seconds_count' => 1,
            'laravel_sql_duration_seconds_sum' => $sqlSeconds,
            'laravel_sql_duration_seconds_count' => $sqlCount,
        ]);
        Log::info("status=$status", ['method' => $request->method(), 'path' => $request->path()]);

        return $response;
    }
}
