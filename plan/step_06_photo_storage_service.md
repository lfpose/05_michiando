# Step 06: Photo Storage Service Implementation

## Objective
Build the core photo storage service that handles saving, loading, updating, and deleting cat photos with their associated metadata.

## What to Achieve
- Implement complete PhotoStorageService class with all required operations
- Create photo processing pipeline (save, resize, thumbnail generation)
- Set up image manipulation for thumbnail creation
- Integrate with file system utilities from previous step
- Provide clean API for all storage operations

## Approach
1. **Service Architecture**: Create PhotoStorageService with clear method interfaces
2. **Photo Processing**: Implement save pipeline with thumbnail generation
3. **Metadata Integration**: Connect with AsyncStorage for cat data persistence
4. **Error Handling**: Robust error management for storage operations
5. **Performance**: Optimize for typical photo sizes and collection volumes

## Expected Outputs
- Complete PhotoStorageService class with all CRUD operations
- Photo processing pipeline that creates thumbnails (300x300)
- Integration with AsyncStorage for metadata persistence
- UUID generation for unique photo identification
- Image dimension extraction and storage
- Comprehensive error handling for storage failures

## Testing Strategy (For This Step)
**Test Command**: `npm test` (storage service integration tests)
**Web Test**: `npm run web` → verify storage operations work in browser console
**Test Focus**: CRUD operations, photo processing pipeline, error handling, data integrity

## Dependencies
- Step 05: File system structure (directory setup and utilities needed)
- Step 03: Design system (CatPhoto interface needed)
- Step 01: Project setup (expo-image-manipulator dependency)

## Key Tests to Implement
1. **Photo Save Pipeline**: Test complete save process with mock images
2. **CRUD Operations**: Test all storage service methods
3. **Photo Processing**: Test thumbnail generation and dimension extraction
4. **Error Handling**: Test storage failures and recovery
5. **Data Integrity**: Test metadata consistency and validation

## Testing Files to Create
```
__tests__/
├── services/
│   ├── photoStorageService.test.js    # Main service tests
│   ├── photoProcessing.test.js        # Image processing tests
│   └── storageIntegration.test.js     # End-to-end storage tests
├── __mocks__/
│   ├── expo-image-manipulator.js      # Mock image processing
│   └── test-images.js                 # Mock image data
```

## Mock Strategy for Image Processing
```javascript
// Mock expo-image-manipulator
jest.mock('expo-image-manipulator', () => ({
  manipulateAsync: jest.fn(() => Promise.resolve({
    uri: 'mock://thumbnail.jpg',
    width: 300,
    height: 300
  })),
  SaveFormat: { JPEG: 'jpeg' }
}));
```

## Verification Criteria
- [ ] `npm test` passes all photo storage service tests
- [ ] savePhoto() successfully processes and stores mock images
- [ ] loadAllCats() returns photos in correct order (newest first)
- [ ] getCatById() retrieves specific photos correctly
- [ ] updateCatName() modifies names without affecting other data
- [ ] deleteCat() removes all associated data (files + metadata)
- [ ] Thumbnail generation works with mock image processing
- [ ] Image dimensions are extracted and stored correctly
- [ ] UUID generation creates unique identifiers
- [ ] Error scenarios are handled gracefully (storage full, etc.)
- [ ] Service operations complete within performance targets
- [ ] Integration tests verify complete photo save pipeline

## Technical Notes
- Use expo-image-manipulator for thumbnail generation and resizing
- Implement proper async/await patterns throughout
- Generate UUIDs for photo identification
- 300x300 thumbnails with 0.8 JPEG compression
- Extract image dimensions from original photos
- Atomic operations for metadata updates

## Key Methods to Implement

### Core Storage Operations
- **savePhoto(uri, name?)**: Process and save photo with optional name
- **loadAllCats()**: Return all cat photos sorted by date
- **getCatById(id)**: Retrieve specific cat photo by UUID
- **updateCatName(id, name)**: Update existing cat's name
- **deleteCat(id)**: Remove photo and metadata completely

### Photo Processing
- **processOriginal(uri)**: Move and validate original photo
- **generateThumbnail(originalPath, id)**: Create 300x300 thumbnail
- **extractDimensions(path)**: Get original image width/height
- **generateUniqueId()**: Create UUID for photo identification

### Metadata Operations
- **loadMetadata()**: Get cats collection from AsyncStorage
- **saveMetadata(collection)**: Persist cats collection
- **addCatToCollection(cat)**: Add new cat to collection
- **removeCatFromCollection(id)**: Remove cat from collection

## Data Processing Pipeline
1. **Input Validation**: Check photo URI and optional name
2. **ID Generation**: Create unique UUID for photo
3. **File Processing**: Move original to permanent location
4. **Dimension Extraction**: Get image width/height
5. **Thumbnail Creation**: Generate 300x300 square thumbnail
6. **Metadata Creation**: Build CatPhoto object
7. **Collection Update**: Add to AsyncStorage collection
8. **Error Handling**: Cleanup on any failure

## Error Scenarios to Handle
- Storage space insufficient for photo
- File system permissions denied
- Image processing failures
- Metadata corruption or unavailability
- Concurrent access to storage operations

## Handoff to Next Step
- PhotoStorageService is fully functional and tested
- All storage operations work reliably
- Photo processing pipeline handles typical images
- Ready for integration with UI screens
