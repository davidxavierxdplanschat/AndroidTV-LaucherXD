package br.com.xdplans.launcher

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings

class DefaultHome(private val context: Context) {
    private fun availableRole() = if (Build.VERSION.SDK_INT >= 29) runCatching {
        context.getSystemService(RoleManager::class.java)
            ?.takeIf { it.isRoleAvailable(RoleManager.ROLE_HOME) }
    }.getOrNull() else null

    @Suppress("DEPRECATION")
    fun isDefault(): Boolean {
        if (Build.VERSION.SDK_INT >= 29) {
            runCatching { availableRole()?.isRoleHeld(RoleManager.ROLE_HOME) }
                .getOrNull()?.let { return it }
        }
        return routesToXd()
    }

    @Suppress("DEPRECATION")
    fun routesToXd(): Boolean {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return runCatching {
            context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
                ?.activityInfo?.packageName == context.packageName
        }.getOrDefault(false)
    }

    // Só tenta outra tela se a anterior não abriu. Cancelar é uma escolha válida.
    fun request(launch: (Intent) -> Unit): Boolean {
        if (Build.VERSION.SDK_INT >= 29) {
            val request = runCatching {
                availableRole()?.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }.getOrNull()
            if (request != null && runCatching { launch(request) }.isSuccess) return true
        }
        return listOf(Settings.ACTION_HOME_SETTINGS, Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
            .any { action -> runCatching { launch(Intent(action)) }.isSuccess }
    }
}
