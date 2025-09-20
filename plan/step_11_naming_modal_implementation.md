# Step 11: Naming Modal Implementation

## Objective
Complete the naming modal functionality with photo preview, text input handling, validation, and integration with the photo save flow.

## What to Achieve
- Implement complete naming modal with photo preview background
- Add text input with validation and character limits
- Create save and skip functionality with proper data handling
- Integrate with photo capture flow and storage service
- Handle keyboard interactions and accessibility

## Approach
1. **Modal Functionality**: Complete modal with backdrop, dismissal, and keyboard handling
2. **Input Validation**: Implement text validation, trimming, and character limits
3. **Photo Integration**: Display captured photo as modal background
4. **Save Flow**: Connect naming to photo storage service
5. **User Experience**: Auto-focus, placeholder text, and clear actions

## Expected Outputs
- Fully functional naming modal with photo preview
- Text input with 30-character limit and validation
- Save button that stores photo with entered name
- Skip button that uses "Unnamed Cat" default
- Proper keyboard handling and dismissal
- Integration with camera capture flow

## Dependencies
- Step 10: Detail screen foundation (modal component base)
- Step 06: Photo storage service (for saving named photos)
- Step 04: UI components (input, buttons)

## Verification Criteria
- [ ] Modal displays with captured photo as background
- [ ] Text input auto-focuses when modal opens
- [ ] Character limit (30) is enforced with visual feedback
- [ ] Save button saves photo with entered name
- [ ] Skip button saves photo as "Unnamed Cat"
- [ ] Input validation trims whitespace properly
- [ ] Empty input defaults to "Unnamed Cat" on save
- [ ] Modal dismisses after successful save
- [ ] Keyboard dismisses when modal closes
- [ ] Screen reader can navigate input and buttons

## Technical Notes
- Modal should use captured photo URI as background image
- Implement TextInput with proper keyboard type and auto-focus
- Handle both controlled input state and validation
- Integrate with PhotoStorageService.savePhoto() method
- Provide visual feedback for character count

## Key Features to Implement

### Modal Layout and Display
- **Background Image**: Captured photo displayed full-screen
- **Overlay**: Semi-transparent dark overlay for input visibility
- **Input Container**: Centered container with input and buttons
- **Safe Areas**: Respect device safe areas for input positioning

### Text Input Functionality
- **Auto-Focus**: Input field automatically focused on modal open
- **Placeholder**: "What's this cat's name?" placeholder text
- **Character Limit**: Maximum 30 characters with visual indicator
- **Validation**: Trim whitespace, handle empty input
- **Keyboard Type**: Default keyboard with proper return key

### Action Buttons
- **Save Button**: Primary styling, saves with entered name
- **Skip Button**: Secondary styling, saves with default name
- **Button State**: Disable during save operation
- **Loading State**: Show loading indicator during save

### Input Validation Logic
- Trim leading/trailing whitespace from input
- If empty after trim, use "Unnamed Cat" as default
- Character count display (e.g., "15/30")
- Visual feedback when approaching character limit
- Handle special characters and emojis appropriately

### Save Flow Integration
- **Save with Name**: Call PhotoStorageService.savePhoto(uri, trimmedName)
- **Save with Default**: Call PhotoStorageService.savePhoto(uri, "Unnamed Cat")
- **Success Handling**: Close modal and navigate back to Room
- **Error Handling**: Show error message, keep modal open
- **Loading State**: Disable buttons and show progress during save

## User Experience Flow
1. **Modal Opens**: After camera "Keep" action with photo URI
2. **Input Focus**: Text input automatically focused
3. **User Input**: User types cat name (or leaves empty)
4. **Save Action**: User taps Save or Skip
5. **Validation**: Input is validated and trimmed
6. **Storage**: Photo saved with final name
7. **Navigation**: Modal closes, return to Room with new photo

## Error Handling
- Handle save failures with retry option
- Manage storage permission errors
- Handle invalid photo URIs
- Provide clear error messages to user
- Maintain modal state on recoverable errors

## Accessibility Features
- **Screen Reader**: Proper labels for input and buttons
- **Focus Management**: Logical tab order through modal
- **Keyboard Navigation**: Enter key triggers save action
- **Voice Input**: Support voice-to-text input
- **High Contrast**: Ensure input visibility in high contrast mode

## State Management
- **Photo URI**: Captured photo URI for background display
- **Input Text**: Current text input value
- **Character Count**: Current character count for validation
- **Saving State**: Boolean for save operation in progress
- **Error State**: Error message for display

## Handoff to Next Step
- Naming modal is fully functional
- Photo save flow works end-to-end
- Input validation handles all edge cases
- Integration with storage service is complete
- Ready for camera preview implementation
