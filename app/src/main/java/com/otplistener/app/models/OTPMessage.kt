package com.otplistener.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.text.SimpleDateFormat
import java.util.*

@Parcelize
data class OTPMessage(
    val id: Long = System.currentTimeMillis(),
    val otp: String,
    val sender: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val confidence: Int = 0,
    val isUsed: Boolean = false,
    val expiryTime: Long = timestamp + (5 * 60 * 1000) // 5分鐘後過期
) : Parcelable {
    
    /**
     * 格式化時間戳為可讀格式
     */
    fun getFormattedTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * 格式化日期為可讀格式
     */
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * 獲取完整的日期時間格式
     */
    fun getFormattedDateTime(): String {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * 檢查 OTP 是否已過期
     */
    fun isExpired(): Boolean {
        return System.currentTimeMillis() > expiryTime
    }
    
    /**
     * 獲取剩餘有效時間（秒）
     */
    fun getRemainingTimeSeconds(): Long {
        val remaining = (expiryTime - System.currentTimeMillis()) / 1000
        return maxOf(0, remaining)
    }
    
    /**
     * 獲取置信度描述
     */
    fun getConfidenceDescription(): String {
        return when {
            confidence >= 80 -> "高"
            confidence >= 60 -> "中"
            confidence >= 40 -> "低"
            else -> "很低"
        }
    }
    
    /**
     * 獲取發送者顯示名稱（截短過長的發送者名稱）
     */
    fun getDisplaySender(): String {
        return if (sender.length > 20) {
            "${sender.take(17)}..."
        } else {
            sender
        }
    }
    
    /**
     * 獲取消息預覽（截短過長的消息）
     */
    fun getMessagePreview(): String {
        return if (message.length > 50) {
            "${message.take(47)}..."
        } else {
            message
        }
    }
    
    /**
     * 複製此 OTP 消息並標記為已使用
     */
    fun markAsUsed(): OTPMessage {
        return this.copy(isUsed = true)
    }
    
    companion object {
        /**
         * 創建測試用的 OTP 消息
         */
        fun createTestMessage(otp: String = "123456"): OTPMessage {
            return OTPMessage(
                otp = otp,
                sender = "測試銀行",
                message = "您的驗證碼是：$otp，請在5分鐘內使用。",
                confidence = 85
            )
        }
    }
}