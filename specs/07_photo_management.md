# Spec 07: Photo Management - Naming and Basic Editing

## Overview
Simple photo management focused on naming cats and basic operations: rename and delete.

## Requirements

### Naming Modal Flow
- **Automatic Trigger**: Appears immediately after "Keep" in camera preview
- **Photo Preview**: Show captured photo in background of modal
- **Text Input**: Single text field with placeholder "What's this cat's name?"
- **Character Limit**: Maximum 30 characters for cat names
- **Auto Focus**: Text input automatically focused when modal opens

### Naming Actions
- **Save Button**: Primary button that saves entered name
- **Skip Button**: Secondary button that uses "Unnamed Cat" as default
- **Input Validation**: Trim whitespace, handle empty input gracefully
- **Keyboard Support**: Works with hardware keyboards, voice input

### Photo Detail Screen
- **Full Photo Display**: Original image displayed full-screen
- **Photo Information**: Cat name prominently displayed, date added shown smaller
- **Action Buttons**: Rename, Share, Delete arranged horizontally
- **Navigation**: Back button returns to Room, maintains Room scroll position

### Rename Functionality
- **Edit Mode**: Replace name display with text input when rename tapped
- **Validation**: Same 30-character limit as initial naming
- **Save Changes**: Update both UI and storage immediately
- **Cancel Option**: Allow user to cancel rename without saving
- **Error Handling**: Handle storage failures with retry option

### Delete Functionality
- **Confirmation Dialog**: Alert asking "Delete this photo permanently?"
- **Destructive Action**: Clearly marked as destructive (red styling)
- **File Cleanup**: Remove both original and thumbnail files
- **Metadata Update**: Remove cat entry from collection
- **Navigation**: Return to Room after successful deletion

### Search Functionality (Optional)
Only implement if trivial:
- **Simple Text Search**: Search cats by name substring
- **Live Results**: Filter as user types
- **Case Insensitive**: Match regardless of case
- **No Advanced Filters**: Just basic name matching

### Data Validation
- **Name Length**: Enforce 1-30 character limit
- **Special Characters**: Allow letters, numbers, spaces, basic punctuation
- **Empty Names**: Default to "Unnamed Cat" for empty input
- **Duplicate Names**: Allow multiple cats with same name

### User Experience
- **Immediate Feedback**: UI updates immediately, storage happens in background
- **Loading States**: Show saving indicator for longer operations
- **Error Recovery**: Clear error messages with retry options
- **Undo**: No undo functionality in MVP (confirm destructive actions instead)

## vNext Features
- Batch rename operations
- Categories or tags
- Advanced search filters
- Favorites marking
- Photo editing tools

## MVP Acceptance Criteria
- [ ] Naming modal appears immediately after camera "Keep"
- [ ] Text input auto-focuses and accepts input
- [ ] Save button saves name and closes modal
- [ ] Skip button uses "Unnamed Cat" and closes modal
- [ ] Detail screen displays photo and current name
- [ ] Rename functionality updates name immediately in UI
- [ ] Delete confirms with alert and removes photo completely
- [ ] Name validation prevents empty or overly long names
- [ ] All text inputs work with hardware keyboards
- [ ] Screen reader can navigate all controls
- [ ] Operations provide feedback on success/failure
- [ ] Changes persist between app sessions
