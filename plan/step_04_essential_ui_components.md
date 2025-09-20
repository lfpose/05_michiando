# Step 04: Essential UI Components

## Objective
Build the foundational UI components that will be used throughout the application: Button, Modal, Card, and other essential interface elements.

## What to Achieve
- Create reusable Button component with primary and ghost variants
- Build Modal component for overlays and dialogs
- Implement Card component for polaroid-style frames
- Create basic loading and activity indicators
- Establish consistent component patterns and props interfaces

## Approach
1. **Component Architecture**: Design reusable components with clear prop interfaces
2. **Styling Consistency**: Use design system constants for all styling
3. **Accessibility**: Implement proper labels, touch targets, and screen reader support
4. **Variants**: Support different visual states (primary/ghost buttons, etc.)
5. **Testing**: Ensure components render correctly with various prop combinations

## Expected Outputs
- Button component with primary and ghost styling variants
- Modal component with backdrop and dismissal handling
- Card component suitable for polaroid photo frames
- Loading component for activity indication
- Pressable wrapper with consistent press feedback
- All components properly typed with TypeScript interfaces

## Testing Strategy (For This Step)
**Test Command**: `npm test` (component rendering and interaction tests)
**Web Test**: `npm run web` → verify components display correctly in Storybook-style
**Test Focus**: Component rendering, prop handling, styling, accessibility

## Dependencies
- Step 03: Design system constants (for colors, spacing, typography)

## Key Tests to Implement
1. **Button Component**: All variants render correctly with proper styling
2. **Modal Component**: Shows/hides correctly, handles backdrop dismissal
3. **Card Component**: Renders children and applies styling correctly
4. **Loading Component**: Displays appropriate loading indicators
5. **Accessibility**: All components have proper screen reader labels

## Testing Files to Create
```
__tests__/
├── components/ui/
│   ├── Button.test.js         # Button component tests
│   ├── Modal.test.js          # Modal component tests
│   ├── Card.test.js           # Card component tests
│   └── Loading.test.js        # Loading component tests
├── __mocks__/
│   └── design-system.js       # Mock design tokens
```

## Verification Criteria
- [ ] `npm test` passes all component tests
- [ ] `npm run web` displays component showcase/demo
- [ ] Button renders with primary variant (black background, white text)
- [ ] Button renders with ghost variant (transparent, dark text)
- [ ] Modal shows/hides based on visible prop
- [ ] Modal dismisses when backdrop is pressed (in web test)
- [ ] Card component applies polaroid styling correctly
- [ ] All components use design system constants (no hardcoded values)
- [ ] Touch targets meet 44pt minimum accessibility requirement
- [ ] Components work with TypeScript strict mode
- [ ] Screen reader labels are present on all interactive elements
- [ ] Component tests run quickly (< 5s total)

## Component Testing Examples
```javascript
// Button component test
test('Button renders primary variant correctly', () => {
  const { getByRole } = render(
    <Button title="Test Button" variant="primary" onPress={jest.fn()} />
  );
  
  const button = getByRole('button');
  expect(button).toHaveTextContent('Test Button');
  expect(button).toHaveStyle({ backgroundColor: colors.black });
});

// Modal component test  
test('Modal shows and hides correctly', () => {
  const { rerender, queryByTestId } = render(
    <Modal visible={false} onClose={jest.fn()}>
      <Text>Modal Content</Text>
    </Modal>
  );
  
  expect(queryByTestId('modal')).toBeNull();
  
  rerender(
    <Modal visible={true} onClose={jest.fn()}>
      <Text>Modal Content</Text>
    </Modal>
  );
  
  expect(queryByTestId('modal')).toBeTruthy();
});
```

## Technical Notes
- Use React.memo for performance on frequently rendered components
- Implement proper TypeScript prop interfaces with defaults
- Use design system colors and spacing exclusively
- Ensure all touchable areas meet accessibility minimums
- Test components on both iOS and Android for consistency

## Key Components to Build

### Button Component
- Props: title, onPress, variant (primary/ghost), disabled
- Styling: Proper padding, typography, colors from design system
- States: Normal, pressed, disabled with appropriate visual feedback

### Modal Component  
- Props: visible, onClose, children, title (optional)
- Functionality: Backdrop handling, keyboard avoidance, safe areas
- Animations: Smooth fade in/out transitions

### Card Component
- Props: children, style overrides, onPress (optional)
- Styling: White background, subtle shadow, rounded corners
- Usage: Foundation for polaroid photo frames

### Loading Component
- Props: size (small/large), color
- Functionality: Cross-platform activity indicator
- Usage: Photo processing, data loading states

### Pressable Wrapper
- Enhanced Pressable with consistent press feedback
- Standard opacity/scale changes on press
- Proper accessibility props

## Handoff to Next Step
- All essential UI components are built and tested
- Components are consistently styled with design system
- Accessibility requirements are met
- Ready for storage service implementation
