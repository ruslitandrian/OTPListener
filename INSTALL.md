# OTP Listener Installation Guide

## System Requirements

- **Android Version**: Android 7.0 (API 24) or higher
- **Storage Space**: At least 10MB available space
- **RAM**: Recommended 2GB or higher
- **Permissions**: SMS reading permissions

## Installation Steps

### Method 1: Using Android Studio (Developers)

1. **Prepare Development Environment**
   ```bash
   # Ensure Android Studio and Android SDK are installed
   # Set ANDROID_HOME environment variable
   ```

2. **Clone or Download Project**
   ```bash
   # If using Git
   git clone <repository-url>
   cd OTPListener
   ```

3. **Build Project**
   ```bash
   # Windows
   gradlew.bat assembleDebug
   
   # Linux/Mac
   ./gradlew assembleDebug
   ```

4. **Install to Device**
   ```bash
   # Ensure device is connected and USB debugging is enabled
   gradlew.bat installDebug
   ```

### Method 2: Direct APK Installation (Users)

1. **Download APK**
   - Download `app-debug.apk` from release page
   - Or get from build output: `app/build/outputs/apk/debug/app-debug.apk`

2. **Enable Unknown Sources**
   - Android 8.0+: Settings → Security → Unknown Sources → Allow from this source
   - Android 7.x: Settings → Security → Unknown Sources ✓

3. **Install APK**
   - Use file manager to locate APK file
   - Tap the file to start installation
   - Follow prompts to complete installation

### Method 3: Using ADB (Advanced Users)

1. **Enable Developer Options**
   - Settings → About Phone → Tap Build Number 7 times
   - Go back to Settings → Developer Options → USB Debugging ✓

2. **Connect Device**
   ```bash
   # Check device connection
   adb devices
   ```

3. **Install APK**
   ```bash
   adb install app-debug.apk
   ```

## Initial Setup

### 1. Grant Permissions

After launching the application:

1. **Click "Permission Settings"**
2. **Grant the following permissions:**
   - ✅ SMS (Messages)
   - ✅ Notifications (Android 13+)

### 2. Start Service

1. **Click "Start Service"**
2. **Confirm status shows "Running"**
3. **Service indicator will appear in notification bar**

### 3. Test Functionality

1. **Click "Test" button**
2. **Confirm test OTP appears**
3. **Click OTP to test copy functionality**

## Permission Details

### Required Permissions

| Permission | Purpose | Importance |
|------------|---------|------------|
| `RECEIVE_SMS` | Receive SMS broadcasts | Required |
| `READ_SMS` | Read SMS content | Required |
| `POST_NOTIFICATIONS` | Display notifications (Android 13+) | Recommended |

### Optional Permissions

| Permission | Purpose | Importance |
|------------|---------|------------|
| `INTERNET` | Future feature expansion | Optional |
| `WAKE_LOCK` | Keep service running | Recommended |

## Troubleshooting

### Installation Failures

**Error: "App not installed"**
- Check if there's sufficient storage space
- Ensure Android version ≥ 7.0
- Try restarting device and reinstalling

**Error: "There was a problem parsing the package"**
- Re-download the APK file
- Check if the file is complete
- Ensure APK is compatible with device architecture

**Error: "Unknown sources blocked"**
- Check security settings
- Allow installation from this source
- Some devices require individual app-by-app settings

### Permission Issues

**Cannot grant SMS permissions**
- Go to system settings to manually authorize
- Settings → Apps → OTP Listener → Permissions
- Ensure not blocked by other security software

**Notifications not showing**
- Check notification permission settings
- Settings → Notifications → OTP Listener
- Ensure notification channels are enabled

### Service Issues

**Service cannot start**
- Check if permissions have been granted
- Restart the application
- Check battery optimization settings

**Service stops automatically**
- Settings → Battery → Battery Optimization → OTP Listener → Don't optimize
- Settings → Apps → OTP Listener → Battery → Allow background activity

## Uninstallation

### Complete Uninstallation

1. **Stop Service**
   - Open the application
   - Click "Stop Service"

2. **Uninstall Application**
   - Settings → Apps → OTP Listener → Uninstall
   - Or long press app icon → Uninstall

3. **Clean Residual Data** (Optional)
   - Use system cleaning tools
   - Or manually clean application data directory

## Updates

### Updating to New Version

1. **Download new version APK**
2. **Install directly to overwrite** (will preserve settings and data)
3. **Restart the application**
4. **Check new features and settings**

### Notes

- Recommend backing up important OTP history before updating
- Some updates may require re-granting permissions
- If issues occur, you can uninstall and reinstall

## Technical Support

### Log Collection

For technical support, please collect the following information:

```bash
# Application logs
adb logcat | grep "OTPListener\|SmsReceiver\|OTPExtractor"

# System information
adb shell getprop ro.build.version.release
adb shell getprop ro.product.model
```

### Contact Information

- **Developer**: Wu Rusli
- **Issue Reports**: Please provide detailed error information and device model
- **Feature Suggestions**: Welcome improvement suggestions

---

**Version**: 1.0.0  
**Update Date**: 2024-01-15  
**Compatibility**: Android 7.0 - Android 14
