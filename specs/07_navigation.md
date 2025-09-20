# Spec 07: Navigation - Expo Router File-Based Routing

## Overview
Implement navigation using expo-router's file-based routing system for simple, declarative navigation between screens and modals.

## Requirements

### File-Based Routing Structure
- **app/index.tsx**: Room screen (default route)
- **app/camera.tsx**: Camera screen (modal presentation)
- **app/naming.tsx**: Naming modal screen
- **app/detail/[id].tsx**: Photo detail screen with dynamic photo ID
- **app/_layout.tsx**: Root layout with modal configuration

### Navigation Flows

#### Photo Capture Flow
1. **Room** → Link/router.push("/camera") → **Camera** (modal)
2. **Camera** → capture + keep → router.push("/naming?photoUri=...") → **Naming** (modal)
3. **Naming** → save/skip → router.replace("/") → **Room** (with new photo)

#### Photo Viewing Flow
1. **Room** → Link/router.push("/detail/[photoId]") → **Detail**
2. **Detail** → router.back() → **Room**
3. **Detail** → share → native share sheet → **Detail**

### Modal Presentation Configuration
- **Camera Screen**: Full-screen modal configured in _layout.tsx
- **Naming Screen**: Sheet modal presentation
- **Detail Screen**: Standard stack navigation
- **Automatic Gestures**: iOS/Android back gestures work automatically

### Route Parameters and Data Passing
- **Dynamic Routes**: /detail/[photoId] for photo identification
- **Search Parameters**: ?photoUri=... for temporary data passing
- **Type Safety**: TypeScript interfaces for all route parameters
- **URL Structure**: Clean, shareable URLs for future deep linking

### Layout Configuration
```
app/_layout.tsx configures:
- Modal presentations for camera and naming routes
- Global providers (theme, error boundaries)
- Screen options and transitions
- Platform-specific behaviors
```

### Deep Linking Support
- **Automatic**: expo-router provides deep linking out of the box
- **URL Structure**: /detail/[photoId] for direct photo access
- **Web Support**: URLs work seamlessly in web version
- **Shareable**: Foundation for future photo sharing via URLs

### Error Handling
- **Invalid Routes**: +not-found.tsx handles 404 errors
- **Invalid Parameters**: Handle missing or invalid photo IDs gracefully
- **Navigation Errors**: Fallback to home route (/)
- **State Recovery**: Navigation state preserved through app lifecycle

### Performance Benefits
- **Code Splitting**: Automatic bundle splitting by route
- **Lazy Loading**: Routes load only when accessed
- **Fast Navigation**: Minimal overhead compared to traditional navigation
- **Bundle Optimization**: Only used routes included in bundles

## vNext Features
- Nested navigation patterns
- Advanced deep linking with parameters
- Custom transition animations
- Navigation middleware and guards

## MVP Acceptance Criteria
- [ ] App opens to Room screen by default (app/index.tsx)
- [ ] Camera screen opens as full-screen modal via Link or router.push
- [ ] Naming screen opens as sheet modal after photo capture
- [ ] Detail screen opens with correct photo ID from dynamic route
- [ ] router.back() and Link navigation work consistently
- [ ] Modal presentations work properly on iOS, Android, and web
- [ ] Dynamic routing works for photo detail URLs (/detail/123)
- [ ] Route parameters are type-safe with TypeScript
- [ ] Deep linking works (can access routes directly via URL)
- [ ] Web version supports all navigation patterns
- [ ] 404 handling works for invalid routes
- [ ] Navigation state persists through app backgrounding
