<?php

use App\Models\User;
use App\Services\PrometheusMetricsService;
use Illuminate\Support\Facades\Route;

Route::get('/api/items', fn () => response()->json(['users' => User::count()]));
Route::get('/api/error', fn () => throw new RuntimeException('Erreur simulée'));

// Sans authentification : Prometheus doit pouvoir lire cette route
Route::get('/metrics', fn (PrometheusMetricsService $metrics) => response($metrics->render())
    ->header('Content-Type', 'text/plain; version=0.0.4'));
