package com.otplistener.app.utils

import java.util.regex.Pattern

object OTPExtractor {
    
    // 各種 OTP 正則表達式模式
    private val OTP_PATTERNS = listOf(
        // 標準數字 OTP (4-8位)
        Pattern.compile("\\b\\d{4,8}\\b"),
        
        // 包含 "驗證碼" 或 "verification code" 的模式
        Pattern.compile("(?:驗證碼|verification code|verify code|code)[：:\\s]*([\\d]{4,8})", Pattern.CASE_INSENSITIVE),
        
        // 包含 "OTP" 的模式
        Pattern.compile("(?:otp|one.time.password)[：:\\s]*([\\d]{4,8})", Pattern.CASE_INSENSITIVE),
        
        // 包含 "密碼" 的模式
        Pattern.compile("(?:密碼|password)[：:\\s]*([\\d]{4,8})", Pattern.CASE_INSENSITIVE),
        
        // 包含 "代碼" 的模式
        Pattern.compile("(?:代碼|code)[：:\\s]*([\\d]{4,8})", Pattern.CASE_INSENSITIVE),
        
        // 銀行常用格式
        Pattern.compile("(?:動態密碼|交易密碼|安全碼)[：:\\s]*([\\d]{4,8})", Pattern.CASE_INSENSITIVE),
        
        // 英文常見格式
        Pattern.compile("(?:your|the)\\s+(?:code|otp|verification)\\s+(?:is|:)\\s*([\\d]{4,8})", Pattern.CASE_INSENSITIVE),
        
        // 數字被特殊符號包圍
        Pattern.compile("[\\[\\(\\{]([\\d]{4,8})[\\]\\)\\}]"),
        
        // 混合字母數字的 OTP (較少見)
        Pattern.compile("\\b[A-Z0-9]{4,8}\\b")
    )
    
    // 常見的 OTP 發送者關鍵字
    private val OTP_SENDER_KEYWORDS = listOf(
        "bank", "銀行", "金融", "finance", "pay", "支付", "payment",
        "verify", "驗證", "security", "安全", "auth", "認證",
        "service", "服務", "system", "系統", "notification", "通知",
        "otp", "sms", "code", "代碼"
    )
    
    /**
     * 從簡訊內容中提取 OTP
     */
    fun extractOTP(messageBody: String): String? {
        if (messageBody.isBlank()) return null
        
        // 首先檢查是否可能包含 OTP 的簡訊
        if (!isPotentialOTPMessage(messageBody)) {
            return null
        }
        
        // 嘗試各種模式提取 OTP
        for (pattern in OTP_PATTERNS) {
            val matcher = pattern.matcher(messageBody)
            
            if (matcher.find()) {
                val extractedCode = if (matcher.groupCount() > 0) {
                    matcher.group(1) // 使用捕獲組
                } else {
                    matcher.group(0) // 使用整個匹配
                }
                
                // 驗證提取的代碼是否合理
                if (isValidOTP(extractedCode)) {
                    return extractedCode
                }
            }
        }
        
        return null
    }
    
    /**
     * 檢查簡訊是否可能包含 OTP
     */
    private fun isPotentialOTPMessage(message: String): Boolean {
        val lowerMessage = message.lowercase()
        
        // 檢查是否包含 OTP 相關關鍵字
        val otpKeywords = listOf(
            "otp", "驗證碼", "verification", "code", "密碼", "password",
            "代碼", "安全碼", "動態密碼", "交易密碼", "認證碼", "確認碼"
        )
        
        return otpKeywords.any { keyword ->
            lowerMessage.contains(keyword.lowercase())
        } || containsNumericSequence(message)
    }
    
    /**
     * 檢查是否包含數字序列
     */
    private fun containsNumericSequence(message: String): Boolean {
        return Pattern.compile("\\d{4,8}").matcher(message).find()
    }
    
    /**
     * 驗證提取的 OTP 是否有效
     */
    private fun isValidOTP(otp: String?): Boolean {
        if (otp.isNullOrBlank()) return false
        
        // 長度檢查 (4-8位)
        if (otp.length !in 4..8) return false
        
        // 檢查是否全為數字
        if (!otp.all { it.isDigit() }) {
            // 如果不全是數字，檢查是否為字母數字組合
            if (!otp.all { it.isLetterOrDigit() }) return false
        }
        
        // 排除一些明顯不是 OTP 的數字
        val invalidPatterns = listOf(
            "0000", "1111", "2222", "3333", "4444", 
            "5555", "6666", "7777", "8888", "9999",
            "1234", "4321", "0123", "9876"
        )
        
        return !invalidPatterns.contains(otp)
    }
    
    /**
     * 檢查發送者是否可能發送 OTP
     */
    fun isPotentialOTPSender(sender: String?): Boolean {
        if (sender.isNullOrBlank()) return false
        
        val lowerSender = sender.lowercase()
        
        return OTP_SENDER_KEYWORDS.any { keyword ->
            lowerSender.contains(keyword.lowercase())
        } || sender.matches(Regex("\\d+")) // 純數字發送者通常是系統
    }
    
    /**
     * 獲取 OTP 的置信度分數 (0-100)
     */
    fun getOTPConfidence(message: String, sender: String?, extractedOTP: String?): Int {
        if (extractedOTP == null) return 0
        
        var confidence = 50 // 基礎分數
        
        // 基於消息內容的置信度
        val lowerMessage = message.lowercase()
        if (lowerMessage.contains("驗證碼") || lowerMessage.contains("verification")) confidence += 20
        if (lowerMessage.contains("otp")) confidence += 15
        if (lowerMessage.contains("密碼") || lowerMessage.contains("password")) confidence += 10
        if (lowerMessage.contains("代碼") || lowerMessage.contains("code")) confidence += 10
        
        // 基於發送者的置信度
        if (isPotentialOTPSender(sender)) confidence += 15
        
        // 基於 OTP 格式的置信度
        when (extractedOTP.length) {
            6 -> confidence += 10 // 6位是最常見的
            4, 8 -> confidence += 5
        }
        
        return minOf(confidence, 100)
    }
}
