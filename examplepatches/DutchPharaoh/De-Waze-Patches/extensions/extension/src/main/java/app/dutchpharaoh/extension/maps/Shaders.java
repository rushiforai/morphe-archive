package app.dutchpharaoh.extension.maps;

final class Shaders {
    /** Bends a square piece of world map around the ball. "cap" closes the gap at the poles. */
    static final String TILE_VERTEX = ""
            + "precision highp float;\n"
            + "attribute vec2 p;\n"
            + "uniform mat4 m;\n"
            + "uniform vec3 tile;\n" // x, y, 1 / number of tiles across
            + "uniform vec4 part;\n" // where in the picture: left, top, width, height
            + "uniform float cap;\n" // 1 north, -1 south, 0 the tile itself
            + "varying vec2 uv;\n"
            + "varying vec3 at;\n"
            + "varying float pole;\n"
            + "void main() {\n"
            + "  pole = 0.0;\n"
            + "  float lng = (tile.x + p.x) * tile.z * 6.28318531 - 3.14159265;\n"
            + "  float h = 3.14159265 * (1.0 - 2.0 * (tile.y + p.y) * tile.z);\n"
            + "  float lat = atan(0.5 * (exp(h) - exp(-h)));\n"
            + "  float v = p.y;\n"
            + "  if (cap > 0.5) { lat = mix(1.57079633, 1.48442223, p.y); v = 0.0; pole = 1.0 - p.y; }\n"
            + "  if (cap < -0.5) { lat = mix(-1.48442223, -1.57079633, p.y); v = 1.0; pole = p.y; }\n"
            + "  at = vec3(cos(lat) * cos(lng), cos(lat) * sin(lng), sin(lat));\n"
            + "  uv = part.xy + vec2(p.x, v) * part.zw;\n"
            + "  gl_Position = m * vec4(at, 1.0);\n"
            + "}\n";

    static final String TILE_FRAGMENT = ""
            + "precision highp float;\n"
            + "uniform sampler2D picture;\n"
            + "uniform vec3 eye;\n"
            + "uniform float cap;\n"
            + "varying vec2 uv;\n"
            + "varying vec3 at;\n"
            + "varying float pole;\n"
            + "void main() {\n"
            + "  vec3 c = texture2D(picture, uv).rgb;\n"
            // The pictures end before the poles; run into open sea in the north and ice in the south.
            + "  c = mix(c, cap > 0.0 ? vec3(0.055, 0.115, 0.23) : vec3(0.97), smoothstep(0.0, 0.35, pole));\n"
            + "  c = pow(c, vec3(0.8));\n"
            + "  float facing = max(dot(normalize(at), normalize(eye - at)), 0.0);\n"
            + "  float haze = pow(1.0 - facing, 3.0) * 0.75;\n"
            + "  gl_FragColor = vec4(mix(c, vec3(0.45, 0.65, 0.95), haze), 1.0);\n"
            + "}\n";

    /** Space, with a glow around the ball. */
    static final String SKY_VERTEX = ""
            + "precision highp float;\n"
            + "attribute vec2 p;\n"
            + "uniform vec3 forward, right, up;\n"
            + "varying vec3 ray;\n"
            + "void main() {\n"
            + "  vec2 s = p * 2.0 - 1.0;\n"
            + "  ray = forward + right * s.x + up * s.y;\n"
            + "  gl_Position = vec4(s, 0.0, 1.0);\n"
            + "}\n";

    static final String SKY_FRAGMENT = ""
            + "precision highp float;\n"
            + "uniform vec3 eye;\n"
            + "varying vec3 ray;\n"
            + "void main() {\n"
            + "  vec3 d = normalize(ray);\n"
            + "  float along = max(-dot(eye, d), 0.0);\n"
            + "  float height = max(length(eye + d * along) - 1.0, 0.0);\n"
            + "  gl_FragColor = vec4(vec3(0.012, 0.016, 0.035) + vec3(0.35, 0.6, 1.0) * exp(-height * 22.0) * 0.8, 1.0);\n"
            + "}\n";

    static final String BORDER_VERTEX = ""
            + "precision highp float;\n"
            + "attribute vec3 p;\n"
            + "uniform mat4 m;\n"
            + "varying vec3 at;\n"
            + "void main() {\n"
            + "  at = p;\n"
            + "  gl_Position = m * vec4(p, 1.0);\n"
            + "}\n";

    static final String BORDER_FRAGMENT = ""
            + "precision highp float;\n"
            + "uniform vec3 eye;\n"
            + "varying vec3 at;\n"
            + "void main() {\n"
            + "  float facing = dot(normalize(at), normalize(eye - at));\n"
            + "  if (facing < 0.0) discard;\n"
            + "  float a = 0.6 * smoothstep(0.0, 0.3, facing);\n"
            + "  gl_FragColor = vec4(a);\n"
            + "}\n";

    /** A flat picture on the screen: a name, or the dot for where you are. */
    static final String SPRITE_VERTEX = ""
            + "precision highp float;\n"
            + "attribute vec2 p;\n"
            + "uniform vec4 box;\n" // left, top, width, height
            + "varying vec2 uv;\n"
            + "void main() {\n"
            + "  uv = p;\n"
            + "  gl_Position = vec4(box.x + p.x * box.z, box.y - p.y * box.w, 0.0, 1.0);\n"
            + "}\n";

    static final String SPRITE_FRAGMENT = ""
            + "precision mediump float;\n"
            + "uniform sampler2D picture;\n"
            + "varying vec2 uv;\n"
            + "void main() {\n"
            + "  gl_FragColor = texture2D(picture, uv);\n"
            + "}\n";

    private Shaders() {}
}
