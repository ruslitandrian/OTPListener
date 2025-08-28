package com.otplistener.app.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import com.otplistener.app.services.OTPListenerService
import com.otplistener.app.utils.OTPExtractor
import com.otplistener.app.models.OTPMessage

class SmsReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "SmsReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "SMS received")
        
        if (Telephony.Sms.Intents.SMS_RECEIVED_ACTION == intent.action) {
            val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            
            for (smsMessage in smsMessages) {
                processSmsMessage(context, smsMessage)
            }
        }
    }

    private fun processSmsMessage(context: Context, smsMessage: SmsMessage) {
        val messageBody = smsMessage.messageBody
        val sender = smsMessage.displayOriginatingAddress
        val timestamp = smsMessage.timestampMillis
        
        Log.d(TAG, "Processing SMS from: $sender")
        Log.d(TAG, "Message body: $messageBody")
        
        // 提取 OTP
        val otpCode = OTPExtractor.extractOTP(messageBody)
        
        if (otpCode != null) {
            Log.d(TAG, "OTP extracted: $otpCode")
            
            val otpMessage = OTPMessage(
                otp = otpCode,
                sender = sender ?: "Unknown",
                message = messageBody,
                timestamp = timestamp
            )
            
            // 啟動 OTP 監聽服務來處理 OTP
            val serviceIntent = Intent(context, OTPListenerService::class.java).apply {
                action = OTPListenerService.ACTION_NEW_OTP
                putExtra(OTPListenerService.EXTRA_OTP_MESSAGE, otpMessage)
            }
            
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start OTP service", e)
                // 備用方案：直接廣播 OTP
                broadcastOTP(context, otpMessage)
            }
        } else {
            Log.d(TAG, "No OTP found in message")
        }
    }
    
    private fun broadcastOTP(context: Context, otpMessage: OTPMessage) {
        val broadcastIntent = Intent(OTPListenerService.ACTION_OTP_RECEIVED).apply {
            putExtra(OTPListenerService.EXTRA_OTP_MESSAGE, otpMessage)
        }
        context.sendBroadcast(broadcastIntent)
    }
}
