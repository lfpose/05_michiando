# Template for Steps

## Testing Template to Apply to Each Remaining Step

Each remaining step should include these sections:

### Testing Strategy Section
```markdown
## Testing Strategy (For This Step)
**Test Command**: `npm test` ([specific test focus for step])
**Web Test**: `npm run web` → [what to verify in browser]
**Test Focus**: [key testing areas - 3-5 items]
```

### Dependencies Section (Updated)
```markdown
## Dependencies
- [List previous steps needed]

## Key Tests to Implement
1. **[Test Category 1]**: [What to test]
2. **[Test Category 2]**: [What to test]
3. **[Test Category 3]**: [What to test]
4. **[Test Category 4]**: [What to test]
5. **[Test Category 5]**: [What to test]

## Testing Files to Create
```
__tests__/
├── [category]/
│   ├── [feature].test.js          # Main tests
│   ├── [subfeature].test.js       # Specific tests
│   └── [integration].test.js      # Integration tests
├── __mocks__/
│   └── [relevant-mocks].js        # Mock files
```
```

### Mock Strategy Section (When Applicable)
```markdown
## Mock Strategy for [Technology/Service]
```javascript
// Mock [service/library] for testing
jest.mock('[library-name]', () => ({
  [method]: jest.fn(() => [return value]),
  [property]: [mock value],
}));
```
```

### Updated Verification Criteria
```markdown
## Verification Criteria
- [ ] `npm test` passes all [step name] tests
- [ ] `npm run web` → [web verification requirement]
- [ ] [Original criteria converted to testable format]
- [ ] [Additional testing-specific criteria]
- [ ] All tests run quickly (< [time]s total)
- [ ] Integration with previous steps works correctly
- [ ] Error scenarios are properly tested and handled
- [ ] Accessibility requirements are tested and met
```
