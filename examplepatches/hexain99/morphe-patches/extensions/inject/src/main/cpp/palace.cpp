// palace.native: installs CrackBridge, a Nitro module (HybridCrackBridge.cpp), as
// globalThis.__palaceNative in each React instance's runtime, before the Palace runtime runs. The
// app's own Nitro Modules library carries it: libpalace.so registers the module there once the
// version checks pass, so NitroModules.createHybridObject('CrackBridge') answers it as well.
//
// The Palace runtime runs before the app's bundle installs Nitro in the runtime, so the install
// gives the runtime what a Nitro Promise needs, a dispatcher onto the JS thread. The app's install
// later replaces it with one of its own. The call invoker schedules work on the JS thread in order
// with script loads and runs none once the runtime is destroyed.

#include "HybridCrackBridge.hpp"

#include <NitroModules/CallInvokerDispatcher.hpp>
#include <NitroModules/HybridNitroModulesProxy.hpp>
#include <NitroModules/HybridObjectRegistry.hpp>
#include <NitroModules/NitroDefines.hpp>
#include <ReactCommon/CallInvokerHolder.h>
#include <android/log.h>
#include <fbjni/fbjni.h>
#include <jsi/jsi.h>

#include <memory>
#include <mutex>
#include <string>

using namespace facebook;
using namespace margelo::nitro;

namespace {

constexpr auto kTag = "CrackInject";
constexpr auto kGlobal = "__palaceNative";

struct JBridge : jni::JavaClass<JBridge> {
  static constexpr auto kJavaDescriptor = "Lapp/crack/extension/Bridge;";
};

void installBridge(jsi::Runtime& rt, const std::shared_ptr<react::CallInvoker>& invoker) {
  // The Palace runtime keeps the object it found first, so a second bundle load must not replace it.
  if (rt.global().hasProperty(rt, kGlobal)) return;

  auto dispatcher = std::make_shared<CallInvokerDispatcher>(invoker);
  Dispatcher::installRuntimeGlobalDispatcher(rt, dispatcher);
  auto bridge = std::make_shared<palace::HybridCrackBridge>();
  bridge->keep(dispatcher);
  rt.global().setProperty(rt, kGlobal, bridge->toObject(rt));
}

/** Bridge.installNative: installs the bridge in the runtime of the React instance the holder is of. */
void install(jni::alias_ref<jclass>, jni::alias_ref<react::CallInvokerHolder::javaobject> callInvokerHolder, jni::alias_ref<jstring> reactNativeVersion) {
  // Neither JSI nor Nitro has a stable ABI: another version lays its classes out differently.
  if (reactNativeVersion->toStdString() != PALACE_REACT_NATIVE_VERSION) {
    jni::throwNewJavaException("java/lang/IllegalStateException", "The bridge is built for React Native %s, and the app runs %s", PALACE_REACT_NATIVE_VERSION, reactNativeVersion->toStdString().c_str());
  }
  auto nitroVersion = std::make_shared<HybridNitroModulesProxy>()->getVersion();
  if (nitroVersion != NITRO_VERSION) {
    jni::throwNewJavaException("java/lang/IllegalStateException", "The bridge is built for Nitro Modules %s, and the app carries %s", NITRO_VERSION, nitroVersion.c_str());
  }
  static std::once_flag registered;
  std::call_once(registered, [] {
    HybridObjectRegistry::registerHybridObjectConstructor(
        "CrackBridge", []() -> std::shared_ptr<HybridObject> { return std::make_shared<palace::HybridCrackBridge>(); });
  });
  auto invoker = callInvokerHolder->cthis()->getCallInvoker();
  invoker->invokeAsync([invoker](jsi::Runtime& rt) {
    try {
      installBridge(rt, invoker);
    } catch (const std::exception& e) {
      __android_log_print(ANDROID_LOG_ERROR, kTag, "Installing palace.native failed: %s", e.what());
    }
  });
}

void runTask(jni::alias_ref<jclass>, jlong task) {
  palace::HybridCrackBridge::runTask(task);
}

}  // namespace

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void*) {
  return jni::initialize(vm, [] {
    JBridge::javaClassStatic()->registerNatives({
        makeNativeMethod("installNative", install),
        makeNativeMethod("runTask", runTask),
    });
  });
}
