# WW3 Wallet (Android SPV)

Self-custodial **SPV (Simplified Payment Verification)** Android wallet for **WW3 / Waya Wolf Coin V3 (WWC3)**.

Built with Kotlin and Jetpack Compose on top of a native C/C++ SPV core (`BRPeerManager`, `BRMerkleBlock`, `BRWallet`, `secp256k1`) adapted for **WWC3 Mainnet** (`HMQ1725` PoW/PoS block verification, transaction `nTime` serialization, Base58 `W...` addresses, P2P port `9952`).

## Release Beta 4

- **APK Download**: [`releases/WW3-Wallet-beta4.apk`](releases/WW3-Wallet-beta4.apk) (`v4.14.0-beta4`, Android 10+ / API 29+, `arm64-v8a` & `armeabi-v7a`)
- **Releases & Changelogs**: [Waya-Wolf/Android-Wallet Releases](https://github.com/Waya-Wolf/Android-Wallet/releases)

## Features

- **Native SPV P2P Sync**: Connects directly to live WWC3 full nodes on port `9952`, validates `HMQ1725` PoW/PoS headers and merkle blocks from embedded chain checkpoints (`0`, `25`, `750000`, `780000`, `790000`, `797000`, `797800`), with HTTP block explorer fallback (`http://5.189.147.158:3030`).
- **WW3 PoS Staking (`STAKE WW3`)**: Tracks native UTXO maturity (`1440` confirmations / `72h` rule), estimates current WWC3 Proof-of-Stake block rewards, builds and broadcasts on-chain UTXO split/consolidation self-transfers signed via PIN or biometric authorization, cleanly displays Stake/Self-transfer history and details without missing-address errors, and optionally polls an external `wayawolfcoind` RPC / staking pool endpoint (`getstakinginfo`).
- **GitHub Auto-Updater**: Checks [`version.json`](version.json) and GitHub Releases (`Waya-Wolf/Android-Wallet`) on startup or manually from Settings, verifies APK size, SHA-256 checksum, and Android package metadata, and launches the Android PackageInstaller.
- **Full 23-Language Localization**: Instant live switching across all 23 supported languages (English, Romanian, Spanish, French, German, Italian, Portuguese, Russian, Ukrainian, Polish, Dutch, Swedish, Turkish, Arabic, Persian, Hindi, Punjabi, Indonesian, Korean, Thai, Japanese, Simplified & Traditional Chinese) persisted across restarts on Android 10–16.
- **Live SPV Terminal**: Built-in real-time diagnostic console (accessible from the `>_` terminal button, the live sync pill on `WALLET WW3`, and `ACCOUNT SETTINGS`) showing active peer sockets, protocol versions, ping latency, block heights, and native `BRPeer` / `BRPeerManager` logs.
- **WW3 Obsidian UI**: Dark and Light themes with the official WW3 wolf emblem across `WALLET WW3`, `SEND WW3`, `STAKE WW3`, `TRANSACTION HISTORY`, `WW3 MARKET`, and `ACCOUNT SETTINGS`.
- **Security**:
  - 6-digit PIN lock
  - Android Fingerprint / Biometric unlock and send confirmation (`BiometricPrompt`)
  - Typed 12-word recovery phrase verification during wallet setup
  - Android Keystore encrypted key and seed storage

## Default WWC3 Nodes

- **P2P Seeds (`:9952`)**: `161.97.124.118`, `95.146.94.117`, `194.103.107.14` (plus configurable Trusted Node IP/hostname in Settings)
- **Explorer API**: `http://5.189.147.158:3030`

## Building from Source

- **Requirements**: JDK 21, Android SDK 36 (`minSdk 29`, `targetSdk 36`), NDK `25.1.8937393`, CMake `3.22.1`.

```bash
./gradlew :app:assembleBrainwalletDebug -x detekt
./gradlew :app:assembleBrainwalletRelease -x detekt -x lintVitalBrainwalletRelease
```

## Credits

Many thanks to **AetherisChain** for authoring and contributing the WW3 Android SPV Wallet implementation. Check out the AetherisChain project on Discord: https://discord.gg/ecD8gGqvBV

## License

MIT — see [`LICENSE`](LICENSE). Based on open-source Breadwallet / Brainwallet SPV components.
