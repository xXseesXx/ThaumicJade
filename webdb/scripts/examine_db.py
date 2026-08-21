import sqlite3

db_path = r"C:\Users\fabib\Documents\Minecraft\1.7.10\ThaumicJade\webdb\thaumcraft_aspects_2026-08-17_20-56-50.db"
conn = sqlite3.connect(db_path)
cursor = conn.cursor()

print("=== Database Schema ===")
cursor.execute("SELECT sql FROM sqlite_master WHERE type='table';")
for row in cursor.fetchall():
    print(row[0])
    print()

print("\n=== Sample Data ===")
cursor.execute("""
    SELECT i.display_name, i.mod_id, a.aspect, a.amount 
    FROM items i 
    JOIN aspects a ON a.item_id = i.id 
    LIMIT 10;
""")
print("display_name | mod_id | aspect | amount")
print("-" * 60)
for row in cursor.fetchall():
    print(f"{row[0]} | {row[1]} | {row[2]} | {row[3]}")

print("\n=== Available Aspects ===")
cursor.execute("SELECT DISTINCT aspect FROM aspects ORDER BY aspect;")
aspects = [row[0] for row in cursor.fetchall()]
print(", ".join(aspects))

print(f"\n=== Total Items: {cursor.execute('SELECT COUNT(*) FROM items;').fetchone()[0]} ===")
print(f"=== Total Aspect Entries: {cursor.execute('SELECT COUNT(*) FROM aspects;').fetchone()[0]} ===")

conn.close()
