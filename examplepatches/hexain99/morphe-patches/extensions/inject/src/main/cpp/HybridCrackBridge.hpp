// CrackBridge, the Nitro module behind palace.native: each method of nitro/src/CrackBridge.nitro.ts
// calls the static method of the same name on Bridge.kt.
#pragma once

#include "HybridCrackBridgeSpec.hpp"

#include <NitroModules/Dispatcher.hpp>
#include <jni.h>

#include <memory>
#include <optional>
#include <string>
#include <unordered_map>
#include <vector>

namespace margelo::nitro::palace {

using SqlValue = std::variant<nitro::NullType, bool, std::shared_ptr<ArrayBuffer>, std::string, double>;

class HybridCrackBridge : public HybridCrackBridgeSpec {
 public:
  HybridCrackBridge() : HybridObject(TAG) {}

  /**
   * Keeps the dispatcher a runtime's Promises settle through for as long as this object lives. Nitro
   * holds only the dispatcher installed last, and the app installs its own after Palace's.
   */
  void keep(std::shared_ptr<Dispatcher> dispatcher) { dispatcher_ = std::move(dispatcher); }

  BridgeInfo info() override;
  void log(const std::string& message) override;
  std::shared_ptr<Promise<bool>> fileExists(const std::string& path) override;
  std::shared_ptr<Promise<std::string>> readFile(const std::string& path) override;
  std::shared_ptr<Promise<void>> writeFile(const std::string& path, const std::string& text) override;
  std::shared_ptr<Promise<void>> appendFile(const std::string& path, const std::string& text) override;
  std::shared_ptr<Promise<bool>> deleteFile(const std::string& path) override;
  std::shared_ptr<Promise<std::optional<std::vector<std::string>>>> listFiles(const std::string& path) override;
  std::shared_ptr<Promise<std::string>> saveTextToDownloads(const std::string& name, const std::string& text, const std::optional<std::string>& mimeType) override;
  std::shared_ptr<Promise<SavedFile>> moveFileToDownloads(const std::string& path, const std::string& name, const std::string& mimeType) override;
  std::shared_ptr<Promise<void>> openFile(const std::string& uri, const std::string& mimeType) override;
  std::shared_ptr<Promise<void>> shareFile(const std::string& uri, const std::string& mimeType) override;
  std::shared_ptr<Promise<PluginStatus>> pluginStatus() override;
  std::shared_ptr<Promise<double>> downloadPlugin(const std::string& url, const std::string& sha256, const std::string& id) override;
  std::shared_ptr<Promise<void>> runPlugin(const std::string& id) override;
  void hideRecents(bool hide) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> utf8Encode(const std::string& text) override;
  std::shared_ptr<Promise<std::string>> utf8Decode(const std::shared_ptr<ArrayBuffer>& bytes) override;
  std::string base64Encode(const std::shared_ptr<ArrayBuffer>& bytes) override;
  std::shared_ptr<ArrayBuffer> base64Decode(const std::string& text) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> randomBytes(double count) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> sha256(const std::shared_ptr<ArrayBuffer>& bytes) override;
  std::shared_ptr<ArrayBuffer> sha256Sync(const std::shared_ptr<ArrayBuffer>& bytes) override;
  std::shared_ptr<ArrayBuffer> hmacSha256Sync(const std::shared_ptr<ArrayBuffer>& key, const std::shared_ptr<ArrayBuffer>& data) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> pbkdf2Sha256(const std::shared_ptr<ArrayBuffer>& password, const std::shared_ptr<ArrayBuffer>& salt, double iterations, double keyBytes) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> aesGcmEncrypt(const std::shared_ptr<ArrayBuffer>& key, const std::shared_ptr<ArrayBuffer>& iv, const std::shared_ptr<ArrayBuffer>& data) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> aesGcmDecrypt(const std::shared_ptr<ArrayBuffer>& key, const std::shared_ptr<ArrayBuffer>& iv, const std::shared_ptr<ArrayBuffer>& data) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> scrypt(const std::shared_ptr<ArrayBuffer>& password, const std::shared_ptr<ArrayBuffer>& salt, double n, double r, double p, double keyBytes) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> chaCha20Poly1305Encrypt(const std::shared_ptr<ArrayBuffer>& key, const std::shared_ptr<ArrayBuffer>& nonce, const std::shared_ptr<ArrayBuffer>& data) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> chaCha20Poly1305Decrypt(const std::shared_ptr<ArrayBuffer>& key, const std::shared_ptr<ArrayBuffer>& nonce, const std::shared_ptr<ArrayBuffer>& data) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> gzip(const std::shared_ptr<ArrayBuffer>& bytes) override;
  std::shared_ptr<Promise<std::shared_ptr<ArrayBuffer>>> gunzip(const std::shared_ptr<ArrayBuffer>& bytes) override;
  std::shared_ptr<Promise<SqlRows>> dbQuery(const std::string& id, const std::string& sql, const std::vector<SqlValue>& args, double transaction) override;
  std::shared_ptr<Promise<double>> dbExecute(const std::string& id, const std::vector<SqlStatement>& statements, double transaction) override;
  std::shared_ptr<Promise<double>> dbBegin(const std::string& id) override;
  std::shared_ptr<Promise<void>> dbCommit(const std::string& id, double transaction) override;
  std::shared_ptr<Promise<void>> dbRollback(const std::string& id, double transaction) override;
  std::shared_ptr<Promise<bool>> holdBackground(const std::string& id, const std::string& title) override;
  std::shared_ptr<Promise<void>> setBackgroundProgress(const std::string& id, const std::string& text, double done, double total) override;
  std::shared_ptr<Promise<void>> setBackgroundLink(const std::string& id, const std::string& link) override;
  std::shared_ptr<Promise<void>> releaseBackground(const std::string& id) override;
  bool ignoresBatteryOptimizations() override;
  void requestIgnoreBatteryOptimizations() override;
  std::shared_ptr<Promise<bool>> embedAvailable() override;
  std::shared_ptr<Promise<std::unordered_map<std::string, double>>> embedFiles(const std::string& pack) override;
  std::shared_ptr<Promise<void>> embedDownload(const std::string& url, const std::string& pack, const std::string& file, const std::string& sha256) override;
  std::shared_ptr<Promise<std::optional<EmbedProgress>>> embedProgress(const std::string& pack, const std::string& file) override;
  std::shared_ptr<Promise<void>> embedCancel(const std::string& pack, const std::string& file) override;
  std::shared_ptr<Promise<void>> embedRemove(const std::string& pack) override;
  std::shared_ptr<Promise<void>> embedLoad(const std::string& pack) override;
  std::shared_ptr<Promise<void>> embedUnload() override;
  std::shared_ptr<Promise<std::vector<double>>> embedText(const std::string& pack, const std::string& text) override;

  /** Bridge.runTask: runs a task that a method handed to Bridge.execute, on the thread Java gave it. */
  static void runTask(jlong task);

 private:
  std::shared_ptr<Dispatcher> dispatcher_;
};

}  // namespace margelo::nitro::palace
