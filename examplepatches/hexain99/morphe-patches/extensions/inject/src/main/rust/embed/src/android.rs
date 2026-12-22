//! The native methods of EmbedMethods.kt. An encoder crosses to Java as the address of its box,
//! which Java gives back to `embed` and, exactly once, to `release`.

use crate::Encoder;
use jni::EnvUnowned;
use jni::errors::ThrowRuntimeExAndDefault;
use jni::objects::{JClass, JFloatArray, JString};
use jni::sys::jlong;
use std::fmt;
use std::path::Path;

/// Why a call failed, as the message of the RuntimeException Java gets.
#[derive(Debug)]
struct Failure(String);

impl fmt::Display for Failure {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        f.write_str(&self.0)
    }
}

impl std::error::Error for Failure {}

impl From<jni::errors::Error> for Failure {
    fn from(error: jni::errors::Error) -> Failure {
        Failure(error.to_string())
    }
}

impl From<anyhow::Error> for Failure {
    fn from(error: anyhow::Error) -> Failure {
        Failure(format!("{error:#}"))
    }
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_app_crack_extension_EmbedMethods_load<'caller>(mut env: EnvUnowned<'caller>, _class: JClass<'caller>, directory: JString<'caller>) -> jlong {
    env.with_env(|env| -> Result<jlong, Failure> {
        let directory = directory.try_to_string(env)?;
        let encoder = Encoder::load(Path::new(&directory))?;
        Ok(Box::into_raw(Box::new(encoder)) as jlong)
    })
    .resolve::<ThrowRuntimeExAndDefault>()
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_app_crack_extension_EmbedMethods_embed<'caller>(mut env: EnvUnowned<'caller>, _class: JClass<'caller>, encoder: jlong, text: JString<'caller>) -> JFloatArray<'caller> {
    env.with_env(|env| -> Result<JFloatArray<'caller>, Failure> {
        // Java holds the encoder's lock for the call and releases the address only under it.
        let encoder = unsafe { &*(encoder as *const Encoder) };
        let vector = encoder.embed(&text.try_to_string(env)?)?;
        let array = JFloatArray::new(env, vector.len())?;
        array.set_region(env, 0, &vector)?;
        Ok(array)
    })
    .resolve::<ThrowRuntimeExAndDefault>()
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_app_crack_extension_EmbedMethods_release<'caller>(_env: EnvUnowned<'caller>, _class: JClass<'caller>, encoder: jlong) {
    if encoder != 0 {
        drop(unsafe { Box::from_raw(encoder as *mut Encoder) });
    }
}
