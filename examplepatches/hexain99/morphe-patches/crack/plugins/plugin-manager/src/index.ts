// The Palace plugin behind "플러그인 관리": installs Palace plugins in the app from a URL, while it
// runs. The URL names a manifest (manifest.ts), which the user approves; the plugin's bytecode is
// then downloaded, checked against the manifest's SHA-256, run at once, and run again by the loader
// at every launch (UrlPlugins.kt in the Palace extension). Each time the app opens, the manifest
// of every installed plugin is asked for again, and a build it newly names replaces the installed
// one from the next launch on (manager.ts). A plugin installed this way is not part of the build
// and can do whatever a plugin of the build can.
import { sleep } from '../../lib/util.ts';
import { createManager } from './manager.ts';
import { installSettingsUi } from './ui.tsx';

palace.plugin({
  id: 'plugin-manager',
  name: 'Plugin manager',

  init({ onCleanup, logger }) {
    const manager = createManager({
      files: {
        async read(path) {
          return (await palace.native.fileExists(path)) ? palace.native.readFile(path) : null;
        },
        async write(path, text) {
          await palace.native.writeFile(path, text);
        },
        async delete(path) {
          await palace.native.deleteFile(path);
        },
      },
      fetch,
      loader: {
        async bytecodeVersion() {
          return (await palace.native.pluginStatus()).bytecodeVersion;
        },
        async download(url, sha256, id) {
          await palace.native.downloadPlugin(url, sha256, id);
        },
        async run(id) {
          await palace.native.runPlugin(id);
        },
      },
      plugins: palace.plugins,
      log: (message) => logger.log(message),
      warn: (message) => logger.warn(message),
      wait: sleep,
    });
    onCleanup(installSettingsUi(manager));
    // In the background: the app opens without waiting for any server.
    void manager.ready.then(() => manager.checkForUpdates());
  },
});
