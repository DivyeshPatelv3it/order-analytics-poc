#!/usr/bin/env bash
# Baseline response-time measurements using curl.
# Usage: bash benchmark.sh            (server must be running)
#        BASE_URL=http://localhost:8080 RUNS=5 bash benchmark.sh
set -u

BASE_URL="${BASE_URL:-http://localhost:8080}"
RUNS="${RUNS:-3}"

ENDPOINTS=(
  "products-list|/api/products"
  "orders-summary|/api/orders/summary"
  "product-sales|/api/analytics/product-sales"
  "dashboard-stats|/api/dashboard/stats"
  "market-data|/api/products/1/market-data"
  "orders-csv|/api/reports/orders.csv"
)

if ! curl -s -o /dev/null -m 5 "$BASE_URL/api/products/1"; then
  echo "Server not reachable at $BASE_URL - start it with: mvn spring-boot:run" >&2
  exit 1
fi

echo "Benchmarking $BASE_URL ($RUNS runs per endpoint, time_total in seconds)"
printf "%-18s %-8s %-12s %s\n" "endpoint" "status" "size(bytes)" "times"
printf "%-18s %-8s %-12s %s\n" "--------" "------" "-----------" "-----"

for entry in "${ENDPOINTS[@]}"; do
  name="${entry%%|*}"
  path="${entry#*|}"
  status=""
  size=""
  times=""
  for ((i = 1; i <= RUNS; i++)); do
    result=$(curl -s -o /dev/null -w "%{http_code} %{size_download} %{time_total}" "$BASE_URL$path")
    status="${result%% *}"
    rest="${result#* }"
    size="${rest%% *}"
    times="$times ${rest##* }"
  done
  printf "%-18s %-8s %-12s %s\n" "$name" "$status" "$size" "$times"
done
