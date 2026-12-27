rpc.exports = {
  test() {
    return new Promise((resolve, reject) => Java.perform(() => {
      let prefs, imgPrefs;
      let oldVideo, oldImg, hadVideo, hadImg;
      try {
        const app = Java.use('android.app.ActivityThread').currentApplication();
        const pkg = String(app.getPackageName());
        if (!/^app\.haiagaru\.verify\.parityaudit(191|226|242)$/.test(pkg)) throw Error('Not an isolated audit package');
        const H = Java.use('app.morphe.extension.chmate.Haiagaru');
        const V = Java.use('app.morphe.extension.chmate.VideoViewerActivity');
        const I = Java.use('app.morphe.extension.chmate.ImgurWebUpload');
        const M = Java.use('app.morphe.extension.chmate.HaiagaruMegaSync');
        prefs = H.preferences(app);
        imgPrefs = app.getSharedPreferences('haiagaru_imgur_web', 0);
        hadVideo = prefs.contains('videoViewerEnabled'); oldVideo = prefs.getBoolean('videoViewerEnabled', true);
        hadImg = imgPrefs.contains('enabled'); oldImg = imgPrefs.getBoolean('enabled', false);
        const check = (value, message) => { if (!value) throw Error(message); };
        prefs.edit().remove('videoViewerEnabled').commit();
        imgPrefs.edit().remove('enabled').commit();
        check(V.installed(app), 'video marker missing');
        check(I.supported(app), 'Imgur marker or version missing');
        check(M.installed(app), 'MEGA marker missing');
        check(H.videoViewerEnabled(), 'video default should be enabled');
        check(!I.enabled(), 'Imgur default should be disabled');
        prefs.edit().putBoolean('videoViewerEnabled', false).commit();
        imgPrefs.edit().putBoolean('enabled', true).commit();
        check(!H.videoViewerEnabled(), 'video toggle off failed');
        check(I.enabled(), 'Imgur toggle on failed');
        prefs.edit().putBoolean('videoViewerEnabled', true).commit();
        imgPrefs.edit().putBoolean('enabled', false).commit();
        check(H.videoViewerEnabled(), 'video toggle on failed');
        check(!I.enabled(), 'Imgur toggle off failed');
        resolve({version: pkg.slice(-3), video: true, imgur: true, mega: true});
      } catch (e) { reject(Error(String(e.stack || e))); }
      finally {
        if (prefs && hadVideo !== undefined) {
          const edit = prefs.edit(); if (hadVideo) edit.putBoolean('videoViewerEnabled', oldVideo); else edit.remove('videoViewerEnabled'); edit.commit();
        }
        if (imgPrefs && hadImg !== undefined) {
          const edit = imgPrefs.edit(); if (hadImg) edit.putBoolean('enabled', oldImg); else edit.remove('enabled'); edit.commit();
        }
      }
    }));
  }
};
