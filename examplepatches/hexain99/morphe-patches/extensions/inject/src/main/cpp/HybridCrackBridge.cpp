#include "HybridCrackBridge.hpp"

#include <NitroModules/NitroDefines.hpp>
#include <fbjni/fbjni.h>

#include <exception>
#include <functional>
#include <stdexcept>
#include <type_traits>
#include <utility>

using namespace facebook;

namespace margelo::nitro::palace {

namespace {

struct JBridge : jni::JavaClass<JBridge> {
  static constexpr auto kJavaDescriptor = "Lapp/crack/extension/Bridge;";
};

using JObjects = jni::JArrayClass<jobject>;
using JRows = jni::JArrayClass<JObjects::javaobject>;
using JStrings = jni::JArrayClass<jstring>;
using Bytes = std::shared_ptr<ArrayBuffer>;

template <typename Signature>
auto java(const char* name) {
  return JBridge::javaClassStatic()->getStaticMethod<Signature>(name);
}

const auto bridge = [] { return JBridge::javaClassStatic(); };

/** What JavaScript sees of a failure: the Java stack trace, which Bridge.describe also logs. */
std::string describe(const std::exception_ptr& failure) {
  try {
    std::rethrow_exception(failure);
  } catch (const jni::JniException& e) {
    static const auto describe = java<jstring(jthrowable)>("describe");
    return describe(bridge(), e.getThrowable().get())->toStdString();
  } catch (const std::exception& e) {
    return e.what();
  } catch (...) {
    return "Unknown error";
  }
}

/** Runs a method that answers at once, on the JS thread. Nitro turns what it throws into a JavaScript Error. */
template <typename Work>
auto sync(Work&& work) {
  try {
    return work();
  } catch (const jni::JniException&) {
    throw std::runtime_error(describe(std::current_exception()));
  }
}

/**
 * Prepares JNI arguments on the JS thread, runs the work on one of Java's background threads, and
 * settles the Promise with what either returns or throws.
 */
template <typename Result, typename Prepare>
std::shared_ptr<Promise<Result>> async(Prepare&& prepare) {
  try {
    auto work = prepare();
    auto promise = Promise<Result>::create();
    auto task = std::make_unique<std::function<void()>>([promise, work = std::move(work)]() mutable {
      try {
        if constexpr (std::is_void_v<Result>) {
          work();
          promise->resolve();
        } else {
          promise->resolve(work());
        }
      } catch (...) {
        promise->reject(std::make_exception_ptr(std::runtime_error(describe(std::current_exception()))));
      }
    });
    static const auto execute = java<void(jlong)>("execute");
    execute(bridge(), reinterpret_cast<jlong>(task.get()));
    // Java owns the task from here and hands it to runTask exactly once.
    task.release();
    return promise;
  } catch (...) {
    return Promise<Result>::rejected(std::make_exception_ptr(std::runtime_error(describe(std::current_exception()))));
  }
}

jni::local_ref<jstring> localText(const std::string& value) {
  static const auto constructor = jni::JString::javaClassStatic()->getConstructor<jstring(jbyteArray, jstring)>();
  static const auto utf8 = jni::make_global(jni::make_jstring("UTF-8"));
  auto array = jni::JArrayByte::newArray(value.size());
  if (!value.empty()) {
    array->setRegion(0, static_cast<jsize>(value.size()), reinterpret_cast<const jbyte*>(value.data()));
  }
  return jni::JString::javaClassStatic()->newObject(constructor, array.get(), utf8.get());
}

jni::global_ref<jstring> text(const std::string& value) {
  return jni::make_global(localText(value));
}

jni::local_ref<jbyteArray> localBytes(const Bytes& buffer) {
  if (!buffer) throw std::invalid_argument("ArrayBuffer is null");
  auto size = buffer->size();
  auto array = jni::JArrayByte::newArray(size);
  if (size > 0) {
    auto* data = buffer->data();
    if (!data) throw std::invalid_argument("ArrayBuffer has no data");
    array->setRegion(0, static_cast<jsize>(size), reinterpret_cast<const jbyte*>(data));
  }
  return array;
}

/** A copy of the buffer, since JavaScript's own is only readable on the JS thread. */
jni::global_ref<jbyteArray> bytes(const Bytes& buffer) {
  return jni::make_global(localBytes(buffer));
}

Bytes buffer(jni::alias_ref<jbyteArray> array) {
  auto size = array->size();
  auto result = ArrayBuffer::allocate(size);
  if (size > 0) {
    array->getRegion(0, static_cast<jsize>(size), reinterpret_cast<jbyte*>(result->data()));
  }
  return result;
}

/** A SQLite value as Java takes it: null, a Boolean, a Double, a String, or a byte[]. */
jni::local_ref<jobject> javaValue(const SqlValue& value) {
  return std::visit(
      [](const auto& each) -> jni::local_ref<jobject> {
        using T = std::decay_t<decltype(each)>;
        if constexpr (std::is_same_v<T, nitro::NullType>) {
          return nullptr;
        } else if constexpr (std::is_same_v<T, bool>) {
          return jni::JBoolean::valueOf(each);
        } else if constexpr (std::is_same_v<T, double>) {
          return jni::JDouble::valueOf(each);
        } else if constexpr (std::is_same_v<T, std::string>) {
          return localText(each);
        } else {
          return localBytes(each);
        }
      },
      value);
}

jni::local_ref<JObjects> javaValues(const std::vector<SqlValue>& values) {
  auto array = JObjects::newArray(values.size());
  for (size_t i = 0; i < values.size(); i++) array->setElement(i, javaValue(values[i]).get());
  return array;
}

/** A SQLite value as Java gives it: null, a Double, a String, or a byte[]. */
SqlValue sqlValue(jni::alias_ref<jobject> value) {
  if (!value) return nitro::null;
  if (value->isInstanceOf(jni::JDouble::javaClassStatic())) return jni::static_ref_cast<jni::JDouble>(value)->value();
  if (value->isInstanceOf(jni::JString::javaClassStatic())) return jni::static_ref_cast<jni::JString>(value)->toStdString();
  return buffer(jni::static_ref_cast<jbyteArray>(value));
}

std::vector<std::string> strings(jni::alias_ref<JStrings> array) {
  std::vector<std::string> result;
  auto size = array->size();
  result.reserve(size);
  for (size_t i = 0; i < size; i++) result.push_back(array->getElement(i)->toStdString());
  return result;
}

std::vector<double> doubles(jni::alias_ref<jdoubleArray> array) {
  auto size = array->size();
  std::vector<double> result(size);
  if (size > 0) array->getRegion(0, static_cast<jsize>(size), result.data());
  return result;
}

}  // namespace

void HybridCrackBridge::runTask(jlong task) {
  std::unique_ptr<std::function<void()>> work(reinterpret_cast<std::function<void()>*>(task));
  (*work)();
}

BridgeInfo HybridCrackBridge::info() {
  return BridgeInfo("CrackInject", 2, NITRO_VERSION);
}

void HybridCrackBridge::log(const std::string& message) {
  sync([&] {
    static const auto method = java<void(jstring)>("log");
    method(bridge(), localText(message).get());
  });
}

std::shared_ptr<Promise<bool>> HybridCrackBridge::fileExists(const std::string& path) {
  return async<bool>([&] {
    return [path = text(path)] {
      static const auto method = java<jboolean(jstring)>("fileExists");
      return static_cast<bool>(method(bridge(), path.get()));
    };
  });
}

std::shared_ptr<Promise<std::string>> HybridCrackBridge::readFile(const std::string& path) {
  return async<std::string>([&] {
    return [path = text(path)] {
      static const auto method = java<jstring(jstring)>("readFile");
      return method(bridge(), path.get())->toStdString();
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::writeFile(const std::string& path, const std::string& contents) {
  return async<void>([&] {
    return [path = text(path), contents = text(contents)] {
      static const auto method = java<void(jstring, jstring)>("writeFile");
      method(bridge(), path.get(), contents.get());
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::appendFile(const std::string& path, const std::string& contents) {
  return async<void>([&] {
    return [path = text(path), contents = text(contents)] {
      static const auto method = java<void(jstring, jstring)>("appendFile");
      method(bridge(), path.get(), contents.get());
    };
  });
}

std::shared_ptr<Promise<bool>> HybridCrackBridge::deleteFile(const std::string& path) {
  return async<bool>([&] {
    return [path = text(path)] {
      static const auto method = java<jboolean(jstring)>("deleteFile");
      return static_cast<bool>(method(bridge(), path.get()));
    };
  });
}

std::shared_ptr<Promise<std::optional<std::vector<std::string>>>> HybridCrackBridge::listFiles(const std::string& path) {
  return async<std::optional<std::vector<std::string>>>([&] {
    return [path = text(path)]() -> std::optional<std::vector<std::string>> {
      static const auto method = java<JStrings::javaobject(jstring)>("listFiles");
      auto names = method(bridge(), path.get());
      if (!names) return std::nullopt;
      return strings(names);
    };
  });
}

std::shared_ptr<Promise<std::string>> HybridCrackBridge::saveTextToDownloads(const std::string& name, const std::string& contents, const std::optional<std::string>& mimeType) {
  return async<std::string>([&] {
    return [name = text(name), contents = text(contents), mimeType = text(mimeType.value_or("text/plain"))] {
      static const auto method = java<jstring(jstring, jstring, jstring)>("saveTextToDownloads");
      return method(bridge(), name.get(), contents.get(), mimeType.get())->toStdString();
    };
  });
}

std::shared_ptr<Promise<SavedFile>> HybridCrackBridge::moveFileToDownloads(const std::string& path, const std::string& name, const std::string& mimeType) {
  return async<SavedFile>([&] {
    return [path = text(path), name = text(name), mimeType = text(mimeType)] {
      static const auto method = java<JStrings::javaobject(jstring, jstring, jstring)>("moveFileToDownloads");
      auto saved = strings(method(bridge(), path.get(), name.get(), mimeType.get()));
      return SavedFile(saved.at(0), saved.at(1));
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::openFile(const std::string& uri, const std::string& mimeType) {
  return async<void>([&] {
    return [uri = text(uri), mimeType = text(mimeType)] {
      static const auto method = java<void(jstring, jstring)>("openFile");
      method(bridge(), uri.get(), mimeType.get());
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::shareFile(const std::string& uri, const std::string& mimeType) {
  return async<void>([&] {
    return [uri = text(uri), mimeType = text(mimeType)] {
      static const auto method = java<void(jstring, jstring)>("shareFile");
      method(bridge(), uri.get(), mimeType.get());
    };
  });
}

std::shared_ptr<Promise<PluginStatus>> HybridCrackBridge::pluginStatus() {
  return async<PluginStatus>([] {
    return [] {
      static const auto method = java<jint()>("bytecodeVersion");
      return PluginStatus(method(bridge()));
    };
  });
}

std::shared_ptr<Promise<double>> HybridCrackBridge::downloadPlugin(const std::string& url, const std::string& sha256, const std::string& id) {
  return async<double>([&] {
    return [url = text(url), sha256 = text(sha256), id = text(id)] {
      static const auto method = java<jint(jstring, jstring, jstring)>("downloadPlugin");
      return static_cast<double>(method(bridge(), url.get(), sha256.get(), id.get()));
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::runPlugin(const std::string& id) {
  return async<void>([&] {
    return [id = text(id)] {
      static const auto method = java<void(jstring)>("runPlugin");
      method(bridge(), id.get());
    };
  });
}

void HybridCrackBridge::hideRecents(bool hide) {
  sync([&] {
    static const auto method = java<void(jboolean)>("hideRecents");
    method(bridge(), hide);
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::utf8Encode(const std::string& value) {
  return async<Bytes>([&] {
    return [value = text(value)] {
      static const auto method = java<jbyteArray(jstring)>("utf8Encode");
      return buffer(method(bridge(), value.get()));
    };
  });
}

std::shared_ptr<Promise<std::string>> HybridCrackBridge::utf8Decode(const Bytes& input) {
  return async<std::string>([&] {
    return [input = bytes(input)] {
      static const auto method = java<jstring(jbyteArray)>("utf8Decode");
      return method(bridge(), input.get())->toStdString();
    };
  });
}

std::string HybridCrackBridge::base64Encode(const Bytes& input) {
  return sync([&] {
    static const auto method = java<jstring(jbyteArray)>("base64Encode");
    return method(bridge(), localBytes(input).get())->toStdString();
  });
}

Bytes HybridCrackBridge::base64Decode(const std::string& value) {
  return sync([&] {
    static const auto method = java<jbyteArray(jstring)>("base64Decode");
    return buffer(method(bridge(), localText(value).get()));
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::randomBytes(double count) {
  return async<Bytes>([count] {
    return [count] {
      static const auto method = java<jbyteArray(jdouble)>("randomBytes");
      return buffer(method(bridge(), count));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::sha256(const Bytes& input) {
  return async<Bytes>([&] {
    return [input = bytes(input)] {
      static const auto method = java<jbyteArray(jbyteArray)>("sha256");
      return buffer(method(bridge(), input.get()));
    };
  });
}

Bytes HybridCrackBridge::sha256Sync(const Bytes& input) {
  return sync([&] {
    static const auto method = java<jbyteArray(jbyteArray)>("sha256Sync");
    return buffer(method(bridge(), localBytes(input).get()));
  });
}

Bytes HybridCrackBridge::hmacSha256Sync(const Bytes& key, const Bytes& data) {
  return sync([&] {
    static const auto method = java<jbyteArray(jbyteArray, jbyteArray)>("hmacSha256Sync");
    return buffer(method(bridge(), localBytes(key).get(), localBytes(data).get()));
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::pbkdf2Sha256(const Bytes& password, const Bytes& salt, double iterations, double keyBytes) {
  return async<Bytes>([&] {
    return [password = bytes(password), salt = bytes(salt), iterations, keyBytes] {
      static const auto method = java<jbyteArray(jbyteArray, jbyteArray, jdouble, jdouble)>("pbkdf2Sha256");
      return buffer(method(bridge(), password.get(), salt.get(), iterations, keyBytes));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::aesGcmEncrypt(const Bytes& key, const Bytes& iv, const Bytes& data) {
  return async<Bytes>([&] {
    return [key = bytes(key), iv = bytes(iv), data = bytes(data)] {
      static const auto method = java<jbyteArray(jbyteArray, jbyteArray, jbyteArray)>("aesGcmEncrypt");
      return buffer(method(bridge(), key.get(), iv.get(), data.get()));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::aesGcmDecrypt(const Bytes& key, const Bytes& iv, const Bytes& data) {
  return async<Bytes>([&] {
    return [key = bytes(key), iv = bytes(iv), data = bytes(data)] {
      static const auto method = java<jbyteArray(jbyteArray, jbyteArray, jbyteArray)>("aesGcmDecrypt");
      return buffer(method(bridge(), key.get(), iv.get(), data.get()));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::scrypt(const Bytes& password, const Bytes& salt, double n, double r, double p, double keyBytes) {
  return async<Bytes>([&] {
    return [password = bytes(password), salt = bytes(salt), n, r, p, keyBytes] {
      static const auto method = java<jbyteArray(jbyteArray, jbyteArray, jdouble, jdouble, jdouble, jdouble)>("scrypt");
      return buffer(method(bridge(), password.get(), salt.get(), n, r, p, keyBytes));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::chaCha20Poly1305Encrypt(const Bytes& key, const Bytes& nonce, const Bytes& data) {
  return async<Bytes>([&] {
    return [key = bytes(key), nonce = bytes(nonce), data = bytes(data)] {
      static const auto method = java<jbyteArray(jbyteArray, jbyteArray, jbyteArray)>("chaCha20Poly1305Encrypt");
      return buffer(method(bridge(), key.get(), nonce.get(), data.get()));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::chaCha20Poly1305Decrypt(const Bytes& key, const Bytes& nonce, const Bytes& data) {
  return async<Bytes>([&] {
    return [key = bytes(key), nonce = bytes(nonce), data = bytes(data)] {
      static const auto method = java<jbyteArray(jbyteArray, jbyteArray, jbyteArray)>("chaCha20Poly1305Decrypt");
      return buffer(method(bridge(), key.get(), nonce.get(), data.get()));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::gzip(const Bytes& input) {
  return async<Bytes>([&] {
    return [input = bytes(input)] {
      static const auto method = java<jbyteArray(jbyteArray)>("gzip");
      return buffer(method(bridge(), input.get()));
    };
  });
}

std::shared_ptr<Promise<Bytes>> HybridCrackBridge::gunzip(const Bytes& input) {
  return async<Bytes>([&] {
    return [input = bytes(input)] {
      static const auto method = java<jbyteArray(jbyteArray)>("gunzip");
      return buffer(method(bridge(), input.get()));
    };
  });
}

std::shared_ptr<Promise<SqlRows>> HybridCrackBridge::dbQuery(const std::string& id, const std::string& sql, const std::vector<SqlValue>& args, double transaction) {
  return async<SqlRows>([&] {
    return [id = text(id), sql = text(sql), args = jni::make_global(javaValues(args)), transaction] {
      // Java answers the column names, then one array of values for each row.
      static const auto method = java<JObjects::javaobject(jstring, jstring, JObjects::javaobject, jdouble)>("dbQuery");
      auto result = method(bridge(), id.get(), sql.get(), args.get(), transaction);
      auto javaRows = jni::static_ref_cast<JRows>(result->getElement(1));
      SqlRows rows;
      rows.columns = strings(jni::static_ref_cast<JStrings>(result->getElement(0)));
      auto count = javaRows->size();
      rows.rows.reserve(count);
      for (size_t i = 0; i < count; i++) {
        auto javaRow = javaRows->getElement(i);
        std::vector<SqlValue> row;
        row.reserve(rows.columns.size());
        for (size_t column = 0; column < rows.columns.size(); column++) row.push_back(sqlValue(javaRow->getElement(column)));
        rows.rows.push_back(std::move(row));
      }
      return rows;
    };
  });
}

std::shared_ptr<Promise<double>> HybridCrackBridge::dbExecute(const std::string& id, const std::vector<SqlStatement>& statements, double transaction) {
  return async<double>([&] {
    auto sql = JStrings::newArray(statements.size());
    auto args = JRows::newArray(statements.size());
    for (size_t i = 0; i < statements.size(); i++) {
      sql->setElement(i, localText(statements[i].sql).get());
      args->setElement(i, javaValues(statements[i].args).get());
    }
    return [id = text(id), sql = jni::make_global(sql), args = jni::make_global(args), transaction] {
      static const auto method = java<jdouble(jstring, JStrings::javaobject, JRows::javaobject, jdouble)>("dbExecute");
      return static_cast<double>(method(bridge(), id.get(), sql.get(), args.get(), transaction));
    };
  });
}

std::shared_ptr<Promise<double>> HybridCrackBridge::dbBegin(const std::string& id) {
  return async<double>([&] {
    return [id = text(id)] {
      static const auto method = java<jdouble(jstring)>("dbBegin");
      return static_cast<double>(method(bridge(), id.get()));
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::dbCommit(const std::string& id, double transaction) {
  return async<void>([&] {
    return [id = text(id), transaction] {
      static const auto method = java<void(jstring, jdouble)>("dbCommit");
      method(bridge(), id.get(), transaction);
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::dbRollback(const std::string& id, double transaction) {
  return async<void>([&] {
    return [id = text(id), transaction] {
      static const auto method = java<void(jstring, jdouble)>("dbRollback");
      method(bridge(), id.get(), transaction);
    };
  });
}

std::shared_ptr<Promise<bool>> HybridCrackBridge::holdBackground(const std::string& id, const std::string& title) {
  return async<bool>([&] {
    return [id = text(id), title = text(title)] {
      static const auto method = java<jboolean(jstring, jstring)>("holdBackground");
      return static_cast<bool>(method(bridge(), id.get(), title.get()));
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::setBackgroundProgress(const std::string& id, const std::string& progress, double done, double total) {
  return async<void>([&] {
    return [id = text(id), progress = text(progress), done, total] {
      static const auto method = java<void(jstring, jstring, jdouble, jdouble)>("setBackgroundProgress");
      method(bridge(), id.get(), progress.get(), done, total);
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::setBackgroundLink(const std::string& id, const std::string& link) {
  return async<void>([&] {
    return [id = text(id), link = text(link)] {
      static const auto method = java<void(jstring, jstring)>("setBackgroundLink");
      method(bridge(), id.get(), link.get());
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::releaseBackground(const std::string& id) {
  return async<void>([&] {
    return [id = text(id)] {
      static const auto method = java<void(jstring)>("releaseBackground");
      method(bridge(), id.get());
    };
  });
}

bool HybridCrackBridge::ignoresBatteryOptimizations() {
  return sync([] {
    static const auto method = java<jboolean()>("ignoresBatteryOptimizations");
    return static_cast<bool>(method(bridge()));
  });
}

void HybridCrackBridge::requestIgnoreBatteryOptimizations() {
  sync([] {
    static const auto method = java<void()>("requestIgnoreBatteryOptimizations");
    method(bridge());
  });
}

std::shared_ptr<Promise<bool>> HybridCrackBridge::embedAvailable() {
  return async<bool>([] {
    return [] {
      static const auto method = java<jboolean()>("embedAvailable");
      return static_cast<bool>(method(bridge()));
    };
  });
}

std::shared_ptr<Promise<std::unordered_map<std::string, double>>> HybridCrackBridge::embedFiles(const std::string& pack) {
  return async<std::unordered_map<std::string, double>>([&] {
    return [pack = text(pack)] {
      // Java answers the names, then their sizes.
      static const auto method = java<JObjects::javaobject(jstring)>("embedFiles");
      auto result = method(bridge(), pack.get());
      auto names = strings(jni::static_ref_cast<JStrings>(result->getElement(0)));
      auto sizes = doubles(jni::static_ref_cast<jdoubleArray>(result->getElement(1)));
      std::unordered_map<std::string, double> files;
      for (size_t i = 0; i < names.size(); i++) files.emplace(std::move(names[i]), sizes[i]);
      return files;
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::embedDownload(const std::string& url, const std::string& pack, const std::string& file, const std::string& sha256) {
  return async<void>([&] {
    return [url = text(url), pack = text(pack), file = text(file), sha256 = text(sha256)] {
      static const auto method = java<void(jstring, jstring, jstring, jstring)>("embedDownload");
      method(bridge(), url.get(), pack.get(), file.get(), sha256.get());
    };
  });
}

std::shared_ptr<Promise<std::optional<EmbedProgress>>> HybridCrackBridge::embedProgress(const std::string& pack, const std::string& file) {
  return async<std::optional<EmbedProgress>>([&] {
    return [pack = text(pack), file = text(file)]() -> std::optional<EmbedProgress> {
      static const auto method = java<jdoubleArray(jstring, jstring)>("embedProgress");
      auto progress = method(bridge(), pack.get(), file.get());
      if (!progress) return std::nullopt;
      auto values = doubles(progress);
      return EmbedProgress(values.at(0), values.at(1));
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::embedCancel(const std::string& pack, const std::string& file) {
  return async<void>([&] {
    return [pack = text(pack), file = text(file)] {
      static const auto method = java<void(jstring, jstring)>("embedCancel");
      method(bridge(), pack.get(), file.get());
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::embedRemove(const std::string& pack) {
  return async<void>([&] {
    return [pack = text(pack)] {
      static const auto method = java<void(jstring)>("embedRemove");
      method(bridge(), pack.get());
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::embedLoad(const std::string& pack) {
  return async<void>([&] {
    return [pack = text(pack)] {
      static const auto method = java<void(jstring)>("embedLoad");
      method(bridge(), pack.get());
    };
  });
}

std::shared_ptr<Promise<void>> HybridCrackBridge::embedUnload() {
  return async<void>([] {
    return [] {
      static const auto method = java<void()>("embedUnload");
      method(bridge());
    };
  });
}

std::shared_ptr<Promise<std::vector<double>>> HybridCrackBridge::embedText(const std::string& pack, const std::string& value) {
  return async<std::vector<double>>([&] {
    return [pack = text(pack), value = text(value)] {
      static const auto method = java<jfloatArray(jstring, jstring)>("embedText");
      auto vector = method(bridge(), pack.get(), value.get());
      auto size = vector->size();
      std::vector<float> floats(size);
      if (size > 0) vector->getRegion(0, static_cast<jsize>(size), floats.data());
      return std::vector<double>(floats.begin(), floats.end());
    };
  });
}

}  // namespace margelo::nitro::palace
