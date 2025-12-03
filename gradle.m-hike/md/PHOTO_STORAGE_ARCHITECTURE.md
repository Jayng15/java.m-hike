# Photo Storage Architecture

## Overview
The M-Hike app uses **URI-based** photo storage, NOT storing actual image files in the database.

## How It Works

### 1. **Photo Selection**
```
User clicks "Attach Photo"
→ Android Photo Picker opens
→ User selects image
→ App receives content:// URI
```

### 2. **URI Permission**
```java
getContentResolver().takePersistableUriPermission(uri,
    Intent.FLAG_GRANT_READ_URI_PERMISSION);
```
- This grants **permanent** access to the selected image
- Without this, URI becomes invalid when app restarts
- Permission persists across app sessions

### 3. **Database Storage**
```sql
CREATE TABLE Hikes (
    ...
    photoUri TEXT,  -- Stores URI string like "content://media/external/images/123"
    ...
);
```
- **Only the URI string is saved** (not the image bytes)
- Actual image remains in device storage
- Database stores: `"content://media/external/images/media/12345"`

### 4. **Image Display**
```java
ImageView.setImageURI(Uri.parse(photoUriString));
```
- Parse string back to URI
- Android loads image from original location
- Requires valid persistable permission

## Architecture Benefits

✅ **Efficient Storage** - No duplicate images in app database
✅ **Small Database** - Only stores text URIs (~100 bytes vs ~2MB per photo)
✅ **Fast Performance** - No need to encode/decode image data
✅ **System Integration** - Uses Android's native photo management

## Potential Issues & Solutions

### Issue 1: App Crashes When Opening Edit Screen
**Cause:** Old photos don't have persistable permission
**Solution:**
- Wrap image loading in try-catch blocks ✅
- Attempt to re-acquire permission when loading ✅
- Fallback gracefully if permission denied ✅

### Issue 2: Thumbnails Not Showing in List
**Cause:** URI permission not available in adapter
**Solution:**
- HikeListAdapter now handles permission errors ✅
- Shows placeholder if image can't be loaded ✅

### Issue 3: Images Lost After Device Restart
**Cause:** Permission not properly persisted
**Solution:**
- Call `takePersistableUriPermission()` immediately after selection ✅
- Store FLAG_GRANT_READ_URI_PERMISSION ✅

## Code Locations

### Permission Handling:
- **AddHikeActivity.java** - Line 64 (`photoPickerLauncher`)
- **EditHikeActivity.java** - Line 56 (`photoPickerLauncher`)
- **EditHikeActivity.java** - Line 252 (`setPhotoPreview`)

### Image Display:
- **HikeListAdapter.java** - Line 54 (Thumbnail loading)
- **HikeDetailsActivity.java** - Line 61 (Hero image loading)
- **EditHikeActivity.java** - Line 248 (Preview loading)

### Database Schema:
- **DatabaseHelper.java** - Line 24 (`COL_PHOTO_URI`)
- **Hike.java** - Line 14 (`photoUri` field)

## Error Handling Strategy

All image loading operations now use this pattern:

```java
try {
    // Try to take/retake permission
    try {
        getContentResolver().takePersistableUriPermission(uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION);
    } catch (SecurityException e) {
        // Permission might not be grantable
    }

    // Load the image
    imageView.setImageURI(uri);
    imageView.setVisibility(View.VISIBLE);

} catch (Exception e) {
    // Graceful fallback
    Toast.makeText(context, "Could not load image", Toast.LENGTH_SHORT).show();
    imageView.setVisibility(View.GONE);
}
```

This ensures:
- ✅ App never crashes due to invalid URIs
- ✅ User gets helpful feedback
- ✅ App continues to function even if photos unavailable

## Testing Recommendations

1. **Fresh Photo** - Add new hike with photo → Edit → Should work ✅
2. **Old Photo** - Edit hike created before permission fix → Graceful fallback ✅
3. **Deleted Photo** - Delete source image → App shows placeholder ✅
4. **App Restart** - Close app → Reopen → Photos still visible ✅

## Future Improvements

### Option A: Copy Images to App Private Storage
```java
// Copy image to app's internal storage
File privateFile = new File(getFilesDir(), "hike_photo_" + hikeId + ".jpg");
// Copy from URI to privateFile
// Store privateFile.getAbsolutePath() in database
```

**Pros:** Full control, images survive source deletion
**Cons:** Uses more storage, need cleanup on delete

### Option B: Use Glide Library
```java
Glide.with(context)
     .load(photoUri)
     .placeholder(R.drawable.placeholder)
     .error(R.drawable.error_image)
     .into(imageView);
```

**Pros:** Better caching, error handling, performance
**Cons:** Additional dependency

## Summary

The current URI-based approach is efficient and follows Android best practices. Recent fixes ensure robust error handling so the app won't crash even if image URIs become invalid. The key improvement is taking **persistable URI permissions** immediately after photo selection and gracefully handling any permission failures.
