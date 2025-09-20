# Step 07: Metadata Management and Persistence

## Objective
Implement the metadata persistence layer using AsyncStorage to manage the cats collection data, including loading, saving, and maintaining data integrity.

## What to Achieve
- Create metadata service for AsyncStorage operations
- Implement cats collection management with versioning
- Add data validation and corruption recovery
- Set up efficient loading and saving of metadata
- Handle concurrent access and data integrity

## Approach
1. **Metadata Service**: Build service layer for AsyncStorage operations
2. **Collection Structure**: Implement cats collection with version info
3. **Data Validation**: Add integrity checks and corruption handling
4. **Concurrent Access**: Implement safe concurrent metadata updates
5. **Migration Support**: Prepare for future data structure changes

## Expected Outputs
- MetadataService handling all AsyncStorage operations
- Cats collection structure with version and timestamp
- Data validation and corruption recovery mechanisms
- Safe concurrent access patterns
- Migration framework for future data structure updates
- Performance optimization for large collections

## Testing Strategy (For This Step)
**Test Command**: `npm test` (metadata persistence and integrity tests)
**Web Test**: `npm run web` → verify metadata operations in browser storage
**Test Focus**: AsyncStorage operations, data integrity, concurrent access, error recovery

## Dependencies
- Step 06: Photo storage service (CatPhoto interface integration needed)
- Step 03: Design system (TypeScript interfaces)

## Key Tests to Implement
1. **AsyncStorage Operations**: Test loading, saving, and updating metadata
2. **Data Integrity**: Test collection structure validation and corruption recovery
3. **Concurrent Access**: Test safe concurrent metadata updates
4. **Collection Management**: Test adding, updating, removing cats from collection
5. **Performance**: Test large collection handling and memory usage

## Testing Files to Create
```
__tests__/
├── services/
│   ├── metadataService.test.js      # Core metadata operations
│   ├── collectionManager.test.js    # Collection management tests
│   └── dataIntegrity.test.js        # Data validation and recovery
├── __mocks__/
│   ├── @react-native-async-storage/async-storage.js  # Mock AsyncStorage
│   └── metadata-fixtures.js         # Test data fixtures
```

## Mock Strategy for AsyncStorage
```javascript
// Mock AsyncStorage
jest.mock('@react-native-async-storage/async-storage', () => ({
  getItem: jest.fn(),
  setItem: jest.fn(),
  removeItem: jest.fn(),
  clear: jest.fn(),
}));
```

## Verification Criteria
- [ ] `npm test` passes all metadata management tests
- [ ] Metadata loads correctly on app startup (mocked)
- [ ] Cats collection saves and persists between sessions (mocked)
- [ ] Data corruption is detected and handled gracefully
- [ ] Concurrent metadata updates don't cause data loss
- [ ] Collection versioning works for future migration support
- [ ] Performance remains good with 100+ cat entries (simulated)
- [ ] Invalid metadata resets gracefully without crashing
- [ ] Collection timestamps update correctly on changes
- [ ] Integration tests verify storage service compatibility
- [ ] Error handling provides clear feedback for storage issues
- [ ] All async operations are properly wrapped with try/catch

## Technical Notes
- Use AsyncStorage.setItem/getItem for persistence
- Implement JSON serialization with error handling
- Add collection versioning for future compatibility
- Handle parse errors and corrupted JSON gracefully
- Consider memory usage with large collections

## Key Components to Implement

### MetadataService Class
- **loadCollection()**: Load cats collection from AsyncStorage
- **saveCollection(collection)**: Persist collection with timestamp update
- **addCat(cat)**: Add new cat to collection atomically
- **updateCat(id, updates)**: Update existing cat metadata
- **removeCat(id)**: Remove cat from collection safely
- **validateCollection(data)**: Check collection structure integrity

### Collection Management
- **CatsCollection Interface**: Array of cats with metadata
- **Version Management**: Track data structure version
- **Timestamp Tracking**: Last modified timestamp for changes
- **Atomic Updates**: Ensure collection integrity during updates

### Data Validation
- **Schema Validation**: Verify collection structure matches expected format
- **Corruption Detection**: Identify corrupted or invalid data
- **Recovery Mechanisms**: Reset to empty collection if data corrupted
- **Migration Support**: Framework for future data structure updates

### Concurrent Access Handling
- **Operation Queue**: Serialize metadata operations to prevent conflicts
- **Lock Mechanisms**: Prevent simultaneous read/write operations
- **Transaction Safety**: Ensure partial updates don't corrupt data
- **Error Recovery**: Handle interrupted operations gracefully

## Collection Data Structure
```typescript
interface CatsCollection {
  cats: CatPhoto[];
  version: string;
  lastModified: string;
  created: string;
}
```

## Error Scenarios to Handle
- AsyncStorage unavailable or permission denied
- JSON parse errors from corrupted data
- Collection schema doesn't match expected format
- Concurrent modifications causing data conflicts
- Storage quota exceeded for metadata

## Performance Considerations
- Lazy load collection only when needed
- Cache collection in memory to avoid repeated AsyncStorage calls
- Batch updates when possible to minimize storage operations
- Efficient JSON serialization for large collections
- Monitor memory usage with large datasets

## Handoff to Next Step
- Metadata service is fully functional and reliable
- Collection management handles all required operations
- Data integrity is maintained across all scenarios
- Ready for UI screen integration
