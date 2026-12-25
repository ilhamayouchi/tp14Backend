<?php

namespace App\Services;

/** PHP ne garde rien en mémoire entre deux requêtes : les compteurs sont stockés dans un fichier. */
class PrometheusMetricsService
{
    private const TYPES = [
        'laravel_http_requests_total' => 'counter',
        'laravel_http_request_duration_seconds' => 'summary',
        'laravel_sql_duration_seconds' => 'summary',
    ];

    public function add(array $increments): void
    {
        $file = fopen(storage_path('app/metrics.json'), 'c+');
        flock($file, LOCK_EX);
        $data = json_decode(stream_get_contents($file), true) ?: [];
        foreach ($increments as $series => $value) {
            $data[$series] = ($data[$series] ?? 0) + $value;
        }
        ftruncate($file, 0);
        rewind($file);
        fwrite($file, json_encode($data));
        flock($file, LOCK_UN);
        fclose($file);
    }

    public function render(): string
    {
        $path = storage_path('app/metrics.json');
        $data = is_file($path) ? (json_decode(file_get_contents($path), true) ?: []) : [];
        $out = '';
        foreach (self::TYPES as $name => $type) {
            $out .= "# TYPE $name $type\n";
            foreach ($data as $series => $value) {
                if (preg_match('/^'.$name.'(_sum|_count)?(\{|$)/', $series)) {
                    $out .= "$series $value\n";
                }
            }
        }

        return $out;
    }
}
