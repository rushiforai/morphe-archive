#!/usr/bin/env python3
"""Build a Google Maps 26.44.06 VehicleEnergyModel (protobuf-lite `cbrq`) for a Jeep Avenger BEV.

Stdlib only, with a tiny protobuf encoder. Schema notes: see the Maps EV project documentation.

Usage:
  build_vem.py                         -> writes avenger_vem.bin / avenger_vem.b64 next to this script
  build_vem.py --out PREFIX            -> PREFIX.bin / PREFIX.b64
  build_vem.py --set key=value ...     -> override any PARAMS entry (numbers or true/false)
  build_vem.py --battery-wh 30000      -> also fill vehicle_info.battery_level_wh (normally left out:
                                          the Maps patch inserts the live value, like rxc.ci())
  build_vem.py --aa-out FILE           -> also write the same model in Android Auto wire form
                                          (EnergyModelControl, i.e. the payload of SensorBatch field 23)
  build_vem.py --print                 -> print the parameter set and derived figures

Structure follows what Maps itself gets from a projected car (grs.x() of the AA message, source_type 1):
vehicle info, road load, drivetrain loss map, battery loss curve, max regen, aux drain by temperature,
charge-time tables per charger power. Numbers are a physics model of the Avenger (see the comments in PARAMS).
"""
import base64
import math
import os
import struct
import sys

# ----------------------------------------------------------------------------------------------
# Parameters (edit here or with --set). Units: W, Wh, kg, m/s, C, N.
PARAMS = {
    # battery
    "capacity_wh": 50800,             # usable capacity (100 % point for Maps' battery %)  [was 51000]
    "pack_voltage_v": 370.0,          # nominal, for I^2R battery loss
    "pack_resistance_ohm": 0.09,      # DC internal resistance (estimate)
    # vehicle
    "mass_kg": 1670,                  # 1595 kerb + 75 driver  [was 1620]
    "cda_m2": 0.74,                   # PHYSICAL Cd x frontal area: 0.33 x 2.25 = 0.74 (km77/EVKX); 17" wheels.
                                      # Fits the measured constant-speed tests (consumption_data.md).  [1.00 in the
                                      # hand-made "+25 %" tuning; that value was a calibration, not a CdA]
    "crr": 0.0095,                    # rolling resistance coefficient (215/60 R17 96H, road, incl. bearings)
    # Calibration on a real 65 km motorway reference trip (25 battery points). Kept apart from the
    # physical values above so the emitted road load = physics x labelled factors (see README "Taratura 2"):
    "real_world_margin": 1.07,        # x on road load A and C: wind, wet road, speed ripple, load. Constant-speed
                                      # tests vs real motorway trips: km77 21.1 -> >22, Automobile-Propre -> 23.0
    "cruise_speed_factor": 1.13,      # owner's real cruise speed / speed Google's server assumes on the route
                                      # (C x k^2). 1.0 = drive at Google's speeds. Server tests: the route is
                                      # computed as if at ~96 km/h energy-equivalent; the owner drives ~115-120
    "stopgo_wh_per_km": 0.0,          # optional urban stop&go loss at 0 km/h average, fading to 0 at
    "stopgo_end_kmh": 70.0,           # stopgo_end_kmh (added to the low-speed drivetrain rows). 0 = off. Enable
                                      # (~60) only if Maps' urban estimates come out ~30 % low (see README)
    "road_linear_n_per_mps": 0.0,     # road-load B term (kept 0, A carries rolling resistance)
    "air_density_ref": 1.225,         # reference air density used to derive C (kg/m^3)
    "outside_temp_c": 20.0,           # vehicle_info.external_temp_celsius (patch may update live)
    "peak_motor_power_w": 115000,
    "heat_pump": True,   # owner: the car has it (30/11/2026)
    "aux_scale": 1.0,                 # multiplier on AUX_TABLE  [1.6 in the "+25 %" tuning: not physical, it
                                      # inflated cold-weather and low-speed consumption]
    # drivetrain loss model (battery terminals -> wheels, excluding battery I^2R):
    #   loss(v, P) = dt_fixed_w + dt_per_mps_w * v + dt_lin * |P| + dt_quad * P^2 / peak_motor_power_w
    "dt_fixed_w": 200.0,
    "dt_per_mps_w": 20.0,             # [30.0 in the "+25 %" tuning]
    "dt_lin": 0.05,
    "dt_quad": 0.03,
    "dt_regen_points": False,         # also emit negative-power (regen) points (Ford sample has none)
    "max_speed_mps": 41.67,           # 150 km/h top speed
    # regen limit
    "regen_max_w": 60000,
    # charging
    "dc_max_w": 100000,               # battery-side peak
    "ac_onboard_w": 11000,            # 3-phase on-board charger
    "eta_ac": 0.90,                   # AC wall -> battery
    "eta_dc": 0.96,                   # DC charger rating -> battery
    "cold_charge_curves": False,      # emit charging_curves_at_temperature (needs live battery temp)
    # provider string written into ModelSource.provider (azus overwrites it with the ayse name)
    "provider": "avenger-companion",
    # ModelSource.source_type (cbrh.e): 2 = VemZero. grs.v() requires 2 on the preferred vehicle's VEM for
    # Maps' VemZero matching (qjc -> qit). 1 = full model, what Maps sets for a projected AA car.
    "source_type": 2,
}

# DC battery-side power vs SoC (%), as a fraction of dc_max_w. Shape from measured sessions: peak ~105 kW
# (charger side) held to ~21 %, then steps ~90 and ~77 kW, below 70 kW from 57 %, ~55 kW at 80 %, under 30 kW
# above 81 % (km77, Automobile-Propre Supertest, ADAC: 10-80 % in 28-31 min, 10-100 % in ~1 h 33).
DC_CURVE = [
    (0, 0.60), (3, 0.85), (6, 0.97), (10, 1.00), (21, 1.00), (23, 0.89), (35, 0.87), (38, 0.77),
    (50, 0.75), (57, 0.68), (65, 0.62), (72, 0.57), (80, 0.52), (81, 0.27), (85, 0.23), (90, 0.14),
    (93, 0.10), (96, 0.07), (100, 0.03),
]

# Aux (HVAC + 12 V + electronics) total drain vs outside temperature, W. No heat pump assumed.
AUX_TABLE = [
    (-22.5, 4800), (-17.5, 4200), (-12.5, 3500), (-7.5, 2800), (-2.5, 2150), (2.5, 1550),
    (7.5, 1000), (12.5, 600), (17.5, 380), (22.5, 300), (27.5, 450), (32.5, 750),
    (37.5, 1100), (42.5, 1500), (47.5, 1900),
]
AUX_TABLE_HEATPUMP_FACTOR = 0.6   # applied below 15 C when heat_pump is true

CHARGER_ROWS_W = [2300, 3700, 7400, 11000, 22000, 50000, 75000, 100000, 150000, 350000]
AC_ROW_LIMIT_W = 22000            # rows <= this are treated as AC (Maps rows carry only power)
HEADROOM_SOC = list(range(0, 91, 5)) + list(range(91, 100)) + [99.5]   # start SoC of each point


# ----------------------------------------------------------------------------------------------
# Tiny protobuf encoder
def varint(n):
    n &= 0xFFFFFFFFFFFFFFFF
    out = bytearray()
    while True:
        c = n & 0x7F
        n >>= 7
        if n:
            out.append(c | 0x80)
        else:
            out.append(c)
            return bytes(out)


def key(field, wt):
    return varint(field << 3 | wt)


def f_int(field, v):        # int32 / int64 / enum / uint32
    return key(field, 0) + varint(int(v))


def f_sint(field, v):       # sint32 (ZigZag)
    v = int(v)
    return key(field, 0) + varint((v << 1) ^ (v >> 31))


def f_bool(field, v):
    return key(field, 0) + varint(1 if v else 0)


def f_float(field, v):
    return key(field, 5) + struct.pack("<f", float(v))


def f_bytes(field, b):
    return key(field, 2) + varint(len(b)) + bytes(b)


def f_str(field, s):
    return f_bytes(field, s.encode("utf-8"))


def f_msg(field, parts):
    return f_bytes(field, b"".join(parts))


def quantity(field, mean):           # cbrd {1 int32 mean}
    return f_msg(field, [f_int(1, int(round(mean)))])


def fquantity(field, mean):          # cbrc {1 float mean}
    return f_msg(field, [f_float(1, mean)])


# ----------------------------------------------------------------------------------------------
# Physics
def interp(table, x):
    if x <= table[0][0]:
        return table[0][1]
    for (x0, y0), (x1, y1) in zip(table, table[1:]):
        if x <= x1:
            return y0 + (y1 - y0) * (x - x0) / (x1 - x0)
    return table[-1][1]


def road_load_coeffs(p):
    """Emitted road load: physics x real_world_margin, aero also x cruise_speed_factor^2."""
    m = p["real_world_margin"]
    a = p["crr"] * p["mass_kg"] * 9.81 * m
    b = p["road_linear_n_per_mps"] * m
    c = 0.5 * p["air_density_ref"] * p["cda_m2"] * m * p["cruise_speed_factor"] ** 2
    return a, b, c


def physical(p):
    """Same parameters without the two calibration factors: the car at a true constant speed."""
    return dict(p, real_world_margin=1.0, cruise_speed_factor=1.0)


def stopgo_w(p, v):
    kmh = v * 3.6
    if p["stopgo_wh_per_km"] <= 0 or kmh >= p["stopgo_end_kmh"]:
        return 0.0
    return p["stopgo_wh_per_km"] * (1 - kmh / p["stopgo_end_kmh"]) * kmh


def drivetrain_loss(p, v, pw):
    return (p["dt_fixed_w"] + p["dt_per_mps_w"] * v + p["dt_lin"] * abs(pw)
            + p["dt_quad"] * pw * pw / p["peak_motor_power_w"] + stopgo_w(p, v))


def wh_per_km(p, kmh, temp=None):
    """Battery Wh/km at constant speed on the flat, from the parameters (not from the built tables)."""
    a, b, c = road_load_coeffs(p)
    v = kmh / 3.6
    pw = (a + b * v + c * v * v) * v
    pb = pw + drivetrain_loss(p, v, pw)
    pb += battery_loss(p, pb) + aux_w(p, p["outside_temp_c"] if temp is None else temp)
    return pb / kmh


def battery_loss(p, pw):
    i = pw / p["pack_voltage_v"]
    return p["pack_resistance_ohm"] * i * i


def aux_w(p, t):
    w = interp(AUX_TABLE, t)
    if p["heat_pump"] and t < 15:
        base = interp(AUX_TABLE, 17.5)
        w = base + (w - base) * AUX_TABLE_HEATPUMP_FACTOR
    return w * p["aux_scale"]


def battery_charge_power(p, soc, charger_w):
    """Battery-side W at SoC % on a charger with this rating."""
    car = interp(DC_CURVE, soc) * p["dc_max_w"]
    if charger_w <= AC_ROW_LIMIT_W:
        return min(min(charger_w, p["ac_onboard_w"]) * p["eta_ac"], car)
    return min(charger_w * p["eta_dc"], car)


def time_to_full_s(p, soc_from, charger_w, step=0.05):
    """Integrate seconds from soc_from % to 100 %."""
    cap = p["capacity_wh"]
    t = 0.0
    s = soc_from
    while s < 100 - 1e-9:
        ds = min(step, 100 - s)
        pw = battery_charge_power(p, s + ds / 2, charger_w)
        t += (cap * ds / 100.0) / pw * 3600.0
        s += ds
    return t


# ----------------------------------------------------------------------------------------------
# Model blocks
def vehicle_info(p, battery_wh=None):
    parts = []
    if battery_wh is not None:
        parts.append(quantity(3, battery_wh))
    parts += [
        quantity(4, p["capacity_wh"]),
        f_float(6, p["air_density_ref"]),
        f_float(7, p["outside_temp_c"]),
        quantity(8, p["mass_kg"]),
        f_int(9, p["peak_motor_power_w"]),
        f_int(10, p["dc_max_w"]),
        f_bool(11, p["heat_pump"]),
    ]
    return parts


def road_load(p):
    a, b, c = road_load_coeffs(p)
    return [fquantity(1, a), fquantity(2, b), fquantity(3, c)]


def drivetrain_losses(p):
    rows = []
    n_speed = 10
    pmax = p["peak_motor_power_w"]
    powers = [round(pmax * k / 23) for k in range(24)]          # 0 .. peak, 24 points
    if p["dt_regen_points"]:
        regen = [-round(p["regen_max_w"] * k / 6) for k in range(6, 0, -1)]
        powers = regen + powers
    for i in range(n_speed):
        v = p["max_speed_mps"] * i / (n_speed - 1)
        pts = []
        for pw in powers:
            loss = drivetrain_loss(p, v, pw)
            pts.append(f_msg(2, ([f_sint(1, pw)] if pw else []) + [quantity(2, loss)]))
        rows.append(f_msg(7, [f_float(1, v)] + pts))
    return rows


def battery_losses(p):
    pts = []
    for k in range(1, 31):
        pw = 5000 * k                                           # 5 .. 150 kW
        pts.append(f_msg(4, [f_sint(1, pw), quantity(2, battery_loss(p, pw))]))
    return pts


def max_regen(p):
    cap = p["capacity_wh"]
    pts = []
    for soc in range(5, 101, 5):
        if soc <= 85:
            w = p["regen_max_w"]
        else:
            w = p["regen_max_w"] * max(0.15, 1 - (soc - 85) / 17.6)
        pts.append(f_msg(1, [f_int(1, round(cap * soc / 100)), f_int(2, round(w))]))
    return pts


def aux_drain(p):
    return [f_msg(7, [f_float(1, t), quantity(4, aux_w(p, t))]) for t, _ in AUX_TABLE]


def charge_rows(p, scale=1.0, cap_w=None):
    """ChargingCurveAtPower rows: points (energy_to_full_wh, time_to_full_s), descending headroom."""
    rows = []
    q = dict(p)
    if cap_w is not None:
        q["dc_max_w"] = min(p["dc_max_w"], cap_w)
    for charger in CHARGER_ROWS_W:
        pts = []
        for soc in HEADROOM_SOC:
            e = round(p["capacity_wh"] * (100 - soc) / 100)
            t = round(time_to_full_s(q, soc, charger) * scale)
            pts.append(f_msg(2, [f_int(1, e), f_int(2, t)]))
        rows.append([f_int(1, charger)] + pts)
    return rows


def charging_curves(p):
    parts = [f_msg(4, r) for r in charge_rows(p)]
    if p["cold_charge_curves"]:
        for temp, cap in ((0.0, 35000), (10.0, 55000), (20.0, 85000), (25.0, None)):
            parts.append(f_msg(5, [f_float(1, temp)] + [f_msg(2, r) for r in charge_rows(p, cap_w=cap)]))
    return parts


def model_source(p):
    # is_demo (field 2) left unset: only Maps' demo/fake models set it.
    return [f_str(1, p["provider"]), f_int(3, p["source_type"])]


def build(p, battery_wh=None):
    return b"".join([
        f_msg(1, vehicle_info(p, battery_wh)),
        f_msg(2, road_load(p)),
        f_msg(4, max_regen(p)),
        *aux_drain(p),
        f_msg(8, charging_curves(p)),
        f_msg(10, drivetrain_losses(p)),
        f_msg(11, battery_losses(p)),
        f_msg(12, model_source(p)),
    ])


# AA wire form (EnergyModelControl / cdra) for aa-proxy style injection. Inverse of grs.x().
def build_aa(p, battery_wh=None):
    # AA numbering: mass at 2 (Maps 8), battery temp at 8 (Maps 12)
    vi_aa = []
    if battery_wh is not None:
        vi_aa.append(quantity(3, battery_wh))
    vi_aa += [quantity(2, p["mass_kg"]), quantity(4, p["capacity_wh"]), f_float(6, p["air_density_ref"]),
              f_float(7, p["outside_temp_c"]), f_int(9, p["peak_motor_power_w"]), f_int(10, p["dc_max_w"]),
              f_bool(11, p["heat_pump"])]
    rows = [f_msg(1, r) for r in charge_rows(p)]
    return b"".join([
        f_msg(1, vi_aa),
        f_msg(2, road_load(p)),
        f_msg(3, drivetrain_losses(p)),
        f_msg(4, max_regen(p)),
        f_msg(5, battery_losses(p)),
        *aux_drain(p),
        f_msg(8, rows),
    ])


def parse_value(s):
    if s.lower() in ("true", "false"):
        return s.lower() == "true"
    try:
        return int(s)
    except ValueError:
        try:
            return float(s)
        except ValueError:
            return s


def main(argv):
    p = dict(PARAMS)
    here = os.path.dirname(os.path.abspath(__file__))
    out = os.path.join(here, "avenger_vem")
    battery_wh = None
    aa_out = None
    show = False
    i = 0
    while i < len(argv):
        a = argv[i]
        if a == "--set":
            k, v = argv[i + 1].split("=", 1)
            if k not in p:
                sys.exit("unknown parameter: " + k)
            p[k] = parse_value(v)
            i += 2
        elif a == "--out":
            out = argv[i + 1]
            i += 2
        elif a == "--battery-wh":
            battery_wh = int(argv[i + 1])
            i += 2
        elif a == "--aa-out":
            aa_out = argv[i + 1]
            i += 2
        elif a == "--print":
            show = True
            i += 1
        else:
            sys.exit(__doc__)
    data = build(p, battery_wh)
    with open(out + ".bin", "wb") as fh:
        fh.write(data)
    with open(out + ".b64", "w") as fh:
        fh.write(base64.b64encode(data).decode("ascii") + "\n")
    print("wrote %s.bin (%d bytes) and %s.b64" % (out, len(data), out))
    if aa_out:
        aa = build_aa(p, battery_wh)
        with open(aa_out, "wb") as fh:
            fh.write(aa)
        print("wrote %s (%d bytes, AA EnergyModelControl)" % (aa_out, len(aa)))
    if show:
        a, b, c = road_load_coeffs(p)
        print("params:", p)
        print("road load A=%.1f N  B=%.2f  C=%.4f N/(m/s)^2" % (a, b, c))
        print("  km/h   physical (true constant speed)   emitted (what Maps gets, at Google's speed)")
        for kmh in (30, 50, 70, 90, 110, 120, 130):
            print("  %4d   %6.0f Wh/km                      %6.0f Wh/km" % (
                kmh, wh_per_km(physical(p), kmh), wh_per_km(p, kmh)))
        t = (time_to_full_s(p, 10, 150000) - time_to_full_s(p, 80, 150000)) / 60
        print("  DC 10->80 %% on 150 kW: %.1f min" % t)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
