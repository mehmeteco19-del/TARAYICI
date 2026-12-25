/// Temel reklam ve izleyici host eslestiricisi.
pub fn should_block_host(url: &str, blocked_hosts: &[String]) -> bool {
    let lower = url.to_lowercase();
    blocked_hosts
        .iter()
        .any(|host| {
            let h = host.to_lowercase();
            !h.is_empty() && lower.contains(&h)
        })
}
