#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
Optimize SQLite database for Android
"""

import sqlite3
import os
from pathlib import Path

PROJECT_DIR = Path(__file__).parent.resolve()
OUTPUT_DIR = PROJECT_DIR / "output"

def create_optimized_db(source_csv, output_db, minimal=False):
    """Create optimized SQLite database"""
    import pandas as pd

    print(f"\nCreating {'minimal' if minimal else 'standard'} database: {output_db.name}")

    # Read CSV
    df = pd.read_csv(source_csv, encoding='utf-8')
    print(f"Rows to insert: {len(df):,}")

    # Delete existing
    if output_db.exists():
        output_db.unlink()

    # Create database
    conn = sqlite3.connect(str(output_db))
    cursor = conn.cursor()

    # Create table with optimizations
    cursor.execute('''
    CREATE TABLE postal_codes (
        id INTEGER PRIMARY KEY,
        kemendagri_code TEXT,
        postal_code TEXT NOT NULL,
        village TEXT NOT NULL,
        district TEXT NOT NULL,
        city TEXT NOT NULL,
        province TEXT NOT NULL,
        search_text TEXT NOT NULL
    )
    ''')

    # Insert data in batches
    batch_size = 5000
    for i in range(0, len(df), batch_size):
        batch = df.iloc[i:i+batch_size]
        batch.to_sql('postal_codes', conn, if_exists='append', index=False)

    # Create indexes
    if minimal:
        print("Creating minimal indexes...")
        cursor.execute('CREATE INDEX idx_postal_code ON postal_codes(postal_code)')
        cursor.execute('CREATE INDEX idx_village ON postal_codes(village)')
    else:
        print("Creating full indexes...")
        cursor.execute('CREATE INDEX idx_postal_code ON postal_codes(postal_code)')
        cursor.execute('CREATE INDEX idx_village ON postal_codes(village)')
        cursor.execute('CREATE INDEX idx_district ON postal_codes(district)')
        cursor.execute('CREATE INDEX idx_city ON postal_codes(city)')
        cursor.execute('CREATE INDEX idx_province ON postal_codes(province)')
        # Note: skipping search_text index to save space

    # Optimize
    cursor.execute('ANALYZE')
    conn.commit()

    # Get size before vacuum
    size_before = output_db.stat().st_size / (1024 * 1024)
    print(f"Size before VACUUM: {size_before:.2f} MB")

    cursor.execute('VACUUM')
    conn.commit()

    size_after = output_db.stat().st_size / (1024 * 1024)
    print(f"Size after VACUUM: {size_after:.2f} MB")

    # Verify
    cursor.execute('SELECT COUNT(*) FROM postal_codes')
    count = cursor.fetchone()[0]
    print(f"Rows in database: {count:,}")

    conn.close()
    return size_after

# Main
print("="*80)
print("DATABASE OPTIMIZATION")
print("="*80)

csv_file = OUTPUT_DIR / 'postal_codes_clean.csv'
full_db = OUTPUT_DIR / 'postal_codes_clean.sqlite'
minimal_db = OUTPUT_DIR / 'postal_codes_clean_min.sqlite'

size_full = create_optimized_db(csv_file, full_db, minimal=False)
size_minimal = create_optimized_db(csv_file, minimal_db, minimal=True)

print(f"\n{'='*80}")
print("COMPARISON")
print(f"{'='*80}")
print(f"Full version:    {size_full:.2f} MB (all indexes)")
print(f"Minimal version: {size_minimal:.2f} MB (essential indexes only)")
print(f"Savings: {(size_full - size_minimal):.2f} MB ({((size_full - size_minimal) / size_full * 100):.1f}%)")

if size_minimal < 10:
    print(f"\n✓ MINIMAL version fits in <10 MB target")
    print(f"Recommended: Use postal_codes_clean_min.sqlite for Android")
elif size_full < 10:
    print(f"\n✓ FULL version fits in <10 MB target")
else:
    print(f"\n⚠ Both versions exceed 10 MB target")
    print(f"Consider reducing column data or using compression")

print(f"\n{'='*80}")
