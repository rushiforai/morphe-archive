/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.wifikey;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.VersionedPackage;

/**
 * PackageManager wrapper used only when WiFi Master's native request crypto
 * asks its Context for the PackageManager: every API delegates to the real
 * PackageManager except getPackageInfo, which returns the original signing
 * certificate for WiFi Master's own package (see {@link WiFiKeySignatureSpoof}).
 */
final class WiFiKeySignaturePackageManager extends PackageManager {
    private final PackageManager real;

    WiFiKeySignaturePackageManager(PackageManager real) {
        this.real = real;
    }

    @Override
    public PackageInfo getPackageInfo(String packageName, int flags) throws NameNotFoundException {
        PackageInfo info = real.getPackageInfo(packageName, flags);
        return WiFiKeySignatureSpoof.spoofPackageInfo(info, packageName, flags);
    }

    @Override
    public PackageInfo getPackageInfo(VersionedPackage versionedPackage, int flags) throws NameNotFoundException {
        PackageInfo info = real.getPackageInfo(versionedPackage, flags);
        return WiFiKeySignatureSpoof.spoofPackageInfo(
                info, versionedPackage != null ? versionedPackage.getPackageName() : null, flags);
    }

    @Override
    public void addPackageToPreferred(java.lang.String a0) {
        real.addPackageToPreferred(a0);
    }

    @Override
    public boolean addPermission(android.content.pm.PermissionInfo a0) {
        return real.addPermission(a0);
    }

    @Override
    public boolean addPermissionAsync(android.content.pm.PermissionInfo a0) {
        return real.addPermissionAsync(a0);
    }

    @Override
    public void addPreferredActivity(android.content.IntentFilter a0, int a1, android.content.ComponentName[] a2, android.content.ComponentName a3) {
        real.addPreferredActivity(a0, a1, a2, a3);
    }

    @Override
    public boolean canRequestPackageInstalls() {
        return real.canRequestPackageInstalls();
    }

    @Override
    public java.lang.String[] canonicalToCurrentPackageNames(java.lang.String[] a0) {
        return real.canonicalToCurrentPackageNames(a0);
    }

    @Override
    public int checkPermission(java.lang.String a0, java.lang.String a1) {
        return real.checkPermission(a0, a1);
    }

    @Override
    public int checkSignatures(int a0, int a1) {
        return real.checkSignatures(a0, a1);
    }

    @Override
    public int checkSignatures(java.lang.String a0, java.lang.String a1) {
        return real.checkSignatures(a0, a1);
    }

    @Override
    public void clearInstantAppCookie() {
        real.clearInstantAppCookie();
    }

    @Override
    public void clearPackagePreferredActivities(java.lang.String a0) {
        real.clearPackagePreferredActivities(a0);
    }

    @Override
    public java.lang.String[] currentToCanonicalPackageNames(java.lang.String[] a0) {
        return real.currentToCanonicalPackageNames(a0);
    }

    @Override
    public void extendVerificationTimeout(int a0, int a1, long a2) {
        real.extendVerificationTimeout(a0, a1, a2);
    }

    @Override
    public android.graphics.drawable.Drawable getActivityBanner(android.content.ComponentName a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityBanner(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getActivityBanner(android.content.Intent a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityBanner(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getActivityIcon(android.content.ComponentName a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityIcon(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getActivityIcon(android.content.Intent a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityIcon(a0);
    }

    @Override
    public android.content.pm.ActivityInfo getActivityInfo(android.content.ComponentName a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityInfo(a0, a1);
    }

    @Override
    public android.graphics.drawable.Drawable getActivityLogo(android.content.ComponentName a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityLogo(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getActivityLogo(android.content.Intent a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getActivityLogo(a0);
    }

    @Override
    public java.util.List<android.content.pm.PermissionGroupInfo> getAllPermissionGroups(int a0) {
        return real.getAllPermissionGroups(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getApplicationBanner(android.content.pm.ApplicationInfo a0) {
        return real.getApplicationBanner(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getApplicationBanner(java.lang.String a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getApplicationBanner(a0);
    }

    @Override
    public int getApplicationEnabledSetting(java.lang.String a0) {
        return real.getApplicationEnabledSetting(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getApplicationIcon(android.content.pm.ApplicationInfo a0) {
        return real.getApplicationIcon(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getApplicationIcon(java.lang.String a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getApplicationIcon(a0);
    }

    @Override
    public android.content.pm.ApplicationInfo getApplicationInfo(java.lang.String a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getApplicationInfo(a0, a1);
    }

    @Override
    public java.lang.CharSequence getApplicationLabel(android.content.pm.ApplicationInfo a0) {
        return real.getApplicationLabel(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getApplicationLogo(android.content.pm.ApplicationInfo a0) {
        return real.getApplicationLogo(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getApplicationLogo(java.lang.String a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getApplicationLogo(a0);
    }

    @Override
    public android.content.pm.ChangedPackages getChangedPackages(int a0) {
        return real.getChangedPackages(a0);
    }

    @Override
    public int getComponentEnabledSetting(android.content.ComponentName a0) {
        return real.getComponentEnabledSetting(a0);
    }

    @Override
    public android.graphics.drawable.Drawable getDefaultActivityIcon() {
        return real.getDefaultActivityIcon();
    }

    @Override
    public android.graphics.drawable.Drawable getDrawable(java.lang.String a0, int a1, android.content.pm.ApplicationInfo a2) {
        return real.getDrawable(a0, a1, a2);
    }

    @Override
    public java.util.List<android.content.pm.ApplicationInfo> getInstalledApplications(int a0) {
        return real.getInstalledApplications(a0);
    }

    @Override
    public java.util.List<android.content.pm.PackageInfo> getInstalledPackages(int a0) {
        return real.getInstalledPackages(a0);
    }

    @Override
    public java.lang.String getInstallerPackageName(java.lang.String a0) {
        return real.getInstallerPackageName(a0);
    }

    @Override
    public byte[] getInstantAppCookie() {
        return real.getInstantAppCookie();
    }

    @Override
    public int getInstantAppCookieMaxBytes() {
        return real.getInstantAppCookieMaxBytes();
    }

    @Override
    public android.content.pm.InstrumentationInfo getInstrumentationInfo(android.content.ComponentName a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getInstrumentationInfo(a0, a1);
    }

    @Override
    public android.content.Intent getLaunchIntentForPackage(java.lang.String a0) {
        return real.getLaunchIntentForPackage(a0);
    }

    @Override
    public android.content.Intent getLeanbackLaunchIntentForPackage(java.lang.String a0) {
        return real.getLeanbackLaunchIntentForPackage(a0);
    }

    @Override
    public java.lang.String getNameForUid(int a0) {
        return real.getNameForUid(a0);
    }

    @Override
    public int[] getPackageGids(java.lang.String a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getPackageGids(a0);
    }

    @Override
    public int[] getPackageGids(java.lang.String a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getPackageGids(a0, a1);
    }

    @Override
    public android.content.pm.PackageInstaller getPackageInstaller() {
        return real.getPackageInstaller();
    }

    @Override
    public int getPackageUid(java.lang.String a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getPackageUid(a0, a1);
    }

    @Override
    public java.lang.String[] getPackagesForUid(int a0) {
        return real.getPackagesForUid(a0);
    }

    @Override
    public java.util.List<android.content.pm.PackageInfo> getPackagesHoldingPermissions(java.lang.String[] a0, int a1) {
        return real.getPackagesHoldingPermissions(a0, a1);
    }

    @Override
    public android.content.pm.PermissionGroupInfo getPermissionGroupInfo(java.lang.String a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getPermissionGroupInfo(a0, a1);
    }

    @Override
    public android.content.pm.PermissionInfo getPermissionInfo(java.lang.String a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getPermissionInfo(a0, a1);
    }

    @Override
    public int getPreferredActivities(java.util.List<android.content.IntentFilter> a0, java.util.List<android.content.ComponentName> a1, java.lang.String a2) {
        return real.getPreferredActivities(a0, a1, a2);
    }

    @Override
    public java.util.List<android.content.pm.PackageInfo> getPreferredPackages(int a0) {
        return real.getPreferredPackages(a0);
    }

    @Override
    public android.content.pm.ProviderInfo getProviderInfo(android.content.ComponentName a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getProviderInfo(a0, a1);
    }

    @Override
    public android.content.pm.ActivityInfo getReceiverInfo(android.content.ComponentName a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getReceiverInfo(a0, a1);
    }

    @Override
    public android.content.res.Resources getResourcesForActivity(android.content.ComponentName a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getResourcesForActivity(a0);
    }

    @Override
    public android.content.res.Resources getResourcesForApplication(android.content.pm.ApplicationInfo a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getResourcesForApplication(a0);
    }

    @Override
    public android.content.res.Resources getResourcesForApplication(java.lang.String a0) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getResourcesForApplication(a0);
    }

    @Override
    public android.content.pm.ServiceInfo getServiceInfo(android.content.ComponentName a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.getServiceInfo(a0, a1);
    }

    @Override
    public java.util.List<android.content.pm.SharedLibraryInfo> getSharedLibraries(int a0) {
        return real.getSharedLibraries(a0);
    }

    @Override
    public android.content.pm.FeatureInfo[] getSystemAvailableFeatures() {
        return real.getSystemAvailableFeatures();
    }

    @Override
    public java.lang.String[] getSystemSharedLibraryNames() {
        return real.getSystemSharedLibraryNames();
    }

    @Override
    public java.lang.CharSequence getText(java.lang.String a0, int a1, android.content.pm.ApplicationInfo a2) {
        return real.getText(a0, a1, a2);
    }

    @Override
    public android.graphics.drawable.Drawable getUserBadgedDrawableForDensity(android.graphics.drawable.Drawable a0, android.os.UserHandle a1, android.graphics.Rect a2, int a3) {
        return real.getUserBadgedDrawableForDensity(a0, a1, a2, a3);
    }

    @Override
    public android.graphics.drawable.Drawable getUserBadgedIcon(android.graphics.drawable.Drawable a0, android.os.UserHandle a1) {
        return real.getUserBadgedIcon(a0, a1);
    }

    @Override
    public java.lang.CharSequence getUserBadgedLabel(java.lang.CharSequence a0, android.os.UserHandle a1) {
        return real.getUserBadgedLabel(a0, a1);
    }

    @Override
    public android.content.res.XmlResourceParser getXml(java.lang.String a0, int a1, android.content.pm.ApplicationInfo a2) {
        return real.getXml(a0, a1, a2);
    }

    @Override
    public boolean hasSystemFeature(java.lang.String a0) {
        return real.hasSystemFeature(a0);
    }

    @Override
    public boolean hasSystemFeature(java.lang.String a0, int a1) {
        return real.hasSystemFeature(a0, a1);
    }

    @Override
    public boolean isInstantApp() {
        return real.isInstantApp();
    }

    @Override
    public boolean isInstantApp(java.lang.String a0) {
        return real.isInstantApp(a0);
    }

    @Override
    public boolean isPermissionRevokedByPolicy(java.lang.String a0, java.lang.String a1) {
        return real.isPermissionRevokedByPolicy(a0, a1);
    }

    @Override
    public boolean isSafeMode() {
        return real.isSafeMode();
    }

    @Override
    public java.util.List<android.content.pm.ResolveInfo> queryBroadcastReceivers(android.content.Intent a0, int a1) {
        return real.queryBroadcastReceivers(a0, a1);
    }

    @Override
    public java.util.List<android.content.pm.ProviderInfo> queryContentProviders(java.lang.String a0, int a1, int a2) {
        return real.queryContentProviders(a0, a1, a2);
    }

    @Override
    public java.util.List<android.content.pm.InstrumentationInfo> queryInstrumentation(java.lang.String a0, int a1) {
        return real.queryInstrumentation(a0, a1);
    }

    @Override
    public java.util.List<android.content.pm.ResolveInfo> queryIntentActivities(android.content.Intent a0, int a1) {
        return real.queryIntentActivities(a0, a1);
    }

    @Override
    public java.util.List<android.content.pm.ResolveInfo> queryIntentActivityOptions(android.content.ComponentName a0, android.content.Intent[] a1, android.content.Intent a2, int a3) {
        return real.queryIntentActivityOptions(a0, a1, a2, a3);
    }

    @Override
    public java.util.List<android.content.pm.ResolveInfo> queryIntentContentProviders(android.content.Intent a0, int a1) {
        return real.queryIntentContentProviders(a0, a1);
    }

    @Override
    public java.util.List<android.content.pm.ResolveInfo> queryIntentServices(android.content.Intent a0, int a1) {
        return real.queryIntentServices(a0, a1);
    }

    @Override
    public java.util.List<android.content.pm.PermissionInfo> queryPermissionsByGroup(java.lang.String a0, int a1) throws android.content.pm.PackageManager.NameNotFoundException {
        return real.queryPermissionsByGroup(a0, a1);
    }

    @Override
    public void removePackageFromPreferred(java.lang.String a0) {
        real.removePackageFromPreferred(a0);
    }

    @Override
    public void removePermission(java.lang.String a0) {
        real.removePermission(a0);
    }

    @Override
    public android.content.pm.ResolveInfo resolveActivity(android.content.Intent a0, int a1) {
        return real.resolveActivity(a0, a1);
    }

    @Override
    public android.content.pm.ProviderInfo resolveContentProvider(java.lang.String a0, int a1) {
        return real.resolveContentProvider(a0, a1);
    }

    @Override
    public android.content.pm.ResolveInfo resolveService(android.content.Intent a0, int a1) {
        return real.resolveService(a0, a1);
    }

    @Override
    public void setApplicationCategoryHint(java.lang.String a0, int a1) {
        real.setApplicationCategoryHint(a0, a1);
    }

    @Override
    public void setApplicationEnabledSetting(java.lang.String a0, int a1, int a2) {
        real.setApplicationEnabledSetting(a0, a1, a2);
    }

    @Override
    public void setComponentEnabledSetting(android.content.ComponentName a0, int a1, int a2) {
        real.setComponentEnabledSetting(a0, a1, a2);
    }

    @Override
    public void setInstallerPackageName(java.lang.String a0, java.lang.String a1) {
        real.setInstallerPackageName(a0, a1);
    }

    @Override
    public void updateInstantAppCookie(byte[] a0) {
        real.updateInstantAppCookie(a0);
    }

    @Override
    public void verifyPendingInstall(int a0, int a1) {
        real.verifyPendingInstall(a0, a1);
    }

}
