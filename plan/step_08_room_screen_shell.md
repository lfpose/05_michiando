# Step 08: Room Screen Shell and Basic Layout

## Objective
Create the foundational Room screen with basic layout, empty state, and integration with photo storage to display the initial interface.

## What to Achieve
- Build RoomScreen component with proper layout and styling
- Implement empty state UI for when no photos exist
- Add Floating Action Button (FAB) for camera access
- Set up basic loading state for photo collection
- Integrate with PhotoStorageService to load existing photos

## Approach
1. **Screen Structure**: Create RoomScreen with proper safe areas and scrolling
2. **Empty State**: Design welcoming empty state with call-to-action
3. **FAB Implementation**: Add floating camera button with proper positioning
4. **Loading Integration**: Connect with storage service to load photos
5. **Basic Layout**: Set up wall background and container for future photo display

## Expected Outputs
- Complete RoomScreen component with lo-fi wall aesthetic
- Empty state showing friendly message and camera button emphasis
- Floating Action Button positioned correctly and accessible
- Loading state while photos are being retrieved
- Integration with PhotoStorageService to display photo count
- Basic error handling for storage loading failures

## Testing Strategy (For This Step)
**Test Command**: `npm test` (room screen component and integration tests)
**Web Test**: `npm run web` → verify room screen renders correctly in browser
**Test Focus**: Screen rendering, empty states, FAB functionality, storage integration

## Dependencies
- Step 02: Navigation (screen routing needed)
- Step 04: UI components (Button, Loading components)
- Step 06: Photo storage service (loading photos)

## Key Tests to Implement
1. **Screen Rendering**: Room screen renders with proper layout
2. **Empty State**: Shows correct empty state when no photos exist
3. **Loading State**: Displays loading indicator while photos load
4. **FAB Integration**: Floating action button navigates to camera
5. **Storage Integration**: Properly loads and displays photo count

## Testing Files to Create
```
__tests__/
├── screens/
│   ├── RoomScreen.test.js          # Main screen tests
│   ├── RoomEmpty.test.js           # Empty state tests
│   └── RoomLoading.test.js         # Loading state tests
├── __mocks__/
│   └── photoStorageService.js      # Mock storage service
```

## Mock Strategy for Storage Service
```javascript
// Mock photo storage service
jest.mock('../src/services/photoStorageService', () => ({
  loadAllCats: jest.fn(() => Promise.resolve([])),
  savePhoto: jest.fn(),
  getCatById: jest.fn(),
}));
```

## Verification Criteria
- [ ] `npm test` passes all room screen tests
- [ ] `npm run web` shows room screen with off-white background
- [ ] Empty state displays when no photos are loaded
- [ ] Empty state shows welcoming message and camera button emphasis
- [ ] Loading state appears while photos are being retrieved (mocked)
- [ ] FAB is positioned correctly in bottom-right corner
- [ ] FAB has proper styling (56x56px, black background, white icon)
- [ ] Screen handles safe areas properly on different screen sizes
- [ ] Navigation integration allows camera access via FAB
- [ ] Error state shows friendly message if loading fails
- [ ] Accessibility labels are proper for FAB and interactive elements
- [ ] Integration with mocked PhotoStorageService works correctly

## Technical Notes
- Use ScrollView for container (will be optimized later for large collections)
- Implement proper safe area handling with react-native-safe-area-context
- FAB should be 56x56px with black background and white camera icon
- Wall background should use design system off-white color
- Empty state should be centered and friendly in tone

## Key Components to Implement

### RoomScreen Component
- Main screen component with proper navigation integration
- Safe area handling and responsive layout
- Integration with photo loading and state management
- Error boundary for handling storage failures

### Empty State UI
- Centered message: "Your cat room awaits"
- Subtitle: "Tap the camera button to add your first michi"
- Visual emphasis on camera button for first-time users
- Friendly, welcoming tone matching app personality

### Floating Action Button
- 56x56px circular button in bottom-right
- Black background with white camera icon or emoji
- Proper shadow/elevation for platform
- Accessibility label: "Take photo of cat"
- Navigation to Camera screen on press

### Photo Collection Integration
- Load photos on screen focus using PhotoStorageService
- Display loading state during photo retrieval
- Handle error states with user-friendly messages
- Show photo count for validation (even without display)

## Layout Structure
```
RoomScreen
├── Wall Background (off-white)
├── ScrollView Container
│   ├── Loading State (if loading)
│   ├── Empty State (if no photos)
│   └── Photo Count Display (for testing)
└── Floating Action Button (bottom-right)
```

## State Management
- **Loading State**: Boolean for photo loading status
- **Photo Collection**: Array of CatPhoto objects
- **Error State**: String for error messages
- **Empty State**: Derived from photo collection length

## Error Scenarios to Handle
- PhotoStorageService fails to load
- Permissions issues accessing storage
- Corrupted photo metadata
- Network/device storage issues

## Handoff to Next Step
- Room screen renders correctly with all states
- Empty state provides clear guidance to users
- FAB navigation to camera is working
- Photo loading integration is functional
- Ready for camera screen implementation
