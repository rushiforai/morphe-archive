.DEFAULT_GOAL := verify
export TZ := UTC

# Retain the old build while device acceptance is outstanding. No Morphe
# target reads its output or depends on a numbered patch.
ifndef LEGACY
GRADLE := ./gradlew --console plain
CHECK := python tools/morphe/build.py

.PHONY: bundle test verify matrix reproduce sdk
sdk:
	mkdir -p out
	nix build --impure .\#android-sdk -o out/android-sdk

test:
	$(CHECK) strings
	python -m unittest discover -s tools/morphe -p 'test_*.py'
	$(GRADLE) :patches:test :extensions:sofabaton:testDebugUnitTest :extensions:backup:testDebugUnitTest

bundle:
	$(CHECK) strings
	$(GRADLE) :patches:clean
	$(GRADLE) :patches:generatePatchesList
	$(GRADLE) :patches:buildAndroid
	$(CHECK) bundle

ifeq ($(strip $(BUNDLE)),)
verify matrix: bundle
endif
verify matrix:
	$(CHECK) $@

reproduce:
	$(CHECK) reproduce

else
UNSIGNED := out/SofaBaton-unsigned.apk
SIGNED := out/SofaBaton-signed.apk
KEYSTORE := out/test.keystore

.PHONY: decompile decode java patch replay addon hooks test build sign verify reproduce

decompile: decode java

# Optional editable copy. Never overwrite local work, or use it as a build input.
decode patch:
	python android-addon/replay.py decode

java:
	python android-addon/replay.py check
	mkdir -p out
	@jadx --no-res --log-level error -d jadx SofaBaton.apk >out/jadx.log 2>&1 || { \
		status=$$?; \
		echo "JADX reported errors; see out/jadx.log and consult decoded/smali*."; \
		test "$$status" = 3 && rg 'finished with errors' out/jadx.log || exit "$$status"; \
	}

replay:
	python android-addon/replay.py replay

addon:
	python android-addon/build.py compile

# The subprocess owns a fresh temporary decode until all checks have finished.
hooks test build sign verify:
	+python android-addon/replay.py run $(MAKE) --no-print-directory _$@

reproduce:
	+python android-addon/replay.py reproduce $(MAKE) --no-print-directory _build

ifdef X2_STAGE
.PHONY: _hooks _test _build _sign _verify
_hooks:
	python android-addon/check_hooks.py

_test: _hooks
	python android-addon/build.py test

_build: _hooks addon
	apktool b -p "$(X2_STAGE)/framework" "$(X2_STAGE)/decoded" -o "$(UNSIGNED)"
	python android-addon/build.py inject "$(UNSIGNED)"
	unzip -tq "$(UNSIGNED)"
	aapt2 dump packagename "$(UNSIGNED)"

_sign: _build
	@if [ ! -f "$(KEYSTORE)" ]; then \
		keytool -genkeypair -v -keystore "$(KEYSTORE)" \
			-alias sofabaton-test -keyalg RSA -keysize 4096 -validity 10000 \
			-storepass sofabaton-test -keypass sofabaton-test \
			-dname "CN=SofaBaton Test,O=Local,C=US"; \
	fi
	apksigner sign --ks "$(KEYSTORE)" \
		--ks-key-alias sofabaton-test \
		--ks-pass pass:sofabaton-test \
		--key-pass pass:sofabaton-test \
		--out "$(SIGNED)" "$(UNSIGNED)"

_verify: _sign
	apksigner verify --print-certs "$(SIGNED)"
	python android-addon/build.py verify "$(SIGNED)"
	@echo "Package: $$(aapt2 dump packagename "$(SIGNED)")"
	@echo "Size: $$(stat -c%s "$(SIGNED)") bytes"

endif
endif
