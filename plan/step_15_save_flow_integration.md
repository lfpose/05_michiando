# Step 15: Save Flow Integration

## Objective
Connect the complete photo capture-to-save flow from camera through naming modal to final storage, ensuring seamless user experience and data integrity.

## What to Achieve
- Integrate camera capture with naming modal flow
- Connect naming modal with photo storage service
- Implement complete save pipeline with error recovery
- Add loading states and user feedback throughout flow
- Handle flow interruptions and edge cases

## Approach
1. **Flow Coordination**: Connect camera → preview → naming → storage pipeline
2. **State Management**: Manage photo URI state across navigation
3. **Error Integration**: Unified error handling across entire flow
4. **User Feedback**: Loading states and success/failure notifications
5. **Flow Recovery**: Handle interruptions and allow retries

## Expected Outputs
- Complete end-to-end flow from capture to saved photo
- Seamless navigation between camera, naming, and room screens
- Integrated error handling with recovery options
- User feedback throughout the save process
- Photo appears in Room immediately after successful save
- Robust handling of flow interruptions

## Dependencies
- Step 13: Photo capture (capture and preview functionality)
- Step 11: Naming modal (naming functionality)
- Step 14: Image processing (processing pipeline)
- Step 06: Photo storage service (save operations)

## Verification Criteria
- [ ] Complete flow: Camera → Capture → Keep → Name → Save → Room works
- [ ] Photo URI passes correctly between screens
- [ ] Loading states show during image processing and save
- [ ] Success feedback shows when photo is saved
- [ ] Error handling works at each step with retry options
- [ ] Flow handles interruptions (app backgrounding, phone calls)
- [ ] Saved photo appears immediately in Room screen
- [ ] Navigation state is properly managed throughout flow
- [ ] Memory is cleaned up after successful or failed saves
- [ ] User can cancel/retry at appropriate points in flow

## Technical Notes
- Pass photo URI through navigation parameters securely
- Implement proper loading states for async operations
- Handle navigation stack properly for modal flows
- Clean up temporary files on completion or cancellation
- Maintain flow state through app lifecycle events

## Key Integration Points

### Camera to Naming Flow
- **Keep Action**: Pass captured photo URI to naming modal
- **Navigation**: Open naming modal with photo URI parameter
- **State Preservation**: Maintain camera state in case of retry
- **URI Validation**: Ensure photo URI is valid before proceeding
- **Error Handling**: Handle navigation failures gracefully

### Naming to Storage Flow
- **Save Trigger**: Connect naming save action to storage service
- **Parameter Passing**: Pass both photo URI and entered name
- **Processing Integration**: Include image processing in save pipeline
- **Loading Management**: Show loading state during entire save process
- **Success Handling**: Navigate back to Room after successful save

### Storage to Room Flow
- **Collection Update**: Refresh Room screen photo collection
- **New Photo Display**: Ensure new photo appears immediately
- **Navigation Clean**: Properly close modal stack and return to Room
- **State Synchronization**: Update Room state with new photo
- **Visual Feedback**: Highlight or animate new photo in Room

### Error Flow Integration
- **Error Propagation**: Pass errors between flow components
- **Recovery Options**: Provide retry at appropriate flow points
- **User Feedback**: Clear error messages at each step
- **Flow Reset**: Allow user to restart flow from error states
- **Cleanup**: Ensure proper cleanup on errors

## Flow State Management
```
SaveFlowState {
  photoURI: string | null;
  currentStep: 'capture' | 'preview' | 'naming' | 'processing' | 'complete';
  loading: boolean;
  error: string | null;
  retryCount: number;
}
```

### Flow Steps Integration
1. **Camera Capture**: Take photo, show preview with Keep/Retake
2. **Preview Decision**: Keep → pass URI to naming, Retake → return to camera
3. **Naming Modal**: Enter name, Save/Skip → trigger storage process
4. **Processing Phase**: Show loading, process image and save
5. **Completion**: Close modals, return to Room with new photo

### Loading State Management
- **Capture Loading**: Brief loading during photo capture
- **Processing Loading**: Extended loading during image processing
- **Save Loading**: Loading during metadata save and cleanup
- **Navigation Loading**: Brief states during screen transitions
- **Progress Indication**: Where possible, show progress of operations

### Error Recovery Points
- **Capture Failed**: Retry capture or return to camera
- **Processing Failed**: Retry processing or save without thumbnail
- **Save Failed**: Retry save operation with existing processed images
- **Navigation Failed**: Reset flow and return to last stable state

## User Experience Flow
```
User Journey:
1. Tap FAB → Camera opens
2. Adjust settings → Take photo
3. Review preview → Keep photo
4. Naming modal → Enter name or skip
5. Save processing → Loading feedback
6. Success → Return to Room with new photo visible
```

### Success Feedback
- **Visual Confirmation**: New photo appears in Room immediately
- **Optional Animation**: Brief highlight of new photo (future step)
- **State Update**: Room collection refreshes automatically
- **Navigation**: Modal stack closes cleanly

### Error Feedback
- **Clear Messages**: Specific error descriptions for each failure type
- **Recovery Actions**: Retry buttons where appropriate
- **Alternative Flows**: Skip thumbnail generation if fails
- **User Control**: Allow cancellation at appropriate points

## Performance Integration
- **Async Operations**: All processing happens asynchronously
- **UI Responsiveness**: UI remains responsive during processing
- **Memory Management**: Clean up intermediate files and state
- **Background Handling**: Graceful handling of app backgrounding
- **Progress Tracking**: Show processing progress where possible

## Data Flow Validation
- **URI Integrity**: Validate photo URI at each handoff point
- **Parameter Validation**: Ensure navigation parameters are correct
- **State Consistency**: Maintain consistent state across flow
- **Cleanup Verification**: Confirm temporary files are cleaned up
- **Final Validation**: Verify photo appears correctly in Room

## Edge Case Handling
- **Flow Interruption**: Handle app backgrounding during save
- **Storage Full**: Handle insufficient storage gracefully
- **Low Memory**: Manage memory issues during processing
- **Network Issues**: Handle any network-dependent operations
- **Concurrent Operations**: Handle multiple save operations

## Handoff to Next Step
- Complete save flow is functional end-to-end
- Error handling and recovery is robust
- User feedback is clear and helpful
- Performance meets requirements throughout flow
- Ready for polaroid component implementation
