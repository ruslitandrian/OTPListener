package com.otplistener.app.receivers

import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.otplistener.app.models.OTPMessage
import com.otplistener.app.services.OTPListenerService

class OTPActionReceiver : BroadcastReceiver() {
    
    companion object {
        const val ACTION_COPY_OTP = "com.otplistener.app.COPY_OTP"
        const val ACTION_MARK_USED = "com.otplistener.app.MARK_USED"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        val otpMessage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(OTPListenerService.EXTRA_OTP_MESSAGE, OTPMessage::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<OTPMessage>(OTPListenerService.EXTRA_OTP_MESSAGE)
        }
        
        when (intent.action) {
            ACTION_COPY_OTP -> {
                otpMessage?.let { copyOTPToClipboard(context, it) }
            }
            ACTION_MARK_USED -> {
                otpMessage?.let { markOTPAsUsed(context, it) }
            }
        }
    }
    
    private fun copyOTPToClipboard(context: Context, otpMessage: OTPMessage) {
        val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("OTP", otpMessage.otp)
        clipboardManager.setPrimaryClip(clipData)
        
        Toast.makeText(context, "OTP ${otpMessage.otp} 已複製到剪貼板", Toast.LENGTH_SHORT).show()
    }
    
    private fun markOTPAsUsed(context: Context, otpMessage: OTPMessage) {
        // 這裡可以實現標記 OTP 為已使用的邏輯
        Toast.makeText(context, "OTP ${otpMessage.otp} 已標記為已使用", Toast.LENGTH_SHORT).show()
    }
}
