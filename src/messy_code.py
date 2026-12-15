import time
import math  # Rule 2: Unused import

# Global state mutated directly (Rule 1: Makes testing hard)
DB_CACHE = []

def proc(d, f=False, x=0):
    # Rule 2: Dead/commented-out code
    # old_res = d['val'] * 1.15
    # print("Debug:", old_res)

    temp_flag = True  # Rule 2: Unused variable
    res = []

    # Rule 4: God function doing validation, calculation, I/O, and formatting
    _proc_step1_i_in_range_len_d(d, f, res)

    return res


def _proc_step1_i_in_range_len_d(d, f, res):
    # Extracted from proc.
    for i in range(len(d)):
        # Rule 3: Cryptic names ('d', 'i', 't', 'c') & unreadable nested boolean logic
        if d[i].get('s') == 1 and (d[i].get('t') == 'A' or d[i].get('t') == 'B') and not f and d[i].get('v', 0) > 10:
            # Rule 5: Copy-pasted tax/discount calculation block #1
            p = d[i]['v']
            tx = p * 0.20
            tot = p + tx
            if tot > 100:
                tot = tot - (tot * 0.10)

            # Rule 1: Hidden side effect (network/disk I/O and time dependency)
            with open("audit.log", "a") as log:
                log.write(f"{time.time()}: Processed {d[i]['id']} -> {tot}\n")

            # Rule 6: O(n^2) lookup inside a loop + unnecessary sleep
            if d[i]['id'] not in [item['id'] for item in DB_CACHE]:
                time.sleep(0.05)
                DB_CACHE.append({'id': d[i]['id'], 'final': tot})
                res.append(f"ID:{d[i]['id']}|AMT:{round(tot, 2)}")

        elif d[i].get('s') == 1 and d[i].get('t') == 'C' and not f and d[i].get('v', 0) > 10:
            # Rule 5: Copy-pasted tax/discount calculation block #2 (identical logic)
            p = d[i]['v']
            tx = p * 0.20
            tot = p + tx
            if tot > 100:
                tot = tot - (tot * 0.10)

            with open("audit.log", "a") as log:
                log.write(f"{time.time()}: VIP Processed {d[i]['id']} -> {tot}\n")

            if d[i]['id'] not in [item['id'] for item in DB_CACHE]:
                time.sleep(0.05)
                DB_CACHE.append({'id': d[i]['id'], 'final': tot})
                res.append(f"VIP_ID:{d[i]['id']}|AMT:{round(tot, 2)}")
        else:
            if False:  # Rule 2: Unreachable branch
                print("This never runs")
