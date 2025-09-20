# Step 05: File System Structure and Utilities

## Objective
Set up the local file system structure and utilities for storing cat photos and managing the directory organization as specified in the storage requirements.

## What to Achieve
- Create proper directory structure for photo storage
- Implement file system utility functions
- Set up path constants and file naming conventions
- Create directory initialization and management functions
- Establish error handling for file system operations

## Approach
1. **Directory Setup**: Create photos/originals and photos/thumbnails directories
2. **Path Management**: Define constants for all file paths and naming patterns
3. **Utility Functions**: Build helpers for file operations, validation, and cleanup
4. **Error Handling**: Implement robust error handling for file system issues
5. **Initialization**: Ensure directories exist on app startup

## Expected Outputs
- Properly structured file system with photos and thumbnails directories
- Utility functions for file operations (move, delete, validate, etc.)
- Path constants and file naming conventions
- Directory initialization that runs on app startup
- Error handling for common file system issues (permissions, storage full, etc.)

## Testing Strategy (For This Step)
**Test Command**: `npm test` (file system utility tests)
**Web Test**: `npm run web` → verify file structure initialization in browser console
**Test Focus**: Directory creation, path utilities, error handling, mock file operations

## Dependencies
- Step 01: Project setup (expo-file-system dependency needed)
- Step 03: Design system (for TypeScript interfaces)

## Key Tests to Implement
1. **Directory Management**: Test directory creation and validation functions
2. **Path Utilities**: Test file path generation and validation
3. **File Operations**: Test file movement, deletion, and validation (mocked)
4. **Error Handling**: Test common file system error scenarios
5. **Storage Monitoring**: Test storage usage calculation functions

## Testing Files to Create
```
__tests__/
├── services/
│   ├── fileManager.test.js      # File management tests
│   ├── pathUtils.test.js        # Path utility tests
│   └── fileSystemUtils.test.js  # Core file system tests
├── __mocks__/
│   ├── expo-file-system.js      # Mock Expo FileSystem
│   └── file-test-helpers.js     # Test utility functions
```

## Mock Strategy for File System
```javascript
// Mock expo-file-system for testing
jest.mock('expo-file-system', () => ({
  documentDirectory: 'mock://documents/',
  makeDirectoryAsync: jest.fn(() => Promise.resolve()),
  getInfoAsync: jest.fn(() => Promise.resolve({ exists: true })),
  moveAsync: jest.fn(() => Promise.resolve()),
  deleteAsync: jest.fn(() => Promise.resolve()),
}));
```

## Verification Criteria
- [ ] `npm test` passes all file system utility tests
- [ ] Directory creation functions work without errors (mocked)
- [ ] Path generation utilities create consistent file names
- [ ] File validation functions detect invalid paths/files
- [ ] Error handling provides clear feedback for file system issues
- [ ] Storage space calculation works with mock data
- [ ] Cleanup utilities handle orphaned files correctly (mocked)
- [ ] All file operations are properly async/await wrapped
- [ ] TypeScript interfaces compile without warnings
- [ ] File system tests run quickly (< 8s total)
- [ ] Mock file operations simulate real behavior accurately
- [ ] Path utilities work cross-platform (iOS/Android/Web)

## Example Tests
```javascript
// Directory management test
test('ensureDirectoriesExist creates required directories', async () => {
  const { ensureDirectoriesExist } = require('../src/services/fileManager');
  
  await ensureDirectoriesExist();
  
  expect(FileSystem.makeDirectoryAsync).toHaveBeenCalledWith(
    'mock://documents/photos/originals',
    { intermediates: true }
  );
  expect(FileSystem.makeDirectoryAsync).toHaveBeenCalledWith(
    'mock://documents/photos/thumbnails', 
    { intermediates: true }
  );
});

// Path utilities test
test('generatePhotoPath creates correct file path', () => {
  const { generatePhotoPath } = require('../src/utils/pathUtils');
  
  const path = generatePhotoPath('test-uuid');
  
  expect(path).toBe('mock://documents/photos/originals/cat_test-uuid.jpg');
});
```

## Technical Notes
- Use Expo FileSystem for cross-platform file operations
- DocumentDirectory should be base path for all photo storage
- File names should use UUID for uniqueness
- Implement proper async/await error handling
- Consider storage space limitations on devices

## Key Files to Create

### fileSystemUtils.ts
- Directory creation and validation functions
- Path generation utilities
- File existence and validation checks
- Storage space monitoring

### constants/paths.ts
- Base directory paths
- File naming patterns
- Directory structure definitions

### services/fileManager.ts
- High-level file management operations
- Error handling and validation
- Cleanup and maintenance functions

## Core Utilities to Implement

### Directory Management
- ensureDirectoriesExist(): Create required directories
- validateDirectoryStructure(): Check structure integrity
- cleanupTempFiles(): Remove temporary or orphaned files

### Path Utilities
- generatePhotoPath(id): Create original photo path
- generateThumbnailPath(id): Create thumbnail path
- parsePhotoId(path): Extract ID from file path

### File Operations
- movePhotoToStorage(tempPath, id): Move from temp to permanent
- validatePhotoFile(path): Check file integrity
- calculateStorageUsage(): Total space used by photos

### Error Handling
- Handle storage full scenarios
- Manage permission denied errors
- Recover from corrupted file structure

## Storage Structure
```
DocumentDirectory/
├── photos/
│   ├── originals/
│   │   └── cat_[uuid].jpg
│   └── thumbnails/
│       └── cat_[uuid]_thumb.jpg
```

## Handoff to Next Step
- File system structure is properly initialized
- All utility functions work reliably
- Error handling covers common scenarios
- Ready for photo storage service implementation
