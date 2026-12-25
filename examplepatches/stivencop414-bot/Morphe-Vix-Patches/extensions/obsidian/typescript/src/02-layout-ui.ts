namespace PatchLab.Layout {
  let promoObserver: MutationObserver | null = null;
  let promoScanTimer: any = null;

  export function applyAll(): void {
    applyAmoledTheme();
    applyHidePromos();
    applyMobileLayout();
    applyForceTablet();
    applyCustomNavBar();
    applyExternalDisplay();
    applyFab();
  }

  export function applyFab(): void {
    const show = PatchLab.getPref("show_fab_button", true);
    const existing = document.querySelector(".pl-fab") as HTMLElement | null;
    if (show && !existing && document.body) {
      const fab = document.createElement("button");
      fab.className = "pl-fab";
      fab.setAttribute("aria-label", PatchLab.tr("PatchLab Settings", "Ajustes de PatchLab"));
      fab.textContent = "PL";
      fab.addEventListener("click", () => PatchLab.SettingsUI.openSettingsModal());
      document.body.appendChild(fab);
    } else if (show && existing) {
      existing.setAttribute("aria-label", PatchLab.tr("PatchLab Settings", "Ajustes de PatchLab"));
    } else if (!show && existing) {
      existing.remove();
    }
  }

  export function applyAmoledTheme(): void {
    if (!PatchLab.isFeatureCompiled("custom_amoled_theme")) return;
    const enabled = PatchLab.getPref("amoled_theme_enabled", true);
    document.documentElement.classList.toggle("patchlab-amoled", enabled);
    document.body.classList.toggle("patchlab-amoled", enabled);

    const accent = PatchLab.getPref("amoled_accent_color", "");
    if (accent && /^#[0-9a-fA-F]{6}$/.test(accent)) {
      document.body.classList.add("patchlab-custom-accent");
      document.documentElement.style.setProperty("--patchlab-accent", accent);
      document.documentElement.style.setProperty("--patchlab-accent-hover", accent);
    } else {
      document.body.classList.remove("patchlab-custom-accent");
    }
  }

  export function applyHidePromos(): void {
    if (!PatchLab.isFeatureCompiled("hide_commercial_promotions")) return;
    const enabled = PatchLab.getPref("hide_promos_enabled", true);
    document.body.classList.toggle("patchlab-hide-promos", enabled);
    if (!enabled) {
      if (promoObserver) { promoObserver.disconnect(); promoObserver = null; }
      if (promoScanTimer) { clearTimeout(promoScanTimer); promoScanTimer = null; }
      return;
    }
    const scan = () => {
      // Hide commercial upsell banners (Sync/Publish/Catalyst promos) while keeping account management intact
      const selectors = [
        'a[href*="obsidian.md/sync"]',
        'a[href*="obsidian.md/publish"]',
        'a[href*="obsidian.md/catalyst"]',
        'a[href*="obsidian.md/pricing"]',
        '.community-plugins-learn-more-row'
      ];
      document.querySelectorAll(selectors.join(",")).forEach((el) => {
        const settingRow = el.closest(".setting-item");
        if (settingRow && !settingRow.textContent?.toLowerCase().includes("your account")) {
          settingRow.classList.add("patchlab-promo-hidden");
        }
      });
    };
    scan();
    if (!promoObserver) {
      promoObserver = new MutationObserver(() => {
        if (promoScanTimer) return;
        promoScanTimer = setTimeout(() => {
          promoScanTimer = null;
          scan();
        }, 180);
      });
      promoObserver.observe(document.body, { childList: true, subtree: true });
    }
  }

  export function applyMobileLayout(): void {
    if (!PatchLab.isFeatureCompiled("advanced_mobile_layout")) return;
    const density = PatchLab.getPref("layout_density", "default");
    document.body.classList.toggle("patchlab-density-compact", density === "compact");
    document.body.classList.toggle("patchlab-density-spacious", density === "spacious");
  }

  export function applyForceTablet(): void {
    if (!PatchLab.isFeatureCompiled("force_tablet_layout")) return;
    const enabled = PatchLab.getPref("force_tablet_enabled", false);
    document.body.classList.toggle("patchlab-force-tablet", enabled);
    if (enabled) {
      document.body.classList.add("is-tablet");
      document.body.classList.remove("is-phone");
    } else if (window.innerWidth < 600) {
      document.body.classList.remove("is-tablet");
      document.body.classList.add("is-phone");
    }
  }

  export function applyCustomNavBar(): void {
    if (!PatchLab.isFeatureCompiled("custom_navigation_bar")) return;
    const showQuickActions = PatchLab.getPref("navbar_patchlab_actions", true);
    const navbar = document.querySelector(".mobile-navbar-actions");
    if (!navbar) return;
    const existing = navbar.querySelector(".patchlab-nav-btn");
    if (showQuickActions && !existing) {
      const btn = document.createElement("div");
      btn.className = "mobile-navbar-action patchlab-nav-btn";
      btn.title = PatchLab.tr("PatchLab AI & Tools", "PatchLab IA y Herramientas");
      btn.innerHTML = `<span style="font-weight:700;font-size:13px;color:var(--interactive-accent,#a78bfa)">PL</span>`;
      btn.onclick = () => PatchLab.SettingsUI.openSettingsModal();
      navbar.appendChild(btn);
    } else if (!showQuickActions && existing) {
      existing.remove();
    }
  }

  export function applyExternalDisplay(): void {
    if (!PatchLab.isFeatureCompiled("external_display_mode")) return;
    const ext = PatchLab.getPref("external_display_mode", false) || window.innerWidth >= 1024;
    document.body.classList.toggle("patchlab-external-display", ext);
  }
}
