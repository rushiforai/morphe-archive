//! Shared grid-based clipboard icon pixel renderer for Windows ICO and tray HICON generation.

const GRID_SIZE: usize = 16;

type Rgba = [u8; 4];

/// Visual states supported by the shared clipboard icon renderer.
#[allow(dead_code)]
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum IconVariant {
    Unpaired,
    Paused,
    Waiting,
    Connected,
    Pairing,
}

struct Palette {
    board: Rgba,
    clip: Rgba,
    clip_slot: Rgba,
    paper: Rgba,
    line: Rgba,
    badge: Rgba,
    badge_detail: Rgba,
    draw_lines: bool,
}

fn palette_for(variant: IconVariant) -> Palette {
    match variant {
        IconVariant::Connected => Palette {
            board: [0x25, 0x63, 0xEB, 0xFF],
            clip: [0x1D, 0x4E, 0xD8, 0xFF],
            clip_slot: [0xDB, 0xEA, 0xFE, 0xFF],
            paper: [0xF8, 0xFA, 0xFC, 0xFF],
            line: [0x25, 0x63, 0xEB, 0xFF],
            badge: [0x1E, 0xA8, 0x5E, 0xFF],
            badge_detail: [0xFF, 0xFF, 0xFF, 0xFF],
            draw_lines: true,
        },
        IconVariant::Waiting => Palette {
            board: [0x25, 0x63, 0xEB, 0xFF],
            clip: [0x1D, 0x4E, 0xD8, 0xFF],
            clip_slot: [0xDB, 0xEA, 0xFE, 0xFF],
            paper: [0xF8, 0xFA, 0xFC, 0xFF],
            line: [0x25, 0x63, 0xEB, 0xFF],
            badge: [0xE5, 0x95, 0x1A, 0xFF],
            badge_detail: [0xFF, 0xFB, 0xEB, 0xFF],
            draw_lines: true,
        },
        IconVariant::Pairing => Palette {
            board: [0x25, 0x63, 0xEB, 0xFF],
            clip: [0x1D, 0x4E, 0xD8, 0xFF],
            clip_slot: [0xDB, 0xEA, 0xFE, 0xFF],
            paper: [0xF8, 0xFA, 0xFC, 0xFF],
            line: [0x25, 0x63, 0xEB, 0xFF],
            badge: [0x38, 0xBD, 0xF8, 0xFF],
            badge_detail: [0xF8, 0xFA, 0xFC, 0xFF],
            draw_lines: true,
        },
        IconVariant::Paused => Palette {
            board: [0x64, 0x74, 0x8B, 0xFF],
            clip: [0x47, 0x55, 0x69, 0xFF],
            clip_slot: [0xE2, 0xE8, 0xF0, 0xFF],
            paper: [0xF8, 0xFA, 0xFC, 0xFF],
            line: [0x64, 0x74, 0x8B, 0xFF],
            badge: [0x47, 0x55, 0x69, 0xFF],
            badge_detail: [0xF8, 0xFA, 0xFC, 0xFF],
            draw_lines: true,
        },
        IconVariant::Unpaired => Palette {
            board: [0x78, 0x82, 0x92, 0xD9],
            clip: [0x5B, 0x64, 0x72, 0xD9],
            clip_slot: [0xE2, 0xE8, 0xF0, 0xEC],
            paper: [0xF8, 0xFA, 0xFC, 0xEC],
            line: [0x78, 0x82, 0x92, 0xD9],
            badge: [0x64, 0x74, 0x8B, 0xFF],
            badge_detail: [0x00, 0x00, 0x00, 0x00],
            draw_lines: false,
        },
    }
}

struct GridCanvas {
    cells: [Rgba; GRID_SIZE * GRID_SIZE],
}

impl GridCanvas {
    fn new() -> Self {
        Self {
            cells: [[0, 0, 0, 0]; GRID_SIZE * GRID_SIZE],
        }
    }

    fn set(&mut self, x: usize, y: usize, color: Rgba) {
        if x < GRID_SIZE && y < GRID_SIZE {
            self.cells[y * GRID_SIZE + x] = color;
        }
    }

    fn get(&self, x: usize, y: usize) -> Rgba {
        self.cells[y * GRID_SIZE + x]
    }

    fn fill_rect(&mut self, x0: usize, y0: usize, x1: usize, y1: usize, color: Rgba) {
        for y in y0..y1.min(GRID_SIZE) {
            for x in x0..x1.min(GRID_SIZE) {
                self.set(x, y, color);
            }
        }
    }
}

fn in_badge(x: usize, y: usize) -> bool {
    (10..=14).contains(&x)
        && (10..=14).contains(&y)
        && !((x == 10 || x == 14) && (y == 10 || y == 14))
}

fn is_badge_border(x: usize, y: usize) -> bool {
    in_badge(x, y) && (x == 10 || x == 14 || y == 10 || y == 14 || ((x == 11 || x == 13) && (y == 11 || y == 13)))
}

fn paint_grid(variant: IconVariant) -> GridCanvas {
    let pal = palette_for(variant);
    let mut canvas = GridCanvas::new();

    // Clipboard frame with 1-cell chamfered outer corners.
    canvas.fill_rect(2, 2, 13, 15, pal.board);
    for &(cx, cy) in &[(2, 2), (12, 2), (2, 14), (12, 14)] {
        canvas.set(cx, cy, [0, 0, 0, 0]);
    }

    // Paper sheet and text lines.
    canvas.fill_rect(4, 4, 11, 13, pal.paper);
    if pal.draw_lines {
        canvas.fill_rect(5, 6, 10, 7, pal.line);
        canvas.fill_rect(5, 8, 9, 9, pal.line);
        canvas.fill_rect(5, 10, 8, 11, pal.line);
    }

    // Top clasp and inner clasp slot.
    canvas.fill_rect(6, 1, 9, 2, pal.clip);
    canvas.fill_rect(5, 2, 10, 4, pal.clip);
    canvas.fill_rect(6, 2, 9, 3, pal.clip_slot);

    // Clear a 1-cell transparent halo around the bottom-right status marker.
    for by in 10..=14 {
        for bx in 10..=14 {
            if !in_badge(bx, by) {
                continue;
            }
            for dy in -1isize..=1 {
                for dx in -1isize..=1 {
                    let nx = bx as isize + dx;
                    let ny = by as isize + dy;
                    if (0..GRID_SIZE as isize).contains(&nx) && (0..GRID_SIZE as isize).contains(&ny) {
                        canvas.set(nx as usize, ny as usize, [0, 0, 0, 0]);
                    }
                }
            }
        }
    }

    // Paint the status marker per variant.
    for y in 10..=14 {
        for x in 10..=14 {
            if !in_badge(x, y) {
                continue;
            }
            match variant {
                IconVariant::Connected => canvas.set(x, y, pal.badge),
                IconVariant::Waiting => {
                    let is_hand = (x == 12 && (y == 11 || y == 12)) || (x == 13 && y == 12);
                    canvas.set(x, y, if is_hand { pal.badge_detail } else { pal.badge });
                }
                IconVariant::Pairing => {
                    let is_center = x == 12 && y == 12;
                    canvas.set(x, y, if is_center { pal.badge_detail } else { pal.badge });
                }
                IconVariant::Paused => {
                    let is_bar = (x == 11 || x == 13) && (11..=13).contains(&y);
                    canvas.set(x, y, if is_bar { pal.badge_detail } else { pal.badge });
                }
                IconVariant::Unpaired => {
                    if is_badge_border(x, y) {
                        canvas.set(x, y, pal.badge);
                    }
                }
            }
        }
    }

    canvas
}

/// Render a straight-alpha 32-bit BGRA buffer (`size * size * 4` bytes) for `variant`.
///
/// Exact multiples of `16` map 1:1 to crisp pixel blocks; intermediate sizes such as `20` or `24`
/// use exact integer area-coverage averaging over the 16x16 grid cells.
pub fn render_bgra(variant: IconVariant, size: u32) -> Vec<u8> {
    if size == 0 {
        return Vec::new();
    }
    let canvas = paint_grid(variant);
    let grid = GRID_SIZE as u32;
    let total_area = grid * grid;
    let mut out = Vec::with_capacity((size * size * 4) as usize);

    for py in 0..size {
        let y0 = py * grid;
        let y1 = (py + 1) * grid;
        let gy_start = y0 / size;
        let gy_end = (y1 - 1) / size;

        for px in 0..size {
            let x0 = px * grid;
            let x1 = (px + 1) * grid;
            let gx_start = x0 / size;
            let gx_end = (x1 - 1) / size;

            let mut sum_r = 0u32;
            let mut sum_g = 0u32;
            let mut sum_b = 0u32;
            let mut sum_a = 0u32;

            for gy in gy_start..=gy_end {
                let oy = y1.min((gy + 1) * size) - y0.max(gy * size);
                for gx in gx_start..=gx_end {
                    let ox = x1.min((gx + 1) * size) - x0.max(gx * size);
                    let weight = ox * oy;
                    let [r, g, b, a] = canvas.get(gx as usize, gy as usize);
                    let wa = u32::from(a) * weight;
                    sum_r += u32::from(r) * wa;
                    sum_g += u32::from(g) * wa;
                    sum_b += u32::from(b) * wa;
                    sum_a += wa;
                }
            }

            let alpha = ((sum_a + total_area / 2) / total_area).min(255) as u8;
            if alpha > 0 && sum_a > 0 {
                let r = ((sum_r + sum_a / 2) / sum_a).min(255) as u8;
                let g = ((sum_g + sum_a / 2) / sum_a).min(255) as u8;
                let b = ((sum_b + sum_a / 2) / sum_a).min(255) as u8;
                out.extend_from_slice(&[b, g, r, alpha]);
            } else {
                out.extend_from_slice(&[0, 0, 0, 0]);
            }
        }
    }

    out
}
