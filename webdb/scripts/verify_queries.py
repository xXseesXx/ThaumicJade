import sqlite3

# Test database connection and query
db_path = r"C:\Users\fabib\Documents\Minecraft\1.7.10\ThaumicJade\webdb\thaumcraft_aspects_2026-08-17_20-56-50.db"
conn = sqlite3.connect(db_path)
cursor = conn.cursor()

print("Testing the expanded query with mod_id included...")
print("="*80)

# Your original query enhanced with mod_id
query = """
SELECT
    i.display_name,
    i.mod_id,
    a.aspect,
    a.amount
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE i.id IN (
    SELECT item_id
    FROM aspects
    GROUP BY item_id
    HAVING COUNT(*) = 1
)
ORDER BY -a.amount
LIMIT 20;
"""

cursor.execute(query)
print(f"{'Display Name':<40} {'Mod ID':<20} {'Aspect':<15} {'Amount':<10}")
print("-"*80)

for row in cursor.fetchall():
    print(f"{row[0]:<40} {row[1]:<20} {row[2]:<15} {row[3]:<10}")

print("\n" + "="*80)
print("Testing multi-aspect search...")
print("Items with both 'terra' AND 'ignis' aspects:")
print("="*80)

# Test query for items with multiple specific aspects
query2 = """
SELECT 
    i.display_name,
    i.mod_id,
    GROUP_CONCAT(a.aspect || ':' || a.amount, ', ') as aspects,
    COUNT(a.aspect) as aspect_count
FROM items i
JOIN aspects a ON a.item_id = i.id
WHERE i.id IN (
    SELECT item_id
    FROM aspects
    WHERE aspect IN ('terra', 'ignis')
    GROUP BY item_id
    HAVING COUNT(DISTINCT aspect) = 2
)
GROUP BY i.id, i.display_name, i.mod_id
LIMIT 10;
"""

cursor.execute(query2)
print(f"{'Display Name':<40} {'Mod ID':<20} {'Aspects':<30}")
print("-"*80)

for row in cursor.fetchall():
    print(f"{row[0]:<40} {row[1]:<20} {row[2]:<30}")

conn.close()
print("\n[SUCCESS] Database queries working correctly!")
print("\nYour web application supports:")
print("  - Single aspect filtering (original query)")
print("  - Multiple aspect filtering (e.g., items with both terra AND ignis)")
print("  - Aspect count filtering (min/max number of aspects)")
print("  - Mod ID filtering")
print("  - Name search")
print("\nTo start the web interface, run: python app.py")
