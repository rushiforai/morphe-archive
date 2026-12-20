/*
 * Minimal C11 ABI subset matching Microsoft ONNX Runtime C API v26 (v1.28.2).
 *
 * Derived from onnxruntime_c_api.h (MIT License, Copyright (c) Microsoft Corporation).
 * Preserves the exact OrtApiBase and OrtApi function-table slot indices and enum values
 * required by rambler_ort_jni.c, verified at compile time with _Static_assert.
 */
#ifndef RAMBLER_ORT_ABI_H
#define RAMBLER_ORT_ABI_H

#include <stddef.h>
#include <stdint.h>

#define ORT_API_VERSION 26u
typedef char ORTCHAR_T;

typedef enum OrtLoggingLevel {
    ORT_LOGGING_LEVEL_VERBOSE = 0,
    ORT_LOGGING_LEVEL_INFO = 1,
    ORT_LOGGING_LEVEL_WARNING = 2,
    ORT_LOGGING_LEVEL_ERROR = 3,
    ORT_LOGGING_LEVEL_FATAL = 4
} OrtLoggingLevel;

typedef enum GraphOptimizationLevel {
    ORT_DISABLE_ALL = 0,
    ORT_ENABLE_BASIC = 1,
    ORT_ENABLE_EXTENDED = 2,
    ORT_ENABLE_LAYOUT = 3,
    ORT_ENABLE_ALL = 99
} GraphOptimizationLevel;

typedef enum ONNXTensorElementDataType {
    ONNX_TENSOR_ELEMENT_DATA_TYPE_UNDEFINED = 0,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_FLOAT = 1,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_UINT8 = 2,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_INT8 = 3,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_UINT16 = 4,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_INT16 = 5,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_INT32 = 6,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_INT64 = 7,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_STRING = 8,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_BOOL = 9,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_FLOAT16 = 10,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_DOUBLE = 11,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_UINT32 = 12,
    ONNX_TENSOR_ELEMENT_DATA_TYPE_UINT64 = 13
} ONNXTensorElementDataType;

typedef enum OrtAllocatorType {
    OrtInvalidAllocator = -1,
    OrtDeviceAllocator = 0,
    OrtArenaAllocator = 1,
    OrtReadOnlyAllocator = 2
} OrtAllocatorType;

typedef enum OrtMemType {
    OrtMemTypeCPUInput = -2,
    OrtMemTypeCPUOutput = -1,
    OrtMemTypeCPU = OrtMemTypeCPUOutput,
    OrtMemTypeDefault = 0
} OrtMemType;

#define ORT_OPAQUE_TYPE(name) \
    struct Ort##name;         \
    typedef struct Ort##name Ort##name

ORT_OPAQUE_TYPE(Env);
ORT_OPAQUE_TYPE(Status);
ORT_OPAQUE_TYPE(MemoryInfo);
ORT_OPAQUE_TYPE(Session);
ORT_OPAQUE_TYPE(Value);
ORT_OPAQUE_TYPE(RunOptions);
ORT_OPAQUE_TYPE(TensorTypeAndShapeInfo);
ORT_OPAQUE_TYPE(Allocator);
ORT_OPAQUE_TYPE(SessionOptions);
#undef ORT_OPAQUE_TYPE

struct OrtApi;

typedef struct OrtApiBase {
    const struct OrtApi* (*GetApi)(uint32_t version);
    const char* (*GetVersionString)(void);
} OrtApiBase;

typedef struct OrtApi {
    void* _pad_0_1[2];
    const char* (*GetErrorMessage)(const OrtStatus* status);                                  /* 2 */
    OrtStatus* (*CreateEnv)(OrtLoggingLevel log_level, const char* logid, OrtEnv** out);      /* 3 */
    void* _pad_4_6[3];
    OrtStatus* (*CreateSession)(const OrtEnv* env, const ORTCHAR_T* model_path,               /* 7 */
                                const OrtSessionOptions* options, OrtSession** out);
    void* _pad_8[1];
    OrtStatus* (*Run)(OrtSession* session, const OrtRunOptions* run_options,                  /* 9 */
                      const char* const* input_names, const OrtValue* const* inputs,
                      size_t input_len, const char* const* output_names,
                      size_t output_names_len, OrtValue** outputs);
    OrtStatus* (*CreateSessionOptions)(OrtSessionOptions** options);                          /* 10 */
    void* _pad_11_22[12];
    OrtStatus* (*SetSessionGraphOptimizationLevel)(OrtSessionOptions* options,                 /* 23 */
                                                   GraphOptimizationLevel level);
    OrtStatus* (*SetIntraOpNumThreads)(OrtSessionOptions* options, int intra_op_num_threads); /* 24 */
    OrtStatus* (*SetInterOpNumThreads)(OrtSessionOptions* options, int inter_op_num_threads); /* 25 */
    void* _pad_26_48[23];
    OrtStatus* (*CreateTensorWithDataAsOrtValue)(const OrtMemoryInfo* info, void* p_data,     /* 49 */
                                                 size_t p_data_len, const int64_t* shape,
                                                 size_t shape_len, ONNXTensorElementDataType type,
                                                 OrtValue** out);
    void* _pad_50[1];
    OrtStatus* (*GetTensorMutableData)(OrtValue* value, void** out);                          /* 51 */
    void* _pad_52_59[8];
    OrtStatus* (*GetTensorElementType)(const OrtTensorTypeAndShapeInfo* info,                 /* 60 */
                                       ONNXTensorElementDataType* out);
    OrtStatus* (*GetDimensionsCount)(const OrtTensorTypeAndShapeInfo* info, size_t* out);     /* 61 */
    OrtStatus* (*GetDimensions)(const OrtTensorTypeAndShapeInfo* info, int64_t* dim_values,   /* 62 */
                                size_t dim_values_length);
    void* _pad_63[1];
    OrtStatus* (*GetTensorShapeElementCount)(const OrtTensorTypeAndShapeInfo* info,           /* 64 */
                                             size_t* out);
    OrtStatus* (*GetTensorTypeAndShape)(const OrtValue* value,                                /* 65 */
                                        OrtTensorTypeAndShapeInfo** out);
    void* _pad_66_68[3];
    OrtStatus* (*CreateCpuMemoryInfo)(OrtAllocatorType type, OrtMemType mem_type,           /* 69 */
                                      OrtMemoryInfo** out);
    void* _pad_70_77[8];
    OrtStatus* (*GetAllocatorWithDefaultOptions)(OrtAllocator** out);                         /* 78 */
    void* _pad_79_92[14];
    void (*ReleaseStatus)(OrtStatus* input);                                                  /* 93 */
    void* _pad_94[1];
    void (*ReleaseSession)(OrtSession* input);                                                /* 95 */
    void (*ReleaseValue)(OrtValue* input);                                                    /* 96 */
    void* _pad_97_98[2];
    void (*ReleaseTensorTypeAndShapeInfo)(OrtTensorTypeAndShapeInfo* input);                  /* 99 */
    void (*ReleaseSessionOptions)(OrtSessionOptions* input);                                  /* 100 */
    void* _pad_101_418[318];
} OrtApi;

#define RAMBLER_ORT_SLOT_ASSERT(field, slot) \
    _Static_assert(offsetof(OrtApi, field) == (size_t)(slot) * sizeof(void*), \
                   "OrtApi ABI slot mismatch: " #field)

_Static_assert(sizeof(OrtApiBase) == 2u * sizeof(void*), "OrtApiBase size mismatch");
_Static_assert(offsetof(OrtApiBase, GetApi) == 0u, "GetApi offset mismatch");
_Static_assert(offsetof(OrtApiBase, GetVersionString) == sizeof(void*), "GetVersionString offset mismatch");
_Static_assert(sizeof(OrtApi) == 419u * sizeof(void*), "OrtApi total slot size mismatch");

RAMBLER_ORT_SLOT_ASSERT(GetErrorMessage, 2);
RAMBLER_ORT_SLOT_ASSERT(CreateEnv, 3);
RAMBLER_ORT_SLOT_ASSERT(CreateSession, 7);
RAMBLER_ORT_SLOT_ASSERT(Run, 9);
RAMBLER_ORT_SLOT_ASSERT(CreateSessionOptions, 10);
RAMBLER_ORT_SLOT_ASSERT(SetSessionGraphOptimizationLevel, 23);
RAMBLER_ORT_SLOT_ASSERT(SetIntraOpNumThreads, 24);
RAMBLER_ORT_SLOT_ASSERT(SetInterOpNumThreads, 25);
RAMBLER_ORT_SLOT_ASSERT(CreateTensorWithDataAsOrtValue, 49);
RAMBLER_ORT_SLOT_ASSERT(GetTensorMutableData, 51);
RAMBLER_ORT_SLOT_ASSERT(GetTensorElementType, 60);
RAMBLER_ORT_SLOT_ASSERT(GetDimensionsCount, 61);
RAMBLER_ORT_SLOT_ASSERT(GetDimensions, 62);
RAMBLER_ORT_SLOT_ASSERT(GetTensorShapeElementCount, 64);
RAMBLER_ORT_SLOT_ASSERT(GetTensorTypeAndShape, 65);
RAMBLER_ORT_SLOT_ASSERT(CreateCpuMemoryInfo, 69);
RAMBLER_ORT_SLOT_ASSERT(GetAllocatorWithDefaultOptions, 78);
RAMBLER_ORT_SLOT_ASSERT(ReleaseStatus, 93);
RAMBLER_ORT_SLOT_ASSERT(ReleaseSession, 95);
RAMBLER_ORT_SLOT_ASSERT(ReleaseValue, 96);
RAMBLER_ORT_SLOT_ASSERT(ReleaseTensorTypeAndShapeInfo, 99);
RAMBLER_ORT_SLOT_ASSERT(ReleaseSessionOptions, 100);

#undef RAMBLER_ORT_SLOT_ASSERT

#endif /* RAMBLER_ORT_ABI_H */
