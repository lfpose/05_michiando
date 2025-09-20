# Step 13: Photo Capture and Preview Functionality

## Objective
Implement photo capture functionality with immediate preview overlay, including keep/retake decision flow and visual feedback.

## What to Achieve
- Add photo capture functionality to shutter button
- Create capture preview overlay with photo display
- Implement keep/retake action buttons
- Add screen flash effect for capture feedback
- Handle capture errors and retry scenarios

## Approach
1. **Capture Integration**: Connect shutter button to camera.takePictureAsync()
2. **Preview Overlay**: Display captured photo with action buttons
3. **Action Handling**: Keep proceeds to naming, Retake returns to camera
4. **Visual Feedback**: Screen flash animation on capture
5. **Error Management**: Handle capture failures with retry option

## Expected Outputs
- Functional photo capture when shutter button is pressed
- Preview overlay showing captured photo immediately
- Keep button that proceeds to naming modal
- Retake button that returns to camera preview
- Screen flash effect (80ms white screen) on capture
- Error handling for capture failures

## Dependencies
- Step 12: Camera preview (camera controls and preview needed)
- Step 11: Naming modal (Keep action integration)
- Step 04: UI components (button components for actions)

## Verification Criteria
- [ ] Shutter button triggers photo capture
- [ ] Screen flashes white briefly (80ms) on capture
- [ ] Preview overlay displays captured photo immediately
- [ ] Keep button navigates to naming modal with photo URI
- [ ] Retake button returns to camera preview and discards photo
- [ ] Capture works with current flash mode setting
- [ ] Photo quality is appropriate (0.8 quality balance)
- [ ] Error handling shows retry option for capture failures
- [ ] Loading indicator shows during capture processing
- [ ] Preview overlay is properly styled and accessible

## Technical Notes
- Use camera.takePictureAsync() with 0.8 quality setting
- Implement screen flash with animated white overlay
- Preview overlay should cover full screen with captured image
- Handle temporary photo URIs properly
- Consider memory usage with high-resolution captures

## Key Features to Implement

### Photo Capture Process
- **Shutter Press**: Trigger camera.takePictureAsync() on button press
- **Quality Settings**: 0.8 JPEG quality for size/quality balance
- **Flash Integration**: Use current flash mode for capture
- **URI Handling**: Manage temporary photo URI from capture
- **Memory Management**: Efficient handling of captured image

### Screen Flash Effect
- **Flash Animation**: White screen overlay for 80ms duration
- **Timing**: Synchronized with camera shutter operation
- **Full Screen**: Cover entire screen area with white overlay
- **Non-blocking**: Don't interfere with capture process
- **Platform Consistency**: Work on both iOS and Android

### Preview Overlay Implementation
- **Full-screen Display**: Show captured photo at full screen size
- **Image Aspect**: Maintain captured photo aspect ratio
- **Action Buttons**: Keep and Retake buttons at bottom
- **Button Styling**: Keep (primary), Retake (secondary/ghost)
- **Background**: Semi-transparent overlay behind buttons

### Action Button Functionality
- **Keep Button**: 
  - Primary styling (black background, white text)
  - Navigates to naming modal with photo URI
  - Closes preview overlay
  - Passes photo URI to naming flow

- **Retake Button**:
  - Secondary/ghost styling
  - Discards captured photo
  - Returns to camera preview
  - Clears preview overlay state

### Capture Error Handling
- **Capture Failed**: Show error message with retry option
- **Storage Issues**: Handle insufficient storage space
- **Camera Errors**: Manage camera hardware issues
- **Memory Issues**: Handle low memory during capture
- **User Feedback**: Clear error messages with retry actions

## Screen State Flow
1. **Camera Preview**: User sees live camera preview
2. **Shutter Press**: User taps shutter button
3. **Flash Effect**: Screen flashes white briefly (80ms)
4. **Capture Processing**: Loading indicator during capture
5. **Preview Overlay**: Captured photo displayed with actions
6. **User Decision**: Keep (→ naming) or Retake (→ camera)

## Preview Overlay Layout
```
Preview Overlay (Full-screen)
├── Captured Photo (full-screen background)
├── Semi-transparent Overlay
└── Action Button Row (bottom)
    ├── Keep Button (primary)
    └── Retake Button (secondary)
```

### Screen Flash Implementation
- White overlay with 1.0 opacity
- Fade in: 40ms, Fade out: 40ms (total 80ms)
- Positioned over entire screen area
- Non-interactive (pointerEvents: none)
- Synchronized with capture timing

### Photo Capture Configuration
- **Quality**: 0.8 (balance of file size and image quality)
- **Format**: JPEG for compatibility and size
- **Base64**: false (use file URI only)
- **Skip Processing**: false (allow Expo processing)

## Performance Considerations
- **Capture Speed**: Target under 400ms from button press to preview
- **Memory Usage**: Efficient image handling to prevent memory issues
- **UI Responsiveness**: Keep UI responsive during capture
- **Preview Loading**: Fast preview display of captured image
- **Cleanup**: Proper cleanup of temporary files

## Error Scenarios to Handle
- Camera capture fails (hardware issue)
- Insufficient storage space for photo
- Memory issues with high-resolution capture
- Camera becomes unavailable during capture
- Photo processing fails after capture

## Handoff to Next Step
- Photo capture works reliably on target devices
- Preview overlay provides clear keep/retake decision
- Integration with naming modal is functional
- Error handling covers common failure scenarios
- Ready for image processing and thumbnail generation
