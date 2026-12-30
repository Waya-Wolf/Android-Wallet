# Privacy Policy — WW3 Wallet

**Effective Date:** December 30, 2026  
**Application ID:** `com.ww3.wallet`  
**Repository:** [https://github.com/Waya-Wolf/Android-Wallet](https://github.com/Waya-Wolf/Android-Wallet)

## 1. Self-Custodial Architecture (No Custody of Funds or Keys)

**WW3 Wallet** is a non-custodial (self-custodial) Simplified Payment Verification (SPV) Android wallet for **Waya Wolf Coin V3 (WWC3 / WW3)**.

- Your 12-word recovery phrase (seed), derived private keys, and 6-digit PIN are generated and stored **exclusively on your device**, protected by the Android Keystore and local encrypted preferences.
- We **never** have access to, collect, transmit, or store your recovery phrase, private keys, PIN, or wallet balances on any central server.
- You are solely responsible for backing up your recovery phrase safely offline.

## 2. Information We Do Not Collect

WW3 Wallet is built without advertising, behavioral tracking, or invasive device identifiers:

- **No Advertising ID (`AD_ID`)** is declared or accessed.
- **No third-party marketing/attribution SDKs** (such as AppsFlyer) are included.
- **No location (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`), phone state (`READ_PHONE_STATE`), contacts, or external storage permissions** are requested.
- **No user accounts, KYC, emails, or names** are required to use the wallet.

## 3. Permissions Used & Why

| Permission | Purpose |
| :--- | :--- |
| **Internet / Network State** (`INTERNET`, `ACCESS_NETWORK_STATE`) | Required to connect to WWC3 SPV P2P nodes, query fallback explorer data, fetch public fiat exchange rates, and broadcast signed transactions. |
| **Camera** (`CAMERA`, optional) | Used solely on-device when you open the QR scanner to scan a WW3 payment address or private key. Images/video are processed locally in memory and never uploaded or stored. |
| **Biometrics** (`USE_BIOMETRIC`, `USE_FINGERPRINT`) | Delegates unlock and send/stake authorization to Android's system `BiometricPrompt`. Raw biometric data never leaves the Android secure hardware/keystore and is never visible to the app. |
| **Notifications** (`POST_NOTIFICATIONS`, Android 13+) | Optional notifications for incoming transactions or wallet sync updates. |
| **Wake Lock / Foreground Sync** | Keeps active SPV header/block synchronization reliable while syncing. |

## 4. Network Connections & Third-Party Services

Because blockchain wallets interact with public networks, the app makes the following network connections:

1. **WWC3 SPV Peer-to-Peer Network (TCP Port `9952`)**: Connects directly to WWC3 full nodes (default seed peers or your custom Trusted Node) to verify headers, merkle blocks, and broadcast signed transactions. Peers observe the public IP address of your connection and public transaction hashes, as inherent to any P2P cryptocurrency network.
2. **WWC3 Block Explorer (`http://5.189.147.158:3030`)**: Used when refreshing address balance, UTXO, staking, or market price fallback queries, or when you tap to view a transaction in an external browser.
3. **Public Fiat Exchange Rates (`https://open.er-api.com`)**: Fetches public USD-to-fiat currency conversion rates so you can view WW3 amounts in your chosen currency.
4. **Firebase Cloud Messaging / Remote Config / Crashlytics**: Used only for basic non-identifying app stability diagnostics and configuration defaults; no seed phrases, keys, addresses, or PII are ever sent.
5. **Direct GitHub APK Distribution Only**: The standalone GitHub APK flavor (`github`) checks `github.com/Waya-Wolf/Android-Wallet` for APK updates. The **Google Play** flavor (`play`) removes the self-updater and `REQUEST_INSTALL_PACKAGES` permission completely—all Play updates go strictly through Google Play.

## 5. Data Retention & Deletion

All wallet data remains locally on your device. Uninstalling the app or clearing app data in Android Settings permanently removes all local wallet files (make sure you have written down your 12-word recovery phrase before clearing or uninstalling).

## 6. Changes & Contact

If this Privacy Policy changes, updates will be published directly in the official repository:
- Repository & Issue Tracker: [https://github.com/Waya-Wolf/Android-Wallet](https://github.com/Waya-Wolf/Android-Wallet)
