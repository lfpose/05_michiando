# Spec 05: Room Interface - The Main Hub

## Overview
The Room is the central hub where all cat photos appear as polaroids on a wall. Users tap photos to view details and use the floating camera button to capture new cats.

## Requirements

### Room Visual Design
- **Wall Background**: Off-white textured appearance (#F5F1E8) but mainly image from assets (see example in assets/images/room_xxx)
- **Polaroid Layout**: Grid-like arrangement with slight random rotation (-4° to +4°)
- **Spacing**: Adequate margins between photos to prevent crowding
- **Scrolling**: Vertical scroll when photos exceed screen space

### Polaroid Photo Display
- **Size**: 100x120px including white border frame
- **Border**: White polaroid-style border (8px on sides/top, 16px bottom)
- **Photo Area**: 84x84px square image display
- **Cat Name**: Displayed in bottom border area, truncated if long
- **Shadow**: Subtle drop shadow for depth (2px blur, 0.1 opacity)
- **Rotation**: Random slight rotation for organic placement feel

### Photo Layout Algorithm
- **Grid Base**: Calculate columns based on screen width and polaroid size
- **Organic Placement**: Add random offset (±10px x/y) from grid positions
- **Collision Prevention**: Ensure photos don't overlap significantly
- **Responsive**: Adapt layout to different screen sizes automatically
- **Performance**: Efficient layout calculation for large collections

### Floating Action Button (FAB)
- **Position**: Bottom-right corner with 24px margin from edges
- **Size**: 56x56px circular button
- **Style**: Black background with white camera icon
- **Shadow**: Prominent shadow for elevation
- **Action**: Opens Camera screen when tapped
- **Accessibility**: Clear label for screen readers

### Empty State
- **Message**: "Your cat room awaits" with subtitle about adding first photo
- **Visual**: Centered text on empty wall background
- **Call-to-Action**: Emphasize camera button for first photo
- **Friendly Tone**: Welcoming language that matches app personality

### Photo Interactions
- **Tap Photo**: Navigate to Detail screen for that cat
- **Long Press**: No action in MVP (reserved for future selection mode)
- **Visual Feedback**: Brief highlight on tap
- **Touch Targets**: Entire polaroid frame is tappable

### New Photo Animation
- **Entry Animation**: New photos "stick to wall" with gentle bounce
- **Duration**: 300ms spring animation
- **Sequence**: Scale from 0 to 1 with slight overshoot then settle
- **Delay**: Slight delay if multiple photos added quickly

### Performance Optimization
- **Large Collections**: Use FlatList when collection exceeds 50 photos
- **Thumbnail Loading**: Load images progressively as needed
- **Memory Management**: Recycle off-screen photo components
- **Smooth Scrolling**: 60fps scroll performance target

### Loading States
- **Initial Load**: Show loading indicator while fetching photos
- **Empty Loading**: Skeleton placeholder during first load
- **Error State**: Friendly error message with retry option if loading fails

## vNext Features
- Pinch to zoom room view
- Room themes and customization
- Photo clustering by date
- Drag to rearrange photos
- Multiple room layouts

## MVP Acceptance Criteria
- [ ] Room loads and displays all saved cat photos
- [ ] Photos appear as polaroids with slight random rotation
- [ ] Tapping photo navigates to detail screen
- [ ] FAB button opens camera screen
- [ ] Empty state shows when no photos exist
- [ ] New photos animate into place with "stick to wall" effect
- [ ] Performance remains smooth with 50+ photos
- [ ] Layout adapts to different screen sizes
- [ ] All interactive elements are accessible
- [ ] Photos display in date order (newest first)
- [ ] Room background has warm, wall-like appearance
- [ ] Loading state shows while fetching photos
