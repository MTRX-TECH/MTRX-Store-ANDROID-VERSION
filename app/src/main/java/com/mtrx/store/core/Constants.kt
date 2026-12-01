package com.mtrx.store.core

object Constants {
    // Stable GitHub raw URLs (no hardcoded trycloudflare URL)
    const val GITHUB_ENDPOINT_URL = "https://raw.githubusercontent.com/MTRX-TECH/MTRX-Store-ANDROID-VERSION/main/endpoint.json"
    const val GITHUB_CATALOG_URL = "https://raw.githubusercontent.com/MTRX-TECH/MTRX-Store-ANDROID-VERSION/main/catalog.json"
    const val SERVER_CATALOG_PATH = "/api/MTRX-STORE/catalog"
    const val DEFAULT_CATALOG_URL = GITHUB_CATALOG_URL
    const val CATALOG_PUBLIC_KEY_B64 = "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEQS4WBmL2IY8Jogm81pdMsHUrTlWGpm73dG/+gizVaHeQ33sasyrwu+ZnejapCgHTNcw+HJoFTkWYODHcpa0NJA=="

    // Network timeouts in seconds
    const val NETWORK_TIMEOUT_SECONDS = 30L

    // Notification Channel IDs
    const val CHANNEL_UPDATES_ID = "mtrx_store_updates_channel"
    const val CHANNEL_DOWNLOADS_ID = "mtrx_store_downloads_channel"

    // Notification IDs
    const val NOTIFICATION_UPDATES_ID = 1001
    const val NOTIFICATION_DOWNLOAD_BASE_ID = 2000

    // PackageInstaller Status Action
    const val ACTION_INSTALL_STATUS = "com.mtrx.store.ACTION_INSTALL_STATUS"
    const val EXTRA_PACKAGE_NAME = "com.mtrx.store.EXTRA_PACKAGE_NAME"

    // WorkManager Tag
    const val WORK_UPDATE_CHECK_TAG = "mtrx_periodic_update_check"
}
