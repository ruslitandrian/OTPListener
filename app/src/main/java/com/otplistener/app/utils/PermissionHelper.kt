package com.otplistener.app.utils

import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object PermissionHelper {
    
    /**
     * 獲取所需的權限列表
     */
    fun getRequiredPermissions(): List<String> {
        val permissions = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )
        
        // Android 13+ 需要額外的通知權限
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        return permissions
    }
    
    /**
     * 檢查是否已授予所有必需權限
     */
    fun hasAllPermissions(context: Context): Boolean {
        return getRequiredPermissions().all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * 獲取缺失的權限
     */
    fun getMissingPermissions(context: Context): List<String> {
        return getRequiredPermissions().filter { permission ->
            ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
        }
    }
    
    /**
     * 檢查特定權限是否已授予
     */
    fun hasPermission(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * 檢查簡訊權限
     */
    fun hasSmsPermissions(context: Context): Boolean {
        return hasPermission(context, Manifest.permission.RECEIVE_SMS) &&
                hasPermission(context, Manifest.permission.READ_SMS)
    }
    
    /**
     * 檢查通知權限（Android 13+）
     */
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            true // 舊版本不需要此權限
        }
    }
    
    /**
     * 檢查服務是否正在運行
     */
    fun isServiceRunning(context: Context, serviceClass: Class<*>): Boolean {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        
        @Suppress("DEPRECATION")
        for (service in activityManager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }
    
    /**
     * 獲取權限說明文本
     */
    fun getPermissionDescription(permission: String): String {
        return when (permission) {
            Manifest.permission.RECEIVE_SMS -> "接收簡訊權限 - 用於監聽新收到的簡訊"
            Manifest.permission.READ_SMS -> "讀取簡訊權限 - 用於提取簡訊中的 OTP 驗證碼"
            Manifest.permission.POST_NOTIFICATIONS -> "通知權限 - 用於顯示 OTP 通知"
            else -> "未知權限"
        }
    }
    
    /**
     * 檢查是否為默認簡訊應用（某些功能可能需要）
     */
    fun isDefaultSmsApp(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            val defaultSmsPackage = android.provider.Telephony.Sms.getDefaultSmsPackage(context)
            context.packageName == defaultSmsPackage
        } else {
            true // 舊版本不需要檢查
        }
    }
    
    /**
     * 獲取權限狀態摘要
     */
    fun getPermissionSummary(context: Context): String {
        val missingPermissions = getMissingPermissions(context)
        
        return when {
            missingPermissions.isEmpty() -> "所有權限已授予 ✓"
            missingPermissions.size == 1 -> "缺少 1 個權限"
            else -> "缺少 ${missingPermissions.size} 個權限"
        }
    }
}
