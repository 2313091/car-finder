package uk.ac.chester.carfinder.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Looks after the photo files, which are kept in the app's private "photos" folder
class PhotoStore(context: Context) {

    private val appContext = context.applicationContext
    private val photosDir = File(appContext.filesDir, "photos")

    // Makes the file the camera will write the next photo into
    fun newPhotoFile(): File {
        photosDir.mkdirs()
        return File(photosDir, "spot_${System.currentTimeMillis()}.jpg")
    }

    // The address handed to the camera app. It gives access to this one file only.
    fun uriFor(file: File): Uri =
        FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)

    // Removes a photo that is no longer needed, for example when the camera was cancelled
    fun delete(path: String?) {
        if (path != null) {
            File(path).delete()
        }
    }
}
