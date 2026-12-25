use crate::tab_manager::TabRecord;
use std::fs;
use std::path::Path;

pub fn save_snapshots(path: &Path, items: &[TabRecord]) -> Result<(), String> {
    if let Some(parent) = path.parent() {
        fs::create_dir_all(parent).map_err(|e| e.to_string())?;
    }
    let data = serde_json::to_string_pretty(items).map_err(|e| e.to_string())?;
    fs::write(path, data).map_err(|e| e.to_string())
}

pub fn load_snapshots(path: &Path) -> Vec<TabRecord> {
    fs::read_to_string(path)
        .ok()
        .and_then(|s| serde_json::from_str::<Vec<TabRecord>>(&s).ok())
        .unwrap_or_default()
}
