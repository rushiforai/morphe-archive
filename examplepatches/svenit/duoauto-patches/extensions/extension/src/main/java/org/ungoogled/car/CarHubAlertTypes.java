package org.ungoogled.car;

/** The DuoAuto server's alert_type names, as the alert types the overlay already has icons for. */
final class CarHubAlertTypes {
    private CarHubAlertTypes() {
    }

    /** 0 for a type the overlay should not show. */
    static int type(String alertType) {
        switch (alertType) {
            case "speed_limit": case "speed_sign": return 8;
            case "speed_camera": case "speed_limit_camera": case "camera": case "camera_ai":
            case "camera_sign": case "traffic_camera": return 2;
            case "traffic_light": return 75;
            case "toll_booth": return 12;
            case "railroad_crossing": return 11;
            case "speed_bump": return 56;
            case "dangerous_curve": return 59;
            case "dangerous_intersection": return 18;
            case "dangerous_merge": return 58;
            case "school_zone": return 57;
            case "residential_start": return 23;
            case "residential_end": return 24;
            case "no_overtaking": case "no_overtaking_start": return 9;
            case "no_overtaking_end": return 10;
            case "no_car": return 26;
            case "no_car_left_turn": case "no_left_turn": return 28;
            case "no_car_right_turn": case "no_right_turn": return 29;
            case "no_u_turn": return 30;
            case "no_parking": return 1002;
            case "no_stopping_and_parking": return 1001;
            case "speed_limit_end": return 0;
            default: return 4;
        }
    }
}
