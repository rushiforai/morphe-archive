# Patches

> Generated from `patches-list.json` — **v1.5.0** (`main`) · **5 patches** across **4 apps** · back to [README](README.md)

---

## Just (Video) Player (com.brouken.player)

| Patch | Details |
|---|---|
| **Use title tag instead of filename** | Reads the title from the media's embedded tags instead of forcing the filename, so media session consumers such as scrobblers get the real track title. |

---

## Niagara Launcher (bitpit.launcher)

**Supported versions:** `1.16.41`

| Patch | Details |
|---|---|
| **Open WeatherMaster** | Opens WeatherMaster instead of OpenWeather when long-pressing the hourly weather strip. WeatherMaster must be installed.<br><sub>Options: WeatherMaster package</sub> |
| **WeatherMaster weather source** | Takes the at-a-glance weather from the patched WeatherMaster app instead of Niagara's own weather service, so no Niagara account is needed. Niagara pulls when the agenda is tapped and whenever WeatherMaster broadcasts new data. Requires the "WeatherMaster weather broadcast" patch applied to WeatherMaster. |

---

## WeatherMaster (com.pranshulgg.weather_master_app)

**Supported versions:** `3.11.1`

| Patch | Details |
|---|---|
| **WeatherMaster weather broadcast** | Shares the default location's weather with the patched Niagara Launcher. After every refresh (background updates and in-app) a broadcast tells Niagara there is new data, and Niagara pulls it over an AIDL service. Requires the "WeatherMaster weather source" patch applied to Niagara Launcher. |

---

## WeatherMaster (Play Store) (com.pranshulgg.weather_master)

**Supported versions:** `3.11.1`

| Patch | Details |
|---|---|
| **WeatherMaster weather broadcast** | Shares the default location's weather with the patched Niagara Launcher. After every refresh (background updates and in-app) a broadcast tells Niagara there is new data, and Niagara pulls it over an AIDL service. Requires the "WeatherMaster weather source" patch applied to Niagara Launcher. |

---
