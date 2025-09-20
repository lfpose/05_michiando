# Spec 04: Navigation - Expo Router File-Based Routing

## Overview
Implement navigation using expo-router's file-based routing system for simple, declarative navigation between screens.

## Requirements

### File-Based Routing Structure
- **app/index.tsx**: Main Room screen (default route)
- **app/camera.tsx**: Camera screen
- **app/detail/[id].tsx**: Photo detail screen with dynamic photo ID
- **app/naming.tsx**: Naming modal screen
- **app/_layout.tsx**: Root layout with global providers

### Navigation Patterns
- **File-based Routes**: Navigation determined by file structure
- **Dynamic Routes**: Photo detail uses [id] parameter for photo identification
- **Modal Presentation**: Camera and naming screens presented as modals
- **Link Navigation**: Use Link component and router.push() for navigation

### Screen Configuration
```
app/
├── _layout.tsx         # Root layout
├── index.tsx           # Room screen (default)
├── camera.tsx          # Camera modal
├── naming.tsx          # Naming modal  
└── detail/
    └── [id].tsx        # Photo detail with dynamic ID
```

### Navigation Implementation
- **Room to Camera**: Link to "/camera" or router.push("/camera")
- **Camera to Naming**: router.push("/naming") with photo URI params
- **Naming to Room**: router.replace("/") after save
- **Room to Detail**: Link to "/detail/[photoId]" or router.push("/detail/123")
- **Detail to Room**: router.back() or Link to "/"

### Modal Presentation
- **Camera Screen**: Configure as modal in _layout.tsx
- **Naming Screen**: Configure as modal presentation
- **Detail Screen**: Standard push navigation
- **Platform Gestures**: Automatic iOS/Android gesture support

### Parameters and Data Passing
- **URL Parameters**: Use dynamic routes for photo IDs
- **Search Parameters**: Use router.setParams() for optional data
- **Global State**: Use React Context for temporary data (photo URIs)
- **Type Safety**: TypeScript interfaces for all route parameters

### Layout Configuration
- **Root Layout**: Configure modal presentations and global providers
- **Screen Options**: Set presentation style, headers, transitions
- **Platform Handling**: Automatic platform-appropriate behaviors
- **Safe Areas**: Built-in safe area handling

### Deep Linking Support
- **Automatic**: expo-router provides deep linking out of the box
- **URL Structure**: /detail/[photoId] for direct photo access
- **Shareable URLs**: Foundation for future photo sharing via URLs
- **Web Support**: Works seamlessly with web version

### Error Handling
- **Invalid Routes**: 404 handling with +not-found.tsx
- **Invalid Parameters**: Handle missing or invalid photo IDs
- **Navigation Errors**: Graceful fallback to home screen
- **State Recovery**: Maintain navigation state through app lifecycle

### Performance Considerations
- **Lazy Loading**: Routes load only when accessed
- **Bundle Splitting**: Automatic code splitting by route
- **Navigation Speed**: Fast navigation with minimal overhead
- **State Preservation**: Efficient state management during navigation

## vNext Features
- Tab-based navigation if app grows
- Nested navigation patterns
- Advanced deep linking
- Navigation analytics
- Custom transition animations

## MVP Acceptance Criteria
- [ ] App opens to Room screen by default (app/index.tsx)
- [ ] Camera screen opens as modal from Room
- [ ] Naming screen opens as modal after photo capture
- [ ] Detail screen opens with correct photo ID parameter
- [ ] Back navigation works consistently across all screens
- [ ] Modal presentations work properly on both iOS and Android
- [ ] Dynamic routing works for photo detail URLs
- [ ] Type-safe navigation with proper TypeScript interfaces
- [ ] Deep linking foundation works (can access /detail/123 directly)
- [ ] Web version supports all navigation patterns
- [ ] Navigation state persists through app backgrounding
- [ ] 404 handling works for invalid routes
