#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod keyring;
mod net_shield;
mod storage;
mod tab_manager;

use std::sync::Mutex;
use tab_manager::{TabManager, TabRecord};
use tauri::{AppHandle, Manager, State, Url, WebviewUrl, WebviewWindowBuilder};

struct AppState {
    tabs: Mutex<TabManager>,
}

fn site_window_label(tab_id: &str) -> String {
    let safe: String = tab_id
        .chars()
        .map(|c| if c.is_ascii_alphanumeric() || c == '-' || c == '_' { c } else { '-' })
        .collect();
    format!("site-{safe}")
}

fn close_site_window(app: &AppHandle, tab_id: &str) {
    let label = site_window_label(tab_id);
    if let Some(win) = app.get_webview_window(&label) {
        let _ = win.close();
    }
}

fn close_slept_windows(app: &AppHandle, slept: &[TabRecord]) {
    for tab in slept {
        close_site_window(app, &tab.tab_id);
    }
}

#[tauri::command]
fn register_tab(
    app: AppHandle,
    state: State<AppState>,
    record: TabRecord,
) -> Result<Vec<TabRecord>, String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    let slept = manager.upsert_active(record);
    drop(manager);
    close_slept_windows(&app, &slept);
    Ok(slept)
}

#[tauri::command]
fn sweep_idle_tabs(
    app: AppHandle,
    state: State<AppState>,
    now_epoch_ms: u64,
) -> Result<Vec<TabRecord>, String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    let slept = manager.sweep_idle(now_epoch_ms);
    drop(manager);
    close_slept_windows(&app, &slept);
    Ok(slept)
}

#[tauri::command]
fn list_tabs(state: State<AppState>) -> Result<Vec<TabRecord>, String> {
    let manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    Ok(manager.snapshot_all())
}

#[tauri::command]
fn configure_tabs(
    app: AppHandle,
    state: State<AppState>,
    max_live_tabs: usize,
    auto_sleep_minutes: u64,
    keep_alive_domains: Vec<String>,
) -> Result<Vec<TabRecord>, String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    let slept = manager.configure(max_live_tabs, auto_sleep_minutes, keep_alive_domains);
    drop(manager);
    close_slept_windows(&app, &slept);
    Ok(slept)
}

#[tauri::command]
fn remove_tab(app: AppHandle, state: State<AppState>, tab_id: String) -> Result<(), String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    manager.remove_tab(&tab_id);
    drop(manager);
    close_site_window(&app, &tab_id);
    Ok(())
}

#[tauri::command]
async fn open_site_window(
    app: AppHandle,
    tab_id: String,
    url: String,
    title: String,
) -> Result<String, String> {
    let parsed = Url::parse(&url).map_err(|e| format!("Gecersiz adres: {e}"))?;
    match parsed.scheme() {
        "http" | "https" => {}
        _ => return Err("Sadece http/https adresleri acilabilir.".to_string()),
    }

    let label = site_window_label(&tab_id);
    if let Some(existing) = app.get_webview_window(&label) {
        let _ = existing.unminimize();
        let _ = existing.show();
        let _ = existing.set_focus();
        return Ok(label);
    }

    let win_title = if title.trim().is_empty() {
        format!("Köprü — {url}")
    } else {
        format!("Köprü — {title}")
    };

    WebviewWindowBuilder::new(&app, &label, WebviewUrl::External(parsed))
        .title(win_title)
        .inner_size(1180.0, 760.0)
        .min_inner_size(640.0, 480.0)
        .focused(true)
        .build()
        .map_err(|e| format!("Site penceresi acilamadi: {e}"))?;

    Ok(label)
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
            remove_tab,
            open_site_window
        ])
        .run(tauri::generate_context!())
        .expect("Kopru baslatilamadi");
}
