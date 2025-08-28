package com.otplistener.app.services

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.otplistener.app.MainActivity
import com.otplistener.app.R
import com.otplistener.app.models.OTPMessage
import com.otplistener.app.receivers.OTPActionReceiver
import com.otplistener.app.utils.OTPExtractor
import kotlinx.coroutines.*

class OTPListenerService : Service() {
    
    companion object {
        private const val TAG = "OTPListenerService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "OTP_LISTENER_CHANNEL"
        
        const val ACTION_NEW_OTP = "com.otplistener.app.NEW_OTP"
        const val ACTION_OTP_RECEIVED = "com.otplistener.app.OTP_RECEIVED"
        const val EXTRA_OTP_MESSAGE = "otp_message"
    }
    
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val otpHistory = mutableListOf<OTPMessage>()
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "OTP Listener Service created")
        createNotificationChannel()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service started with action: ${intent?.action}")
        
        try {
            // 立即啟動前台服務
            startForeground(NOTIFICATION_ID, createForegroundNotification())
            
            when (intent?.action) {
                ACTION_NEW_OTP -> {
                    val otpMessage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(EXTRA_OTP_MESSAGE, OTPMessage::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(EXTRA_OTP_MESSAGE)
                    }
                    
                    otpMessage?.let { handleNewOTP(it) }
                }
                else -> {
                    Log.d(TAG, "Service started normally")
                }
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Error starting foreground service", e)
        }
        
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Log.d(TAG, "OTP Listener Service destroyed")
    }
    
    private fun handleNewOTP(otpMessage: OTPMessage) {
        Log.d(TAG, "Handling new OTP: ${otpMessage.otp}")
        
        // 計算置信度
        val confidence = OTPExtractor.getOTPConfidence(
            otpMessage.message, 
            otpMessage.sender, 
            otpMessage.otp
        )
        
        val enhancedOTPMessage = otpMessage.copy(confidence = confidence)
        
        // 添加到歷史記錄
        addToHistory(enhancedOTPMessage)
        
        // 顯示 OTP 通知
        showOTPNotification(enhancedOTPMessage)
        
        // 廣播 OTP 接收事件
        broadcastOTPReceived(enhancedOTPMessage)
        
        // 自動清理過期的 OTP
        cleanupExpiredOTPs()
    }
    
    private fun addToHistory(otpMessage: OTPMessage) {
        synchronized(otpHistory) {
            otpHistory.add(0, otpMessage) // 添加到列表開頭
            
            // 限制歷史記錄數量
            if (otpHistory.size > 50) {
                otpHistory.removeAt(otpHistory.size - 1)
            }
        }
    }
    
    private fun showOTPNotification(otpMessage: OTPMessage) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // 創建點擊意圖
        val clickIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OTP_MESSAGE, otpMessage)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 
            otpMessage.id.toInt(),
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        // 創建複製 OTP 的動作
        val copyIntent = Intent(this, OTPActionReceiver::class.java).apply {
            action = OTPActionReceiver.ACTION_COPY_OTP
            putExtra(EXTRA_OTP_MESSAGE, otpMessage)
        }
        
        val copyPendingIntent = PendingIntent.getBroadcast(
            this,
            otpMessage.id.toInt() + 1000,
            copyIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("收到新的 OTP 驗證碼")
            .setContentText("${otpMessage.otp} - 來自 ${otpMessage.getDisplaySender()}")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("驗證碼：${otpMessage.otp}\n發送者：${otpMessage.sender}\n置信度：${otpMessage.getConfidenceDescription()}"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.ic_copy, "複製", copyPendingIntent)
            .setTimeoutAfter(5 * 60 * 1000) // 5分鐘後自動消失
            .build()
        
        notificationManager.notify(otpMessage.id.toInt(), notification)
    }
    
    private fun broadcastOTPReceived(otpMessage: OTPMessage) {
        val broadcastIntent = Intent(ACTION_OTP_RECEIVED).apply {
            putExtra(EXTRA_OTP_MESSAGE, otpMessage)
        }
        sendBroadcast(broadcastIntent)
    }
    
    private fun cleanupExpiredOTPs() {
        serviceScope.launch {
            synchronized(otpHistory) {
                val currentTime = System.currentTimeMillis()
                otpHistory.removeAll { it.expiryTime < currentTime }
            }
        }
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "OTP 監聽服務",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "用於顯示接收到的 OTP 驗證碼"
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createForegroundNotification(): Notification {
        val clickIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("OTP 監聽器運行中")
            .setContentText("正在監聽簡訊中的 OTP 驗證碼")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
    
    /**
     * 獲取 OTP 歷史記錄
     */
    fun getOTPHistory(): List<OTPMessage> {
        return synchronized(otpHistory) {
            otpHistory.toList()
        }
    }
    
    /**
     * 清除 OTP 歷史記錄
     */
    fun clearOTPHistory() {
        synchronized(otpHistory) {
            otpHistory.clear()
        }
    }
}
