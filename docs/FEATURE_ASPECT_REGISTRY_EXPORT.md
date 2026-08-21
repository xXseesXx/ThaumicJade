# Aspect Registry Export Feature (Updated with Image Export)

## Summary

This feature adds a new command `/exportaspectregistry` that exports all registered Thaumcraft aspects with their color information **and extracted image files** to JSON, CSV, or SQLite formats. This complements the existing `/exportaspects` command which exports items with their aspects.

## Key Features

- **Complete aspect registry export**: All aspects from Thaumcraft and addons
- **Color information**: Integer, hex, and RGB component formats
- **Aspect relationships**: Shows primal vs compound, and component breakdown
- **Image extraction**: Automatically extracts and saves aspect icons as PNG files
- **Multiple formats**: JSON, CSV, and SQLite with proper indexing
- **Background processing**: Runs in separate thread to avoid server lag

## Key Differences from `/exportaspects`

| Feature | `/exportaspects` | `/exportaspectregistry` |
|---------|------------------|------------------------|
| **What it exports** | Items/blocks with their aspects | All registered aspect definitions |
| **Includes** | Item names, mods, metadata, aspect amounts | Aspect tags, names, colors, components |
| **Use case** | Finding which items contain aspects | Understanding aspect properties and relationships |
| **Data size** | Large (thousands of items) | Small (~50-100 aspects) |

## Implementation Details

### File Created
- `src/main/java/com/xXseesXx/thaumicjade/AspectRegistryExporter.java` (477 lines)

### Data Collected Per Aspect
1. **tag**: Unique identifier (e.g., "aer", "ignis", "metallum")
2. **name**: Display name (e.g., "Air", "Fire", "Metal")
3. **color**: Integer color value
4. **hexColor**: Hex color string (e.g., "#FF0000")
5. **red, green, blue**: RGB components (0-255)
6. **isPrimal**: Whether it's a primal aspect (true) or compound (false)
7. **components**: For compound aspects, shows the two component aspects
8. **imagePath**: Path to the aspect's texture in resource packs
9. **exportedImagePath**: Relative path to the extracted PNG file (e.g., "aspect_images/aer.png")

### Image Extraction

The command automatically extracts aspect textures from Minecraft's resource system and saves them as individual PNG files:
- **Directory**: `config/thaumicjade/exports/aspect_images/`
- **Format**: PNG (16x16 pixels, as they appear in-game)
- **Naming**: Each image is named by its aspect tag (e.g., `aer.png`, `ignis.png`, `metallum.png`)
- **Source**: Loaded from active resource packs, supporting texture pack customizations
- **Error handling**: If an image cannot be extracted, the aspect is still exported but `exportedImagePath` will be null

### Output Formats

#### JSON
```json
{
  "exportDate": "2026-08-18 14:40:16",
  "totalAspects": 50,
  "aspects": [
    {
      "tag": "metallum",
      "name": "Metal",
      "color": 11184810,
      "hexColor": "#AAAAAA",
      "red": 170,
      "green": 170,
      "blue": 170,
      "isPrimal": false,
      "components": {
        "component1": {"tag": "terra", "name": "Earth"},
        "component2": {"tag": "ordo", "name": "Order"}
      },
      "imagePath": "thaumcraft:textures/aspects/metallum.png",
      "exportedImagePath": "aspect_images/metallum.png"
    }
  ]
}
```

#### CSV
Headers: `Tag,Name,Color,HexColor,Red,Green,Blue,IsPrimal,Component1Tag,Component1Name,Component2Tag,Component2Name,ImagePath,ExportedImagePath`

#### SQLite
Tables:
- **metadata**: Export information (date, version, count)
- **aspects**: All aspect data with full indexing (includes exported_image_path column)
- **primal_aspects** (view): Only primal aspects
- **compound_aspects** (view): Only compound aspects

Indexes created on:
- name (for text search)
- is_primal (for filtering)
- hex_color (for color queries)
- component tags (for relationship queries)

## How It Works

1. Accesses `Aspect.aspects` - a HashMap containing all registered aspects
2. Creates `aspect_images` subdirectory in the export folder
3. Iterates through all aspects (includes Thaumcraft + all addon aspects)
4. For each aspect:
   - Extracts color as RGB integer: `aspect.getColor()`
   - Parses RGB components using bit shifting
   - Converts to hex format for web compatibility
   - Identifies primal vs compound aspects via `getComponents()`
   - Gets the ResourceLocation for the aspect's texture
   - Uses Minecraft's resource manager to load the texture
   - Reads the texture as a BufferedImage
   - Writes the image to PNG file in `aspect_images/` directory
5. Exports all collected data to chosen format with proper escaping and formatting
6. Runs in background thread to prevent server lag
7. Provides progress logging for image extraction (success/fail counts)

## Registration

The command is registered in `CommonProxy.serverStarting()`:
```java
event.registerServerCommand(new AspectRegistryExporter());
```

Requires OP permission level 2 (same as `/exportaspects`).

## Use Cases

1. **Web Applications**: Display aspects with accurate colors
2. **Documentation**: Generate aspect reference guides
3. **Modpack Tools**: Analyze which addons add aspects
4. **Research Calculators**: Build tools showing aspect relationships
5. **Data Mining**: Study aspect distribution and color schemes
6. **Mod Development**: Verify custom aspects register correctly

## Testing

The feature was built and compiled successfully:
- Code formatted with Spotless
- No compilation errors
- Build completed successfully
- Example output created in `example_aspect_registry_output.json`

## Files Modified

1. **NEW**: `src/main/java/com/xXseesXx/thaumicjade/AspectRegistryExporter.java`
2. **MODIFIED**: `src/main/java/com/xXseesXx/thaumicjade/CommonProxy.java`
3. **MODIFIED**: `README_THAUMICJADE.md`
4. **NEW**: `example_aspect_registry_output.json` (documentation only)

## Command Usage

```bash
# Export to JSON (default)
/exportaspectregistry

# Export to JSON explicitly
/exportaspectregistry json

# Export to CSV
/exportaspectregistry csv

# Export to SQLite database
/exportaspectregistry sqlite
```

Output location: `config/thaumicjade/exports/`
Filename pattern: `thaumcraft_aspect_registry_YYYY-MM-DD_HH-mm-ss.[json|csv|db]`

## Benefits

- **Complete Coverage**: Captures aspects from all mods (Thaumcraft, Thaumic Tinkerer, Automagy, Forbidden Magic, Thaumic Exploration, etc.)
- **Color Information**: Essential for UI/web applications
- **Relationship Data**: Shows how compound aspects are built from components
- **Multiple Formats**: JSON for web, CSV for analysis, SQLite for complex queries
- **Non-intrusive**: Runs in background thread to avoid server lag
- **Consistent API**: Mirrors the existing `/exportaspects` command structure
