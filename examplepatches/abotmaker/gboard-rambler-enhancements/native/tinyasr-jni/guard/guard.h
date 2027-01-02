/*
 * The functions of tinyasr.h and tinylid.h that can fail inside, with their panics caught: see
 * src/lib.rs. The declarations follow the originals.
 */
#ifndef TINYASR_GUARD_H
#define TINYASR_GUARD_H

#include "tinyasr.h"
#include "tinylid.h"

/* 1 if a call below panicked on this thread since the last time this was asked. */
int32_t guard_take_panic(void);

__typeof__(tinyasr_load_file) guarded_tinyasr_load_file;
__typeof__(tinyasr_set_para_file) guarded_tinyasr_set_para_file;
__typeof__(tinyasr_free) guarded_tinyasr_free;
__typeof__(tinyasr_set_threads) guarded_tinyasr_set_threads;
__typeof__(tinyasr_session_new) guarded_tinyasr_session_new;
__typeof__(tinyasr_session_set_context) guarded_tinyasr_session_set_context;
__typeof__(tinyasr_session_push) guarded_tinyasr_session_push;
__typeof__(tinyasr_session_finish) guarded_tinyasr_session_finish;
__typeof__(tinyasr_session_free) guarded_tinyasr_session_free;
__typeof__(tinyasr_file_new) guarded_tinyasr_file_new;
__typeof__(tinyasr_file_set_context) guarded_tinyasr_file_set_context;
__typeof__(tinyasr_file_push) guarded_tinyasr_file_push;
__typeof__(tinyasr_file_finish) guarded_tinyasr_file_finish;
__typeof__(tinyasr_file_next) guarded_tinyasr_file_next;
__typeof__(tinyasr_file_free) guarded_tinyasr_file_free;
__typeof__(tinylid_load) guarded_tinylid_load;
__typeof__(tinylid_set_vad) guarded_tinylid_set_vad;
__typeof__(tinylid_speech) guarded_tinylid_speech;
__typeof__(tinylid_predict) guarded_tinylid_predict;
__typeof__(tinylid_free) guarded_tinylid_free;

#endif
