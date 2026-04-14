# 🩸 BloodConnect — Blood Bank Record Android App

A full-featured blood bank management Android app built with **Java**, **XML**, and **Firebase**.

## Features
- 🔐 Dual Login: User & Admin with separate dashboards
- 📋 Donation Request Management (add, filter, approve/reject)
- 🗺️ OSMDroid Map showing nearest blood banks (no API key needed)
- 📊 Data Visualization: PieChart (blood types), BarChart (age distribution), LineChart (monthly trends)
- 👤 User Profiles with donation history
- 🏥 Admin Panel: Manage donors, requests, and view analytics

## Tech Stack
- Java · XML · Firebase Auth + Realtime Database · OSMDroid · MPAndroidChart · Material Design 3

---

## ⚙️ Setup Instructions

### Step 1: Open in Android Studio
1. Open **Android Studio**
2. Click **Open** and select the `final_mat` folder
3. Wait for Gradle sync to complete

### Step 2: Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project (or use existing)
3. Click **Add App → Android**
4. Register with package name: `com.bloodbank.app`
5. Download **`google-services.json`**
6. Place it in: `app/google-services.json` (replace the placeholder)

### Step 3: Enable Firebase Services
In Firebase Console:
- ✅ **Authentication** → Sign-in method → Enable **Email/Password**
- ✅ **Realtime Database** → Create database → Start in **test mode**

### Step 4: Firebase Database Rules (for production)
```json
{
  "rules": {
    "bloodbank_users": {
      "$uid": {
        ".read": "$uid === auth.uid || root.child('bloodbank_users').child(auth.uid).child('role').val() === 'admin'",
        ".write": "$uid === auth.uid || root.child('bloodbank_users').child(auth.uid).child('role').val() === 'admin'"
      }
    },
    "bloodbank_donationRequests": {
      ".read": "auth != null",
      ".write": "auth != null"
    },
    "bloodbank_bloodBanks": {
      ".read": "auth != null",
      ".write": "root.child('bloodbank_users').child(auth.uid).child('role').val() === 'admin'"
    }
  }
}
```

### Step 5: Create Admin Account
1. Register a new user normally in the app
2. In Firebase Console → Realtime Database → find `bloodbank_users` → find your uid
3. Change `"role": "user"` to `"role": "admin"`
4. Now login using the **Admin Login** tab

### Step 6: Add Blood Banks to Map (Optional)
Add entries to Firebase Realtime Database under `bloodbank_bloodBanks/`:
```json
{
  "bloodbank_bloodBanks": {
    "bank1": {
      "id": "bank1",
      "name": "City Blood Bank",
      "address": "123 Main St, City",
      "latitude": 20.601,
      "longitude": 78.945,
      "phone": "+91-1234567890",
      "openHours": "24/7"
    }
  }
}
```
> **Note:** If no data exists in Firebase, 3 sample blood banks will be shown automatically.

### Step 7: Build & Run
- Run on emulator (API 24+) or physical device
- Grant location permission when prompted for the map feature

---

## Project Structure
```
app/src/main/java/com/bloodbank/app/
├── BloodBankApp.java          # Application class (OSMDroid init)
├── SplashActivity.java        # Animated splash screen
├── LoginActivity.java         # User + Admin login with tabs
├── RegisterActivity.java      # New user registration
├── MainActivity.java          # User main with bottom nav
├── AdminActivity.java         # Admin panel with bottom nav
├── AddRequestActivity.java    # Submit donation request
├── AddEditDonorActivity.java  # Admin: add/edit donor
├── model/                     # Data models
├── adapter/                   # RecyclerView adapters
├── fragment/                  # User fragments (Home, Requests, Map, Stats, Profile)
├── admin/                     # Admin fragments
└── utils/                     # Constants, SharedPrefManager
```
