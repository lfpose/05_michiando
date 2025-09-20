# Step 09: Camera Screen Shell and Permissions

## Objective
Create the foundational Camera screen with permission handling, basic layout, and placeholder controls before implementing actual camera functionality.

## What to Achieve
- Build CameraScreen component with full-screen layout
- Implement camera permission request and handling
- Create permission denied state with helpful messaging
- Add basic UI shell with control positioning
- Set up navigation integration for modal presentation

## Approach
1. **Screen Structure**: Create full-screen camera layout with safe areas
2. **Permission Flow**: Implement camera permission request on screen load
3. **Permission States**: Handle granted, denied, and pending permission states
4. **UI Shell**: Position placeholders for camera controls (shutter, back, flash)
5. **Error Handling**: Graceful handling of camera unavailable scenarios

## Expected Outputs
- Complete CameraScreen component with modal presentation
- Camera permission request flow on first access
- Permission denied state with clear messaging and settings link
- Basic UI shell with positioned control placeholders
- Navigation integration for back button and modal dismissal
- Error handling for camera hardware unavailable

## Dependencies
- Step 02: Navigation (modal presentation setup)
- Step 04: UI components (Button components for controls)
- Step 01: Project setup (expo-camera dependency)

## Testing Strategy (For This Step)
**Test Command**: `npm test` (camera screen component tests with mocked camera)
**Web Test**: `npm run web` → verify camera screen layout and permissions flow
**Test Focus**: Permission handling, UI layout, error states, modal presentation

## Mock Strategy for Camera
```javascript
// Mock expo-camera for testing
jest.mock('expo-camera', () => ({
  Camera: {
    requestCameraPermissionsAsync: jest.fn(() => 
      Promise.resolve({ status: 'granted' })
    ),
    getCameraPermissionsAsync: jest.fn(() => 
      Promise.resolve({ status: 'granted' })
    ),
  },
}));
```

## Key Tests to Implement
1. **Permission Flow**: Test camera permission request and handling
2. **UI Layout**: Test control positioning and modal presentation
3. **Error States**: Test permission denied and camera unavailable states
4. **Navigation**: Test modal dismissal and back navigation
5. **Accessibility**: Test screen reader support and labels

## Verification Criteria
- [ ] `npm test` passes all camera screen tests
- [ ] `npm run web` shows camera screen layout (with permission placeholders)
- [ ] Permission request flow works with mocked camera permissions
- [ ] Permission granted state shows camera preview placeholder
- [ ] Permission denied shows helpful message with settings guidance
- [ ] Back button properly positioned and navigates to Room (mocked)
- [ ] Camera controls (shutter, flash toggle) are positioned correctly
- [ ] Screen handles device safe areas properly
- [ ] Modal can be dismissed through back navigation
- [ ] Error handling works when camera hardware unavailable (simulated)
- [ ] Loading state shows while permission is being requested
- [ ] All controls have proper accessibility labels

## Technical Notes
- Use expo-camera for permission requests
- Full-screen modal should hide navigation header
- Handle both initial permission and permission change scenarios
- Consider simulator environment (no camera available)
- Implement proper async permission handling

## Key Components to Implement

### CameraScreen Component
- Full-screen modal layout with safe area handling
- Permission state management and request flow
- Integration with expo-camera permission APIs
- Navigation props for modal dismissal

### Permission States UI
- **Loading**: While permission request is pending
- **Granted**: Camera preview area (placeholder for now)
- **Denied**: Friendly error message with settings guidance
- **Unavailable**: Camera hardware not available message

### Control Layout Shell
- **Back Button**: Top-left corner (24px icon, proper safe area)
- **Flash Toggle**: Top-right corner (cycles auto/on/off)
- **Shutter Button**: Bottom center (80px diameter placeholder)
- **Control Overlay**: Semi-transparent overlay for button visibility

### Permission Error Handling
- Clear explanation of why camera access is needed
- Button to open device settings for permission change
- Graceful fallback when permissions permanently denied
- Retry mechanism when permission status changes

## Screen Layout Structure
```
CameraScreen (Full-screen Modal)
├── Status Bar (hidden or light content)
├── Camera Controls Overlay
│   ├── Back Button (top-left)
│   └── Flash Toggle (top-right)
├── Camera Preview Area (placeholder)
│   ├── Permission Loading State
│   ├── Permission Denied State
│   └── Camera Unavailable State
└── Bottom Controls
    └── Shutter Button (center)
```

## Permission Flow
1. **Screen Mount**: Check current camera permissions
2. **Request If Needed**: Ask for permissions if not granted
3. **Handle Response**: Show appropriate UI based on permission status
4. **Settings Integration**: Provide way to open settings if denied
5. **Retry Support**: Re-check permissions when screen regains focus

## Error States to Handle
- Camera permission denied by user
- Camera permission request failed
- Camera hardware not available (simulator)
- Camera already in use by another app
- Device doesn't have camera capability

## Handoff to Next Step
- Camera screen displays correctly as modal
- Permission handling works reliably
- All control positions are established
- Error states provide clear user guidance
- Ready for camera preview implementation
