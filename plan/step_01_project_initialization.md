# Step 01: Project Initialization and Testing Setup

## Objective
Initialize the MichiAndo Expo project with expo-router and establish a robust testing foundation that works without emulators.

## What to Achieve
- Verify Expo project with expo-router is properly configured
- Install any missing dependencies for MVP functionality
- Configure app.json for iOS, Android, and web platforms
- Set up comprehensive testing framework (Jest + Testing Library)
- Establish testing workflow that agents can run consistently

## Approach
1. **Verify Project**: Check existing expo-router setup in michiando directory
2. **Install Dependencies**: Add any missing packages for camera, storage, sharing
3. **Configure Platforms**: Ensure app.json supports iOS, Android, and Web
4. **Testing Framework**: Verify Jest and Testing Library are working
5. **Testing Scripts**: Ensure consistent test commands
6. **Verify Setup**: Run tests and web version to confirm everything works

## Expected Outputs
- Working Expo project with expo-router that launches on web
- Complete testing framework with example tests passing
- All MVP dependencies installed and configured
- TypeScript compilation working without errors
- Web version accessible for easy testing throughout development

## Testing Strategy (For This Step)
**Test Command**: `npm test` (Jest with expo preset)
**Web Test**: `npm run web` → verify localhost:8081 loads with expo-router
**Test Files**: Basic smoke tests for app initialization

## Dependencies
- None (foundation step, existing project verification)

## Required Dependencies for MVP
- **expo-camera**: Photo capture functionality
- **expo-file-system**: Local file storage
- **expo-image-manipulator**: Image resizing and thumbnails
- **@react-native-async-storage/async-storage**: Metadata storage
- **expo-router**: File-based routing (should be included)
- **expo-sharing**: Native share functionality

## App Structure with Expo Router
```
app/
├── _layout.tsx         # Root layout with global providers
├── index.tsx           # Room screen (default route)
├── camera.tsx          # Camera modal screen
├── naming.tsx          # Naming modal screen
└── detail/
    └── [id].tsx        # Photo detail with dynamic photo ID

components/
├── ui/                 # Button, Card, Modal components
└── room/              # Polaroid, FAB components

services/
└── storage.ts         # Photo storage service

constants/
├── colors.ts          # Design system colors
└── layout.ts          # Layout constants

types/
└── index.ts           # TypeScript interfaces
```

## App Configuration
- App name: "MichiAndo"
- Bundle identifiers: com.michiando.app
- Permissions: Camera access only
- Orientation: Portrait lock for mobile, flexible for web
- Platforms: iOS, Android, Web enabled
- expo-router integration configured

## Testing Configuration
- **Jest**: Configured with jest-expo preset
- **Testing Library**: React Native Testing Library for component testing
- **Web Testing**: Expo web build for browser testing
- **Test Scripts**: npm test, npm run web consistently available

## Verification Criteria
- [ ] `npm test` runs and passes existing tests
- [ ] `npm run web` opens web version with expo-router navigation
- [ ] All MVP dependencies are installed or available
- [ ] TypeScript compilation passes without warnings
- [ ] App.json contains proper configuration for all platforms
- [ ] expo-router file structure is properly set up
- [ ] Testing framework works with expo-router
- [ ] Web version displays app content correctly
- [ ] Camera permission is declared in app.json
- [ ] Project uses latest compatible Expo SDK version
- [ ] File-based routing works in web version
- [ ] Development workflow is established and documented

## Technical Notes
- expo-router uses file-based routing (no manual route configuration)
- Web platform already enabled for easy agent testing
- Portrait orientation enforced for mobile platforms
- All tests must be runnable headlessly
- TypeScript strict mode should be enabled

## Handoff to Next Step
- Project is properly configured with expo-router
- All MVP dependencies are available
- Testing framework is established and working
- Agents can run consistent test commands
- Ready for expo-router navigation implementation
