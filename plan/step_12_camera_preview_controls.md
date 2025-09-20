# Step 12: Camera Preview and Basic Controls

## Objective
Implement the live camera preview with basic controls including shutter button, flash toggle, and tap-to-focus functionality.

## What to Achieve
- Add live camera preview using expo-camera
- Implement shutter button with proper styling and feedback
- Create flash toggle with visual state indication
- Add tap-to-focus functionality with visual feedback
- Handle camera initialization and error states

## Approach
1. **Camera Preview**: Integrate expo-camera with full-screen preview
2. **Shutter Control**: Large, prominent shutter button with press feedback
3. **Flash Toggle**: Cycle through auto/on/off flash modes
4. **Focus Control**: Tap-to-focus with visual indicator
5. **Error Handling**: Manage camera initialization failures

## Expected Outputs
- Live camera preview displaying on screen
- Functional shutter button (80px diameter, bottom center)
- Flash toggle button cycling through modes with visual feedback
- Tap-to-focus working with brief focus indicator
- Proper error handling for camera failures
- Performance optimization for smooth preview

## Dependencies
- Step 09: Camera screen shell (permission handling and layout)
- Step 04: UI components (button styling)
- Step 01: Project setup (expo-camera dependency)

## Testing Strategy (For This Step)
**Test Command**: `npm test` (camera component tests with comprehensive mocking)
**Web Test**: `npm run web` → verify camera UI controls and interactions (mocked camera)
**Test Focus**: Camera integration, control interactions, focus functionality, error handling

## Mock Strategy for Camera Operations
```javascript
// Enhanced camera mocking for this step
jest.mock('expo-camera', () => ({
  Camera: {
    requestCameraPermissionsAsync: () => ({ status: 'granted' }),
    getCameraPermissionsAsync: () => ({ status: 'granted' }),
    Constants: {
      FlashMode: {
        auto: 'auto',
        on: 'on', 
        off: 'off'
      }
    }
  }
}));

// Mock camera ref methods
const mockCameraRef = {
  focusAsync: jest.fn(() => Promise.resolve()),
  takePictureAsync: jest.fn(() => Promise.resolve({ uri: 'mock://photo.jpg' }))
};
```

## Key Tests to Implement
1. **Camera Preview**: Test camera component renders with live preview (mocked)
2. **Control Interactions**: Test shutter button, flash toggle, focus functionality
3. **Flash Modes**: Test cycling through auto/on/off flash modes
4. **Touch-to-Focus**: Test tap-to-focus functionality with visual feedback
5. **Error Handling**: Test camera initialization failures and recovery

## Verification Criteria
- [ ] `npm test` passes all camera preview and control tests
- [ ] `npm run web` shows camera interface with properly positioned controls
- [ ] Camera preview displays mock live feed from device camera
- [ ] Shutter button is properly styled (80px diameter, bottom center)
- [ ] Flash toggle cycles through auto/on/off with visual indication
- [ ] Tap-to-focus shows focus indicator at tap location (mocked)
- [ ] Camera initializes without errors with mocked camera service
- [ ] Error handling works gracefully when camera unavailable (simulated)
- [ ] Preview maintains proper aspect ratio on all screen sizes
- [ ] Controls are accessible with proper screen reader labels
- [ ] Performance is smooth with mocked 30fps preview
- [ ] Back button exits camera cleanly to previous screen

## Technical Notes
- Use expo-camera Camera component for preview
- Implement proper camera ref for control access
- Handle different camera ratios and screen sizes
- Focus indicator should appear briefly (1 second) at tap location
- Flash mode should persist during camera session

## Key Components to Implement

### Camera Preview Integration
- **Camera Component**: expo-camera Camera with full-screen layout
- **Camera Ref**: useRef for accessing camera methods
- **Aspect Ratio**: Proper aspect ratio handling for all devices
- **Preview Quality**: Balance quality and performance for preview

### Shutter Button Implementation
- **Button Styling**: 80px diameter, white background, camera icon
- **Position**: Bottom center with safe area consideration
- **Press Feedback**: Scale animation on press (0.95 scale)
- **Accessibility**: "Take photo" screen reader label
- **Loading State**: Disable during capture processing

### Flash Control Implementation
- **Toggle Button**: Top-right corner with flash mode icon
- **State Management**: Cycle through auto/on/off flash modes
- **Visual Feedback**: Different icons for each flash state
- **State Persistence**: Remember flash preference during session
- **Default State**: Start with "auto" flash mode

### Tap-to-Focus Implementation
- **Touch Handling**: Detect taps on camera preview area
- **Focus API**: Use camera.focusAsync() at tap coordinates
- **Visual Indicator**: Brief focus square/circle at tap location
- **Animation**: Fade in/out focus indicator (300ms duration)
- **Coordinate Mapping**: Convert screen coordinates to camera coordinates

### Error State Handling
- **Camera Initialization**: Handle camera startup failures
- **Focus Errors**: Graceful handling if focus fails
- **Flash Errors**: Handle flash unavailable scenarios
- **Performance**: Monitor for dropped frames or lag

## Control Layout
```
CameraScreen with Live Preview
├── Camera Preview (full-screen)
├── Control Overlay (top)
│   ├── Back Button (top-left)
│   └── Flash Toggle (top-right)
├── Focus Indicator (at tap location)
└── Bottom Controls
    └── Shutter Button (center, 80px)
```

### Flash Mode States
- **Auto**: Lightning bolt with "A" indicator
- **On**: Solid lightning bolt icon
- **Off**: Lightning bolt with slash through it

### Focus Indicator Design
- Brief white square or circle (1 second duration)
- Positioned at user's tap coordinates
- Subtle animation (scale in/out)
- Non-blocking (doesn't interfere with other controls)

## Camera Configuration
- **Type**: Back camera (rear-facing)
- **Flash Mode**: Controlled by flash toggle
- **Focus**: Auto-focus with manual tap-to-focus
- **Preview**: Full-screen with proper aspect ratio
- **Quality**: Balanced for preview performance

## Performance Requirements
- **Preview Frame Rate**: Maintain 30fps preview
- **Touch Response**: Focus responds within 200ms of tap
- **Button Response**: Shutter button responds immediately to press
- **Memory Usage**: Monitor camera memory usage
- **Battery**: Optimize for reasonable battery consumption

## Error Scenarios to Handle
- Camera fails to initialize
- Focus operation fails
- Flash mode change fails
- Camera hardware becomes unavailable
- Permission revoked while camera is active

## Handoff to Next Step
- Camera preview is fully functional
- All basic controls work reliably
- Error handling covers common scenarios
- Performance meets requirements
- Ready for photo capture implementation
