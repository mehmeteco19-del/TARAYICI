use serde::{Deserialize, Serialize};
use std::collections::HashMap;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct TabRecord {
    pub tab_id: String,
    pub url: String,
    pub title: String,
    pub scroll_y: u32,
    pub summary_bullets: Vec<String>,
    pub last_active_epoch_ms: u64,
    pub sleeping: bool,
}

pub struct TabManager {
    pub max_live_tabs: usize,
    pub auto_sleep_ms: u64,
    pub keep_alive_domains: Vec<String>,
    tabs: HashMap<String, TabRecord>,
}

impl TabManager {
    pub fn new(max_live_tabs: usize, auto_sleep_minutes: u64, keep_alive_domains: Vec<String>) -> Self {
        Self {
            max_live_tabs: max_live_tabs.max(1),
            auto_sleep_ms: auto_sleep_minutes.saturating_mul(60_000),
            keep_alive_domains,
            tabs: HashMap::new(),
        }
    }

    fn is_keep_alive(&self, url: &str) -> bool {
        let lower = url.to_lowercase();
        self.keep_alive_domains.iter().any(|d| lower.contains(&d.to_lowercase()))
    }

    pub fn configure(
        &mut self,
        max_live_tabs: usize,
        auto_sleep_minutes: u64,
        keep_alive_domains: Vec<String>,
    ) -> Vec<TabRecord> {
        self.max_live_tabs = max_live_tabs.max(1);
        self.auto_sleep_ms = auto_sleep_minutes.saturating_mul(60_000);
        self.keep_alive_domains = keep_alive_domains;
        self.evict_excess()
    }

    pub fn remove_tab(&mut self, tab_id: &str) {
        self.tabs.remove(tab_id);
    }

    pub fn upsert_active(&mut self, record: TabRecord) -> Vec<TabRecord> {
        self.tabs.insert(record.tab_id.clone(), record);
        self.evict_excess()
    }

    /// Canli sekme tavani asilirsa en eski (ve keep-alive olmayan) sekmeleri uykuya alir.
    pub fn evict_excess(&mut self) -> Vec<TabRecord> {
        let mut live_keys: Vec<(String, u64)> = self
            .tabs
            .values()
            .filter(|t| !t.sleeping && !self.is_keep_alive(&t.url))
            .map(|t| (t.tab_id.clone(), t.last_active_epoch_ms))
            .collect();

        live_keys.sort_by_key(|(_, ts)| *ts);

        let mut slept = Vec::new();
        while live_keys.len() > self.max_live_tabs {
            let (oldest_id, _) = live_keys.remove(0);
            if let Some(tab) = self.tabs.get_mut(&oldest_id) {
                tab.sleeping = true;
                slept.push(tab.clone());
            }
        }
        slept
    }

    pub fn sweep_idle(&mut self, now_epoch_ms: u64) -> Vec<TabRecord> {
        let mut slept = Vec::new();
        let keep_alive = &self.keep_alive_domains;
        let auto_sleep_ms = self.auto_sleep_ms;
        for tab in self.tabs.values_mut() {
            if tab.sleeping {
                continue;
            }
            let lower = tab.url.to_lowercase();
            if keep_alive.iter().any(|d| lower.contains(&d.to_lowercase())) {
                continue;
            }
            if now_epoch_ms.saturating_sub(tab.last_active_epoch_ms) >= auto_sleep_ms {
                tab.sleeping = true;
                slept.push(tab.clone());
            }
        }
        slept
    }

    pub fn snapshot_all(&self) -> Vec<TabRecord> {
        self.tabs.values().cloned().collect()
    }
}
