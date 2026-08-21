# Tinkers' Construct Export Feature

## Overview
The `/exporttinkers` command provides a comprehensive export of all Tinkers' Construct data including materials, tool parts, and complete tool recipes with stat calculations.

## Command Usage
```
/exporttinkers
```
Requires OP permissions (level 2). The export runs in a background thread and saves to the same directory as aspect exports.

## Export Structure

### 1. Materials
Complete list of all available materials with their properties:
- **materialId**: Unique identifier
- **materialName**: Display name (e.g., "Iron", "Cobalt")
- **localizationString**: I18n key
- **durability**: Base durability value
- **miningSpeed**: Mining speed multiplier
- **miningLevel**: Harvest level (0=Wood, 1=Stone, 2=Iron, 3=Diamond, 4=Cobalt/Ardite)
- **attack**: Base attack damage
- **handleModifier**: Multiplier when used as handle
- **reinforced**: Reinforcement level
- **ability**: Special trait (e.g., "Jagged", "Stonebound", "Writable")

### 2. Tool Parts (28 types)
Detailed information about each craftable part:

#### Basic Parts
- **Pickaxe Head** (2 ingots) - Mining head
- **Shovel Head** (2 ingots) - Digging head
- **Axe Head** (2 ingots) - Chopping head
- **Sword Blade** (2 ingots) - Melee blade

#### Handles & Bindings
- **Tool Rod** (1 ingot) - Standard handle
- **Tough Tool Rod** (3 ingots) - Heavy handle for large tools
- **Binding** (1 ingot) - Small tools binding
- **Tough Binding** (3 ingots) - Large tools binding

#### Guards
- **Wide Guard** (1 ingot) - Broadsword guard
- **Hand Guard** (1 ingot) - Rapier guard
- **Crossbar** (1 ingot) - Longsword guard
- **Full Guard** (1 ingot) - Dagger guard

#### Large Parts
- **Large Plate** (8 ingots) - Heavy tool component
- **Large Sword Blade** (8 ingots) - Cleaver blade
- **Hammer Head** (8 ingots) - 3x3 mining
- **Excavator Head** (8 ingots) - 3x3 digging
- **Scythe Head** (8 ingots) - Harvesting
- **Broad Axe Head** (8 ingots) - Tree felling

#### Ranged Parts
- **Arrow Head** (1 ingot) - Arrow damage
- **Fletching** (1 ingot) - Arrow flight
- **Bow Limb** (3 ingots) - Bow component
- **Bowstring** (non-material) - String/fabric

#### Special Parts
- **Sign Head** (3 ingots) - Battlesign
- **Chisel Head** (1 ingot) - Block carving
- **Pan** (3 ingots) - Frying pan
- **Knife Blade** (1 ingot) - Dagger

Each part includes:
- **partId**: Internal identifier
- **displayName**: User-facing name
- **materialCost**: Ingots required
- **description**: Purpose
- **usedInTools**: List of tools using this part
- **statEffect**: What stats this part contributes

### 3. Tools (24 types with complete recipes)

#### Mining Tools
**Pickaxe** (4 ingots)
- Recipe: pickaxe_head + tool_rod + binding
- Stats: head_durability × handle_modifier + extras
- Mining Speed: head_speed
- Harvest Level: head_harvest_level
- Attack: head_attack + 1

**Shovel** (3 ingots)
- Recipe: shovel_head + tool_rod
- Stats: head_durability × handle_modifier
- Mining Speed: head_speed

**Hatchet** (3 ingots)
- Recipe: axe_head + tool_rod
- Stats: head_durability × handle_modifier
- Attack: head_attack + 2

**Mattock** (6 ingots)
- Recipe: axe_head + shovel_head + tool_rod + binding
- Multi-purpose tool (shovel + hatchet + hoe)
- Stats: (axe + shovel) × handle_modifier × 0.75

#### Melee Weapons
**Broadsword** (4 ingots)
- Recipe: sword_blade + tool_rod + wide_guard
- Attack: blade_attack + 4
- Defense bonus from guard

**Longsword** (4 ingots)
- Recipe: sword_blade + tool_rod + crossbar
- Attack: blade_attack + 4
- Extended reach

**Rapier** (4 ingots)
- Recipe: sword_blade + tool_rod + hand_guard
- Attack: blade_attack + 2
- Armor penetration, fast attack

**Dagger** (3 ingots)
- Recipe: knife_blade + tool_rod + full_guard
- Durability: blade × handle × 0.5
- Very fast attack speed

**Frying Pan** (4 ingots)
- Recipe: pan + tool_rod
- High knockback
- Cooks food on hit

**Battlesign** (4 ingots)
- Recipe: sign_head + tool_rod
- Can be placed as sign

#### Large Tools (AOE)
**Hammer** (27 ingots)
- Recipe: hammer_head + 2×large_plate + tough_tool_rod
- 3x3 mining area
- Speed: head_speed × 0.4

**Excavator** (27 ingots)
- Recipe: excavator_head + 2×large_plate + tough_binding
- 3x3 digging area
- Speed: head_speed × 0.28

**Lumber Axe** (27 ingots)
- Recipe: broad_axe_head + 2×large_plate + tough_binding
- Chops entire trees
- Speed: head_speed × 0.35

**Scythe** (17 ingots)
- Recipe: scythe_head + 2×tough_tool_rod + tough_binding
- 3x3x3 harvest area
- Melee + harvesting

**Cleaver** (22 ingots)
- Recipe: large_sword_blade + 2×tough_tool_rod + large_plate
- Attack: blade_attack + 8
- Beheading effect

#### Ranged Weapons
**Shortbow** (6 ingots)
- Recipe: 2×bow_limb + bowstring
- Draw Speed: limb_speed × 1.2
- Arrow Speed: limb_speed × 1.0
- Faster draw, lower power

**Longbow** (6 ingots)
- Recipe: 2×bow_limb + bowstring
- Draw Speed: limb_speed × 0.83
- Arrow Speed: limb_speed × 1.2
- Slower draw, higher power

**Crossbow** (9 ingots)
- Recipe: 2×bow_limb + tough_tool_rod + bowstring
- Draw Speed: limb_speed × 0.5
- Arrow Speed: limb_speed × 1.5
- Slowest reload, highest power

**Arrow** (3 parts)
- Recipe: arrow_head + tool_rod + fletching
- Durability: sum of all parts
- Damage: head_attack
- Fletching affects accuracy

#### Utility Tools
**Chisel** (2 ingots)
- Recipe: chisel_head + tool_rod
- Carves decorative blocks

## Stat Calculation Formulas

### Durability
- **Basic tools**: `head_durability × handle_modifier`
- **Tools with binding**: `head_durability × handle_modifier + binding × 0.1`
- **Large tools**: `(head + plate1 + plate2) × handle_modifier`
- **Composite tools**: Average or sum of component durabilities

### Mining Speed
- **Normal tools**: Use head speed directly
- **AOE tools**: Reduced speed (0.28-0.4× of head speed)

### Attack Damage
- **Weapons**: `head_attack + bonus`
- Bonuses vary by tool type (1-8 points)

### Special Modifiers
- **Handle Modifier**: Multiplies durability
- **Reinforced**: Increases unbreaking chance
- **Material Abilities**: Special effects like Jagged, Stonebound, etc.

## JSON Export Format

```json
{
  "exportTimestamp": "2026-08-20_15-17-00",
  "modName": "Tinkers' Construct",
  "dataVersion": "1.0",
  
  "materials": [
    {
      "materialId": 2,
      "materialName": "Iron",
      "durability": 250,
      "miningSpeed": 6,
      "miningLevel": 2,
      "attack": 2,
      "handleModifier": 1.0,
      "reinforced": 1,
      "ability": "Reinforced I"
    }
  ],
  "totalMaterials": 50,
  
  "toolParts": [
    {
      "partId": "pickaxe_head",
      "displayName": "Pickaxe Head",
      "materialCost": 2,
      "description": "Mining head for pickaxes",
      "statEffect": "Determines mining speed, harvest level, and durability",
      "usedInTools": ["Pickaxe"]
    }
  ],
  "totalToolParts": 29,
  
  "tools": [
    {
      "toolId": "pickaxe",
      "displayName": "Pickaxe",
      "description": "Basic mining tool",
      "category": "Mining",
      "recipe": {
        "requiredParts": [
          {"partType": "pickaxe_head", "materialCost": 2},
          {"partType": "tool_rod", "materialCost": 1},
          {"partType": "binding", "materialCost": 1}
        ],
        "totalMaterialCost": 4
      },
      "statCalculations": [
        "Durability = head_durability * handle_modifier + rod_durability * 0.1 + binding_durability * 0.1",
        "Mining Speed = head_speed",
        "Harvest Level = head_harvest_level",
        "Attack = head_attack + 1"
      ]
    }
  ],
  "totalTools": 24
}
```

## Use Cases

1. **Database Building**: Import into SQLite or other databases for querying
2. **Wiki Generation**: Auto-generate tool documentation
3. **Calculators**: Build tool stat calculators
4. **Modpack Documentation**: Document available materials and tools
5. **Comparison Tools**: Compare material choices
6. **Recipe Planners**: Calculate material requirements

## Material Cost Reference

- Small parts (rod, binding, guard): 1 ingot
- Medium parts (heads): 2 ingots  
- Large parts (pan, sign, tough parts): 3 ingots
- Heavy parts (plates, large heads): 8 ingots

## Testing

Run in-game:
```
/exporttinkers
```

Output file location: `<minecraft>/config/thaumicjade/tinkers_construct_data_<timestamp>.json`
