# Spec 01: Project Setup and Configuration

## Overview
Initialize MichiAndo Expo project with minimal dependencies for MVP photo capture and local storage.

## Requirements

### Expo Project Setup
- Create new Expo project using TypeScript template
- Configure for iOS and Android platforms only
- Portrait orientation lock
- No tablet support in MVP

### Required Dependencies
- **expo-camera**: Photo capture functionality
- **expo-file-system**: Local file storage
- **expo-image-manipulator**: Image resizing and thumbnails
- **@react-native-async-storage/async-storage**: Metadata storage
- **expo-router**: File-based routing (built into Expo)
- **expo-sharing**: Native share functionality
- **react-native-safe-area-context**: Safe area handling
- **react-native-screens**: Navigation performance

### App Configuration
- App name: "MichiAndo"
- Bundle identifiers: com.michiando.app
- Permissions: Camera access only
- Icon and splash screen placeholders
- Portrait orientation enforced
- No background modes or special capabilities

### Folder Structure
- **app/**: expo-router file-based routing directory
- **app/(tabs)/**: Tab-based routes (Room, Camera, Detail)
- **app/+not-found.tsx**: 404 fallback page
- **components/**: Reusable UI and room components
- **services/**: Business logic (storage.ts)
- **types/**: Core interfaces
- **constants/**: colors.ts, layout.ts

### Development Setup
- TypeScript strict mode enabled
- ESLint with Expo rules
- Prettier for code formatting
- Development and production build configurations

## MVP Acceptance Criteria
- [ ] Expo project initializes without errors
- [ ] All required dependencies install successfully  
- [ ] TypeScript compilation passes without warnings
- [ ] App launches on iOS and Android simulators
- [ ] Camera permission is requested correctly
- [ ] Folder structure matches specification
- [ ] ESLint and TypeScript strict mode configured
- [ ] App.json contains all required platform settings
- [ ] Build process works for development and production
- [ ] No unused dependencies in package.json
- [ ] Project structure supports MVP features only
- [ ] Hot reload works in development mode
