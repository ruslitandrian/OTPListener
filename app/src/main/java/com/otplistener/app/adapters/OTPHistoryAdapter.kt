package com.otplistener.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.otplistener.app.R
import com.otplistener.app.databinding.ItemOtpHistoryBinding
import com.otplistener.app.models.OTPMessage

class OTPHistoryAdapter(
    private val otpList: List<OTPMessage>,
    private val onItemClick: (OTPMessage) -> Unit
) : RecyclerView.Adapter<OTPHistoryAdapter.OTPViewHolder>() {
    
    class OTPViewHolder(
        private val binding: ItemOtpHistoryBinding,
        private val onItemClick: (OTPMessage) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(otpMessage: OTPMessage) {
            binding.apply {
                // 設置 OTP 代碼
                textOtpCode.text = otpMessage.otp
                
                // 設置發送者
                textSender.text = otpMessage.getDisplaySender()
                
                // 設置時間
                textTime.text = otpMessage.getFormattedTime()
                
                // 設置消息預覽
                textMessage.text = otpMessage.getMessagePreview()
                
                // 設置置信度
                textConfidence.text = "置信度: ${otpMessage.getConfidenceDescription()}"
                
                // 根據置信度設置顏色
                val confidenceColor = when {
                    otpMessage.confidence >= 80 -> ContextCompat.getColor(root.context, android.R.color.holo_green_dark)
                    otpMessage.confidence >= 60 -> ContextCompat.getColor(root.context, android.R.color.holo_orange_dark)
                    else -> ContextCompat.getColor(root.context, android.R.color.holo_red_dark)
                }
                textConfidence.setTextColor(confidenceColor)
                
                // 設置過期狀態
                if (otpMessage.isExpired()) {
                    textOtpCode.alpha = 0.5f
                    textExpired.text = "已過期"
                    textExpired.setTextColor(ContextCompat.getColor(root.context, android.R.color.holo_red_dark))
                } else {
                    textOtpCode.alpha = 1.0f
                    val remainingSeconds = otpMessage.getRemainingTimeSeconds()
                    textExpired.text = "剩餘 ${remainingSeconds}s"
                    textExpired.setTextColor(ContextCompat.getColor(root.context, android.R.color.darker_gray))
                }
                
                // 設置已使用狀態
                if (otpMessage.isUsed) {
                    cardView.alpha = 0.6f
                    textUsed.text = "已使用"
                    textUsed.setTextColor(ContextCompat.getColor(root.context, android.R.color.holo_blue_dark))
                } else {
                    cardView.alpha = 1.0f
                    textUsed.text = ""
                }
                
                // 設置點擊事件
                root.setOnClickListener {
                    if (!otpMessage.isExpired() && !otpMessage.isUsed) {
                        onItemClick(otpMessage)
                    }
                }
                
                // 長按顯示完整消息
                root.setOnLongClickListener {
                    showFullMessage(otpMessage)
                    true
                }
            }
        }
        
        private fun showFullMessage(otpMessage: OTPMessage) {
            // 這裡可以實現顯示完整消息的對話框
            // 暫時使用 Toast 顯示
            android.widget.Toast.makeText(
                binding.root.context,
                "完整消息：${otpMessage.message}",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OTPViewHolder {
        val binding = ItemOtpHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return OTPViewHolder(binding, onItemClick)
    }
    
    override fun onBindViewHolder(holder: OTPViewHolder, position: Int) {
        holder.bind(otpList[position])
    }
    
    override fun getItemCount(): Int = otpList.size
}
