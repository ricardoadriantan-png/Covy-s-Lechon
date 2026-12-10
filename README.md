<div align="center">

# 🍗 Covy's Lechon

### Food Ordering & Queue Tracking App for Android

*Authentic. Juicy. Flavorful.*

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?logo=openjdk&logoColor=white)
![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?logo=firebase&logoColor=black)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue)
![Target SDK](https://img.shields.io/badge/Target%20SDK-37-blue)
![Status](https://img.shields.io/badge/Status-Production%20Ready-success)

[🎨 Figma Design](https://www.figma.com/design/Sd10VUqpIFXdh3IsPNnNbQ/Covy-s-lechon?node-id=1001-4&t=uUMMwuufwizbFQDb-1) · [💻 Repository](https://github.com/ricardoadriantan-png/Covy-s-Lechon)

</div>

---

## 📑 Table of Contents

1. [About the Project](#-about-the-project)
2. [Key Features](#-key-features)
3. [Complete Application Flow](#-complete-application-flow)
4. [Application Flowchart](#-application-flowchart)
5. [APIs, SDKs, and Integrations](#-apis-sdks-and-integrations)
6. [Integration Architecture](#-integration-architecture)
7. [Technologies Used](#-technologies-used)
8. [Project Structure](#-project-structure)
9. [Installation and Setup](#-installation-and-setup)
10. [Security and Privacy](#-security-and-privacy)
11. [Application Screens](#-application-screens)
12. [Future Improvements](#-future-improvements)
13. [Project Status](#-project-status)
14. [The Team](#-the-team)
15. [AI Disclosure](#-artificial-intelligence-ai-disclosure)

---

## 📖 About the Project

**Covy's Lechon** is a native Android mobile application MVP built for a lechon manok (roasted chicken) business in Davao City. Many local food businesses still take orders through Facebook messages and phone calls, which can lead to delayed replies, missed orders, and hard-to-track transactions. This app moves that process onto the customer's phone.

With the app, customers can browse the digital menu, maintain a multi-item shopping cart, place orders synced directly to Cloud Firestore, receive a **queue number**, and follow their order status in real-time through to pickup.

This project was developed for **CC106 – Application Development and Emerging Technologies** at the **College of Information and Communications Technology (CICT), St. John Paul II College of Davao**, as a cumulative MVP project (Prelim → Midterm → Final).

### 🎯 Objectives

- Create an ordering system for lechon manok.
- Let customers browse available products and place orders online.
- Maintain a persistent multi-item shopping cart.
- Sync orders and queue statuses in real-time via Cloud Firestore.
- Provide secure customer profile management and administrator analytics tools.

---

## ✨ Key Features

| Feature | Description |
| --- | --- |
| 🚀 **Splash Screen** | Branded startup screen that leads into the app. |
| 🔐 **Authentication** | Email-and-password sign-up and sign-in powered by Firebase Authentication. |
| 🛒 **Persistent Shopping Cart** | Multi-item cart management (`CartManager`) supporting quantities, price calculation, item removal, and checkout. |
| 👤 **Profile & Edit Profile** | Account overview displaying personal information, avatar photo picker with runtime gallery permissions, and secure profile editing (`EditProfileActivity`). |
| 🏠 **Personalized Dashboard** | Greets the customer by name (`WELCOME, [USER NAME]!`) and brings order info together in one place. |
| 🔢 **Queue Number Tracking** | Customers receive a queue number (`#01`, `#02`, etc.) when an order is placed and see a live status tracker. |
| 📦 **Cloud Firestore Order Tracking** | Enter an Order ID or Queue Number to query Cloud Firestore in real-time for live order status updates (*Preparing*, *Ready for Pickup*, *Completed*). |
| 🍽️ **Digital Menu** | Lechon Manok (Whole), Lechon Manok (Half), Paa, Wings, and Chicken Inasal, with product images and an **Add to Order** dialog. |
| 🛠️ **Admin Dashboard & Analytics** | Staff portal for managing queue numbers, updating order statuses, tracking active orders, and reviewing revenue and product popularity analytics calculated from Firestore records. |
| 🔔 **Push Notifications** | Firebase Cloud Messaging service and runtime notification permission handling (`POST_NOTIFICATIONS`). |
| 📍 **Address Geocoding** | Forward and reverse address lookup through the OpenStreetMap Nominatim API. |

---

## 🔄 Complete Application Flow

1. **Launch** – The app opens on the **Splash Screen** showing Covy's Lechon branding.
2. **Authentication** – The user lands on **Sign In** or **Create Account** (integrated with Firebase Auth).
3. **Dashboard (Home)** – After login, the user sees a personalized welcome banner, queue status, and dashboard shortcuts.
4. **Browse the Menu** – The user opens **Menu**, selects lechon items, and adds them to the persistent shopping cart.
5. **Review & Checkout** – The user opens **Your Order** to adjust quantities, review totals, and place the order.
6. **Order Success & Queue Assignment** – An official queue number is generated (exactly once), and the order is saved securely to Cloud Firestore with customer UIDs.
7. **Track the Order** – The user enters their Order ID or Queue Number in **Track Order** to retrieve real-time status updates from Firestore.
8. **Admin Management** – Staff log into the Admin Dashboard to advance queues, mark orders as **Ready for Pickup** (triggering live customer status updates), and analyze sales metrics.
9. **Manage Profile & Logout** – Users can edit personal information, upload profile pictures, or sign out securely (which clears session data).

---

## 🗺️ Application Flowchart

```mermaid
flowchart TD
    A([Start]) --> B[Splash Screen]
    B --> C{Signed in?}
    C -- No --> D[Sign In]
    D -- New user --> E[Create Account]
    E -->|Firebase Auth registers user| D
    D -->|Firebase Auth validates credentials| F
    C -- Yes --> F[Dashboard / Home]

    F --> G[Menu]
    F --> H[Track Order]
    F --> I[Profile / Edit Profile]
    F --> Z[Admin Dashboard / Analytics]

    G --> G1[Add items to Cart]
    G1 --> G2[Your Order / Checkout]
    G2 --> K[Order Success & Firestore Sync]
    K --> H
```

---

## 🔌 APIs, SDKs, and Integrations

| Integration | Type | Purpose in the app |
| --- | --- | --- |
| **Firebase Authentication** | SDK | Secure email/password registration and login. |
| **Cloud Firestore** | SDK | Real-time database storing orders, customer UIDs, admin roles, and analytics data. |
| **Firebase Cloud Messaging (FCM)** | SDK | Push notifications for order and queue updates (`MyFirebaseMessagingService`). |
| **OpenStreetMap Nominatim** | REST API | Forward and reverse geocoding for customer addresses (`https://nominatim.openstreetmap.org/`). |
| **Retrofit 2.9.0 & OkHttp** | Library | Type-safe HTTP client used to call the Nominatim API with custom User-Agent. |
| **Material Components (Material 3)** | UI library | Modern, consistent UI components and color selectors. |

**App permissions requested:** `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`, `READ_EXTERNAL_STORAGE` (API ≤ 32).

---

## 🧰 Technologies Used

| Category | Technology |
| --- | --- |
| **IDE** | Android Studio |
| **Language** | Java |
| **Platform** | Android SDK (Min SDK 24, Target SDK 37) |
| **UI** | XML layouts, Material 3, ConstraintLayout, NestedScrollView |
| **Backend** | Firebase Auth, Cloud Firestore, Firebase Cloud Messaging |
| **Networking** | Retrofit 2.9.0, Gson, OkHttp Logging Interceptor |
| **Build System** | Gradle (Kotlin DSL) |
| **Version Control** | Git & GitHub |

---

## 📁 Project Structure

```
Covy-s-Lechon/
├── app/
│   ├── google-services.json            # Firebase config
│   ├── build.gradle.kts                # App-level dependencies
│   └── src/main/
│       ├── AndroidManifest.xml         # Activities, services, permissions
│       ├── java/com/example/coyvsplashscreen/
│       │   ├── splashscreen.java               # Splash screen
│       │   ├── SignInActivity.java             # Login (with admin fallback)
│       │   ├── CreateAccount.java              # Registration
│       │   ├── DashBoardActivity.java          # Home dashboard & queue
│       │   ├── MenuActivity.java               # Digital menu
│       │   ├── YourOrderActivity.java          # Multi-item cart management
│       │   ├── CartManager.java                # Cart items singleton
│       │   ├── CartItem.java                   # Cart item model
│       │   ├── OrderSuccessActivity.java       # Order confirmation & Firestore sync
│       │   ├── TrackOrderActivity.java         # Real-time Firestore order tracking
│       │   ├── ProfileActivity.java            # Account overview
│       │   ├── EditProfileActivity.java        # Profile editing
│       │   ├── SettingsActivity.java           # App settings & admin portal
│       │   ├── AdminDashboardActivity.java     # Staff queue & status management
│       │   ├── AdminAnalyticsActivity.java     # Revenue & sales analytics
│       │   ├── MyFirebaseMessagingService.java # FCM push notifications & token sync
│       │   ├── RetrofitClient.java             # Nominatim API client
│       │   ├── NominatimApiService.java        # Geocoding API interface
│       │   └── NominatimLocation.java          # Geocoding response model
│       └── res/
│           ├── layout/                 # XML layouts for activities & dialogs
│           ├── drawable/               # Icons, backgrounds, selectors
│           └── values/                 # Colors, themes, strings
├── README.md
└── ...
```

---

## 🔒 Security and Privacy

- **Firebase Authentication & Firestore Rules:** Secure user verification and encrypted data transport over HTTPS.
- **Role-Based Admin Access:** Admin portal protected with secure password and Firestore verification.
- **Data Cleanup on Logout:** Clearing local SharedPreferences and cart sessions upon user logout.
- **Nominatim API Etiquette:** Custom User-Agent header supplied in compliance with OpenStreetMap Nominatim usage policies.

---

## 🔮 Future Improvements

- [ ] **Advanced online payment gateways** (e.g., GCash, Maya).
- [ ] **Customer reviews and ratings** for menu items.
- [ ] **Full staff multi-device push notification triggers** via Firebase Cloud Functions.

---

## 🚧 Project Status

| Area | Status |
| --- | --- |
| Splash screen & core navigation | ✅ Implemented |
| Firebase Authentication & Admin Security | ✅ Implemented |
| Persistent Multi-Item Shopping Cart | ✅ Implemented |
| Profile editing & gallery photo picker | ✅ Implemented |
| Cloud Firestore Real-Time Order Tracking | ✅ Implemented |
| Admin Dashboard & Live Analytics | ✅ Implemented |
| FCM Push Notifications & Runtime Permissions | ✅ Implemented |

---

## 🧑‍💻 The Team

**Section 2555C · CC106 – Application Development and Emerging Technologies**
**Instructor:** John Patrick P. Eleria

| Member | Role |
| --- | --- |
| John Harvey Astaca-an | Researcher / Backend Developer |
| Niño Ayog | Researcher / Backend Developer |
| Stefany Baliar | UI/UX Designer |
| Aron James Beronio | UI/UX Designer |
| Efrelyn Kiay | Tester / QA / Documentation Lead |
| Daniela Mae Ordeniza | Tester / QA / Documentation Lead |
| Ricardo Adrian Tan | Project Lead / Backend Developer |

---

## 🤖 Artificial Intelligence (AI) Disclosure

Our group used Gemini AI (AI Developer Assistant) as a collaborative tool during development for architectural planning, Firebase Authentication & Firestore integration, OpenStreetMap Retrofit API setup, Material 3 UI layout design, and debugging. All code, design decisions, and implementations were reviewed, tested, and integrated by the student developers.
