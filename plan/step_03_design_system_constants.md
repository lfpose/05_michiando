# Step 03: Design System Constants and Core Types

## Objective
Implement the complete design system foundation with colors, typography, spacing, and core TypeScript interfaces for the application.

## What to Achieve
- Define all color constants from design specification
- Set up typography system with sizes and weights
- Create spacing and layout constants
- Define core data types (CatPhoto interface)
- Establish design tokens for consistent styling

## Approach
1. **Color Palette**: Export color constants matching lo-fi black/white aesthetic
2. **Typography System**: Define font sizes, weights, and family configurations
3. **Layout Constants**: Set up spacing scale, touch targets, and component dimensions
4. **Data Types**: Create TypeScript interfaces for CatPhoto and other core models
5. **Theme Provider**: Set up context for accessing design tokens throughout app

## Expected Outputs
- Complete color palette exported from constants
- Typography scale with proper sizing and weights
- Spacing system based on 4px increments
- Core TypeScript interfaces for data models
- Centralized design system that can be imported anywhere
- Theme provider for consistent access to design tokens

## Testing Strategy (For This Step)
**Test Command**: `npm test` (design system tests)
**Web Test**: `npm run web` → verify components render with correct styling
**Test Focus**: Design tokens, component rendering, TypeScript interfaces

## Dependencies
- Step 01: Project initialization (TypeScript and testing framework)

## Key Tests to Implement
1. **Color Constants**: Verify all colors export correctly and have valid hex values
2. **Typography Scale**: Test font sizes and weights are properly defined
3. **Component Rendering**: UI components render with correct styling
4. **TypeScript Types**: Interfaces compile and export correctly
5. **Theme Provider**: Context provides design tokens correctly

## Testing Files to Create
```
__tests__/
├── design-system/
│   ├── colors.test.js         # Color palette tests
│   ├── typography.test.js     # Typography system tests
│   ├── components.test.js     # UI component tests
│   └── theme.test.js          # Theme provider tests
```

## Verification Criteria
- [ ] `npm test` passes all design system tests
- [ ] All colors have valid hex values and meet contrast requirements
- [ ] Typography scales render correctly in web tests
- [ ] UI components (Button, Card, Modal) render without errors
- [ ] TypeScript interfaces compile without warnings
- [ ] Theme provider supplies design tokens correctly
- [ ] Components use design system constants (no hardcoded values)
- [ ] Web version displays components with correct styling
- [ ] Design system tests run quickly (< 5s)

## Component Testing Examples
```javascript
// Button component test
test('Button renders with primary styling', () => {
  const { getByRole } = render(
    <Button title="Test" variant="primary" onPress={() => {}} />
  );
  
  const button = getByRole('button');
  expect(button).toHaveStyle({ backgroundColor: colors.black });
});
```

## Technical Notes
- Use const assertions for immutable color/size objects
- Ensure color values are exact hex codes from specification
- Typography should work with system fonts (SF Pro/Roboto)
- All measurements should be in pixels for consistency
- Consider both light appearance (dark mode out of scope for MVP)

## Key Files to Create
- **colors.ts**: Complete color palette
- **typography.ts**: Font sizing and weight system
- **spacing.ts**: Layout and spacing constants
- **types/index.ts**: Core data interfaces (CatPhoto, etc.)
- **theme.ts**: Theme provider and context

## Design System Components
- Color constants (black, white, off-white, etc.)
- Typography scale (title: 20px, body: 16px, small: 12px)
- Spacing scale (4px increments from xs to xxl)
- Component dimensions (polaroid: 100x120px, etc.)
- Accessibility constants (minimum touch targets)

## Handoff to Next Step
- All design constants are defined and exportable
- TypeScript interfaces are ready for data structures
- Foundation is set for UI component development
- Consistent styling approach is established
