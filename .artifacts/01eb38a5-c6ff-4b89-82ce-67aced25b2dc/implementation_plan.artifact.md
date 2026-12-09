# Implementation Plan - Covy's Lechon Admin / Owner Side

This plan outlines the features and components for the Owner/Admin dashboard to manage live queues, customer orders, and menu items easily.

## User Review Required

> [!IMPORTANT]
> - **Admin Access:** We will add a secure Admin PIN toggle (default PIN: `1234`) accessible from the Profile or Settings screen so the owner can switch to the Admin dashboard.
> - **Queue & Order Control:** Owners can advance the "Now Serving" queue number and update active customer orders.

## Proposed Changes

### Admin Module & Activities

#### [NEW] [AdminDashboardActivity.java](file:///C:/Users/cooly/AndroidStudioProjects/CoyvSplashScreen/app/src/main/java/com/example/coyvsplashscreen/AdminDashboardActivity.java)
- Owner control panel to manage live queue numbers and active orders.

#### [NEW] [activity_admin_dashboard.xml](file:///C:/Users/cooly/AndroidStudioProjects/CoyvSplashScreen/app/src/main/res/layout/activity_admin_dashboard.xml)
- UI layout for the Admin dashboard featuring live queue controls, order status updaters, and summary cards.

#### [NEW] [AdminLoginDialog.java / Dialog]
- Secure PIN prompt to enter Admin mode.

#### [MODIFY] [SettingsActivity.java](file:///C:/Users/cooly/AndroidStudioProjects/CoyvSplashScreen/app/src/main/java/com/example/coyvsplashscreen/SettingsActivity.java)
- Add "Owner / Admin Portal" button in Settings.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/cooly/AndroidStudioProjects/CoyvSplashScreen/app/src/main/AndroidManifest.xml)
- Register `AdminDashboardActivity`.

## Verification Plan

### Automated Tests
- Gradle build verification (`app:assembleDebug`).

### Manual Verification
- Tap Admin portal from Settings, enter PIN, test updating queue numbers and viewing active orders.
