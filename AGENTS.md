# MichiAndo - Agent Implementation Guidelines

## 🎯 Project Overview
You are implementing **MichiAndo**, a minimal cat photo collection app built with Expo. The app uses a lo-fi, black/white aesthetic with a "room" metaphor where cat photos appear as polaroids on a wall.

**Important**: The actual Expo project is located in the `/michiando` directory. All development work should be done within that subdirectory.
**Important**: Look at expo official docs.

## 🚀 Getting Started
1. Follow the implementation plan in `/plan/` directory step by step
2. Each step builds on previous steps - complete them sequentially
3. Refer to specs in `/specs/` for detailed requirements
4. Test thoroughly before moving to next step

## Definitions
- Specs define what is the end goal of the project manager.
- Plan is the path to fulfill the specs.

## 🔄 CURRENT IMPLEMENTATION STATUS
**NEXT STEP TO IMPLEMENT**: `step_18_photo_interactions_navigation.md`
**COMPLETED STEPS**: step_01_project_initialization.md, step_02_navigation_structure.md, step_03_design_system_constants.md, step_04_essential_ui_components.md, step_05_file_system_structure.md, step_06_photo_storage_service.md, step_07_metadata_management.md, step_08_room_screen_shell.md, step_16_polaroid_component.md, step_17_room_layout_algorithm.md, step_10_detail_screen_foundation.md
**CURRENT PHASE**: Photo Detail Implementation (Steps 10, 18)

**REORDERED PLAN**: 
- ✅ Steps 1-8: Foundation & Room Shell (completed)
- ✅ **Step 16**: Polaroid Component (completed)  
- ✅ **Step 17**: Room Layout Algorithm (completed)
- ✅ **Step 10**: Detail Screen Foundation (completed)
- 🎯 **Step 18**: Photo Interactions Navigation (current)
- 📋 **Remaining**: Steps 9, 11-15, 19-20 (camera, modals, processing, polish)

### Your Task
**Implement ONLY the next step listed above.** Read the step file in `/plan/` directory and implement exactly what it specifies. Do not skip ahead or attempt multiple steps at once.

After completing the step:
1. Test that it works as specified in the verification criteria
2. Commit your changes with format: `feat: complete step 01 - project initialization`
3. Update this AGENTS.md file to mark the step complete and advance to next step

## 📝 Development Workflow

### Commit Practices
- **Commit after every completed feature or meaningful progress**
- Use conventional commit format: `feat:`, `fix:`, `refactor:`, `docs:`
- Example: `feat: implement polaroid component with white border frame`
- Commit frequently - even small progress is valuable
- Never leave broken code uncommitted

### Branch Strategy
- Work on main branch (simple MVP approach)
- Create feature branches only for major features if needed
- Keep commits atomic and focused

### Code Quality
- **Follow ESLint rules strictly** - zero warnings allowed
- **TypeScript strict mode** - all code must type-check
- **Prettier formatting** - run before every commit
- **No unused imports or variables**
- **Proper error handling** - every async operation wrapped in try/catch

## 🛠 Tech Stack & Architecture

### Core Technologies
- **Expo Managed Workflow** (no ejecting allowed)
- **expo-router** for file-based navigation
- **TypeScript** with strict mode
- **AsyncStorage** for metadata
- **FileSystem** for photos
- **expo-camera** for photo capture

### Project Structure
```
app/                     # expo-router file-based routing
├── _layout.tsx          # Root layout and modal config
├── index.tsx            # Room screen (default route)
├── camera.tsx           # Camera modal route
├── naming.tsx           # Naming modal route
└── detail/[id].tsx      # Photo detail with dynamic ID

components/              # Reusable UI and room components
services/                # Business logic services
types/                   # TypeScript interfaces
constants/               # Design system constants
```

### Architecture Principles
- **Local-First**: No backend, no cloud, no user accounts
- **Component-Driven**: Reusable components with clear props
- **Service Layer**: Business logic in services (storage, etc.)
- **Type Safety**: Everything properly typed with TypeScript
- **Performance First**: 60fps animations, efficient rendering

## 🎨 Design System Guidelines

### Colors (Use Only These)
```typescript
colors.black: '#000000'      // Primary text, FAB
colors.white: '#FFFFFF'      // Polaroid borders, button text
colors.offWhite: '#F5F1E8'   // Room wall background
colors.darkText: '#1B1B1B'   // Readable text
colors.mutedLine: '#CCCCCC'  // Borders, dividers
```

### Typography
- **Sizes**: title (20px), body (16px), small (12px)
- **Weights**: regular (400), medium (500), bold (700)
- **Family**: System default (SF Pro/Roboto)

### Spacing
- Use design system spacing: xs(4), sm(8), md(16), lg(24), xl(32)
- **Touch targets**: 44pt minimum for accessibility
- **Polaroid size**: 100x120px total

## 🧪 Testing & Quality

### Testing Approach
- **Test-First Development**: Every step includes comprehensive testing requirements
- **Web-First Testing**: Primary testing via `npm run web` (no emulators needed)
- **Headless Testing**: All tests run with `npm test` without GUI
- **Fast Feedback**: Test suites complete in under 30 seconds
- **Mock Strategy**: Mock hardware dependencies (camera, file system, etc.)

### Testing Commands (Use These Consistently)
```bash
# Run all tests for current step
npm test

# Start web version for manual testing
npm run web

# Type checking
npm run type-check

# Watch mode during development
npm run test:watch
```

### Testing Requirements (Every Step)
- All new features must include corresponding tests
- Web version must demonstrate functionality
- Tests must pass before committing
- Mock all hardware and external dependencies
- Include accessibility testing
- Performance tests where specified

## 📱 Platform Guidelines

### iOS Specific
- Use edge swipe back gesture
- Respect safe areas (notch, home indicator)
- Follow iOS design patterns for modals
- Test on iPhone 12+ for modern devices

### Android Specific
- Hardware back button must work on all screens
- Use Android-appropriate modal presentations
- Respect Android design patterns
- Test on API 21+ devices

## 🛡 Error Handling

### Error Handling Rules
- **Never crash** - wrap all async operations in try/catch
- **User-friendly messages** - no technical jargon
- **Recovery options** - always provide way forward
- **Graceful degradation** - app continues working despite errors

### Common Error Scenarios
- Camera permission denied → clear message + settings link
- Storage full → helpful guidance + retry option
- Photo save failed → retry mechanism
- Invalid photo ID → graceful fallback

## ♿ Accessibility Requirements

### Must-Haves
- **Screen reader labels** on all interactive elements
- **44pt touch targets** minimum size
- **Color contrast** ≥4.5:1 ratio (WCAG AA)
- **Reduced motion** support for animations
- **Focus management** for keyboard navigation

### Testing Accessibility
- Turn on VoiceOver (iOS) or TalkBack (Android)
- Navigate entire app with screen reader
- Check high contrast mode works
- Verify all buttons have proper labels

## 🚨 Common Commands

### Development
```bash
# Start development
npx expo start

# Type checking
npx tsc --noEmit

# Linting
npx eslint src/ --fix

# Build for production
npx expo build:ios
npx expo build:android
```

### Debugging
```bash
# React Native debugger
npx react-native log-ios
npx react-native log-android

# Clear cache
npx expo start -c
```

## 📏 Performance Monitoring

### Key Metrics to Watch
- **Bundle size**: Keep JavaScript bundle minimal
- **Memory usage**: Monitor with dev tools
- **Frame rates**: Watch for dropped frames
- **Image loading**: Optimize thumbnail performance
- **Storage usage**: Monitor photo file sizes

### Performance Tools
- React Native Performance Monitor
- Expo development tools
- Device memory monitor
- Animation timing validation

## 🔧 Troubleshooting

### Common Issues
- **Camera not working in simulator**: Expected - use physical device
- **AsyncStorage not persisting**: Check await/async patterns
- **Images not loading**: Verify file paths and permissions
- **TypeScript errors**: Fix all type issues before proceeding
- **Navigation errors**: Check parameter types and navigation setup

### Debug Checklist
1. Check console for errors
2. Verify file paths are absolute
3. Confirm TypeScript compilation passes
4. Test on physical device if simulator issues
5. Clear cache and restart if strange behavior

## 🎯 Success Criteria

### Definition of Done (Each Step)
- [ ] Feature works as specified
- [ ] No ESLint warnings or TypeScript errors
- [ ] Tested on both iOS and Android
- [ ] Error handling implemented
- [ ] Performance requirements met
- [ ] Accessibility requirements met
- [ ] Code committed with proper message
- [ ] Ready for next step dependency

### MVP Ready Criteria
- [ ] Complete user flow works: capture → name → save → view
- [ ] App launches in under 1 second
- [ ] No crashes in core flows
- [ ] Full screen reader accessibility
- [ ] Performance meets all benchmarks
- [ ] Data persists correctly

## 🏆 Quality Standards

### Code Quality
- **Zero ESLint warnings**
- **TypeScript strict compliance**
- **Proper error boundaries**
- **Consistent naming conventions**
- **Clean component architecture**

### User Experience
- **Intuitive without instruction**
- **Responsive feedback (< 100ms)**
- **Graceful error handling**
- **Accessible to all users**
- **Delightful micro-interactions**

## 🚀 Final Notes

### Key Success Factors
1. **Follow the plan sequentially** - each step builds on previous
2. **Test thoroughly** - ensure quality at each step
3. **Commit frequently** - document your progress
4. **Performance first** - optimize for target metrics
5. **Accessibility always** - build inclusively from start

### When You're Stuck
1. Check the specs for detailed requirements
2. Review the plan step for guidance
3. Test on physical device if simulator issues
4. Simplify the approach if overcomplicating
5. Focus on MVP functionality first

Remember: **You're building a delightful, minimal app that makes people smile when they capture street cats.** Keep it simple, performant, and accessible. 🐱📸
