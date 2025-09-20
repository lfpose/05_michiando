# Step 16: Polaroid Component and Photo Display

## Objective
Create the polaroid-style photo component that displays cat photos with lo-fi aesthetic, including the white border frame, cat name, and proper styling for the Room interface.

## What to Achieve
- Build reusable Polaroid component matching specification design
- Display thumbnail photos within white polaroid-style frames
- Add cat name display in bottom border area
- Implement proper touch handling for navigation to detail view
- Create consistent styling and accessibility features

## Approach
1. **Component Design**: Create Polaroid component with white border and photo display
2. **Image Loading**: Integrate thumbnail loading with loading states
3. **Text Display**: Add cat name in polaroid bottom border
4. **Touch Handling**: Implement onPress navigation to detail screen
5. **Styling**: Match lo-fi aesthetic with shadows and border styling

## Expected Outputs
- Complete Polaroid component with white border frame
- Thumbnail image display (84x84px photo area)
- Cat name displayed in bottom border (12px font)
- Proper touch feedback and navigation
- Loading state for thumbnail images
- Error handling for missing or corrupted thumbnails
- Accessibility support with proper labels

## Dependencies
- Step 04: UI components (Card component base)
- Step 14: Image processing (thumbnail generation)
- Step 03: Design system (colors, typography, spacing)

## Verification Criteria
- [ ] Polaroid displays with correct dimensions (100x120px total)
- [ ] White border matches specification (8px sides/top, 16px bottom)
- [ ] Thumbnail image displays correctly (84x84px)
- [ ] Cat name shows in bottom border, truncated if long
- [ ] Touch interaction navigates to detail screen with correct photo ID
- [ ] Loading state shows while thumbnail loads
- [ ] Error state handles missing thumbnails gracefully
- [ ] Drop shadow provides subtle depth effect
- [ ] Component is accessible with screen reader labels
- [ ] Styling matches lo-fi design system aesthetic

## Technical Notes
- Use Image component with proper loading and error handling
- Implement proper aspect ratio handling for thumbnails
- Add subtle drop shadow matching design specifications
- Handle long cat names with text truncation
- Ensure touch target meets accessibility minimums (44pt)

## Key Component Features

### Polaroid Frame Structure
- **Overall Size**: 100x120px (width x height)
- **Border**: White background (#FFFFFF) with padding
- **Photo Area**: 84x84px square image display area
- **Name Area**: Bottom section for cat name display
- **Shadow**: Subtle drop shadow (2px blur, 0.1 opacity)

### Image Display Integration
- **Thumbnail Source**: Use thumbnail path from CatPhoto object
- **Loading State**: Show placeholder while thumbnail loads
- **Error State**: Show default image or placeholder for missing files
- **Aspect Ratio**: Maintain square aspect with proper cropping
- **Performance**: Optimize image loading for scrolling performance

### Text Display Implementation
- **Cat Name**: Display in bottom border area
- **Typography**: 12px font size (small from design system)
- **Color**: Dark text (#1B1B1B) for readability
- **Truncation**: Single line with ellipsis for long names
- **Positioning**: Centered in bottom border area

### Touch Interaction Handling
- **Press Area**: Entire polaroid frame is touchable
- **Visual Feedback**: Brief opacity change on press (0.8 opacity)
- **Navigation**: Call onPress callback with cat photo data
- **Accessibility**: Proper accessibility label with cat name
- **Touch Target**: Ensure minimum 44pt touch area

## Component Interface
```typescript
interface PolaroidProps {
  cat: CatPhoto;
  onPress: (cat: CatPhoto) => void;
  style?: ViewStyle;
  testID?: string;
}
```

### Component Layout Structure
```
Polaroid Component (100x120px)
├── White Border Frame
├── Photo Area (84x84px)
│   ├── Thumbnail Image
│   ├── Loading Placeholder
│   └── Error Placeholder
└── Name Area (bottom border)
    └── Cat Name Text (centered, truncated)
```

### Styling Specifications
- **Background Color**: White (#FFFFFF)
- **Border Radius**: 4px for subtle rounded corners
- **Padding**: 8px on all sides, 16px bottom for name area
- **Shadow**: shadowColor: #000, offset: (0, 2), opacity: 0.1, radius: 4
- **Text Color**: Dark text (#1B1B1B)
- **Text Size**: 12px (small from typography scale)

### Image Loading States
- **Loading**: Light gray placeholder or subtle loading indicator
- **Loaded**: Display thumbnail image with proper aspect ratio
- **Error**: Default cat silhouette or "missing image" placeholder
- **Empty**: Handle case where thumbnail path is invalid

### Accessibility Implementation
- **Accessibility Label**: "Photo of [cat name], taken on [date]"
- **Accessibility Role**: "button" for touch interaction
- **Accessibility Hint**: "Tap to view photo details"
- **Touch Target**: Ensure component meets 44pt minimum
- **Screen Reader**: Proper navigation and content description

## Performance Considerations
- **Image Caching**: Efficient thumbnail loading and caching
- **Memory Usage**: Optimize for scrolling with many polaroids
- **Render Optimization**: Use React.memo for performance
- **Lazy Loading**: Consider lazy loading for large collections (future)
- **Smooth Scrolling**: Ensure component doesn't impact scroll performance

## Error Handling
- **Missing Thumbnail**: Show placeholder image
- **Corrupted Image**: Fallback to default image
- **Loading Failures**: Retry mechanism or permanent placeholder
- **File System Errors**: Graceful degradation
- **Invalid Props**: Handle missing or invalid cat data

## Component Variants
- **Standard**: Full polaroid with image and name
- **Loading**: Skeleton/placeholder state while loading
- **Error**: Error state with retry option (if applicable)
- **Empty**: State for invalid or missing photo data

## Integration Requirements
- **Room Screen**: Display in grid layout with proper spacing
- **Navigation**: Integrate with detail screen navigation
- **Data Source**: Connect with CatPhoto objects from storage
- **State Management**: Handle loading and error states appropriately

## Handoff to Next Step
- Polaroid component is fully functional and styled
- Component handles all loading and error states
- Touch interaction and navigation work correctly
- Accessibility features are implemented
- Ready for Room layout and arrangement implementation
