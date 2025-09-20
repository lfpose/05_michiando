# Step 17: Room Layout Algorithm and Photo Arrangement

## Objective
Implement the room layout algorithm that arranges polaroid photos in an organic, grid-like pattern with slight random rotation and positioning for a natural wall appearance.

## What to Achieve
- Create layout algorithm that positions polaroids in grid-like arrangement
- Add organic randomness with slight rotation and position offsets
- Ensure photos don't overlap significantly while maintaining natural feel
- Handle different screen sizes and orientations responsively
- Optimize layout calculation for performance with large collections

## Approach
1. **Grid Foundation**: Calculate base grid positions based on screen width
2. **Organic Randomization**: Add random rotation and position offsets
3. **Collision Prevention**: Ensure photos don't overlap significantly
4. **Responsive Design**: Adapt to different screen sizes
5. **Performance Optimization**: Efficient calculation and re-calculation

## Expected Outputs
- Layout algorithm that positions polaroids naturally on wall
- Random rotation between -4° to +4° for organic feel
- Slight position randomness (±10px) from grid positions
- Responsive layout that adapts to screen width
- Performance optimization for 50+ photos
- Smooth re-layout when photos are added or removed

## Dependencies
- Step 16: Polaroid component (component dimensions needed)
- Step 08: Room screen shell (container layout)
- Step 03: Design system (spacing constants)

## Verification Criteria
- [ ] Photos arrange in grid-like pattern with organic spacing
- [ ] Each photo has slight random rotation (-4° to +4°)
- [ ] Position randomness creates natural wall appearance
- [ ] No significant photo overlaps or collisions
- [ ] Layout adapts properly to different screen widths
- [ ] Performance remains smooth with 50+ photos
- [ ] New photos integrate seamlessly into existing layout
- [ ] Layout calculation completes quickly (under 100ms for 50 photos)
- [ ] Room scrolling works smoothly with calculated layout
- [ ] Empty areas are distributed naturally

## Technical Notes
- Calculate number of columns based on polaroid width (100px) plus margins
- Add 16px margins around each polaroid for breathing room
- Use deterministic randomness based on photo ID for consistency
- Consider screen safe areas and padding in calculations
- Optimize for minimal layout recalculations

## Key Algorithm Components

### Grid Calculation
- **Base Grid**: Calculate columns based on screen width and polaroid size
- **Column Count**: Math.floor((screenWidth - padding) / (polaroidWidth + margin))
- **Row Heights**: Calculate row positions with consistent spacing
- **Screen Margins**: Account for safe areas and padding (16px minimum)

### Position Randomization
- **Random Offset**: ±10px in both X and Y directions from grid position
- **Rotation**: Random rotation between -4° and +4° degrees
- **Deterministic**: Use photo ID as seed for consistent positioning
- **Collision Avoidance**: Ensure randomness doesn't cause overlaps

### Layout Data Structure
```typescript
interface PhotoPosition {
  id: string;
  x: number;
  y: number;
  rotation: number;
  zIndex: number;
}

interface LayoutResult {
  positions: PhotoPosition[];
  totalHeight: number;
  columns: number;
}
```

### Algorithm Implementation Strategy
- **Input**: Array of CatPhoto objects and screen dimensions
- **Process**: Calculate grid positions, apply randomness, check collisions
- **Output**: Array of position objects with x, y, rotation for each photo
- **Performance**: Memoize calculations based on screen size and photo count

## Layout Calculation Process
1. **Screen Analysis**: Determine available space and calculate columns
2. **Grid Generation**: Create base grid positions for all photos
3. **Randomization Pass**: Apply random offsets and rotations
4. **Collision Check**: Adjust positions to prevent significant overlaps
5. **Final Positioning**: Generate final position data for rendering

### Randomness Implementation
- **Seed Function**: Use photo ID hash for deterministic randomness
- **Position Offset**: Random value between -10 and +10 pixels
- **Rotation Angle**: Random value between -4 and +4 degrees
- **Consistency**: Same photo always gets same random values

### Responsive Behavior
- **Column Adaptation**: Recalculate columns when screen width changes
- **Layout Refresh**: Re-run algorithm on orientation or window changes
- **Performance**: Only recalculate when necessary (screen size change)
- **Smooth Transitions**: Animate position changes when layout updates

## Performance Optimization
- **Calculation Caching**: Cache layout results based on screen size and photo count
- **Incremental Updates**: Add new photos to existing layout without full recalculation
- **Memory Efficiency**: Store only necessary position data
- **Render Optimization**: Use absolute positioning for optimal performance

### Collision Detection
- **Overlap Threshold**: Allow minor overlaps (5px) for natural appearance
- **Adjustment Strategy**: Move photos with minimal distance adjustments
- **Priority System**: Earlier photos get priority in positioning
- **Fallback**: Revert to grid position if collision can't be resolved

### Screen Size Handling
- **Breakpoints**: Define column counts for different screen widths
- **Minimum Margins**: Ensure minimum spacing even on small screens
- **Maximum Columns**: Limit columns for readability on large screens
- **Safe Areas**: Account for device-specific safe areas and notches

## Layout Algorithm Specifications
- **Polaroid Size**: 100x120px (width x height)
- **Minimum Margin**: 16px between polaroids
- **Random Offset Range**: ±10px in X and Y directions
- **Rotation Range**: ±4° from vertical
- **Overlap Tolerance**: Maximum 5px overlap allowed
- **Screen Margins**: 16px padding from screen edges

### Grid Calculation Example
```
Screen Width: 375px (iPhone)
Polaroid Width: 100px
Margin: 16px
Available Width: 375 - (16 * 2) = 343px
Column Width: 100 + 16 = 116px
Columns: Math.floor(343 / 116) = 2 columns
```

## Integration with Room Display
- **Position Application**: Apply calculated positions to Polaroid components
- **Animation**: Smooth transitions when layout changes
- **ScrollView Height**: Calculate total content height for scrolling
- **Performance**: Efficient rendering with absolute positioning

## Error Handling
- **Invalid Dimensions**: Handle missing or invalid screen dimensions
- **Empty Collection**: Graceful handling when no photos exist
- **Calculation Errors**: Fallback to simple grid if algorithm fails
- **Memory Issues**: Handle large collections efficiently

## Future Extensibility
- **Layout Themes**: Structure allows for different arrangement styles
- **User Preferences**: Foundation for user-customizable layouts
- **Animation Support**: Position data ready for entry/exit animations
- **Performance Scaling**: Algorithm designed to handle growth

## Handoff to Next Step
- Layout algorithm calculates photo positions correctly
- Organic randomness creates natural wall appearance
- Performance is optimized for target collection sizes
- Integration with Room display is functional
- Ready for photo interaction and navigation implementation
