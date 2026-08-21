# Research Export Feature

## Summary

This feature adds the `/exportresearch` command that exports **all** Thaumcraft research from Thaumcraft and all addons to JSON, CSV, or SQLite formats. The export includes complete research data: dependencies, recipes, aspect minigame requirements, and all research pages.

## Key Features

- **Complete research registry**: All research from Thaumcraft and all addons
- **Full dependency tree**: Parents, hidden parents, and sibling research
- **Recipe extraction**: Arcane, crucible, infusion, and all other recipe types
- **Aspect minigame data**: Required aspects and amounts for the connection puzzle
- **Page-level details**: Text, images, and embedded recipes
- **Research properties**: Type flags, visibility, auto-unlock status
- **Multiple formats**: JSON (nested), CSV (flat), SQLite (relational)
- **Background processing**: Runs in separate thread

## Research Data Captured

### Basic Information
- **key**: Unique research identifier (e.g., "THAUMIUM", "INFUSION")
- **category**: Research tab (e.g., "BASICS", "ALCHEMY", "ARTIFICE")
- **name**: Display name (localized)
- **displayColumn/displayRow**: Position in research GUI

### Research Type Flags
- **isSpecial**: Special/spiky icon
- **isRound**: Round icon
- **isStub**: Stub research (placeholder)
- **isSecondary**: Secondary research (smaller)
- **isVirtual**: Virtual research (not visible)
- **isHidden**: Hidden until discovered
- **isConcealed**: Concealed (??? marks)
- **isAutoUnlock**: Automatically unlocks

### Icon
- **iconItem**: ItemStack representation (e.g., "minecraft:iron_ingot@0*1")
- **iconResource**: ResourceLocation for custom textures

### Dependencies
- **parents**: Array of parent research keys (visible prerequisites)
- **parentsHidden**: Array of hidden parent keys (unlock but don't show connection)
- **siblings**: Array of sibling keys (alternative research paths)

### Aspect Requirements (Minigame)
- **aspectRequirements**: Map of aspect tag to amount
  - These are the aspects needed for the hexagon connection puzzle
  - Example: `{"ignis": 5, "metallum": 3}` means 5 fire + 3 metal aspects

### Research Pages

Each research can have multiple pages, extracted with full details:

#### Page Types
- **TEXT**: Text-only page with descriptions
- **IMAGE**: Image page with custom texture
- **NORMAL_CRAFTING**: Standard crafting table recipe
- **ARCANE_RECIPE**: Arcane workbench recipe
- **CRUCIBLE_CRAFTING**: Crucible recipe
- **INFUSION_CRAFTING**: Infusion altar recipe
- **COMPOUND_CRAFTING**: Multiple recipes on one page

#### Page Data
- **pageNumber**: Page index (0-based)
- **type**: Page type enum
- **text**: Localized text content
- **image**: ResourceLocation for images
- **recipeOutput**: Output ItemStack

#### Recipe Details

**Arcane Workbench Recipes:**
```json
{
  "type": "arcane",
  "output": "Thaumcraft:ItemResource@2*6",
  "aspects": {
    "aer": 5,
    "terra": 5
  }
}
```

**Crucible Recipes:**
```json
{
  "type": "crucible",
  "output": "Thaumcraft:ItemResource@0*1",
  "catalyst": "minecraft:iron_ingot",
  "aspects": {
    "metallum": 5,
    "praecantatio": 2
  }
}
```

**Infusion Recipes:**
```json
{
  "type": "infusion",
  "output": "Thaumcraft:ItemBaubleBlanks@0*1",
  "centralItem": "minecraft:gold_ingot",
  "ingredients": [
    "minecraft:string",
    "minecraft:gold_nugget",
    "minecraft:string",
    "minecraft:gold_nugget"
  ],
  "aspects": {
    "praecantatio": 8,
    "auram": 8,
    "metallum": 4
  },
  "instability": 1
}
```

## Output Formats

### JSON Format

Nested structure preserving all relationships:

```json
{
  "exportDate": "2026-08-18 18:09:05",
  "totalResearch": 245,
  "research": [
    {
      "key": "THAUMIUM",
      "category": "BASICS",
      "name": "Thaumium",
      "displayColumn": -4,
      "displayRow": 2,
      "isSpecial": false,
      "isRound": false,
      "isStub": false,
      "isSecondary": false,
      "isVirtual": false,
      "isHidden": false,
      "isConcealed": false,
      "isAutoUnlock": false,
      "iconItem": "Thaumcraft:ItemResource@2*1",
      "parents": ["RESEARCH"],
      "aspectRequirements": {
        "metallum": 3,
        "praecantatio": 3
      },
      "pages": [
        {
          "pageNumber": 0,
          "type": "TEXT",
          "text": "tc.research_page.THAUMIUM"
        },
        {
          "pageNumber": 1,
          "type": "CRUCIBLE_CRAFTING",
          "recipe": {
            "type": "crucible",
            "output": "Thaumcraft:ItemResource@2*1",
            "catalyst": "minecraft:iron_ingot",
            "aspects": {
              "metallum": 5,
              "praecantatio": 2
            }
          }
        }
      ]
    }
  ]
}
```

### CSV Format

Flattened structure for spreadsheet analysis:

```
Key,Category,Name,DisplayColumn,DisplayRow,IsSpecial,IsRound,IsStub,IsSecondary,IsVirtual,IsHidden,IsConcealed,IsAutoUnlock,IconItem,IconResource,Parents,ParentsHidden,Siblings,AspectRequirements,PageCount
THAUMIUM,BASICS,Thaumium,-4,2,false,false,false,false,false,false,false,false,Thaumcraft:ItemResource@2*1,,RESEARCH,,,{metallum=3; praecantatio=3},2
```

### SQLite Format

Normalized relational database:

**Tables:**
- `metadata`: Export information
- `research`: Main research table
- `dependencies`: Parent/sibling relationships
- `aspect_requirements`: Aspect minigame requirements
- `pages`: Research pages with recipes

**Indexes:** On research_key, category, and all foreign keys

## Implementation Details

### Data Collection Process

1. Access `ResearchCategories.researchCategories` - global map of all research
2. Iterate through each category
3. For each research in category:
   - Extract basic properties and flags
   - Collect parent/sibling/hidden dependencies
   - Extract aspect requirements from tags (AspectList)
   - Process each ResearchPage:
     - Detect page type
     - Extract text/image content
     - Parse recipes based on type (IArcaneRecipe, CrucibleRecipe, InfusionRecipe)
     - Extract recipe ingredients, aspects, and outputs
4. Export to chosen format

### Recipe Type Detection

The exporter handles multiple recipe types:
- **IArcaneRecipe**: Interface for arcane workbench recipes
- **CrucibleRecipe**: Crucible crafting with catalyst + aspects
- **InfusionRecipe**: Infusion altar with central item + pedestals + aspects + instability
- **Generic recipes**: Fallback for addon-specific recipes

### Aspect Requirements

The `research.tags` field is an AspectList containing the aspects required for the minigame. The exporter:
1. Iterates through aspects in the list
2. Extracts tag and amount
3. Stores in aspectRequirements map

## Use Cases

### Documentation & Wikis
- Generate complete Thaumonomicon documentation
- Create searchable research databases
- Build interactive research guides

### Research Planning Tools
- Visualize research tree dependencies
- Calculate total aspect costs for research paths
- Find optimal research order

### Mod Development
- Analyze research from other mods
- Verify addon integration
- Debug research registration

### Modpack Creation
- Balance progression gates
- Identify conflicts or gaps
- Create custom research documentation

### Data Analysis
- Count research by mod
- Analyze aspect distribution
- Find recipe patterns
- Track complexity trends

## Files Created/Modified

1. **NEW**: `src/main/java/com/xXseesXx/thaumicjade/ResearchExporter.java` (926 lines)
2. **MODIFIED**: `src/main/java/com/xXseesXx/thaumicjade/CommonProxy.java`
3. **MODIFIED**: `README_THAUMICJADE.md`
4. **NEW**: `FEATURE_RESEARCH_EXPORT.md` (this file)

## Example Queries (SQLite)

```sql
-- Find all research in ALCHEMY category
SELECT * FROM research WHERE category = 'ALCHEMY';

-- Find research requiring specific aspects
SELECT r.key, r.name, a.aspect, a.amount 
FROM research r 
JOIN aspect_requirements a ON r.key = a.research_key 
WHERE a.aspect = 'ignis';

-- Find research dependencies
SELECT r1.name as research, r2.name as requires
FROM dependencies d
JOIN research r1 ON d.research_key = r1.key
JOIN research r2 ON d.dependency_key = r2.key
WHERE d.dependency_type = 'parent';

-- Count research by category
SELECT category, COUNT(*) FROM research GROUP BY category;

-- Find most complex research (by aspect requirements)
SELECT r.key, r.name, SUM(a.amount) as total_aspects
FROM research r
JOIN aspect_requirements a ON r.key = a.research_key
GROUP BY r.key
ORDER BY total_aspects DESC;
```

## Command Usage

```bash
# Export to JSON (default)
/exportresearch

# Export to JSON explicitly
/exportresearch json

# Export to CSV
/exportresearch csv

# Export to SQLite database
/exportresearch sqlite
```

**Output location:** `config/thaumicjade/exports/`  
**Filename pattern:** `thaumcraft_research_YYYY-MM-DD_HH-mm-ss.[json|csv|db]`

## Build Status
✅ Compiled successfully  
✅ Formatted with Spotless  
✅ No warnings or errors  
✅ Ready for use

## Complete Coverage

The exporter captures research from:
- **Thaumcraft 4** (base mod)
- **Thaumic Tinkerer**
- **Thaumic Exploration**
- **Automagy**
- **Forbidden Magic**
- **Thaumic Horizons**
- **Thaumic Energistics**
- **Thaumic Infusion**
- **Witching Gadgets**
- **Gadomancy**
- **Magic Bees** (Thaumcraft integration)
- Any other addon that registers research via Thaumcraft API

All research is automatically discovered regardless of source mod.
