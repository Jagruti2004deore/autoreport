# Expected Results for exercises/day1/orders.csv

## Rules
- PAID counts as revenue.
- PENDING and CANCELLED are reported separately, not revenue.
- REFUNDED amounts are subtracted from revenue (net revenue).
- Duplicate order_id: first one wins, later ones are counted as duplicates.
- Status is case-insensitive, values are trimmed.

## Summary
| Metric | Expected |
|---|---|
| Data rows | 30 |
| Accepted | 23 |
| Rejected | 5 |
| Duplicates | 2 |
| PAID orders / revenue | 15 / 261003.00 |
| PENDING orders / amount | 4 / 20500.50 |
| CANCELLED orders / amount | 2 / 57000.00 |
| REFUNDED orders / amount | 2 / 4500.75 |
| Net revenue (paid minus refunded) | 256502.25 |

## Daily PAID revenue
| Date | Revenue |
|---|---|
| 2026-12-01 | 51000.00 |
| 2026-12-02 | 16000.50 |
| 2026-12-03 | 5500.75 |
| 2026-12-04 | 63000.50 |
| 2026-12-05 | 6000.75 |
| 2026-12-06 | 53000.00 |
| 2026-12-07 | 66500.50 |

## PAID revenue per product
| Product | Orders | Revenue |
|---|---|---|
| Laptop | 4 | 199000.00 |
| Monitor | 3 | 45001.50 |
| Headphones | 2 | 7001.50 |
| Mouse | 3 | 3000.00 |
| Webcam | 2 | 5000.00 |
| Keyboard | 1 | 2000.00 |

## Problem lines (file line numbers, header is line 1)
| Line | Problem |
|---|---|
| 22 | duplicate of order 101 |
| 23 | negative amount |
| 24 | unknown status SHIPPED |
| 25 | missing product |
| 26 | amount abc |
| 27 | date in wrong format |
| 28 | duplicate ID 103 (different status) |
