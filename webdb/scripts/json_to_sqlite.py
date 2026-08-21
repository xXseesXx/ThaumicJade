#!/usr/bin/env python3
"""
Convert ThaumicJade JSON aspect export to SQLite database.

Usage:
    python json_to_sqlite.py thaumcraft_aspects_2026-08-17_22-05-19.json
    
Output:
    Creates thaumcraft_aspects_2026-08-17_22-05-19.db in the same directory
"""

import json
import sqlite3
import sys
import os
from datetime import datetime


def create_schema(conn):
    """Create the database schema with tables, indexes, and views."""
    cursor = conn.cursor()
    
    # Create metadata table
    cursor.execute("""
        CREATE TABLE metadata (
            key TEXT PRIMARY KEY,
            value TEXT NOT NULL
        )
    """)
    
    # Create items table
    cursor.execute("""
        CREATE TABLE items (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            mod_id TEXT NOT NULL,
            item_name TEXT NOT NULL,
            display_name TEXT NOT NULL,
            metadata INTEGER NOT NULL
        )
    """)
    
    # Create aspects table
    cursor.execute("""
        CREATE TABLE aspects (
            item_id INTEGER NOT NULL,
            aspect TEXT NOT NULL,
            amount INTEGER NOT NULL,
            PRIMARY KEY (item_id, aspect),
            FOREIGN KEY (item_id) REFERENCES items(id)
        )
    """)
    
    # Create indexes
    cursor.execute("CREATE INDEX idx_items_mod_id ON items(mod_id)")
    cursor.execute("CREATE INDEX idx_items_item_name ON items(item_name)")
    cursor.execute("CREATE INDEX idx_items_display_name ON items(display_name)")
    cursor.execute("CREATE INDEX idx_aspects_aspect ON aspects(aspect)")
    cursor.execute("CREATE INDEX idx_aspects_amount ON aspects(aspect, amount)")
    
    # Create view for aspect counts
    cursor.execute("""
        CREATE VIEW item_aspects AS
        SELECT
            i.id,
            i.mod_id,
            i.item_name,
            i.display_name,
            i.metadata,
            COUNT(a.aspect) AS aspect_count
        FROM items i
        LEFT JOIN aspects a ON a.item_id = i.id
        GROUP BY i.id
    """)
    
    print("✓ Database schema created")


def insert_metadata(conn, export_date, total_items):
    """Insert metadata about the export."""
    cursor = conn.cursor()
    
    metadata = [
        ('export_date', export_date),
        ('total_items', str(total_items)),
        ('minecraft_version', '1.7.10'),
        ('thaumicjade_version', 'converted_from_json'),
        ('converted_by', 'json_to_sqlite.py'),
        ('converted_at', datetime.now().strftime('%Y-%m-%d %H:%M:%S'))
    ]
    
    cursor.executemany("INSERT INTO metadata (key, value) VALUES (?, ?)", metadata)
    print(f"✓ Metadata inserted")


def insert_items_and_aspects(conn, items):
    """Insert all items and their aspects."""
    cursor = conn.cursor()
    
    item_count = 0
    aspect_count = 0
    
    for item in items:
        # Insert item
        cursor.execute(
            "INSERT INTO items (mod_id, item_name, display_name, metadata) VALUES (?, ?, ?, ?)",
            (item['modId'], item['itemName'], item['displayName'], item['metadata'])
        )
        
        item_id = cursor.lastrowid
        item_count += 1
        
        # Insert aspects for this item
        for aspect, amount in item['aspects'].items():
            cursor.execute(
                "INSERT INTO aspects (item_id, aspect, amount) VALUES (?, ?, ?)",
                (item_id, aspect, amount)
            )
            aspect_count += 1
        
        # Progress update
        if item_count % 500 == 0:
            print(f"  Inserted {item_count} items so far...")
    
    print(f"✓ Inserted {item_count} items with {aspect_count} total aspects")
    return item_count, aspect_count


def convert_json_to_sqlite(json_path):
    """Convert JSON export to SQLite database."""
    
    # Validate input file
    if not os.path.exists(json_path):
        print(f"Error: File not found: {json_path}")
        return False
    
    # Generate output database path
    db_path = json_path.rsplit('.', 1)[0] + '.db'
    
    # Check if database already exists
    if os.path.exists(db_path):
        response = input(f"Database {db_path} already exists. Overwrite? (y/n): ")
        if response.lower() != 'y':
            print("Cancelled.")
            return False
        os.remove(db_path)
    
    print(f"Converting: {json_path}")
    print(f"To:         {db_path}\n")
    
    # Load JSON
    print("Loading JSON file...")
    try:
        with open(json_path, 'r', encoding='utf-8') as f:
            data = json.load(f)
    except json.JSONDecodeError as e:
        print(f"Error: Invalid JSON file: {e}")
        return False
    except Exception as e:
        print(f"Error: Could not read file: {e}")
        return False
    
    print(f"✓ Loaded {len(data['items'])} items from JSON\n")
    
    # Create database
    print("Creating SQLite database...")
    conn = sqlite3.connect(db_path)
    conn.execute("PRAGMA journal_mode=WAL")  # Better performance
    conn.execute("PRAGMA synchronous=NORMAL")
    
    try:
        # Create schema
        create_schema(conn)
        
        # Insert metadata
        export_date = data.get('exportDate', datetime.now().strftime('%Y-%m-%d %H:%M:%S'))
        insert_metadata(conn, export_date, len(data['items']))
        
        # Insert items and aspects
        print("\nInserting items and aspects...")
        item_count, aspect_count = insert_items_and_aspects(conn, data['items'])
        
        # Commit transaction
        print("\nCommitting transaction...")
        conn.commit()
        
        print(f"\n{'='*60}")
        print(f"✓ Conversion successful!")
        print(f"{'='*60}")
        print(f"Items:   {item_count:,}")
        print(f"Aspects: {aspect_count:,}")
        print(f"Output:  {db_path}")
        print(f"Size:    {os.path.getsize(db_path):,} bytes")
        print(f"{'='*60}\n")
        
        return True
        
    except Exception as e:
        print(f"\nError during conversion: {e}")
        conn.rollback()
        return False
        
    finally:
        conn.close()


def main():
    """Main entry point."""
    
    print("\n" + "="*60)
    print(" ThaumicJade JSON to SQLite Converter")
    print("="*60 + "\n")
    
    if len(sys.argv) < 2:
        print("Usage: python json_to_sqlite.py <json_file>")
        print("\nExample:")
        print("  python json_to_sqlite.py thaumcraft_aspects_2026-08-17_22-05-19.json")
        print("\nThis will create:")
        print("  thaumcraft_aspects_2026-08-17_22-05-19.db")
        sys.exit(1)
    
    json_path = sys.argv[1]
    success = convert_json_to_sqlite(json_path)
    
    if success:
        print("\nYou can now query the database:")
        print(f"  sqlite3 {json_path.rsplit('.', 1)[0]}.db")
        print("\nOr use the Python UI:")
        print(f"  python aspect_search_ui.py {json_path.rsplit('.', 1)[0]}.db")
        print("\nOr use DB Browser for SQLite (GUI)")
        print("  Download from: https://sqlitebrowser.org/")
    else:
        print("\nConversion failed!")
        sys.exit(1)


if __name__ == '__main__':
    main()
