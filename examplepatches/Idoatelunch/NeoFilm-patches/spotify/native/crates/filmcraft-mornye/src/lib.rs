//! Thin JNI bridge exposing Mornye's Rust extension/download backend
//! (`mornye-extensions` + `mornye-core` + `mornye-network` + `mornye-providers`)
//! to the FilmCraft Spotify Android extension without UniFFI, JNA, or Flutter.
//!
//! All methods return JSON strings or primitives and never panic across JNI.
//! Network/IO methods MUST be called off the Android main thread.

use jni::JNIEnv;
use jni::objects::{JClass, JString};
use jni::sys::{jboolean, jstring};
use mornye_core::filename::{build_filename_json, sanitize_filename};
use mornye_extensions::RuntimeLimits;
use mornye_extensions::backend::Backend;
use mornye_extensions::repository::ExtensionRepository;
use serde_json::{Value, json};
use std::path::{Path, PathBuf};
use std::sync::{Arc, Mutex, OnceLock};
use zeroize::Zeroizing;

mod media_finalize;
mod spotify_ap;

struct EngineState {
    backend: Arc<Backend>,
    repository: Arc<ExtensionRepository>,
    sources_dir: PathBuf,
    data_dir: PathBuf,
    cache_dir: PathBuf,
}

static ENGINE: OnceLock<Mutex<Option<EngineState>>> = OnceLock::new();

fn slot() -> &'static Mutex<Option<EngineState>> {
    ENGINE.get_or_init(|| Mutex::new(None))
}

fn ok_json(data: Value) -> String {
    json!({"ok": true, "data": data}).to_string()
}

fn err_json(msg: impl ToString) -> String {
    json!({"ok": false, "error": msg.to_string()}).to_string()
}

fn get_string(env: &mut JNIEnv, input: JString) -> Result<String, String> {
    env.get_string(&input)
        .map(|s| s.into())
        .map_err(|e| format!("invalid JNI string: {e}"))
}

fn ret_string(env: JNIEnv, value: String) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

fn with_engine<F>(f: F) -> String
where
    F: FnOnce(&EngineState) -> Result<String, String>,
{
    let guard = match slot().lock() {
        Ok(g) => g,
        Err(_) => return err_json("engine state lock poisoned"),
    };
    let Some(state) = guard.as_ref() else {
        return err_json("Mornye engine is not initialized");
    };
    f(state).unwrap_or_else(err_json)
}

/// Clone Arc handles out of the mutex before running blocking network or JS work
/// so cancellation, progress polling, and status queries never block behind a download.
fn clone_backend() -> Result<Arc<Backend>, String> {
    let guard = slot()
        .lock()
        .map_err(|_| "engine state lock poisoned".to_owned())?;
    guard
        .as_ref()
        .map(|s| Arc::clone(&s.backend))
        .ok_or_else(|| "Mornye engine is not initialized".to_owned())
}

fn clone_repo() -> Result<(Arc<Backend>, Arc<ExtensionRepository>), String> {
    let guard = slot()
        .lock()
        .map_err(|_| "engine state lock poisoned".to_owned())?;
    guard
        .as_ref()
        .map(|s| (Arc::clone(&s.backend), Arc::clone(&s.repository)))
        .ok_or_else(|| "Mornye engine is not initialized".to_owned())
}

fn parse_string_array(raw: &str) -> Result<Vec<String>, String> {
    serde_json::from_str(raw).map_err(|e| format!("invalid JSON string array: {e}"))
}

fn apply_allowed_dirs(backend: &Backend, allowed_dirs_json: &str) -> Result<(), String> {
    let raw = parse_string_array(allowed_dirs_json)?;
    let dirs: Vec<PathBuf> = raw
        .into_iter()
        .filter(|s| !s.trim().is_empty())
        .map(PathBuf::from)
        .collect();
    backend
        .environment()
        .set_allowed_download_directories(&dirs)
        .map_err(|e| e.to_string())
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeInit(
    mut env: JNIEnv,
    _class: JClass,
    sources_dir: JString,
    data_dir: JString,
    cache_dir: JString,
    master_key: JString,
    app_version: JString,
    allowed_dirs_json: JString,
    allow_private_network: jboolean,
    allow_http_fallback: jboolean,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let sources_str = get_string(&mut env, sources_dir)?;
        let data_str = get_string(&mut env, data_dir)?;
        let cache_str = get_string(&mut env, cache_dir)?;
        let key = Zeroizing::new(get_string(&mut env, master_key)?);
        let version = get_string(&mut env, app_version)?;
        let allowed_raw = get_string(&mut env, allowed_dirs_json)?;

        let sources = PathBuf::from(&sources_str);
        let data = PathBuf::from(&data_str);
        let cache = PathBuf::from(&cache_str);
        std::fs::create_dir_all(&sources).map_err(|e| format!("create sources dir: {e}"))?;
        std::fs::create_dir_all(&data).map_err(|e| format!("create data dir: {e}"))?;
        std::fs::create_dir_all(&cache).map_err(|e| format!("create cache dir: {e}"))?;

        let mut guard = slot()
            .lock()
            .map_err(|_| "engine state lock poisoned".to_owned())?;
        if let Some(existing) = guard.as_ref() {
            if existing.sources_dir == sources
                && existing.data_dir == data
                && existing.cache_dir == cache
            {
                apply_allowed_dirs(&existing.backend, &allowed_raw)?;
                existing
                    .backend
                    .environment()
                    .set_allow_private_network(allow_private_network != 0)
                    .map_err(|e| e.to_string())?;
                existing
                    .backend
                    .environment()
                    .set_network_compatibility_options(allow_http_fallback != 0)
                    .map_err(|e| e.to_string())?;
                return Ok(ok_json(json!({"reused": true})));
            }
            return Err("Mornye engine already initialized with different directories".into());
        }

        let limits = RuntimeLimits {
            timeout_ms: 45_000,
            ..RuntimeLimits::default()
        };
        let backend = Arc::new(
            Backend::new(&sources, &data, &key, &version, limits).map_err(|e| e.to_string())?,
        );
        let env_handle = backend.environment();
        apply_allowed_dirs(&backend, &allowed_raw)?;
        env_handle
            .set_allow_private_network(allow_private_network != 0)
            .map_err(|e| e.to_string())?;
        env_handle
            .set_network_compatibility_options(allow_http_fallback != 0)
            .map_err(|e| e.to_string())?;

        let repository = Arc::new(env_handle.repository(&cache).map_err(|e| e.to_string())?);
        let loaded = backend.load_all().map_err(|e| e.to_string())?;
        let loaded_val: Value = serde_json::from_str(&loaded).unwrap_or(Value::String(loaded));

        *guard = Some(EngineState {
            backend,
            repository,
            sources_dir: sources,
            data_dir: data,
            cache_dir: cache,
        });
        Ok(ok_json(json!({"reused": false, "loaded": loaded_val})))
    })()
    .unwrap_or_else(err_json);

    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeSetAllowedDirectories(
    mut env: JNIEnv,
    _class: JClass,
    allowed_dirs_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let raw = get_string(&mut env, allowed_dirs_json)?;
        let backend = clone_backend()?;
        apply_allowed_dirs(&backend, &raw)?;
        Ok(ok_json(json!({})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeSetNetworkOptions(
    env: JNIEnv,
    _class: JClass,
    allow_private_network: jboolean,
    allow_http_fallback: jboolean,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let backend = clone_backend()?;
        let handle = backend.environment();
        handle
            .set_allow_private_network(allow_private_network != 0)
            .map_err(|e| e.to_string())?;
        handle
            .set_network_compatibility_options(allow_http_fallback != 0)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeSetRegistryUrls(
    mut env: JNIEnv,
    _class: JClass,
    urls_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let raw = get_string(&mut env, urls_json)?;
        let urls = parse_string_array(&raw)?;
        let (_, repo) = clone_repo()?;
        repo.set_registry_urls(&urls).map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"count": urls.len()})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeFetchCatalog(
    env: JNIEnv,
    _class: JClass,
    force_refresh: jboolean,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let (backend, repo) = clone_repo()?;
        let installed = backend.installed_versions().map_err(|e| e.to_string())?;
        let raw = repo
            .catalog(force_refresh != 0, &installed)
            .map_err(|e| e.to_string())?;
        Ok(raw)
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeDownloadExtension(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
    dest_dir: JString,
    registry_url: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let dest = get_string(&mut env, dest_dir)?;
        let reg = get_string(&mut env, registry_url)?;
        let (_, repo) = clone_repo()?;
        let path = repo
            .download(&id, Path::new(&dest), &reg)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"path": path.to_string_lossy()})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeInstallExtension(
    mut env: JNIEnv,
    _class: JClass,
    package_path: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let path = get_string(&mut env, package_path)?;
        let backend = clone_backend()?;
        let summary = backend.install(Path::new(&path)).map_err(|e| e.to_string())?;
        Ok(summary)
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeUpgradeExtension(
    mut env: JNIEnv,
    _class: JClass,
    package_path: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let path = get_string(&mut env, package_path)?;
        let backend = clone_backend()?;
        let summary = backend.upgrade(Path::new(&path)).map_err(|e| e.to_string())?;
        Ok(summary)
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeRemoveExtension(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let backend = clone_backend()?;
        backend.remove(&id).map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"removed": id})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeListInstalled(
    env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let backend = clone_backend()?;
        backend.installed().map_err(|e| e.to_string())
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeSetExtensionEnabled(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
    enabled: jboolean,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let backend = clone_backend()?;
        backend
            .set_enabled(&id, enabled != 0)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"id": id, "enabled": enabled != 0})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeUpdateExtensionSettings(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
    settings_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let raw = get_string(&mut env, settings_json)?;
        let value = serde_json::from_str(&raw).map_err(|e| format!("invalid settings JSON: {e}"))?;
        let backend = clone_backend()?;
        backend
            .update_settings(&id, value)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"id": id})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeSetProviderPriority(
    mut env: JNIEnv,
    _class: JClass,
    kind: JString,
    ids_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let kind_str = get_string(&mut env, kind)?;
        let ids_raw = get_string(&mut env, ids_json)?;
        let ids = parse_string_array(&ids_raw)?;
        let backend = clone_backend()?;
        backend
            .set_provider_priority(&kind_str, ids)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeDownloadByStrategy(
    mut env: JNIEnv,
    _class: JClass,
    request_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let req = get_string(&mut env, request_json)?;
        let backend = clone_backend()?;
        backend.download_by_strategy(&req, &|| Ok(()))
    })()
    .unwrap_or_else(|e| json!({"success": false, "error": e}).to_string());
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeCancelDownload(
    mut env: JNIEnv,
    _class: JClass,
    item_id: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, item_id)?;
        let backend = clone_backend()?;
        backend
            .environment()
            .download_state()
            .cancel(&id)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"cancelled": id})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeResetDownloadCancel(
    mut env: JNIEnv,
    _class: JClass,
    item_id: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, item_id)?;
        let backend = clone_backend()?;
        backend
            .environment()
            .download_state()
            .cancellation
            .reset_if_idle(&id)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"reset": id})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeAllProgress(
    env: JNIEnv,
    _class: JClass,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let backend = clone_backend()?;
        backend
            .environment()
            .download_state()
            .progress
            .snapshot()
            .map_err(|e| e.to_string())
    })()
    .unwrap_or_else(|_| "{\"items\":{}}".to_owned());
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeEditFileMetadata(
    mut env: JNIEnv,
    _class: JClass,
    file_path: JString,
    metadata_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let path = get_string(&mut env, file_path)?;
        let meta = get_string(&mut env, metadata_json)?;
        let backend = clone_backend()?;
        let val = backend
            .edit_file_metadata(&path, &meta, &|| Ok(()))
            .map_err(|e| e.to_string())?;
        Ok(val.to_string())
    })()
    .unwrap_or_else(|e| json!({"success": false, "error": e}).to_string());
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeBuildFilename(
    mut env: JNIEnv,
    _class: JClass,
    template: JString,
    metadata_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let tmpl = get_string(&mut env, template)?;
        let meta = get_string(&mut env, metadata_json)?;
        build_filename_json(&tmpl, &meta)
    })()
    .unwrap_or_else(|_| String::new());
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeSanitizeFilename(
    mut env: JNIEnv,
    _class: JClass,
    filename: JString,
) -> jstring {
    let out = get_string(&mut env, filename)
        .map(|s| sanitize_filename(&s))
        .unwrap_or_default();
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeReleaseMemory(
    env: JNIEnv,
    _class: JClass,
    under_pressure: jboolean,
) -> jstring {
    let out = with_engine(|state| {
        state
            .backend
            .release_memory(under_pressure != 0)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({})))
    });
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeGetExtensionDetails(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let (backend, sources_dir) = {
            let guard = slot()
                .lock()
                .map_err(|_| "engine state lock poisoned".to_owned())?;
            let state = guard
                .as_ref()
                .ok_or_else(|| "Mornye engine is not initialized".to_owned())?;
            (Arc::clone(&state.backend), state.sources_dir.clone())
        };
        if id.trim().is_empty() || id.contains('/') || id.contains('\\') || id.contains("..") {
            return Err("invalid extension id".into());
        }
        let manifest_path = sources_dir.join(&id).join("manifest.json");
        let manifest_raw = std::fs::read_to_string(&manifest_path)
            .map_err(|e| format!("read manifest for {id}: {e}"))?;
        let manifest_val: Value =
            serde_json::from_str(&manifest_raw).map_err(|e| format!("invalid manifest JSON: {e}"))?;
        let settings_map = backend
            .environment()
            .settings(&id)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({
            "id": id,
            "manifest": manifest_val,
            "settings": settings_map,
        })))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeCheckExtensionHealth(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let backend = clone_backend()?;
        backend.check_extension_health_json(&id, &|| Ok(()))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeResolveRegistryUrl(
    mut env: JNIEnv,
    _class: JClass,
    url: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let raw = get_string(&mut env, url)?;
        let (_, repo) = clone_repo()?;
        let resolved = repo
            .resolve_registry_url(&raw)
            .map_err(|e| e.to_string())?;
        Ok(ok_json(json!({"url": resolved})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeGetExtensionPendingAuth(
    mut env: JNIEnv,
    _class: JClass,
    extension_id: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let id = get_string(&mut env, extension_id)?;
        let backend = clone_backend()?;
        let raw = backend.get_extension_pending_auth_json(&id)?;
        let pending = if raw.trim().is_empty() {
            Value::Null
        } else {
            serde_json::from_str::<Value>(&raw)
                .map_err(|e| format!("invalid pending auth JSON: {e}"))?
        };
        Ok(ok_json(json!({"pending": pending})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeCompleteAuthCallback(
    mut env: JNIEnv,
    _class: JClass,
    expected_extension_id: JString,
    state: JString,
    code_or_grant: JString,
    is_session_grant: jboolean,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let expected = get_string(&mut env, expected_extension_id)?;
        let state_val = Zeroizing::new(get_string(&mut env, state)?);
        let secret = Zeroizing::new(get_string(&mut env, code_or_grant)?);
        let session_grant = is_session_grant != 0;

        if state_val.trim().is_empty() || secret.trim().is_empty() {
            return Err("Callback is missing grant/code or state".into());
        }

        let backend = clone_backend()?;
        let env_handle = backend.environment();
        let resolved_id = env_handle
            .resolve_callback_state(state_val.trim(), !session_grant)
            .map_err(|e| e.to_string())?;

        let expected_trimmed = expected.trim();
        if !expected_trimmed.is_empty() && !resolved_id.eq_ignore_ascii_case(expected_trimmed) {
            return Err("Callback state belongs to a different provider".into());
        }

        let action = if session_grant {
            env_handle
                .set_session_grant(&resolved_id, secret.trim())
                .map_err(|e| e.to_string())?;
            "completeGrant"
        } else {
            env_handle
                .set_auth_code(&resolved_id, secret.trim())
                .map_err(|e| e.to_string())?;
            "completeSpotifyLogin"
        };

        let raw_result = backend
            .invoke_action(&resolved_id, action)
            .map_err(|e| e.to_string())?;
        let parsed: Value = serde_json::from_str(&raw_result)
            .unwrap_or_else(|_| json!({"success": true, "raw": raw_result}));
        if parsed.get("success").and_then(Value::as_bool) == Some(false) {
            let msg = parsed
                .get("error")
                .and_then(Value::as_str)
                .filter(|s| !s.trim().is_empty())
                .unwrap_or("Provider verification action failed");
            return Err(msg.to_owned());
        }
        Ok(ok_json(json!({"extension_id": resolved_id})))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeFinalizeMedia(
    mut env: JNIEnv,
    _class: JClass,
    input_path: JString,
    output_dir: JString,
    decryption_key: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let input = get_string(&mut env, input_path)?;
        let out_dir = get_string(&mut env, output_dir)?;
        let key = Zeroizing::new(get_string(&mut env, decryption_key)?);
        let result = media_finalize::finalize_media(
            Path::new(&input),
            Path::new(&out_dir),
            key.trim(),
        )?;
        Ok(ok_json(json!({
            "file_path": result.file_path.to_string_lossy(),
            "extension": result.extension,
            "action": result.action,
            "codec": result.codec,
        })))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeExchangeOAuthToken(
    mut env: JNIEnv,
    _class: JClass,
    access_token: JString,
    device_id: JString,
    endpoints_json: JString,
) -> jstring {
    let out = (|| -> Result<String, String> {
        let token = Zeroizing::new(get_string(&mut env, access_token)?);
        let dev = get_string(&mut env, device_id)?;
        let eps_raw = get_string(&mut env, endpoints_json)?;
        let endpoints: Vec<String> = serde_json::from_str(&eps_raw).unwrap_or_default();
        let creds = spotify_ap::exchange_oauth_token(&token, &dev, &endpoints)?;
        Ok(ok_json(json!({
            "username": creds.username,
            "auth_blob_b64": creds.auth_blob_b64,
            "cred_type": creds.cred_type,
        })))
    })()
    .unwrap_or_else(err_json);
    ret_string(env, out)
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_dev_filmcraft_extension_spotify_mornye_MornyeNative_nativeShutdown(
    _env: JNIEnv,
    _class: JClass,
) {
    if let Ok(mut guard) = slot().lock()
        && let Some(state) = guard.take()
    {
        state.repository.shutdown();
        state.backend.shutdown();
    }
}
