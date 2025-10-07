# 📱 SharedPreferences Data Examples - Habbit App

## 🔍 Where Data is Saved
**Location:** `/data/data/com.example.habbit/shared_prefs/`

---

## 📄 File 1: `habbit_prefs.xml`
**Source:** SessionManager.kt  
**Purpose:** User session and account data

### Example Content:
```xml
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <!-- Account Status -->
    <boolean name="account_created" value="true" />
    <boolean name="is_logged_in" value="true" />
    
    <!-- User Profile -->
    <string name="first_name">John</string>
    <string name="last_name">Doe</string>
    <string name="email">john.doe@example.com</string>
    <string name="password">mypassword123</string>
    
    <!-- Onboarding Data -->
    <string name="selected_gender">Male</string>
    <string name="selected_habit">Exercise Daily</string>
</map>
```

### Data Mapping:
| **Key** | **Type** | **Value** | **Description** |
|---------|----------|-----------|-----------------|
| `account_created` | Boolean | `true` | User has completed account creation |
| `is_logged_in` | Boolean | `true` | User is currently logged in |
| `first_name` | String | `"John"` | User's first name |
| `last_name` | String | `"Doe"` | User's last name |
| `email` | String | `"john.doe@example.com"` | User's email address |
| `password` | String | `"mypassword123"` | User's password (⚠️ stored in plain text) |
| `selected_gender` | String | `"Male"` | Gender selected during onboarding |
| `selected_habit` | String | `"Exercise Daily"` | First habit selected |

---

## 📄 File 2: `fab_position.xml`
**Source:** DraggableFloatingActionButton.kt  
**Purpose:** Floating Action Button position persistence

### Example Content:
```xml
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <!-- FAB Position (as percentages) -->
    <float name="fab_x_percent" value="0.75" />
    <float name="fab_y_percent" value="0.25" />
</map>
```

### Data Mapping:
| **Key** | **Type** | **Value** | **Description** |
|---------|----------|-----------|-----------------|
| `fab_x_percent` | Float | `0.75` | Horizontal position (75% from left) |
| `fab_y_percent` | Float | `0.25` | Vertical position (25% from top) |

---

## 🔧 How to Access These Files

### Method 1: Android Studio Device File Explorer
1. Open Android Studio
2. Go to **View → Tool Windows → Device File Explorer**
3. Navigate to: `/data/data/com.example.habbit/shared_prefs/`
4. Right-click and download the XML files

### Method 2: ADB Commands
```bash
# Pull SharedPreferences files to your computer
adb pull /data/data/com.example.habbit/shared_prefs/habbit_prefs.xml
adb pull /data/data/com.example.habbit/shared_prefs/fab_position.xml

# View file contents
cat habbit_prefs.xml
cat fab_position.xml
```

### Method 3: Programmatic Access (Debug)
```kotlin
// In your app code for debugging
val prefs = getSharedPreferences("habbit_prefs", Context.MODE_PRIVATE)
val allEntries = prefs.all
Log.d("SharedPrefs", "All entries: $allEntries")
```

---

## 🛡️ Security Notes

### ✅ Secure:
- Data stored in app's private directory
- Other apps cannot access this data
- Data persists across app restarts
- Automatically deleted when app is uninstalled

### ⚠️ Security Concerns:
- **Password stored in plain text** - Consider encryption for production
- No data validation on stored values
- No backup/restore mechanism

---

## 📊 Data Flow

### Writing Data:
```kotlin
// SessionManager.kt
val prefs = context.getSharedPreferences("habbit_prefs", Context.MODE_PRIVATE)
prefs.edit()
    .putString("first_name", "John")
    .putBoolean("is_logged_in", true)
    .apply()
```

### Reading Data:
```kotlin
// SessionManager.kt
val prefs = context.getSharedPreferences("habbit_prefs", Context.MODE_PRIVATE)
val firstName = prefs.getString("first_name", null)
val isLoggedIn = prefs.getBoolean("is_logged_in", false)
```

---

## 🎯 Summary

**Two SharedPreferences files are created:**
1. **`habbit_prefs.xml`** - User account and session data (8 properties)
2. **`fab_position.xml`** - FAB position data (2 properties)

**Total stored data:** 10 key-value pairs across 2 files
**Storage location:** Device's internal storage in app's private directory
**Persistence:** Survives app restarts, deleted on app uninstall

