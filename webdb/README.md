# Thaumcraft Aspects Search

A modern web application for searching and filtering Thaumcraft aspects across thousands of Minecraft items. Built with Flask and featuring two distinct UI themes: a cosmic space theme and a bold neo-brutalist design.

![Version](https://img.shields.io/badge/version-2.0-blue)
![Python](https://img.shields.io/badge/python-3.8+-green)
![License](https://img.shields.io/badge/license-MIT-orange)

## Features

### 🔍 Advanced Search
- **Smart Search Bar**: Search items by name with `@modid` syntax (e.g., `diamond @minecraft`, `@thaumcraft`)
- **Aspect Filtering**: Select multiple aspects to find items that contain all selected aspects
- **Client-side Sorting**: Click column headers to sort by mod, name, aspect count, or total amount
- **Stable Sort**: Preserves order within equal values (like Google Sheets)

### 📊 Pagination & Performance
- **100 items per page** by default (customizable: 20, 50, 100, 250, 1000)
- Handles **11,500+ items** with smooth performance
- Navigation controls at top and bottom

### 🎨 Dual Themes
1. **Cosmic Space Theme** (`/`): Animated nebula background with purple gradients
2. **Neo-Brutalist Theme** (`/neo`): Bold colors, thick borders, hard shadows

### 🎯 Smart UI
- **Expandable Aspect Picker**: Click to reveal dropdown, type to filter
- **Pinned Selected Aspects**: Selected aspects automatically move to top
- **Real-time Filtering**: Instant aspect search within picker
- **Click Outside to Close**: Intuitive dropdown behavior

## Installation

### Prerequisites
- Python 3.8 or higher
- pip (Python package manager)

### Setup

1. **Clone or download the repository**
   ```bash
   cd thaumcraft-aspects-search
   ```

2. **Install dependencies**
   ```bash
   pip install -r requirements.txt
   ```

3. **Verify database location**
   - Database should be in `data/` folder
   - If you have a different database, update the path in `app.py`

4. **Run the application**
   ```bash
   python app.py
   ```
   
   Or use the batch file:
   ```bash
   start_server.bat
   ```

5. **Open in browser**
   - Space Theme: http://127.0.0.1:5000/
   - Neo-Brutalist: http://127.0.0.1:5000/neo

## Usage

### Search Examples

| Search Query | Result |
|--------------|--------|
| `diamond` | All items with "diamond" in name |
| `@minecraft` | All items from Minecraft mod |
| `stone @minecraft` | Stone items from Minecraft |
| `@thaumcraft` | All Thaumcraft items |

### Aspect Filtering

1. Click on "Click to select aspects..." input
2. Type to filter available aspects
3. Click aspects to select them
4. Selected aspects are pinned to the top
5. Click outside or press Esc to close

### Sorting

- **Click column headers** to sort
- **Click again** to reverse sort direction
- **Default sort**: Lowest aspect count → Highest total amount → Name (A-Z)

### Pagination

- Use **First/Prev/Next/Last** buttons to navigate
- Change **items per page** from dropdown (20-1000)
- Pagination controls at both top and bottom

## Project Structure

```
thaumcraft-aspects-search/
├── app.py                  # Flask application (main entry point)
├── requirements.txt        # Python dependencies
├── start_server.bat       # Windows batch file to start server
├── README.md              # This file
│
├── templates/             # HTML templates
│   ├── index.html        # Space theme
│   └── index-neo.html    # Neo-brutalist theme
│
├── data/                  # Database files
│   └── thaumcraft_aspects_*.db
│
├── scripts/               # Utility scripts
│   ├── json_to_sqlite.py # Convert JSON to SQLite
│   ├── examine_db.py     # Database inspection tool
│   └── verify_queries.py # Query testing
│
├── tests/                 # Test files
│   ├── test_app.py       # Application tests
│   └── test_*.py         # Various test scenarios
│
└── docs/                  # Documentation
    ├── CHANGELOG.md
    ├── QUICKSTART.md
    └── *.md              # Feature documentation
```

## Database Schema

```sql
CREATE TABLE items (
    id INTEGER PRIMARY KEY,
    display_name TEXT NOT NULL,
    mod_id TEXT NOT NULL
);

CREATE TABLE aspects (
    id INTEGER PRIMARY KEY,
    item_id INTEGER NOT NULL,
    aspect TEXT NOT NULL,
    amount INTEGER NOT NULL,
    FOREIGN KEY (item_id) REFERENCES items (id)
);
```

## API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/` | GET | Space theme UI |
| `/neo` | GET | Neo-brutalist theme UI |
| `/api/aspects` | GET | Get list of all aspects |
| `/api/mods` | GET | Get list of all mod IDs |
| `/api/search` | GET | Search items with filters |

### Search Query Parameters

- `search_text`: Item name search (supports @modid syntax)
- `mod_id`: Filter by mod (automatically extracted from @syntax)
- `aspects`: Array of aspect names (must have ALL)

## Development

### Running Tests
```bash
cd tests
python test_app.py
```

### Database Utilities
```bash
# Examine database structure and data
python scripts/examine_db.py

# Convert JSON to SQLite
python scripts/json_to_sqlite.py <input.json>
```

## Technology Stack

- **Backend**: Flask (Python)
- **Database**: SQLite3
- **Frontend**: Vanilla JavaScript, HTML5, CSS3
- **Styling**: Custom CSS with animations
- **No external JS libraries**: Pure vanilla JS for maximum performance

## Browser Support

- Chrome/Edge (recommended)
- Firefox
- Safari
- Opera

## Performance

- **Database**: 11,500+ items indexed
- **Search Speed**: < 100ms for most queries
- **Client-side Rendering**: 100 items in ~10ms
- **Memory Usage**: < 50MB for full dataset

## Contributing

Contributions are welcome! Areas for improvement:
- Additional themes
- Export functionality (CSV, JSON)
- Bookmark/favorite items
- Advanced filtering options
- Mobile optimization

## License

MIT License - feel free to use and modify as needed.

## Credits

Built for the Thaumcraft Minecraft modding community. Special thanks to all mod developers whose items are included in the database.

## Version History

See [CHANGELOG.md](docs/CHANGELOG.md) for detailed version history.

### Current Version: 2.0
- Neo-brutalist theme
- Enhanced aspect picker with search
- Pagination system
- @modid search syntax
- Performance optimizations
- Simplified UI with removed filters
