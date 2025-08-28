# OTP Listener Usage Guide

## Quick Start

### 1. Build APK

#### Using Windows Batch File (Recommended)
```cmd
# Execute in project root directory
build.bat
```

#### Using Gradle Commands
```bash
# Clean project
./gradlew clean

# Build debug version
./gradlew assembleDebug

# Build release version
./gradlew assembleRelease
```

### 2. Install APK

#### Direct Installation to Connected Device
```bash
./gradlew installDebug
```

#### Manual Installation
1. Locate the generated APK file: `app/build/outputs/apk/debug/app-debug.apk`
2. Transfer APK to Android device
3. Enable "Unknown Sources" installation on device
4. Tap APK file to install

### 3. Initial Setup

1. **Launch Application**
   - Find "OTP Listener" in application list
   - Tap icon to launch

2. **Grant Permissions**
   - Click "Permission Settings" button
   - Grant "Read SMS" permission
   - Grant "Receive SMS" permission
   - Android 13+ also requires "Notifications" permission

3. **Start Service**
   - Click "Start Service" button
   - Confirm service status shows "Running"
   - Service indicator will appear in notification bar

## Feature Usage

### Automatic OTP Detection

When you receive SMS containing OTP, the application will:

1. **Auto Detection**: Identify verification codes in SMS
2. **Display Notification**: Show OTP information in notification bar
3. **Record History**: Add OTP to history list
4. **Evaluate Confidence**: Display OTP recognition reliability

### Manual Operations

#### Copy OTP
- **Method 1**: Click "Copy" button in notification
- **Method 2**: Click OTP item in application
- **Method 3**: Click the notification itself

#### View History
- Scroll down in main interface to view all OTP records
- Each record displays:
  - OTP code
  - Sender information
  - Reception time
  - Confidence score
  - Remaining valid time

#### Clear History
- Click "Clear" button to delete all history records

#### Test Function
- Click "Test" button to generate mock OTP
- Used to verify application functionality is working properly

## Supported OTP Formats

### Chinese Formats
```
驗證碼：123456
您的驗證碼是：123456
密碼：1234
動態密碼：567890
交易密碼：1234
安全碼：5678
代碼：123456
```

### English Formats
```
Your verification code is: 123456
OTP: 1234
Code: 567890
Your code is 123456
Verification: 1234
Password: 5678
```

### Special Formats
```
[123456]
(1234)
{567890}
123456 (驗證碼)
Code 123456
```

## Troubleshooting

### Issue: Not Receiving OTP Notifications

**Possible Causes and Solutions:**

1. **Permissions Not Granted**
   - Check: Settings → Apps → OTP Listener → Permissions
   - Ensure "SMS" permission is enabled

2. **Service Not Running**
   - Check service status in application
   - Re-click "Start Service"

3. **Notifications Disabled**
   - Check: Settings → Notifications → OTP Listener
   - Ensure notifications are enabled

4. **SMS Format Not Supported**
   - Check if SMS content contains numeric verification code
   - Verify if it matches supported formats

### Issue: Inaccurate OTP Recognition

**Solutions:**

1. **Check Confidence Score**
   - OTP with confidence below 60% may be inaccurate
   - Manually check SMS content

2. **Verify Sender**
   - Confirm sender is a trusted service provider
   - Avoid spam SMS interference

3. **Format Optimization**
   - Recommend service providers use standard formats
   - Example: "驗證碼：123456"

### Issue: Application Battery Consumption

**Optimization Suggestions:**

1. **Check Background Apps**
   - Settings → Battery → Background App Refresh
   - Allow OTP Listener to run in background

2. **Battery Optimization**
   - Settings → Battery → Battery Optimization
   - Set OTP Listener to "Don't optimize"

3. **Monitor Usage**
   - Settings → Battery → Battery Usage
   - View OTP Listener battery consumption

## Security Recommendations

### Privacy Protection
- Application only processes SMS locally
- No data uploaded to servers
- OTP history records only saved on device

### Permission Management
- Only grant necessary permissions
- Regularly check permission settings
- Revoke permissions when not needed

### Data Security
- OTP automatically expires after 5 minutes
- Can manually clear history records
- Uninstalling application deletes all data

## Advanced Features

### Developer Options

If you are a developer, you can:

1. **View Logs**
   ```bash
   adb logcat | grep OTPListener
   ```

2. **Debug Mode**
   - Run in Android Studio
   - Set breakpoints for debugging

3. **Custom Configuration**
   - Modify regex patterns in `OTPExtractor.kt`
   - Adjust confidence calculation logic

### Integration with Other Applications

You can listen for OTP events through broadcast receivers:

```kotlin
val receiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == "com.otplistener.app.OTP_RECEIVED") {
            val otpMessage = intent.getParcelableExtra<OTPMessage>("otp_message")
            // Handle OTP
        }
    }
}
```

## Technical Support

If you encounter issues, please:

1. **Check Logs**: Use `adb logcat` to view error information
2. **Restart Application**: Completely close and restart
3. **Reinstall**: Uninstall and reinstall application
4. **Contact Developer**: Provide detailed error information and device model

---

**Developer**: Wu Rusli  
**Version**: 1.0.0  
**Update Date**: 2024-01-15
