# Changelog

## Version 2.0 - 2026-08-18 "Celestial Edition"

### Major Visual Redesign

1. **Celestial Star Cloud Background**
   - Procedurally-generated nebula using WebGL fragment shaders
   - 150-400 stars with natural distribution and subtle twinkling
   - Deep space purple/violet color palette
   - Slow, organic animation that feels alive
   - GPU-accelerated rendering for performance

2. **Glassmorphic Dark Theme**
   - Semi-transparent UI panels with backdrop blur
   - Purple-violet color scheme throughout
   - Glowing borders and shadows
   - High contrast for readability against dark background
   - Premium, immersive aesthetic

3. **Tabular Results Display**
   - Replaced card-based layout with sortable data table
   - Clickable column headers for multi-level sorting
   - Visual sort indicators with priority numbers
   - Cleaner, more data-dense presentation
   - Space-themed table styling

### New Sorting System

1. **Column-Based Sorting**
   - Click any column header to sort
   - Click again to reverse sort direction
   - Click additional columns to stack sorts
   - Visual indicators show sort order and direction
   - Up to 3 levels of sorting supported

2. **Sort Indicators**
   - Numbers show sort priority (1, 2, 3)
   - Arrows show direction (▲ ascending, ▼ descending)
   - Active columns highlighted
   - Intuitive multi-column sorting

3. **Sortable Columns**
   - Item Name
   - Mod ID (new!)
   - Number of Aspects
   - Total Aspect Amount

### Accessibility

- Respects `prefers-reduced-motion` preference
- Background animation freezes when reduced motion enabled
- Star twinkling disabled with reduced motion
- Canvases use `pointer-events: none` (no UI interference)
- High contrast maintained for readability

### Performance

- WebGL shader-based nebula (GPU rendering)
- Adaptive pixel ratio for high-DPI displays
- Responsive star count based on viewport size
- 60 FPS target on modern hardware
- Graceful degradation on older devices

### Technical Details

- Two-layer background system (nebula + stars)
- Simplex noise with Fractal Brownian Motion
- Domain distortion for organic cloud formations
- Individual star properties (size, brightness, twinkle)
- No dependency on static background images

---

## Version 1.3 - 2026-08-17

### New Features

1. **Selected Aspects Display Bar**
   - Selected aspects now appear in a dedicated bar above the selector
   - Visual pills with × button for easy removal
   - Click on any pill to deselect that aspect
   - Bar automatically shows/hides based on selections
   - Gradient blue background highlights selected aspects

2. **Stacked Multi-Column Sorting**
   - Select multiple sort options to create layered sorting
   - Most recent selection becomes primary sort
   - Previous selections act as tie-breakers
   - Example: Sort by "Number of Aspects", then "Total Amount", then "Name"
   - Items are first sorted by aspect count, items with same count sorted by amount, same amount sorted by name
   - Visual indicator shows current sort stack order
   - Up to 3 sort levels supported

### UI Improvements

- Added "Sort order:" display showing the complete sort stack
- Tip text explaining how to use stacked sorting
- Selected aspects bar with elegant pill design
- Better visual feedback for multi-level sorting

### API Updates

- `/api/search` endpoint now accepts `sort_stack` parameter
  - JSON array of sort items: `[{"field": "total_aspects", "direction": "DESC"}, ...]`
  - Supports stacked multi-column sorting
  - Falls back to single sort if not provided

---

## Version 1.2 - 2026-08-17

### New Features

1. **Smart Result Count Display**
   - Results counter now shows "1000+" when more than 1000 items match
   - Avoids overwhelming the browser with too many results
   - Clear indication when results are limited
   - API returns `truncated: true` flag when results exceed 1000

### API Updates

- `/api/search` endpoint now returns `truncated` boolean field
  - `truncated: true` when more than 1000 results match
  - `truncated: false` when 1000 or fewer results match
  - Frontend displays "Found 1000+ items" when truncated

---

## Version 1.1 - 2026-08-17

### New Features

1. **Reverse Sort Toggle**
   - Added sort order button to toggle between ascending and descending
   - Visual indicator shows current sort direction (↓ Ascending / ↑ Descending)
   - Button highlights when descending order is active

2. **Smart Default Sorting**
   - "Number of Aspects" sort now defaults to descending order
   - When you switch to "Number of Aspects", it automatically shows items with the most aspects first
   - Other sort options (name, total amount) default to ascending

3. **Improved Aspect Selection UX**
   - Click anywhere on the aspect name area to select it (not just the checkbox)
   - Makes it much easier to quickly select multiple aspects
   - Better user experience on both desktop and mobile

### API Updates

- Added `reverse` query parameter to `/api/search` endpoint
  - Set `reverse=true` for descending order
  - Default: `false` (ascending)
  - Example: `/api/search?sort_by=total_aspects&reverse=true`

### Bug Fixes

- None (new features only)

---

## Version 1.0 - 2026-08-17

### Initial Release

- Basic search functionality
- Aspect filtering (items with ALL selected aspects)
- Aspect count filtering (min/max)
- Mod ID filtering
- Name search
- Multiple sort options (name, aspect count, total amount)
- Responsive web UI
- REST API endpoints
