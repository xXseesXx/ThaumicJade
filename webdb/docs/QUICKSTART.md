# Quickstart Guide

Get up and running with Thaumcraft Aspects Search in 5 minutes!

## Quick Install

```bash
# 1. Install dependencies
pip install -r requirements.txt

# 2. Run the server
python app.py
```

That's it! Open http://127.0.0.1:5000/ in your browser.

## First Search

### Basic Search
```
diamond
```
Finds all items with "diamond" in the name.

### Mod-Specific Search
```
@minecraft
```
Shows all items from the Minecraft mod.

### Combined Search
```
stone @thaumcraft
```
Finds items with "stone" in name from the Thaumcraft mod.

## Using Aspect Filters

1. Click on the **"Click to select aspects..."** searchbar
2. The dropdown will expand showing all 70 aspects
3. Type to filter (e.g., type "aer" to find Aer aspect)
4. Click aspects to select them
5. Selected aspects appear as pills above the searchbar and are pinned to the top
6. Click outside the dropdown to close it

## Sorting Results

- Click any **column header** to sort by that column
- Click again to **reverse** the sort direction
- Arrow indicator shows current sort field and direction

Default sort order:
1. Fewest aspects first
2. Highest total amount (for same aspect count)
3. Alphabetical by name

## Pagination

- Use **First/Prev/Next/Last** buttons to navigate pages
- Default: **100 items per page**
- Change page size from dropdown: 20, 50, 100, 250, or 1000 items

## Two Themes

### Space Theme (Default)
http://127.0.0.1:5000/
- Animated nebula background
- Purple/blue color scheme
- Smooth gradients

### Neo-Brutalist Theme
http://127.0.0.1:5000/neo
- Bold, high-contrast design
- Thick black borders
- Bright colors (yellow, cyan, pink)
- Hard shadows

## Tips

- **Partial matching works**: `@minec` matches `minecraft`, `minechem`, etc.
- **Case insensitive**: `@Minecraft` and `@minecraft` work the same
- **Multiple aspects**: Selecting multiple aspects shows items that have ALL of them
- **Clear filters**: Use the "Clear Filters" button to reset everything

## Need Help?

Check the main [README.md](../README.md) for detailed documentation.
