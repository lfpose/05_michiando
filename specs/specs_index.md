# MichiAndo - MVP Specs Index

## Mission Statement
Convert real-life cat encounters into a saved polaroid in one tap.

## MVP Scope
- **Room**: Home screen displaying cat photos as polaroids on a wall
- **Camera**: Full-screen capture with keep/retake preview
- **Naming**: Quick name input or skip to "Unnamed Cat"
- **Storage**: Local photos with thumbnails and metadata
- **Detail**: View photo with rename, share, delete actions
- **Share**: Native share sheet for individual photos

## Technical Foundation
- **Framework**: Expo managed workflow
- **Platforms**: iOS + Android + Web
- **Storage**: Local only (FileSystem + AsyncStorage)
- **Navigation**: expo-router file-based routing
- **Design**: Lo-fi, black/white/neutral aesthetic

## Core User Flow
1. Open app → Room with existing photos (or empty state)
2. Tap camera button → Camera screen
3. Take photo → Keep/Retake preview
4. Keep → Naming modal (or skip to "Unnamed Cat")
5. Save → Return to Room with new polaroid visible
6. Tap photo → Detail view with share/rename/delete options

## Success Metrics
- App opens to Room successfully
- Complete save flow works (capture → name → save → view)
- Zero crashes in core user flows
- First-time user can save a photo intuitively
- Screen reader accessibility on all interactive elements

## Spec Files Overview

### 01. Foundation Layer
- **01_project_setup.md**: Expo project initialization and configuration
- **02_design_system.md**: Colors, typography, and component foundations

### 02. Core Services  
- **03_photo_storage.md**: Local storage and file management (foundational)
- **04_navigation.md**: App navigation system (needed for all screens)

### 03. User Interface
- **05_room_interface.md**: Main collection view with room metaphor
- **06_camera_integration.md**: Photo capture functionality
- **07_photo_management.md**: Naming, editing, and organization

### 04. Experience & Polish
- **08_micro_interactions.md**: Animations and sound effects
- **09_sharing_system.md**: Photo export and sharing functionality
- **10_app_branding.md**: Icons, splash screens, and branding
- **11_testing_validation.md**: Testing strategy and user validation

## Implementation Order (Dependencies)
1. **Foundation** (01-02): Project setup → Design system
2. **Core Services** (03-04): Photo storage → Navigation system  
3. **UI Screens** (05-07): Room interface → Camera → Photo management
4. **Polish & Release** (08-11): Animations → Sharing → Branding → Testing

**Key Dependencies:**
- Camera (06) needs Storage (03) and Navigation (04)
- Room interface (05) needs Storage (03) and Navigation (04)
- Photo management (07) needs Storage (03), Navigation (04), and Camera (06)
- All polish features (08-10) need core functionality complete

## MVP Acceptance Criteria
- [ ] User can open app and see empty room
- [ ] User can tap camera button and capture photo
- [ ] User can name photo or skip to default name
- [ ] Photo appears as polaroid in room immediately
- [ ] User can tap photo to view detail screen
- [ ] User can share, rename, or delete from detail
- [ ] App persists photos between sessions
- [ ] All flows work offline without network
- [ ] Interface is accessible via screen reader
- [ ] Performance meets specified benchmarks
- [ ] App runs on iOS 13+ and Android API 21+
- [ ] No crashes in core capture/view/manage flows
