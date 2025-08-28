package com.otplistener.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.otplistener.app.adapters.OTPHistoryAdapter
import com.otplistener.app.databinding.ActivityMainBinding
import com.otplistener.app.models.OTPMessage
import com.otplistener.app.services.OTPListenerService
import com.otplistener.app.utils.PermissionHelper

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var otpAdapter: OTPHistoryAdapter
    private val otpHistory = mutableListOf<OTPMessage>()
    
    // 權限請求啟動器
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startOTPService()
            updateServiceStatus(true)
        } else {
            showPermissionDeniedMessage()
        }
    }
    
    // OTP 接收廣播接收器
    private val otpReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == OTPListenerService.ACTION_OTP_RECEIVED) {
                val otpMessage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(OTPListenerService.EXTRA_OTP_MESSAGE, OTPMessage::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(OTPListenerService.EXTRA_OTP_MESSAGE)
                }
                
                otpMessage?.let { addOTPToHistory(it) }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupUI()
        setupRecyclerView()
        checkPermissionsAndStart()
        
        // 處理從通知點擊進入的情況
        handleNotificationIntent(intent)
    }
    
    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }
    
    override fun onResume() {
        super.onResume()
        registerOTPReceiver()
        updateServiceStatus(isServiceRunning())
    }
    
    override fun onPause() {
        super.onPause()
        unregisterOTPReceiver()
    }
    
    private fun setupUI() {
        binding.apply {
            // 設置標題
            toolbarTitle.text = "OTP 監聽器"
            
            // 開始/停止服務按鈕
            btnToggleService.setOnClickListener {
                if (isServiceRunning()) {
                    stopOTPService()
                } else {
                    checkPermissionsAndStart()
                }
            }
            
            // 清除歷史記錄按鈕
            btnClearHistory.setOnClickListener {
                clearOTPHistory()
            }
            
            // 權限設置按鈕
            btnPermissions.setOnClickListener {
                requestPermissions()
            }
            
            // 測試按鈕（用於開發測試）
            btnTest.setOnClickListener {
                addTestOTP()
            }
        }
    }
    
    private fun setupRecyclerView() {
        otpAdapter = OTPHistoryAdapter(otpHistory) { otpMessage ->
            // 點擊 OTP 項目時複製到剪貼板
            copyOTPToClipboard(otpMessage)
        }
        
        binding.recyclerViewOtpHistory.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = otpAdapter
        }
    }
    
    private fun checkPermissionsAndStart() {
        val requiredPermissions = PermissionHelper.getRequiredPermissions()
        val missingPermissions = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (missingPermissions.isEmpty()) {
            startOTPService()
        } else {
            val permissionNames = missingPermissions.joinToString(", ") { permission ->
                when (permission) {
                    Manifest.permission.RECEIVE_SMS -> "接收簡訊"
                    Manifest.permission.READ_SMS -> "讀取簡訊"
                    Manifest.permission.POST_NOTIFICATIONS -> "顯示通知"
                    else -> permission
                }
            }
            Toast.makeText(this, "需要以下權限：$permissionNames", Toast.LENGTH_LONG).show()
            requestPermissions()
        }
    }
    
    private fun requestPermissions() {
        val permissions = PermissionHelper.getRequiredPermissions()
        permissionLauncher.launch(permissions.toTypedArray())
    }
    
    private fun startOTPService() {
        try {
            val serviceIntent = Intent(this, OTPListenerService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            
            // 延遲檢查服務狀態
            binding.root.postDelayed({
                updateServiceStatus(isServiceRunning())
            }, 1000)
            
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to start OTP service", e)
            Toast.makeText(this, "服務啟動失敗：${e.message}", Toast.LENGTH_LONG).show()
            updateServiceStatus(false)
        }
    }
    
    private fun stopOTPService() {
        val serviceIntent = Intent(this, OTPListenerService::class.java)
        stopService(serviceIntent)
        updateServiceStatus(false)
    }
    
    private fun isServiceRunning(): Boolean {
        return PermissionHelper.isServiceRunning(this, OTPListenerService::class.java)
    }
    
    private fun updateServiceStatus(isRunning: Boolean) {
        binding.apply {
            if (isRunning) {
                textServiceStatus.text = "服務狀態：運行中"
                textServiceStatus.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.holo_green_dark))
                btnToggleService.text = "停止服務"
            } else {
                textServiceStatus.text = "服務狀態：已停止"
                textServiceStatus.setTextColor(ContextCompat.getColor(this@MainActivity, android.R.color.holo_red_dark))
                btnToggleService.text = "開始服務"
            }
        }
    }
    
    private fun registerOTPReceiver() {
        val filter = IntentFilter(OTPListenerService.ACTION_OTP_RECEIVED)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(otpReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(otpReceiver, filter)
        }
    }
    
    private fun unregisterOTPReceiver() {
        try {
            unregisterReceiver(otpReceiver)
        } catch (e: IllegalArgumentException) {
            // 接收器未註冊，忽略錯誤
        }
    }
    
    private fun addOTPToHistory(otpMessage: OTPMessage) {
        runOnUiThread {
            otpHistory.add(0, otpMessage)
            
            // 限制歷史記錄數量
            if (otpHistory.size > 50) {
                otpHistory.removeAt(otpHistory.size - 1)
            }
            
            otpAdapter.notifyItemInserted(0)
            binding.recyclerViewOtpHistory.scrollToPosition(0)
            
            // 更新統計信息
            updateStatistics()
        }
    }
    
    private fun clearOTPHistory() {
        otpHistory.clear()
        otpAdapter.notifyDataSetChanged()
        updateStatistics()
        Toast.makeText(this, "歷史記錄已清除", Toast.LENGTH_SHORT).show()
    }
    
    private fun updateStatistics() {
        binding.textOtpCount.text = "已接收 OTP：${otpHistory.size} 個"
    }
    
    private fun copyOTPToClipboard(otpMessage: OTPMessage) {
        val clipboardManager = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clipData = android.content.ClipData.newPlainText("OTP", otpMessage.otp)
        clipboardManager.setPrimaryClip(clipData)
        
        Toast.makeText(this, "OTP ${otpMessage.otp} 已複製", Toast.LENGTH_SHORT).show()
    }
    
    private fun addTestOTP() {
        val testOTP = OTPMessage.createTestMessage("${(1000..9999).random()}")
        addOTPToHistory(testOTP)
    }
    
    private fun handleNotificationIntent(intent: Intent?) {
        intent?.let {
            val otpMessage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getParcelableExtra(OTPListenerService.EXTRA_OTP_MESSAGE, OTPMessage::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelableExtra<OTPMessage>(OTPListenerService.EXTRA_OTP_MESSAGE)
            }
            
            otpMessage?.let { otp ->
                // 高亮顯示該 OTP 或執行其他操作
                copyOTPToClipboard(otp)
            }
        }
    }
    
    private fun showPermissionDeniedMessage() {
        Toast.makeText(
            this,
            "需要簡訊權限才能監聽 OTP，請在設置中手動授權",
            Toast.LENGTH_LONG
        ).show()
    }
}
