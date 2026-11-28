package me.bumiller.ddcmp.ui.common

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import io.github.vinceglb.filekit.AndroidFile
import io.github.vinceglb.filekit.PlatformFile
import me.bumiller.ddcmp.common.captureException
import org.koin.core.context.GlobalContext

public actual fun viewFile(
    file: PlatformFile,
    mimeType: String
): Boolean {
    val context = GlobalContext.get().get<Context>()

    val fileUri = when (file.androidFile) {
        is AndroidFile.FileWrapper -> {
            val file = (file.androidFile as AndroidFile.FileWrapper).file
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

        is AndroidFile.UriWrapper -> (file.androidFile as AndroidFile.UriWrapper).uri
    }

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(fileUri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    return try {
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        captureException(e)
        println("WARNING: Was not able to view file $file with mime-type $mimeType.")
        e.printStackTrace()
        return false
    }
}