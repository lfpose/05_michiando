# Spec 02: Design System - Minimal Lo-fi Aesthetic

## Overview
Establish minimal visual foundation with lo-fi, black/white aesthetic and essential UI components for MVP.

## Requirements

### Color Palette
- **Black**: #000000 (primary text, FAB background)
- **White**: #FFFFFF (polaroid borders, button text)
- **Off-white**: #F5F1E8 (room wall background)
- **Dark Text**: #1B1B1B (readable text on light backgrounds)
- **Muted Line**: #CCCCCC (borders, dividers, subtle elements)
- **Error Red**: #DC2626 (error messages)
- **Success Green**: #16A34A (confirmations)

### Typography System
- **Font Family**: System default (SF Pro on iOS, Roboto on Android)
- **Title**: 20px for screen headings
- **Body**: 16px for regular text and buttons
- **Small**: 12px for captions and metadata
- **Weights**: Regular (400), Medium (500), Bold (700)

### Essential Components
- **Button**: Primary (black background) and ghost (transparent) variants
- **Polaroid Card**: White border frame for photos with name caption
- **Modal**: Overlay for naming with semi-transparent background
- **FAB**: Floating action button for camera access
- **Loading**: Simple activity indicator

### Layout Constants
- **Spacing Scale**: 4px, 8px, 16px, 24px, 32px increments
- **Touch Targets**: 44pt minimum for accessibility
- **Polaroid Size**: 100x120px including white border
- **Screen Margins**: 16px from edges

### Animation Principles
- **Duration**: 150ms (quick), 300ms (normal)
- **Easing**: Native spring animations
- **Reduced Motion**: Respect accessibility preference
- **Performance**: 60fps target on all interactions

### Accessibility Requirements
- **Touch Targets**: 44pt minimum size
- **Screen Reader**: Labels on all interactive elements
- **Text Scaling**: Support dynamic text sizes
- **Motion**: Provide reduced motion alternatives

## MVP Acceptance Criteria
- [ ] Typography scales work on both iOS and Android
- [ ] All components render correctly with props
- [ ] Button component supports primary and ghost variants
- [ ] Polaroid component displays photos correctly
- [ ] Modal component handles show/hide states
- [ ] FAB component positions correctly on screen
- [ ] Spacing constants applied consistently
- [ ] Animation constants respect reduced motion preference
- [ ] All interactive elements meet 44pt touch target minimum
- [ ] Components work with TypeScript strict mode
