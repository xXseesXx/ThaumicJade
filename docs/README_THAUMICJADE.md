# ThaumicJade

A client-side mod for Minecraft 1.7.10 that provides a toggleable overlay for Thaumcraft's thaumometer and goggles of revealing tooltips without needing the items equipped.

## Features

- **Client-side Toggle**: Press a configurable keybind to enable/disable Thaumcraft aspect tooltips
- **No Items Required**: View Thaumcraft aspects without wearing goggles of revealing or holding a thaumometer
- **Item Tooltips**: Shows Thaumcraft aspects when hovering over items in inventory
- **Waila Integration**: Shows Thaumcraft aspects when looking at blocks in the world (requires Waila)
- **NEI Aspect Origins**: Custom NEI recipe page showing ALL items containing each aspect (only when toggle is ON)
- **Configurable**: Toggle can be set via config file or in-game keybinding
- **GTNH Compatible**: Built specifically for GT New Horizons modpack compatibility
- **Aspect Database Export**: Export all items with their aspects to JSON/CSV/SQLite database
- **Aspect Registry Export**: Export all registered aspects with their colors to JSON/CSV/SQLite database
- **Research Export**: Export all Thaumcraft research with recipes, dependencies, and aspect requirements

## Dependencies

- Thaumcraft 4 (1.7.10-4.2.3.5) - Required
- Waila - Optional, for block aspect display
- AspectRecipeIndex - Optional, for NEI aspect search auto-population
- Baubles - Optional, detected at runtime
- NotEnoughItems - Optional, for better integration

## Configuration

The mod creates a config file at `config/thaumicjade.cfg` with the following options:

- `enableThaumcraftTooltips`: Enable or disable Thaumcraft tooltips (default: false)

## Waila Configuration

If Waila is installed, you can configure the aspect display in Waila's config:

- Open Waila configuration (default: Numpad 0)
- Find "ThaumicJade" section
- Toggle "Show Thaumcraft Aspects" option

Note: Both the main toggle AND the Waila option must be enabled to see aspects on blocks.

## Keybinding

Set your keybind in Minecraft's Controls menu under the "ThaumicJade" category:

- **Toggle Thaumcraft Tooltips**: No default key set - configure in Controls menu

When you press the toggle key:
- Item tooltips will show/hide aspects
- Waila block tooltips will show/hide aspects
- NEI "Aspect Origins" recipe page becomes available (press R/U on any item to see which aspects it contains)

## Commands

ThaumicJade provides two server commands for exporting aspect data (requires OP or cheat mode):

### `/exportaspects [format]`

Exports all items/blocks with their Thaumcraft aspects to a database file. This includes all items from all mods that have aspects assigned.

**Formats:**
- `json` (default): Human-readable JSON format
- `csv`: Comma-separated values for spreadsheet import
- `sqlite`: SQLite database with normalized schema and indexes

**Output Location:** `config/thaumicjade/exports/`

**Example Usage:**
```
/exportaspects json
/exportaspects csv
/exportaspects sqlite
```

**Output Fields:**
- Mod ID and item name
- Display name
- Metadata/damage value
- All aspects with their amounts

### `/exportaspectregistry [format]`

Exports all registered Thaumcraft aspects with their color information **and image files**. This includes aspects from Thaumcraft and all addons (e.g., Thaumic Tinkerer, Automagy, Forbidden Magic, etc.).

**Formats:**
- `json` (default): Human-readable JSON format
- `csv`: Comma-separated values for spreadsheet import
- `sqlite`: SQLite database with normalized schema and indexes

**Output Location:** `config/thaumicjade/exports/`
**Image Output:** `config/thaumicjade/exports/aspect_images/` - PNG files named by aspect tag (e.g., `aer.png`, `ignis.png`)

**Example Usage:**
```
/exportaspectregistry json
/exportaspectregistry csv
/exportaspectregistry sqlite
```

**Output Fields:**
- Aspect tag (unique identifier)
- Aspect name (localized display name)
- Color (as integer and hex format)
- RGB components (red, green, blue values)
- Whether aspect is primal or compound
- Component aspects (for compound aspects)
- Texture/image path (original resource location)
- Exported image path (relative path to extracted PNG file)

**Extracted Images:**
The command automatically extracts aspect texture images from the game's resource packs and saves them as individual PNG files in the `aspect_images` subdirectory. These are the actual 16x16 pixel icons used in-game, making them perfect for use in web applications, documentation, or custom tools.

**Use Cases:**
- Building web applications that display aspect information
- Creating documentation for modpacks
- Analyzing aspect color schemes
- Building aspect calculators or research tools
- Data mining for mod compatibility

### `/exportresearch [format]`

Exports all registered Thaumcraft research from all mods with complete details including recipes, dependencies, and the aspect minigame requirements.

**Formats:**
- `json` (default): Human-readable JSON format with full nested structure
- `csv`: Comma-separated values for spreadsheet import (simplified view)
- `sqlite`: SQLite database with normalized relational schema

**Output Location:** `config/thaumicjade/exports/`

**Example Usage:**
```
/exportresearch json
/exportresearch csv
/exportresearch sqlite
```

**Output Data Includes:**

*Basic Information:*
- Research key and category
- Display name and localization
- Grid position (displayColumn, displayRow)

*Research Properties:*
- Type flags (special, round, stub, secondary, virtual, hidden, concealed, auto-unlock)
- Icon (item or resource location)

*Dependencies:*
- Parent research (visible prerequisites)
- Hidden parent research (hidden prerequisites)
- Sibling research (alternative paths)

*Aspect Minigame:*
- Required aspects with amounts for research completion
- All aspects needed for the hexagon connection puzzle

*Research Pages:*
- Page type (text, image, crafting, arcane, crucible, infusion)
- Text content
- Image resources
- Complete recipe data:
  - **Arcane Workbench**: Output, ingredients, vis costs
  - **Crucible**: Output, catalyst, aspect costs
  - **Infusion Crafting**: Output, central item, pedestal ingredients, aspect costs, instability rating
  - All other recipe types supported

**Use Cases:**
- Building Thaumonomicon wikis and documentation
- Creating interactive research tree visualizations
- Building research planning tools
- Analyzing mod integration and progression
- Creating automated research helpers
- Modpack balance analysis

## Building

```bash
./gradlew build
```

The built mod jar will be in `build/libs/`

## Author

- xXseesXx

## License

See LICENSE file for details.
