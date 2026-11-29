package com.example.visionlensai;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Base64;
import android.widget.ImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public final class ImageUtils {

    private ImageUtils() {
    }

    public static int resolveDrawableId(String resName, int fallbackResId) {
        if (resName == null || resName.trim().isEmpty()) {
            return fallbackResId;
        }
        switch (resName.trim()) {
            case "tour_lake_como":
                return R.drawable.tour_lake_como;
            case "tour_amalfi_coast":
                return R.drawable.tour_amalfi_coast;
            case "tour_kyoto":
                return R.drawable.tour_kyoto;
            case "tour_santorini":
                return R.drawable.tour_santorini;
            case "tour_paris":
                return R.drawable.tour_paris;
            case "tour_istanbul":
                return R.drawable.tour_istanbul;
            case "tour_new_york":
                return R.drawable.tour_new_york;
            case "tour_london":
                return R.drawable.tour_london;
            case "app_logo":
                return R.drawable.app_logo;
            default:
                return fallbackResId;
        }
    }

    public static void loadTourImage(Context context, ImageView imageView, String imageUri, int imageResId, String imageResName) {
        if (imageView == null || context == null) {
            return;
        }
        if (imageUri != null && !imageUri.trim().isEmpty()) {
            String trimmed = imageUri.trim();
            File localFile = new File(trimmed);
            if (localFile.exists()) {
                Bitmap bitmap = decodeSampledFile(localFile.getAbsolutePath());
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
            try {
                Uri uri = Uri.parse(trimmed);
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is != null) {
                        Bitmap bitmap = BitmapFactory.decodeStream(is);
                        if (bitmap != null) {
                            imageView.setImageBitmap(bitmap);
                            return;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        int resolvedId = imageResId != 0 ? imageResId : resolveDrawableId(imageResName, R.drawable.app_logo);
        imageView.setImageResource(resolvedId != 0 ? resolvedId : R.drawable.app_logo);
    }

    public static void loadProfileImage(Context context, ImageView imageView, String profileImageUri) {
        if (imageView == null || context == null) {
            return;
        }
        if (profileImageUri != null && !profileImageUri.trim().isEmpty()) {
            String trimmed = profileImageUri.trim();
            File localFile = new File(trimmed);
            if (localFile.exists()) {
                Bitmap bitmap = decodeSampledFile(localFile.getAbsolutePath());
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
            try {
                Uri uri = Uri.parse(trimmed);
                try (InputStream is = context.getContentResolver().openInputStream(uri)) {
                    if (is != null) {
                        Bitmap bitmap = BitmapFactory.decodeStream(is);
                        if (bitmap != null) {
                            imageView.setImageBitmap(bitmap);
                            return;
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        imageView.setImageResource(R.drawable.app_logo);
    }

    public static String savePickedImageToInternalStorage(Context context, Uri sourceUri, String prefix) {
        if (context == null || sourceUri == null) {
            return "";
        }
        try {
            File dir = new File(context.getFilesDir(), "tour_images");
            if (!dir.exists() && !dir.mkdirs()) {
                return sourceUri.toString();
            }

            int rotationDegrees = getExifRotationDegrees(context, sourceUri);

            Bitmap bitmap;
            try (InputStream is = context.getContentResolver().openInputStream(sourceUri)) {
                if (is == null) {
                    return sourceUri.toString();
                }
                bitmap = BitmapFactory.decodeStream(is);
            }
            if (bitmap == null) {
                return sourceUri.toString();
            }

            if (rotationDegrees != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(rotationDegrees);
                Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
                if (rotated != bitmap) {
                    bitmap.recycle();
                }
                bitmap = rotated;
            }

            Bitmap scaled = scaleDownBitmap(bitmap);
            File outFile = new File(dir, prefix + "_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos);
                fos.flush();
            }
            if (scaled != bitmap) {
                bitmap.recycle();
            }
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return sourceUri.toString();
        }
    }

    public static String encodeLocalImageToBase64(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return "";
        }
        try {
            File file = new File(filePath.trim());
            if (!file.exists()) {
                return "";
            }
            Bitmap bitmap = decodeSampledFile(file.getAbsolutePath());
            if (bitmap == null) {
                return "";
            }
            int maxDim = 360;
            int w = bitmap.getWidth();
            int h = bitmap.getHeight();
            Bitmap scaled = bitmap;
            if (w > maxDim || h > maxDim) {
                float ratio = Math.min((float) maxDim / w, (float) maxDim / h);
                scaled = Bitmap.createScaledBitmap(bitmap, Math.max(1, Math.round(w * ratio)), Math.max(1, Math.round(h * ratio)), true);
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 60, baos);
            if (scaled != bitmap) {
                scaled.recycle();
            }
            bitmap.recycle();
            String encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
            return encoded.length() <= 180_000 ? encoded : "";
        } catch (Exception e) {
            return "";
        }
    }

    public static String saveBase64ImageToInternalStorage(Context context, String base64, String prefix, String key) {
        if (context == null || base64 == null || base64.trim().isEmpty()) {
            return "";
        }
        try {
            File dir = new File(context.getFilesDir(), "tour_images");
            if (!dir.exists() && !dir.mkdirs()) {
                return "";
            }
            String safeKey = key != null ? key.replaceAll("[^a-zA-Z0-9._-]", "_") : String.valueOf(System.currentTimeMillis());
            File outFile = new File(dir, prefix + "_remote_" + safeKey + ".jpg");
            byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(bytes);
                fos.flush();
            }
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return "";
        }
    }

    private static int getExifRotationDegrees(Context context, Uri sourceUri) {
        try (InputStream is = context.getContentResolver().openInputStream(sourceUri)) {
            if (is == null) {
                return 0;
            }
            ExifInterface exif = new ExifInterface(is);
            int orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (Exception e) {
            return 0;
        }
    }

    private static Bitmap scaleDownBitmap(Bitmap source) {
        int maxDimension = 1080;
        int width = source.getWidth();
        int height = source.getHeight();
        if (width <= maxDimension && height <= maxDimension) {
            return source;
        }
        float ratio = Math.min((float) maxDimension / width, (float) maxDimension / height);
        int newW = Math.max(1, Math.round(width * ratio));
        int newH = Math.max(1, Math.round(height * ratio));
        return Bitmap.createScaledBitmap(source, newW, newH, true);
    }

    private static Bitmap decodeSampledFile(String path) {
        int reqWidth = 800;
        int reqHeight = 600;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, options);

        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;
        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        options.inSampleSize = inSampleSize;
        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeFile(path, options);
    }
}
