# Google Maps (`com.google.android.apps.maps`) — Clean-Room Feature & Hub Gating Matrix

All **19 Clean-Room Google Maps Flagship Suites** strictly enforce the **Zero Dead Hub Controls** invariant (`ZaxorMapsPrefs.*Patched()` verified by `MapsExtensionSyncTest.kt` with `0` undeclared and `0` dead markers) and **Smart Recommended Defaults**.

| Category | Suite Count | Default ON | Opt-In OFF | Runtime Hub Gating (`ZaxorMapsPrefs`) |
| :--- | :---: | :---: | :---: | :--- |
| Settings & Aurora Hub | 1 | 1 | 0 | `auroraHubPatched`, `floatingPillPatched`, `drivingProfilesPatched` |
| Cockpit HUD & Road-Trip | 7 | 7 | 0 | `liveHudPatched`, `speedLimitAlertPatched`, `drivingGuardPatched`, `tripComputerPatched`, `parkingSpotPatched`, `compassRadarPatched`, `emergencySosPatched`, `gpxRecorderPatched`, `gpxWaypointImporterPatched`, `quickNotesPatched`, `offlineTripNotesPatched`, `vietMapAlertsPatched`, `localPlacesVaultPatched`, `speedCameraRadarPatched` |
| Display, Thermal & Audio | 3 | 3 | 0 | `highRefreshPatched`, `keepAwakePatched`, `screenComfortPatched`, `autoNightDimmerPatched`, `cockpitNightVisionPatched`, `nightDashboardDimmerPatched`, `highContrastTurnCardsPatched`, `displayControlPatched`, `fontScalePatched`, `customDensityPatched`, `thermalShieldPatched`, `navThermalGovernorPatched`, `batterySaverGpsNoticePatched`, `disableHapticsPatched`, `pipPatched`, `noLiveUpdatePatched`, `navAudioRoutingPatched`, `ttsEnhancePatched`, `doubleBackExitPatched`, `oledPowerSaverPatched`, `floatingMediaStripPatched`, `regionProxyPatched` |
| Privacy & Security | 3 | 3 | 0 | `appLockPatched`, `privacyShieldPatched`, `cleanSharePatched`, `shortLinkExpandPatched`, `externalLinksPatched`, `virtualLocationPatched`, `installerSpoofPatched`, `updateBypassPatched`, `disableSurveysPatched` |
| System & Coexistence | 5 | 1 | 4 | `clonePackagePatched`, `microgCleanRoomPatched`, `customBrandingPatched`, `versionCodePatched`, `trustUserCertsPatched` |
| **Total** | **19** | **15** | **4** | **53 Active Markers / 0 Dead Markers** |
