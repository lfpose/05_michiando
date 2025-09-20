# Step 02: Expo Router Navigation Structure and Testing

## Objective
Set up expo-router file-based navigation structure with proper route files and establish navigation testing patterns.

## What to Achieve
- Create expo-router file structure for all app screens
- Implement root layout with modal configurations
- Create route files for Room, Camera, Detail, and Naming screens
- Set up navigation testing with expo-router patterns
- Establish type-safe routing with TypeScript

## Testing Strategy (For This Step)
**Test Command**: `npm test` (expo-router navigation tests)
**Web Test**: `npm run web` → verify all routes work in browser
**Test Focus**: Route rendering, navigation parameters, modal presentations

## Approach
1. **Root Layout**: Create _layout.tsx with modal stack configuration
2. **Route Files**: Create individual route files for each screen
3. **Navigation Testing**: Set up expo-router testing utilities
4. **Type Safety**: Configure TypeScript for route parameters
5. **Web Verification**: Test all routes work in web version

## Expected Outputs
- Complete expo-router file structure for all app screens
- Working navigation between routes via file-based routing
- Modal presentation configuration for Camera and Naming
- Navigation testing framework established
- TypeScript route parameter types configured

## Dependencies
- Step 01: Project initialization (expo-router dependency)

## File Structure to Create
```
app/
├── _layout.tsx         # Root layout with navigation config
├── index.tsx           # Room screen (main route)
├── camera.tsx          # Camera modal route
├── naming.tsx          # Naming modal route
├── detail/
│   └── [id].tsx        # Dynamic photo detail route
└── +not-found.tsx      # 404 fallback page
```

## Key Tests to Implement
1. **Route Rendering**: All route files render without errors
2. **Dynamic Routes**: Detail route handles [id] parameters correctly
3. **Modal Presentation**: Camera and naming routes present as modals
4. **Navigation Flow**: Link and router.push() navigation works
5. **Type Safety**: Route parameters are properly typed

## Testing Files to Create
```
__tests__/
├── navigation/
│   ├── routes.test.js           # Route rendering tests
│   ├── navigation.test.js       # Navigation flow tests
│   └── parameters.test.js       # Route parameter tests
├── app/
│   ├── index.test.js           # Room route tests
│   ├── camera.test.js          # Camera route tests
│   └── detail.test.js          # Detail route tests
```

## Navigation Testing Patterns
```javascript
// Example expo-router test
import { router } from 'expo-router';
import { render } from '@testing-library/react-native';

test('navigates to detail route with photo ID', () => {
  // Test expo-router navigation
  router.push('/detail/test-photo-id');
  
  // Verify route parameter handling
});
```

## Route Configuration
- **Room (index.tsx)**: Default route, main hub screen
- **Camera (camera.tsx)**: Modal presentation for photo capture
- **Naming (naming.tsx)**: Modal presentation for cat naming
- **Detail ([id].tsx)**: Dynamic route for photo viewing with ID parameter
- **404 (+not-found.tsx)**: Fallback for invalid routes

## Modal Configuration in Layout
- Camera route configured as full-screen modal
- Naming route configured as sheet modal
- Detail route as standard stack navigation
- Proper modal dismissal and back navigation

## Type Safety with Expo Router
```typescript
// Route parameter types
declare global {
  namespace ExpoRouter {
    interface LocalSearchParams {
      id: string;
    }
  }
}
```

## Verification Criteria
- [ ] `npm test` passes all navigation route tests
- [ ] `npm run web` displays all routes correctly in browser
- [ ] app/index.tsx renders Room screen without errors
- [ ] app/camera.tsx renders Camera screen as modal
- [ ] app/naming.tsx renders Naming screen as modal
- [ ] app/detail/[id].tsx handles dynamic photo ID parameters
- [ ] _layout.tsx configures modal presentations correctly
- [ ] Navigation between routes works in web version
- [ ] TypeScript route parameters compile without warnings
- [ ] 404 page handles invalid routes appropriately
- [ ] Route tests run quickly (< 10s total)
- [ ] All route components have proper test IDs for testing

## Technical Notes
- expo-router uses file-based routing (no manual configuration)
- Modal presentations configured in _layout.tsx
- Route parameters passed via URL structure
- Web version supports all navigation patterns
- TypeScript integration provides route type safety

## Handoff to Next Step
- All route files created and rendering correctly
- Navigation testing framework established
- Modal presentations working in web version
- Type-safe routing configured
- Ready for design system implementation with navigation foundation
