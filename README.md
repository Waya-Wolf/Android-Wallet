# WW3 Wallet (Android SPV)

Self-custodial **SPV (Simplified Payment Verification)** Android wallet for **Waya Wolf Coin V3 (WWC3 / WW3)**.

Built with Kotlin and Jetpack Compose on top of a native C/C++ SPV core (`BRPeerManager`, `BRMerkleBlock`, `BRWallet`, `secp256k1`) adapted for **WWC3 Mainnet** (`HMQ1725` PoW/PoS block verification, transaction `nTime` serialization, Base58 `W...` addresses, P2P port `9952`, 16 KB ELF page-aligned native binaries for Android 15+).

## Releases & Distribution Channels

- **Google Play Flavor (`play`)**: [`app/build.gradle.kts`](app/build.gradle.kts) builds the Play-compliant signed Android App Bundle (`.aab`) with `applicationId = "com.ww3.wallet"`, `ENABLE_GITHUB_UPDATER = false`, zero `REQUEST_INSTALL_PACKAGES`, and zero `AD_ID`.
- **GitHub Direct APK Flavor (`github`)**: [`releases/WW3-Wallet-v4.14.0.apk`](releases/WW3-Wallet-v4.14.0.apk) (`v4.14.0`, Android 10+ / API 29+, `arm64-v8a` & `armeabi-v7a`) with automatic update checks via [`version.json`](version.json) and [Waya-Wolf/Android-Wallet Releases](https://github.com/Waya-Wolf/Android-Wallet/releases).
- **Privacy Policy**: See [`PRIVACY_POLICY.md`](PRIVACY_POLICY.md).

## Features

- **Native SPV P2P Sync**: Connects directly to live WWC3 full nodes on port `9952`, validates `HMQ1725` PoW/PoS headers and merkle blocks from embedded chain checkpoints (`0`, `25`, `750000`, `780000`, `790000`, `797000`, `797800`), with HTTP block explorer fallback (`http://5.189.147.158:3030`).
- **WW3 PoS Staking (`STAKE WW3`)**: Tracks native UTXO maturity (`1440` confirmations / `72h` rule), estimates current WWC3 Proof-of-Stake block rewards, builds and broadcasts on-chain UTXO split/consolidation self-transfers signed via PIN or biometric authorization, cleanly displays Stake/Self-transfer history and details, and supports optional external `wayawolfcoind` RPC / staking pool polling (`getstakinginfo`).
- **Live SPV Terminal**: Built-in real-time diagnostic console (accessible from the `>_` terminal button, the live sync pill on `WALLET WW3`, and `ACCOUNT SETTINGS`) showing active peer sockets, protocol versions, ping latency, block heights, and native `BRPeer` / `BRPeerManager` logs.
- **Full 23-Language Localization**: Instant live switching across all 23 supported languages persisted across restarts on Android 10–16.
- **WW3 Obsidian UI**: Dark and Light themes across `WALLET WW3`, `SEND WW3`, `STAKE WW3`, `TRANSACTION HISTORY`, `WW3 MARKET` (Qutrade & Cratex), and `ACCOUNT SETTINGS`.
- **Self-Custodial Security**:
  - 6-digit PIN lock
  - Android Fingerprint / Biometric unlock and send/stake confirmation (`BiometricPrompt`)
  - Typed 12-word recovery phrase verification during wallet setup
  - Android Keystore encrypted key and seed storage

## Default WWC3 Nodes & Explorer

- **P2P Seeds (`:9952`)**: `161.97.124.118`, `95.146.94.117`, `194.103.107.14` (plus configurable Trusted Node IP/hostname in Settings)
- **Explorer API**: `http://5.189.147.158:3030`

## Building & Signing for Google Play Store

### Requirements

- JDK 21, Android SDK 36 (`minSdk 29`, `targetSdk 36`), NDK `25.1.8937393`, CMake `3.22.1`.

### 1. Create Your Release Upload Keystore (Keep Private)

Never commit `.jks`, `.keystore`, or `keystore.properties` files to git (already listed in [`.gitignore`](.gitignore)).

```bash
keytool -genkeypair -v -keystore upload-keystore.jks -keyalg RSA -keysize 4096 -validity 10000 -alias ww3-upload
```

Copy [`keystore.properties.example`](keystore.properties.example) to `keystore.properties` in the project root and fill in your credentials:

```properties
storeFile=upload-keystore.jks
storePassword=CHANGE_ME_STORE_PASSWORD
keyAlias=ww3-upload
keyPassword=CHANGE_ME_KEY_PASSWORD
```

### 2. Build Signed Play Store `.aab`

```bash
./gradlew :app:bundleBrainwalletPlayRelease -x detekt -x lintVitalBrainwalletPlayRelease
```

Output bundle: `app/build/outputs/bundle/brainwalletPlayRelease/WW3-Wallet-4.14.0(202506365)-brainwallet-play-release.aab` (upload this `.aab` to Google Play Console with Play App Signing enabled).

### 3. Build Direct GitHub Sideload `.apk` & Debug APK

```bash
./gradlew :app:assembleBrainwalletGithubRelease -x detekt -x lintVitalBrainwalletGithubRelease
./gradlew :app:assembleBrainwalletGithubDebug -x detekt
```

## License

MIT — see [`LICENSE`](LICENSE). Based on open-source SPV wallet components.

---

# Android-Wallet
This is an android wallet for Waya Wolf Coin. Many thanks to the author AetherisChain. Please check out his project for his coin AetherisChain at his discord https://discord.gg/ecD8gGqvBV
