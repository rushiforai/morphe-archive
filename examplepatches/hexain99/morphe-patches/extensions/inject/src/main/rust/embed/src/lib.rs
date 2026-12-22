//! Text encoders for palace.native: a tokenizer and a Tract model per pack, behind JNI for
//! EmbedMethods.kt. A pack is a directory with `tokenizer.json` and `model.nnef.tar`, whose model
//! takes token IDs and their mask as two `[1, S]` i64 tensors and gives one pooled vector.

use anyhow::{Context, Result, anyhow, ensure};
use std::path::Path;
use std::sync::Arc;
use tokenizers::{EncodeOptions, Tokenizer};
use tract_nnef::prelude::*;

/// The most tokens of a text the model reads. A memory is a sentence or two, and so is a draft.
const MAX_TOKENS: usize = 128;

pub struct Encoder {
    tokenizer: Tokenizer,
    model: Arc<TypedRunnableModel>,
}

impl Encoder {
    pub fn load(directory: &Path) -> Result<Encoder> {
        let tokenizer = tokenizers::from_file(directory.join("tokenizer.json")).map_err(|e| anyhow!("tokenizer.json: {e}"))?;
        let model = tract_nnef::nnef().model_for_path(directory.join("model.nnef.tar")).context("model.nnef.tar")?;
        ensure!(model.inputs.len() == 2 && model.input_fact(0)?.rank() == 2, "The model does not take IDs and a mask of [1, S]");
        Ok(Encoder { tokenizer, model: model.into_optimized()?.into_runnable()? })
    }

    /// The text's vector, at unit length.
    pub fn embed(&self, text: &str) -> Result<Vec<f32>> {
        let encodings = self.tokenizer.encode(text, &EncodeOptions::default()).wait().map_err(|e| anyhow!("Cannot tokenize: {e}"))?;
        let encoding = encodings.first().ok_or_else(|| anyhow!("The tokenizer gave nothing"))?;
        let mut ids: Vec<i64> = encoding.ids().iter().map(|&id| id as i64).collect();
        ensure!(!ids.is_empty(), "The text has no tokens");
        // A text cut short keeps its closing token, as the tokenizer's own truncation does.
        if ids.len() > MAX_TOKENS {
            let last = ids[ids.len() - 1];
            ids.truncate(MAX_TOKENS);
            ids[MAX_TOKENS - 1] = last;
        }
        let count = ids.len();
        let ids = tract_ndarray::Array2::from_shape_vec((1, count), ids)?;
        let mask = tract_ndarray::Array2::from_elem((1, count), 1i64);
        let outputs = self.model.run(tvec!(Tensor::from(ids).into(), Tensor::from(mask).into()))?;
        let vector = outputs[0].to_plain_array_view::<f32>()?;
        let length = vector.iter().map(|value| value * value).sum::<f32>().sqrt();
        ensure!(length.is_finite() && length > 0.0, "The model gave no usable vector");
        Ok(vector.iter().map(|value| value / length).collect())
    }
}

#[cfg(target_os = "android")]
mod android;
