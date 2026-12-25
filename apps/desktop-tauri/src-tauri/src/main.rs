#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod keyring;
mod net_shield;
mod storage;
mod tab_manager;

use std::sync::Mutex;
use tab_manager::{TabManager, TabRecord};
use tauri::State;

struct AppState {
    tabs: Mutex<TabManager>,
}

#[tauri::command]
fn register_tab(state: State<AppState>, record: TabRecord) -> Result<Vec<TabRecord>, String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    Ok(manager.upsert_active(record))
}

#[tauri::command]
fn sweep_idle_tabs(state: State<AppState>, now_epoch_ms: u64) -> Result<Vec<TabRecord>, String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    Ok(manager.sweep_idle(now_epoch_ms))
}

#[tauri::command]
fn list_tabs(state: State<AppState>) -> Result<Vec<TabRecord>, String> {
    let manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    Ok(manager.snapshot_all())
}

#[tauri::command]
fn configure_tabs(
    state: State<AppState>,
    max_live_tabs: usize,
    auto_sleep_minutes: u64,
    keep_alive_domains: Vec<String>,
) -> Result<Vec<TabRecord>, String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    Ok(manager.configure(max_live_tabs, auto_sleep_minutes, keep_alive_domains))
}

#[tauri::command]
fn remove_tab(state: State<AppState>, tab_id: String) -> Result<(), String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    manager.remove_tab(&tab_id);
    Ok(())
}

fn main() {
    let initial = TabManager::new(4, 5, vec!["music.youtube.com".to_string()]);
    tauri::Builder::default()
        .manage(AppState {
            tabs: Mutex::new(initial),
        })
        .invoke_handler(tauri::generate_handler![
            register_tab,
            sweep_idle_tabs,
            list_tabs,
            configure_tabs,
            remove_tab
        ])
        .run(tauri::generate_context!())
        .expect("Kopru baslatilamadi");
}
