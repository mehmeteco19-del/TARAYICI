/// API anahtarlari JSON ayar dosyasinda tutulmaz.
/// Masaustunde isletim sistemi kasasi (Windows Credential Manager / Linux Secret Service)
/// baglantisi icin ince arayuz.
pub trait SecretVault {
    fn get_secret(&self, key: &str) -> Result<Option<String>, String>;
    fn set_secret(&self, key: &str, value: &str) -> Result<(), String>;
}
