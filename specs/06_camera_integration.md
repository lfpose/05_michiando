# Spec 06: Camera Integration - Photo Capture Flow

## Overview
Full-screen camera interface for capturing cat photos with immediate preview and keep/retake decision.

## Requirements

### Camera Screen Layout
- **Full-Screen Preview**: Camera preview fills entire screen
- **Minimal UI**: Only essential controls visible over camera
- **Portrait Lock**: Camera locked to portrait orientation
- **Safe Areas**: Respect device safe areas for control placement

### Camera Controls
- **Shutter Button**: Large circular button at bottom center (80px diameter)
- **Back Button**: Top-left corner with minimal design (24px icon)
- **Flash Toggle**: Top-right corner cycling through auto/on/off modes
- **Focus Indicator**: Visual feedback when user taps to focus

### Photo Capture Process
- **Tap Shutter**: Capture photo at 0.8 quality (balance of size/quality)
- **Screen Flash**: Brief white screen flash (80ms) for visual feedback
- **Processing**: Show loading indicator while processing
- **Preview**: Immediately show captured photo in overlay

### Capture Preview Overlay
- **Background**: Captured photo displayed full-screen
- **Actions**: Two buttons at bottom - "Keep" (primary) and "Retake" (secondary)
- **Button Styling**: Keep uses primary button style, Retake uses ghost style
- **Overlay**: Dark semi-transparent overlay behind buttons for readability

### Camera Permissions
- **Permission Request**: Request camera permission on first use
- **Denied State**: Show friendly message explaining need for camera access
- **Settings Link**: Provide way to open device settings if permission denied
- **Graceful Degradation**: Handle permission denied without crashing

### Focus and Flash
- **Tap to Focus**: Allow user to tap anywhere on preview to focus camera
- **Focus Animation**: Brief focus square indicator at tap location
- **Flash Modes**: Auto, On, Off with clear visual indication of current mode
- **Flash Icon**: Updates to reflect current setting

### Error Handling
- **Camera Unavailable**: Show message if camera hardware not available
- **Capture Failed**: Error message with retry option
- **Low Storage**: Warning before capture if device storage low
- **Performance Issues**: Graceful degradation on slower devices

### Performance Requirements
- **Camera Open**: Launch camera preview in under 500ms (warm start)
- **Capture Speed**: From shutter tap to preview in under 400ms
- **Memory Usage**: Keep under 50MB during camera operation
- **Preview Quality**: Smooth 30fps preview on target devices
- **Battery**: Minimize battery drain during camera use

### Integration Points
- **Keep Action**: Pass photo URI to storage service and open naming modal
- **Retake Action**: Return to camera preview, discard captured photo
- **Back Action**: Close camera and return to Room screen
- **Storage Integration**: Seamless handoff to photo storage system

## vNext Features
- Front/back camera toggle
- Photo filters or adjustments
- Burst mode capture
- Timer/self-timer functionality
- Advanced camera settings

## MVP Acceptance Criteria
- [ ] Camera screen opens with live preview
- [ ] Shutter button captures photo reliably
- [ ] Screen flashes white briefly on capture (80ms)
- [ ] Preview overlay shows captured photo correctly
- [ ] Keep button proceeds to naming flow
- [ ] Retake button returns to camera preview
- [ ] Back button exits to Room screen
- [ ] Flash toggle cycles through auto/on/off modes
- [ ] Tap-to-focus works on preview area
- [ ] Permission denied shows helpful error message
- [ ] Camera performance meets specified benchmarks
- [ ] All controls are accessible via screen reader
