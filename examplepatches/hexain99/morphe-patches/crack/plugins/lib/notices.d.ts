// The open-source notices of what the plugins ship, which build.mjs reads when it builds a plugin
// that imports them: Palace's license, then each npm package Rolldown leaves code of in the bundle,
// then each Java, native, and Cargo library the Inject extension packs, which the Gradle build lists.
declare module 'palace:notices' {
  interface Notice {
    name: string;
    /** Empty for Palace, which has no version of its own. */
    version: string;
    /** An SPDX identifier, such as "MIT". */
    license: string;
    /** The source repository, or empty. */
    url: string;
    /** The license file as the package ships it. */
    text: string;
  }
  export const NOTICES: Array<Notice>;
}
