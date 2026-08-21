# Thaumcraft Aspects Search Web Application

A beautiful, space-themed web tool for browsing and filtering Thaumcraft aspects from your database, featuring a procedurally-generated celestial background.

## Features

### 🌌 Celestial Visual Design
- **Procedural Nebula Background**: WebGL-powered purple/violet space nebula with organic cloud formations
- **Animated Starfield**: 150-400 stars with natural distribution and subtle twinkling
- **Glassmorphic Dark UI**: Semi-transparent panels with backdrop blur and glowing purple accents
- **Immersive Experience**: Slow, living animation that enhances the mystical Thaumcraft theme

### 🔍 Search & Filter
- **Search by Item Name**: Find items by their display name
- **Aspect Filtering**: Select one or multiple aspects to find items that have ALL selected aspects (click anywhere on the aspect name to select)
- **Selected Aspects Display**: See your selected aspects in a dedicated bar above the selector with easy removal
- **Aspect Count Filtering**: Filter items by minimum and maximum number of aspects
- **Mod Filtering**: Filter items by mod ID

### 📊 Advanced Sorting
- **Tabular Display**: Clean data table with sortable columns
- **Column-Based Sorting**: Click column headers to sort (Item Name, Mod, # Aspects, Total Amount)
- **Multi-Level Sorting**: Click multiple columns to create stacked sorting
- **Visual Indicators**: Sort priority numbers and direction arrows on each column
- **Up to 3 Sort Levels**: Complex sorting with automatic priority management

### ⚡ Performance & Accessibility
- **Smart Result Display**: Shows "1000+" when more than 1000 results match (displays first 1000)
- **GPU-Accelerated**: Nebula rendered entirely on GPU for smooth 60 FPS
- **Reduced Motion Support**: Respects user preferences, freezes animation when needed
- **Responsive Design**: Works beautifully on desktop, tablet, and mobile

## Database Information

- **Total Items**: 11,512
- **Total Aspect Entries**: 43,941
- **Unique Aspects**: 70

## Installation

1. Ensure you have Python 3.7+ installed

2. Install required packages:
```bash
pip install -r requirements.txt
```

## Running the Application

1. Start the Flask server:
```bash
python app.py
```

2. Open your browser and navigate to:
```
http://127.0.0.1:5000
```

## Usage Examples

### Example 1: Find items with exactly 1 aspect
- Set "Max Aspects" to 1
- Click "Search"

### Example 2: Find items with terra aspect
- Check the "terra" checkbox in the aspect selector
- Click "Search"

### Example 3: Find items with both terra AND ignis aspects
- Check both "terra" and "ignis" checkboxes
- Click "Search"
- This will show items that have BOTH aspects

### Example 4: Find minecraft items with 1-2 aspects
- Select "minecraft" from the "Mod ID" dropdown
- Set "Min Aspects" to 1
- Set "Max Aspects" to 2
- Click "Search"

### Example 5: Search for diamond items
- Type "diamond" in the "Search Item Name" field
- Click "Search"

## API Endpoints

The application provides the following REST API endpoints:

### GET /api/aspects
Returns list of all available aspects

### GET /api/mods
Returns list of all mod IDs

### GET /api/search
Search items with filters

Query Parameters:
- `aspects`: List of aspects (items must have ALL selected aspects)
- `min_aspects`: Minimum number of aspects
- `max_aspects`: Maximum number of aspects
- `mod_id`: Filter by mod ID
- `search_text`: Search in display name
- `sort_by`: Sort by 'name', 'total_aspects', or 'total_amount'
- `reverse`: Set to 'true' for descending order (default: false, except total_aspects defaults to descending in UI)

Response:
- `results`: Array of matching items (max 1000)
- `count`: Number of results returned
- `truncated`: Boolean indicating if there are more than 1000 results

Example:
```
/api/search?aspects=terra&aspects=ignis&max_aspects=3&sort_by=total_amount
/api/search?sort_by=total_aspects&reverse=true
```

## Testing

Run the test script to verify all endpoints:
```bash
python test_app.py
```

Note: The Flask app must be running before running tests.

## Database Location

The application connects to:
```
C:\Users\fabib\Documents\Minecraft\1.7.10\ThaumicJade\webdb\thaumcraft_aspects_2026-08-17_20-56-50.db
```

## Files

- `app.py` - Flask backend server
- `templates/index.html` - Frontend web interface
- `examine_db.py` - Database inspection script
- `test_app.py` - API testing script
- `requirements.txt` - Python dependencies
