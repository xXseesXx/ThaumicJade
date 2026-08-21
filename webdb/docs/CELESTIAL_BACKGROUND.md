# Celestial Star Cloud Background Implementation

## Overview

The Thaumcraft Aspects Search application now features a beautiful, procedurally-generated celestial background inspired by deep space nebulae and star fields.

## Visual Design

### Background Layers

The background consists of two independent canvas layers:

1. **Nebula Layer** (WebGL)
   - Procedurally generated purple/violet nebula clouds
   - Animated using GPU fragment shaders
   - Deep space atmosphere with organic gas-like formations

2. **Star Layer** (Canvas 2D)
   - 150-400 stars distributed naturally
   - Variable brightness and sizes
   - Subtle twinkling animation on 5% of stars

### Color Palette

| Element | Color | Hex Code |
|---------|-------|----------|
| Deep Space | Dark purple-black | `#020107` |
| Deep Purple | Near-black purple | `#090318` |
| Dark Violet | Deep violet | `#18052D` |
| Violet | Medium purple | `#3A0A61` |
| Bright Purple | Vivid purple | `#6417A0` |
| Blue-Violet | Cool blue-purple | `#17145C` |
| Stars | White/blue-white | `#FFFFFF` / `#CFE8FF` |

## Technical Implementation

### Nebula Rendering

**Technology:** WebGL fragment shader

**Key Features:**
- Simplex noise for organic patterns
- Fractal Brownian Motion (FBM) with 5 octaves
- Domain distortion for gas-like structures
- Multiple noise scales for detail
- Radial cloud pockets for concentrated formations
- Smooth vignette effect
- Very slow animation (time × 0.006)

**Performance:**
- GPU-accelerated rendering
- Adaptive pixel ratio (capped at 2× for high-DPI displays)
- 60 FPS target on modern hardware

### Star Rendering

**Technology:** Canvas 2D API

**Star Distribution:**
- ~87-90% tiny, dim stars
- ~8-10% medium stars  
- ~2-3% bright stars with subtle glow

**Features:**
- Responsive star count based on viewport area
- Individual star properties (size, brightness, twinkle)
- Only 5% of stars twinkle
- Smooth sine-wave brightness variation
- Radial gradient glow for brightest stars

## UI Integration

### Glassmorphism Design

The UI elements use a semi-transparent glassmorphic design that allows the celestial background to show through:

- **Container**: `rgba(9, 3, 24, 0.85)` with backdrop blur
- **Panels**: Semi-transparent dark purple backgrounds
- **Borders**: Glowing purple borders with `rgba(100, 23, 160, 0.3-0.5)`
- **Shadows**: Purple-tinted shadows for depth

### Color Scheme Updates

All UI elements updated to complement the space theme:
- Text colors: Light blue-white (`#cfe8ff`, `#e2e8f0`)
- Buttons: Purple gradients with glow effects
- Tables: Dark purple with bright header gradients
- Selected items: Purple highlights with glowing borders

## Accessibility

### Reduced Motion Support

The background respects `prefers-reduced-motion`:
- When enabled: Nebula animation freezes
- When enabled: Star twinkling disabled
- Static background remains visible
- All functionality preserved

### Pointer Events

Both canvas layers use `pointer-events: none` to ensure:
- No interference with UI interactions
- Proper keyboard navigation
- Clickable elements remain accessible

## Performance Characteristics

### Desktop
- Full resolution rendering
- 150-400 stars based on viewport
- Smooth 60 FPS animation
- WebGL shader calculations on GPU

### Mobile
- Adaptive resolution scaling
- Reduced star count for smaller viewports
- Maintained visual quality
- Battery-friendly rendering

### Low-Power Devices
- Automatic resolution adjustment
- GPU-based nebula (no CPU overhead)
- Graceful performance degradation

## Animation Details

### Nebula Movement
- **Speed**: Extremely slow (0.006× time)
- **Type**: Organic deformation
- **Pattern**: No obvious directional scroll
- **Loop**: Effectively infinite (no visible repeat)

### Star Twinkling
- **Frequency**: Only 5% of stars
- **Speed**: Individual per star (0.001-0.003)
- **Method**: Sine wave alpha modulation
- **Amplitude**: ±15% of base brightness

## Code Structure

```
templates/index.html
│
├── <style>
│   ├── Body background: #020107
│   ├── Canvas positioning (fixed, z-index -2 and -1)
│   └── Glassmorphic UI styling
│
├── <body>
│   ├── <canvas id="nebula-background">
│   ├── <canvas id="star-background">
│   └── <div class="container"> (UI content)
│
└── <script>
    ├── Nebula fragment shader (GLSL)
    ├── WebGL initialization
    ├── Nebula rendering loop
    ├── Star generation
    └── Star rendering loop
```

## Browser Compatibility

- **WebGL Support**: Required for nebula (fallback: none)
- **Canvas 2D**: Required for stars
- **Modern Browsers**: Chrome, Firefox, Safari, Edge
- **Older Browsers**: Graceful degradation (no background)

## Customization

### Adjusting Animation Speed

In the nebula shader:
```glsl
float t = uTime * 0.006;  // Change 0.006 to adjust speed
```

### Changing Star Count

In star generation:
```javascript
const count = Math.min(Math.max(Math.floor(area / 8000), 150), 400);
// Adjust 8000 (density), 150 (min), 400 (max)
```

### Modifying Colors

In the nebula shader, adjust the color palette:
```glsl
vec3 deepSpace = vec3(0.035, 0.012, 0.11);
vec3 violet = vec3(0.227, 0.039, 0.380);
// ... modify RGB values (0.0-1.0 range)
```

## Visual Principles

Following the design document requirements:

✓ **Predominantly dark** - 50-70% of screen remains dark  
✓ **Organic nebula** - Irregular, gas-like cloud formations  
✓ **Subtle animation** - Almost imperceptible movement  
✓ **Natural stars** - Varied brightness, natural distribution  
✓ **No obvious patterns** - Procedural generation avoids repeats  
✓ **Readable content** - UI remains clearly visible  
✓ **GPU rendering** - Nebula generated entirely in shader  
✓ **Accessibility** - Reduced motion support included  

## Result

The final implementation creates a **living deep-space atmosphere** that:
- Enhances the mystical Thaumcraft theme
- Doesn't distract from content
- Performs well across devices
- Respects user preferences
- Creates a premium, immersive experience

The background feels **alive** rather than animated, with slow, organic movement that users notice subconsciously rather than consciously watching.
