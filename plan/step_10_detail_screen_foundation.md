# Step 10: Detail Screen and Modal Foundations

## Objective
Create the photo detail screen foundation and naming modal structure before implementing full functionality. Establish basic layout, navigation, and UI patterns.

## What to Achieve
- Build DetailScreen component with photo display and action buttons
- Create NamingModal component with basic input and actions
- Set up proper parameter handling for photo ID routing
- Implement basic error handling for invalid photo IDs
- Establish layout patterns for photo viewing and editing

## Approach
1. **DetailScreen Layout**: Create full-screen photo view with overlaid controls
2. **NamingModal Structure**: Build modal with photo preview and text input
3. **Navigation Integration**: Handle photo ID parameters and error cases
4. **Action Button Shell**: Position rename, share, delete buttons
5. **Basic State Management**: Handle loading and error states

## Expected Outputs
- Complete DetailScreen component with photo display area
- NamingModal component with input field and action buttons
- Navigation parameter handling for photo IDs
- Error handling for invalid or missing photo IDs
- Action button layout (rename, share, delete) with placeholders
- Modal presentation with proper backdrop and dismissal

## Dependencies
- Step 02: Navigation (parameter routing needed)
- Step 04: UI components (Button, Modal components)
- Step 06: Photo storage service (for loading photo by ID)

## Verification Criteria
- [ ] DetailScreen opens when photo is tapped (with valid ID parameter)
- [ ] Photo loading state shows while retrieving photo data
- [ ] Error state displays for invalid photo IDs
- [ ] Action buttons are positioned correctly at bottom
- [ ] Back navigation returns to Room screen correctly
- [ ] NamingModal displays with photo preview background
- [ ] Text input field is properly positioned and styled
- [ ] Modal dismiss functionality works (save/cancel/backdrop)
- [ ] Screen reader accessibility labels are proper
- [ ] Layout adapts to different screen sizes

## Technical Notes
- DetailScreen receives photo ID as navigation parameter
- Use PhotoStorageService.getCatById() for photo loading
- Modal should show photo preview with input overlay
- Implement proper loading and error state UI
- Handle edge cases like deleted or corrupted photos

## Key Components to Implement

### DetailScreen Component
- Full-screen photo display area (placeholder image view)
- Photo information display (name, date)
- Action button row (rename, share, delete)
- Loading state while photo loads
- Error state for invalid photo IDs
- Navigation integration with back button

### Photo Display Layout
- **Image Area**: Full-width photo display (maintain aspect ratio)
- **Info Overlay**: Cat name and date overlaid on image
- **Action Bar**: Bottom bar with rename, share, delete buttons
- **Loading State**: Activity indicator while photo loads
- **Error State**: Friendly message for invalid photo

### NamingModal Component
- Modal with photo preview background
- Text input field with placeholder "What's this cat's name?"
- Save and Skip action buttons
- Character limit validation (30 characters)
- Keyboard handling and auto-focus
- Modal dismissal through backdrop or cancel

### Action Button Shell
- **Rename Button**: Opens rename input (inline or modal)
- **Share Button**: Placeholder for share functionality
- **Delete Button**: Confirmation dialog for photo deletion
- **Button Styling**: Consistent with design system
- **Accessibility**: Proper labels and descriptions

## Screen Layout Structure

### DetailScreen
```
DetailScreen
├── Photo Display Area
│   ├── Loading Spinner (if loading)
│   ├── Photo Image (when loaded)
│   └── Error Message (if failed)
├── Photo Info Overlay
│   ├── Cat Name
│   └── Date Added
└── Action Button Bar
    ├── Rename Button
    ├── Share Button
    └── Delete Button
```

### NamingModal
```
NamingModal (Overlay)
├── Photo Preview Background
├── Input Container
│   ├── Text Input Field
│   └── Character Count
└── Action Buttons
    ├── Save Button
    └── Skip Button
```

## State Management
- **Photo Data**: CatPhoto object loaded by ID
- **Loading State**: Boolean for photo loading
- **Error State**: String for error messages
- **Modal Visibility**: Boolean for naming modal
- **Input Text**: String for cat name input

## Error Scenarios to Handle
- Photo ID parameter missing or invalid
- Photo file deleted or corrupted
- Storage service unavailable
- Navigation parameter type errors
- Modal presentation failures

## Handoff to Next Step
- DetailScreen displays photos correctly
- NamingModal has proper input handling
- Navigation integration is functional
- Error handling covers edge cases
- Ready for camera preview implementation
