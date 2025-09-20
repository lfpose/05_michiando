# Spec 03: Photo Storage - Local File Management

## Overview
Local storage system for cat photos using Expo FileSystem and AsyncStorage for metadata persistence.

## Requirements

### File System Structure
- **Photos Directory**: DocumentDirectory/photos/
- **Originals Folder**: Full resolution images as cat_[id].jpg
- **Thumbnails Folder**: 300x300 square thumbnails as cat_[id]_thumb.jpg
- **Metadata File**: AsyncStorage with cats collection JSON

### Data Model
Each cat photo must have:
- **Unique ID**: UUID v4 format
- **Name**: User-provided or "Unnamed Cat" default
- **Original Path**: Full resolution image file path
- **Thumbnail Path**: Small square preview file path
- **Date Added**: ISO timestamp when saved
- **Dimensions**: Original image width and height in pixels

### Core Storage Operations
- **Save Photo**: Process captured image, create thumbnail, save metadata
- **Load All Cats**: Retrieve complete collection from storage
- **Get Cat By ID**: Find specific cat photo by unique identifier
- **Update Cat Name**: Modify existing cat's name
- **Delete Cat**: Remove photo files and metadata entry
- **Storage Size**: Calculate total space used by photos

### Photo Processing Requirements
- **Original Image**: Move from temp location to permanent storage
- **Thumbnail Generation**: Create 300x300 square crop with 0.8 JPEG quality
- **Image Dimensions**: Extract width/height from original photo
- **File Naming**: Consistent naming pattern with UUID

### Metadata Management
- **Collection Structure**: Array of cat photo objects with version info
- **Persistence**: Store in AsyncStorage as JSON string
- **Loading**: Parse JSON with error handling for corrupted data
- **Updates**: Atomic updates to prevent data corruption

### Error Handling
- **Storage Full**: Check available space before operations
- **File Corruption**: Validate image files on load
- **Permission Errors**: Handle file system access issues
- **Concurrent Access**: Queue metadata updates safely

### Performance Requirements
- **Save Operation**: Complete in under 2 seconds for typical photos
- **Load Collection**: Return all cats in under 1 second for 100 photos
- **Memory Usage**: Stay under 50MB during normal operations
- **Thumbnail Loading**: Lazy load as needed for performance

## vNext Features
- Cloud backup/sync preparation
- Duplicate detection
- Photo compression settings
- Batch operations
- Advanced search indexing

## MVP Acceptance Criteria
- [ ] Photos save to correct file system locations
- [ ] Thumbnails generate as 300x300 squares
- [ ] Metadata persists between app sessions
- [ ] loadAllCats returns photos in date order (newest first)
- [ ] updateCatName changes persist immediately
- [ ] deleteCat removes both files and metadata entry
- [ ] Storage service handles concurrent operations safely
- [ ] File system directories create automatically on first use
- [ ] Invalid/missing files handled gracefully without crashes
- [ ] Memory usage remains under 50MB during normal operations
- [ ] Save operation completes in under 2 seconds for typical photos
- [ ] Storage size calculation works correctly
