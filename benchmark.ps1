<#
  Baseline response-time measurements using curl.exe.
  Usage: powershell -ExecutionPolicy Bypass -File .\benchmark.ps1
         powershell -ExecutionPolicy Bypass -File .\benchmark.ps1 -BaseUrl http://localhost:8080 -Runs 5
  The server must already be running (mvn spring-boot:run).
#>
param(
    [string]$BaseUrl = "http://localhost:8080",
    [int]$Runs = 3
)

$endpoints = @(
    @{ Name = "products-list";   Path = "/api/products" },
    @{ Name = "orders-summary";  Path = "/api/orders/summary" },
    @{ Name = "product-sales";   Path = "/api/analytics/product-sales" },
    @{ Name = "dashboard-stats"; Path = "/api/dashboard/stats" },
    @{ Name = "market-data";     Path = "/api/products/1/market-data" },
    @{ Name = "orders-csv";      Path = "/api/reports/orders.csv" }
)

& curl.exe -s -o NUL -m 5 "$BaseUrl/api/products/1"
if ($LASTEXITCODE -ne 0) {
    Write-Error "Server not reachable at $BaseUrl - start it with: mvn spring-boot:run"
    exit 1
}

Write-Host "Benchmarking $BaseUrl ($Runs runs per endpoint, time_total in seconds)"
Write-Host ("{0,-18} {1,-8} {2,-12} {3}" -f "endpoint", "status", "size(bytes)", "times")

foreach ($endpoint in $endpoints) {
    $status = ""
    $size = ""
    $times = @()
    for ($i = 1; $i -le $Runs; $i++) {
        $result = & curl.exe -s -o NUL -w "%{http_code} %{size_download} %{time_total}" "$BaseUrl$($endpoint.Path)"
        $parts = "$result".Trim().Split(" ")
        $status = $parts[0]
        $size = $parts[1]
        $times += $parts[2]
    }
    Write-Host ("{0,-18} {1,-8} {2,-12} {3}" -f $endpoint.Name, $status, $size, ($times -join "  "))
}
