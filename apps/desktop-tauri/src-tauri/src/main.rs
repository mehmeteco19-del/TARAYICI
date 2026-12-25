#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod keyring;
mod net_shield;
mod storage;
mod tab_manager;

use std::sync::Mutex;
use tab_manager::{TabManager, TabRecord};
use tauri::webview::WebviewBuilder;
use tauri::{AppHandle, LogicalPosition, LogicalSize, Manager, State, Url, WebviewUrl};

struct AppState {
    tabs: Mutex<TabManager>,
}

fn site_webview_label(tab_id: &str) -> String {
    let safe: String = tab_id
        .chars()
        .map(|c| if c.is_ascii_alphanumeric() || c == '-' || c == '_' { c } else { '-' })
        .collect();
    format!("site-{safe}")
}

fn close_site_webview(app: &AppHandle, tab_id: &str) {
    let label = site_webview_label(tab_id);
    if let Some(wv) = app.get_webview(&label) {
        let _ = wv.close();
    }
}

fn close_slept_webviews(app: &AppHandle, slept: &[TabRecord]) {
    for tab in slept {
        close_site_webview(app, &tab.tab_id);
    }
}

fn hide_all_sites_except(app: &AppHandle, keep_label: Option<&str>) {
    for (label, wv) in app.webviews() {
        if !label.starts_with("site-") {
            continue;
        }
        if keep_label == Some(label.as_str()) {
            continue;
        }
        let _ = wv.hide();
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
    close_slept_webviews(&app, &slept);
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
    close_slept_webviews(&app, &slept);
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
    close_slept_webviews(&app, &slept);
    Ok(slept)
}

#[tauri::command]
fn remove_tab(app: AppHandle, state: State<AppState>, tab_id: String) -> Result<(), String> {
    let mut manager = state.tabs.lock().map_err(|_| "Kilit alinamadi".to_string())?;
    manager.remove_tab(&tab_id);
    drop(manager);
    close_site_webview(&app, &tab_id);
    Ok(())
}

#[tauri::command]
fn hide_all_site_tabs(app: AppHandle) -> Result<(), String> {
    hide_all_sites_except(&app, None);
    Ok(())
}

#[tauri::command]
async fn open_site_tab(
    app: AppHandle,
    tab_id: String,
    url: String,
    x: f64,
    y: f64,
    width: f64,
    height: f64,
) -> Result<String, String> {
    let parsed = Url::parse(&url).map_err(|e| format!("Gecersiz adres: {e}"))?;
    match parsed.scheme() {
        "http" | "https" => {}
        _ => return Err("Sadece http/https adresleri acilabilir.".to_string()),
    }

    let safe_w = width.max(120.0);
    let safe_h = height.max(120.0);
    let label = site_webview_label(&tab_id);

    hide_all_sites_except(&app, Some(&label));

    if let Some(existing) = app.get_webview(&label) {
        let _ = existing.set_position(LogicalPosition::new(x, y));
        let _ = existing.set_size(LogicalSize::new(safe_w, safe_h));
        let _ = existing.show();
        return Ok(label);
    }

    let main_window = app
        .get_window("main")
        .ok_or_else(|| "Ana pencere bulunamadi.".to_string())?;

    let builder = WebviewBuilder::new(&label, WebviewUrl::External(parsed));
    main_window
        .add_child(
            builder,
            LogicalPosition::new(x, y),
            LogicalSize::new(safe_w, safe_h),
        )
        .map_err(|e| format!("Gomulu sekme acilamadi: {e}"))?;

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
            open_site_tab,
            hide_all_site_tabs
        ])
        .run(tauri::generate_context!())
        .expect("Kopru baslatilamadi");
}
