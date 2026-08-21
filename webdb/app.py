from flask import Flask, render_template, request, jsonify
import sqlite3
import os
import json

app = Flask(__name__)

DB_PATH = r"data\thaumcraft_aspects_2026-08-17_20-56-50.db"

def get_db_connection():
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row
    return conn

@app.route('/')
def index():
    return render_template('index-neo.html')

@app.route('/old')
def index_old():
    return render_template('index.html')

@app.route('/api/aspects')
def get_aspects():
    """Get list of all available aspects"""
    conn = get_db_connection()
    cursor = conn.cursor()
    cursor.execute("SELECT DISTINCT aspect FROM aspects ORDER BY aspect")
    aspects = [row['aspect'] for row in cursor.fetchall()]
    conn.close()
    return jsonify(aspects)

@app.route('/api/search')
def search():
    """Search items by aspects with optional filters"""
    # Get query parameters
    aspects_filter = request.args.getlist('aspects')  # List of aspects to filter by
    min_aspects = request.args.get('min_aspects', type=int)  # Minimum number of aspects
    max_aspects = request.args.get('max_aspects', type=int)  # Maximum number of aspects
    mod_id = request.args.get('mod_id', type=str)  # Filter by mod ID
    search_text = request.args.get('search_text', type=str)  # Search in display name
    sort_by = request.args.get('sort_by', type=str)  # Sort by: name, total_aspects, total_amount
    reverse = request.args.get('reverse', 'false').lower() == 'true'  # Reverse sort order
    sort_stack_json = request.args.get('sort_stack', type=str)  # Stacked sort order as JSON
    
    conn = get_db_connection()
    cursor = conn.cursor()
    
    # Build the query
    query = """
    SELECT 
        i.id,
        i.display_name,
        i.mod_id,
        GROUP_CONCAT(a.aspect || ':' || a.amount, ',') as aspects_data,
        COUNT(a.aspect) as aspect_count,
        SUM(a.amount) as total_amount
    FROM items i
    JOIN aspects a ON a.item_id = i.id
    WHERE 1=1
    """
    
    params = []
    
    # Filter by mod ID
    if mod_id:
        query += " AND LOWER(i.mod_id) LIKE LOWER(?)"
        params.append(f"%{mod_id}%")
    
    # Filter by search text in display name
    if search_text:
        query += " AND i.display_name LIKE ?"
        params.append(f"%{search_text}%")
    
    # If specific aspects are selected, filter items that have ALL selected aspects
    if aspects_filter:
        placeholders = ','.join(['?' for _ in aspects_filter])
        query += f"""
        AND i.id IN (
            SELECT item_id
            FROM aspects
            WHERE aspect IN ({placeholders})
            GROUP BY item_id
            HAVING COUNT(DISTINCT aspect) = ?
        )
        """
        params.extend(aspects_filter)
        params.append(len(aspects_filter))
    
    query += " GROUP BY i.id, i.display_name, i.mod_id"
    
    # Filter by aspect count
    having_clauses = []
    if min_aspects is not None:
        having_clauses.append(f"COUNT(a.aspect) >= {min_aspects}")
    if max_aspects is not None:
        having_clauses.append(f"COUNT(a.aspect) <= {max_aspects}")
    
    if having_clauses:
        query += " HAVING " + " AND ".join(having_clauses)
    
    # Sort - use stacked sorting if available
    if sort_stack_json:
        try:
            sort_stack = json.loads(sort_stack_json)
            if sort_stack and len(sort_stack) > 0:
                # Build ORDER BY clause from sort stack
                order_clauses = []
                for sort_item in sort_stack:
                    field = sort_item.get('field', 'name')
                    direction = sort_item.get('direction', 'ASC')
                    
                    if field == 'name':
                        order_clauses.append(f"i.display_name {direction}")
                    elif field == 'mod_id':
                        order_clauses.append(f"i.mod_id {direction}")
                    elif field == 'total_aspects':
                        order_clauses.append(f"aspect_count {direction}")
                    elif field == 'total_amount':
                        order_clauses.append(f"total_amount {direction}")
                
                if order_clauses:
                    query += " ORDER BY " + ", ".join(order_clauses)
                else:
                    # Default sort: lowest aspect count first, then highest total amount, then name
                    query += " ORDER BY aspect_count ASC, total_amount DESC, i.display_name ASC"
            else:
                # Default sort: lowest aspect count first, then highest total amount, then name
                query += " ORDER BY aspect_count ASC, total_amount DESC, i.display_name ASC"
        except:
            # If JSON parsing fails, use default sort
            query += " ORDER BY aspect_count ASC, total_amount DESC, i.display_name ASC"
    else:
        # No sort stack - use default sort or legacy sort_by parameter
        if sort_by:
            sort_order = "DESC" if reverse else "ASC"
            if sort_by == 'name':
                query += f" ORDER BY i.display_name {sort_order}"
            elif sort_by == 'total_aspects':
                query += f" ORDER BY aspect_count {sort_order}, i.display_name"
            elif sort_by == 'total_amount':
                query += f" ORDER BY total_amount {sort_order}, i.display_name"
            else:
                # Default sort: lowest aspect count first, then highest total amount, then name
                query += " ORDER BY aspect_count ASC, total_amount DESC, i.display_name ASC"
        else:
            # Default sort: lowest aspect count first, then highest total amount, then name
            query += " ORDER BY aspect_count ASC, total_amount DESC, i.display_name ASC"
    
    cursor.execute(query, params)
    rows = cursor.fetchall()
    
    # Format results
    results = []
    for row in rows:
        aspects_data = {}
        if row['aspects_data']:
            for aspect_entry in row['aspects_data'].split(','):
                aspect, amount = aspect_entry.split(':')
                aspects_data[aspect] = int(amount)
        
        results.append({
            'id': row['id'],
            'display_name': row['display_name'],
            'mod_id': row['mod_id'],
            'aspects': aspects_data,
            'aspect_count': row['aspect_count'],
            'total_amount': row['total_amount']
        })
    
    conn.close()
    
    return jsonify({
        'results': results,
        'count': len(results)
    })

@app.route('/api/mods')
def get_mods():
    """Get list of all mod IDs"""
    conn = get_db_connection()
    cursor = conn.cursor()
    cursor.execute("SELECT DISTINCT mod_id FROM items ORDER BY mod_id")
    mods = [row['mod_id'] for row in cursor.fetchall()]
    conn.close()
    return jsonify(mods)

if __name__ == '__main__':
    app.run(debug=True, host='127.0.0.1', port=5000)
