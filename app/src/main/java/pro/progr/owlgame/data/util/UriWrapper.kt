package pro.progr.owlgame.data.util

import android.content.Context
import android.net.Uri
import java.io.File

class UriWrapper(val uri: Uri) {
    constructor(resource: Int, context: Context)
            : this(
        Uri.parse(
        "android.resource://${context.packageName}/drawable/" +
                context.resources.getResourceEntryName(resource)))

    constructor(resource: String) : this(
        if (Uri.parse(resource).scheme != null) Uri.parse(resource)
        else Uri.fromFile(File(resource))
    )
}
