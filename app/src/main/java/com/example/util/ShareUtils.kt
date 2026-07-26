package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import java.io.File

object ShareUtils {

    /**
     * Shares either the application APK file or a game invitation link via Android Share Intent.
     */
    fun shareApp(context: Context, language: AppLanguage) {
        val shareMessage = if (language == AppLanguage.PORTUGUESE) {
            "🕵️‍♂️ Venha jogar IMPOSTOR PARTY comigo! O jogo de suspense e disfarce social perfeito para a galera. Baixe o APK no link ou receba o arquivo!"
        } else {
            "🕵️‍♂️ Come play IMPOSTOR PARTY with me! The ultimate party game of deception and word hints for friends!"
        }

        try {
            // Attempt to find the installed APK file to share directly
            val appInfo = context.applicationInfo
            val apkFile = File(appInfo.publicSourceDir)

            if (apkFile.exists()) {
                val apkUri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )

                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, apkUri)
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                val chooser = Intent.createChooser(
                    intent,
                    if (language == AppLanguage.PORTUGUESE) "Compartilhar Impostor Party" else "Share Impostor Party"
                )
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
                return
            }
        } catch (e: Exception) {
            // Fallback to text message share if APK direct URI sharing fails
            e.printStackTrace()
        }

        // Fallback text intent
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareMessage)
        }
        val chooser = Intent.createChooser(
            textIntent,
            if (language == AppLanguage.PORTUGUESE) "Compartilhar Impostor Party" else "Share Impostor Party"
        )
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
