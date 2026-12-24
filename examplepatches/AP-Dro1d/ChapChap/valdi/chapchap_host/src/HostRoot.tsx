import { Component, StatefulComponent } from 'valdi_core/src/Component';
import { systemBoldFont, systemFont } from 'valdi_core/src/SystemFont';
import { ElementRef } from 'valdi_core/src/ElementRef';
import { AnimationCurve } from 'valdi_core/src/AnimationOptions';

interface HostRootViewModel {
  pageJson: string;
  onEvent: (action: string) => string;
  onClose: () => void;
  onRegisterBack?: (fn: () => void) => void;
}

interface HostPageViewProps {
  pageJson: string;
  onAction: (action: string) => void;
  onBack: () => void;
}

function parsePage(json: string): any {
  try {
    const v = JSON.parse(json || '{}');
    return v || {};
  } catch (e) {
    return { title: 'SnapTweaks', sections: [] };
  }
}

function paletteOf(page: any): any {
  const p = page && page.palette ? page.palette : {};
  return {
    bg: p.bg || '#FFFFFF',
    card: p.card || '#F5F5F5',
    cardAlt: p.cardAlt || '#EEEEEE',
    text: p.text || '#111111',
    dim: p.dim || '#6B6B6B',
    faint: p.faint || '#9A9A9A',
    divider: p.divider || '#E6E6E6',
    accent: p.accent || page.accent || '#FFFC00',
    onAccent: p.onAccent || '#111111',
  };
}

class HostPageView extends Component<HostPageViewProps> {
  private searchPrefix: string = 'search||';

  private onSearchChange = (e: any): void => {
    this.viewModel.onAction(this.searchPrefix + e.text);
  };

  private makeTap(action: string): () => void {
    return () => this.viewModel.onAction(action);
  }

  onRender(): void {
    const page = parsePage(this.viewModel.pageJson);
    const pal = paletteOf(page);
    const topPad = typeof page.topInset === 'number' ? page.topInset : 36;
    const bottomPad = typeof page.bottomInset === 'number' ? page.bottomInset : 28;
    this.searchPrefix = page.searchPrefix || 'search||';
    <view backgroundColor={pal.bg} width="100%" height="100%">
      <view paddingTop={topPad} paddingLeft={16} paddingRight={16} backgroundColor={pal.bg}>
        <view height={52} flexDirection="row" alignItems="center">
          <view width={44} height={44} alignItems="center" justifyContent="center" onTap={this.viewModel.onBack}>
            <label value="‹" color={pal.text} font={systemFont(30)} />
          </view>
          <view flexGrow={1} alignItems="center" justifyContent="center">
            <label value={page.title || 'SnapTweaks'} color={pal.text} font={systemBoldFont(19)} numberOfLines={1} />
          </view>
          <view width={44} height={44} />
        </view>
        {this.renderSearch(page, pal)}
      </view>
      <scroll flexGrow={1} flexShrink={1}>
        <view paddingLeft={16} paddingRight={16} paddingBottom={bottomPad}>
          {this.renderHero(page, pal)}
          {this.renderSections(page.sections || [], pal)}
        </view>
      </scroll>
    </view>;
  }

  private renderSearch(page: any, pal: any): void {
    if (page.search) {
      <view marginBottom={10}>
        <textfield
          height={46}
          backgroundColor={pal.card}
          borderRadius={12}
          color={pal.text}
          placeholderColor={pal.dim}
          font={systemFont(15)}
          value={page.searchQuery || ''}
          placeholder={page.searchPlaceholder || 'Search'}
          onChange={this.onSearchChange}
        />;
      </view>;
    }
  }

  private renderHero(page: any, pal: any): void {
    const hero = page.hero;
    if (hero) {
      <view backgroundColor={pal.card} borderRadius={16} padding={16} marginTop={8} marginBottom={6}>
        <label value={hero.title || ''} color={pal.text} font={systemBoldFont(22)} />
        {this.renderHeroSubtitle(hero.subtitle, pal)}
        {this.renderProgress(hero.progress, pal)}
      </view>;
    }
  }

  private renderHeroSubtitle(subtitle: any, pal: any): void {
    if (subtitle) {
      <label value={String(subtitle)} color={pal.dim} font={systemFont(13)} marginTop={4} />;
    }
  }

  private renderProgress(progress: any, pal: any): void {
    if (typeof progress === 'number') {
      const pct = Math.max(0, Math.min(100, Math.round(progress * 100)));
      <view height={5} backgroundColor={pal.cardAlt} borderRadius={3} marginTop={12} flexDirection="row">
        <view height={5} backgroundColor={pal.accent} borderRadius={3} width={`${pct}%`} />
      </view>;
    }
  }

  private renderSections(sections: any[], pal: any): void {
    sections.forEach((sec: any) => {
      <view marginTop={14}>
        {this.renderSectionHeader(sec.header, pal)}
        <view backgroundColor={pal.card} borderRadius={16}>
          {this.renderItems(sec.items || [], pal)}
        </view>
      </view>;
    });
  }

  private renderSectionHeader(header: any, pal: any): void {
    if (header) {
      <label value={String(header)} color={pal.dim} font={systemBoldFont(12.5)} marginBottom={8} marginLeft={4} />;
    }
  }

  private renderItems(items: any[], pal: any): void {
    items.forEach((item: any, index: number) => {
      <view>
        {this.renderRow(item, pal)}
        {this.renderDivider(index, items.length, pal)}
      </view>;
    });
  }

  private renderDivider(index: number, total: number, pal: any): void {
    if (index < total - 1) {
      <view height={1} backgroundColor={pal.divider} marginLeft={16} />;
    }
  }

  private renderRow(item: any, pal: any): void {
    if (item.action) {
      <view
        flexDirection="row"
        alignItems="center"
        paddingTop={13}
        paddingBottom={13}
        paddingLeft={16}
        paddingRight={14}
        onTap={this.makeTap(item.action)}
      >
        {this.renderRowText(item, pal)}
        {this.renderTrailing(item, pal)}
      </view>;
    } else {
      <view
        flexDirection="row"
        alignItems="center"
        paddingTop={13}
        paddingBottom={13}
        paddingLeft={16}
        paddingRight={14}
      >
        {this.renderRowText(item, pal)}
        {this.renderTrailing(item, pal)}
      </view>;
    }
  }

  private renderRowText(item: any, pal: any): void {
    <view flexGrow={1} flexShrink={1} marginRight={12}>
      <label value={item.title || ''} color={item.color || pal.text} font={systemFont(16)} />
      {this.renderRowSubtitle(item.subtitle, pal)}
    </view>;
  }

  private renderRowSubtitle(subtitle: any, pal: any): void {
    if (subtitle) {
      <label value={String(subtitle)} color={pal.dim} font={systemFont(12.5)} marginTop={3} numberOfLines={2} />;
    }
  }

  private renderTrailing(item: any, pal: any): void {
    if (item.kind === 'toggle') {
      <view
        backgroundColor={item.on ? (item.colorOn || pal.accent) : pal.cardAlt}
        borderRadius={12}
        paddingLeft={10}
        paddingRight={10}
        paddingTop={4}
        paddingBottom={4}
      >
        <label value={item.on ? 'ON' : 'OFF'} color={item.on ? pal.onAccent : pal.dim} font={systemBoldFont(11.5)} />
      </view>;
    } else if (item.kind === 'choice' || item.kind === 'nav' || item.kind === 'chevron') {
      <view flexDirection="row" alignItems="center">
        {this.renderTrailingValue(item.value, pal)}
        <label value="›" color={pal.faint} font={systemFont(24)} />
      </view>;
    } else {
      {this.renderPlainValue(item, pal)}
    }
  }

  private renderTrailingValue(value: any, pal: any): void {
    if (value) {
      <label value={String(value)} color={pal.dim} font={systemFont(13)} marginRight={6} numberOfLines={1} />;
    }
  }

  private renderPlainValue(item: any, pal: any): void {
    if (item.value) {
      <label value={String(item.value)} color={item.valueColor || pal.dim} font={systemFont(13)} marginLeft={8} />;
    }
  }
}

// ---------------------------------------------------------------------------------------------
// Snap Map right-rail Location Spoofer button (rendered by Snapchat's Valdi runtime).
// ---------------------------------------------------------------------------------------------

export interface RailButtonViewModel {
  onTap: () => void;
  active?: boolean;
}

export class SnapRailButton extends Component<RailButtonViewModel> {
  onRender(): void {
    const active = !!this.viewModel.active;
    <view
      width={40}
      height={40}
      alignItems="center"
      justifyContent="center"
      onTap={this.viewModel.onTap}
      accessibilityId="chapchap_spoofer_rail"
    >
      <view
        width={40}
        height={40}
        borderRadius={20}
        backgroundColor={active ? '#7A1750' : '#5A1138'}
        alignItems="center"
        justifyContent="center"
        boxShadow="0 2 4 rgba(0, 0, 0, 0.28)"
      >
        <view width={22} height={22} alignItems="center" justifyContent="center">
          <view
            position="absolute"
            width={22}
            height={22}
            borderRadius={11}
            borderWidth={1.8}
            borderColor={active ? '#FF4DB2' : '#FFFFFF'}
          />
          <view
            position="absolute"
            width={11}
            height={11}
            borderRadius={6}
            borderWidth={1.4}
            borderColor={active ? '#FF4DB2' : '#FFFFFF'}
          />
          <view
            position="absolute"
            width={3.6}
            height={3.6}
            borderRadius={2}
            backgroundColor={active ? '#FF4DB2' : '#FFFFFF'}
          />
        </view>
      </view>
    </view>;
  }
}

export class SnapHostRoot extends StatefulComponent<HostRootViewModel, { pages: string[] }> {
  state: { pages: string[] } = { pages: [] };
  private pageWrap = new ElementRef();

  onCreate(): void {
    this.setState({ pages: [this.viewModel.pageJson || ''] });
    try {
      if (this.viewModel.onRegisterBack) {
        this.viewModel.onRegisterBack(this.handleBack);
      }
    } catch (e) {
    }
  }

  private handleAction = (action: string): void => {
    let res: any = '';
    try {
      res = this.viewModel.onEvent(action);
    } catch (e) {
      return;
    }
    if (typeof res !== 'string') {
      return;
    }
    const pages = this.state.pages.slice();
    if (res.indexOf('update:') === 0) {
      if (pages.length > 0) {
        pages[pages.length - 1] = res.substring(7);
        this.setState({ pages });
      }
    } else if (res.indexOf('push:') === 0) {
      pages.push(res.substring(5));
      this.transitionTo(pages, 1);
    } else if (res === 'pop') {
      this.handleBack();
    } else if (res === 'close') {
      this.viewModel.onClose();
    }
  };

  private transitionTo(pages: string[], direction: number): void {
    const target = parsePage(pages.length > 0 ? pages[pages.length - 1] : '{}');
    this.setState({ pages });
    if (target && target.reduceMotion) {
      return;
    }
    try {
      if (typeof this.animate !== 'function') return;
      this.pageWrap.setAttribute('opacity', 0);
      this.pageWrap.setAttribute('translationX', direction * 44);
      this.animate({ duration: 0.24, curve: AnimationCurve.EaseOut }, () => {
        this.pageWrap.setAttribute('opacity', 1);
        this.pageWrap.setAttribute('translationX', 0);
      });
    } catch (e) {
      try {
        this.pageWrap.setAttribute('opacity', 1);
        this.pageWrap.setAttribute('translationX', 0);
      } catch (e2) {
      }
    }
  }

  private handleBack = (): void => {
    const pages = this.state.pages.slice();
    if (pages.length > 1) {
      pages.pop();
      this.transitionTo(pages, -1);
    } else {
      this.viewModel.onClose();
    }
  };

  onRender(): void {
    const pages = this.state.pages;
    if (pages.length > 0) {
      <view ref={this.pageWrap} flexGrow={1} flexShrink={1} width="100%" height="100%">
        <HostPageView
          pageJson={pages[pages.length - 1]}
          onAction={this.handleAction}
          onBack={this.handleBack}
        />
      </view>;
    }
  }
}
