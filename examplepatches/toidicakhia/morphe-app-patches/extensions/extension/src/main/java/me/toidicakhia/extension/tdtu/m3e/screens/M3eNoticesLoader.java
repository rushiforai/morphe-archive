package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.view.View;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** Loads notices and news. */
final class M3eNoticesLoader {
    private final M3eNoticesScreen self;

    M3eNoticesLoader(M3eNoticesScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // Data Loading
    // -------------------------------------------------------------------------

    void syncRefreshBar() {
        if (self.refreshBar == null) {
            return;
        }
        boolean allowed = (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) ? self.isNewsEnabled() : TdtuM3eSession.isLoggedIn();
        boolean show = allowed && self.loading[self.activeFilter] && !self.listView.isCurrentListEmpty();
        self.refreshBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    void loadTopics(boolean force) {
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int gen = ++self.topicsGen;
        final int acctGen = self.dataGeneration;
        self.topicsLoading = true;
        self.api.getNoticeTopics(force, res -> {
            if (gen != self.topicsGen || acctGen != self.dataGeneration) {
                return;
            }
            self.topicsLoading = false;
            if (res != null && res.ok && res.data != null) {
                List<TdtuM3eModels.NoticeTopic> valid = new ArrayList<>();
                for (TdtuM3eModels.NoticeTopic t : res.data) {
                    if (t != null && t.id > 0 && !isBlank(t.localizedName(TdtuM3eStrings.isVietnamese()))) {
                        valid.add(t);
                    }
                }
                self.topics = valid;
                self.topicsLoaded = true;
                if (self.activeFilter == M3eNoticesScreen.FILTER_ALL) {
                    self.header.renderTopicRail();
                }
            }
        });
    }

    void loadFilter(final int filter, boolean force) {
        if (filter == M3eNoticesScreen.FILTER_NEWS) {
            loadNewsFirstPage(force);
            return;
        }
        if (!TdtuM3eSession.isLoggedIn()) {
            self.loading[filter] = false;
            self.header.renderTopicRail();
            self.listView.renderList();
            return;
        }
        final int gen = ++self.gens[filter];
        final int acctGen = self.dataGeneration;
        self.loading[filter] = true;
        self.errors[filter] = null;
        self.staleErrors[filter] = null;
        self.loadedOnce[filter] = true;
        if (filter == self.activeFilter) {
            if (self.listView.isCurrentListEmpty()) {
                self.listView.renderList();
            } else {
                syncRefreshBar();
            }
        }

        if (filter == M3eNoticesScreen.FILTER_IMPORTANT) {
            self.api.getImportantNotices(force, res -> handleNoticeResult(filter, gen, acctGen, force, res));
        } else if (filter == M3eNoticesScreen.FILTER_ALL) {
            if (!self.topicsLoaded || force) {
                loadTopics(force);
            }
            self.allLoadingMoreGen++;
            self.allLoadingMore = false;
            final int reqTopicId = self.selectedTopicId;
            if (reqTopicId == M3eNoticesScreen.TOPIC_ALL_ID) {
                self.api.getAllNoticesMergedFirstPage(force,
                        res -> handleAllFirstPageResult(gen, acctGen, reqTopicId, force, res));
            } else if (reqTopicId == M3eNoticesScreen.TOPIC_LATEST_ID) {
                self.api.getLatestNotices(0, M3eNoticesScreen.NOTICE_PAGE_SIZE, force,
                        res -> handleAllFirstPageResult(gen, acctGen, reqTopicId, force, res));
            } else {
                self.api.getNoticesByTopic(reqTopicId, 0, M3eNoticesScreen.NOTICE_PAGE_SIZE, force,
                        res -> handleAllFirstPageResult(gen, acctGen, reqTopicId, force, res));
            }
        } else {
            self.api.getPersonalNotifications(force, res -> handleNoticeResult(filter, gen, acctGen, force, res));
        }
    }

    private void handleAllFirstPageResult(
            int gen, int acctGen, int reqTopicId, boolean force,
            TdtuM3eModels.ApiResult<List<TdtuM3eModels.NoticeItem>> res
    ) {
        if (gen != self.gens[M3eNoticesScreen.FILTER_ALL] || acctGen != self.dataGeneration || reqTopicId != self.selectedTopicId) {
            return;
        }
        self.loading[M3eNoticesScreen.FILTER_ALL] = false;
        if (res != null && res.ok && res.data != null) {
            self.allList = new ArrayList<>(res.data);
            if (reqTopicId == M3eNoticesScreen.TOPIC_LATEST_ID) {
                self.allOffset = res.data.size();
                self.allHasMore = false;
            } else {
                self.allOffset = M3eNoticesScreen.NOTICE_PAGE_SIZE;
                self.allHasMore = res.data.size() >= M3eNoticesScreen.NOTICE_PAGE_SIZE;
            }
            self.errors[M3eNoticesScreen.FILTER_ALL] = null;
            self.staleErrors[M3eNoticesScreen.FILTER_ALL] = res.isStaleFallback() ? res.staleError : null;
            if (self.activeFilter == M3eNoticesScreen.FILTER_ALL) {
                if (force && res.isStaleFallback() && self.host != null) {
                    self.host.showToast(res.staleError);
                }
                self.header.renderHeader();
                self.header.renderTopicRail();
                self.listView.renderList();
            }
        } else {
            self.errors[M3eNoticesScreen.FILTER_ALL] = res != null ? res.errorMessage : TdtuM3eStrings.get("error_generic");
            if (self.activeFilter == M3eNoticesScreen.FILTER_ALL) {
                syncRefreshBar();
                if (!self.allList.isEmpty()) {
                    if (self.host != null && force) {
                        self.host.showToast(self.errors[M3eNoticesScreen.FILTER_ALL]);
                    }
                } else {
                    self.header.renderHeader();
                    self.listView.renderList();
                }
            }
        }
    }

    void loadMoreAllNotices() {
        if (self.allLoadingMore || !self.allHasMore || self.selectedTopicId == M3eNoticesScreen.TOPIC_LATEST_ID || !TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int loadMoreGen = ++self.allLoadingMoreGen;
        final int acctGen = self.dataGeneration;
        final int reqTopicId = self.selectedTopicId;
        final int reqOffset = self.allOffset;
        final int queryTopicId = (reqTopicId == M3eNoticesScreen.TOPIC_ALL_ID) ? 0 : reqTopicId;
        self.allLoadingMore = true;
        self.listView.renderList();
        self.api.getNoticesByTopic(queryTopicId, reqOffset, M3eNoticesScreen.NOTICE_PAGE_SIZE, false, res -> {
            if (loadMoreGen != self.allLoadingMoreGen || acctGen != self.dataGeneration || reqTopicId != self.selectedTopicId) {
                return;
            }
            self.allLoadingMore = false;
            if (res != null && res.ok && res.data != null) {
                int prevSize = self.allList.size();
                self.allList = new ArrayList<>(TdtuM3eModels.mergeNoticeLists(self.allList, res.data));
                int added = self.allList.size() - prevSize;
                self.allOffset = reqOffset + M3eNoticesScreen.NOTICE_PAGE_SIZE;
                self.allHasMore = res.data.size() >= M3eNoticesScreen.NOTICE_PAGE_SIZE && added > 0;
            } else if (self.host != null) {
                String err = (res != null && !isBlank(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                self.host.showToast(err);
            }
            if (self.activeFilter == M3eNoticesScreen.FILTER_ALL) {
                self.listView.renderList();
            }
        });
    }

    private void loadNewsFirstPage(boolean force) {
        if (!self.isNewsEnabled()) {
            self.loading[M3eNoticesScreen.FILTER_NEWS] = false;
            return;
        }
        final int gen = ++self.gens[M3eNoticesScreen.FILTER_NEWS];
        final int acctGen = self.dataGeneration;
        self.newsLoadingMoreGen++;
        self.newsLoadingMore = false;
        self.loading[M3eNoticesScreen.FILTER_NEWS] = true;
        self.errors[M3eNoticesScreen.FILTER_NEWS] = null;
        self.staleErrors[M3eNoticesScreen.FILTER_NEWS] = null;
        self.loadedOnce[M3eNoticesScreen.FILTER_NEWS] = true;
        if (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) {
            if (self.newsList.isEmpty()) {
                self.listView.renderList();
            } else {
                syncRefreshBar();
            }
        }
        self.api.getNews(M3eNoticesScreen.NEWS_PAGE_SIZE, 0, force, res -> {
            if (gen != self.gens[M3eNoticesScreen.FILTER_NEWS] || acctGen != self.dataGeneration) {
                return;
            }
            self.loading[M3eNoticesScreen.FILTER_NEWS] = false;
            if (res != null && res.ok && res.data != null) {
                self.newsList = M3eNoticesList.mergeNewsLists(Collections.<TdtuM3eModels.NewsItem>emptyList(), res.data);
                self.newsOffset = res.data.size();
                self.newsHasMore = res.data.size() >= M3eNoticesScreen.NEWS_PAGE_SIZE;
                self.errors[M3eNoticesScreen.FILTER_NEWS] = null;
                self.staleErrors[M3eNoticesScreen.FILTER_NEWS] = res.isStaleFallback() ? res.staleError : null;
                if (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) {
                    if (force && res.isStaleFallback() && self.host != null) {
                        self.host.showToast(res.staleError);
                    }
                    self.header.renderHeader();
                    self.listView.renderList();
                }
            } else {
                self.errors[M3eNoticesScreen.FILTER_NEWS] = res != null ? res.errorMessage : TdtuM3eStrings.get("error_generic");
                if (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) {
                    syncRefreshBar();
                    if (!self.newsList.isEmpty()) {
                        if (self.host != null && force) {
                            self.host.showToast(self.errors[M3eNoticesScreen.FILTER_NEWS]);
                        }
                    } else {
                        self.header.renderHeader();
                        self.listView.renderList();
                    }
                }
            }
        });
    }

    void loadMoreNews() {
        if (self.newsLoadingMore || !self.newsHasMore || !self.isNewsEnabled()) {
            return;
        }
        final int loadMoreGen = ++self.newsLoadingMoreGen;
        final int acctGen = self.dataGeneration;
        final int reqOffset = self.newsOffset;
        self.newsLoadingMore = true;
        self.listView.renderList();
        self.api.getNews(M3eNoticesScreen.NEWS_PAGE_SIZE, reqOffset, false, res -> {
            if (loadMoreGen != self.newsLoadingMoreGen || acctGen != self.dataGeneration) {
                return;
            }
            self.newsLoadingMore = false;
            if (res != null && res.ok && res.data != null) {
                int prevSize = self.newsList.size();
                self.newsList = M3eNoticesList.mergeNewsLists(self.newsList, res.data);
                int added = self.newsList.size() - prevSize;
                self.newsOffset = reqOffset + res.data.size();
                self.newsHasMore = res.data.size() >= M3eNoticesScreen.NEWS_PAGE_SIZE && added > 0;
            } else if (self.host != null) {
                String err = (res != null && !isBlank(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                self.host.showToast(err);
            }
            if (self.activeFilter == M3eNoticesScreen.FILTER_NEWS) {
                self.listView.renderList();
            }
        });
    }

    private void handleNoticeResult(
            int filter, int gen, int acctGen, boolean force,
            TdtuM3eModels.ApiResult<List<TdtuM3eModels.NoticeItem>> res
    ) {
        if (gen != self.gens[filter] || acctGen != self.dataGeneration) {
            return;
        }
        self.loading[filter] = false;
        if (res != null && res.ok && res.data != null) {
            if (filter == M3eNoticesScreen.FILTER_IMPORTANT) {
                self.importantList = new ArrayList<>(res.data);
            } else if (filter == M3eNoticesScreen.FILTER_PERSONAL) {
                self.personalList = new ArrayList<>(res.data);
            }
            self.errors[filter] = null;
            self.staleErrors[filter] = res.isStaleFallback() ? res.staleError : null;
            if (filter == self.activeFilter) {
                if (force && res.isStaleFallback() && self.host != null) {
                    self.host.showToast(res.staleError);
                }
                self.header.renderHeader();
                self.listView.renderList();
            }
        } else {
            self.errors[filter] = res != null ? res.errorMessage : TdtuM3eStrings.get("error_generic");
            if (filter == self.activeFilter) {
                syncRefreshBar();
                if (!self.listView.isCurrentListEmpty()) {
                    if (self.host != null && force) {
                        self.host.showToast(self.errors[filter]);
                    }
                } else {
                    self.header.renderHeader();
                    self.listView.renderList();
                }
            }
        }
    }

    void markLocalRead(String id) {
        for (int i = 0; i < self.personalList.size(); i++) {
            TdtuM3eModels.NoticeItem item = self.personalList.get(i);
            if (item != null && id.equals(item.id) && item.isUnread) {
                self.personalList.set(i, item.withRead());
            }
        }
    }

    void markAllPersonalRead() {
        for (int i = 0; i < self.personalList.size(); i++) {
            TdtuM3eModels.NoticeItem item = self.personalList.get(i);
            if (item != null && item.isUnread) {
                self.personalList.set(i, item.withRead());
            }
        }
        self.header.renderHeader();
        self.listView.renderList();
        final int acctGen = self.dataGeneration;
        self.api.markAllNotificationsRead(res -> {
            if (acctGen != self.dataGeneration) {
                return;
            }
            if (res != null && res.ok && Boolean.TRUE.equals(res.data)) {
                if (self.host != null) {
                    self.host.showToast(TdtuM3eStrings.get("notices_mark_all_done"));
                }
            } else {
                loadFilter(M3eNoticesScreen.FILTER_PERSONAL, true);
                if (self.host != null) {
                    String err = (res != null && !isBlank(res.errorMessage))
                            ? res.errorMessage
                            : TdtuM3eStrings.get("error_generic");
                    self.host.showToast(err);
                }
            }
        });
    }
}
