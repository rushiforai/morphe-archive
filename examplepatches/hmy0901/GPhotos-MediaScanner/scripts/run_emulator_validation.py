import os
import subprocess
import time
import struct
import io
import sqlite3

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SDK = os.environ.get('ANDROID_SDK_ROOT') or os.environ.get('ANDROID_HOME') or os.path.join(REPO_ROOT, 'tools', 'android-sdk')
AVD_HOME = os.environ.get('ANDROID_AVD_HOME') or os.path.join(REPO_ROOT, 'tools', 'avd')
ADB = os.path.join(SDK, 'platform-tools', 'adb.exe' if os.name == 'nt' else 'adb')
EMU = os.path.join(SDK, 'emulator', 'emulator.exe' if os.name == 'nt' else 'emulator')

MICROG_APK = os.environ.get('MICROG_APK', '')
PATCHED_APK = os.environ.get('PATCHED_APK') or os.path.join(
    REPO_ROOT, 'patches', 'build', 'patched-apks', 'GooglePhotos-v7.92.0.977185651-Morphe-MediaScanner-signed.apk'
)
PKG = 'app.morphe.android.apps.photos'

def run_adb(args, check=False, timeout=60):
    if args and args[0] not in ('devices', 'start-server', 'kill-server', 'connect'):
        cmd = [ADB, '-s', 'emulator-5554'] + args
    else:
        cmd = [ADB] + args
    return subprocess.run(cmd, text=True, capture_output=True, encoding='utf-8', errors='replace', check=check, timeout=timeout)

def build_synthetic_jpeg(width=1920, height=1080):
    buf = io.BytesIO()
    buf.write(b'\xFF\xD8\xFF\xE0\x00\x10JFIF\x00\x01\x01\x01\x00\x60\x00\x60\x00\x00')
    buf.write(b'\xFF\xC0\x00\x11\x08')
    buf.write(struct.pack('>HH', height, width))
    buf.write(b'\x03\x01\x11\x00\x02\x11\x00\x03\x11\x00')
    buf.write(b'\xFF\xDA\x00\x08\x01\x01\x00\x00\x3F\x00')
    buf.write(bytes([i & 0xFF for i in range(512)]))
    buf.write(b'\xFF\xD9')
    return buf.getvalue()

def build_synthetic_png(width=1280, height=720):
    buf = io.BytesIO()
    buf.write(b'\x89PNG\r\n\x1a\n')
    buf.write(struct.pack('>I4sII5sI', 13, b'IHDR', width, height, b'\x08\x02\x00\x00\x00', 0))
    buf.write(bytes([i & 0xFF for i in range(256)]))
    return buf.getvalue()

def build_synthetic_mp4(width=1920, height=1080, duration_ms=6000):
    buf = io.BytesIO()
    buf.write(struct.pack('>I4s4sI4s', 20, b'ftyp', b'mp42', 0, b'isom'))
    buf.write(struct.pack('>I4s', 8 + 1024, b'mdat') + bytes(1024))
    mvhd = struct.pack('>I4sIIII', 108, b'mvhd', 0, 3846444800, 3846444800, 1000) + struct.pack('>I', duration_ms) + bytes(80)
    matrix = struct.pack('>9i', 0x00010000, 0, 0, 0, 0x00010000, 0, 0, 0, 0x40000000)
    tkhd = struct.pack('>I4sI', 92, b'tkhd', 7) + bytes(36) + matrix + struct.pack('>II', width << 16, height << 16)
    trak = struct.pack('>I4s', 8 + len(tkhd), b'trak') + tkhd
    moov = struct.pack('>I4s', 8 + len(mvhd) + len(trak), b'moov') + mvhd + trak
    buf.write(moov)
    return buf.getvalue()

def ensure_emulator_connected(timeout_sec=180):
    start = time.time()
    while time.time() - start < timeout_sec:
        run_adb(['connect', 'localhost:5555'])
        devs = run_adb(['devices']).stdout
        if 'emulator-5554\tdevice' in devs:
            res = run_adb(['shell', 'getprop', 'sys.boot_completed'])
            if res.stdout.strip() == '1':
                return True
        time.sleep(2)
    return False

def main():
    env = os.environ.copy()
    env['ANDROID_SDK_ROOT'] = SDK
    env['ANDROID_HOME'] = SDK
    env['ANDROID_AVD_HOME'] = AVD_HOME

    run_adb(['start-server'])
    print('1. Starting headless Android emulator (morphe_gphotos_avd)...')
    log_file = open('tools/emulator_run.log', 'w', encoding='utf-8', errors='replace')
    emu_proc = subprocess.Popen(
        [EMU, '-avd', 'morphe_gphotos_avd', '-no-window', '-no-audio', '-no-boot-anim', '-gpu', 'swiftshader_indirect', '-no-snapshot', '-port', '5554'],
        env=env,
        stdout=log_file,
        stderr=subprocess.STDOUT
    )

    try:
        print('2. Waiting for emulator to boot...')
        if not ensure_emulator_connected(180):
            raise RuntimeError('Emulator failed to boot within 180s')
        print('   Emulator booted and connected!')

        run_adb(['root'])
        time.sleep(3)
        ensure_emulator_connected(30)

        print('3. Installing MicroG (GmsCore) and Patched Google Photos APK...')
        if os.path.exists(MICROG_APK):
            r_mg = run_adb(['install', '-r', '-g', MICROG_APK], timeout=180)
            print('   MicroG install:', r_mg.stdout.strip())

        r_gp = run_adb(['install', '-r', '-g', PATCHED_APK], timeout=240)
        print('   Patched Google Photos install:', r_gp.stdout.strip(), r_gp.stderr.strip())
        if 'Success' not in r_gp.stdout:
            raise RuntimeError(f'APK installation failed: {r_gp.stdout} {r_gp.stderr}')

        # Grant storage, media, and All Files Access (for Android 11-15 FUSE visibility of unindexed files)
        for perm in [
            'android.permission.READ_EXTERNAL_STORAGE',
            'android.permission.WRITE_EXTERNAL_STORAGE',
            'android.permission.READ_MEDIA_IMAGES',
            'android.permission.READ_MEDIA_VIDEO',
            'android.permission.ACCESS_MEDIA_LOCATION',
        ]:
            run_adb(['shell', 'pm', 'grant', PKG, perm])
        r_appops = run_adb(['shell', 'appops', 'set', '--uid', PKG, 'MANAGE_EXTERNAL_STORAGE', 'allow'])
        print('   appops MANAGE_EXTERNAL_STORAGE:', r_appops.stdout.strip(), r_appops.stderr.strip())

        print('4. Staging synthetic media files on device and verifying native MediaStore is empty...')
        os.makedirs('tools/synthetic_push', exist_ok=True)
        f_cam1 = 'tools/synthetic_push/FYT_CAM_001.jpg'
        f_cam2 = 'tools/synthetic_push/FYT_CAM_002.jpg'
        f_dash = 'tools/synthetic_push/FYT_DASHCAM_001.mp4'
        f_pic = 'tools/synthetic_push/FYT_SCREEN_001.png'

        open(f_cam1, 'wb').write(build_synthetic_jpeg(4032, 3024))
        open(f_cam2, 'wb').write(build_synthetic_jpeg(1920, 1080))
        open(f_dash, 'wb').write(build_synthetic_mp4(1920, 1080, 7500))
        open(f_pic, 'wb').write(build_synthetic_png(1280, 720))

        # Write directly to /data/media/0 (lower filesystem beneath /sdcard) so Android's
        # native MediaProvider FUSE does NOT index them — simulating an empty/broken MediaStore!
        run_adb(['shell', 'mkdir -p /data/media/0/DCIM/Camera /data/media/0/DCIM/Dashcam /data/media/0/Pictures/HeadUnit'])
        run_adb(['push', f_cam1, '/data/media/0/DCIM/Camera/FYT_CAM_001.jpg'])
        run_adb(['push', f_cam2, '/data/media/0/DCIM/Camera/FYT_CAM_002.jpg'])
        run_adb(['push', f_dash, '/data/media/0/DCIM/Dashcam/FYT_DASHCAM_001.mp4'])
        run_adb(['push', f_pic, '/data/media/0/Pictures/HeadUnit/FYT_SCREEN_001.png'])
        run_adb(['shell', 'chown -R media_rw:media_rw /data/media/0/DCIM /data/media/0/Pictures/HeadUnit && chmod -R 664 /data/media/0/DCIM/Camera/* /data/media/0/DCIM/Dashcam/* /data/media/0/Pictures/HeadUnit/*'])

        ls_check = run_adb(['shell', 'ls -la /sdcard/DCIM/Camera/ /sdcard/DCIM/Dashcam/ /sdcard/Pictures/HeadUnit/'])
        print('   Files physically on /sdcard:\n' + ls_check.stdout.strip())
        ms_check = run_adb(['shell', "content query --uri content://media/external/file --projection _id:_display_name --where \"_display_name LIKE 'FYT_%'\""])
        print('   Native MediaStore query for FYT_% BEFORE app launch:', ms_check.stdout.strip())

        print('5. Launching Patched Google Photos and triggering Independent Media Scanner...')
        run_adb(['logcat', '-c'])
        run_adb(['shell', 'am', 'start', '-n', f'{PKG}/com.google.android.apps.photos.home.HomeActivity'])
        time.sleep(12)
        run_adb(['shell', 'am', 'broadcast', '-a', 'app.morphe.gphotos.ACTION_RESCAN', '-p', PKG, '--ez', 'full_scan', 'true'])
        time.sleep(15)

        # Capture screenshot of Google Photos running on the emulator
        os.makedirs('reports', exist_ok=True)
        with open('reports/emulator-gphotos-runtime.png', 'wb') as sf:
            subprocess.run([ADB, '-s', 'emulator-5554', 'exec-out', 'screencap', '-p'], stdout=sf, timeout=30)

        print('6. Collecting MorpheMediaScanner logcat and database evidence...')
        logs = run_adb(['logcat', '-d', '-s', 'MorpheMediaScanner:*'])
        print('=== LOGCAT (MorpheMediaScanner) ===\n' + logs.stdout)

        crash_logs = run_adb(['logcat', '-d', '-s', 'AndroidRuntime:E'])
        if crash_logs.stdout.strip():
            print('=== AndroidRuntime Errors ===\n' + crash_logs.stdout[-1500:])

        # Force-stop app cleanly before pulling SQLite WAL databases so WAL is flushed cleanly
        run_adb(['shell', 'am', 'force-stop', PKG])
        time.sleep(2)

        os.makedirs('tools/runtime_db_dump', exist_ok=True)
        db_list = run_adb(['shell', 'ls', '-la', f'/data/data/{PKG}/databases/'])
        print('=== App Databases Directory ===\n' + db_list.stdout)

        for db_name in [
            'morphe_gphotos_media_scanner.db',
            'morphe_gphotos_media_scanner.db-wal',
            'morphe_gphotos_media_scanner.db-shm',
            'gphotos-1.db',
            'gphotos-1.db-wal',
            'gphotos-1.db-shm',
            'media_store_extras',
            'media_store_extras-wal',
            'media_store_extras-shm',
        ]:
            run_adb(['pull', f'/data/data/{PKG}/databases/{db_name}', f'tools/runtime_db_dump/{db_name}'])

        # Inspect pulled SQLite databases
        scanner_db_path = 'tools/runtime_db_dump/morphe_gphotos_media_scanner.db'
        if os.path.exists(scanner_db_path):
            conn = sqlite3.connect(scanner_db_path)
            print('=== scanner_meta ===', conn.execute('SELECT * FROM scanner_meta').fetchall())
            rows = conn.execute('SELECT _id, _display_name, _data, relative_path, mime_type, media_type, width, height, duration, bucket_display_name FROM scanner_media_items WHERE is_deleted = 0 ORDER BY _id').fetchall()
            print(f'=== Scanner DB Active Rows ({len(rows)}) ===')
            for r in rows:
                print('  ', r)
            conn.close()

        mse_db_path = 'tools/runtime_db_dump/media_store_extras'
        if os.path.exists(mse_db_path):
            conn = sqlite3.connect(mse_db_path)
            tables = [r[0] for r in conn.execute("SELECT name FROM sqlite_master WHERE type='table'").fetchall()]
            print('=== media_store_extras tables ===', tables)
            for tbl in ['mediastore_sync', 'media_store_extension']:
                if tbl in tables:
                    cnt = conn.execute(f'SELECT COUNT(*) FROM {tbl}').fetchone()[0]
                    print(f'   {tbl}: count={cnt}')
                    for row in conn.execute(f'SELECT * FROM {tbl} LIMIT 10').fetchall():
                        print('     ', row[:10])
            conn.close()

        gphotos_db_path = 'tools/runtime_db_dump/gphotos-1.db'
        if os.path.exists(gphotos_db_path):
            conn = sqlite3.connect(gphotos_db_path)
            for tbl in ['local_media', 'media', 'backup_queue', 'backup_item_status']:
                try:
                    cnt = conn.execute(f'SELECT COUNT(*) FROM {tbl}').fetchone()[0]
                    print(f'=== gphotos-1.db table {tbl}: count={cnt} ===')
                    if cnt > 0 and tbl == 'local_media':
                        rows = conn.execute('SELECT _id, dedup_key, content_uri, filepath, folder_name, bucket_id, in_camera_folder, width, height FROM local_media LIMIT 10').fetchall()
                        for r in rows:
                            print('   LocalMedia:', r)
                except Exception as e:
                    print(f'   Table {tbl} note: {e}')
            conn.close()

    finally:
        print('7. Stopping emulator...')
        run_adb(['emu', 'kill'])
        try:
            emu_proc.terminate()
            log_file.close()
        except Exception:
            pass

if __name__ == '__main__':
    main()
