package com.example.parental

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.UserManager
import android.provider.Settings

data class DeviceSupervisionStatus(
    val familyLinkParentInstalled: Boolean,
    val familyLinkChildInstalled: Boolean,
    val digitalWellbeingInstalled: Boolean,
    val accountModificationRestricted: Boolean,
    val appControlRestricted: Boolean
) {
    val anyFamilyLinkInstalled: Boolean
        get() = familyLinkParentInstalled || familyLinkChildInstalled

    val anySystemRestrictionActive: Boolean
        get() = accountModificationRestricted || appControlRestricted
}

object FamilyLinkHelper {
    private const val PKG_FAMILY_LINK_PARENT = "com.google.android.apps.kids.familylink"
    private const val PKG_FAMILY_LINK_CHILD = "com.google.android.apps.kids.familylinkhelper"
    private const val PKG_DIGITAL_WELLBEING = "com.google.android.apps.wellbeing"

    fun inspectDeviceSupervision(context: Context): DeviceSupervisionStatus {
        val pm = context.packageManager
        val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager

        val accountRestricted = try {
            userManager?.hasUserRestriction(UserManager.DISALLOW_MODIFY_ACCOUNTS) == true
        } catch (_: Exception) {
            false
        }

        val appControlRestricted = try {
            userManager?.hasUserRestriction(UserManager.DISALLOW_APPS_CONTROL) == true
        } catch (_: Exception) {
            false
        }

        return DeviceSupervisionStatus(
            familyLinkParentInstalled = isPackageInstalled(pm, PKG_FAMILY_LINK_PARENT),
            familyLinkChildInstalled = isPackageInstalled(pm, PKG_FAMILY_LINK_CHILD),
            digitalWellbeingInstalled = isPackageInstalled(pm, PKG_DIGITAL_WELLBEING),
            accountModificationRestricted = accountRestricted,
            appControlRestricted = appControlRestricted
        )
    }

    fun openFamilyLink(context: Context) {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(PKG_FAMILY_LINK_PARENT)
            ?: pm.getLaunchIntentForPackage(PKG_FAMILY_LINK_CHILD)

        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(launchIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Fall through to Play Store
            }
        }

        val playStoreIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$PKG_FAMILY_LINK_PARENT")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(playStoreIntent)
        } catch (_: ActivityNotFoundException) {
            openParentalControlsSettings(context)
        }
    }

    fun openParentalControlsSettings(context: Context) {
        val pm = context.packageManager
        val wellbeingIntent = pm.getLaunchIntentForPackage(PKG_DIGITAL_WELLBEING)
        if (wellbeingIntent != null) {
            wellbeingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(wellbeingIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // Fall through to system settings
            }
        }

        val settingsIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(settingsIntent)
        } catch (_: ActivityNotFoundException) {
            // No settings activity available
        }
    }

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
