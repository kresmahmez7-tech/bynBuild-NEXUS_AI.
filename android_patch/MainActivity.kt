package com.karim.nexus_ai

import android.content.ComponentName
import android.content.pm.PackageManager
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val channelName = "nexus/icon"
    private val aliases = listOf("IconBlue", "IconPurple", "IconGreen", "IconGold", "IconRed")

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channelName)
            .setMethodCallHandler { call, result ->
                if (call.method == "setLauncherIcon") {
                    val alias = call.argument<String>("alias")
                    if (alias == null || alias !in aliases) {
                        result.error("INVALID_ICON", "Unknown launcher icon", null)
                    } else {
                        try {
                            val pm = packageManager
                            aliases.forEach { name ->
                                val component = ComponentName(packageName, "$packageName.$name")
                                pm.setComponentEnabledSetting(
                                    component,
                                    if (name == alias) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                                    else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                                    PackageManager.DONT_KILL_APP
                                )
                            }
                            result.success(true)
                        } catch (e: Exception) {
                            result.error("ICON_CHANGE_FAILED", e.message, null)
                        }
                    }
                } else result.notImplemented()
            }
    }
}
