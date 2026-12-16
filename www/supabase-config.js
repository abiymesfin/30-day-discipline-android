// Supabase browser client configuration. This key is publishable/anon only.
window.SUPABASE_CONFIG = Object.freeze({
  url: 'https://fdzocxwwdpovkfdlihws.supabase.co',
  publishableKey: 'sb_publishable_6Yu0RC-0gY_UeAtu1CpKtg_frCsPkaD'
});
// Expose the names used by index.html in both web and Capacitor builds.
window.__30DAY_SUPABASE_URL = window.SUPABASE_CONFIG.url;
window.__30DAY_SUPABASE_ANON_KEY = window.SUPABASE_CONFIG.publishableKey;
// Module scripts are deferred; keep the app initializer waiting until the client exists.
window.__supabaseReady = new Promise(resolve => { window.__resolveSupabaseReady = resolve; });
